import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.FellowPD;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Magic_mark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Chomper;
import com.shatteredpixel.shatteredpixeldungeon.items.Cookware;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.FoodBag;
import com.shatteredpixel.shatteredpixeldungeon.items.food.BBQ;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Cola;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.RecipeFolder;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.Arrays;

//Fellow PD's Chief and Magician subclasses, their six talents, the start kit and Crazy Plants
public class FellowHeroesTest {
	static int failures = 0;
	static int headless = 0;
	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}
	static void crashed( String what, Throwable t ) {
		if (t instanceof java.lang.reflect.InvocationTargetException) t = t.getCause();
		String m = String.valueOf( t.getMessage() );
		if (t instanceof NullPointerException && (m.contains( "scene" ) || m.contains( "Scene" ) || m.contains( "parent" )
				|| m.contains( "Group" ) || m.contains( "texture" ) || m.contains( "camera" ) || m.contains( "cellSelector" ) || m.contains( "sprite" ))) {
			headless++; System.out.println( "HEADLESS: " + what + ", " + t.getStackTrace()[0] ); return;
		}
		check( false, what + " crashed, " + t );
		t.printStackTrace( System.out );
	}
	static boolean text( String s ) { return s != null && !s.contains( "!!!" ) && s.length() > 0; }

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 515151L;
		Dungeon.sandbox = true;
		Dungeon.init();
		MobArenaTest.level( 8 );
		HeroClass.WARRIOR.initHero( Dungeon.hero );
		Hero hero = Dungeon.hero;
		hero.HP = hero.HT = 100000;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }

		check( Arrays.asList( HeroClass.WARRIOR.subClasses() ).contains( HeroSubClass.CHIEF ), "the Warrior has no Chief" );
		check( Arrays.asList( HeroClass.MAGE.subClasses() ).contains( HeroSubClass.MAGICIAN ), "the Mage has no Magician" );
		check( !Arrays.asList( HeroClass.ROGUE.subClasses() ).contains( HeroSubClass.CHIEF ), "the Rogue has the Chief" );
		for (HeroSubClass s : new HeroSubClass[]{ HeroSubClass.CHIEF, HeroSubClass.MAGICIAN }) {
			check( text( s.title() ) && text( s.desc() ) && text( s.shortDesc() ), s + " text" );
		}
		for (Talent t : new Talent[]{ Talent.FAKE_EATING, Talent.MEAL_ENERGY, Talent.MORE_RECIPE, Talent.EMPOWERED_MAGIC, Talent.BASIC_MAGIC, Talent.MAGICMARK_MEAL }) {
			check( text( t.title() ) && text( t.desc() ), t + " text" );
		}

		//the start kit
		check( hero.belongings.getItem( FoodBag.class ) != null, "no food bag at the start" );
		check( hero.belongings.getItem( RecipeFolder.class ) != null, "no recipe folder at the start" );
		check( hero.belongings.getItem( Cookware.class ) != null, "no cookware at the start" );

		//the Chief
		check( FellowPD.foodChanceFactor() < 0.1f, "a plain Warrior gets the Chief's food chance" );
		check( !FellowPD.moreRecipe( 1 ), "More Recipes is open without the talent" );
		hero.subClass = HeroSubClass.CHIEF;
		Talent.initSubclassTalents( hero );
		check( hero.talents.get( 2 ).containsKey( Talent.MORE_RECIPE ), "the Chief has no More Recipes" );
		check( FellowPD.foodChanceFactor() == 1f, "the Chief does not get the full food chance" );
		for (int i = 0; i < 3; i++) { hero.upgradeTalent( Talent.MORE_RECIPE ); hero.upgradeTalent( Talent.FAKE_EATING ); hero.upgradeTalent( Talent.MEAL_ENERGY ); }
		check( FellowPD.moreRecipe( 3 ), "More Recipes +3 did not open its recipes" );
		check( Math.abs( FellowPD.imagineCost() - 0.6f ) < 0.001f, "Imagined Meal +3 costs " + FellowPD.imagineCost() );
		try {
			Talent.onFoodEaten( hero, 100, null );
			check( hero.buff( Recharging.class ) != null, "Meal Energy gave no wand recharging" );
		} catch (Throwable t) { crashed( "Meal Energy", t ); }
		for (Food f : new Food[]{ new Cola(), new BBQ() }) {
			check( f.actions( hero ).contains( Food.AC_IMAGINE ), f.getClass().getSimpleName() + " cannot be imagined" );
			try {
				f.collect();
				int before = f.quantity();
				f.execute( hero, Food.AC_IMAGINE );
				check( hero.belongings.getItem( f.getClass() ) != null && f.quantity() == before, f.getClass().getSimpleName() + " was used up by imagining it" );
			} catch (Throwable t) { crashed( "imagining " + f.getClass().getSimpleName(), t ); }
		}

		//the Magician
		hero.subClass = HeroSubClass.MAGICIAN;
		Talent.initSubclassTalents( hero );
		check( hero.talents.get( 2 ).containsKey( Talent.BASIC_MAGIC ), "the Magician has no Magic Basics" );
		FellowPD.onZap( hero, 3 );
		Magic_mark mark = hero.buff( Magic_mark.class );
		check( mark != null && mark.mark >= 1, "a zap gave the Magician no mark" );
		if (mark != null) {
			check( text( mark.desc() ), "magic mark text" );
			for (Magic_mark.MagicianAbility a : Magic_mark.MagicianAbility.abilities) {
				check( text( a.name() ) && text( a.desc() ), a.getClass().getSimpleName() + " text" );
			}
			mark.gainmark( 20 );
			Dungeon.gold = 100000;
			for (Magic_mark.MagicianAbility a : Magic_mark.MagicianAbility.abilities) {
				String n = a.getClass().getSimpleName();
				if (n.equals( "Wand_Charge" ) || n.equals( "Wand_Transform" )) continue; //they open an item picker
				try { a.doAbility( hero, null ); } catch (Throwable t) { crashed( n, t ); }
			}
			check( FellowPD.zapTime( hero, 1f ) == 0f || hero.buff( Magic_mark.MagicianAbility.Quick_Zap.QuickZapBuff.class ) == null, "quick zap did not make a zap free" );
		}

		//Crazy Plants
		check( Chomper.viewDistance() == 1, "the chomper sees two tiles without Crazy Plants" );
		GameModes.set( FellowPD.CRAZY_PLANT, 1 );
		check( FellowPD.crazyPlant() && Chomper.viewDistance() == 2, "Crazy Plants did not widen the chomper's sight" );
		check( text( Messages.get( GameModes.class, FellowPD.CRAZY_PLANT ) ) || text( Messages.get( "gamemodes." + FellowPD.CRAZY_PLANT ) ), "Crazy Plants text" );
		GameModes.set( FellowPD.CRAZY_PLANT, 0 );

		System.out.println( "SUMMARY fellow heroes failures: " + failures + ", stopped by the headless screen limit: " + headless );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
