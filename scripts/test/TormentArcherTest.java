import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TormentArcher;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.torment.SharpEye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Arrow;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.TormentArcherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.OldBow;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Torment PD's Archer. Kit, the 15% damage taken, and the Sharp Eye ability.
public class TormentArcherTest {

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
			headless++; System.out.println( "HEADLESS: " + what + ", " + st[0] ); return;
		}
		check( false, what + " crashed, " + t );
		t.printStackTrace( System.out );
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "actors." ) && !s.startsWith( "items." );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.TM_ARCHER;
		Dungeon.seed = 713L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.TM_ARCHER.initHero( hero );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );

		check( hero.heroClass == HeroClass.TM_ARCHER, "the hero is not the Archer" );
		check( hero.belongings.weapon instanceof OldBow, "the Archer does not hold the old bow" );
		Arrow arrows = hero.belongings.getItem( Arrow.class );
		check( arrows != null && arrows.quantity() == 50, "the Archer should have 50 arrows, has " + (arrows == null ? 0 : arrows.quantity()) );
		check( new PotionOfParalyticGas().isKnown(), "paralytic gas is not known" );
		check( hasText( HeroClass.TM_ARCHER.title() ) && hasText( HeroClass.TM_ARCHER.desc() ) && hasText( HeroClass.TM_ARCHER.shortDesc() ), "the Archer has no text" );
		check( TormentArcher.damageTaken( hero, 20 ) == 23, "20 damage became " + TormentArcher.damageTaken( hero, 20 ) + ", should be 23" );
		check( TormentArcher.damageTaken( new Rat(), 20 ) == 20, "a rat took more damage" );

		ClassArmor armor = ClassArmor.upgrade( hero, new com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor() );
		check( armor instanceof TormentArcherArmor && hasText( armor.name() ) && hasText( armor.desc() ), "the class armor is wrong, " + armor );

		//Sharp Eye on a rat in sight
		Mob rat = new Rat();
		rat.HP = rat.HT = 100;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) { rat.pos = c; break; }
		}
		rat.sprite = TestBoot.sprite(); rat.sprite.ch = rat; root.add( rat.sprite );
		Dungeon.level.mobs.add( rat );
		Actor.add( rat );
		Dungeon.level.heroFOV[rat.pos] = true;
		hero.talents.get( 3 ).put( Talent.TM_BLINDING_GAZE, 1 );
		armor.charge = 100;
		SharpEye eye = new SharpEye();
		check( hasText( eye.name() ) && hasText( eye.shortDesc() ) && hasText( eye.desc() ), "Sharp Eye has no text" );
		try {
			eye.activateFor( armor, hero, null );
		} catch (Throwable t) { crashed( "Sharp Eye", t ); }
		check( rat.buff( Burning.class ) != null, "Sharp Eye did not set the rat on fire" );
		check( rat.buff( Roots.class ) != null, "Sharp Eye did not root the rat" );
		check( rat.buff( Blindness.class ) != null, "Blinding Gaze did not blind the rat" );
		check( armor.charge < 100, "Sharp Eye used no charge" );

		System.out.println( "SUMMARY tormentarcher failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
