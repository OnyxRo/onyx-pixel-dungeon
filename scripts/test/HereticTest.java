import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BloodKnightTrigger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sublimation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HereticSummon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BoneBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.BlindPowder;

/**
 * Scorched PD's Heretic, headless. The kit, the curse action on gear and wands, curses kept through upgrades,
 * Enhanced Curse levels, the Blood Knight's trigger, Sublimation, the Summoner's fiend and Pact of Knot.
 */
public class HereticTest {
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
	static Mob rat( Hero hero, int hp ) {
		int cell = MobArenaTest.freeCellNextTo( hero.pos );
		for (int i = 0; cell < 0 && i < Dungeon.level.length(); i++) if (Dungeon.level.passable[i] && Actor.findChar( i ) == null) cell = i;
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

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.HERETIC;
		Dungeon.seed = 778L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.HERETIC.initHero( hero );
		hero.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( hero.fieldOfView, true );
		if (Dungeon.level.heroFOV == null) Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( Dungeon.level.heroFOV, true );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		hero.HP = hero.HT = 1000;

		//the kit
		check( hero.belongings.weapon() instanceof BoneBlade, "the Heretic does not start with a bone blade" );
		check( hero.belongings.getItem( BlindPowder.class ) != null, "the Heretic has no blind powder" );

		//curse the weapon and armor
		Weapon w = (Weapon) hero.belongings.weapon();
		Armor a = hero.belongings.armor();
		check( w.actions( hero ).contains( ScorchedHeretic.AC_CURSE ), "the weapon has no curse action" );
		try { ScorchedHeretic.doCurse( w, hero, ScorchedHeretic.AC_CURSE ); } catch (Throwable t) { crashed( "cursing the weapon", t ); }
		check( w.cursed && w.hasCurseEnchant(), "the weapon was not cursed" );
		if (a != null) {
			try { ScorchedHeretic.doCurse( a, hero, ScorchedHeretic.AC_CURSE ); } catch (Throwable t) { crashed( "cursing the armor", t ); }
			check( a.cursed && a.hasCurseGlyph(), "the armor was not cursed" );
		}
		WandOfMagicMissile wand = new WandOfMagicMissile();
		try { ScorchedHeretic.doCurse( wand, hero, ScorchedHeretic.AC_CURSE ); } catch (Throwable t) { crashed( "cursing a wand", t ); }
		check( wand.cursed, "the wand was not cursed" );

		//curses survive upgrades
		w.upgrade();
		check( w.hasCurseEnchant() && w.cursed && w.level() == 1, "the upgrade removed the Heretic's curse" );

		//Enhanced Curse adds levels, +3 frees the gear
		int before = w.buffedLvl();
		hero.upgradeTalent( Talent.ENHANCED_CURSE );
		check( w.buffedLvl() == before + 1, "Enhanced Curse adds no level, " + before + " to " + w.buffedLvl() );
		check( !ScorchedHeretic.freeUnequip( hero ), "Enhanced Curse +1 lets cursed gear come off" );

		//Malevolent Armor
		if (a != null) {
			hero.upgradeTalent( Talent.MALEVOLENT_ARMOR );
			check( ScorchedHeretic.drBonus( hero ) == 1, "Malevolent Armor gives no armor" );
		}

		//text for the new strings
		check( !new ScorchedHeretic.PactOfKnotCooldown().toString().contains( "!!!" ), "pact cooldown has no name" );

		//the Blood Knight notices bleeding monsters
		hero.subClass = HeroSubClass.BLOODKNIGHT;
		Mob r = rat( hero, 50 );
		Buff.affect( r, Bleeding.class ).set( 3 );
		try { ScorchedHeretic.onHeroTurn( hero ); } catch (Throwable t) { crashed( "blood knight turn", t ); }
		check( hero.buff( BloodKnightTrigger.class ) != null, "the Blood Knight trigger did not appear" );
		try { ScorchedHeretic.attackProc( hero, r, 8 ); } catch (Throwable t) { crashed( "blood knight hit", t ); }

		//Sublimation at half health
		hero.upgradeTalent( Talent.SUBLIMATION );
		hero.HP = hero.HT / 3;
		ScorchedHeretic.onHeroTurn( hero );
		check( hero.buff( Sublimation.class ) != null, "Sublimation did not start at low health" );
		hero.HP = hero.HT;

		//the Summoner raises a fiend from a burning monster
		hero.subClass = HeroSubClass.SUMMONER;
		Talent.initSubclassTalents( hero );
		Mob burner = rat( hero, 30 );
		Buff.affect( burner, Burning.class ).reignite( burner );
		try { burner.damage( 1000, hero ); } catch (Throwable t) { crashed( "summoning a fiend", t ); }
		HereticSummon fiend = null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof HereticSummon) fiend = (HereticSummon) m;
		check( fiend != null, "no fiend rose from the burning rat" );
		if (fiend != null) {
			check( !fiend.name().contains( "!!!" ) && !fiend.description().contains( "!!!" ), "the fiend has no text" );
			if (fiend.sprite == null) { fiend.sprite = TestBoot.sprite(); fiend.sprite.ch = fiend; root.add( fiend.sprite ); }
			try { fiend.attackProc( r, 5 ); } catch (Throwable t) { crashed( "the fiend hits", t ); }

			//Pact of Knot at +3, the fiend dies in the hero's place
			hero.upgradeTalent( Talent.PACT_OF_KNOT ); hero.upgradeTalent( Talent.PACT_OF_KNOT ); hero.upgradeTalent( Talent.PACT_OF_KNOT );
			boolean saved = false;
			try { saved = ScorchedHeretic.preventsDeath( hero ); } catch (Throwable t) { crashed( "pact of knot", t ); }
			check( saved && hero.HP == 1, "Pact of Knot did not save the hero" );
		}

		System.out.println( "SUMMARY heretic failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
