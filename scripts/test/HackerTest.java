import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AliceThresholdBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArchitectMapping;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hacked;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Overclock;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HackerHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.hacker.BroadcastStorm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.PortableTerminal;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.CrackedTerminal;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.watabou.utils.Bundle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Headless check for Ringed PD's Hacker: the kit, hacks and heat, Overclock, the Trojan Master, the
 * Architect's ring mapping, Broadcast Storm, Breadth-First Search, saving, and the Threshold Line challenge.
 */
public class HackerTest {

	static int failures = 0;
	static int headless = 0;
	static com.watabou.noosa.Group root = new com.watabou.noosa.Group();

	static void check( boolean ok, String what ) {
		if (!ok) {
			failures++;
			System.out.println( "FAIL: " + what );
		}
	}

	static void crashed( String what, Throwable t ) {
		StackTraceElement[] st = t.getStackTrace();
		if (st.length > 0 && (st[0].getClassName().startsWith( "com.watabou.noosa" ) || st[0].getClassName().contains( ".sprites." )
				|| st[0].getClassName().contains( ".scenes." ) || st[0].getClassName().contains( ".effects." ))) {
			headless++; System.out.println( "HEADLESS: " + what + ", " + st[0] ); return;
		}
		check( false, what + " crashed, " + t );
		t.printStackTrace( System.out );
	}

	static Mob rat( Hero hero, int hp ) {
		int cell = MobArenaTest.freeCellNextTo( hero.pos );
		for (int i = 0; cell < 0 && i < Dungeon.level.length(); i++) if (Dungeon.level.passable[i] && Actor.findChar( i ) == null) cell = i;
		if (cell < 0) return null;
		Mob mob = new Rat();
		mob.HP = mob.HT = hp;
		mob.pos = cell;
		mob.state = mob.PASSIVE;
		mob.sprite = TestBoot.sprite();
		mob.sprite.ch = mob;
		root.add( mob.sprite );
		Dungeon.level.mobs.add( mob );
		Actor.add( mob );
		return mob;
	}

	static void gone( Mob m ) {
		try { m.destroy(); } catch (Throwable t) { Dungeon.level.mobs.remove( m ); Actor.remove( m ); headless++; }
	}

	static Hero start( int challenges ) {
		GamesInProgress.selectedClass = HeroClass.HACKER;
		Dungeon.seed = 777L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = challenges; //init reads the settings
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.HACKER.initHero( hero ); //the arena floor makes a fresh hero
		hero.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( hero.fieldOfView, true );
		if (Dungeon.level.heroFOV == null) Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( Dungeon.level.heroFOV, true );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		return hero;
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		Hero hero = start( 0 );
		hero.HP = hero.HT = 100000;

		PortableTerminal terminal = hero.belongings.getItem( PortableTerminal.class );
		check( terminal != null, "the Hacker has no portable terminal" );
		check( hero.belongings.ring instanceof RingOfEvasion, "the Hacker has no ring of evasion" );
		check( !terminal.info().contains( "!!!" ), "the terminal has missing text" );
		check( RemainsItem.get( HeroClass.HACKER ) instanceof CrackedTerminal, "the Hacker's remains are not a cracked terminal" );
		check( AliceThresholdBuff.scaleGold( 50 ) == 50, "gold is scaled without the challenge" );

		//an active hack takes two stacks of max HP and heats the terminal
		Mob m = rat( hero, 20 );
		float before = terminal.temperature();
		try {
			check( PortableTerminal.activeHack( hero, m, PortableTerminal.activeHackLayers( hero ) ), "an active hack failed" );
		} catch (Throwable t) { crashed( "active hack", t ); }
		Hacked h = m.buff( Hacked.class );
		check( h != null && h.layers == 2, "the rat has no two hack stacks" );
		check( m.HT == 18, "max HP after two stacks is " + m.HT );
		check( terminal.temperature() > before, "the terminal did not heat up" );

		//a hit adds a co-op stack
		try {
			HackerHero.attackProc( hero, m, 3 );
		} catch (Throwable t) { crashed( "co-op hack", t ); }
		check( m.buff( Hacked.class ).layers == 3, "a hit gave no co-op stack" );

		//hacks survive saving, and the max HP is not cut twice
		Bundle bu = new Bundle();
		bu.put( "mob", m );
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Bundle.write( bu, out );
		Mob back = (Mob) Bundle.read( new ByteArrayInputStream( out.toByteArray() ) ).get( "mob" );
		check( back.buff( Hacked.class ) != null && back.buff( Hacked.class ).layers == 3, "hacks were lost in a save" );
		check( back.HT == 17, "max HP after loading is " + back.HT );

		//hacking a rat down to 0 max HP kills it
		Mob small = rat( hero, 2 );
		try {
			PortableTerminal.hackTarget( hero, small, 5, 0f );
		} catch (Throwable t) { crashed( "lethal hack", t ); }
		check( !small.isAlive(), "a rat with no max HP left is alive" );

		//overheating stops everything but forced co-op hacks
		terminal.addHeatForced( 1000 );
		check( terminal.isOverheated(), "the terminal did not overheat" );
		check( !PortableTerminal.activeHack( hero, m, 2 ), "an overheated terminal still hacked" );
		for (int i = 0; i < 3000 && terminal.isOverheated(); i++) terminal.tickCooling( hero );
		check( !terminal.isOverheated(), "the terminal never cooled down" );

		//Overclock
		Buff.affect( hero, Overclock.class );
		check( HackerHero.accuracy( hero ) == 2f && HackerHero.attackDelay( hero, 1f ) < 0.4f, "overclock gave no bonus" );
		Buff.detach( hero, Overclock.class );

		//the Trojan Master turns damage into stacks
		hero.subClass = HeroSubClass.TROJAN_MASTER;
		Talent.initSubclassTalents( hero );
		int layers = m.buff( Hacked.class ).layers;
		int dealt = HackerHero.attackProc( hero, m, 4 );
		check( dealt == 0, "the Trojan Master dealt physical damage" );
		check( m.buff( Hacked.class ).layers == layers + 5, "the Trojan Master's hit gave " + (m.buff( Hacked.class ).layers - layers) + " stacks" );
		hero.upgradeTalent( Talent.KERNEL_BREACH );
		hero.upgradeTalent( Talent.FANCY_INVASION );
		hero.upgradeTalent( Talent.SUBNET_BROADCAST );
		try {
			for (int i = 0; i < 10 && m.isAlive(); i++) MobArenaTest.act( m );
			PortableTerminal.activeHack( hero, m, 2 );
		} catch (Throwable t) { crashed( "Trojan Master talents", t ); }
		gone( m );

		//Broadcast Storm hits and hacks what is in view
		Mob s1 = rat( hero, 500 );
		try {
			BroadcastStorm.Storm storm = Buff.affect( hero, BroadcastStorm.Storm.class );
			storm.set( 5 );
			for (int i = 0; i < 6; i++) storm.act();
		} catch (Throwable t) { crashed( "broadcast storm", t ); }
		check( s1.buff( Hacked.class ) != null, "broadcast storm hacked nothing" );
		gone( s1 );

		//the Architect maps rings in the backpack
		hero.subClass = HeroSubClass.ARCHITECT;
		hero.talents.get( 2 ).clear();
		Talent.initSubclassTalents( hero );
		HackerHero.onSubclassChosen( hero, HeroSubClass.ARCHITECT );
		ArchitectMapping map = hero.buff( ArchitectMapping.class );
		check( map != null, "the Architect has no ring mapping" );
		RingOfHaste haste = new RingOfHaste();
		haste.identify();
		haste.upgrade(); haste.upgrade(); haste.upgrade();
		haste.collect();
		hero.upgradeTalent( Talent.STABLE_MAPPING );
		try { map.act(); } catch (Throwable t) { crashed( "ring mapping", t ); }
		check( haste.isMapped(), "a ring in the backpack was not mapped" );
		check( Ring.getBonus( hero, RingOfHaste.Haste.class ) == 2, "a mapped +3 ring at Stable Mapping +1 gives " + Ring.getBonus( hero, RingOfHaste.Haste.class ) );
		haste.detach( hero.belongings.backpack );
		try { map.act(); } catch (Throwable t) { crashed( "ring unmapping", t ); }
		check( !haste.isMapped() && Ring.getBonus( hero, RingOfHaste.Haste.class ) == 0, "a dropped ring stayed mapped" );

		//Breadth-First Search
		hero.upgradeTalent( Talent.BFS_SEARCH );
		try { hero.search( true ); } catch (Throwable t) { crashed( "breadth-first search", t ); }
		check( HackerHero.searchCells( hero, false ) != null, "breadth-first search found no cells" );

		//the Threshold Line challenge
		hero = start( Challenges.ALICE_THRESHOLD );
		Dungeon.gold = 0;
		AliceThresholdBuff.start( hero ); //the arena hero is made after the run starts
		check( Dungeon.gold >= 1000, "the loan gave " + Dungeon.gold + " gold" );
		check( hero.buff( AliceThresholdBuff.class ) != null, "no loan buff" );
		int gold = Dungeon.gold;
		hero.live();
		check( Dungeon.gold == gold, "the loan was paid out twice" );
		Dungeon.gold = 500;
		check( AliceThresholdBuff.scaleGold( 100 ) == 50, "half the loan should halve pickups" );
		AliceThresholdBuff.onLevelUp( hero );
		check( Dungeon.gold == 400, "a level up repaid " + (500 - Dungeon.gold) );
		Mob r = rat( hero, 5 );
		int heapsBefore = Dungeon.level.heaps.size;
		try { r.die( hero ); } catch (Throwable t) { crashed( "kill under the loan", t ); }
		check( Dungeon.level.heaps.size > heapsBefore || Dungeon.level.heaps.get( r.pos ) != null, "a kill dropped no extra gold" );
		check( !AliceThresholdBuff.class.getSimpleName().isEmpty() && !new AliceThresholdBuff().desc().contains( "!!!" ), "the loan has missing text" );

		System.out.println( "SUMMARY hacker failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
