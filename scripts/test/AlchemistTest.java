import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reaction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScorchedAlchemistArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.AlchemicalCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.InnovationSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.ScorchedPistol;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;

import java.util.ArrayList;

/**
 * Scorched PD's Alchemist, headless. The kit, pistol shots, loading a potion in the pot, the Trailblazer's
 * reaction shot, the Innovator's boost, Rebreather, Food Alchemy and the hero's text.
 */
public class AlchemistTest {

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
		GamesInProgress.selectedClass = HeroClass.SC_ALCHEMIST;
		Dungeon.seed = 779L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.SC_ALCHEMIST.initHero( hero );
		hero.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( hero.fieldOfView, true );
		if (Dungeon.level.heroFOV == null) Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( Dungeon.level.heroFOV, true );
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }
		root.add( hero.sprite );
		hero.HP = hero.HT = 1000;

		//the kit, the class armor and the text
		ScorchedPistol pistol = hero.belongings.getItem( ScorchedPistol.class );
		check( pistol != null, "the Alchemist does not start with the pistol" );
		check( hero.belongings.artifact() instanceof AlchemistsToolkit, "the Alchemist does not wear the toolkit" );
		check( pistol != null && !text( pistol.name() ).contains( "!!!" ) && !text( pistol.info() ).contains( "!!!" ), "the pistol has no text" );
		check( pistol != null && pistol.getRound() == 4, "the pistol does not start with four shots" );
		check( HeroClass.SC_ALCHEMIST.armorAbilities().length == 3, "the Alchemist does not have three armor abilities" );
		for (ArmorAbility a : HeroClass.SC_ALCHEMIST.armorAbilities())
			check( !text( a.name() ).contains( "!!!" ) && !text( a.desc() ).contains( "!!!" ), a.getClass().getSimpleName() + " has no text" );
		ClassArmor ca = ClassArmor.upgrade( hero, new ClothArmor() );
		check( ca instanceof ScorchedAlchemistArmor, "the Alchemist's class armor is wrong" );
		check( !text( ca.name() ).contains( "!!!" ), "the Alchemist's armor has no name" );
		check( !text( HeroClass.SC_ALCHEMIST.title() ).contains( "!!!" ) && !text( HeroClass.SC_ALCHEMIST.desc() ).contains( "!!!" ), "the hero has no text" );
		check( !text( HeroSubClass.TRAILBLAZER.title() ).contains( "!!!" ) && !text( HeroSubClass.INNOVATOR.desc() ).contains( "!!!" ), "the subclasses have no text" );
		check( !new Reaction().toString().contains( "!!!" ), "the reaction buff has no name" );
		check( !new ScorchedAlchemist.TransporterCooldown().toString().contains( "!!!" ), "the transporter cooldown has no name" );
		check( !text( new InnovationSpell().name() ).contains( "!!!" ), "the innovation spell has no name" );

		//a pistol shot hurts a rat
		Mob rat = place( hero, new Rat(), 200, farCell( hero ) );
		try {
			ScorchedPistol.PistolShot shot = pistol.knockShot();
			for (int i = 0; i < 6 && rat.HP == 200; i++) hero.shoot( rat, shot );
		} catch (Throwable t) { crashed( "a pistol shot", t ); }
		check( rat.HP < 200, "six pistol shots never hurt the rat" );

		//loading a potion in the alchemy pot gives back one loaded pistol and uses the old one up
		ArrayList<Item> in = new ArrayList<>();
		in.add( new PotionOfLiquidFlame().identify() );
		in.add( pistol );
		ScorchedPistol.PotionRound round = new ScorchedPistol.PotionRound();
		check( round.testIngredients( in ), "a pistol and a potion are not a recipe" );
		try {
			Item loaded = round.brew( in );
			check( loaded instanceof ScorchedPistol && loaded != pistol, "loading made no new pistol" );
			check( pistol.quantity() == 0, "the old pistol was not used up, it would come back twice" );
			check( ((ScorchedPistol) loaded).potionAttrib instanceof PotionOfLiquidFlame, "the pistol holds no potion" );
			check( Recipe.usableInRecipe( loaded ), "the pistol cannot go in the pot" );
			Item copy = loaded.duplicate();
			check( ((ScorchedPistol) copy).potionAttrib != null, "the loaded potion is lost on save" );
			pistol.detachAll( hero.belongings.backpack );
			loaded.collect();
			pistol = (ScorchedPistol) loaded;
		} catch (Throwable t) { crashed( "loading the pistol", t ); }

		//the Trailblazer readies a reaction shot by waiting, and it ignores armor
		hero.subClass = HeroSubClass.TRAILBLAZER;
		Talent.initSubclassTalents( hero );
		hero.upgradeTalent( Talent.STEADY_AIM );
		try { hero.rest( false ); } catch (Throwable t) { crashed( "resting with Steady Aim", t ); }
		check( hero.buff( Reaction.class ) != null, "waiting gave no reaction" );
		hero.belongings.thrownWeapon = pistol.knockShot();
		check( ScorchedAlchemist.reactionShot( hero ), "the reaction shot is not ready" );
		try { ScorchedAlchemist.trailblazerHit( hero, rat, 10f ); } catch (Throwable t) { crashed( "a reaction shot", t ); }
		hero.belongings.thrownWeapon = null;
		check( hero.buff( Reaction.class ) == null, "the reaction was not spent" );

		//the Innovator's boost
		Sword sword = new Sword();
		sword.identify();
		int lvl = sword.buffedLvl(), str = sword.STRReq();
		ScorchedAlchemist.setInnovation( sword, 3, 50 );
		check( sword.buffedLvl() == lvl + 3, "innovation did not raise the level" );
		check( sword.STRReq() <= str, "innovation raised the strength need" );
		check( !text( sword.info() ).contains( "!!!" ), "innovation has no text" );
		check( sword.duplicate().scInnovation == 3, "innovation is lost on save" );
		for (int i = 0; i < 50; i++) ScorchedAlchemist.onItemUsed( sword );
		check( sword.buffedLvl() == lvl, "innovation never wore off" );
		InnovationSpell.Recipe ir = new InnovationSpell.Recipe();
		in.clear(); in.add( new AlchemicalCatalyst() );
		check( !ir.testIngredients( in ), "the Trailblazer can brew the innovation spell" );
		hero.subClass = HeroSubClass.INNOVATOR;
		check( ir.testIngredients( in ), "the Innovator cannot brew the innovation spell" );

		//Rebreather
		hero.upgradeTalent( Talent.REBREATHER );
		try {
			Blob.seed( hero.pos, 50, ToxicGas.class );
			ScorchedAlchemist.onHeroTurn( hero );
		} catch (Throwable t) { crashed( "rebreather", t ); }
		check( hero.buff( BlobImmunity.class ) != null, "Rebreather gave no barrier in toxic gas" );

		//Food Alchemy
		StewedMeat.oneMeat meat = new StewedMeat.oneMeat();
		int before = meat.cost( null );
		hero.upgradeTalent( Talent.FOOD_ALCHEMY );
		check( meat.cost( null ) < before, "Food Alchemy did not make stewed meat cheaper" );

		//every talent has text
		for (Talent t : Talent.values()) {
			if (t.icon() < 80160 || t.icon() > 80185) continue;
			check( !text( t.title() ).contains( "!!!" ) && !text( t.desc() ).contains( "!!!" ), t + " has no text" );
		}

		System.out.println( "SUMMARY alchemist failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
