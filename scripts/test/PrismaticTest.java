import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RingStatue;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfChanneling;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfSapping;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;

import java.util.Arrays;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PuzzleFloors;
import com.shatteredpixel.shatteredpixeldungeon.levels.PuzzleLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PressurePad;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FleecingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ResettingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AnyPushablePuzzleSheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PuzzleSheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import java.util.ArrayList;

//prismatic, checks Prismatic PD's two wands and its ring statue headlessly
public class PrismaticTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.contains( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "items." ) && !s.startsWith( "actors." );
	}

	static Mob ratNextTo( Hero hero ) {
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
				Rat r = new Rat();
				r.pos = c;
				r.HP = r.HT = 100000;
				Dungeon.level.mobs.add( r );
				Actor.add( r );
				r.sprite = TestBoot.sprite(); r.sprite.ch = r;
				return r;
			}
		}
		return null;
	}

	//builds a puzzle floor the way the sandbox does and puts the hero and its sheep into play
	static PuzzleLevel buildPuzzle( SpecialFloors.Entry e ) {
		Dungeon.sandboxSpecial = e.make;
		Dungeon.branch = 0;
		Level l = Dungeon.newLevel();
		Dungeon.level = l;
		Actor.clear();
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		hero.pos = l.entrance();
		Actor.add( hero );
		for (Mob m : l.mobs) {
			m.sprite = TestBoot.sprite(); m.sprite.ch = m;
			Actor.add( m );
		}
		return (PuzzleLevel) l;
	}

	static PuzzleLevel saveAndReload( PuzzleLevel l ) throws Exception {
		com.watabou.utils.Bundle b = new com.watabou.utils.Bundle();
		b.put( "level", l );
		java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
		com.watabou.utils.Bundle.write( b, out );
		com.watabou.utils.Bundle reread = com.watabou.utils.Bundle.read( new java.io.ByteArrayInputStream( out.toByteArray() ) );
		return (PuzzleLevel) reread.get( "level" );
	}

	static void puzzleFloors() throws Exception {
		Hero hero = Dungeon.hero;
		int[] depths = { 3, 8, 13, 18 };
		int n = 0;
		for (SpecialFloors.Entry e : SpecialFloors.LIST) {
			if (!e.mod.equals( "Prismatic PD" )) continue;
			String name = e.label;
			try {
				PuzzleLevel l = buildPuzzle( e );
				check( Dungeon.depth == depths[n], name + " built at floor " + Dungeon.depth );
				n++;
				check( l.entrance() >= 0 && l.exit() >= 0, name + " has no entrance or exit" );
				check( hasText( l.tileName( Terrain.PRESSUREPAD ) ) && hasText( l.tileDesc( Terrain.PRESSUREPAD ) ), name + " pad has no text" );
				ArrayList<PressurePad> pads = new ArrayList<>( l.pressurePads.valueList() );
				check( pads.size() > 0, name + " has no pressure pads" );
				int sheepCount = 0;
				for (Mob m : l.mobs) if (m instanceof PuzzleSheep) {
					sheepCount++;
					check( hasText( m.name() ) && hasText( m.description() ), name + " " + m.getClass().getSimpleName() + " has no text" );
				}
				check( sheepCount > 0, name + " has no sheep" );
				for (PressurePad p : pads) {
					check( l.map[p.pos] == Terrain.PRESSUREPAD, name + " pad at " + p.pos + " is not pad terrain" );
					check( l.padVisual( p.pos ) >= 224 && l.padVisual( p.pos ) < 232, name + " pad picture out of range" );
				}

				//push a sheep from a side it allows
				boolean pushed = false;
				for (Mob m : l.mobs.toArray( new Mob[0] )) {
					if (!(m instanceof PuzzleSheep) || pushed) continue;
					for (int step : new int[]{ 1, -1, l.width(), -l.width() }) {
						int from = m.pos - step, to = m.pos + step;
						if (!PuzzleSheep.free( from ) || !PuzzleSheep.free( to )) continue;
						hero.pos = from;
						int was = m.pos;
						if (((PuzzleSheep) m).push( hero )) {
							check( m.pos == to && hero.pos == was, name + " push moved the wrong way" );
							pushed = true;
							break;
						}
					}
				}
				check( pushed, name + " no sheep could be pushed" );

				//step on every pad, then hold down each stage at once with sheep and check the doors open
				for (PressurePad p : pads) {
					if (p.finished) continue;
					hero.pos = p.pos;
					l.updatePads();
					check( p.pressed, name + " stepping on a pad did not press it" );
				}
				hero.pos = l.entrance();
				l.updatePads();
				ArrayList<Integer> stages = new ArrayList<>();
				for (PressurePad p : pads) if (!stages.contains( p.stage )) stages.add( p.stage );
				for (int stage : stages) {
					for (PressurePad p : pads) {
						if (p.stage != stage || p.finished || Actor.findChar( p.pos ) != null) continue;
						Sheep s = new AnyPushablePuzzleSheep();
						s.pos = p.pos;
						s.sprite = TestBoot.sprite(); s.sprite.ch = s;
						l.mobs.add( s );
						Actor.add( s );
					}
					l.updatePads();
					check( l.stageDone( stage ), name + " stage " + stage + " did not finish with every pad held" );
				}
				int locked = 0;
				for (int i = 0; i < l.length(); i++) if (l.map[i] == Terrain.LOCKED_DOOR) locked++;
				check( locked == 0, name + " still has " + locked + " locked doors after every stage" );

				//traps
				for (Trap t : l.traps.valueList()) {
					check( hasText( t.name() ) && hasText( t.desc() ), name + " " + t.getClass().getSimpleName() + " has no text" );
				}
				for (Trap t : l.traps.valueList().toArray( new Trap[0] )) {
					if (!(t instanceof FleecingTrap) || !t.active) continue;
					//a sheep on a fleecing trap is destroyed
					Sheep s = new AnyPushablePuzzleSheep();
					s.pos = t.pos;
					s.sprite = TestBoot.sprite(); s.sprite.ch = s;
					l.mobs.add( s );
					Actor.add( s );
					t.trigger();
					check( !s.isAlive() || !l.mobs.contains( s ), name + " fleecing trap left the sheep" );
					break;
				}

				//save and reload keeps the pads and their state
				PuzzleLevel back = saveAndReload( l );
				check( back.getClass() == l.getClass(), name + " reload changed the class" );
				check( back.pressurePads.size == l.pressurePads.size, name + " reload lost pads" );
				boolean allDone = true;
				for (PressurePad p : back.pressurePads.valueList()) allDone &= p.finished;
				check( allDone, name + " reload lost the finished pads" );

				//a reset builds the floor again, keeping what was taken
				if (l.heaps.size > 0) {
					for (int pos : l.heaps.keyArray()) l.heaps.remove( pos );
				}
				PuzzleLevel.prepareReset( l );
				PuzzleLevel again = buildPuzzle( e );
				check( again.pressurePads.size > 0, name + " reset floor has no pads" );
				boolean finished = false;
				for (PressurePad p : again.pressurePads.valueList()) finished |= p.finished;
				check( !finished, name + " reset floor kept solved pads" );
				check( again.heaps.size == 0, name + " reset floor gave the rewards again" );
				System.out.println( "  " + name + ", " + pads.size() + " pads, " + sheepCount + " sheep, " + l.traps.size + " traps" );
			} catch (Throwable t) {
				failures++;
				System.out.println( "FAIL: " + name + " crashed: " + t );
				StackTraceElement[] st = t.getStackTrace();
				for (int i = 0; i < Math.min( 8, st.length ); i++) System.out.println( "        at " + st[i] );
			}
		}
		check( n == 4, "expected 4 puzzle floors, found " + n );

		//the sewer floor's fleecing trap takes the hero's armor to the exit
		for (SpecialFloors.Entry e : SpecialFloors.LIST) {
			if (!e.label.startsWith( "Sewer puzzle" )) continue;
			PuzzleLevel l = buildPuzzle( e );
			hero.belongings.armor = new ClothArmor();
			for (Trap t : l.traps.valueList()) {
				if (!(t instanceof FleecingTrap)) continue;
				hero.pos = t.pos;
				try {
					t.trigger();
					check( l.heaps.get( l.exit() ) != null && l.heaps.get( l.exit() ).items.get( 0 ) instanceof ClothArmor, "fleecing trap did not send the armor to the exit" );
				} catch (ClassCastException ex) {
					//headless limit, Armor.doUnequip casts the hero's stub sprite to HeroSprite after taking the armor off
				}
				check( hero.belongings.armor == null, "fleecing trap left the armor on" );
				break;
			}
		}
	}

	//the puzzle floors have to turn up in normal runs, not only in the sandbox
	static void puzzleInRuns() {
		boolean wasSandbox = Dungeon.sandbox;
		Dungeon.sandbox = false;
		Dungeon.chosenMods.clear();
		Dungeon.sandboxOffMods.clear();
		int[] seen = new int[PuzzleFloors.DEPTHS.length];
		int seeds = 120;
		for (int s = 0; s < seeds; s++) {
			Dungeon.seed = 1000003L * (s + 1);
			Dungeon.init();
			for (int i = 0; i < PuzzleFloors.DEPTHS.length; i++) {
				int d = PuzzleFloors.DEPTHS[i];
				Dungeon.depth = d;
				Dungeon.branch = 0;
				if (!PuzzleFloors.builds( d )) continue;
				check( !WorldShuffle.shuffles( d ), "floor " + d + " is a puzzle but still counts as shuffled" );
				Level l = Dungeon.newLevel();
				check( l instanceof PuzzleLevel, "floor " + d + " did not build a puzzle floor" );
				if (!(l instanceof PuzzleLevel)) continue;
				check( l.getClass() == PuzzleFloors.level( d ).getClass(), "floor " + d + " built the wrong puzzle" );
				check( "interfaces/mods/prismatic.png".equals( WorldShuffle.modLogo( l ) ), "floor " + d + " has no prismatic logo" );
				check( "prismatic".equals( WorldShuffle.modKey( l ) ), "floor " + d + " has the wrong mod key" );
				check( hasText( WorldShuffle.worldName( l ) ), "floor " + d + " has no world name" );
				String arrive = Messages.get( WorldShuffle.class, "arrive",
						Messages.get( l.getClass(), "name" ), Messages.get( l.getClass(), "mod" ) );
				check( !arrive.contains( "!!!" ), "floor " + d + " arrival line is missing strings: " + arrive );
				check( l.entrance() >= 0 && l.exit() >= 0, "floor " + d + " has no way in or out" );
				check( l.mobs.size() > 0, "floor " + d + " has no sheep in a normal run" );
				seen[i]++;
			}
		}
		StringBuilder sb = new StringBuilder( "  puzzle floors in " + seeds + " seeds:" );
		for (int i = 0; i < seen.length; i++) {
			check( seen[i] > 0, "the floor " + PuzzleFloors.DEPTHS[i] + " puzzle never came up in " + seeds + " seeds" );
			sb.append( " " ).append( PuzzleFloors.DEPTHS[i] ).append( "=" ).append( seen[i] );
		}
		System.out.println( sb );
		Dungeon.sandbox = wasSandbox;
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.MAGE;
		Dungeon.seed = 4245L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 12 );
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }

		//text and loot
		Wand[] wands = { new WandOfSapping(), new WandOfChanneling() };
		for (Wand w : wands) {
			w.identify();
			check( hasText( w.name() ) && hasText( w.desc() ) && hasText( w.info() ), w.getClass().getSimpleName() + " has no text" );
			check( Arrays.asList( Generator.Category.WAND.classes ).contains( w.getClass() ), w.getClass().getSimpleName() + " not in the wand list" );
		}

		Mob rat = ratNextTo( hero );
		check( rat != null, "no room for a rat" );
		if (rat != null) {
			//sapping hurts the target, heals the hero and charms him toward it
			WandOfSapping sap = new WandOfSapping();
			sap.identify();
			java.lang.reflect.Field cu = Item.class.getDeclaredField( "curUser" );
			cu.setAccessible( true );
			cu.set( null, hero );
			int ratHp = rat.HP;
			sap.onZap( new Ballistica( hero.pos, rat.pos, Ballistica.MAGIC_BOLT ) );
			check( rat.HP < ratHp, "sapping did no damage" );
			check( hero.buff( Healing.class ) != null, "sapping did not heal the hero" );
			check( hero.buff( Charm.class ) != null, "sapping gave no side effect on a plain rat" );
			Buff.detach( hero, Healing.class );
			Buff.detach( hero, Charm.class );

			//channeling passes the hero's debuffs to the target
			WandOfChanneling chan = new WandOfChanneling();
			chan.identify();
			Buff.affect( hero, Weakness.class, 10f );
			String stats = chan.statsDesc();
			check( hasText( stats ) && !stats.contains( "NO TEXT" ), "channeling stats text broken: " + stats );
			chan.onZap( new Ballistica( hero.pos, rat.pos, Ballistica.MAGIC_BOLT ) );
			check( rat.buff( Weakness.class ) != null, "channeling did not pass on weakness" );
		}

		//ring statue holds a ring and drops it when killed
		RingStatue st = new RingStatue();
		check( hasText( st.name() ) && hasText( st.description() ), "ring statue has no text" );
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
				st.pos = c;
				break;
			}
		}
		Dungeon.level.mobs.add( st );
		Actor.add( st );
		st.sprite = TestBoot.sprite(); st.sprite.ch = st;
		try {
			st.die( null );
		} catch (NullPointerException e) {
			//headless limit, Shattered's Statue.die calls the weapon heap's sprite, which a headless level lacks
		}
		Heap h = Dungeon.level.heaps.get( st.pos );
		boolean ring = false;
		if (h != null) for (Item i : h.items) if (i instanceof Ring) ring = true;
		check( ring, "ring statue dropped no ring" );

		puzzleFloors();
		puzzleInRuns();

		System.out.println( "SUMMARY prismatic failures=" + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
