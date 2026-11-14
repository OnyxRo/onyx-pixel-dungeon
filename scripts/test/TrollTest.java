import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollAnvil;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollEncourage;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollGeomancy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollHammer;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollJump;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TrollSkin;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.TrollArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ForgeHammer;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAnvil;

/**
 * Scorched PD's Troll, headless. The kit, stone skin from monster hits, the Warsmith's hammer and anvil,
 * the Geomancer's stacks, Boulder is Coming, Upgrade Mastery and the reforge, the hero's talents and text.
 */
public class TrollTest {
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

	static Mob place( Hero hero, Mob mob, int hp, int cell ) {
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
			if (Dungeon.level.passable[i] && Actor.findChar( i ) == null && Dungeon.level.distance( i, hero.pos ) >= 3
					&& Dungeon.level.distance( i, hero.pos ) <= 6) return i;
		}
		return -1;
	}

	static String text( String s ) { return s == null ? "!!!" : s; }

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.TROLL;
		Dungeon.seed = 779L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.TROLL.initHero( hero );
		hero.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( hero.fieldOfView, true );
		if (Dungeon.level.heroFOV == null) Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( Dungeon.level.heroFOV, true );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		hero.HP = hero.HT = 1000;

		//the kit, the class armor and the text
		check( hero.belongings.weapon() instanceof ForgeHammer, "the Troll does not start with the smith's hammer" );
		check( !text( hero.belongings.weapon().name() ).contains( "!!!" ), "the smith's hammer has no name" );
		check( HeroClass.TROLL.armorAbilities().length == 3, "the Troll does not have three armor abilities" );
		ClassArmor ca = ClassArmor.upgrade( hero, new com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor() );
		check( ca instanceof TrollArmor, "the Troll's class armor is not the hero's cape" );
		check( !new ScorchedTroll.MarksTrollCooldown().toString().contains( "!!!" ), "the Marks-Troll cooldown has no name" );
		check( !new ScorchedTroll.BoulderIsComingCooldown().toString().contains( "!!!" ), "the Boulder cooldown has no name" );
		check( !text( com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( WndAnvil.class, "prompt" ) ).contains( "!!!" ), "the reforge window has no text" );

		//stone skin, 30% of a monster's hit becomes shielding
		Mob rat = place( hero, new Rat(), 50, MobArenaTest.freeCellNextTo( hero.pos ) );
		try { ScorchedTroll.afterDamage( hero, 20, rat ); } catch (Throwable t) { crashed( "the Troll is hit", t ); }
		check( hero.buff( TrollSkin.class ) != null && hero.shielding() > 0, "a monster's hit gave no stone skin" );

		//Armored Troll
		hero.upgradeTalent( Talent.ARMORED_TROLL );
		Buff.affect( hero, Barkskin.class ).set( 5, 3 );
		check( ScorchedTroll.drBonus( hero ) == 1, "Armored Troll gives no armor under barkskin" );

		//Encouraging Meal
		hero.upgradeTalent( Talent.ENCOURAGING_MEAL );
		try { ScorchedTroll.onFoodEaten( hero ); } catch (Throwable t) { crashed( "encouraging meal", t ); }
		check( hero.buff( TrollEncourage.class ) != null, "Encouraging Meal gave no buff" );
		int boosted = ScorchedTroll.attackProc( hero, rat, 5 );
		check( boosted > 5, "Encouraging Meal added no damage" );

		//the Warsmith's hammer charges on hits and resets at ten
		hero.subClass = HeroSubClass.WARSMITH;
		Talent.initSubclassTalents( hero );
		try { for (int i = 0; i < 11; i++) ScorchedTroll.attackProc( hero, rat, 5 ); } catch (Throwable t) { crashed( "the Warsmith's hammer", t ); }
		check( hero.buff( TrollHammer.class ) == null || hero.buff( TrollHammer.class ).getBoost() < 10, "the hammer never discharged" );
		ScorchedTroll.attackProc( hero, rat, 5 );
		check( hero.buff( TrollHammer.class ) != null, "a hit gave the Warsmith no hammer charge" );

		//the anvil
		try { for (int i = 0; i < 12; i++) ScorchedTroll.defenseProc( hero, rat, 3 ); } catch (Throwable t) { crashed( "the Warsmith's anvil", t ); }
		check( rat.HP < 50 || !rat.isAlive(), "the anvil never burst at the rat" );

		//Crucible
		hero.upgradeTalent( Talent.CRUCIBLE );
		check( hero.isImmune( Burning.class ), "Crucible gives no fire immunity" );

		//the Geomancer gathers stacks next to walls
		hero.subClass = HeroSubClass.GEOMANCER;
		int wallSide = -1;
		for (int i = 0; i < Dungeon.level.length() && wallSide < 0; i++) {
			if (!Dungeon.level.passable[i]) continue;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
				int w = i + n;
				if (w >= 0 && w < Dungeon.level.length() && Dungeon.level.map[w] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WALL) { wallSide = i; break; }
			}
		}
		try { ScorchedTroll.onStep( hero, wallSide ); } catch (Throwable t) { crashed( "geomancer step", t ); }
		check( hero.buff( TrollGeomancy.class ) != null, "a step by a wall gave no geomancy stack" );

		//Boulder is Coming, a warlock's bolt from afar sets up the jump
		hero.upgradeTalent( Talent.BOULDER_IS_COMING ); hero.upgradeTalent( Talent.BOULDER_IS_COMING );
		int far = farCell( hero );
		if (far >= 0) {
			Mob warlock = place( hero, new Warlock(), 50, far );
			boolean jumped = false;
			for (int i = 0; i < 40 && !jumped; i++) {
				try { ScorchedTroll.afterDamage( hero, 5, new Warlock.DarkBolt() ); } catch (Throwable t) { crashed( "boulder is coming", t ); break; }
				jumped = hero.buff( TrollJump.class ) != null && warlock.buff( TrollJump.class ) != null;
			}
			check( jumped, "Boulder is Coming never marked the warlock" );
		}

		//Upgrade Mastery strips curses, +3 opens one reforge
		Weapon w = (Weapon) hero.belongings.weapon();
		w.enchant( Weapon.Enchantment.randomCurse() ); w.cursed = true;
		hero.upgradeTalent( Talent.UPGRADE_MASTERY );
		w.upgrade();
		check( !w.cursed && !w.hasCurseEnchant(), "Upgrade Mastery did not strip the curse" );
		hero.upgradeTalent( Talent.UPGRADE_MASTERY ); hero.upgradeTalent( Talent.UPGRADE_MASTERY );
		check( w.actions( hero ).contains( ScorchedTroll.AC_REFORGE ), "Upgrade Mastery +3 gave no reforge" );
		ForgeHammer other = new ForgeHammer();
		other.identify();
		other.collect();
		check( WndAnvil.verify( w, other ) == null, "two hammers cannot be reforged, " + WndAnvil.verify( w, other ) );
		int lvl = w.level();
		try { WndAnvil.upgrade( w, other ); } catch (Throwable t) { crashed( "reforging", t ); }
		check( w.level() == lvl + 1, "the reforge did not raise the level" );
		check( hero.buff( ScorchedTroll.UpgradeMasterTracker.class ) == null, "the reforge can be used twice" );

		//Mint Master
		int gold = Dungeon.gold;
		hero.upgradeTalent( Talent.MINT_MASTER );
		check( Dungeon.gold >= gold + 3000, "Mint Master gave no gold" );

		//the Troll is slow in doors and halls, never faster than normal
		check( ScorchedTroll.speed( hero, 1f ) <= 1f, "the Troll got faster" );

		System.out.println( "SUMMARY troll failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
