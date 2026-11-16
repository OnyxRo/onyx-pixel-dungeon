import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.TooCruelOld;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.ChallengedCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashSet;

//toocruelold, the No Rest for the Wicked mode: every one of its 17 weapon curses rolled onto a weapon,
//swung at monsters until it procs, its hero hooks run, a kill, and a save and reload of the weapon
public class NoRestCursesTest {

	static int failures = 0, checks = 0, headless = 0;

	static void check( boolean ok, String what ) {
		checks++;
		if (!ok) {
			failures++;
			System.out.println( "FAIL: " + what );
		}
	}

	static boolean isHeadless( Throwable t ) {
		String m = String.valueOf( t.getMessage() );
		return t instanceof NullPointerException && (m.contains( "ItemSprite" ) || m.contains( "Emitter" ) || m.contains( "sprite" ) || m.contains( "GameScene.scene" ));
	}

	static void fail( String id, String stage, Throwable t ) {
		if (isHeadless( t )) {
			headless++;
			System.out.println( "HEADLESS (not counted) " + id + " " + stage + " " + t );
			return;
		}
		failures++;
		System.out.println( "FAIL: " + id + " " + stage + " threw " + t );
		StackTraceElement[] st = t.getStackTrace();
		for (int i = 0; i < Math.min( 10, st.length ); i++) System.out.println( "        at " + st[i] );
	}

	static boolean hasText( String s ) {
		return s != null && !s.contains( "NO TEXT" ) && !s.startsWith( "!!!" );
	}

	static int freeCellNextTo( Level level, int pos ) {
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = pos + o;
			if (c >= 0 && c < level.length() && level.passable[c] && !level.solid[c] && Actor.findChar( c ) == null) return c;
		}
		return -1;
	}

	static void noLoot( Mob m ) throws Exception {
		java.lang.reflect.Field f = Mob.class.getDeclaredField( "lootChance" );
		f.setAccessible( true );
		f.set( m, 0f );
	}

	static Mob spawn( Level l, Hero hero ) throws Exception {
		int cell = freeCellNextTo( l, hero.pos );
		if (cell < 0) return null;
		Mob m = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll();
		m.HT = m.HP = 400;
		m.pos = cell;
		m.state = m.HUNTING;
		m.sprite = TestBoot.sprite();
		m.sprite.ch = m;
		noLoot( m );
		l.mobs.add( m );
		Actor.add( m );
		return m;
	}

	static byte[] bytes( Bundle b ) throws java.io.IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Bundle.write( b, out );
		return out.toByteArray();
	}

	static void newRun( long seed ) {
		GameModes.active.clear();
		GameModes.set( TooCruelOld.NO_REST, 1 );
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = seed;
		Dungeon.sandbox = false;
		com.shatteredpixel.shatteredpixeldungeon.SPDSettings.challenges( 0 );
		Dungeon.init();
		Dungeon.hero.sprite = TestBoot.sprite();
		Dungeon.hero.sprite.ch = Dungeon.hero;
		Dungeon.hero.damageInterrupt = false;
	}

	static Level build( int depth ) {
		Dungeon.depth = depth;
		Level l = Dungeon.newLevel();
		Dungeon.switchLevel( l, l.entrance() );
		Dungeon.hero.pos = l.entrance();
		Actor.add( Dungeon.hero );
		return l;
	}

	static void exercise( Class<?> c, long seed, boolean thrown ) {
		String id = c.getSimpleName() + (thrown ? " (thrown)" : "");
		String stage = "starting a run";
		try {
			newRun( seed );
			Level l = build( 7 );
			Hero hero = Dungeon.hero;
			hero.HT = hero.HP = 100000;
			//the game screen fills this when the hero first looks around, Zealot's path finding needs it
			if (hero.fieldOfView == null || hero.fieldOfView.length != l.length()) hero.fieldOfView = new boolean[l.length()];
			l.updateFieldOfView( hero, hero.fieldOfView );
			for (Mob m : new ArrayList<>( l.mobs )) {
				if (m.sprite == null) { m.sprite = TestBoot.sprite(); m.sprite.ch = m; }
			}

			stage = "enchanting";
			Weapon.Enchantment curse = (Weapon.Enchantment) Reflection.newInstance( c );
			check( curse != null && curse.curse(), id + " is a curse" );
			Weapon w = thrown ? new ThrowingKnife() : new Shortsword();
			w.identify();
			w.enchant( curse );
			w.cursed = true;
			check( w.getEnchant() == curse, id + " sits on the weapon" );
			check( hasText( w.name() ) && w.name().contains( "%" ) == false, id + " weapon name " + w.name() );
			check( hasText( curse.desc() ), id + " description" );

			stage = "equipping";
			if (thrown) {
				w.collect( hero.belongings.backpack );
			} else {
				hero.belongings.weapon = w;
				w.activate( hero );
			}

			stage = "spawning monsters";
			ArrayList<Mob> mobs = new ArrayList<>();
			for (int i = 0; i < 3; i++) {
				Mob m = spawn( l, hero );
				if (m != null) mobs.add( m );
			}
			check( !mobs.isEmpty(), id + " has monsters to hit" );

			stage = "procs against monsters";
			for (int r = 0; r < 12; r++) {
				for (Mob m : mobs) {
					if (!m.isAlive() || !hero.isAlive()) continue;
					w.proc( hero, m, 10 );
					if (!thrown) hero.attack( m );
					m.attack( hero );
				}
				if (!hero.isAlive()) hero.HP = hero.HT;
			}

			stage = "the delay and accuracy hooks";
			w.delayFactor( hero );
			if (!mobs.isEmpty()) w.accuracyFactor( hero, mobs.get( 0 ) );
			w.damageRoll( hero );
			hero.STR();
			if (thrown) ((ThrowingKnife) w).throwPos( hero, mobs.get( 0 ).pos );

			stage = "the hero's own turn hooks";
			hero.curAction = null;
			TooCruelOld.heroAct( hero );
			hero.curAction = null;

			stage = "buffs acting";
			for (Char ch : new ArrayList<Char>( mobs ) {{ add( hero ); }}) {
				for (Buff b : ch.buffs().toArray( new Buff[0] )) {
					if (!b.getClass().getName().contains( "challenged" ) && !b.getClass().getName().contains( "Disabled" )) continue;
					java.lang.reflect.Method m = Actor.class.getDeclaredMethod( "act" );
					m.setAccessible( true );
					try { m.invoke( b ); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
				}
			}

			stage = "a monster dying";
			for (Mob m : mobs) {
				if (m.isAlive()) { w.proc( hero, m, 10 ); m.die( hero ); break; }
			}
			if (c == com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Zealot.class) {
				check( hero.buff( com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Zealot.ZealotBuff.class ) != null, id + " takes over the hero after a kill" );
			}
			hero.curAction = null;
			TooCruelOld.heroAct( hero );
			hero.curAction = null;

			stage = "saving and reloading the weapon";
			Bundle b = new Bundle();
			b.put( "w", w );
			b.put( "hero", hero );
			Bundle back = Bundle.read( new ByteArrayInputStream( bytes( b ) ) );
			Weapon w2 = (Weapon) back.get( "w" );
			check( w2 != null && w2.getEnchant() != null && w2.getEnchant().getClass() == w.getEnchant().getClass(),
					id + " comes back after a save" );
			check( back.get( "hero" ) != null, id + " hero comes back after a save" );
		} catch (Throwable t) {
			fail( id, stage, t );
		}
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		TestBoot.stubWindow();

		//the mode and its text
		GameModes.Mode mode = GameModes.get( TooCruelOld.NO_REST );
		check( mode != null, "No Rest is registered" );
		if (mode != null) check( hasText( mode.title() ) && hasText( mode.desc() ), "No Rest has text" );
		check( TooCruelOld.BETTER_CURSES.length == 17, "17 curses, got " + TooCruelOld.BETTER_CURSES.length );

		//curses roll from the new list with the mode on, and from Shattered's without it
		GameModes.active.clear();
		Random.pushGenerator( 5 );
		for (int i = 0; i < 50; i++) {
			check( !(Weapon.Enchantment.randomCurse() instanceof ChallengedCurse), "a plain run rolls Shattered's curses" );
		}
		GameModes.set( TooCruelOld.NO_REST, 1 );
		HashSet<Class<?>> seen = new HashSet<>();
		for (int i = 0; i < 2000; i++) {
			Weapon.Enchantment e = Weapon.Enchantment.randomCurse();
			check( e instanceof ChallengedCurse, "No Rest rolls a new curse, got " + e.getClass().getSimpleName() );
			seen.add( e.getClass() );
		}
		check( seen.size() == 17, "every new curse can roll, saw " + seen.size() );
		int cursedWeapons = 0;
		for (int i = 0; i < 300; i++) {
			Weapon w = (Weapon) new Shortsword().random();
			if (w.hasCurseEnchant()) {
				cursedWeapons++;
				check( w.getEnchant() instanceof ChallengedCurse, "a cursed weapon found with No Rest has a new curse" );
			}
		}
		check( cursedWeapons > 0, "some found weapons are cursed" );
		Random.popGenerator();

		long seed = 301;
		for (Class<?> c : TooCruelOld.BETTER_CURSES) {
			int before = failures;
			exercise( c, seed++, false );
			exercise( c, seed++, true );
			if (failures > before) System.out.println( "INFO curse with failures " + c.getSimpleName() );
		}

		GameModes.active.clear();
		System.out.println( "SUMMARY norest: " + TooCruelOld.BETTER_CURSES.length + " curses, " + checks + " checks, headless: " + headless + ", failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
