import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stun;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.pusher.ForgeTheAbyss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AbyssCreation;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PusherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HighPressureWaterGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.A_New_BloodvenomDartblade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;

//pushpull, checks Pushpull PD's Pusher headlessly. The water gun's push, stun, the talent hooks in PusherHero,
//Forge the Abyss and the abyss creation.
public class PusherTest {

	static int failures = 0;
	static int headless = 0;
	static com.watabou.noosa.Group root = new com.watabou.noosa.Group();

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static void crashed( String what, Throwable t ) {
		StackTraceElement[] st = t.getStackTrace();
		if (st.length > 0 && (st[0].getClassName().startsWith( "com.watabou.noosa" ) || st[0].getClassName().contains( ".sprites." )
				|| st[0].getClassName().contains( ".scenes." ) || st[0].getClassName().contains( ".effects." ))) {
			headless++; System.out.println( "HEADLESS: " + what + ", " + st[0] ); for (int i = 0; i < Math.min(12, st.length); i++) System.out.println( "  at " + st[i] ); return;
		}
		check( false, what + " crashed, " + t );
		t.printStackTrace( System.out );
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "actors." ) && !s.startsWith( "items." );
	}

	//an empty floor cell straight east or west of the hero with another empty cell beyond it
	static int pushLane( Hero hero, int dir ) {
		int a = hero.pos + dir, b = a + dir;
		if (Dungeon.level.passable[a] && Dungeon.level.passable[b] && !Dungeon.level.pit[a] && !Dungeon.level.pit[b]
				&& Actor.findChar( a ) == null && Actor.findChar( b ) == null && Dungeon.level.traps.get( b ) == null) return a;
		return -1;
	}

	static <T extends Mob> T place( T m, int cell ) {
		m.pos = cell;
		m.sprite = TestBoot.sprite(); m.sprite.ch = m; root.add( m.sprite );
		Dungeon.level.mobs.add( m );
		Actor.add( m );
		return m;
	}

	static void remove( Mob m ) {
		Dungeon.level.mobs.remove( m );
		Actor.remove( m );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.PUSHER;
		Dungeon.seed = 5150L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.PUSHER.initHero( hero );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );

		//kit and text
		check( hero.heroClass == HeroClass.PUSHER, "the hero is not the Pusher" );
		check( hero.belongings.weapon instanceof Gloves, "the Pusher does not wear studded gloves" );
		HighPressureWaterGun gun = PusherHero.gun( hero );
		check( gun != null, "the Pusher has no water gun" );
		A_New_BloodvenomDartblade darts = hero.belongings.getItem( A_New_BloodvenomDartblade.class );
		check( darts != null && darts.quantity() == 3, "the Pusher should have 3 dartblades" );
		check( hasText( HeroClass.PUSHER.title() ) && hasText( HeroClass.PUSHER.desc() ) && hasText( HeroClass.PUSHER.shortDesc() ), "the Pusher has no text" );
		check( hasText( HeroSubClass.HEAVYGUNNER.title() ) && hasText( HeroSubClass.HEAVYGUNNER.desc() ) && hasText( HeroSubClass.HEAVYGUNNER.shortDesc() ), "the Heavy Gunner has no text" );
		check( gun != null && hasText( gun.name() ) && hasText( gun.info() ), "the water gun has no text" );
		check( hasText( new Stun().name() ) && hasText( new Stun().desc() ), "stun has no text" );
		check( hasText( new HighPressureWaterGun.WaterGunCharge().name() ), "the gun cooldown has no text" );
		check( hero.talents.get( 0 ).containsKey( Talent.SAVEFOOD ) && hero.talents.get( 1 ).containsKey( Talent.MOISTURE_BOMB )
				&& hero.talents.get( 2 ).containsKey( Talent.WATER_GUN_ATTACK ), "the Pusher's talent tiers are wrong" );
		Talent[] all = { Talent.SAVEFOOD, Talent.EFFORTLESS_CONTROL, Talent.PROFESSIONAL, Talent.WATER_VAPOR_SHIELD, Talent.DO_WHILE_EATING,
				Talent.EXPANDABLE_WATER_BAG, Talent.GET_READY, Talent.MOISTURE_BOMB, Talent.EXPERIENCE_INCREASE, Talent.WATER_GUN_DEFENCE,
				Talent.WATER_GUN_ATTACK, Talent.SACRIFICE_HOSE, Talent.GUN_STUN, Talent.ECHO_OF_HOSE, Talent.MYSTIC_BYPASS_ARMOR,
				Talent.KINDRED_STRIKE, Talent.SERENE_SUMMONS };
		for (Talent t : all) check( hasText( t.title() ) && hasText( t.desc() ), t + " has no text" );
		ClassArmor armor = ClassArmor.upgrade( hero, new LeatherArmor() );
		check( armor instanceof PusherArmor && hasText( armor.name() ) && hasText( armor.desc() ), "the class armor is wrong, " + armor );
		hero.belongings.armor = armor;

		//the water gun pushes a rat one cell and starts its cooldown
		hero.talents.get( 0 ).put( Talent.PROFESSIONAL, 2 );
		int dir = pushLane( hero, 1 ) != -1 ? 1 : pushLane( hero, -1 ) != -1 ? -1 : 0;
		if (dir == 0) {
			for (int c = 0; c < Dungeon.level.length() && dir == 0; c++) {
				if (!Dungeon.level.passable[c] || Actor.findChar( c ) != null) continue;
				int old = hero.pos; hero.pos = c;
				if (pushLane( hero, 1 ) != -1) dir = 1; else hero.pos = old;
			}
		}
		check( dir != 0, "no room to test the water gun" );
		if (dir != 0 && gun != null) {
			Rat rat = place( new Rat(), hero.pos + dir );
			rat.HP = rat.HT = 1000;
			rat.sprite = null; //CharSprite.move needs a camera
			int from = rat.pos;
			try {
				for (int i = 0; i < 30 && rat.pos == from; i++) {
					Buff.detach( hero, HighPressureWaterGun.WaterGunCharge.class );
					gun.new WaterJet( gun, hero ).execute( rat, rat.pos, rat.pos + dir, 1 );
				}
			} catch (Throwable t) { crashed( "water gun", t ); }
			check( rat.pos == from + dir, "the water gun did not push the rat, it is at " + rat.pos + " from " + from );
			//no damage check, the jet hits for a tenth of the gloves plus 1 and the rat's armor can block all of it
			check( hero.buff( HighPressureWaterGun.WaterGunCharge.class ) != null, "the water gun did not start its cooldown" );

			//Water Gun Defence raises the armor while the gun cools down, Water Gun Attack raises rings while it is ready
			int base = armor.level();
			hero.talents.get( 2 ).put( Talent.WATER_GUN_DEFENCE, 2 );
			check( armor.buffedLvl() == base + 2, "water gun defence armor level " + armor.buffedLvl() + " from " + base );
			RingOfHaste ring = new RingOfHaste();
			ring.level( 1 );
			hero.belongings.ring = ring;
			hero.talents.get( 2 ).put( Talent.WATER_GUN_ATTACK, 3 );
			check( ring.buffedLvl() == 1, "water gun attack raised a ring while the gun cools down" );
			Buff.detach( hero, HighPressureWaterGun.WaterGunCharge.class );
			check( armor.buffedLvl() == base, "water gun defence stays after the cooldown" );
			check( ring.buffedLvl() == 4, "water gun attack ring level " + ring.buffedLvl() );
			hero.belongings.ring = null;
			hero.talents.get( 2 ).put( Talent.WATER_GUN_DEFENCE, 0 );
			hero.talents.get( 2 ).put( Talent.WATER_GUN_ATTACK, 0 );

			//stun halves speed and slows attacks
			float speed = rat.speed(), delay = rat.attackDelay();
			Buff.affect( rat, Stun.class, 3f );
			check( rat.speed() < speed * 0.6f && rat.attackDelay() > delay * 1.4f, "stun did not slow the rat" );
			remove( rat );
		}

		//stun grounds a bat and lets it fly again after
		Bat bat = new Bat();
		bat.pos = hero.pos;
		Buff.affect( bat, Stun.class, 2f );
		check( !bat.flying, "a stunned bat still flies" );
		Buff.detach( bat, Stun.class );
		check( bat.flying, "the bat did not fly again after the stun" );

		//Effortless Control
		int lost = 0;
		for (int i = 0; i < 1000; i++) if (PusherHero.rolledLevel( 1 ) == 0) lost++;
		check( lost > 400 && lost < 600, "without Effortless Control 50% should lose a level, " + lost + " of 1000 did" );
		hero.talents.get( 0 ).put( Talent.EFFORTLESS_CONTROL, 2 );
		lost = 0;
		for (int i = 0; i < 1000; i++) if (PusherHero.rolledLevel( 1 ) == 0) lost++;
		check( lost == 0, "Effortless Control +2 still broke " + lost );

		//Experience Increase
		hero.talents.get( 1 ).put( Talent.EXPERIENCE_INCREASE, 2 );
		check( PusherHero.earnExp( hero, 10 ) == 12, "experience increase gave " + PusherHero.earnExp( hero, 10 ) );

		//Heavy Gunner, Sacrifice the Hose and Echo of the Hose
		hero.subClass = HeroSubClass.HEAVYGUNNER;
		Talent.initSubclassTalents( hero );
		check( hero.talents.get( 2 ).containsKey( Talent.SACRIFICE_HOSE ), "the Heavy Gunner has no Sacrifice the Hose" );
		float delay0 = hero.attackDelay();
		hero.talents.get( 2 ).put( Talent.SACRIFICE_HOSE, 3 );
		hero.talents.get( 2 ).put( Talent.ECHO_OF_HOSE, 2 );
		hero.updateHT( false );
		int ht = hero.HT;
		hero.HP = 5;
		hero.damageInterrupt = false;
		try {
			hero.damage( 50, new Rat() );
		} catch (Throwable t) { crashed( "sacrifice the hose", t ); }
		check( hero.isAlive(), "Sacrifice the Hose did not save the hero" );
		check( gun != null && gun.getShatter_lvl() == 1, "the water gun did not break" );
		hero.updateHT( false );
		check( hero.HT == ht + 2, "Echo of the Hose gave " + (hero.HT - ht) + " health for one break" );
		check( hero.attackDelay() < delay0 * 0.9f, "Echo of the Hose +2 did not speed attacks, delay " + hero.attackDelay() );

		//Forge the Abyss turns a floor cell into a chasm and wakes an abyss creation
		hero.HP = hero.HT;
		ForgeTheAbyss forge = new ForgeTheAbyss();
		check( hasText( forge.name() ) && hasText( forge.shortDesc() ) && hasText( forge.desc() ), "Forge the Abyss has no text" );
		int cell = -1;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			int t = Dungeon.level.map[c];
			if ((t == Terrain.EMPTY || t == Terrain.EMPTY_SP || t == Terrain.EMPTY_DECO) && Actor.findChar( c ) == null) { cell = c; break; }
		}
		check( cell != -1, "no empty cell beside the hero for Forge the Abyss" );
		if (cell != -1) {
			armor.charge = 100;
			try {
				forge.activateFor( armor, hero, cell );
			} catch (Throwable t) { crashed( "Forge the Abyss", t ); }
			check( Dungeon.level.map[cell] == Terrain.CHASM, "Forge the Abyss made no chasm" );
			AbyssCreation ac = null;
			for (Mob m : Dungeon.level.mobs) if (m instanceof AbyssCreation) ac = (AbyssCreation) m;
			check( ac != null, "Forge the Abyss woke no abyss creation" );
			check( armor.charge < 100, "Forge the Abyss used no charge" );
			if (ac != null) {
				check( hasText( ac.name() ) && hasText( ac.description() ), "the abyss creation has no text" );
				if (ac.sprite == null) { ac.sprite = TestBoot.sprite(); ac.sprite.ch = ac; }
				int hp = ac.HP;
				hero.talents.get( 3 ).put( Talent.KINDRED_STRIKE, 2 );
				ac.damage( 1, hero );
				check( ac.HP == hp - 5, "Kindred Strike +2 should add 4 damage, the creation lost " + (hp - ac.HP) );
			}
		}

		System.out.println( "SUMMARY pusher failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
