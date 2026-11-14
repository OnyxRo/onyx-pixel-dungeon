/*
 * Onyx's Pixel Dungeon
 * Scorched PD's Troll, ported (2026-11-14). The mod wrote these hooks inline in Hero, Talent and the items,
 * here each is one static method so the touchpoints stay one line each.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollAnvil;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollEncourage;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollGeomancy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollHammer;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollJump;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollSkin;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.trollhero.CapeAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ForgeHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAnvil;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ScorchedTroll {

	public static final String AC_REFORGE = "REFORGE";

	public static void init( Hero hero ){
		(hero.belongings.weapon = new ForgeHammer()).identify();
		new ScrollOfUpgrade().identify();
		new PotionOfHaste().identify();
	}

	private static boolean isTroll( Hero hero ){
		return hero != null && hero.heroClass == HeroClass.TROLL;
	}

	//Armored Troll, more armor while a bark or stone skin is up
	public static int drBonus( Hero hero ){
		if (hero.hasTalent(Talent.ARMORED_TROLL)
				&& (hero.buff(Barkskin.class) != null
				|| hero.buff(Earthroot.Armor.class) != null
				|| hero.buff(ArcaneArmor.class) != null
				|| hero.buff(WandOfLivingEarth.RockArmor.class) != null)){
			return hero.pointsInTalent(Talent.ARMORED_TROLL) == 2 ? 3 : 1;
		}
		return 0;
	}

	//the Troll is too big for doors and narrow halls
	public static float speed( Hero hero, float speed ){
		if (isTroll(hero) && Dungeon.level != null && hero.pos >= 0 && hero.pos < Dungeon.level.length()){
			int t = Dungeon.level.map[hero.pos];
			if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || !Dungeon.level.openSpace[hero.pos]){
				speed *= 0.5f;
			}
		}
		return speed;
	}

	public static void onHeroTurn( Hero hero ){
		TrollGeomancy geomancy = hero.buff(TrollGeomancy.class);
		if (geomancy != null) geomancy.setStep(hero.pos);
	}

	//the Geomancer gathers stacks walking beside walls
	public static void onStep( Hero hero, int step ){
		if (!hero.subClass.is(HeroSubClass.GEOMANCER)) return;
		boolean wall = false;
		for (int n : PathFinder.NEIGHBOURS8){
			int w = step + n;
			if (w >= 0 && w < Dungeon.level.length() && Dungeon.level.solid[w]
					&& (Dungeon.level.map[w] == Terrain.WALL_DECO || Dungeon.level.map[w] == Terrain.WALL)){
				wall = true;
			}
		}
		TrollGeomancy geomancy = hero.buff(TrollGeomancy.class);
		if (geomancy != null) geomancy.setStep(step);
		if (wall) Buff.affect(hero, TrollGeomancy.class).gainStack();
	}

	//Encouraging Meal, Marks-Troll and the Warsmith's hammer
	public static int attackProc( Hero hero, Char enemy, int dmg ){
		KindOfWeapon wep = hero.belongings.attackingWeapon();
		boolean unarmedForce = wep == null && RingOfForce.getBuffedBonus(hero, RingOfForce.Force.class) > 0;

		TrollEncourage encourage = hero.buff(TrollEncourage.class);
		if (encourage != null && (wep instanceof MeleeWeapon || wep instanceof MissileWeapon || unarmedForce)){
			dmg += encourage.dmgBoost;
			encourage.left--;
			if (encourage.left <= 0) encourage.detach();
		}

		if (hero.hasTalent(Talent.MARKSTROLL) && hero.buff(MarksTrollCooldown.class) == null
				&& wep instanceof MissileWeapon && !Dungeon.level.adjacent(hero.pos, enemy.pos)){
			Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1f, 0.4f);
			Buff.affect(hero, MarksTrollCooldown.class, marksCooldown(hero));
			Buff.affect(enemy, Paralysis.class, 3f);
		}

		if (hero.subClass.is(HeroSubClass.WARSMITH) && dmg >= 1 && (wep instanceof MeleeWeapon || unarmedForce)){
			TrollHammer hammer = hero.buff(TrollHammer.class);
			if (hammer == null){
				Buff.affect(hero, TrollHammer.class).set(3);
			} else {
				if (hammer.getBoost() == 9) Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1f, 0.4f);
				if (hammer.getBoost() >= 10){
					CellEmitter.get(enemy.pos).burst(Speck.factory(Speck.FORGE), 10);
					Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1f, 0.8f);
					if (Camera.main != null) Camera.main.shake(3, 0.5f);
					hammer.detach();
				} else {
					hammer.hit();
				}
			}
		}
		return dmg;
	}

	private static float marksCooldown( Hero hero ){
		return 10 - (hero.pointsInTalent(Talent.MARKSTROLL) == 2 ? 4 : 0);
	}

	//the Warsmith's anvil, every tenth hit taken bursts out at everything nearby
	public static int defenseProc( Hero hero, Char enemy, int damage ){
		if (damage <= 0 || !hero.subClass.is(HeroSubClass.WARSMITH)) return damage;
		TrollAnvil anvil = hero.buff(TrollAnvil.class);
		if (anvil == null){
			Buff.affect(hero, TrollAnvil.class).set(3);
			return damage;
		}
		if (anvil.getDrBoost() == 9) Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1f, 0.4f);
		if (anvil.getDrBoost() >= 10){
			for (int n : PathFinder.NEIGHBOURS8){
				Char ch = Actor.findChar(hero.pos + n);
				if (ch != null && ch.isAlive() && ch != hero && ch.alignment != hero.alignment){
					ch.damage(damage, hero);
					WandOfBlastWave.BlastWave.blast(hero.pos);
					if (Camera.main != null) Camera.main.shake(3, 0.5f);
					Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1f, 0.8f);
					if (hero.pointsInTalent(Talent.CRUCIBLE) >= 2){
						Buff.affect(ch, Burning.class).reignite(ch);
					}
				}
			}
			anvil.detach();
		} else {
			anvil.hit();
		}
		return damage;
	}

	public static boolean isImmune( Hero hero, Class effect ){
		return effect == Burning.class && hero.hasTalent(Talent.CRUCIBLE);
	}

	//before the hit lands. Cape of Thorns ability, Regeneration timer, the anvil's armor
	public static int damageTaken( Hero hero, int dmg, Object src ){
		CapeAbility.CapeAbilityTracker cape = hero.buff(CapeAbility.CapeAbilityTracker.class);
		if (cape != null){
			if (hero.hasTalent(Talent.CAPE_OF_VICTORIOUS)) cape.extend(hero.pointsInTalent(Talent.CAPE_OF_VICTORIOUS));
			dmg = cape.proc(dmg, src instanceof Char ? (Char) src : null, hero);
		}
		if (hero.hasTalent(Talent.REGENERATION)){
			Buff.detach(hero, TrollRegeneration.class);
			Buff.affect(hero, TrollRegeneration.class, hero.pointsInTalent(Talent.REGENERATION) == 2 ? 3f : 5f);
		}
		TrollAnvil anvil = hero.buff(TrollAnvil.class);
		if (anvil != null){
			dmg = Math.max(0, (int)(dmg - 0.4f * anvil.getDrBoost()));
		}
		return dmg;
	}

	//who hit the hero. A monster itself, or a bolt class written inside a monster class (Warlock.DarkBolt)
	private static Char attackerOf( Hero hero, Object src ){
		if (src instanceof Char) return (Char) src;
		if (src == null || Dungeon.level == null) return null;
		Class<?> outer = src.getClass().getEnclosingClass();
		while (outer != null && !Mob.class.isAssignableFrom(outer)) outer = outer.getEnclosingClass();
		if (outer == null) return null;
		Char best = null;
		for (Mob m : Dungeon.level.mobs){
			if (outer.isInstance(m) && (best == null
					|| Dungeon.level.distance(hero.pos, m.pos) < Dungeon.level.distance(hero.pos, best.pos))){
				best = m;
			}
		}
		return best;
	}

	//after the hit. The Troll's stone skin from monster damage, and Boulder is Coming on ranged hits
	public static void afterDamage( Hero hero, int dmg, Object src ){
		if (src == null || dmg <= 0) return;
		Char attacker = attackerOf(hero, src);

		if (isTroll(hero) && (src instanceof Mob || src instanceof Shocking || (attacker instanceof Mob && !(src instanceof Char)))){
			int toSH = Math.round(dmg * 0.3f);
			TrollGeomancy geomancy = hero.buff(TrollGeomancy.class);
			if (geomancy != null){
				if (geomancy.stacks() >= 9) toSH = Math.round(dmg * 0.8f);
				else if (geomancy.stacks() >= 6) toSH = Math.round(dmg * 0.6f);
				else if (geomancy.stacks() >= 3) toSH = Math.round(dmg * 0.4f);
			}
			if (toSH > 0){
				if (hero.shielding() <= 0) Buff.affect(hero, TrollSkin.class).setShield(toSH);
				else Buff.affect(hero, TrollSkin.class).incShield(toSH);
			}
		}

		if (attacker != null && hero.isAlive() && hero.hasTalent(Talent.BOULDER_IS_COMING)
				&& attacker.isAlive() && attacker.pos >= 0
				&& hero.fieldOfView != null && hero.fieldOfView[attacker.pos]
				&& hero.buff(BoulderIsComingCooldown.class) == null
				&& Dungeon.level.distance(hero.pos, attacker.pos) > 1
				&& Random.Float() < 0.33f * hero.pointsInTalent(Talent.BOULDER_IS_COMING)){
			if (attacker.buff(TrollJump.class) == null) Buff.affect(attacker, TrollJump.class).setJump(2f);
			if (hero.buff(TrollJump.class) == null) Buff.affect(hero, TrollJump.class).setJump(2f);
		}
	}

	public static void onFoodEaten( Hero hero ){
		if (hero.hasTalent(Talent.ENCOURAGING_MEAL)){
			//2/3 bonus melee and thrown damage for the next 3 attacks
			Buff.affect(hero, TrollEncourage.class).set(1 + hero.pointsInTalent(Talent.ENCOURAGING_MEAL), 3);
		}
		if (hero.hasTalent(Talent.SC_CLEANSING_MEAL)){
			for (Buff b : hero.buffs()){
				if (b.type == Buff.buffType.NEGATIVE && !(b instanceof Corruption || b instanceof Hunger)) b.detach();
			}
			if (hero.pointsInTalent(Talent.SC_CLEANSING_MEAL) == 2) purify(hero.pos);
		}
	}

	//the mod's PotionOfPurity.purify, clears gases next to the hero
	private static void purify( int cell ){
		for (Class c : new BlobImmunity().immunities()){
			Blob b = Dungeon.level.blobs.get(c);
			if (b == null || b.volume <= 0) continue;
			for (int i : PathFinder.NEIGHBOURS9){
				int p = cell + i;
				if (p < 0 || p >= Dungeon.level.length() || Dungeon.level.solid[p]) continue;
				int v = b.cur[p];
				if (v > 0){
					b.clear(p);
					b.cur[p] = 0;
					b.volume -= v;
				}
				if (Dungeon.level.heroFOV[p]) CellEmitter.get(p).burst(Speck.factory(Speck.DISCOVER), 2);
			}
		}
	}

	public static boolean quickMeal( Hero hero ){
		return hero != null && hero.hasTalent(Talent.ENCOURAGING_MEAL);
	}

	public static void onItemIdentified( Hero hero ){
		if (hero != null && hero.hasTalent(Talent.TESTED_STAMINA)){
			Buff.affect(hero, Stamina.class, hero.pointsInTalent(Talent.TESTED_STAMINA) == 2 ? 10f : 6f);
		}
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.UPGRADE_MASTERY && hero.pointsInTalent(Talent.UPGRADE_MASTERY) == 3){
			if (hero.buff(UpgradeMasterTracker.class) == null) Buff.affect(hero, UpgradeMasterTracker.class);
		}
		if (talent == Talent.MINT_MASTER){
			int[] gold = {0, 3000, 5000, 7500};
			new Gold().quantity(gold[Math.min(3, hero.pointsInTalent(Talent.MINT_MASTER))]).doPickUp(hero);
		}
	}

	//Industrious Hands
	public static float pickupDelay( float delay ){
		return Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.INDUSTRIOUS_HANDS) ? 0f : delay;
	}

	public static float equipTime( Hero hero, float time ){
		return hero != null && hero.pointsInTalent(Talent.INDUSTRIOUS_HANDS) == 2 ? 0f : time;
	}

	//Artisan's Intuition, upgrading an item you carry identifies it
	public static void onUpgrade( Item item ){
		Hero hero = Dungeon.hero;
		if (hero != null && hero.hasTalent(Talent.ARTISANS_INTUITION) && !item.isIdentified()
				&& hero.belongings.contains(item)){
			item.identify();
		}
	}

	//Upgrade Mastery. Upgrades strip curses, at 2 points they add a random enchantment or glyph.
	//Returns true when it handled the item, the caller then does the plain level up.
	public static boolean upgradeMastery( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.hasTalent(Talent.UPGRADE_MASTERY) || !hero.belongings.contains(item)) return false;
		if (item instanceof Weapon){
			Weapon w = (Weapon) item;
			if (w.hasCurseEnchant()) w.enchant(null);
			if (w.enchantment == null && hero.pointsInTalent(Talent.UPGRADE_MASTERY) >= 2) w.enchant(Weapon.Enchantment.random());
		} else if (item instanceof Armor){
			Armor a = (Armor) item;
			if (a.hasCurseGlyph()) a.inscribe(null);
			if (a.glyph == null && hero.pointsInTalent(Talent.UPGRADE_MASTERY) >= 2) a.inscribe(Armor.Glyph.random());
		} else {
			return false;
		}
		item.cursed = false;
		return true;
	}

	public static void addActions( Item item, Hero hero, ArrayList<String> actions ){
		if (hero != null && item.isUpgradable() && hero.pointsInTalent(Talent.UPGRADE_MASTERY) == 3
				&& hero.buff(UpgradeMasterTracker.class) != null){
			actions.add(AC_REFORGE);
		}
	}

	public static boolean doAction( Item item, Hero hero, String action ){
		if (!AC_REFORGE.equals(action)) return false;
		Game.runOnRenderThread(() -> GameScene.show(new WndAnvil(hero)));
		return true;
	}

	//the Warsmith's hammer raises the low end of melee damage
	public static int minDamage( Char owner, KindOfWeapon wep, int min ){
		if (owner == Dungeon.hero && wep instanceof MeleeWeapon){
			TrollHammer hammer = owner.buff(TrollHammer.class);
			if (hammer != null) return hammer.minBoost(wep);
		}
		return min;
	}

	public static int forceDamage( Hero hero, int dmg, int min, int max ){
		TrollHammer hammer = hero.buff(TrollHammer.class);
		if (hammer == null || hammer.getBoost() < 1) return dmg;
		if (hammer.getBoost() >= 10) return max;
		int modifier = (int)(0.1f * (max - min));
		int low = min + (min * modifier * (int)(0.5f * hammer.getBoost()));
		return Random.NormalIntRange(Math.min(low, max), max);
	}

	//Wand-Troll, wands gain levels while the hammer is charged, and casting spends the charge
	public static int wandBonus( Char user ){
		if (user == Dungeon.hero && user.buff(TrollHammer.class) != null) return Dungeon.hero.pointsInTalent(Talent.WANDTROLL);
		return 0;
	}

	public static void onWandUsed( Char user ){
		if (user != Dungeon.hero || user == null) return;
		TrollHammer hammer = user.buff(TrollHammer.class);
		if (hammer != null && Dungeon.hero.hasTalent(Talent.WANDTROLL) && hammer.getBoost() >= 1) hammer.spend(1);
	}

	//Arcanesmith, the hammer's charge raises enchantment chance
	public static float procChance( Char attacker, float multi ){
		if (attacker instanceof Hero && ((Hero) attacker).pointsInTalent(Talent.ARCANESMITH) >= 2){
			TrollHammer hammer = attacker.buff(TrollHammer.class);
			if (hammer != null){
				multi += 0.05f * hammer.boost;
				if (hammer.getBoost() >= 10 && ((Hero) attacker).pointsInTalent(Talent.ARCANESMITH) == 3) multi += 10f;
			}
		}
		return multi;
	}

	public static class BoulderIsComingCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0x8B5A2B); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 10f); }
		public String toString() { return Messages.get(this, "name"); }
		public String desc() { return Messages.get(this, "desc", dispTurns(visualcooldown())); }
	}

	public static class MarksTrollCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0xFFCF32); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / marksCooldown(Dungeon.hero)); }
		public String toString() { return Messages.get(this, "name"); }
		public String desc() { return Messages.get(this, "desc", dispTurns(visualcooldown())); }
	}

	//a plain Buff, the mod's FlavourBuff with no time ran out the turn it was given
	public static class UpgradeMasterTracker extends Buff {}

	public static class TrollRegeneration extends FlavourBuff {}
}
