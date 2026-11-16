package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MirrorWraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.BasisWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.CircularTriWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.FluidTriWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.ThermalTriWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.tcpd.TriWand;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimescaleBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;

//The original Too Cruel Pixel Dungeon by juh9870 (1.1.0), before Trials. Only the modifiers
//Trials left out are here, the rest are Too Cruel Pixel Dungeon Trials modes (TooCruel.java).
public class TooCruelOld {

	public static final String MOD = "Too Cruel Pixel Dungeon";

	public static final String NATURE_WANDS   = "tco_nature_wands";
	public static final String MIRROR_OF_RAGE = "tco_mirror_of_rage";
	public static final String NO_REST        = "tco_no_rest";

	//Ain't No Rest For the Wicked, every weapon curse rolls from these instead of Shattered's
	public static final Class<?>[] BETTER_CURSES = new Class<?>[]{
			Abyssal.class, BetterDisplacing.class,
			BetterWayward.class, Catastrophic.class, Destabilizing.class,
			Erratic.class, Legendary.class, Possessed.class,
			Reborn.class, Sapping.class, Sawing.class,
			Temporal.class, Timebending.class, Trapping.class,
			Universal.class, Wide.class, Zealot.class,
	};

	public static final Class<?>[] TRI_WANDS = { ThermalTriWand.class, FluidTriWand.class, CircularTriWand.class };

	//called once from GameModes while it lists its modes
	public static void register(){
		GameModes.register(NATURE_WANDS, MOD, 1, null);
		GameModes.register(MIRROR_OF_RAGE, MOD, 1, null);
		GameModes.register(NO_REST, MOD, 1, null);
	}

	public static boolean noRest(){
		return GameModes.on(NO_REST);
	}

	//Weapon.Enchantment.randomCurse, with No Rest on. The mod picked evenly from its list
	public static Weapon.Enchantment randomCurse( Collection<? extends Class<?>> toIgnore ){
		ArrayList<Class<?>> list = new ArrayList<>( Arrays.asList( BETTER_CURSES ) );
		list.removeAll( toIgnore );
		if (list.isEmpty()) return Weapon.Enchantment.random();
		return (Weapon.Enchantment) Reflection.newInstance( Random.element( list ) );
	}

	//Weapon.activate and Weapon.enchant, curses that keep a buff on the one holding the weapon
	public static void activate( Weapon.Enchantment e, Char ch ){
		if (e instanceof ChallengedCurse && ch != null) ((ChallengedCurse) e).activate( ch );
	}

	public static void deactivate( Weapon.Enchantment e, Char ch ){
		if (e instanceof ChallengedCurse && ch != null) ((ChallengedCurse) e).deactivate( ch );
	}

	//Weapon.delayFactor, Erratic makes a weapon quicker the fewer targets are in sight
	public static float delayFactor( Weapon w, Char owner ){
		if (!(w.getEnchant() instanceof ChallengedCurse) || owner == null) return 1f;
		if (w instanceof MissileWeapon) return Erratic.missileDelayMultiplier( owner, (MissileWeapon) w );
		return Erratic.delayMultiplier( owner, w );
	}

	//MissileWeapon.throwPos, an Erratic thrown weapon flies at a random target in sight
	public static int throwPos( MissileWeapon w, Hero user, int dst ){
		if (!(w.getEnchant() instanceof ChallengedCurse) || !w.hasEnchant( Erratic.class, user )) return dst;
		boolean projecting = w.hasEnchant( Projecting.class, user );
		Set<Char> targets = ChallengedCurse.getValidTargetsInFov( user, ( ch ) -> ChallengedCurse.targetValid( user, ch.pos, projecting ) );
		return targets.isEmpty() ? dst : Random.element( targets ).pos;
	}

	//Hero.actAttack, an Erratic melee weapon hits a random enemy in reach
	public static Char switchEnemy( Hero hero, Char target ){
		KindOfWeapon w = hero.belongings.weapon();
		if (!(w instanceof Weapon) || !(((Weapon) w).getEnchant() instanceof ChallengedCurse)) return target;
		return Erratic.switchEnemy( hero, target );
	}

	//Hero.act, Possessed swings on its own and Zealot takes over after a kill. True when the hero
	//already spent its turn, so it must not wait for the player
	public static boolean heroAct( Hero hero ){
		KindOfWeapon w = hero.belongings.weapon;
		boolean possessed = w instanceof Weapon && ((Weapon) w).hasEnchant( Possessed.class, hero );
		boolean zealot = hero.buff( Zealot.ZealotBuff.class ) != null;
		if (!possessed && !zealot) return false;
		if (possessed) {
			HeroAction a = Possessed.heroAct( hero );
			if (a != null) hero.curAction = a;
		}
		if (hero.curAction == null && zealot) return Zealot.randomAction( hero );
		return false;
	}

	//Hero.handle, the hero ignores the player while Zealot is in charge
	public static boolean outOfControl( Hero hero ){
		return hero.buff( Zealot.ZealotBuff.class ) != null;
	}

	//Hero.STR, Legendary weighs on every other piece of gear
	public static int strBonus( Hero hero ){
		return Legendary.strBonus( hero );
	}

	//Weapon.accuracyFactor, Wayward from No Rest never hits unless the target cannot dodge
	public static boolean neverHits( Weapon w, Char owner ){
		return w.getEnchant() instanceof ChallengedCurse && w.hasEnchant( BetterWayward.class, owner );
	}

	//Char.spend, Timebending's bent time speeds up and slows down whoever carries it
	public static float timeScale( Char ch ){
		float s = 1f;
		for (TimescaleBuff b : ch.buffs( TimescaleBuff.class )) s *= b.speedFactor();
		return s;
	}

	//Generator.random, with Nature Wands half of all wands are basis wands. In the mod the basis
	//wand had a weight of 44 next to the 44 of all other wands
	public static Item basisWandInstead( Generator.Category cat ){
		if (cat != Generator.Category.WAND || !GameModes.on(NATURE_WANDS)) return null;
		if (Random.Int(2) != 0) return null;
		return new BasisWand().random();
	}

	//Wandmaker, his two rewards are tri wands
	public static Wand questWand( Wand other ){
		if (!GameModes.on(NATURE_WANDS)) return null;
		Class<?> c;
		do {
			c = Random.element(TRI_WANDS);
		} while (other != null && other.getClass() == c);
		Wand w = (Wand) Reflection.newInstance(c);
		w.cursed = false;
		w.upgrade();
		return w;
	}

	//Mob.die, a third of slain enemies leave a Mirror Wraith behind
	public static void mobDied( Mob mob ){

		if (!GameModes.on(MIRROR_OF_RAGE)) return;
		if (mob instanceof MirrorWraith || mob instanceof NPC || mob.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) return;
		if (Dungeon.hero == null || Dungeon.level == null || Random.Int(3) != 0) return;
		if (MirrorWraith.spawnAt(mob.pos, 0) != null) Sample.INSTANCE.play(Assets.Sounds.CURSED);
	}

	public static boolean isTriWand( Item item ){
		return item instanceof TriWand || item instanceof BasisWand;
	}
}
