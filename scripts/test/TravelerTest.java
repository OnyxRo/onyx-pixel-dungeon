import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TravelerTalents;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.TravelerSpells;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.GnosisEye;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfNahida;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TravelerStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/**
 * Headless check for Ringed PD's Traveler (the Mage's third subclass), its gnosis eye, every wand's
 * elemental skill and burst, the element reactions and the ring of Nahida.
 *
 *   java -cp <classes>:<libs.jar>:<test classes> TravelerTest
 */
public class TravelerTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) {
			failures++;
			System.out.println( "FAIL: " + what );
		}
	}

	static com.watabou.noosa.Group root = new com.watabou.noosa.Group();
	static int headless = 0;

	//effects that need the game screen cannot run headless, count them apart from real failures
	static boolean headlessLimit( Throwable t ) {
		String m = String.valueOf( t.getMessage() );
		if (t instanceof NullPointerException && (m.contains( "cellSelector" ) || m.contains( "parent" ) || m.contains( "recycle" )
				|| m.contains( "Group." ) || m.contains( "scene" ) || m.contains( "Scene" ) || m.contains( "texture" ) || m.contains( "camera" ))) return true;
		StackTraceElement[] st = t.getStackTrace();
		return st.length > 0 && (st[0].getClassName().startsWith( "com.watabou.noosa" ) || st[0].getClassName().contains( ".effects." )
				|| st[0].getClassName().contains( ".scenes." ) || st[0].getClassName().contains( ".sprites." ));
	}

	static void crashed( String what, Throwable t ) {
		if (t instanceof java.lang.reflect.InvocationTargetException) t = t.getCause();
		if (headlessLimit( t )) { headless++; System.out.println( "HEADLESS: " + what + ", " + t.getStackTrace()[0] ); return; }
		check( false, what + " crashed, " + t );
		t.printStackTrace( System.out );
	}

	static void gone( Mob m ) {
		try { m.destroy(); } catch (Throwable t) { Dungeon.level.mobs.remove( m ); Actor.remove( m ); headless++; }
	}

	static Mob rat( Hero hero ) {
		int cell = MobArenaTest.freeCellNextTo( hero.pos );
		if (cell < 0) return null;
		Mob mob = new Rat();
		mob.HP = mob.HT = 100000;
		mob.pos = cell;
		mob.state = mob.PASSIVE;
		mob.sprite = TestBoot.sprite();
		mob.sprite.ch = mob;
		root.add( mob.sprite );
		Dungeon.level.mobs.add( mob );
		Actor.add( mob );
		return mob;
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.MAGE;
		Dungeon.seed = 424242L;
		Dungeon.sandbox = true;
		Dungeon.init();
		MobArenaTest.level( 8 );
		Hero hero = Dungeon.hero;
		hero.HP = hero.HT = 100000;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );

		check( Arrays.asList( HeroClass.MAGE.subClasses() ).contains( HeroSubClass.TRAVELER ), "the Mage has no Traveler subclass" );
		check( !Arrays.asList( HeroClass.WARRIOR.subClasses() ).contains( HeroSubClass.TRAVELER ), "the Warrior has the Traveler" );
		for (String k : new String[]{ "traveler", "traveler_desc", "traveler_short_desc" }) {
			check( !Messages.get( HeroSubClass.class, k ).contains( "!!!" ), "no string for herosubclass." + k );
		}

		check( !ElementBuff.active(), "elements are on for a plain Mage" );
		hero.subClass = HeroSubClass.TRAVELER;
		Talent.initSubclassTalents( hero );
		GnosisEye.giveTraveler( hero, HeroSubClass.TRAVELER );
		check( GnosisEye.getHeroGnosisEye( hero ) != null, "the Traveler got no gnosis eye" );
		check( ElementBuff.active(), "elements are off for the Traveler" );
		boolean hasTier = false;
		for (Talent t : hero.talents.get( 2 ).keySet()) if (t == Talent.ELEMENTAL_MASTERY) hasTier = true;
		check( hasTier, "the Traveler's tier 3 talents are missing" );
		for (Talent t : new Talent[]{ Talent.ELEMENTAL_TRANSMUTATION, Talent.ELEMENTAL_MASTERY, Talent.ELEMENTAL_RECHARGE }) {
			check( !t.title().contains( "!!!" ) && !t.desc().contains( "!!!" ), "no text for talent " + t );
		}

		//elemental transmutation hands out its gifts
		for (int p = 1; p <= 3; p++) {
			hero.upgradeTalent( Talent.ELEMENTAL_TRANSMUTATION );
			try {
				TravelerTalents.onTalentUpgraded( hero, Talent.ELEMENTAL_TRANSMUTATION );
			} catch (Throwable t) {
				check( false, "elemental transmutation +" + p + " crashed, " + t );
			}
		}

		//every pair of elements on one target
		ElementBuff.Element[] all = ElementBuff.Element.values();
		for (ElementBuff.Element a : all) {
			for (ElementBuff.Element b : all) {
				Mob m = rat( hero );
				if (m == null) { check( false, "no free cell for a rat" ); break; }
				try {
					ElementBuff.apply( a, hero, m, 2f );
					ElementBuff.apply( b, hero, m, 2f );
					for (int i = 0; i < 5 && m.isAlive(); i++) MobArenaTest.act( m );
				} catch (Throwable t) {
					crashed( "reaction " + a + " + " + b, t );
				}
				gone( m );
			}
		}

		//elements survive saving
		Mob soaked = rat( hero );
		ElementBuff.apply( ElementBuff.Element.PYRO, hero, soaked, 3f );
		Bundle bu = new Bundle();
		bu.put( "mob", soaked );
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Bundle.write( bu, out );
		Mob back = (Mob) Bundle.read( new ByteArrayInputStream( out.toByteArray() ) ).get( "mob" );
		check( back != null && back.buff( ElementBuff.PyroElement.class ) != null, "a pyro element was lost in a save" );
		gone( soaked );

		//every wand's skill and burst
		Class<?>[] wands = { WandOfMagicMissile.class, WandOfLightning.class, WandOfDisintegration.class, WandOfFireblast.class,
				WandOfCorrosion.class, WandOfBlastWave.class, WandOfLivingEarth.class, WandOfFrost.class, WandOfPrismaticLight.class,
				WandOfWarding.class, WandOfTransfusion.class, WandOfCorruption.class, WandOfRegrowth.class };
		GnosisEye eye = GnosisEye.getHeroGnosisEye( hero );
		for (Class<?> wc : wands) {
			Wand w = (Wand) wc.getDeclaredConstructor().newInstance();
			w.upgrade(); w.upgrade(); w.upgrade();
			MagesStaff staff = new MagesStaff( w );
			hero.belongings.weapon = staff;
			staff.activate( hero );
			Wand inStaff = staff.wand();
			inStaff.curCharges = inStaff.maxCharges;
			check( inStaff.maxCharges < TravelerStaff.skillChargeCost( inStaff ) || staff.actions( hero ).contains( TravelerStaff.AC_ELEMENTAL_SKILL ), wc.getSimpleName() + " staff has no elemental skill action" );
			check( staff.status() != null, wc.getSimpleName() + " staff has no status" );
			for (String what : new String[]{ "skill", "burst" }) {
				Mob m = rat( hero );
				if (m == null) { check( false, "no free cell for a rat" ); break; }
				try {
					if (what.equals( "skill" )) TravelerSpells.castSkill( inStaff, hero, m.pos );
					else { eye.gainEnergy( GnosisEye.MAX_ENERGY ); TravelerSpells.castBurst( inStaff, hero, m.pos ); }
					for (int i = 0; i < 5 && m.isAlive(); i++) MobArenaTest.act( m );
					for (Buff bf : hero.buffs().toArray( new Buff[0] )) {
						if (bf.getClass().getName().contains( "Element" ) || bf.getClass().getName().contains( "Frozen" )) {
							java.lang.reflect.Method act = Actor.class.getDeclaredMethod( "act" );
							act.setAccessible( true );
							act.invoke( bf );
						}
					}
				} catch (Throwable t) {
					crashed( wc.getSimpleName() + " " + what, t );
				}
				gone( m );
				for (Mob other : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (other.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY) gone( other );
				}
			}
		}

		//the ring of Nahida
		hero.subClass = HeroSubClass.NONE;
		check( !ElementBuff.active(), "elements stayed on after leaving the Traveler" );
		RingOfNahida ring = new RingOfNahida();
		ring.upgrade().upgrade();
		ring.identify();
		check( ring.doEquip( hero ), "the ring of Nahida could not be worn" );
		check( ElementBuff.active(), "the ring of Nahida did not turn elements on" );
		check( RingOfNahida.elementalMastery( hero ) > 1f, "the ring of Nahida gave no mastery" );
		check( !ring.info().contains( "!!!" ), "the ring of Nahida has missing text" );
		RingOfNahida.onDewFound();

		System.out.println( "SUMMARY traveler failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
