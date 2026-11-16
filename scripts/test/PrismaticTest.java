import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RingStatue;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfChanneling;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfSapping;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;

import java.util.Arrays;

//prismatic, checks Prismatic PD's two wands and its ring statue headlessly
public class PrismaticTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.contains( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "items." ) && !s.startsWith( "actors." );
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
		GamesInProgress.selectedClass = HeroClass.MAGE;
		Dungeon.seed = 4245L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 12 );
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }

		//text and loot
		Wand[] wands = { new WandOfSapping(), new WandOfChanneling() };
		for (Wand w : wands) {
			w.identify();
			check( hasText( w.name() ) && hasText( w.desc() ) && hasText( w.info() ), w.getClass().getSimpleName() + " has no text" );
			check( Arrays.asList( Generator.Category.WAND.classes ).contains( w.getClass() ), w.getClass().getSimpleName() + " not in the wand list" );
		}

		Mob rat = ratNextTo( hero );
		check( rat != null, "no room for a rat" );
		if (rat != null) {
			//sapping hurts the target, heals the hero and charms him toward it
			WandOfSapping sap = new WandOfSapping();
			sap.identify();
			java.lang.reflect.Field cu = Item.class.getDeclaredField( "curUser" );
			cu.setAccessible( true );
			cu.set( null, hero );
			int ratHp = rat.HP;
			sap.onZap( new Ballistica( hero.pos, rat.pos, Ballistica.MAGIC_BOLT ) );
			check( rat.HP < ratHp, "sapping did no damage" );
			check( hero.buff( Healing.class ) != null, "sapping did not heal the hero" );
			check( hero.buff( Charm.class ) != null, "sapping gave no side effect on a plain rat" );
			Buff.detach( hero, Healing.class );
			Buff.detach( hero, Charm.class );

			//channeling passes the hero's debuffs to the target
			WandOfChanneling chan = new WandOfChanneling();
			chan.identify();
			Buff.affect( hero, Weakness.class, 10f );
			String stats = chan.statsDesc();
			check( hasText( stats ) && !stats.contains( "NO TEXT" ), "channeling stats text broken: " + stats );
			chan.onZap( new Ballistica( hero.pos, rat.pos, Ballistica.MAGIC_BOLT ) );
			check( rat.buff( Weakness.class ) != null, "channeling did not pass on weakness" );
		}

		//ring statue holds a ring and drops it when killed
		RingStatue st = new RingStatue();
		check( hasText( st.name() ) && hasText( st.description() ), "ring statue has no text" );
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
				st.pos = c;
				break;
			}
		}
		Dungeon.level.mobs.add( st );
		Actor.add( st );
		st.sprite = TestBoot.sprite(); st.sprite.ch = st;
		try {
			st.die( null );
		} catch (NullPointerException e) {
			//headless limit, Shattered's Statue.die calls the weapon heap's sprite, which a headless level lacks
		}
		Heap h = Dungeon.level.heaps.get( st.pos );
		boolean ring = false;
		if (h != null) for (Item i : h.items) if (i instanceof Ring) ring = true;
		check( ring, "ring statue dropped no ring" );

		System.out.println( "SUMMARY prismatic failures=" + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
