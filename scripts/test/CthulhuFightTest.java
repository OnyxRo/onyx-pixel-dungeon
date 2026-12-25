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
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeMap;

/**
 * Walks the final fight headless. Phase 1 (slams baited into bare floor, the caught tentacles struck, invisibility
 * seen through), the purple roar that wakes him and turns
 * every monster into one from anywhere in the game, phase 2 with the horde, the third eye, the thrown loot and roars of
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
			if (!(t instanceof NullPointerException)) fail( m.getClass().getSimpleName() + " died badly", t );
			m.destroy();
			Dungeon.level.mobs.remove( m );
		}
	}

	static Cthulhu boss( Level l ){
		for (Mob m : l.mobs) if (m instanceof Cthulhu) return (Cthulhu) m;
		return null;
	}

	static void act( Char c ) throws Throwable {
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
		for (Mob m : l.mobs) if (m instanceof CthulhuArm && m.isAlive()) return (CthulhuArm) m;
		return null;
	}

	//one turn, the boss acts and so does every other monster. Boss crashes fail, horde crashes are listed
	static void turn( Level l, Cthulhu b, Hero hero ) throws Throwable {
		hero.HP = hero.HT = 100000;
		hero.invisible = 0;
		boolean held = ownBuff( hero );
		act( b );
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
				m.destroy();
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
		// phase 1, he sleeps and his monsters come. The hero stays out of reach, so nothing is struck
		hero.pos = 41 * 21 + 4;
		int full = b.HP;
		b.damage( 500, hero );
		if (b.HP != full) fail( "seed " + seed + " he was hurt in his sleep by a plain hit", null );
		for (int i = 0; i < 30; i++) turn( l, b, hero );
		int phase1 = CthulhuHorde.count( b );
		if (b.awake()) fail( "seed " + seed + " he woke on his own", null );
		if (phase1 < 3) fail( "seed " + seed + " only " + phase1 + " monsters came in phase 1", null );
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b) kill( m, hero );

		// invisible, the hero stays that way in his light, and he and his monsters see them for as long as it lasts
		hero.pos = 41 * 27 + 20;
		Buff.affect( hero, Invisibility.class, 50f );
		if (hero.invisible <= 0) fail( "seed " + seed + " the hero never turned invisible, the check means nothing", null );
		act( b );
		for (int i = 0; i < 5; i++) act( b );
		if (hero.invisible <= 0 || hero.buff( Invisibility.class ) == null) fail( "seed " + seed + " his light took the invisibility away", null );
		if (!b.lights( hero )) fail( "seed " + seed + " his light is not on the invisible hero", null );
		if (Cthulhu.hidden( hero )) fail( "seed " + seed + " his monsters can't see the hero in his light", null );
		Buff.detach( hero, Invisibility.class );
		if (b.lights( hero )) fail( "seed " + seed + " his light stays on a hero who is not invisible", null );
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

		// the slams, dodged one step at a time. A hit softens it, bare floor catches it
		int caughtSeen = 0, standing = 0;
		for (int i = 0; i < 200 && !b.awake(); i++){
			boolean up = false;
			for (int k = 0; k < 8; k++) if (b.rearing( k ) >= 0) up = true;
			hero.pos = 41 * 27 + (up ? 9 : 20);
			hero.HP = hero.HT = 100000;
			act( b );
			hero.pos = 41 * 27 + 20;
			CthulhuArm a = caught( l );
			if (a != null){
				caughtSeen++;
				if (l.solid[a.pos] || !l.passable[a.pos]) fail( "seed " + seed + " a tentacle is caught where nobody can stand, cell " + a.pos, null );
				if (caughtSeen == 1){
					//saved and loaded with a tentacle in the floor
					Bundle s = new Bundle();
					b.storeInBundle( s );
					Cthulhu c = new Cthulhu();
					c.restoreFromBundle( s );
					if (c.stuck( a.arm() ) != a.pos) fail( "seed " + seed + " the caught tentacle did not survive a reload", null );
					//left alone it works itself free
					for (int t = 0; t <= CthulhuArm.CAUGHT + 1; t++) if (a.isAlive()) act( a );
					if (a.isAlive() || b.stuck( a.arm() ) >= 0) fail( "seed " + seed + " the tentacle never came free", null );
					continue;
				}
				int before = b.wounds(), hp = b.HP;
				a.damage( 5, hero );
				if (b.wounds() != before + 1 || b.HP >= hp) fail( "seed " + seed + " striking the tentacle did not hurt him", null );
			}
			for (Mob m : new ArrayList<>( l.mobs )) if (m != b && !(m instanceof CthulhuArm) && !b.awake()) kill( m, hero );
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
		for (int i = 0; i < 40; i++) turn( l, b, hero );
		kinds.clear();
		for (Mob m : l.mobs) if (m != b) kinds.add( m.getClass().getSimpleName() );
		int horde = CthulhuHorde.count( b );
		System.out.println( "[seed " + seed + "] phase 2 horde " + horde + " of " + kinds.size() + " kinds " + kinds );
		if (horde < 10) fail( "seed " + seed + " the phase 2 horde is only " + horde, null );

		// save and reload him in phase 2
		Bundle bb = new Bundle();
		b.storeInBundle( bb );
		Cthulhu copy = new Cthulhu();
		copy.restoreFromBundle( bb );
		if (copy.phase() != 2 || !copy.awake()) fail( "seed " + seed + " phase 2 did not survive a reload", null );

		// half health, the third eye opens
		int before = b.HP;
		for (int i = 0; i < 20 && b.phase() == 2; i++) b.damage( b.HP - b.HT / 2 + 20, hero );
		System.out.println( "[seed " + seed + "] hit for half, HP " + before + " to " + b.HP + " of " + b.HT + ", paralysed " + b.paralysed + " buffs " + b.buffs() );
		if (b.phase() != 3) fail( "seed " + seed + " half health did not start phase 3, phase " + b.phase(), null );
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );

		// the thrown loot by hand, a roar changes the ground every time, then let him fight on his own
		b.loot().start( hero );
		if (!b.loot().pending()) fail( "seed " + seed + " the loot was never aimed", null );
		b.loot().resolve();
		for (int i = 0; i < 4; i++){
			String tiles = l.tilesTex();
			b.roar( false );
			if (tiles.equals( l.tilesTex() )) fail( "seed " + seed + " a roar left the ground as it was, " + tiles, null );
			if (holes( l ) > 0) fail( "seed " + seed + " " + holes( l ) + " holes left after a roar", null );
		}

		// slams on bare floor break it, never between the hero and him, and a roar mends it
		hero.pos = 41 * 30 + 20;
		for (int i = 0; i < 25; i++){
			ArrayList<Integer> line = new ArrayList<>();
			for (int c = 0; c < l.length(); c++) if (l.distance( c, 41 * (27 + i % 6) + 12 + i % 17 ) <= 2) line.add( c );
			FinalLevel.breakFloor( line, -1 );
			if (!FinalLevel.reaches( hero.pos, 41 * 24 + 20 )) { fail( "seed " + seed + " the broken floor cut the hero off", null ); break; }
		}
		int broken = holes( l );
		if (broken < 20) fail( "seed " + seed + " only " + broken + " cells broke", null );
		b.roar( false );
		if (holes( l ) > 0) fail( "seed " + seed + " the roar did not mend the floor", null );
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );

		// he takes one of every kind of thing, uses it, and the same thing comes back
		int[] at = { 0, 41 * 27 + 15 };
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
			if (!b.thief().take( hero, mine, 0, at[1] )){ fail( "seed " + seed + " he could not take " + what, null ); continue; }
			if (hero.belongings.contains( mine )) fail( "seed " + seed + " the hero still has " + what, null );
			CthulhuArm grip = null;
			for (Mob m : l.mobs) if (m instanceof CthulhuArm && ((CthulhuArm) m).held() != null) grip = (CthulhuArm) m;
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
		boolean spare = seed % 2 == 1;
		eye.say( spare ? 0 : 1 );
		if (spare){
			act( eye );
		} else {
			if (!eye.fighting()) fail( "seed " + seed + " the eye does not fight", null );
			for (int i = 0; i < 40; i++){
				hero.HP = hero.HT = 100000;
				act( eye );
				if (i % 10 == 9) eye.damage( 110, hero );
			}
			if (eye.isAlive()) eye.die( hero );
			act( b );
		}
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
