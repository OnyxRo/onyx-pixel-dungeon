import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SerenityPD;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SerenityCleric;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SerenityClericArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Handwraps;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//serenity, checks Serenity PD's Cleric headlessly. His kit, the handwraps, every talent hook,
//both subclasses, the Holy Leap and the Hardier Heroes game mode.
public class SerenityTest {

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
		GamesInProgress.selectedClass = HeroClass.SR_CLERIC;
		Dungeon.seed = 712L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.SR_CLERIC.initHero( hero );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );

		//the kit
		check( hero.heroClass == HeroClass.SR_CLERIC, "the hero is not the Cleric" );
		check( hero.belongings.weapon instanceof Handwraps, "the Cleric does not start with handwraps" );
		check( hero.belongings.getItem( SpiritBow.class ) != null, "the Cleric has no spirit bow" );
		check( hero.belongings.getItem( PotionOfHealing.class ) != null, "the Cleric has no potion of healing" );
		check( hero.belongings.getItem( PotionBandolier.class ) != null, "the Cleric has no potion bandolier" );
		check( hasText( HeroClass.SR_CLERIC.title() ) && hasText( HeroClass.SR_CLERIC.desc() ), "the Cleric has no text" );
		check( hasText( HeroSubClass.SR_PRIEST.desc() ) && hasText( HeroSubClass.SR_MONK.desc() ), "the subclasses have no text" );
		Handwraps wraps = new Handwraps();
		wraps.prefix = com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE; //Shittened's random prefix would change the numbers below
		check( hasText( wraps.name() ) && hasText( wraps.desc() ) && !wraps.name().contains( "gloves" ), "the handwraps have no text of their own" );
		check( wraps.max() == 10 && wraps.min() == 1, "handwraps are " + wraps.min() + " to " + wraps.max() + ", should be 1 to 10" );
		for (int i = 0; i < 50; i++) {
			int d = wraps.damageRoll( hero );
			if (d < 5 || d > 10 + hero.STR() / 2) { check( false, "a handwraps hit did " + d ); break; }
		}
		check( HeroClass.SR_CLERIC.isUnlocked(), "the Cleric is locked" );

		hero.HP = hero.HT = 100;
		try {
			//Strong Faith
			hero.lvl = 5;
			hero.updateHT( false );
			int plain = hero.HT;
			hero.upgradeTalent( Talent.SR_STRONG_FAITH );
			hero.updateHT( false );
			check( hero.HT == plain + 4, "Strong Faith gave " + (hero.HT - plain) + " max health at level 5, should be 4" );
			//Healing Meal
			hero.upgradeTalent( Talent.SR_HEALING_MEAL );
			hero.HP = 1;
			Talent.onFoodEaten( hero, 100, null );
			check( hero.HP == 5, "Healing Meal healed to " + hero.HP + ", should be 5" );
			//Mantra
			hero.upgradeTalent( Talent.SR_MANTRA );
			check( SerenityCleric.hungerRate( hero ) == 0.9f, "Mantra rate is " + SerenityCleric.hungerRate( hero ) );
			//Divine Touch
			hero.upgradeTalent( Talent.SR_DIVINE_TOUCH );
			check( SerenityCleric.killExp( 0 ) == 1, "Divine Touch gives nothing when overleveled" );
			//tier 2
			hero.lvl = 8;
			hero.upgradeTalent( Talent.SR_BLESSING_OF_DEXTERITY );
			check( SerenityCleric.dexterity( hero ) == 2, "Blessing of Dexterity gave " + SerenityCleric.dexterity( hero ) );
			float before = hero.speed();
			hero.upgradeTalent( Talent.SR_BLESSING_OF_WIND );
			check( hero.speed() > before, "Blessing of Wind did not speed up the hero" );
			hero.upgradeTalent( Talent.SR_BLESSING_OF_LUCK );
			hero.upgradeTalent( Talent.SR_BLESSING_OF_LUCK );
			int dodges = 0;
			for (int i = 0; i < 2000; i++) if (SerenityCleric.luckyDodge( hero )) dodges++;
			check( dodges > 120 && dodges < 280, "Blessing of Luck dodged " + dodges + " of 2000, should be near 200" );
			//Blessing of Wealth
			hero.upgradeTalent( Talent.SR_BLESSING_OF_WEALTH );
			Mob rat = place( new Rat(), 10, nextTo( hero ) );
			SerenityCleric.onMobLoot( rat );
			check( Dungeon.level.heaps.get( rat.pos ) != null, "Blessing of Wealth dropped no gold" );
			remove( rat );
			//Blessing of Life
			hero.upgradeTalent( Talent.SR_BLESSING_OF_LIFE );
			hero.lvl = 12;
			hero.HP = 0;
			hero.die( null );
			check( hero.isAlive() && hero.HP == hero.HT && hero.lvl == 10, "Blessing of Life left the hero at level " + hero.lvl + " with " + hero.HP + " health" );
		} catch (Throwable t) { crashed( "class talents", t ); }

		try {
			//tier 3
			hero.lvl = 14;
			hero.upgradeTalent( Talent.SR_BLESSING_OF_REGENERATION );
			check( SerenityCleric.regenFactor( hero ) == 2f, "Blessing of Regeneration factor is " + SerenityCleric.regenFactor( hero ) );
			hero.upgradeTalent( Talent.SR_BLESSING_OF_PROTECTION );
			hero.HP = hero.HT;
			Buff.detach( hero, Barrier.class );
			SerenityCleric.protectionTick( hero );
			Barrier b = hero.buff( Barrier.class );
			check( b != null && b.shielding() == Math.round( hero.HT * 0.1f ), "Blessing of Protection gave " + (b == null ? 0 : b.shielding()) );
		} catch (Throwable t) { crashed( "tier 3 talents", t ); }

		try {
			//the Priest
			hero.subClass = HeroSubClass.SR_PRIEST;
			Talent.initSubclassTalents( hero );
			hero.upgradeTalent( Talent.SR_BLESSING_OF_POWER );
			Mob rat = place( new Rat(), 1000, nextTo( hero ) );
			hero.HP = hero.HT - 10;
			int dmg = SerenityCleric.attackProc( hero, rat, 10 );
			check( dmg == 11 && hero.HP == hero.HT - 9, "Blessing of Power hit for " + dmg + " and healed to " + hero.HP );
			hero.upgradeTalent( Talent.SR_REJUVENATING_UPGRADE );
			hero.HP = 1;
			SerenityCleric.onUpgradeScrollUsed( hero );
			check( hero.HP == 11, "Rejuvenating Upgrade healed to " + hero.HP );
			//the Monk
			hero.subClass = HeroSubClass.SR_MONK;
			Talent.initSubclassTalents( hero );
			hero.upgradeTalent( Talent.SR_EMPOWER );
			hero.upgradeTalent( Talent.SR_STEEL_SKIN );
			dmg = SerenityCleric.attackProc( hero, rat, 10 );
			check( dmg == 13, "Empower and the Priest's Power still in the test hit for " + dmg + ", should be 13" );
			check( SerenityCleric.steelSkin( hero ) == 4, "Steel Skin blocks " + SerenityCleric.steelSkin( hero ) );
			hero.upgradeTalent( Talent.SR_BLESSING_OF_STRENGTH );
			for (int i = 0; i < 30; i++) SerenityCleric.onMobLoot( rat );
			remove( rat );
		} catch (Throwable t) { crashed( "subclasses", t ); }

		try {
			//Holy Leap
			ClassArmor ca = ClassArmor.upgrade( hero, new ClothArmor() );
			check( ca instanceof SerenityClericArmor, "the Cleric's class armor is wrong" );
			check( hasText( ca.name() ) && hasText( ca.desc() ), "the class armor has no text" );
			hero.belongings.armor = ca;
			ca.charge = 100;
			hero.armorAbility = HeroClass.SR_CLERIC.armorAbilities()[0];
			Talent.initArmorTalents( hero );
			check( hasText( hero.armorAbility.name() ) && hasText( hero.armorAbility.desc() ), "Holy Leap has no text" );
		} catch (Throwable t) { crashed( "Holy Leap", t ); }

		try {
			//Hardier Heroes
			check( GameModes.get( SerenityPD.HARDY ) != null, "Hardier Heroes is not registered" );
			check( hasText( Messages.get( GameModes.class, SerenityPD.HARDY ) ), "Hardier Heroes has no text" );
			GameModes.active.put( SerenityPD.HARDY, 1 );
			hero.subClass = HeroSubClass.NONE;
			hero.lvl = 1;
			hero.updateHT( false );
			int withMode = hero.HT;
			GameModes.active.remove( SerenityPD.HARDY );
			hero.updateHT( false );
			check( withMode == hero.HT + 5, "Hardier Heroes added " + (withMode - hero.HT) + " max health, should be 5" );
		} catch (Throwable t) { crashed( "Hardier Heroes", t ); }

		for (Talent t : Talent.values()) {
			if (!t.name().startsWith( "SR_" )) continue;
			check( hasText( t.title() ) && hasText( t.desc() ), t + " has no text" );
		}
		System.out.println( "SUMMARY serenity failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
