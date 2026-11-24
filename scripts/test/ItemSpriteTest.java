import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Reflection;

/**
 * Every item in the journal catalog must point at a picture that exists on the item sheet. One that does not
 * crashes the game as soon as the journal's item list is opened (it happened on 2026-10-23).
 */
public class ItemSpriteTest {

	//Transformation PD's second sheet (EXItemSpriteSheet) marks its numbers with a flag, ItemSprite draws those from ex_items.png
	static boolean hasPicture( int image ) {
		//ex_items.png is 256 by 512, 16 columns and 32 rows
		//Tower PD pictures added after its first port are files of their own
		if (com.shatteredpixel.shatteredpixeldungeon.sprites.TowerItemSprites.is( image ))
			return new java.io.File( com.shatteredpixel.shatteredpixeldungeon.sprites.TowerItemSprites.file( image ) ).exists();
		if (EXItemSpriteSheet.isEX( image )) return (image & 0xFFFF) < 16 * 32;
		return ItemSpriteSheet.film.get( image ) != null;
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		int failures = 0, checks = 0;
		//the film works out each picture from the sheet size written in ItemSpriteSheet. When items.png grew a row and the
		//number did not, every lower item showed half of the next picture (2026-11-01)
		{
			checks++;
			java.awt.image.BufferedImage sheet = javax.imageio.ImageIO.read( new java.io.File( "sprites/items.png" ) );
			java.lang.reflect.Field h = ItemSpriteSheet.class.getDeclaredField( "TX_HEIGHT" );
			h.setAccessible( true );
			if (sheet.getHeight() != h.getInt( null ) || sheet.getWidth() != 256) {
				failures++;
				System.out.println( "FAIL: items.png is " + sheet.getWidth() + "x" + sheet.getHeight() + " but ItemSpriteSheet.TX_HEIGHT is " + h.getInt( null ) );
			}
		}
		//the bestiary loads every monster class on the hero select screen, before any hero exists (crash eeca67f4)
		com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero = null;
		for (com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary b : com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.values()) {
			for (Class<?> cls : b.entities()) {
				try {
					Class.forName( cls.getName(), true, cls.getClassLoader() );
				} catch (Throwable t) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " cannot load with no hero, " + (t.getCause() != null ? t.getCause() : t) );
				}
				//the bestiary grid draws every monster's sprite, a monster with no sprite class crashed it (crash bfaed6d6)
				if (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob.class.isAssignableFrom( cls )) {
					try {
						Object m = com.watabou.utils.Reflection.newInstance( cls );
						java.lang.reflect.Field f = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob.class.getDeclaredField( "spriteClass" );
						f.setAccessible( true );
						if (m == null) {
							failures++;
							String why = "";
							try { java.lang.reflect.Constructor<?> k = cls.getDeclaredConstructor(); k.setAccessible( true ); k.newInstance(); } catch (Throwable t2) { Throwable r = t2.getCause() != null ? t2.getCause() : t2; why = ", " + r; if (r.getStackTrace().length > 0) why += " at " + r.getStackTrace()[0]; }
							System.out.println( "FAIL: " + cls.getName() + " cannot be made with no arguments, the bestiary would crash" + why );
						} else if (f.get( m ) == null) {
							failures++;
							System.out.println( "FAIL: " + cls.getName() + " has no sprite class, the bestiary would crash" );
						}
					} catch (Throwable t) {
						//creation problems are covered by the monster arena
					}
				}
			}
		}
		for (Catalog cat : Catalog.values()) {
			for (Class<?> cls : cat.items()) {
				if (!Item.class.isAssignableFrom( cls )) continue;
				Item item;
				try {
					item = (Item) Reflection.newInstance( cls );
				} catch (Throwable t) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " could not be made, " + t );
					continue;
				}
				if (item == null) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " could not be made" );
					continue;
				}
				checks++;
				if (!hasPicture( item.image )) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " image " + item.image + " is not on the item sheet" );
				}
				//a sealed armor draws a glow placed by its picture's size, mod pictures crashed it (crash 73192b63)
				if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) {
					try {
						java.lang.reflect.Field sf = com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor.class.getDeclaredField( "seal" );
						sf.setAccessible( true );
						sf.set( item, new com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal() );
						item.emitter();
						sf.set( item, null );
					} catch (Throwable t) {
						failures++;
						System.out.println( "FAIL: " + cls.getName() + " with a seal, " + t );
					}
				}
				//the journal shows item text from the title screen, before any hero exists
				com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero = null;
				try {
					com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.catalogText( item );
				} catch (Throwable t) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " journal text with no hero, " + t );
				}
				//the journal catalog also asks each item for its glow (crash 2c77a2c1)
				try {
					item.glowing();
				} catch (Throwable t) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " glowing with no hero, " + t );
				}
				if (item instanceof Ring) ((Ring) item).anonymize();
				else if (item instanceof Potion) ((Potion) item).anonymize();
				else if (item instanceof Scroll) ((Scroll) item).anonymize();
				if (!hasPicture( item.image )) {
					failures++;
					System.out.println( "FAIL: " + cls.getName() + " unidentified image " + item.image + " is not on the item sheet" );
				}
			}
		}
		System.out.println( "SUMMARY item sprites " + checks + " items, " + failures + " failures" );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
