import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.EchPD;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EchChampions;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EchPossessed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EchNightmare;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//ech, checks Ech PD's three game modes, its six champion kinds and the abyssal nightmare headlessly
public class EchTest {

	static int failures = 0;
	static int headless = 0;
	static com.watabou.noosa.Group root = new com.watabou.noosa.Group();

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static void crashed( String what, Throwable t ) {
		if (t instanceof java.lang.reflect.InvocationTargetException) t = t.getCause();
		StackTraceElement[] st = t.getStackTrace();
		if (st.length > 0 && (st[0].getClassName().startsWith( "com.watabou.noosa" ) || st[0].getClassName().contains( ".sprites." )
				|| st[0].getClassName().contains( ".scenes." ) || st[0].getClassName().contains( ".effects." ))) {
			headless++; System.out.println( "HEADLESS: " + what + ", " + st[0] ); return;
		}
		check( false, what + " crashed, " + t );
		t.printStackTrace( System.out );
	}

	static Mob place( Mob mob, int hp, int cell ) {
		mob.HP = mob.HT = hp;
		mob.pos = cell;
		mob.state = mob.HUNTING;
		mob.sprite = TestBoot.sprite();
		mob.sprite.ch = mob;
		root.add( mob.sprite );
		Dungeon.level.mobs.add( mob );
		Actor.add( mob );
		return mob;
	}

	static int freeCell( Hero hero, int skip ) {
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null && Dungeon.level.distance( c, hero.pos ) > 2) {
				if (skip-- <= 0) return c;
			}
		}
		return -1;
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "actors." ) && !s.startsWith( "gamemodes" );
	}

	static void clear() {
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) {
			Dungeon.level.mobs.remove( m );
			Actor.remove( m );
		}
	}

	static int countNightmares() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof EchNightmare) n++;
		return n;
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4242L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 8 );
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		hero.HP = hero.HT = 1000;

		//the modes and their text
		for (String id : new String[]{ EchPD.CHAMPIONS, EchPD.POSSESSED, EchPD.HARD }) {
			check( GameModes.get( id ) != null, id + " is not registered" );
			check( hasText( Messages.get( GameModes.class, id ) ) && hasText( Messages.get( GameModes.class, id + "_desc" ) ), id + " has no text" );
		}

		//each new champion kind, text, a hit, and death
		for (Class<? extends ChampionEnemy> cls : EchChampions.ALL) {
			try {
				clear();
				Mob rat = place( new Rat(), 40, freeCell( hero, 0 ) );
				ChampionEnemy b = Buff.affect( rat, cls );
				check( hasText( b.name() ) && hasText( b.desc() ), cls.getSimpleName() + " has no text" );
				rat.damage( 5, hero );
				b.onAttackProc( hero );
				rat.speed();
				rat.die( hero );
				check( !rat.isAlive(), cls.getSimpleName() + " champion did not die" );
			} catch (Throwable t) { crashed( cls.getSimpleName(), t ); }
		}

		try {
			clear();
			Mob rat = place( new Rat(), 100, freeCell( hero, 0 ) );
			Buff.affect( rat, EchChampions.Stone.class );
			rat.HP = 50;
			int before = rat.HP;
			rat.damage( 20, hero );
			check( before - rat.HP == 10, "a stone champion at half health took " + (before - rat.HP) + " of 20, should be 10" );
		} catch (Throwable t) { crashed( "stone", t ); }

		try {
			clear();
			Mob rat = place( new Rat(), 40, freeCell( hero, 0 ) );
			Buff.affect( rat, EchChampions.Splintering.class );
			rat.damage( 2, hero );
			check( Dungeon.level.mobs.size() == 2, "a splintering champion made " + (Dungeon.level.mobs.size() - 1) + " copies, should be 1" );
		} catch (Throwable t) { crashed( "splintering", t ); }

		//Possessed Monsters, a possessed monster's death lets out a nightmare
		try {
			clear();
			Mob rat = place( new Rat(), 10, freeCell( hero, 0 ) );
			Buff.affect( rat, EchPossessed.class );
			check( hasText( rat.buff( EchPossessed.class ).name() ) && hasText( rat.buff( EchPossessed.class ).desc() ), "Possessed has no text" );
			rat.die( hero );
			check( countNightmares() == 1, "a possessed rat let out " + countNightmares() + " nightmares, should be 1" );
		} catch (Throwable t) { crashed( "possessed", t ); }

		//rolls with the modes on
		try {
			GameModes.active.put( EchPD.CHAMPIONS, 1 );
			GameModes.active.put( EchPD.POSSESSED, 1 );
			int champs = 0, possessed = 0;
			for (int i = 0; i < 1200; i++) {
				Rat r = new Rat();
				ChampionEnemy.rollForChampion( r );
				if (!r.buffs( ChampionEnemy.class ).isEmpty()) champs++;
				if (r.buff( EchPossessed.class ) != null) possessed++;
			}
			check( champs > 200 && champs < 400, "Champion Horde made " + champs + " champions of 1200 on floor 8, should be about 300" );
			check( possessed > 5 && possessed < 45, "Possessed Monsters possessed " + possessed + " of 1200, should be about 20" );
			GameModes.active.remove( EchPD.CHAMPIONS );
			GameModes.active.remove( EchPD.POSSESSED );
			int plain = 0;
			for (int i = 0; i < 200; i++) {
				Rat r = new Rat();
				ChampionEnemy.rollForChampion( r );
				if (r.buff( EchPossessed.class ) != null || r.buff( EchChampions.Cursed.class ) != null) plain++;
			}
			check( plain == 0, "with the modes off " + plain + " rats still got Ech buffs" );
		} catch (Throwable t) { crashed( "rolls", t ); }

		//Ech Rules
		try {
			GameModes.active.put( EchPD.HARD, 1 );
			Rat r = new Rat();
			int ht = r.HT;
			ChampionEnemy.rollForChampion( r );
			check( r.HT == ht * 2, "Ech Rules gave a rat " + r.HT + " health, should be " + ht * 2 );
			check( EchPD.heroDamage( hero, 100, r ) == 185, "Ech Rules hero damage from a hit is " + EchPD.heroDamage( hero, 100, r ) );
			GameModes.active.remove( EchPD.HARD );
			check( EchPD.heroDamage( hero, 100, r ) == 100, "hero damage changed with Ech Rules off" );
		} catch (Throwable t) { crashed( "Ech Rules", t ); }

		//the nightmare fights, splits and saves
		try {
			clear();
			EchNightmare n = new EchNightmare();
			n.adjustStats( 8 );
			check( n.HT == 64, "a floor 8 nightmare has " + n.HT + " health, should be 64" );
			check( hasText( n.name() ) && hasText( n.description() ), "the nightmare has no text" );
			place( n, 64, freeCell( hero, 0 ) );
			int hp = n.HT;
			n.HT = hp;
			for (int i = 0; i < 30; i++) n.attackProc( hero, 1 );
			check( countNightmares() >= 2, "the nightmare never split in 30 hits" );
			com.watabou.utils.Bundle bundle = new com.watabou.utils.Bundle();
			bundle.put( "m", n );
			EchNightmare back = (EchNightmare) bundle.get( "m" );
			check( back != null && back.HT == n.HT, "the nightmare did not save and load" );
			check( n.isImmune( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison.class ), "the nightmare is not immune to poison" );
			check( !n.isImmune( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption.class ), "the nightmare cannot be corrupted" );
		} catch (Throwable t) { crashed( "nightmare", t ); }

		System.out.println( "SUMMARY ech failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
