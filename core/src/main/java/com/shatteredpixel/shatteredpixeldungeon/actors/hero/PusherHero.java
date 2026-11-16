package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stun;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HighPressureWaterGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.A_New_BloodvenomDartblade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Pushpull PD's Pusher (key pushpull). Every hook the mod spread over Shattered's classes is one call into here.
//The water gun is items/weapon/melee/HighPressureWaterGun, the armor ability abilities/pusher/ForgeTheAbyss.
public class PusherHero {

	public static boolean is( Char ch ){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.PUSHER;
	}

	private static Hero hero(){
		return Dungeon.hero;
	}

	private static int points( Talent t ){
		Hero h = hero();
		return h == null ? 0 : h.pointsInTalent(t);
	}

	//The mod's kit. Studded gloves, the water gun in the first quickslot, three bloodvenom dartblades.
	//The class text also says three items start known, so they are identified here.
	public static void init( Hero hero ){
		(hero.belongings.weapon = new Gloves()).identify();
		hero.belongings.weapon.activate(hero);
		HighPressureWaterGun gun = new HighPressureWaterGun();
		gun.identify().collect();
		Dungeon.quickslot.setSlot(0, gun);
		new A_New_BloodvenomDartblade().quantity(3).identify().collect();
		new PotionOfMindVision().identify();
		new PotionOfExperience().identify();
		new ScrollOfMagicMapping().identify();
	}

	public static HighPressureWaterGun gun( Hero hero ){
		if (hero == null) return null;
		return hero.belongings.getItem(HighPressureWaterGun.class);
	}

	//Goo and Tengu could not be pushed in the mod (its Property.ForceMove), nor can anything immovable here
	public static boolean unpushable( Char ch ){
		return ch instanceof Goo || ch instanceof Tengu || ch.properties().contains(Char.Property.IMMOVABLE);
	}

	//Effortless Control. Without it a new weapon, armor, ring or wand the Pusher finds has a 50% chance
	//to lose one rolled level, 20% at +1, never at +2. Called where each item rolls its level.
	public static int rolledLevel( int n ){
		Hero h = hero();
		if (n <= 0 || h == null || h.heroClass != HeroClass.PUSHER) return n;
		int pts = h.pointsInTalent(Talent.EFFORTLESS_CONTROL);
		if (pts >= 2) return n;
		if (pts == 1 ? Random.Int(5) == 0 : Random.Int(2) == 0) n--;
		return n;
	}

	//Save Food. Eating takes twice as long at +1 and a third longer at +2 (the mod's code gave +2 the
	//longer time, its text the shorter one, the text wins here)
	public static float eatingTime( Hero hero, float time ){
		if (hero == null || !hero.hasTalent(Talent.SAVEFOOD)) return time;
		return hero.pointsInTalent(Talent.SAVEFOOD) >= 2 ? time * 4f / 3f : time * 2f;
	}

	public static class SaveFoodCounter extends CounterBuff {
		{ revivePersists = true; }
	}

	//Save Food gives a ration every 6 meals (4 at +2). Do While Eating stops the water gun's cooldown for 5 turns (8 at +2).
	public static void onFoodEaten( Hero hero ){
		if (hero.hasTalent(Talent.SAVEFOOD)){
			SaveFoodCounter c = Buff.count(hero, SaveFoodCounter.class, 1);
			int need = hero.pointsInTalent(Talent.SAVEFOOD) >= 2 ? 4 : 6;
			if (c.count() >= need){
				c.detach();
				Food food = new Food();
				if (!food.collect()) Dungeon.level.drop(food, hero.pos).sprite.drop();
			}
		}
		if (hero.hasTalent(Talent.DO_WHILE_EATING)){
			Buff.affect(hero, HighPressureWaterGun.ImmunityWaterGunCharge.class, hero.pointsInTalent(Talent.DO_WHILE_EATING) >= 2 ? 8 : 5);
			Buff.detach(hero, HighPressureWaterGun.WaterGunCharge.class);
		}
	}

	//Experience Increase, 15% more experience, 20% at +2
	public static int earnExp( Hero hero, int exp ){
		if (hero == null || !hero.hasTalent(Talent.EXPERIENCE_INCREASE)) return exp;
		return Math.round(exp * (hero.pointsInTalent(Talent.EXPERIENCE_INCREASE) >= 2 ? 1.2f : 1.15f));
	}

	//Echo of the Hose +3 adds 50% to the base move speed
	public static float speed( Hero hero, float speed ){
		if (hero.subClass == HeroSubClass.HEAVYGUNNER && hero.pointsInTalent(Talent.ECHO_OF_HOSE) >= 3) speed += 0.5f;
		return speed;
	}

	//Stun makes every attack take half again as long. Echo of the Hose +2 adds 50% to the base attack speed.
	public static float attackDelay( Char ch, float delay ){
		if (ch.buff(Stun.class) != null) delay *= 1.5f;
		if (ch instanceof Hero && ((Hero) ch).subClass == HeroSubClass.HEAVYGUNNER
				&& ((Hero) ch).pointsInTalent(Talent.ECHO_OF_HOSE) >= 2 && delay > 0){
			delay = delay / (1f + 0.5f * delay);
		}
		return delay;
	}

	//Echo of the Hose, every broken level of the water gun adds 1 to 4 health
	public static int bonusHT( Hero hero ){
		if (hero.subClass != HeroSubClass.HEAVYGUNNER) return 0;
		int pts = hero.pointsInTalent(Talent.ECHO_OF_HOSE);
		if (pts == 0) return 0;
		HighPressureWaterGun gun = gun(hero);
		return gun == null ? 0 : gun.getShatter_lvl() * pts;
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.ECHO_OF_HOSE) hero.updateHT(true);
	}

	//Water Gun Defence, the worn armor is 1 or 2 levels higher while the water gun cools down
	public static int armorBonus( Hero hero, Armor armor ){
		if (hero == null || armor != hero.belongings.armor()) return 0;
		if (hero.buff(HighPressureWaterGun.WaterGunCharge.class) == null) return 0;
		return hero.pointsInTalent(Talent.WATER_GUN_DEFENCE);
	}

	//Water Gun Attack, worn rings are 1 to 3 levels higher while the water gun is ready
	public static int ringBonus( Ring ring ){
		Hero h = hero();
		if (h == null || !h.hasTalent(Talent.WATER_GUN_ATTACK)) return 0;
		if (h.belongings.ring() != ring && h.belongings.misc() != ring) return 0;
		if (h.buff(HighPressureWaterGun.WaterGunCharge.class) != null) return 0;
		return h.pointsInTalent(Talent.WATER_GUN_ATTACK);
	}

	//Sacrifice the Hose. A Heavy Gunner who takes a killing blow lives on, with 1 health (losing a water gun level),
	//10% or 40%, and the water gun breaks a little more. Six breaks and it can save him no longer.
	public static boolean sacrificeHose( Char ch ){
		if (!(ch instanceof Hero) || ch != hero()) return false;
		Hero h = (Hero) ch;
		if (h.subClass != HeroSubClass.HEAVYGUNNER || !h.hasTalent(Talent.SACRIFICE_HOSE)) return false;
		HighPressureWaterGun gun = gun(h);
		if (gun == null || gun.getShatter_lvl() >= 6) return false;
		int pts = h.pointsInTalent(Talent.SACRIFICE_HOSE);
		int hp = 1;
		if (pts >= 3) hp = (int)(h.HT * 0.4f);
		else if (pts == 2) hp = (int)(h.HT * 0.1f);
		else gun.degrade_hone();
		gun.add_shatter_lvl();
		h.HP = Math.max(1, hp);
		if (h.sprite != null) h.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, Messages.get(HighPressureWaterGun.class, "sacrificed"));
		return true;
	}

	//Moisture Bomb. Loot of a monster that dies over a chasm lands on a cell beside it, 80% of the time at +1.
	public static int lootCell( Mob mob ){
		int pos = mob.pos;
		Hero h = hero();
		if (h == null || !h.hasTalent(Talent.MOISTURE_BOMB) || Dungeon.level == null || !Dungeon.level.pit[pos]) return pos;
		if (h.pointsInTalent(Talent.MOISTURE_BOMB) == 1 && Random.Int(10) > 7) return pos;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int dir : PathFinder.CIRCLE4){
			int c = pos + dir;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && !Dungeon.level.pit[c] && Actor.findChar(c) == null) cells.add(c);
		}
		return cells.isEmpty() ? pos : Random.element(cells);
	}

	//Get Ready. On a new floor, +1 maps the whole floor if it has no chasm, +2 marks every chasm if it has one.
	public static void onDescend( Hero hero ){
		if (hero == null || !hero.hasTalent(Talent.GET_READY) || Dungeon.level == null) return;
		boolean hasChasm = false;
		for (int i = 0; i < Dungeon.level.length(); i++){
			if (Dungeon.level.pit[i]) { hasChasm = true; break; }
		}
		if (hero.pointsInTalent(Talent.GET_READY) == 1){
			if (hasChasm) return;
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (!Dungeon.level.discoverable[i]) continue;
				Dungeon.level.mapped[i] = true;
				int terr = Dungeon.level.map[i];
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0){
					Dungeon.level.discover(i);
					if (Dungeon.level.heroFOV[i]) GameScene.discoverTile(i, terr);
				}
			}
			GameScene.updateFog();
			GLog.p(Messages.get(Talent.class, "get_ready_mapped"));
		} else if (hasChasm){
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (Dungeon.level.pit[i]) Dungeon.level.mapped[i] = true;
			}
			GameScene.updateFog();
			GLog.p(Messages.get(Talent.class, "get_ready_chasms"));
		}
	}
}
