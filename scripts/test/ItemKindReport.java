import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemKind;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.io.File;
import java.io.PrintWriter;
import java.lang.reflect.Modifier;
import java.nio.file.*;
import java.util.*;

/** Sorts every item class in the game into ItemKind and writes kind, name, class. ItemKindReport [out.tsv] */
public class ItemKindReport {
	public static void main( String[] a ) throws Throwable {
		TestBoot.boot();
		File root = new File( Item.class.getProtectionDomain().getCodeSource().getLocation().toURI() );
		TreeMap<ItemKind, TreeMap<String, String>> all = new TreeMap<>();
		List<String> names = new ArrayList<>();
		if (root.isDirectory()){
			Path p = root.toPath();
			Files.walk( p ).filter( f -> f.toString().endsWith( ".class" ) ).forEach( f -> names.add( p.relativize( f ).toString().replace( '\\', '.' ).replace( '/', '.' ).replaceAll( "\\.class$", "" ) ) );
		} else {
			try (java.util.jar.JarFile j = new java.util.jar.JarFile( root )){ j.stream().forEach( e -> { if (e.getName().endsWith( ".class" )) names.add( e.getName().replace( '/', '.' ).replaceAll( "\\.class$", "" ) ); } ); }
		}
		int made = 0, failed = 0;
		for (String n : names){
			if (!n.startsWith( "com.shatteredpixel" )) continue;
			Class<?> c;
			try { c = Class.forName( n, false, Item.class.getClassLoader() ); } catch (Throwable t){ continue; }
			if (!Item.class.isAssignableFrom( c ) || Modifier.isAbstract( c.getModifiers() ) || c.isAnonymousClass()) continue;
			if (!n.contains( ".items." ) && !n.contains( ".plants." )) continue; //pieces of monsters and rooms
			String name = Messages.get( c, "name" );
			if (name.contains( Messages.NO_TEXT_FOUND )) continue; //base classes and pieces, not things a player can hold
			ItemKind k = ItemKind.of( c );
			made++;
			all.computeIfAbsent( k, x -> new TreeMap<>() ).put( name + "\t" + c.getName().replace( "com.shatteredpixel.shatteredpixeldungeon.", "" ), "" );
		}
		try (PrintWriter w = new PrintWriter( a.length > 0 ? a[0] : "item-kinds.tsv", "UTF-8" )){
			for (ItemKind k : all.keySet()) for (String s : all.get( k ).keySet()) w.println( k + "\t" + s );
		}
		StringBuilder b = new StringBuilder();
		for (ItemKind k : all.keySet()) b.append( k ).append( ' ' ).append( all.get( k ).size() ).append( ", " );
		System.out.println( "SUMMARY " + made + " items. " + b );
		System.exit( 0 );
	}
}
