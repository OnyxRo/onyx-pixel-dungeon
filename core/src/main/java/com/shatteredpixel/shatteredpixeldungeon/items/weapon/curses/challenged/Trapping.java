package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashSet;
import java.util.Set;

public class Trapping extends ChallengedCurse {
	private static final ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x000000 );

	private static final float CHANCE = 0.25f;

	@Override
	public boolean curse() {
		return true;
	}

	//empty floor with no trap, the mod's Level.canPlaceTrap and hasActiveTrap
	private static boolean canPlaceTrap( int pos ) {
		int t = Dungeon.level.map[pos];
		return (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.EMBERS)
				&& Dungeon.level.traps.get( pos ) == null && Actor.findChar( pos ) == null
				&& Dungeon.level.heaps.get( pos ) == null;
	}

	//the mod drew from every trap and swapped the deadly ones for milder ones early on, this keeps to that
	private static Trap randomTrap() {
		java.util.ArrayList<Class<? extends Trap>> c = new java.util.ArrayList<>( java.util.Arrays.asList(
				AlarmTrap.class, BurningTrap.class, ChillingTrap.class, ConfusionTrap.class, FlockTrap.class,
				OozeTrap.class, PoisonDartTrap.class, ShockingTrap.class, TeleportationTrap.class, ToxicTrap.class,
				GrippingTrap.class, WornDartTrap.class ) );
		if ( Dungeon.depth > 5 ) c.addAll( java.util.Arrays.asList( BlazingTrap.class, FrostTrap.class, StormTrap.class,
				CorrosionTrap.class, RockfallTrap.class, WarpingTrap.class, GuardianTrap.class, SummoningTrap.class ) );
		if ( Dungeon.depth > 10 ) c.addAll( java.util.Arrays.asList( DisintegrationTrap.class, DistortionTrap.class ) );
		if ( Dungeon.depth > 15 ) c.add( GrimTrap.class );
		return Reflection.newInstance( Random.element( c ) );
	}

	//sets the new trap off two turns later, the mod's Trap.TrapTrigger. Not saved, a trap left behind stays a trap
	public static class Spring extends Actor {
		{
			actPriority = BUFF_PRIO;
		}
		int pos;

		@Override
		protected boolean act() {
			Actor.remove( this );
			Trap t = Dungeon.level == null ? null : Dungeon.level.traps.get( pos );
			if ( t != null && t.active ) {
				t.reveal();
				t.trigger();
			}
			return true;
		}
	}


	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		if ( Random.Float() < CHANCE * procChanceMultiplier( attacker ) ) {
			Set<Integer> validCells = new HashSet<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				int pos = defender.pos + i;
				if ( Dungeon.level.insideMap( pos ) && canPlaceTrap( pos ) ) {
					validCells.add( pos );
				}
			}
			if ( validCells.size() > 0 ) {
				int target = Random.element( validCells );
				Trap t = randomTrap();
				Dungeon.level.setTrap( t, target );
				Dungeon.level.map[target] = t.visible ? Terrain.TRAP : Terrain.SECRET_TRAP;
				if ( t.canBeHidden ) {
					t.hide();
					Dungeon.level.map[target] = Terrain.SECRET_TRAP;
				}
				GameScene.updateMap( target );
				Spring s = new Spring();
				s.pos = target;
				Actor.addDelayed( s, 2f );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}