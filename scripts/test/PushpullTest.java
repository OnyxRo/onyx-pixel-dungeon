import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.A_New_Prayer;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.A_New_RefiningRing;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.A_New_Gravitometer;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.A_New_LifeStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.A_New_DesperateThreeBlades;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.A_New_sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.A_New_BloodvenomDartblade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;
import java.util.Arrays;

//pushpull, checks Pushpull PD's items headlessly
public class PushpullTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "items." ) && !s.contains( "a_new" );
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

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4244L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }

		//text
		Item[] items = { new A_New_sword(), new A_New_DesperateThreeBlades(), new A_New_BloodvenomDartblade(),
				new A_New_RefiningRing(), new A_New_Gravitometer(), new A_New_LifeStaff() };
		for (Item it : items) {
			it.identify();
			check( hasText( it.name() ) && hasText( it.desc() ) && hasText( it.info() ), it.getClass().getSimpleName() + " has no text" );
		}
		check( hasText( new A_New_Prayer().name() ) && hasText( new A_New_Prayer().desc() ), "prayer has no text" );
		check( Arrays.asList( Generator.Category.WEP_T1.classes ).contains( A_New_DesperateThreeBlades.class ), "three blades not in the tier 1 list" );

		//ring of refining raises the hero's weapon and armor levels, not other weapons
		Dagger dagger = new Dagger(); dagger.identify();
		hero.belongings.weapon = dagger;
		LeatherArmor armor = new LeatherArmor(); armor.identify();
		hero.belongings.armor = armor;
		Dagger loose = new Dagger(); loose.identify();
		int wBase = dagger.buffedLvl(), aBase = armor.buffedLvl();
		A_New_RefiningRing ring = new A_New_RefiningRing();
		ring.identify();
		ring.upgrade();
		check( ring.doEquip( hero ), "ring would not equip" );
		check( dagger.buffedLvl() == wBase + 2, "refining ring weapon level " + dagger.buffedLvl() );
		check( armor.buffedLvl() == aBase + 2, "refining ring armor level " + armor.buffedLvl() );
		check( loose.buffedLvl() == 0, "refining ring raised a weapon the hero does not hold" );
		ring.doUnequip( hero, false );
		check( dagger.buffedLvl() == wBase, "refining ring bonus stays after taking it off" );

		//gravitometer makes the hero float while carried
		A_New_Gravitometer grav = new A_New_Gravitometer();
		grav.collect();
		check( hero.flying, "gravitometer did not lift the hero" );
		grav.detach( hero.belongings.backpack );
		check( !hero.flying, "hero still floats after dropping the gravitometer" );

		//life staff rolls a level, can be upgraded, and heals on a zap
		for (int i = 0; i < 20; i++) {
			A_New_LifeStaff s = (A_New_LifeStaff) new A_New_LifeStaff().random();
			check( s.level() >= 1 && s.level() <= 4, "life staff rolled level " + s.level() );
		}
		A_New_LifeStaff staff = new A_New_LifeStaff();
		staff.upgrade();
		check( staff.level() == 1, "life staff upgrade did nothing" );

		Mob rat = ratNextTo( hero );
		check( rat != null, "no room for a rat" );
		if (rat != null) {
			//three blades, the attacker takes double, the hero takes half of what he deals
			A_New_DesperateThreeBlades blades = new A_New_DesperateThreeBlades();
			blades.identify();
			hero.belongings.weapon = blades;
			hero.HP = hero.HT = 1000;
			int ratHp = rat.HP;
			hero.damageInterrupt = false; hero.damage( 10, rat );
			check( rat.HP == ratHp - 20, "three blades returned " + (ratHp - rat.HP) );
			check( hero.HP == 990, "hero took " + (1000 - hero.HP) );
			int heroHp = hero.HP;
			hero.damageInterrupt = false; rat.damage( 10, hero );
			check( hero.HP == heroHp - 5, "three blades cut the hero for " + (heroHp - hero.HP) );

			//prayer from the greatsword makes the hero untouchable and slow
			A_New_sword sword = new A_New_sword();
			hero.belongings.weapon = sword;
			float speed = hero.speed();
			sword.proc( hero, rat, 1 );
			check( hero.buff( A_New_Prayer.class ) != null, "greatsword gave no prayer" );
			heroHp = hero.HP;
			hero.damageInterrupt = false; hero.damage( 50, rat );
			check( hero.HP == heroHp, "prayer let damage through" );
			check( hero.speed() < speed, "prayer did not slow the hero" );
			Buff.detach( hero, A_New_Prayer.class );

			//dartblade makes the target bleed
			new A_New_BloodvenomDartblade().proc( hero, rat, 1 );
			check( rat.buff( Bleeding.class ) != null, "dartblade gave no bleeding" );
		}

		System.out.println( "SUMMARY pushpull failures=" + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
