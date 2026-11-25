import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Item interactions (2026-11-23). Every concrete item class in the game, not only the catalog, run through the
 * systems that take "any item" or pick one at random. The point is the cross product: a new seed reaching an old
 * table, a thief taking a mod item, a scroll of transmutation meeting a ported weapon.
 *
 *   InteractionTest                 everything
 *   InteractionTest --only=phase    one phase: basic, transmute, heap, thief, thieves, buffs, floor, throws, zaps, burn, bags, alchemy, actions, matrix, generator, loot
 *   InteractionTest Name ...        just those item classes (simple names), every phase
 *   -Dskip=Name.action,...          steps to leave out (a hang found earlier)
 *
 * Every item action is run with the prompts caught (GameScene.testItemHook and testCellHook). An action that asks
 * for an item is then given every item class it accepts, which is the matrix phase. Lines starting FAIL are bugs,
 * one per kind of crash, with the classes that hit it listed under SIG at the end.
 */
public class InteractionTest {

	static List<Class<? extends Item>> ALL = new ArrayList<>();
	static List<Class<? extends Mob>> MOBS = new ArrayList<>();
	static final Map<String, List<String>> SIGS = new LinkedHashMap<>();
	static int headless = 0, steps = 0;
	static final Map<String, Integer> HEADLESS = new java.util.TreeMap<>();
	static final List<Class<? extends Buff>> BUFFS = new ArrayList<>();
	static final List<Class<?>> FLOOR = new ArrayList<>();
	static String only = null;
	static String skip = "," + System.getProperty( "skip", "" ) + ",";

	static volatile String current = "";
	static volatile long since = System.currentTimeMillis();

	public static void main(String[] args) throws Exception {
		TestBoot.boot();
		TestBoot.stubWindow();
		List<String> names = new ArrayList<>();
		for (String a : args) {
			if (a.startsWith( "--only=" )) only = a.substring( 7 );
			else names.add( a );
		}
		scan( names );
		System.out.println( "items: " + ALL.size() + ", monsters: " + MOBS.size() );

		final Thread main = Thread.currentThread();
		Thread dog = new Thread( () -> {
			String last = "";
			while (true) {
				try { Thread.sleep( 2000 ); } catch (InterruptedException e) { return; }
				if (!current.equals( last ) || current.isEmpty()) { last = current; continue; }
				if (System.currentTimeMillis() - since > 90000) {
					System.out.println( "HANG: " + current + " (over 90 seconds)" );
					for (StackTraceElement e : main.getStackTrace()) System.out.println( "        at " + e );
					System.out.flush();
					Runtime.getRuntime().halt( 3 );
				}
			}
		} );
		dog.setDaemon( true );
		dog.start();

		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 777L;
		Dungeon.sandbox = true;
		Dungeon.init();
		freshLevel();

		if (on( "generator" )) generator();
		if (on( "loot" )) loot();
		if (only != null && only.equals( "thieves" )) { thieves(); ALL.clear(); }
		if (only != null && only.equals( "buffs" )) { buffs(); ALL.clear(); }
		if (only != null && only.equals( "floor" )) { floor(); ALL.clear(); }
		if (only != null && only.equals( "throws" )) { throwsPhase(); ALL.clear(); }
		if (only != null && only.equals( "zaps" )) { zaps(); ALL.clear(); }
		int n = 0;
		for (Class<? extends Item> c : ALL) {
			if (++n % 40 == 0) freshLevel();
			Random.pushGenerator( c.getName().hashCode() );
			try {
				perItem( c );
			} finally {
				Random.popGenerator();
			}
		}

		System.out.println();
		int kinds = 0, total = 0;
		for (Map.Entry<String, List<String>> e : SIGS.entrySet()) {
			kinds++;
			total += e.getValue().size();
			List<String> v = e.getValue();
			System.out.println( "SIG x" + v.size() + " " + e.getKey() + "  <-  " + String.join( ", ", v.subList( 0, Math.min( 8, v.size() ) ) ) + (v.size() > 8 ? " ..." : "") );
		}
		for (Map.Entry<String, Integer> e : HEADLESS.entrySet()) System.out.println( "HEADLESS x" + e.getValue() + " " + e.getKey() );
		System.out.println( "SUMMARY steps: " + steps + ", crash kinds: " + kinds + ", failing steps: " + total + ", headless only: " + headless );
		Runtime.getRuntime().halt( kinds == 0 ? 0 : 1 );
	}

	static boolean on( String phase ) {
		return only == null || only.equals( phase );
	}

	// ---------------------------------------------------------------- finding the classes

	@SuppressWarnings("unchecked")
	static void scan( List<String> names ) throws Exception {
		File root = null;
		for (String p : System.getProperty( "java.class.path" ).split( File.pathSeparator )) {
			File f = new File( p, "com/shatteredpixel/shatteredpixeldungeon/items/Item.class" );
			if (f.exists()) { root = new File( p ); break; }
		}
		if (root == null) throw new RuntimeException( "game classes not found on the class path" );
		TreeSet<String> found = new TreeSet<>();
		walk( root, root, found );
		for (String cn : found) {
			Class<?> c;
			try { c = Class.forName( cn, false, InteractionTest.class.getClassLoader() ); } catch (Throwable t) { continue; }
			if (Modifier.isAbstract( c.getModifiers() ) || c.isAnonymousClass() || c.isLocalClass()) continue;
			if (c.getEnclosingClass() != null && !Modifier.isStatic( c.getModifiers() )) continue;
			boolean named = names.isEmpty() || names.contains( c.getSimpleName() );
			try {
				Constructor<?> k = c.getDeclaredConstructor();
				if (!Modifier.isPublic( k.getModifiers() ) && !Modifier.isPublic( c.getModifiers() )) continue;
			} catch (NoSuchMethodException | LinkageError e) { continue; }
			if (Item.class.isAssignableFrom( c )) { if (named) ALL.add( (Class<? extends Item>) c ); }
			else if (Mob.class.isAssignableFrom( c )) MOBS.add( (Class<? extends Mob>) c );
			else if (Buff.class.isAssignableFrom( c )) BUFFS.add( (Class<? extends Buff>) c );
			else if (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap.class.isAssignableFrom( c ) || com.shatteredpixel.shatteredpixeldungeon.plants.Plant.class.isAssignableFrom( c )
					|| com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.class.isAssignableFrom( c )) FLOOR.add( c );
			else if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility.class.isAssignableFrom( c )) ABILITIES.add( c );
		}
	}

	static void walk( File root, File dir, TreeSet<String> out ) {
		File[] fs = dir.listFiles();
		if (fs == null) return;
		for (File f : fs) {
			if (f.isDirectory()) walk( root, f, out );
			else if (f.getName().endsWith( ".class" ) && !f.getName().matches( ".*\\$\\d+.*" )) {
				String rel = root.toURI().relativize( f.toURI() ).getPath();
				if (!rel.startsWith( "com/shatteredpixel/shatteredpixeldungeon/" )) continue;
				out.add( rel.substring( 0, rel.length() - 6 ).replace( '/', '.' ) );
			}
		}
	}

	// ---------------------------------------------------------------- running a step

	interface Step { void run() throws Throwable; }

	static boolean step( String who, String what, Step s ) {
		if (skip.contains( "," + who + "." + what + "," )) return true;
		steps++;
		current = who + " " + what;
		since = System.currentTimeMillis();
		try {
			s.run();
			return true;
		} catch (Throwable t) {
			if (t instanceof InvocationTargetException && t.getCause() != null) t = t.getCause();
			fail( who, what, t );
			return false;
		} finally {
			GameScene.testItemHook = null;
			GameScene.testCellHook = null;
		}
	}

	static boolean headlessLimit( Throwable t ) {
		String m = String.valueOf( t.getMessage() );
		if (t instanceof NullPointerException && m.matches( "(?is).*(emitter|sprite|fieldOfView|Camera|[.]parent|emoicons|scene|recycle|Game[.]instance|\"this[.]game\"|statusPane|toolbar|camera).*" )) return true;
		if (t instanceof ClassCastException && m.contains( "sprites.CharSprite cannot be cast" )) return true;
		for (StackTraceElement e : t.getStackTrace()) {
			String s = e.toString();
			if (s.contains( "com.watabou.noosa.Game.switchScene" ) || s.contains( "com.watabou.noosa.Game.resetScene" ) || s.contains( "com.badlogic" )
					|| s.contains( "com.watabou.glwrap" ) || s.contains( "com.watabou.noosa.audio" ) || s.contains( "TextureCache" )) return true;
		}
		return false;
	}

	static void fail( String who, String what, Throwable t ) {
		if (headlessLimit( t )) {
			headless++;
			String hw = "?";
			for (StackTraceElement e : t.getStackTrace()) if (e.getClassName().startsWith( "com.shatteredpixel" )) { hw = e.getClassName().replaceAll( ".*\\.", "" ) + "." + e.getMethodName() + ":" + e.getLineNumber(); break; }
			HEADLESS.merge( what.replaceAll( " .*", "" ) + " at " + hw, 1, Integer::sum );
			return;
		}
		String where = "?";
		for (StackTraceElement e : t.getStackTrace()) {
			if (e.getClassName().startsWith( "com.shatteredpixel" )) { where = e.getClassName().replaceAll( ".*\\.", "" ) + "." + e.getMethodName() + ":" + e.getLineNumber(); break; }
		}
		String sig = what.replaceAll( " .*", "" ) + " " + t.getClass().getSimpleName() + " at " + where;
		List<String> list = SIGS.computeIfAbsent( sig, k -> new ArrayList<>() );
		list.add( who + (what.contains( " " ) ? "(" + what.substring( what.indexOf( ' ' ) + 1 ) + ")" : "") );
		if (list.size() > 1) return;
		System.out.println( "FAIL: " + who + " " + what + ": " + t );
		StackTraceElement[] st = t.getStackTrace();
		for (int i = 0; i < Math.min( 7, st.length ); i++) System.out.println( "        at " + st[i] );
		if (t instanceof StackOverflowError && st.length > 7) {
			System.out.println( "        ... where it started:" );
			for (int i = Math.max( 7, st.length - 10 ); i < st.length; i++) System.out.println( "        at " + st[i] );
		}
		if (t.getCause() != null) System.out.println( "        caused by " + t.getCause() );
	}

	// ---------------------------------------------------------------- the world

	static void freshLevel() {
		try {
			Field f = MobArenaTest.class.getDeclaredField( "levelDepth" );
			f.setAccessible( true );
			f.setInt( null, -1 );
		} catch (Exception e) { throw new RuntimeException( e ); }
		Dungeon.depth = 7;
		MobArenaTest.level( 7 );
		freshHero();
	}

	/** A new hero on the same level, nothing carried, nothing else alive. */
	static Hero freshHero() {
		Actor.clear();
		Dungeon.level.mobs.clear();
		Dungeon.level.heaps.clear();
		Hero h = new Hero();
		Dungeon.hero = h;
		h.heroClass = HeroClass.WARRIOR;
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.initClassTalents( h );
		h.live();
		h.HP = h.HT = 5000;
		h.sprite = TestBoot.sprite();
		h.sprite.ch = h;
		h.pos = MobArenaTest.level.entrance();
		if (h.pos < 0 || !Dungeon.level.passable[h.pos]) {
			for (int i = 0; i < Dungeon.level.length(); i++) if (Dungeon.level.passable[i]) { h.pos = i; break; }
		}
		h.fieldOfView = new boolean[Dungeon.level.length()];
		java.util.Arrays.fill( h.fieldOfView, true );
		h.ready = true;
		Actor.add( h );
		try { Field cu = Item.class.getDeclaredField( "curUser" ); cu.setAccessible( true ); cu.set( null, h ); } catch (Exception e) { throw new RuntimeException( e ); }
		return h;
	}

	static <T extends Mob> T place( T m ) {
		m.pos = freeCell( Dungeon.hero.pos );
		if (m.pos < 0) return null;
		m.sprite = TestBoot.sprite();
		m.sprite.ch = m;
		Dungeon.level.mobs.add( m );
		Actor.add( m );
		return m;
	}

	static int freeCell( int pos ) {
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = pos + o;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && Actor.findChar( c ) == null) return c;
		}
		return -1;
	}

	static Item make( Class<? extends Item> c ) {
		return Reflection.newInstance( c );
	}

	static void roundTrip( Item i ) throws java.io.IOException {
		if (i == null) return;
		Bundle b = new Bundle();
		b.put( "item", i );
		Bundle back = Bundle.read( new java.io.ByteArrayInputStream( b.toString().getBytes( java.nio.charset.StandardCharsets.UTF_8 ) ) );
		Item r = (Item) back.get( "item" );
		if (r == null) throw new IllegalStateException( "came back from a save as nothing" );
		r.name(); r.info();
	}

	static Object call( Object o, String name, Class<?>[] types, Object... args ) throws Throwable {
		for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
			try {
				Method m = c.getDeclaredMethod( name, types );
				m.setAccessible( true );
				try { return m.invoke( o, args ); } catch (InvocationTargetException e) { throw e.getCause(); }
			} catch (NoSuchMethodException ignored) { }
		}
		throw new NoSuchMethodException( name );
	}

	static void act( Actor a ) throws Throwable {
		Method m = Actor.class.getDeclaredMethod( "act" );
		m.setAccessible( true );
		try { m.invoke( a ); } catch (InvocationTargetException e) { throw e.getCause(); }
	}

	// ---------------------------------------------------------------- per item

	static void perItem( Class<? extends Item> c ) {
		String who = c.getSimpleName();
		if (c.getEnclosingClass() != null) who = c.getEnclosingClass().getSimpleName() + "." + who;
		final String w = who;

		Item probe = null;
		try { probe = make( c ); } catch (Throwable t) { fail( w, "construct", t ); }
		if (probe == null) return;

		if (on( "basic" )) {
			step( w, "basic", () -> {
				Item i = make( c );
				i.name(); i.desc(); i.info(); i.value(); i.energyVal(); i.status();
				roundTrip( i );
			} );
			step( w, "random", () -> {
				for (int k = 0; k < 4; k++) {
					Item i = make( c ).random();
					if (i == null) return;
					i.identify(); i.name(); i.info(); i.value();
					roundTrip( i );
				}
			} );
			step( w, "upgrade", () -> {
				Item i = make( c );
				if (!i.isUpgradable()) return;
				freshHero();
				i.collect();
				i.upgrade(); i.upgrade( 2 ); i.info(); i.value();
				i.degrade();
				roundTrip( i );
			} );
			step( w, "split", () -> {
				Item i = make( c );
				if (!i.stackable) return;
				i.quantity( 3 );
				Item part = i.split( 1 );
				if (part != null && !part.isSimilar( i )) throw new IllegalStateException( "split part is not similar to the stack" );
				freshHero();
				i.collect();
				if (part != null) part.collect();
			} );
		}

		if (on( "transmute" )) {
			step( w, "transmute", () -> {
				for (int k = 0; k < 6; k++) {
					Item i = make( c );
					Item r = ScrollOfTransmutation.changeItem( i );
					if (r != null) { r.name(); r.info(); roundTrip( r ); }
				}
			} );
		}

		if (on( "heap" )) {
			for (String what : new String[]{ "burn", "freeze", "explode" }) {
				step( w, "heap-" + what, () -> {
					freshHero();
					Item i = make( c );
					int cell = freeCell( Dungeon.hero.pos );
					if (cell < 0) return;
					Heap h = Dungeon.level.drop( i, cell );
					if (what.equals( "burn" )) h.burn();
					else if (what.equals( "freeze" )) h.freeze();
					else h.explode();
				} );
			}
		}

		if (on( "thief" )) {
			step( w, "thief", () -> {
				Hero h = freshHero();
				Item i = make( c );
				if (!i.collect( h.belongings.backpack )) return;
				Thief t = place( new Thief() );
				if (t == null) return;
				call( t, "steal", new Class[]{ Hero.class }, h );
				if (t.item != null) { t.item.name(); roundTrip( t.item ); }
				Buff.affect( t, Burning.class ).reignite( t );
				act( t.buff( Burning.class ) );
				t.die( null );
			} );
		}

		if (on( "burn" )) {
			step( w, "hero-burn", () -> {
				Hero h = freshHero();
				Item i = make( c );
				if (!i.collect( h.belongings.backpack )) return;
				Burning b = Buff.affect( h, Burning.class );
				b.reignite( h, 20 );
				for (int k = 0; k < 12 && h.buff( Burning.class ) != null; k++) act( b );
			} );
			step( w, "hero-frost", () -> {
				Hero h = freshHero();
				Item i = make( c );
				if (!i.collect( h.belongings.backpack )) return;
				for (int k = 0; k < 4; k++) { Buff.affect( h, Frost.class, 3f ); Buff.detach( h, Frost.class ); }
			} );
		}

		if (on( "bags" )) {
			step( w, "bags", () -> {
				for (Class<? extends Item> bc : ALL) {
					if (!Bag.class.isAssignableFrom( bc )) continue;
					Bag bag = (Bag) make( bc );
					if (bag == null) continue;
					Item i = make( c );
					current = w + " bags " + bc.getSimpleName();
					if (bag.canHold( i )) i.collect( bag );
				}
			} );
		}

		if (on( "equip" ) && probe instanceof EquipableItem) {
			step( w, "equip", () -> {
				Hero h = freshHero();
				EquipableItem i = (EquipableItem) make( c );
				if (!i.collect( h.belongings.backpack )) return;
				if (i.doEquip( h )) {
					h.belongings.weapon(); h.belongings.armor();
					i.info();
					Bundle b = new Bundle();
					h.storeInBundle( b );
					i.doUnequip( h, true );
				}
			} );
		}

		if (on( "alchemy" )) alchemy( w, c );
		if (on( "actions" ) || on( "matrix" )) actions( w, c );
	}

	// ---------------------------------------------------------------- alchemy

	static List<Recipe> RECIPES;
	static List<Class<? extends Item>> PARTNERS;

	@SuppressWarnings("unchecked")
	static void alchemy( String w, Class<? extends Item> c ) {
		if (RECIPES == null) {
			RECIPES = new ArrayList<>();
			TreeSet<String> partnerNames = new TreeSet<>();
			try {
				for (String f : new String[]{ "variableRecipes", "oneIngredientRecipes", "twoIngredientRecipes", "threeIngredientRecipes" }) {
					Field fd = Recipe.class.getDeclaredField( f );
					fd.setAccessible( true );
					for (Recipe r : (Recipe[]) fd.get( null )) {
						RECIPES.add( r );
						if (r instanceof Recipe.SimpleRecipe) {
							Field in = Recipe.SimpleRecipe.class.getDeclaredField( "inputs" );
							in.setAccessible( true );
							Class<?>[] ins = (Class<?>[]) in.get( r );
							if (ins != null) for (Class<?> x : ins) partnerNames.add( x.getName() );
						}
					}
				}
			} catch (Exception e) { throw new RuntimeException( e ); }
			//the usual second ingredients of the variable recipes
			for (String s : new String[]{ "items.weapon.missiles.darts.Dart", "items.bombs.Bomb", "items.Honeypot", "items.quest.GooBlob",
					"items.quest.MetalShard", "items.potions.PotionOfHealing", "items.scrolls.ScrollOfUpgrade", "items.plants.Plant",
					"items.potions.exotic.PotionOfShielding", "items.scrolls.exotic.ScrollOfEnchantment", "items.wands.WandOfMagicMissile",
					"items.weapon.melee.Sword", "items.armor.LeatherArmor", "items.rings.RingOfEnergy", "items.stones.StoneOfAugmentation" })
				partnerNames.add( "com.shatteredpixel.shatteredpixeldungeon." + s );
			PARTNERS = new ArrayList<>();
			for (String s : partnerNames) {
				try { PARTNERS.add( (Class<? extends Item>) Class.forName( s ) ); } catch (Throwable ignored) { }
			}
			for (Class<? extends Item> x : ALL) {
				if (com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed.class.isAssignableFrom( x ) && !PARTNERS.contains( x )) PARTNERS.add( x );
			}
			System.out.println( "alchemy: " + RECIPES.size() + " recipes, " + PARTNERS.size() + " partner items" );
		}
		List<List<Class<? extends Item>>> sets = new ArrayList<>();
		sets.add( list( c ) ); sets.add( list( c, c ) ); sets.add( list( c, c, c ) );
		for (Class<? extends Item> p : PARTNERS) { sets.add( list( c, p ) ); sets.add( list( c, p, p ) ); sets.add( list( p, c, c ) ); }
		for (List<Class<? extends Item>> set : sets) {
			String label = "alchemy";
			if (set.size() > 1) { StringBuilder sb = new StringBuilder( "alchemy with" ); for (Class<?> x : set) if (x != c) { sb.append( ' ' ).append( x.getSimpleName() ); break; } label = sb.toString(); }
			step( w, label, () -> {
				ArrayList<Item> in = new ArrayList<>();
				for (Class<? extends Item> x : set) { Item i = make( x ); if (i == null) return; in.add( i ); }
				for (Recipe r : RECIPES) {
					current = w + " alchemy " + r.getClass().getName();
					if (!r.testIngredients( in )) continue;
					r.cost( in );
					Item s = r.sampleOutput( in );
					if (s != null) s.name();
					freshHero();
					ArrayList<Item> in2 = new ArrayList<>();
					for (Class<? extends Item> x : set) { Item i = make( x ); i.quantity( Math.max( i.quantity(), 3 ) ); in2.add( i ); }
					Item out = r.brew( in2 );
					if (out != null) { out.name(); out.info(); roundTrip( out ); }
				}
			} );
		}
	}

	@SafeVarargs
	static List<Class<? extends Item>> list( Class<? extends Item>... cs ) {
		List<Class<? extends Item>> l = new ArrayList<>();
		for (Class<? extends Item> x : cs) l.add( x );
		return l;
	}

	// ---------------------------------------------------------------- actions and the matrix

	static final String[] SKIP_ACTIONS = { "DROP" };

	static void actions( String w, Class<? extends Item> c ) {
		Hero h0 = freshHero();
		Item probe = make( c );
		ArrayList<String> acts;
		try {
			if (!probe.collect( h0.belongings.backpack )) return;
			acts = new ArrayList<>( probe.actions( h0 ) );
		} catch (Throwable t) { fail( w, "actions-list", t ); return; }

		for (String a : acts) {
			boolean skipIt = false;
			for (String s : SKIP_ACTIONS) if (s.equals( a )) skipIt = true;
			if (skipIt) continue;

			final WndBag.ItemSelector[] sel = new WndBag.ItemSelector[1];
			final CellSelector.Listener[] cell = new CellSelector.Listener[1];
			if (on( "actions" )) {
				step( w, "action " + a, () -> {
					Hero h = freshHero();
					Item i = make( c );
					if (!i.collect( h.belongings.backpack )) return;
					GameScene.testItemHook = s -> sel[0] = s;
					GameScene.testCellHook = l -> cell[0] = l;
					i.execute( h, a );
					GameScene.testItemHook = null;
					GameScene.testCellHook = null;
					if (cell[0] != null) {
						Rat r = place( new Rat() );
						if (r != null) { r.HP = r.HT = 1000; cell[0].onSelect( r.pos ); }
					}
				} );
				if (cell[0] != null) {
					step( w, "action " + a + " cancelled", () -> {
						Hero h = freshHero();
						Item i = make( c );
						if (!i.collect( h.belongings.backpack )) return;
						final CellSelector.Listener[] l2 = new CellSelector.Listener[1];
						GameScene.testCellHook = l -> l2[0] = l;
						GameScene.testItemHook = s -> { };
						i.execute( h, a );
						GameScene.testCellHook = null;
						if (l2[0] != null) l2[0].onSelect( null );
					} );
				}
				if (sel[0] != null) {
					step( w, "action " + a + " cancelled", () -> {
						Hero h = freshHero();
						Item i = make( c );
						if (!i.collect( h.belongings.backpack )) return;
						final WndBag.ItemSelector[] s2 = new WndBag.ItemSelector[1];
						GameScene.testItemHook = s -> s2[0] = s;
						GameScene.testCellHook = l -> { };
						i.execute( h, a );
						GameScene.testItemHook = null;
						if (s2[0] != null) { s2[0].textPrompt(); s2[0].preferredBag(); s2[0].onSelect( null ); }
					} );
				}
			}
			if (on( "matrix" ) && (sel[0] != null || only != null)) matrix( w, c, a );
		}
	}

	/** The item asked for an item. Give it each item class it says it accepts, one at a time. */
	static void matrix( String w, Class<? extends Item> c, String a ) {
		//find the selector once, with a hero holding nothing else, and ask it which targets it accepts
		final WndBag.ItemSelector[] sel = new WndBag.ItemSelector[1];
		try {
			Hero h = freshHero();
			Item i = make( c );
			if (!i.collect( h.belongings.backpack )) return;
			GameScene.testItemHook = s -> sel[0] = s;
			GameScene.testCellHook = l -> { };
			i.execute( h, a );
		} catch (Throwable t) {
			return;
		} finally {
			GameScene.testItemHook = null;
			GameScene.testCellHook = null;
		}
		if (sel[0] == null) return;
		List<Class<? extends Item>> targets = new ArrayList<>();
		for (Class<? extends Item> t : ALL) {
			Item ti = make( t );
			if (ti == null) continue;
			current = w + " " + a + " asks about " + t.getSimpleName();
			try { if (sel[0].itemSelectable( ti )) targets.add( t ); } catch (Throwable e) { fail( w, "selectable " + t.getSimpleName(), e ); }
		}
		System.out.println( "matrix: " + w + " " + a + " takes " + targets.size() + " item classes" );
		for (Class<? extends Item> t : targets) {
			step( w, "on " + t.getSimpleName(), () -> {
				Hero h = freshHero();
				Item i = make( c );
				Item target = make( t );
				if (!target.collect( h.belongings.backpack )) return;
				if (!i.collect( h.belongings.backpack )) return;
				final WndBag.ItemSelector[] s = new WndBag.ItemSelector[1];
				GameScene.testItemHook = x -> s[0] = x;
				GameScene.testCellHook = l -> { };
				i.execute( h, a );
				if (s[0] == null) return;
				final CellSelector.Listener[] cell = new CellSelector.Listener[1];
				GameScene.testCellHook = l -> cell[0] = l;
				GameScene.testItemHook = x -> { };
				if (!s[0].itemSelectable( target )) return;
				s[0].onSelect( target );
				if (cell[0] != null) {
					Rat r = place( new Rat() );
					if (r != null) { r.HP = r.HT = 1000; cell[0].onSelect( r.pos ); }
				}
				for (Item x : h.belongings) { x.name(); }
				Bundle b = new Bundle();
				h.storeInBundle( b );
			} );
		}
	}

	// ---------------------------------------------------------------- random generation

	static void generator() {
		for (Generator.Category cat : Generator.Category.values()) {
			String w = "Generator." + cat.name();
			step( w, "tables", () -> {
				if (cat.classes == null) return;
				if (cat.probs != null && cat.probs.length != cat.classes.length) throw new IllegalStateException( "probs has " + cat.probs.length + " entries for " + cat.classes.length + " classes" );
				if (cat.defaultProbs != null && cat.defaultProbs.length != cat.classes.length) throw new IllegalStateException( "defaultProbs has " + cat.defaultProbs.length + " entries for " + cat.classes.length + " classes" );
				if (cat.defaultProbs2 != null && cat.defaultProbs2.length != cat.classes.length) throw new IllegalStateException( "defaultProbs2 has " + cat.defaultProbs2.length + " entries for " + cat.classes.length + " classes" );
				for (Class<?> k : cat.classes) if (k == null) throw new IllegalStateException( "a class in the table is null" );
			} );
			float sum = 0;
			if (cat.probs != null) for (float f : cat.probs) sum += f;
			if (cat.defaultProbs != null) for (float f : cat.defaultProbs) sum += f;
			//a table whose chances are all zero is only a list (Re-ARranged's alchemy weapons), nothing draws from it
			if (sum <= 0) continue;
			step( w, "random", () -> {
				for (int k = 0; k < 300; k++) {
					current = w + " random " + k;
					Item i = Generator.random( cat );
					if (i == null) continue;
					i.name(); i.info(); roundTrip( i );
				}
			} );
			step( w, "defaults", () -> {
				for (int k = 0; k < 100; k++) {
					Item i = Generator.randomUsingDefaults( cat );
					if (i != null) { i.name(); roundTrip( i ); }
				}
			} );
		}
		for (int d = 1; d <= 26; d += 5) {
			final int depth = d;
			step( "Generator", "random at depth " + d, () -> {
				Dungeon.depth = depth;
				for (int k = 0; k < 400; k++) { Item i = Generator.random(); if (i != null) { i.name(); roundTrip( i ); } }
				for (int t = 0; t < 6; t++) { Generator.randomWeapon( t ); Generator.randomMissile( t ); Generator.randomArmor( t ); }
				Dungeon.depth = 7;
			} );
		}
		step( "Generator", "reset", () -> { Generator.fullReset(); Generator.generalReset(); } );
	}

	/** Every monster with its own steal, robbing every item, saved with it and dropping it when it dies. */
	static void thieves() {
		for (Class<? extends Mob> mc : MOBS) {
			Method st = null;
			for (Class<?> k = mc; k != null && st == null; k = k.getSuperclass()) {
				try { st = k.getDeclaredMethod( "steal", Hero.class ); } catch (NoSuchMethodException ignored) { }
			}
			if (st == null) continue;
			st.setAccessible( true );
			final Method steal = st;
			int n = 0;
			for (Class<? extends Item> c : ALL) {
				if (++n % 200 == 0) freshLevel();
				step( mc.getSimpleName(), "steals " + c.getSimpleName(), () -> {
					Hero h = freshHero();
					Item i = make( c );
					if (i == null || !i.collect( h.belongings.backpack )) return;
					Mob m = Reflection.newInstance( mc );
					if (m == null || place( m ) == null) return;
					try { steal.invoke( m, h ); } catch (InvocationTargetException e) { throw e.getCause(); }
					Bundle b = new Bundle();
					b.put( "mob", m );
					Bundle back = Bundle.read( new java.io.ByteArrayInputStream( b.toString().getBytes( java.nio.charset.StandardCharsets.UTF_8 ) ) );
					back.get( "mob" );
					m.description();
					m.die( null );
				} );
			}
		}
	}

	static final Method ACT;
	static {
		try { ACT = Actor.class.getDeclaredMethod( "act" ); ACT.setAccessible( true ); } catch (Exception e) { throw new RuntimeException( e ); }
	}

	static Bundle trip( Bundle b ) throws java.io.IOException {
		return Bundle.read( new java.io.ByteArrayInputStream( b.toString().getBytes( java.nio.charset.StandardCharsets.UTF_8 ) ) );
	}

	//every buff on the hero and on a rat, ticked, shown, saved inside its owner, loaded and removed
	static void buffs() {
		System.out.println( "buffs: " + BUFFS.size() );
		int n = 0;
		for (Class<? extends Buff> c : BUFFS) {
			if (++n % 100 == 0) freshLevel();
			for (String who : new String[]{ "hero", "rat" }) {
				step( c.getSimpleName(), "on " + who, () -> {
					Hero h = freshHero();
					Char ch = h;
					if (who.equals( "rat" )) { ch = place( new Rat() ); if (ch == null) return; }
					Buff b = Buff.affect( ch, c );
					if (b == null) return;
					b.icon(); b.name(); b.desc(); b.iconFadePercent(); b.iconTextDisplay(); b.fx( true );
					for (int k = 0; k < 3 && b.target != null; k++) {
						current = c.getSimpleName() + " on " + who + " act " + k;
						since = System.currentTimeMillis();
						try { ACT.invoke( b ); } catch (InvocationTargetException e) { throw e.getCause(); }
					}
					Bundle bb = new Bundle();
					bb.put( "ch", ch );
					trip( bb ).get( "ch" );
					if (b.target != null) b.detach();
				} );
			}
		}
	}

	//every trap, plant and blob, set off on the hero, on a rat and on a pile of items, then a few turns and a level save
	@SuppressWarnings("unchecked")
	static void floor() {
		System.out.println( "floor things: " + FLOOR.size() );
		int n = 0;
		for (Class<?> c : FLOOR) {
			if (++n % 25 == 0) freshLevel();
			for (String on : new String[]{ "hero", "rat", "heap" }) {
				step( c.getSimpleName(), "on " + on, () -> {
					Hero h = freshHero();
					if (Dungeon.level.heroFOV == null || Dungeon.level.heroFOV.length != Dungeon.level.length())
						Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
					java.util.Arrays.fill( Dungeon.level.heroFOV, true );
					Dungeon.level.blobs.clear();
					int cell = h.pos;
					Char ch = h;
					if (on.equals( "rat" )) { Rat rt = place( new Rat() ); if (rt == null) return; cell = rt.pos; ch = rt; }
					if (on.equals( "heap" )) {
						cell = freeCell( h.pos ); if (cell < 0) return; ch = null;
						for (Generator.Category gc : new Generator.Category[]{ Generator.Category.SCROLL, Generator.Category.POTION,
								Generator.Category.SEED, Generator.Category.WEAPON, Generator.Category.ARMOR, Generator.Category.FOOD, Generator.Category.MISSILE }) {
							Item it = Generator.random( gc );
							if (it != null) Dungeon.level.drop( it, cell );
						}
					}
					Object o = Reflection.newInstance( c );
					if (o == null) return;
					if (o instanceof com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap) {
						com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap t = (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap) o;
						t.set( cell );
						t.activate();
					} else if (o instanceof com.shatteredpixel.shatteredpixeldungeon.plants.Plant) {
						com.shatteredpixel.shatteredpixeldungeon.plants.Plant pl = (com.shatteredpixel.shatteredpixeldungeon.plants.Plant) o;
						pl.pos = cell;
						pl.activate( ch );
					} else {
						com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed( cell, 60, (Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob>) c );
					}
					for (int k = 0; k < 5; k++) {
						current = c.getSimpleName() + " on " + on + " turn " + k;
						since = System.currentTimeMillis();
						for (com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob bl : new ArrayList<>( Dungeon.level.blobs.values() )) {
							try { ACT.invoke( bl ); } catch (InvocationTargetException e) { throw e.getCause(); }
						}
						for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
							if (m.isAlive() && Actor.all().contains( m )) {
								try { ACT.invoke( m ); } catch (InvocationTargetException e) { throw e.getCause(); }
							}
						}
					}
					Bundle bb = new Bundle();
					bb.put( "level", Dungeon.level );
					bb.put( "hero", h );
					trip( bb ).get( "hero" );
				} );
			}
		}
	}

	static final Method ON_THROW;
	static {
		try { ON_THROW = Item.class.getDeclaredMethod( "onThrow", int.class ); ON_THROW.setAccessible( true ); } catch (Exception e) { throw new RuntimeException( e ); }
	}

	//every item lands on a rat and on empty floor the way a throw ends (the flight itself needs the window), then turns and a save
	static void throwsPhase() {
		int n = 0;
		for (Class<? extends Item> c : ALL) {
			if (++n % 40 == 0) freshLevel();
			for (String at : new String[]{ "rat", "floor" }) {
				Random.pushGenerator( c.getName().hashCode() );
				try {
					step( c.getSimpleName(), "lands on " + at, () -> {
						Hero h = freshHero();
						if (Dungeon.level.heroFOV == null || Dungeon.level.heroFOV.length != Dungeon.level.length())
							Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
						java.util.Arrays.fill( Dungeon.level.heroFOV, true );
						Dungeon.level.blobs.clear();
						Item i = make( c );
						if (i == null || !i.collect( h.belongings.backpack )) return;
						int cell;
						if (at.equals( "rat" )) {
							Rat rt = place( new Rat() );
							if (rt == null) return;
							rt.HP = rt.HT = 1000;
							cell = rt.pos;
						} else {
							cell = freeCell( h.pos );
							if (cell < 0) return;
						}
						Item t = i.detach( h.belongings.backpack );
						if (t == null) return;
						try { ON_THROW.invoke( t, cell ); } catch (InvocationTargetException e) { throw e.getCause(); }
						for (int k = 0; k < 3; k++) {
							for (com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob bl : new ArrayList<>( Dungeon.level.blobs.values() )) {
								try { ACT.invoke( bl ); } catch (InvocationTargetException e) { throw e.getCause(); }
							}
						}
						Bundle bb = new Bundle();
						bb.put( "level", Dungeon.level );
						bb.put( "hero", h );
						trip( bb ).get( "hero" );
					} );
				} finally {
					Random.popGenerator();
				}
			}
		}
	}

	static final List<Class<?>> ABILITIES = new ArrayList<>();

	//every wand zapped at a rat and at empty floor, every wand's battlemage hit, every targeted spell and every armor ability, then turns and a save (2026-11-24)
	static void zaps() {
		for (Class<? extends Item> c : ALL) {
			boolean wand = com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand.class.isAssignableFrom( c );
			boolean spell = com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell.class.isAssignableFrom( c );
			if (!wand && !spell) continue;
			String[] ways = wand ? new String[]{ "zap rat", "zap floor", "staff hit" } : new String[]{ "cast rat", "cast floor" };
			for (String way : ways) zapStep( c.getSimpleName(), way, () -> make( c ) );
		}
		for (Class<?> c : ABILITIES) {
			for (String way : new String[]{ "ability rat", "ability floor" }) zapStep( c.getSimpleName(), way, () -> Reflection.newInstance( c ) );
		}
	}

	interface Maker { Object make() throws Throwable; }
	static int zapCount = 0;

	static void zapStep( String who, String way, Maker mk ) {
		if (++zapCount % 30 == 0) freshLevel();
		Random.pushGenerator( (who + way).hashCode() );
		try {
			step( who, way, () -> {
				Hero h = freshHero();
				if (Dungeon.level.heroFOV == null || Dungeon.level.heroFOV.length != Dungeon.level.length())
					Dungeon.level.heroFOV = new boolean[Dungeon.level.length()];
				java.util.Arrays.fill( Dungeon.level.heroFOV, true );
				Dungeon.level.blobs.clear();
				Object o = mk.make();
				if (o == null) return;
				Rat rt = null;
				int cell;
				if (way.endsWith( "rat" ) || way.equals( "staff hit" )) {
					rt = place( new Rat() );
					if (rt == null) return;
					rt.HP = rt.HT = 1000;
					cell = rt.pos;
				} else {
					cell = freeCell( h.pos );
					if (cell < 0) return;
				}
				if (o instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) {
					com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand w = (com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) o;
					w.upgrade( 3 );
					if (!w.collect( h.belongings.backpack )) return;
					if (way.equals( "staff hit" )) {
						com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff st = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff( w );
						w.onHit( st, h, rt, 10 );
					} else {
						com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica bolt = new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica( h.pos, cell, w.collisionProperties( cell ) );
						//cone wands work out their cells in fx, so it runs first, the drawing it then does fails headless
						try { w.fx( bolt, () -> {} ); } catch (Throwable ignored) { }
						w.onZap( bolt );
					}
				} else if (o instanceof com.shatteredpixel.shatteredpixeldungeon.items.spells.TargetedSpell) {
					Item s = (Item) o;
					if (!s.collect( h.belongings.backpack )) return;
					call( s, "affectTarget", new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.class, Hero.class },
							new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica( h.pos, cell, com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE ), h );
				} else {
					com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility ab = (com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility) o;
					com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor ca = new com.shatteredpixel.shatteredpixeldungeon.items.armor.WarriorArmor();
					ca.charge = 100;
					h.belongings.armor = ca;
					h.armorAbility = ab;
					call( ab, "activate", new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor.class, Hero.class, Integer.class }, ca, h, cell );
				}
				for (int k = 0; k < 3; k++) {
					current = who + " " + way + " turn " + k;
					since = System.currentTimeMillis();
					for (com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob bl : new ArrayList<>( Dungeon.level.blobs.values() )) {
						try { ACT.invoke( bl ); } catch (InvocationTargetException e) { throw e.getCause(); }
					}
					for (Mob m : new ArrayList<>( Dungeon.level.mobs )) {
						if (m.isAlive() && Actor.all().contains( m )) {
							try { ACT.invoke( m ); } catch (InvocationTargetException e) { throw e.getCause(); }
						}
					}
				}
				Bundle bb = new Bundle();
				bb.put( "level", Dungeon.level );
				bb.put( "hero", h );
				trip( bb ).get( "hero" );
			} );
		} finally {
			Random.popGenerator();
		}
	}

	static void loot() {
		for (Class<? extends Mob> c : MOBS) {
			String w = c.getSimpleName();
			step( w, "loot", () -> {
				freshHero();
				Mob m = Reflection.newInstance( c );
				if (m == null) return;
				m = place( m );
				if (m == null) return;
				for (int k = 0; k < 15; k++) {
					current = w + " loot " + k;
					Item i = m.createLoot();
					if (i != null) { i.name(); roundTrip( i ); }
				}
			} );
		}
	}
}
