import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs.SoulPact;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.npc.WanderingImp;
import com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/**
 * Expanded SPD's soul pact room. Forces the pact chance to 100, builds a floor and checks the room,
 * the Wanderer, the four soul sale items, the iron key, the max health cost and a save and reload.
 * Run with FAST=1 scripts/test-one.sh ExpandedSoulPactTest
 */
public class ExpandedSoulPactTest {

	static int failures = 0, checks = 0;

	static void check( boolean ok, String what ) {
		checks++;
		if (!ok) {
			failures++;
			System.out.println( "FAIL: " + what );
		}
	}

	static boolean hasText( String s ) {
		return s != null && !s.contains( "NO_TEXT" ) && !s.startsWith( "!!!" );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		try {
			check( hasText( Messages.get( WanderingImp.class, "name" ) ) && hasText( Messages.get( WanderingImp.class, "desc" ) ) && hasText( Messages.get( WanderingImp.class, "interact" ) ), "Wanderer text" );
			check( hasText( Messages.get( SoulPact.class, "name" ) ) && hasText( new SoulPact().desc() ), "soul pact text" );
			check( hasText( Messages.get( SoulPactRoom.SoulPactRoomDeco.class, "name" ) ), "ritual circle text" );
			check( hasText( Messages.get( Notes.Landmark.class, "wandering_imp" ) ), "landmark text" );
			check( hasText( Messages.get( com.shatteredpixel.shatteredpixeldungeon.expanded.windows.WndSoulTradeItem.class, "pact", 10 ) ), "button text" );

			int built = 0;
			for (int seed = 1; seed <= 6; seed++) {
				GamesInProgress.selectedClass = HeroClass.WARRIOR;
				Dungeon.seed = seed * 7919L;
				Dungeon.sandbox = true;
				Dungeon.init();
				Dungeon.depth = 7;
				Dungeon.LimitedDrops.EXPANDED_PACT_CHANCE.count = 100;
				Level l = Dungeon.newLevel();
				Dungeon.switchLevel( l, l.entrance() );
				if (!(l instanceof RegularLevel)) continue;

				boolean room = false;
				for (Room r : ((RegularLevel) l).rooms()) if (r instanceof SoulPactRoom) room = true;
				if (!room) {
					check( false, "seed " + seed + " forced chance gave no soul pact room (" + l.getClass().getSimpleName() + ")" );
					continue;
				}
				built++;
				check( Dungeon.LimitedDrops.EXPANDED_PACT_CHANCE.count <= 2, "chance spent after the room, now " + Dungeon.LimitedDrops.EXPANDED_PACT_CHANCE.count );

				WanderingImp imp = null;
				for (Mob m : l.mobs) if (m instanceof WanderingImp) imp = (WanderingImp) m;
				check( imp != null, "Wanderer placed" );

				int sale = 0;
				Heap first = null;
				boolean key = false;
				for (Heap h : l.heaps.valueList()) {
					if (h.type == Heap.Type.FOR_SOUL_SALE) { sale++; if (first == null) first = h; }
					for (Item i : h.items) if (i instanceof IronKey) key = true;
				}
				check( sale == 4, "four soul sale items, got " + sale );
				//a key can also sit inside a mimic
				for (Mob m : l.mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) {
					java.util.ArrayList<Item> mi = ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) m).items;
					if (mi != null) for (Item i : mi) if (i instanceof IronKey) key = true;
				}
				if (!key) {
					StringBuilder sb = new StringBuilder();
					for (Room r : ((RegularLevel) l).rooms()) sb.append( r.getClass().getSimpleName() ).append( ' ' );
					System.out.println( "  no key, seed " + seed + " " + l.getClass().getSimpleName() + " rooms " + sb );
				}
				check( key, "iron key for the locked door" );

				if (first != null) {
					check( hasText( first.title() ), "soul sale heap title" );
					int price = SoulPactRoom.soulValue( first.peek() );
					check( price >= 10 && price <= 60, "price in range, " + price );
					int ht = Dungeon.hero.HT;
					Item got = first.pickUp();
					Buff.affect( Dungeon.hero, SoulPact.class ).addLevel( price );
					Dungeon.hero.updateHT( false );
					check( Dungeon.hero.HT == Math.max( 1, ht - price ), "max health drops by the price, " + ht + " to " + Dungeon.hero.HT );
					check( got != null, "picked up the item" );
				}

				//save and reload the level, the heap type and the Wanderer must survive
				Bundle b = new Bundle();
				b.put( "level", l );
				Bundle back = Bundle.read( new java.io.ByteArrayInputStream( bundleBytes( b ) ) );
				Level l2 = (Level) back.get( "level" );
				int sale2 = 0;
				for (Heap h : l2.heaps.valueList()) if (h.type == Heap.Type.FOR_SOUL_SALE) sale2++;
				boolean imp2 = false;
				for (Mob m : l2.mobs) if (m instanceof WanderingImp) imp2 = true;
				check( sale2 == sale - 1 && imp2, "reload keeps soul sale items and the Wanderer" );
			}
			check( built > 0, "at least one soul pact room built" );
			System.out.println( "soul pact rooms built: " + built );
		} catch (Throwable t) {
			failures++;
			System.out.println( "FAIL: threw " + t );
			StackTraceElement[] st = t.getStackTrace();
			for (int i = 0; i < Math.min( 12, st.length ); i++) System.out.println( "        at " + st[i] );
		}
		System.out.println( "SUMMARY expanded soul pact: " + checks + " checks, failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}

	static byte[] bundleBytes( Bundle b ) throws Exception {
		java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
		Bundle.write( b, out );
		return out.toByteArray();
	}
}
