import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Reflection;

import java.io.File;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

/**
 * Reads the name and description of every item (unknown, then identified), monster, plant, trap, talent and armor ability,
 * and lists the ones with no text or with a hole left in it. (2027-01-02)
 *
 *   scripts/test-one.sh TextTest            everything
 *   scripts/test-one.sh TextTest Dagger     only classes with these names
 */
public class TextTest {

	static final java.io.PrintStream OUT = System.out;
	static final java.io.PrintStream QUIET = new java.io.PrintStream( new java.io.OutputStream(){ public void write( int b ){} public void write( byte[] b, int o, int l ){} } );
	static int failures = 0, read = 0, crashed = 0;
	static TreeSet<String> known, said = new TreeSet<>();

	interface Text { String get() throws Throwable; }

	static void read( String id, String what, Text t ){
		String s;
		try { s = t.get(); }
		catch (Throwable e){ crashed++; if (System.getProperty( "text.crashes" ) != null) OUT.println( "CRASH " + id + " " + what + " " + e + " at " + at( e ) ); return; }
		read++;
		if (s == null || s.contains( "NO TEXT" ) || s.matches( "(?s).*%(\\d+\\$)?[+,]?[0-9]*(\\.[0-9]+)?[dsf](?![a-z]).*" )){
			if (known.contains( id + " " + what ) || !said.add( id + what )) return;
			failures++;
			OUT.println( "FAIL: " + id + " " + what + " is \"" + String.valueOf( s ).replace( '\n', ' ' ) + "\"" );
		}
	}

	static String at( Throwable e ){
		for (StackTraceElement s : e.getStackTrace()) if (s.getClassName().startsWith( "com.shattered" )) return s.getFileName() + ":" + s.getLineNumber();
		return "?";
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		TestBoot.stubWindow();
		known = TestBoot.baseline( "text" );
		TreeSet<String> only = new TreeSet<>( Arrays.asList( args ) );
		File root = new File( Mob.class.getProtectionDomain().getCodeSource().getLocation().toURI() );
		List<String> names = new ArrayList<>();
		Files.walk( root.toPath() ).filter( p -> p.toString().endsWith( ".class" ) ).forEach( p -> {
			String n = root.toPath().relativize( p ).toString().replace( File.separatorChar, '.' );
			names.add( n.substring( 0, n.length() - 6 ) );
		} );
		java.util.Collections.sort( names );
		System.setOut( QUIET ); System.setErr( QUIET );
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4;
		Dungeon.init();
		Dungeon.depth = 3;
		Level l = Dungeon.newLevel();
		Dungeon.switchLevel( l, l.entrance() );
		Dungeon.hero.sprite = TestBoot.sprite();
		Actor.add( Dungeon.hero );
		int count = 0;
		for (String name : names){
			String id = name.replace( "com.shatteredpixel.shatteredpixeldungeon.", "" );
			if (!only.isEmpty() && !only.contains( id.substring( id.lastIndexOf( '.' ) + 1 ).split( "\\$" )[0] )) continue;
			Object o;
			try {
				Class<?> c = Class.forName( name );
				if (!Item.class.isAssignableFrom( c ) && !Mob.class.isAssignableFrom( c ) && !Plant.class.isAssignableFrom( c ) && !Trap.class.isAssignableFrom( c ) && !ArmorAbility.class.isAssignableFrom( c ) && !Blob.class.isAssignableFrom( c )) continue;
				if (Modifier.isAbstract( c.getModifiers() ) || c.isAnonymousClass() || c.isLocalClass() || (c.isMemberClass() && !Modifier.isStatic( c.getModifiers() ))) continue;
				o = Reflection.newInstance( c );
			} catch (Throwable t){ continue; }
			if (o == null) continue;
			count++;
			if (o instanceof Item){
				Item i = (Item) o;
				read( id, "name", i::name );
				read( id, "description", i::info );
				try { i.identify(); } catch (Throwable t){ i.levelKnown = i.cursedKnown = true; }
				read( id, "name once known", i::name );
				read( id, "description once known", i::info );
				try { for (String a : i.actions( Dungeon.hero )) read( id, "button " + a, () -> i.actionName( a, Dungeon.hero ) ); } catch (Throwable t){ crashed++; }
			} else if (o instanceof Mob){
				Mob m = (Mob) o;
				read( id, "name", m::name );
				read( id, "description", m::info );
			} else if (o instanceof Plant){
				read( id, "name", ((Plant) o)::name );
				read( id, "description", ((Plant) o)::desc );
			} else if (o instanceof Trap){
				read( id, "name", ((Trap) o)::name );
				read( id, "description", ((Trap) o)::desc );
			} else if (o instanceof Blob){
				read( id, "description", () -> ((Blob) o).tileDesc() == null ? "" : ((Blob) o).tileDesc() );
			} else {
				read( id, "name", ((ArmorAbility) o)::name );
				read( id, "description", ((ArmorAbility) o)::desc );
			}
		}
		if (only.isEmpty()) for (Talent t : Talent.values()){
			read( "talent " + t, "title", t::title );
			read( "talent " + t, "description", () -> t.desc( true ) );
		}
		System.setOut( OUT );
		OUT.println( "SUMMARY text classes: " + count + ", texts read: " + read + ", needed more around them: " + crashed + ", failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
