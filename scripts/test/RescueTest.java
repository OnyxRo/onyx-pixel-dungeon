import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.RescuePD;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//rescue, checks Pixel Dungeon Rescue's two game modes headlessly. Bashable Bookshelves (a tap on an
//adjacent shelf breaks it, drops are scrolls and at most one spellbook) and Rescue Supplies.
public class RescueTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "rescuepd." ) && !s.startsWith( "gamemodes." );
	}

	@SuppressWarnings("unchecked")
	static ArrayList<Item> spawnList( Level level ) throws Exception {
		java.lang.reflect.Field f = Level.class.getDeclaredField( "itemsToSpawn" );
		f.setAccessible( true );
		return (ArrayList<Item>) f.get( level );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4242L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }

		//registration and text
		for (String id : new String[]{ RescuePD.BOOKSHELVES, RescuePD.SUPPLIES }) {
			check( GameModes.get( id ) != null, id + " is not registered" );
			check( hasText( Messages.get( GameModes.class, id ) ) && hasText( Messages.get( GameModes.class, id + "_desc" ) ), id + " has no text" );
		}
		check( hasText( Messages.get( RescuePD.class, "bash" ) ), "the bash message has no text" );

		//a passable neighbour of the hero to turn into a shelf
		int shelf = -1;
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && Dungeon.level.heaps.get( c ) == null) { shelf = c; break; }
		}
		check( shelf != -1, "no free cell beside the hero" );

		try {
			//mode off, nothing happens
			GameModes.active.remove( RescuePD.BOOKSHELVES );
			Level.set( shelf, Terrain.BOOKSHELF );
			check( !RescuePD.bash( hero, shelf ), "a shelf broke with the mode off" );
			check( Dungeon.level.map[shelf] == Terrain.BOOKSHELF, "the shelf changed with the mode off" );

			//mode on, the shelf breaks and the turn is used
			GameModes.active.put( RescuePD.BOOKSHELVES, 1 );
			float before = hero.cooldown();
			check( RescuePD.bash( hero, shelf ), "an adjacent shelf did not break with the mode on" );
			check( Dungeon.level.map[shelf] == Terrain.EMPTY_SP, "a broken shelf left " + Dungeon.level.map[shelf] + ", should be EMPTY_SP" );
			check( hero.cooldown() > before, "bashing a shelf did not use a turn" );

			//a shelf out of reach does not break
			int far = -1;
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (Dungeon.level.passable[c] && Dungeon.level.distance( hero.pos, c ) >= 3) { far = c; break; }
			}
			if (far != -1) {
				Level.set( far, Terrain.BOOKSHELF );
				check( !RescuePD.bash( hero, far ), "a shelf out of reach broke" );
				Level.set( far, Terrain.EMPTY );
			}

			//drop rates over many shelves, scrolls about 1 in 10, at most one spellbook
			int scrolls = 0, books = 0, n = 1000;
			for (int i = 0; i < n; i++) {
				Level.set( shelf, Terrain.BOOKSHELF );
				Item drop = RescuePD.breakShelf( shelf );
				if (drop instanceof Scroll) scrolls++;
				if (drop instanceof UnstableSpellbook) books++;
				if (Dungeon.level.heaps.get( shelf ) != null) Dungeon.level.heaps.get( shelf ).destroy();
			}
			check( scrolls > n / 20 && scrolls < n / 5, "shelves dropped " + scrolls + " scrolls in " + n + ", expected about " + n / 10 );
			check( books <= 1, "shelves dropped " + books + " spellbooks, at most 1 allowed" );
			System.out.println( "shelves " + n + ", scrolls " + scrolls + ", spellbooks " + books );
		} catch (Throwable t) { failures++; System.out.println( "FAIL: Bashable Bookshelves crashed: " + t ); t.printStackTrace( System.out ); }
		GameModes.active.remove( RescuePD.BOOKSHELVES );

		try {
			ArrayList<Item> spawn = spawnList( Dungeon.level );
			spawn.clear();
			RescuePD.extraDrops( Dungeon.level );
			check( spawn.isEmpty(), "Rescue Supplies added drops with the mode off" );

			GameModes.active.put( RescuePD.SUPPLIES, 1 );
			int food = 0, heal = 0, n = 400;
			for (int i = 0; i < n; i++) {
				spawn.clear();
				RescuePD.extraDrops( Dungeon.level );
				for (Item it : spawn) {
					if (it instanceof Food) food++;
					if (it instanceof PotionOfHealing) heal++;
				}
			}
			spawn.clear();
			check( food > n * 6 / 10 && food < n * 9 / 10, "Rescue Supplies gave " + food + " food in " + n + " floors, expected about " + n * 3 / 4 );
			check( heal > n * 4 / 10 && heal < n * 6 / 10, "Rescue Supplies gave " + heal + " healing potions in " + n + " floors, expected about " + n / 2 );
			System.out.println( "floors " + n + ", food " + food + ", healing " + heal );
		} catch (Throwable t) { failures++; System.out.println( "FAIL: Rescue Supplies crashed: " + t ); t.printStackTrace( System.out ); }
		GameModes.active.remove( RescuePD.SUPPLIES );

		System.out.println( "SUMMARY rescue failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
