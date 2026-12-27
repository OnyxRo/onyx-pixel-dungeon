import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemKind;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuHorde;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuRoot;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuStatus;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CthulhuLight;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeMap;

/**
 * Walks the final fight headless. Phase 1 (no monsters, tentacles baited into bare floor and struck, the eight round him
 * never hurt, the red light), one attack at a time in every phase, the purple roar that wakes him and turns
 * every monster into one from anywhere in the game, phase 2 with the horde, the third eye, the purple light and roars of
 * phase 3, a save and reload of the boss and the level, and the death. Fails on any crash in Cthulhu's own code.
 * A horde monster that crashes on its own turn is listed but not counted, that is the monster's own problem.
 */
public class CthulhuFightTest {

	static int failures = 0;
	static final TreeMap<String, String> mobCrashes = new TreeMap<>();

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		TestBoot.stubWindow();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 1234567L;
		Dungeon.sandbox = true;
		Dungeon.init();

		Thread watchdog = new Thread( () -> {
			try { Thread.sleep( 120000 ); } catch (InterruptedException e) { return; }
			System.out.println( "FAIL: the fight did not finish in 2 minutes, it loops or hangs" );
			Runtime.getRuntime().halt( 1 );
		} );
		watchdog.setDaemon( true );
		watchdog.start();

		for (int seed = 0; seed < 3; seed++){
			com.watabou.utils.Random.pushGenerator( 777 + seed );
			try {
				run( seed );
			} catch (Throwable t){
				fail( "seed " + seed + " crashed", t );
			}
			com.watabou.utils.Random.popGenerator();
		}

		for (String k : mobCrashes.keySet()) System.out.println( "HORDE (not counted): " + k + " " + mobCrashes.get( k ) );
		System.out.println( "SUMMARY cthulhu fight failures: " + failures + ", horde monsters that crashed on their own: " + mobCrashes.size()
				+ ", pool " + CthulhuHorde.pool().size() );
		System.exit( failures == 0 ? 0 : 1 );
	}

	static void fail( String what, Throwable t ){
		failures++;
		System.out.println( "FAIL: " + what + (t == null ? "" : ": " + t) );
		if (t != null){
			StackTraceElement[] st = t.getStackTrace();
			for (int i = 0; i < Math.min( 8, st.length ); i++) System.out.println( "        at " + st[i] );
		}
	}

	//a death that hits a headless limit (no item sprite for a drop) still takes the monster off the floor
	static void kill( Mob m, Hero hero ){
		try {
			m.die( hero );
		} catch (Throwable t){
			//or the plain stand-in sprite where it wants its own
			boolean standIn = t instanceof ClassCastException && String.valueOf( t.getMessage() ).contains( "sprites.CharSprite cannot be cast" );
			if (!standIn && !(t instanceof NullPointerException)) fail( m.getClass().getSimpleName() + " died badly", t );
			gone( m );
			Dungeon.level.mobs.remove( m );
		}
	}

	//a broken one leaves, even when its own leaving breaks without a scene
	static void gone( Mob m ){
		try {
			m.destroy();
		} catch (NullPointerException e){
			Actor.remove( m );
		}
		Dungeon.level.mobs.remove( m );
	}

	static Cthulhu boss( Level l ){
		for (Mob m : l.mobs) if (m instanceof Cthulhu) return (Cthulhu) m;
		return null;
	}

	static void act( Char c ) throws Throwable {
		//without a scene a new monster is on the floor but not among the actors, and nobody would see it standing there
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m.isAlive() && !Actor.all().contains( m )) Actor.add( m );
		try {
			java.lang.reflect.Method m = Actor.class.getDeclaredMethod( "act" );
			m.setAccessible( true );
			m.invoke( c );
		} catch (java.lang.reflect.InvocationTargetException e) {
			throw e.getCause();
		}
	}

	//anything that keeps the hero from moving
	static boolean ownBuff( Hero hero ){
		return hero.buff( Roots.class ) != null || hero.buff( Paralysis.class ) != null || hero.buff( Cripple.class ) != null || hero.buff( Slow.class ) != null;
	}

	static CthulhuArm caught( Level l ){
		for (Mob m : l.mobs) if (m instanceof CthulhuArm && !(m instanceof CthulhuRoot) && m.isAlive()) return (CthulhuArm) m;
		return null;
	}

	//Every attack is marked the turn before, only the third phase lands more than one at a time and then never the same kind
	//twice, a volley ends when it should, and one step gets away from everything. Every kind he used is counted
	static void sequence( int seed, FinalLevel l, Cthulhu b, Hero hero, int turns, TreeMap<Integer, Integer> used ) throws Throwable {
		int row = 0, waves = 0, trapped = 0;
		most = 0;
		//only his own attacks here
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && !(m instanceof CthulhuArm) && m.alignment == Char.Alignment.ENEMY) kill( m, hero );
		Cthulhu.noMonsters = true;
		for (int i = 0; i < turns; i++){
			hero.HP = hero.HT = 100000;
			hero.invisible = 0;
			int phase = b.phase();
			//somewhere else once what was marked is about to land
			if (b.marked() == Cthulhu.NOTHING || i % 3 == 0) for (int k = 0; k < 17; k++){
				hero.pos = 41 * 29 + 12 + (i * 5 + k) % 17;
				if (!l.pit[hero.pos] && Actor.findChar( hero.pos ) == hero) break;
			}
			Buff.detach( b, Paralysis.class );
			act( b );
			if (b.thief().held() != null) b.thief().giveBack( null );
			for (Actor a : Actor.all().toArray( new Actor[0] )) if (a instanceof com.shatteredpixel.shatteredpixeldungeon.effects.Pushing) Actor.remove( a );
			if (b.phase() != phase){ row = 0; continue; }
			if (b.marked() == Cthulhu.NOTHING){ row = 0; continue; }
			row++;
			HashSet<Integer> kinds = new HashSet<>();
			for (Cthulhu.Mark m : b.marks()){
				used.put( m.what, used.containsKey( m.what ) ? used.get( m.what ) + 1 : 1 );
				if (!kinds.add( m.what )) fail( "seed " + seed + " attack " + m.what + " is marked twice", null );
			}
			most = Math.max( most, kinds.size() );
			if (kinds.size() > b.together()) fail( "seed " + seed + " " + kinds.size() + " attacks at once in phase " + phase, null );
			waves++;
			if (!Cthulhu.escapes( hero.pos, b.struck() )) trapped++;
			if (b.struck().isEmpty()) fail( "seed " + seed + " an attack of kind " + b.marked() + " hits nothing", null );
			for (int c : b.struck()) if (l.solid[c]) fail( "seed " + seed + " an attack of kind " + b.marked() + " is marked on a wall, cell " + c, null );
			if (row > b.volleys()){ fail( "seed " + seed + " " + row + " attacks in a row in phase " + phase, null ); row = 0; }
			int up = 0;
			for (Mob m : l.mobs) if (m instanceof CthulhuArm && !(m instanceof CthulhuRoot) && !((CthulhuArm) m).isHolding()) up++;
			if (up > phase + 1) fail( "seed " + seed + " " + up + " tentacles stand at once in phase " + phase, null );
			for (Mob m : new ArrayList<>( l.mobs )) if (m != b && !(m instanceof CthulhuArm) && m.alignment == Char.Alignment.ENEMY) kill( m, hero );
		}
		Cthulhu.noMonsters = false;
		System.out.println( "[seed " + seed + "] " + waves + " turns of attacks, " + most + " at once at most, no way out of " + trapped );
		//with holes and tentacles all round there can be none
		if (trapped > waves / 20) fail( "seed " + seed + " no way out of " + trapped + " of " + waves, null );
	}
	static int most;

	static int buffsHeld( Hero h ){
		int n = 0;
		for (Buff f : h.buffs()) if (f instanceof CthulhuLight) n++;
		return n;
	}

	//one turn, the boss acts and so does every other monster. Boss crashes fail, horde crashes are listed
	static void turn( Level l, Cthulhu b, Hero hero ) throws Throwable {
		hero.HP = hero.HT = 100000;
		hero.invisible = 0;
		boolean held = ownBuff( hero );
		try {
			act( b );
		} catch (Throwable t){
			//one of the horde that broke while he hit it, with no scene to draw in
			String at = "";
			for (StackTraceElement e : t.getStackTrace()){
				if (e.getClassName().contains( ".mobs.Cthulhu" )) break;
				if (e.getClassName().contains( ".actors.mobs." ) && !e.getClassName().endsWith( ".Mob" )) at = e.getClassName().substring( e.getClassName().lastIndexOf( '.' ) + 1 );
			}
			//or what one he killed drops, which has no picture here
			if (at.isEmpty() && t instanceof NullPointerException && t.getStackTrace()[0].getMethodName().equals( "rollToDropLoot" )) at = "a drop";
			if (at.isEmpty()) throw t;
			mobCrashes.put( at, "when he hit it, " + t.getClass().getSimpleName() );
			for (Mob m : new ArrayList<>( l.mobs )) if (m != b && (m.HP <= 0 || m.getClass().getSimpleName().equals( at )))gone( m );
		}
		if (!held && ownBuff( hero )) fail( "Cthulhu held the hero in place, buffs " + hero.buffs(), null );
		for (Mob m : new ArrayList<>( l.mobs )){
			if (m == b || !m.isAlive() || !l.mobs.contains( m )) continue;
			if (m.fieldOfView == null || m.fieldOfView.length != l.length()) m.fieldOfView = new boolean[l.length()];
			if (m.sprite == null){ m.sprite = TestBoot.sprite(); m.sprite.ch = m; }
			try {
				act( m );
			} catch (Throwable t){
				String name = m.getClass().getSimpleName();
				if (!mobCrashes.containsKey( name )) mobCrashes.put( name, String.valueOf( t ).substring( 0, Math.min( 100, String.valueOf( t ).length() ) ) );
				//a broken one leaves, so it does not crash every turn after
				gone( m );
				l.mobs.remove( m );
			}
		}
		hero.HP = hero.HT = 100000;
		if (!hero.isAlive()) hero.HP = hero.HT;
	}

	static void run( int seed ) throws Throwable {
		Dungeon.depth = 25;
		Dungeon.branch = 0;
		FinalLevel l = new FinalLevel();
		l.create();
		Dungeon.level = l;
		Actor.clear();
		Hero hero = Dungeon.hero;
		hero.sprite = TestBoot.sprite();
		hero.sprite.ch = hero;
		hero.pos = 41 * 27 + 20;
		hero.HP = hero.HT = 100000;
		Actor.add( hero );
		for (Mob m : l.mobs) Actor.add( m );
		l.buildFlagMaps();
		Dungeon.level.updateFieldOfView( hero, hero.fieldOfView = new boolean[l.length()] );

		//walking in seals the arena and brings him up
		l.progress();
		Cthulhu b = boss( l );
		if (b == null){ fail( "seed " + seed + " no Cthulhu in the arena", null ); return; }
		//a sprite with no scene, so his own visuals stay off (onScreen is false) but buffs can talk to it
		b.sprite = TestBoot.sprite();
		b.sprite.ch = b;
		for (Mob m : l.mobs) if (!Actor.all().contains( m )) Actor.add( m );

		holes( l ); //the first call remembers how it was
		// phase 1, he sleeps and nothing comes but his tentacles. The hero stays out of reach, so nothing is struck
		hero.pos = 41 * 21 + 4;
		int full = b.HP;
		b.damage( 500, hero );
		if (b.HP != full) fail( "seed " + seed + " he was hurt in his sleep by a plain hit", null );
		for (int i = 0; i < 30; i++) turn( l, b, hero );
		int phase1 = CthulhuHorde.count( b );
		if (b.awake()) fail( "seed " + seed + " he woke on his own", null );
		if (phase1 > 0) fail( "seed " + seed + " " + phase1 + " monsters came in phase 1", null );

		// the eight round him are there and nothing hurts them
		int eight = 0;
		for (Mob m : new ArrayList<>( l.mobs )) if (m instanceof CthulhuRoot){
			eight++;
			int hp = b.HP;
			m.damage( 500, hero );
			m.damage( 500, new com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast() );
			Buff.affect( m, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class );
			if (!m.isAlive() || b.HP != hp || !m.isInvulnerable( Hero.class ) || !m.buffs().isEmpty()) fail( "seed " + seed + " one of the eight was hurt", null );
		}
		if (eight != 8) fail( "seed " + seed + " " + eight + " tentacles round him, not 8", null );

		// invisible, the hero stays that way in his light, and he and his monsters see them for as long as it lasts
		hero.pos = 41 * 27 + 20;
		Buff.affect( hero, Invisibility.class, 50f );
		if (hero.invisible <= 0) fail( "seed " + seed + " the hero never turned invisible, the check means nothing", null );
		act( b );
		for (int i = 0; i < 5; i++) act( b );
		if (hero.invisible <= 0 || hero.buff( Invisibility.class ) == null) fail( "seed " + seed + " his light took the invisibility away", null );
		if (!b.lights( hero )) fail( "seed " + seed + " his light is not on the invisible hero", null );
		if (!Cthulhu.hidden( hero )) fail( "seed " + seed + " his monsters see the hero in the red light", null );
		if (hero.buff( CthulhuLight.Seen.class ) == null || buffsHeld( hero ) != 1) fail( "seed " + seed + " the hero is not Seen, " + hero.buffs(), null );
		Buff.detach( hero, Invisibility.class );
		if (b.lights( hero )) fail( "seed " + seed + " his light stays on a hero who is not invisible", null );
		if (hero.buff( CthulhuLight.Seen.class ) != null) hero.buff( CthulhuLight.Seen.class ).act();
		if (buffsHeld( hero ) > 0) fail( "seed " + seed + " Seen outlasts his light", null );
		l.locked = false;
		Buff.affect( hero, Invisibility.class, 50f );
		if (b.lights( hero ) || !Cthulhu.hidden( hero )) fail( "seed " + seed + " his light works before the arena is sealed", null );
		l.locked = true;
		hero.HP = hero.HT;
		Buff.detach( hero, Invisibility.class );

		// whatever a monster of his holds the hero with is gone after his turn
		Buff.affect( hero, Paralysis.class, 20f );
		Buff.affect( hero, Roots.class, 20f );
		if (hero.paralysed <= 0 || !hero.rooted) fail( "seed " + seed + " the hero was never held, the check means nothing", null );
		act( b );
		if (hero.paralysed > 0 || hero.rooted) fail( "seed " + seed + " the hero is still held after his turn, buffs " + hero.buffs(), null );

		// one attack at a time while he sleeps
		TreeMap<Integer, Integer> used = new TreeMap<>();
		sequence( seed, l, b, hero, 60, used );
		System.out.println( "[seed " + seed + "] asleep he used " + used );
		if (used.size() != 1 || !used.containsKey( Cthulhu.BURST )) fail( "seed " + seed + " asleep and unhurt he used " + used, null );

		// the bursts, dodged one step at a time. One that finds nobody stays up until it is struck
		int caughtSeen = 0;
		for (int i = 0; i < 200 && !b.awake(); i++){
			hero.pos = 41 * 27 + (b.marked() != Cthulhu.NOTHING ? 9 : 20);
			hero.HP = hero.HT = 100000;
			act( b );
			hero.pos = 41 * 27 + 20;
			CthulhuArm a = caught( l );
			if (a != null){
				caughtSeen++;
				if (l.solid[a.pos] || !l.passable[a.pos] || !FinalLevel.reaches( hero.pos, a.pos )) fail( "seed " + seed + " a tentacle stands where nobody can get at it, cell " + a.pos, null );
				if (caughtSeen == 1){
					//left alone it stays
					for (int t = 0; t <= 30; t++) act( a );
					if (!a.isAlive()) fail( "seed " + seed + " the tentacle did not stay", null );
				}
				int before = b.wounds(), hp = b.HP, at = a.pos;
				a.damage( 5, hero );
				if (b.wounds() != before + 1 || b.HP >= hp) fail( "seed " + seed + " striking the tentacle did not hurt him", null );
				//the hole can only be missing where it would cut somebody off
				if (!b.awake() && l.map[at] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM) System.out.println( "[seed " + seed + "] no hole at " + at );
			}
		}
		System.out.println( "[seed " + seed + "] tentacles caught " + caughtSeen + ", wounds " + b.wounds() + ", woke at " + b.HP + " health" );
		if (!b.awake() || b.phase() != 2) fail( "seed " + seed + " he did not wake into phase 2 after three wounds, phase " + b.phase(), null );
		HashSet<String> kinds = new HashSet<>();
		for (Mob m : l.mobs) if (m != b) kinds.add( m.getClass().getSimpleName() );
		System.out.println( "[seed " + seed + "] phase 1 monsters " + phase1 + ", after the roar " + CthulhuHorde.count( b ) + " of " + kinds.size() + " kinds" );

		// a boss from his horde seals and unseals the floor, which must not open the arena or call a second Cthulhu
		l.unseal();
		if (!l.locked) fail( "seed " + seed + " a monster of the horde unsealed the arena", null );
		l.seal();
		if (gods( l ) != 1) fail( "seed " + seed + " " + gods( l ) + " of him after a monster sealed the floor", null );

		// phase 2, the horde grows and he roars again
		//everything that ever came, his own attacks and broken monsters thin them out all the time
		HashSet<Mob> came = new HashSet<>();
		for (int i = 0; i < 40; i++){
			turn( l, b, hero );
			for (Mob m : l.mobs) if (m != b && !(m instanceof CthulhuArm) && m.alignment == Char.Alignment.ENEMY) came.add( m );
			if (b.marks().length > 1) fail( "seed " + seed + " two attacks at once in phase 2", null );
			if (b.thief().held() != null || b.loaded() != null) fail( "seed " + seed + " he steals or crushes in phase 2", null );
		}
		kinds.clear();
		for (Mob m : l.mobs) if (m != b) kinds.add( m.getClass().getSimpleName() );
		int horde = CthulhuHorde.count( b );
		System.out.println( "[seed " + seed + "] phase 2, " + came.size() + " monsters came, horde " + horde + " of " + kinds.size() + " kinds " + kinds );
		//only from above the demon halls, though some of those call or turn into others
		int early = 0;
		for (Mob m : came) if (!m.getClass().getName().contains( ".mobs.Succubus" ) && m.getClass().getEnclosingClass() == null ? m.getClass().getPackage().getName().endsWith( ".actors.mobs" ) : true) early++;
		if (early < came.size() * 9 / 10) fail( "seed " + seed + " only " + early + " of " + came.size() + " are from earlier floors", null );
		for (int i = 0; i < 200; i++){
			Mob m = CthulhuHorde.earlier();
			if (m == null || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon) fail( "seed " + seed + " not from an earlier floor, " + m, null );
			m = CthulhuHorde.random();
			if (m != null && (m.properties().contains( Char.Property.BOSS ) || m.properties().contains( Char.Property.MINIBOSS ))) fail( "seed " + seed + " a boss in the pulse, " + m, null );
		}
		if (came.size() < 20) fail( "seed " + seed + " only " + came.size() + " monsters came in phase 2", null );

		// two attacks one after the other now, and red beams
		used.clear();
		sequence( seed, l, b, hero, 160, used );
		System.out.println( "[seed " + seed + "] in phase 2 he used " + used );
		if (!used.containsKey( Cthulhu.DRAG ) || !used.containsKey( Cthulhu.BEAMS ) || used.containsKey( Cthulhu.BLAST )) fail( "seed " + seed + " phase 2 attacks were " + used, null );

		// save and reload him in phase 2, in the middle of an attack
		b.testLoad( CthulhuStatus.FROST );
		b.testAim( Cthulhu.STATUS, hero.pos );
		Bundle bb = new Bundle();
		b.storeInBundle( bb );
		Cthulhu copy = new Cthulhu();
		copy.restoreFromBundle( bb );
		if (copy.phase() != 2 || !copy.awake()) fail( "seed " + seed + " phase 2 did not survive a reload", null );
		if (copy.marked() != Cthulhu.STATUS || copy.aimed().length != 1 || copy.aimed()[0] != hero.pos || copy.loaded() != CthulhuStatus.FROST) fail( "seed " + seed + " the marked attack did not survive a reload", null );
		//one from before 2026-12-27 has slams in it
		Bundle ob = new Bundle();
		b.storeInBundle( ob );
		for (String k : new String[]{ "marked", "aimed", "cracked", "times", "loaded" }) ob.remove( k );
		ob.put( "cooldowns", new int[]{ 0, 0, 3, 3, 3, 3 } );
		ob.put( "rear", new int[]{ -1, 900, -1, -1, -1, -1, -1, -1 } );
		ob.put( "stuck", new int[]{ 950, -1, -1, -1, -1, -1, -1, -1 } );
		ob.put( "beam_target", 900 );
		copy = new Cthulhu();
		copy.restoreFromBundle( ob );
		if (copy.marked() != Cthulhu.NOTHING || copy.phase() != 2 || copy.HP != b.HP) fail( "seed " + seed + " an old save did not load, marked " + copy.marked(), null );

		// every status effect he can fire does something, and what he crushes is what he fires next
		b.testAct();
		for (CthulhuStatus st : CthulhuStatus.values()){
			for (Buff f : hero.buffs().toArray( new Buff[0] )) if (f.type == Buff.buffType.NEGATIVE) f.detach();
			int had = hero.buffs().size();
			st.apply( hero, b );
			if (hero.buffs().size() <= had) fail( "seed " + seed + " " + st + " does nothing to the hero", null );
			boolean known = false;
			for (Buff f : hero.buffs()) if (CthulhuStatus.of( f ) == st) known = true;
			if (!known) fail( "seed " + seed + " " + st + " is not known by its own buff, " + hero.buffs(), null );
		}
		for (Buff f : hero.buffs().toArray( new Buff[0] )) if (f.type == Buff.buffType.NEGATIVE) f.detach();
		for (Buff f : b.buffs().toArray( new Buff[0] )) if (f.type == Buff.buffType.NEGATIVE) f.detach();
		Buff.affect( b, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable.class, 50f );
		b.testCleanse();
		if (b.loaded() != CthulhuStatus.VULNERABLE || b.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable.class ) != null) fail( "seed " + seed + " he crushed his own Vulnerable and carries " + b.loaded(), null );
		b.testLoad( b.loaded() );
		hero.pos = 41 * 29 + 20;
		b.testAim( Cthulhu.STATUS, hero.pos );
		b.testAct();
		if (hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable.class ) == null || b.loaded() != null) fail( "seed " + seed + " the hero never got what he crushed", null );

		// half health, the third eye opens
		int before = b.HP;
		for (int i = 0; i < 20 && b.phase() == 2; i++) b.damage( b.HP - b.HT / 2 + 20, hero );
		System.out.println( "[seed " + seed + "] hit for half, HP " + before + " to " + b.HP + " of " + b.HT + ", paralysed " + b.paralysed + " buffs " + b.buffs() );
		if (b.phase() != 3) fail( "seed " + seed + " half health did not start phase 3, phase " + b.phase(), null );
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );

		// a roar changes the ground every time
		for (int i = 0; i < 4; i++){
			String tiles = l.tilesTex();
			b.roar();
			if (tiles.equals( l.tilesTex() )) fail( "seed " + seed + " a roar left the ground as it was, " + tiles, null );
			if (holes( l ) > 0) fail( "seed " + seed + " " + holes( l ) + " holes left after a roar", null );
		}

		// slams on bare floor break it, never between the hero and him, and a roar mends it
		hero.pos = 41 * 30 + 20;
		for (int i = 0; i < 25; i++){
			ArrayList<Integer> line = new ArrayList<>();
			for (int c = 0; c < l.length(); c++) if (l.distance( c, 41 * (27 + i % 6) + 12 + i % 17 ) <= 2) line.add( c );
			FinalLevel.breakFloor( line );
			if (!FinalLevel.reaches( hero.pos, 41 * 24 + 20 )) { fail( "seed " + seed + " the broken floor cut the hero off", null ); break; }
		}
		int broken = holes( l );
		if (broken < 20) fail( "seed " + seed + " only " + broken + " cells broke", null );
		b.roar();
		if (holes( l ) > 0) fail( "seed " + seed + " the roar did not mend the floor", null );
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );

		// three attacks one after the other, everything he has, and the purple light shows the hero to everybody
		b.testReady();
		used.clear();
		sequence( seed, l, b, hero, 260, used );
		System.out.println( "[seed " + seed + "] in phase 3 he used " + used );
		if (used.size() != 5) fail( "seed " + seed + " phase 3 attacks were " + used, null );
		if (most != 3) fail( "seed " + seed + " phase 3 never landed more than " + most + " at once", null );
		b.testLoad( CthulhuStatus.FROST );
		b.testAll();
		bb = new Bundle();
		b.storeInBundle( bb );
		copy = new Cthulhu();
		copy.restoreFromBundle( bb );
		if (copy.marks().length != b.marks().length || !copy.struck().equals( b.struck() )) fail( "seed " + seed + " of " + b.marks().length + " attacks " + copy.marks().length + " survived a reload", null );
		b.testAct();
		hero.pos = 41 * 27 + 20;
		Buff.affect( hero, Invisibility.class, 50f );
		act( b );
		if (Cthulhu.hidden( hero ) || hero.buff( CthulhuLight.Revealed.class ) == null || buffsHeld( hero ) != 1) fail( "seed " + seed + " the purple light does not reveal the hero, " + hero.buffs(), null );
		Buff.detach( hero, Invisibility.class );
		for (Buff f : hero.buffs().toArray( new Buff[0] )) if (f instanceof CthulhuLight) f.detach();
		if (b.thief().held() != null) b.thief().giveBack( null );
		b.roar();
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );

		// he takes one of every kind of thing, uses it, and the same thing comes back
		int at = 41 * 27 + 15;
		for (Item it : new Item[]{ new com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife(), new com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb(),
				new com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast(), new com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty(),
				new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame(), new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing(),
				new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage(), new com.shatteredpixel.shatteredpixeldungeon.items.food.Food(),
				new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword(), new com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor(),
				new com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight(), new com.shatteredpixel.shatteredpixeldungeon.items.Torch() }){
			String what = it.getClass().getSimpleName() + " (" + ItemKind.of( it ) + ")";
			it.quantity( it.stackable ? 3 : 1 );
			if (!it.collect( hero.belongings.backpack )){ fail( "seed " + seed + " could not hand the hero " + what, null ); continue; }
			Item mine = hero.belongings.contains( it ) ? it : hero.belongings.getSimilar( it );
			int had = mine.quantity();
			Dungeon.quickslot.setSlot( 2, mine );
			hero.pos = 41 * 30 + 20;
			if (!b.thief().take( hero, mine, at )){ fail( "seed " + seed + " he could not take " + what, null ); continue; }
			if (hero.belongings.contains( mine )) fail( "seed " + seed + " the hero still has " + what, null );
			CthulhuArm grip = null;
			for (Mob m : l.mobs) if (m instanceof CthulhuArm && ((CthulhuArm) m).isHolding()) grip = (CthulhuArm) m;
			if (grip == null){ fail( "seed " + seed + " no tentacle holds " + what, null ); continue; }
			//a save in the middle keeps it
			Bundle tb = new Bundle();
			b.storeInBundle( tb );
			Cthulhu tc = new Cthulhu();
			tc.restoreFromBundle( tb );
			if (tc.thief().held() == null || tc.thief().held().getClass() != it.getClass()) fail( "seed " + seed + " " + what + " was lost in a save", null );
			for (int i = 0; i < 4; i++) if (b.thief().busy()){ hero.HP = hero.HT; b.thief().act( hero ); }
			grip.damage( 5, hero );
			Item back = hero.belongings.contains( mine ) ? mine : hero.belongings.getSimilar( mine );
			if (back == null || back.quantity() != had || b.thief().held() != null) fail( "seed " + seed + " " + what + " did not come back whole, had " + had + " now " + (back == null ? 0 : back.quantity()), null );
			else if (Dungeon.quickslot.getItem( 2 ) != back) fail( "seed " + seed + " " + what + " did not go back to its quickslot", null );
			if (back != null) back.detachAll( hero.belongings.backpack );
			Dungeon.quickslot.clearSlot( 2 );
			hero.HP = hero.HT;
		}
		for (int i = 0; i < 80; i++){
			turn( l, b, hero );
			if (CthulhuHorde.count( b ) > 6) for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );
		}

		// save and reload the boss and the level in phase 3, with another world loaded over the arena
		bb = new Bundle();
		b.storeInBundle( bb );
		copy = new Cthulhu();
		copy.restoreFromBundle( bb );
		if (copy.phase() != 3) fail( "seed " + seed + " phase 3 did not survive a reload", null );
		l.loadWorld( "environment/tiles_sewers.png", "environment/water0.png" );
		Bundle lb = new Bundle();
		l.storeInBundle( lb );
		//an old save says the pillars were still standing
		lb.put( "fight_state", FinalLevel.State.PillarsNext );
		FinalLevel l2 = new FinalLevel();
		l2.restoreFromBundle( lb );
		if (l2.pro() != FinalLevel.State.BrokenSeal) fail( "seed " + seed + " an old pillar save loads as " + l2.pro(), null );
		if (!"environment/tiles_sewers.png".equals( l2.tilesTex() )) fail( "seed " + seed + " the loaded world was not kept in the save, " + l2.tilesTex(), null );

		// the killing blow makes him swallow the hero. Odd seeds let the eye live, even ones kill it
		Buff.detach( b, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier.class );
		b.HP = 1;
		b.damage( 5, hero );
		if (!b.isAlive() || !b.swallowing()) fail( "seed " + seed + " he died without swallowing the hero", null );
		l.drop( new Torch(), 41 * 30 + 20 );
		act( b );
		CthulhuEye eye = null;
		for (Mob m : l.mobs) if (m instanceof CthulhuEye) eye = (CthulhuEye) m;
		if (eye == null || !FinalLevel.inHead( hero.pos )){ fail( "seed " + seed + " the hero is not inside his head", null ); return; }
		if (l.mobs.size() != 2) fail( "seed " + seed + " " + l.mobs.size() + " monsters are left with the eye", null );
		if (FinalLevel.reaches( hero.pos, 41 * 24 + 20 )) fail( "seed " + seed + " the hero can walk out of his head", null );
		eye.damage( 100, hero );
		if (eye.HP != eye.HT) fail( "seed " + seed + " the eye was hurt while it talked", null );
		for (int i = 0; i < CthulhuEye.PAGES; i++){
			eye.say( i % 2 );
			if (!eye.talking()) fail( "seed " + seed + " the talk ended on page " + i, null );
		}
		bb = new Bundle();
		eye.storeInBundle( bb );
		CthulhuEye again = new CthulhuEye();
		again.restoreFromBundle( bb );
		if (!again.talking()) fail( "seed " + seed + " the talk did not survive a reload", null );
		//then it looks, which without a screen is over at once (CthulhuDodgeTest plays that), and asks
		hero.HP = 1;
		eye.say( 0 );
		if (!eye.fighting() || hero.HP != hero.HT) fail( "seed " + seed + " the eye does not look, or did not make the hero whole, " + hero.HP, null );
		eye.damage( 100, hero );
		if (eye.HP != eye.HT) fail( "seed " + seed + " the eye was hurt while it looked", null );
		Dungeon.sandbox = false; //nothing hurts there
		eye.burn( 0.15f );
		Dungeon.sandbox = true;
		if (hero.HP >= hero.HT) fail( "seed " + seed + " its light does nothing", null );
		bb = new Bundle();
		eye.storeInBundle( bb );
		again = new CthulhuEye();
		again.restoreFromBundle( bb );
		if (!again.fighting()) fail( "seed " + seed + " the look did not survive a reload", null );
		//one from before 2026-12-27
		bb.put( "eye_state", new int[]{ 1, 3, 0, 1, 4, 2 } );
		again = new CthulhuEye();
		again.restoreFromBundle( bb );
		if (!again.fighting()) fail( "seed " + seed + " an old fight with the eye did not load", null );
		act( eye );
		if (!eye.choosing()) fail( "seed " + seed + " the eye never asks", null );
		boolean spare = seed % 2 == 1;
		eye.say( spare ? 0 : 1 );
		act( eye );
		if (!spare) act( b );
		boolean gift = hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.quest.EyeOfYendor.class ) != null;
		if (gift != spare) fail( "seed " + seed + (spare ? " no Eye of Yendor for sparing him" : " an Eye of Yendor for killing it"), null );
		if (FinalLevel.inHead( hero.pos ) || !FinalLevel.reaches( hero.pos, 41 * 21 + 20 )) fail( "seed " + seed + " the hero can't reach the exit, cell " + hero.pos, null );
		if (b.isAlive()) fail( "seed " + seed + " he is still alive after the ending", null );
		if (holes( l ) > 0) fail( "seed " + seed + " holes left in the floor after the end", null );
		if (l.heaps.get( 41 * 30 + 20 ) == null) fail( "seed " + seed + " an item on the arena floor was lost", null );
		if (gift) hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.quest.EyeOfYendor.class ).detachAll( hero.belongings.backpack );
		LevelTransition ex = l.getTransition( LevelTransition.Type.REGULAR_EXIT );
		if (l.locked) fail( "seed " + seed + " the arena stayed sealed after he died", null );
		if (ex == null) fail( "seed " + seed + " no exit after he died", null );
		int left = gods( l );
		l.seal();
		if (l.locked || gods( l ) > left) fail( "seed " + seed + " he came back when a monster sealed the floor after his death", null );
		System.out.println( "[seed " + seed + "] done, exit to depth " + (ex == null ? "none" : ex.destDepth) );
	}

	//cells of the arena that fell into the void, over what was void when it was sealed
	private static int solidFrom = -1;
	private static int holes( FinalLevel l ){
		int v = 0;
		for (int i = 0; i < 41 * 41; i++) if (l.map[i] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM) v++;
		if (solidFrom < 0) solidFrom = v;
		return v - solidFrom;
	}

	private static int gods( FinalLevel l ){
		int n = 0;
		for (Mob m : l.mobs) if (m instanceof Cthulhu) n++;
		return n;
	}
}
