package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.blobs.DemonicFlame;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.mobs.GoldenSkeleton;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.mobs.stronger.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.GoldenRation;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.armor.glyphs.Vitality;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.artifacts.Spectronomicon;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.food.RyeBread;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.food.WheatBread;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.trinkets.WoodenSpoon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashMap;

//Expanded SPD. Its "Talented enemies" challenge (the mod showed it as coming soon and never swapped
//the monsters in) as a game mode. Every regular monster is replaced by its talented version,
//same stats, one extra ability each.
public class ExpandedPD {

	public static final String MOD = "Expanded Pixel Dungeon";
	public static final String TALENTED = "expanded_talented";

	public static final HashMap<Class<? extends Mob>, Class<? extends Mob>> STRONG = new HashMap<>();
	static {
		STRONG.put(Rat.class, StrongRat.class);
		STRONG.put(Snake.class, StrongSnake.class);
		STRONG.put(Gnoll.class, StrongGnoll.class);
		STRONG.put(Swarm.class, StrongSwarm.class);
		STRONG.put(Crab.class, StrongCrab.class);
		STRONG.put(Slime.class, StrongSlime.class);
		STRONG.put(Skeleton.class, StrongSkeleton.class);
		STRONG.put(Thief.class, StrongThief.class);
		STRONG.put(Guard.class, StrongGuard.class);
		STRONG.put(Brute.class, StrongBrute.class);
		STRONG.put(Shaman.RedShaman.class, StrongShaman.RedShaman.class);
		STRONG.put(Shaman.BlueShaman.class, StrongShaman.BlueShaman.class);
		STRONG.put(Shaman.PurpleShaman.class, StrongShaman.PurpleShaman.class);
		STRONG.put(DM200.class, StrongDM200.class);
		STRONG.put(Ghoul.class, StrongGhoul.class);
		STRONG.put(Elemental.FireElemental.class, StrongElemental.StrongFireElemental.class);
		STRONG.put(Elemental.FrostElemental.class, StrongElemental.StrongFrostElemental.class);
		STRONG.put(Elemental.ShockElemental.class, StrongElemental.StrongShockElemental.class);
		STRONG.put(Monk.class, StrongMonk.class);
		STRONG.put(Warlock.class, StrongWarlock.class);
		STRONG.put(Golem.class, StrongGolem.class);
		STRONG.put(RipperDemon.class, StrongRipperDemon.class);
		STRONG.put(Eye.class, StrongEye.class);
	}

	public static void register(){
		GameModes.register(TALENTED, MOD, 1, null);
	}

	public static boolean talented(){
		return GameModes.on(TALENTED);
	}

	//called on each fresh spawn rotation
	public static void adjust( ArrayList<Class<? extends Mob>> rotation ){
		if (ModsUnlock.locked()) return;
		for (int i = 0; i < rotation.size(); i++){
			Class<? extends Mob> cl = rotation.get(i);
			//the golden skeleton, Expanded's rare prison skeleton, one in fifty like Shattered's other rare alts
			if (cl == Skeleton.class && Random.Float() < 1/50f * RatSkull.exoticChanceMultiplier()){
				rotation.set(i, GoldenSkeleton.class);
				continue;
			}
			if (!talented()) continue;
			Class<? extends Mob> strong = STRONG.get(cl);
			if (strong != null) rotation.set(i, strong);
		}
	}

	public static Piranha piranha( Piranha normal ){
		return talented() && normal.getClass() == Piranha.class ? new StrongPiranha() : normal;
	}

	public static Statue statue( Statue normal ){
		return talented() && normal.getClass() == Statue.class ? new StrongStatue() : normal;
	}

	//Char hooks for the talented enemies' buffs, each is a no-op unless one of their buffs is on the character

	public static float attackDamage( Char attacker, Char enemy, float dmg ){
		if (attacker.buff(DemonicFire.class) != null && Char.hasProp(attacker, Char.Property.DEMONIC)
				&& !Char.hasProp(enemy, Char.Property.DEMONIC)){
			DemonicFlame.burn(enemy);
		}
		Ferocity ferocity = attacker.buff(Ferocity.class);
		if (ferocity != null) dmg = ferocity.proc(dmg);
		Frenzy frenzy = attacker.buff(Frenzy.class);
		if (frenzy != null) dmg = frenzy.proc(dmg);
		if (attacker.buff(ShamanBlessing.Red.class) != null) dmg *= 1.34f;
		return dmg;
	}

	public static float takenFactor( Char enemy ){
		return enemy.buff(Vulnerable.class) == null && enemy.buff(ShamanBlessing.Blue.class) != null ? 0.67f : 1f;
	}

	public static float rollFactor( Char ch ){
		return ch.buff(ShamanBlessing.Purple.class) != null ? 1.2f : 1f;
	}

	public static float speedFactor( Char ch ){
		return ch.buff(Sticky.class) != null ? 0.5f : 1f;
	}

	public static float timeFactor( Char ch ){
		SwarmPoison p = ch.buff(SwarmPoison.class);
		if (p == null || ch.buff(Slow.class) != null || ch.buff(Chill.class) != null) return 1f;
		return p.stage() >= SwarmPoison.STAGE_3 ? p.speedFactor() : 1f;
	}

	public static DemonSpawner spawner(){
		return talented() ? new StrongDemonSpawner() : new DemonSpawner();
	}

	//batch 2, the wooden spoon foods, vitality glyph and Spectronomicon. Every hook is a no-op in a locked copy.

	//true while the hero carries the wooden spoon, which turns normal food into the mod's foods
	public static boolean spoon(){
		return !ModsUnlock.locked() && WoodenSpoon.foodEffectAmplifier() != -1;
	}

	//swaps a food class rolled by the item generator or a monster drop for one of the spoon's foods.
	//The mod gave golden rations through its lucky coin rework, which is left out, so a spoon turns one ration in ten into one.
	public static Class<?> foodVariant( Class<?> cls ){
		if (!spoon() || !WoodenSpoon.foodToVariant.containsKey(cls)) return cls;
		if (cls == Food.class && Random.Int(10) == 0) return GoldenRation.class;
		return Random.element(WoodenSpoon.foodToVariant.get(cls));
	}

	//the same for a food that is already made (shop rations, berries, cooked meat, recipe results)
	public static Food food( Food f ){
		if (!spoon() || !WoodenSpoon.foodToVariant.containsKey(f.getClass())) return f;
		Food v = Reflection.newInstance(Random.element(WoodenSpoon.foodToVariant.get(f.getClass())));
		if (v == null) return f;
		v.quantity(f.quantity());
		return v;
	}

	//meat pies also take the spoon's breads in place of a ration
	public static boolean isBread( Item item ){
		return !ModsUnlock.locked() && (item instanceof WheatBread || item instanceof RyeBread);
	}

	//after a hit lands, vitality's retained health heals the attacker
	public static void afterHit( Char attacker, int effectiveDamage ){
		if (ModsUnlock.locked()) return;
		Vitality.RetainedVitality v = attacker.buff(Vitality.RetainedVitality.class);
		if (v != null) v.proc(effectiveDamage);
	}

	//brie tart and the two breads lower damage taken
	public static int defense( Char ch, int damage ){
		if (ModsUnlock.locked()) return damage;
		WellFed wellFed = ch.buff(WellFed.class);
		if (wellFed != null) damage = Math.max(0, damage - wellFed.tarteDeBryBuff);
		WheatBread.CarbohydrateRush wheat = ch.buff(WheatBread.CarbohydrateRush.class);
		if (wheat != null) damage = wheat.absorb(damage);
		RyeBread.CarbohydrateRush rye = ch.buff(RyeBread.CarbohydrateRush.class);
		if (rye != null) damage = rye.absorb(damage);
		return damage;
	}

	//hunter's sandwich adds damage to the hero's hits
	public static int heroDamage( Hero hero, int dmg ){
		if (ModsUnlock.locked()) return dmg;
		WellFed wellFed = hero.buff(WellFed.class);
		return wellFed != null ? dmg + wellFed.hunterSandwichBuff : dmg;
	}

	//extra max health from the spoon's foods
	public static int bonusHT( Hero hero ){
		if (ModsUnlock.locked()) return 0;
		FoodHtBoost b = hero.buff(FoodHtBoost.class);
		return b != null ? b.boost() : 0;
	}

	//a cursed, equipped Spectronomicon turns off the hero's enchantments and glyphs
	public static boolean bookCurse( Char ch ){
		return !ModsUnlock.locked() && Spectronomicon.curseProc(ch);
	}

	//how much max health the hero gave up at soul pact rooms
	public static int soulPact( Hero hero ){
		if (ModsUnlock.locked()) return 0;
		com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs.SoulPact p = hero.buff(com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs.SoulPact.class);
		return p != null ? p.value() : 0;
	}

	//a soul pact room for the floor being built, or null. Main dungeon only.
	public static com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room soulPactRoom(){
		if (ModsUnlock.locked() || Dungeon.branch != 0) return null;
		return com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom.pactForFloor(Dungeon.depth);
	}

	//after each new floor of the main dungeon the pact chance grows, more after a boss floor (the mod's Dungeon.newLevel)
	public static void afterNewLevel(){
		if (ModsUnlock.locked() || Dungeon.branch != 0) return;
		int d = Dungeon.depth;
		if (d == 1){
			com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom.addPactChance(1);
		} else if (d > 4){
			com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom.addPactChance(d % 5 == 0
					? com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom.BOSS_CHANCE_INCREASE
					: com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom.REGULAR_CHANCE_INCREASE);
		}
	}
}
