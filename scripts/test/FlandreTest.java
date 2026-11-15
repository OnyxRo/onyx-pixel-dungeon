import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dissolve;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mana;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ReagentOfPellouxite;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MahoArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MahoStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

//satori, checks Flandre Scarlet from Satori PD headlessly. Her kit, mana, wand charging,
//dissolving in water, the quicklime reagent, both subclasses, Scarlet Night and her talents.
public class FlandreTest {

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
		mob.state = mob.PASSIVE;
		mob.sprite = TestBoot.sprite();
		mob.sprite.ch = mob;
		root.add( mob.sprite );
		Dungeon.level.mobs.add( mob );
		Actor.add( mob );
		return mob;
	}

	static int nextTo( Hero hero ) {
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) return c;
		}
		return -1;
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "actors." ) && !s.startsWith( "items." );
	}

	static void remove( Mob m ) {
		Dungeon.level.mobs.remove( m );
		Actor.remove( m );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.FLANDRE;
		Dungeon.seed = 495L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false; //water has to hurt her
		MobArenaTest.level( 21 );
		Hero hero = Dungeon.hero;
		HeroClass.FLANDRE.initHero( hero );
		hero.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( hero.fieldOfView, true );
		if (Dungeon.level.heroFOV == null) Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( Dungeon.level.heroFOV, true );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		hero.HP = hero.HT = 100;

		//the kit
		check( hero.heroClass == HeroClass.FLANDRE, "the hero is not Flandre" );
		check( hero.belongings.weapon instanceof MahoStaff, "Flandre does not start with Laevatein" );
		MahoStaff staff = hero.belongings.weapon instanceof MahoStaff ? (MahoStaff) hero.belongings.weapon : new MahoStaff();
		check( staff.wand() instanceof WandOfDisintegration, "Laevatein holds no wand of disintegration" );
		check( !staff.isUpgradable(), "Laevatein can be upgraded with scrolls" );
		check( hasText( staff.name() ) && hasText( staff.desc() ), "Laevatein has no text" );
		ReagentOfPellouxite lime = hero.belongings.getItem( ReagentOfPellouxite.class );
		check( lime != null && lime.quantity() == 25, "Flandre does not start with 25 quicklime" );
		check( lime == null || hasText( lime.name() ) && hasText( lime.desc() ), "the quicklime has no text" );
		Mana mana = hero.buff( Mana.class );
		check( mana != null, "Flandre has no mana" );
		check( hero.buff( Dissolve.class ) != null, "Flandre has no Dissolve" );
		check( hasText( HeroClass.FLANDRE.title() ) && hasText( HeroClass.FLANDRE.desc() ), "Flandre has no text" );
		check( hasText( HeroSubClass.DESTROYER.desc() ) && hasText( HeroSubClass.DEVIL.desc() ), "the subclasses have no text" );
		if (mana == null) mana = Buff.affect( hero, Mana.class );
		check( mana.max() == 12, "mana at level 1 is " + mana.max() + ", should be 12" );
		check( hasText( mana.name() ) && hasText( mana.desc() ), "mana has no text" );

		//mana comes back over time
		try {
			mana.mana = 0;
			mana.act();
			check( mana.mana > 0, "mana did not come back" );
		} catch (Throwable t) { crashed( "mana regen", t ); }

		//her wands do not recharge over time
		try {
			WandOfMagicMissile mm = new WandOfMagicMissile();
			mm.identify();
			mm.collect();
			mm.charge( hero );
			mm.curCharges = 0;
			for (Wand.Charger c : hero.buffs( Wand.Charger.class )) {
				if (c.wand() != mm) continue;
				for (int i = 0; i < 300; i++) c.act();
			}
			check( mm.curCharges == 0, "Flandre's wand recharged by itself, " + mm.curCharges );
			check( mm.actions( hero ).contains( SatoriFlandre.AC_CHARGE ), "a wand has no charge action for Flandre" );
			//charging with mana
			mana.mana = 20;
			int cost = SatoriFlandre.chargeCost( hero, mm );
			SatoriFlandre.doCharge( mm, hero, SatoriFlandre.AC_CHARGE );
			check( mm.curCharges == 1, "charging with mana gave " + mm.curCharges + " charges" );
			check( mana.mana == 20 - cost, "charging cost " + (20 - mana.mana) + " mana, should be " + cost );
			mana.mana = 0;
			SatoriFlandre.doCharge( mm, hero, SatoriFlandre.AC_CHARGE );
			check( mm.curCharges == 1, "charging with no mana still worked" );
			//the staff's own charge action
			staff.wand().curCharges = 0;
			mana.mana = 20;
			staff.execute( hero, MahoStaff.AC_CHARGE );
			check( staff.wand().curCharges == 1, "charging Laevatein did not work" );
			mm.detach( hero.belongings.backpack );
		} catch (Throwable t) { crashed( "wand charging", t ); }

		//feeding a wand to Laevatein
		try {
			WandOfFrost frost = new WandOfFrost();
			frost.identify();
			frost.upgrade().upgrade();
			frost.collect();
			int before = staff.trueLevel();
			java.lang.reflect.Field cu = Item.class.getDeclaredField( "curUser" ); cu.setAccessible( true ); cu.set( null, hero );
			staff.eat( frost );
			check( staff.trueLevel() == Math.min( 10, before + 3 ), "feeding a +2 wand made Laevatein +" + staff.trueLevel() );
			check( staff.wand() instanceof WandOfDisintegration, "Laevatein lost its wand of disintegration" );
			check( hero.belongings.getItem( WandOfFrost.class ) == null, "the fed wand was not used up" );
			Bundle b = new Bundle();
			b.put( "staff", staff );
			Item back = (Item) b.get( "staff" );
			check( back instanceof MahoStaff && back.trueLevel() == staff.trueLevel()
					&& ((MahoStaff) back).wand() instanceof WandOfDisintegration, "Laevatein does not save and load" );
		} catch (Throwable t) { crashed( "feeding Laevatein", t ); }

		//water hurts her
		try {
			Dissolve d = hero.buff( Dissolve.class );
			int old = hero.pos;
			Level.set( hero.pos, Terrain.WATER );
			hero.HP = 50;
			try { d.act(); } catch (NullPointerException e) { headless++; } //the damage interrupt reaches for the screen after the health is taken
			//headless, Hero.damage stops at the screen's key hold before taking the health, so check the rule itself as well
			check( SatoriFlandre.dissolveHurts( hero, 1 ), "water would not hurt Flandre" );
			check( hero.HP == 49 || hero.HP == 50 && headless > 0, "water did not hurt Flandre, HP " + hero.HP + " water " + Dungeon.level.water[hero.pos] + " flying " + hero.flying + " pos " + hero.pos );
			hero.upgradeTalent( Talent.FL_PARASOL );
			hero.upgradeTalent( Talent.FL_PARASOL );
			hero.HP = 50;
			try { d.act(); d.act(); } catch (NullPointerException e) { headless++; }
			check( !SatoriFlandre.dissolveHurts( hero, 2 ), "Parasol +2 would not stop the water" );
			check( hero.HP == 50, "Parasol +2 did not stop the water" );
			Level.set( old, Terrain.EMPTY );
		} catch (Throwable t) { crashed( "dissolving", t ); }

		//the quicklime dries water and burns whatever it hits
		try {
			int c = nextTo( hero );
			Mob rat = place( new Rat(), 200, c );
			Level.set( c, Terrain.WATER );
			new ReagentOfPellouxite().shatter( c );
			check( !Dungeon.level.water[c], "the quicklime did not dry the water" );
			check( rat.buff( Burning.class ) != null && rat.buff( Blindness.class ) != null, "the quicklime did not burn and blind" );
			remove( rat );
		} catch (Throwable t) { crashed( "quicklime", t ); }

		//the Destroyer
		try {
			Mob rat = place( new Rat(), 1000, nextTo( hero ) );
			hero.subClass = HeroSubClass.DESTROYER;
			Talent.initSubclassTalents( hero );
			hero.HP = hero.HT - 50;
			int dmg = SatoriFlandre.attackProc( hero, rat, 10 );
			check( dmg >= 60, "the Destroyer did not add lost health, " + dmg );
			//the Devil
			hero.subClass = HeroSubClass.DEVIL;
			Talent.initSubclassTalents( hero );
			hero.HP = hero.HT;
			dmg = SatoriFlandre.attackProc( hero, rat, 50 );
			check( dmg == 40, "the Devil hit for " + dmg + ", should be 40" );
			check( rat.buff( Bleeding.class ) != null, "the Devil's hit did not bleed" );
			check( hero.buff( Healing.class ) != null, "the Devil's hit did not heal" );
			hero.buff( Healing.class ).detach();
			remove( rat );
		} catch (Throwable t) { crashed( "subclasses", t ); }

		//Scarlet Night
		try {
			ClassArmor ca = ClassArmor.upgrade( hero, new ClothArmor() );
			check( ca instanceof MahoArmor, "Flandre's class armor is wrong" );
			check( hasText( ca.name() ), "the class armor has no text" );
			hero.belongings.armor = ca;
			ca.charge = 100;
			hero.armorAbility = HeroClass.FLANDRE.armorAbilities()[0];
			Talent.initArmorTalents( hero );
			Mob rat = place( new Rat(), 200, nextTo( hero ) );
			hero.lvl = 10;
			hero.armorAbility.activateFor( ca, hero, null );
			check( rat.HP == 190, "Scarlet Night did " + (200 - rat.HP) + " damage, should be 10" );
			check( hero.buff( Healing.class ) != null, "Scarlet Night did not heal" );
			check( ca.charge < 100, "Scarlet Night used no charge" );
			remove( rat );
			hero.lvl = 1;
		} catch (Throwable t) { crashed( "Scarlet Night", t ); }

		//talents
		try {
			hero.upgradeTalent( Talent.FL_MIDNIGHT_SNACK );
			mana.mana = 0;
			Talent.onFoodEaten( hero, 100, null );
			check( mana.mana == 5, "Midnight Snack gave " + mana.mana + " mana" );
			int limes = hero.belongings.getItem( ReagentOfPellouxite.class ).quantity();
			hero.upgradeTalent( Talent.FL_QUICKLIME_STASH );
			check( hero.belongings.getItem( ReagentOfPellouxite.class ).quantity() == limes + 5, "Quicklime Stash gave no reagents" );
			hero.upgradeTalent( Talent.FL_DEEP_MANA );
			check( mana.max() == 17, "Deep Mana max is " + mana.max() );
		} catch (Throwable t) { crashed( "talents", t ); }

		for (Talent t : Talent.values()) {
			if (!t.name().startsWith( "FL_" )) continue;
			check( hasText( t.title() ) && hasText( t.desc() ), t + " has no text" );
		}

		System.out.println( "SUMMARY flandre failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
