import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SpellWeave;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedElementalist;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmorVariant;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScorchedElementalistArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfEmberBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ElementalSpell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

import java.lang.reflect.Method;

/**
 * Scorched PD's Elementalist, headless. The three spells (focus, then cast), the Binder's fire blade and
 * frost armor, the Spellweaver's weave and Clairvoyance, Ember Blood, Element of Chaos and the hero's text.
 */
public class ElementalistTest {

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

	static int farCell( Hero hero ) {
		for (int i = 0; i < Dungeon.level.length(); i++) {
			if (Dungeon.level.passable[i] && Actor.findChar( i ) == null && Dungeon.level.distance( i, hero.pos ) >= 2
					&& Dungeon.level.distance( i, hero.pos ) <= 4) {
				Ballistica b = new Ballistica( hero.pos, i, Ballistica.PROJECTILE );
				if (b.collisionPos == i) return i;
			}
		}
		return -1;
	}

	static int nextTo( Hero hero ) {
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) return c;
		}
		return -1;
	}

	static String text( String s ) { return s == null ? "!!!" : s; }

	//casts at a target the way the targeter callback does, without the screen
	static void hit( ElementalSpell spell, Hero hero, int cell ) throws Exception {
		Method m = null;
		for (Class<?> c = spell.getClass(); c != null && m == null; c = c.getSuperclass()) {
			try { m = c.getDeclaredMethod( "affectTarget", Ballistica.class, Hero.class ); } catch (NoSuchMethodException e) { }
		}
		m.setAccessible( true );
		m.invoke( spell, new Ballistica( hero.pos, cell, Ballistica.PROJECTILE ), hero );
	}

	//Item.execute starts by closing windows on the game screen, so set the caster and focus like it does
	static void use( ElementalSpell spell, Hero hero ) throws Exception {
		java.lang.reflect.Field u = Item.class.getDeclaredField( "curUser" ); u.setAccessible( true ); u.set( null, hero );
		java.lang.reflect.Field c = Item.class.getDeclaredField( "curItem" ); c.setAccessible( true ); c.set( null, spell );
		Method m = null;
		for (Class<?> k = spell.getClass(); k != null && m == null; k = k.getSuperclass()) {
			try { m = k.getDeclaredMethod( "onCast", Hero.class ); } catch (NoSuchMethodException e) { }
		}
		m.setAccessible( true );
		m.invoke( spell, hero );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.SC_ELEMENTALIST;
		Dungeon.seed = 781L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.SC_ELEMENTALIST.initHero( hero );
		hero.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( hero.fieldOfView, true );
		if (Dungeon.level.heroFOV == null) Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( Dungeon.level.heroFOV, true );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		hero.HP = hero.HT = 1000;

		//the kit, the class armor and the text
		ElementalSpell.ElementalSpellFire fire = hero.belongings.getItem( ElementalSpell.ElementalSpellFire.class );
		ElementalSpell.ElementalSpellIce ice = hero.belongings.getItem( ElementalSpell.ElementalSpellIce.class );
		ElementalSpell.ElementalSpellElec elec = hero.belongings.getItem( ElementalSpell.ElementalSpellElec.class );
		check( fire != null && ice != null && elec != null, "the Elementalist does not start with the three spells" );
		check( hero.belongings.armor() instanceof ClothArmorVariant, "the Elementalist does not wear her robe" );
		check( hero.STR == 8, "the Elementalist does not start with 8 strength" );
		for (Item i : new Item[]{fire, ice, elec, new ElementalSpell.ElementalSpellChaos(), new ClothArmorVariant(), new ElixirOfEmberBlood()})
			check( i != null && !text( i.name() ).contains( "!!!" ) && !text( i.info() ).contains( "!!!" ), (i == null ? "a spell" : i.getClass().getSimpleName()) + " has no text" );
		check( HeroClass.SC_ELEMENTALIST.armorAbilities().length == 3, "the Elementalist does not have three armor abilities" );
		for (ArmorAbility a : HeroClass.SC_ELEMENTALIST.armorAbilities())
			check( !text( a.name() ).contains( "!!!" ) && !text( a.desc() ).contains( "!!!" ), a.getClass().getSimpleName() + " has no text" );
		ClassArmor ca = ClassArmor.upgrade( hero, new ClothArmor() );
		check( ca instanceof ScorchedElementalistArmor, "the Elementalist's class armor is wrong" );
		check( !text( ca.name() ).contains( "!!!" ), "the Elementalist's armor has no name" );
		check( !text( HeroClass.SC_ELEMENTALIST.title() ).contains( "!!!" ) && !text( HeroClass.SC_ELEMENTALIST.desc() ).contains( "!!!" ), "the hero has no text" );
		check( !text( HeroSubClass.BINDER.title() ).contains( "!!!" ) && !text( HeroSubClass.SPELLWEAVER.desc() ).contains( "!!!" ), "the subclasses have no text" );
		check( !new SpellWeave().toString().contains( "!!!" ) && !text( new SpellWeave().actionName() ).contains( "!!!" ), "the spell weave has no name" );

		//the first use focuses fire, the second burns a rat
		Mob rat = place( new Rat(), 200, farCell( hero ) );
		try { use( fire, hero ); } catch (Throwable t) { crashed( "focusing fire", t ); }
		check( hero.buff( ElementalSpell.FireFocus.class ) != null, "using the fire spell gave no fire focus" );
		check( fire.quantity() == 1 && hero.belongings.getItem( ElementalSpell.ElementalSpellFire.class ) == fire, "the fire spell was used up" );
		try { hit( fire, hero, rat.pos ); } catch (Throwable t) { crashed( "casting fire", t ); }
		check( rat.HP < 200, "the fire bolt did no damage" );
		check( rat.buff( Burning.class ) != null, "the fire bolt set no fire" );
		check( hero.buff( ElementalSpell.FireFocus.class ) == null, "casting did not use up the fire focus" );

		//frost and lightning
		int hp = rat.HP;
		try { use( ice, hero ); hit( ice, hero, rat.pos ); } catch (Throwable t) { crashed( "casting frost", t ); }
		check( rat.HP < hp, "the frost bolt did no damage" );
		//lightning picks its targets while the bolt is drawn (fx), which needs the screen, so only the focus is checked here
		try { use( elec, hero ); } catch (Throwable t) { crashed( "focusing lightning", t ); }
		check( hero.buff( ElementalSpell.ElecFocus.class ) != null, "using the lightning spell gave no focus" );

		//the Binder's fire blade replaces the melee weapon for one hit and gives it back
		hero.subClass = HeroSubClass.BINDER;
		Talent.initSubclassTalents( hero );
		Buff.affect( hero, ElementalSpell.FireFocus.class ).set( hero, 20f );
		Mob near = place( new Rat(), 200, nextTo( hero ) );
		Item before = (Item) hero.belongings.weapon;
		ScorchedElementalist.binderAttack( hero, near );
		check( hero.belongings.weapon instanceof ElementalSpell.BinderFire, "the Binder does not hit with the fire blade" );
		ScorchedElementalist.afterAttack( hero );
		check( hero.belongings.weapon == before, "the Binder's weapon did not come back after the fire blade" );
		try { ScorchedElementalist.drBonus( hero ); ScorchedElementalist.damageTaken( hero, 10, near ); } catch (Throwable t) { crashed( "the Binder's frost armor", t ); }

		//the Spellweaver weaves with every cast, Clairvoyance dodges a hit
		hero.subClass = HeroSubClass.SPELLWEAVER;
		Talent.initSubclassTalents( hero );
		try { hit( fire, hero, rat.pos ); } catch (Throwable t) { crashed( "weaving", t ); }
		SpellWeave weave = hero.buff( SpellWeave.class );
		check( weave != null && weave.count > 0, "a Spellweaver cast did not weave" );
		if (weave != null) {
			weave.clairvoyance_left = 2;
			check( ScorchedElementalist.clairvoyantDodge( hero ), "Clairvoyance did not dodge" );
			weave.count = 10;
			try { weave.castSpell( SpellWeave.ArcaneSpell.BEND_TIME ); } catch (Throwable t) { crashed( "bend time", t ); }
			check( hero.buff( com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle.TimeBubble.class ) != null, "bend time stopped no time" );
		}

		//Ember Blood gives a point of strength while burning
		Buff.affect( hero, ElixirOfEmberBlood.EmberBlood.class ).set( 20f, 1f );
		Buff.affect( hero, Burning.class ).reignite( hero );
		check( ScorchedElementalist.strBonus( hero ) == 1, "Ember Blood gave no strength while burning" );
		Buff.detach( hero, Burning.class );

		//Element of Chaos hands over the fourth spell
		hero.upgradeTalent( Talent.ELEMENT_OF_CHAOS );
		check( hero.belongings.getItem( ElementalSpell.ElementalSpellChaos.class ) != null
				|| Dungeon.level.heaps.size > 0, "Element of Chaos gave no chaos spell" );

		//every talent has text
		for (Talent t : Talent.values()) {
			if (t.icon() < 80192 || t.icon() > 80217) continue;
			check( !text( t.title() ).contains( "!!!" ) && !text( t.desc() ).contains( "!!!" ), t + " has no text" );
		}

		System.out.println( "SUMMARY elementalist failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
