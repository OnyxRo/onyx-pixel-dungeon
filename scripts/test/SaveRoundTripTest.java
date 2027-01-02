import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Saves and reloads everything the game can save. Every number and switch a class keeps is changed on its own, the object is
 * saved and loaded into a fresh one, and a value that was written but did not come back is a failure. So is saving that
 * changes the object itself (2027-01-02, fifteen classes wrote where they should have read, or used one key twice).
 *
 *   scripts/test-one.sh SaveRoundTripTest            every class
 *   scripts/test-one.sh SaveRoundTripTest Goo Tengu  only classes with these names
 */
public class SaveRoundTripTest {

	//values the game sets again on purpose when it loads
	static final String[] FINE = System.getProperty( "save.fine", "" ).split( "," );

	static String save( Bundlable o ){
		Bundle b = new Bundle();
		o.storeInBundle( b );
		return b.toString();
	}

	static Object other( Class<?> t, Object v ){
		if (t == boolean.class) return !(Boolean) v;
		if (t == int.class) return (Integer) v + 3;
		return (Float) v + 1.5f;
	}

	static boolean same( Object a, Object b ){
		return a instanceof Float ? Math.abs( (Float) a - (Float) b ) < 0.01f : a.equals( b );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		TreeSet<String> only = new TreeSet<>( java.util.Arrays.asList( args ) ), fine = new TreeSet<>( java.util.Arrays.asList( FINE ) ), seen = new TreeSet<>();
		File root = new File( Mob.class.getProtectionDomain().getCodeSource().getLocation().toURI() );
		List<String> names = new ArrayList<>();
		Files.walk( root.toPath() ).filter( p -> p.toString().endsWith( ".class" ) ).forEach( p -> {
			String n = root.toPath().relativize( p ).toString().replace( File.separatorChar, '.' );
			names.add( n.substring( 0, n.length() - 6 ) );
		} );
		java.util.Collections.sort( names );
		java.io.PrintStream out = System.out;
		java.io.PrintStream quiet = new java.io.PrintStream( new java.io.ByteArrayOutputStream(){ public synchronized void write( byte[] b, int o, int l ){} public synchronized void write( int b ){} } );
		int classes = 0, fields = 0, failures = 0, skipped = 0;
		java.util.TreeSet<String> known = TestBoot.baseline( "save" );
		for (String name : names) try {
			String simple = name.substring( name.lastIndexOf( '.' ) + 1 );
			if (!only.isEmpty() && !only.contains( simple.split( "\\$" )[0] )) continue;
			Class<?> c;
			try { c = Class.forName( name ); } catch (Throwable t) { continue; }
			if (!Bundlable.class.isAssignableFrom( c ) || Modifier.isAbstract( c.getModifiers() ) || c.isAnonymousClass() || c.isLocalClass() || c.isEnum()) continue;
			if (c.isMemberClass() && !Modifier.isStatic( c.getModifiers() )) continue;
			System.setOut( quiet ); System.setErr( quiet );
			String base;
			try {
				Bundlable o = (Bundlable) Reflection.newInstance( c );
				if (o == null) { skipped++; continue; }
				com.watabou.utils.Random.pushGenerator( 7 ); o = (Bundlable) Reflection.newInstance( c ); com.watabou.utils.Random.popGenerator();
				base = save( o );
				//something with a random id in it writes differently every time, so a change in it says nothing
				com.watabou.utils.Random.pushGenerator( 7 ); o = (Bundlable) Reflection.newInstance( c ); com.watabou.utils.Random.popGenerator();
				if (!base.equals( save( o ) )) { skipped++; continue; }
			} catch (Throwable t) { skipped++; continue; } finally { System.setOut( out ); }
			classes++;
			for (Class<?> k = c; k != null && k.getName().startsWith( "com.shatteredpixel" ); k = k.getSuperclass()){
				for (Field f : k.getDeclaredFields()){
					int m = f.getModifiers(); Class<?> t = f.getType();
					if (Modifier.isStatic( m ) || Modifier.isFinal( m ) || (t != int.class && t != float.class && t != boolean.class)) continue;
					String id = k.getSimpleName() + "." + f.getName();
					if (seen.contains( id ) || fine.contains( id )) continue;
					System.setOut( quiet );
					try {
						f.setAccessible( true );
						com.watabou.utils.Random.pushGenerator( 7 ); Bundlable a = (Bundlable) Reflection.newInstance( c ); com.watabou.utils.Random.popGenerator();
						Object v = other( t, f.get( a ) );
						f.set( a, v );
						String written = save( a );
						fields++;
						String wrong = null;
						if (!same( v, f.get( a ) )) wrong = "saving changes it from " + v + " to " + f.get( a );
						else if (!written.equals( base )){
							Bundlable b = (Bundlable) Reflection.newInstance( c );
							Bundle in = new Bundle(); a.storeInBundle( in );
							b.restoreFromBundle( in );
							if (!same( v, f.get( b ) )) wrong = "saved as " + v + ", loads as " + f.get( b );
						}
						//a class that rolls its own dice writes differently each time anyway, so make a few untouched ones before blaming the field
						for (int i = 0; i < 12 && wrong != null; i++){
							com.watabou.utils.Random.pushGenerator( 7 ); Bundlable plain = (Bundlable) Reflection.newInstance( c ); com.watabou.utils.Random.popGenerator();
							if (!base.equals( save( plain ) )) wrong = null;
						}
						if (wrong != null){
							seen.add( id );
							if (known.contains( c.getName().replace( "com.shatteredpixel.shatteredpixeldungeon.", "" ) + " " + id )){ seen.add( id ); continue; }
							failures++;
							System.setOut( out );
							System.out.println( "FAIL: " + c.getName().replace( "com.shatteredpixel.shatteredpixeldungeon.", "" ) + " " + id + " " + wrong );
						}
					} catch (Throwable e){
						//a value the class cannot hold, or a class that needs a floor around it
						skipped++;
					} finally { System.setOut( out ); }
				}
			}
		} catch (Throwable t){ System.setOut( out ); skipped++; System.out.println( "SKIP " + name + " " + t ); }
		System.out.println( "SUMMARY saves classes: " + classes + ", values: " + fields + ", skipped: " + skipped + ", failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
