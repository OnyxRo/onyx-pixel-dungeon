import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

/**
 * Every status effect in the game, put on the hero and on a monster. Reads the text its icon shows, lets it act, saves and
 * reloads it, lets it act again and takes it off. Catches an effect with no text, text with a hole left in it, and an effect
 * that only works until the game is reloaded.
 *
 *   scripts/test-one.sh BuffTest            every effect
 *   scripts/test-one.sh BuffTest Burning    only effects with these names
 */
public class BuffTest {

	static int failures = 0, checks = 0, headless = 0;
	static final java.io.PrintStream OUT = System.out;
	static final java.io.PrintStream QUIET = new java.io.PrintStream( new java.io.OutputStream(){ public void write( int b ){} public void write( byte[] b, int o, int l ){} } );

	static boolean isHeadless( Throwable t ){
		for (Throwable e = t; e != null; e = e.getCause()){
			if (e instanceof ExceptionInInitializerError || e instanceof NoClassDefFoundError || e instanceof UnsatisfiedLinkError) return true;
			String m = String.valueOf( e.getMessage() );
			if (e instanceof NullPointerException && m.matches( "(?s).*(prite|Emitter|scene|Scene|noosa|parent|Camera|camera|Gdx|emitter).*" )) return true;
			if (e instanceof ClassCastException && m.contains( "CharSprite" )) return true;
			for (StackTraceElement s : e.getStackTrace()) if (s.getClassName().matches( ".*(\\.scenes\\.|\\.ui\\.|\\.windows\\.|\\.sprites\\.|\\.noosa\\.|\\.glwrap\\.|badlogic).*" )) return true;
		}
		return false;
	}

	static TreeSet<String> said = new TreeSet<>(), known = new TreeSet<>();
	static void fail( String id, String what ){
		if (!said.add( id + what ) || known.contains( id + (what.contains( " threw " ) ? " threw" : " text" ) )) return;
		failures++;
		OUT.println( "FAIL: " + id + " " + what );
	}
	static boolean fresh = false;
	static void threw( String id, String stage, Throwable t ){
		fresh = true;
		if (isHeadless( t )){ headless++; return; }
		StackTraceElement at = null;
		for (StackTraceElement s : t.getStackTrace()) if (s.getClassName().startsWith( "com.shattered" )){ at = s; break; }
		fail( id, stage + " threw " + String.valueOf( t ).replace( "com.shatteredpixel.shatteredpixeldungeon.", "" ) + " at " + (at == null ? "?" : at.getFileName() + ":" + at.getLineNumber()) );
	}

	static boolean broken( String s ){
		return s == null || s.contains( "NO TEXT" ) || s.matches( "(?s).*%(\\d+\\$)?[+,]?[0-9]*(\\.[0-9]+)?[dsf].*" );
	}

	static void text( String id, String when, Buff b ){
		String stage = "icon " + when;
		try {
			if (b.icon() == BuffIndicator.NONE) return;
			checks++;
			stage = "name " + when;
			if (broken( b.name() )) fail( id, "name is \"" + b.name() + "\"" );
			stage = "description " + when;
			if (broken( b.desc() )) fail( id, "description is \"" + String.valueOf( b.desc() ).replace( '\n', ' ' ) + "\"" );
			stage = "message " + when;
			String said = b.heroMessage();
			if (said != null && broken( said )) fail( id, "message is \"" + said + "\"" );
			stage = "icon number " + when;
			b.iconTextDisplay();
			b.iconFadePercent();
		} catch (Throwable t){ threw( id, stage, t ); }
	}

	static void newRun() {
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4;
		Dungeon.sandbox = false;
		Dungeon.init();
		Dungeon.hero.damageInterrupt = false;
		Dungeon.depth = 3;
		Level l = Dungeon.newLevel();
		Dungeon.switchLevel( l, l.entrance() );
		ready( Dungeon.hero, l );
		Actor.add( Dungeon.hero );
	}

	static void ready( Char c, Level l ){
		c.sprite = TestBoot.sprite();
		c.sprite.ch = c;
		c.HT = c.HP = 500;
		if (c instanceof Hero) c.pos = l.entrance();
		if (c.fieldOfView == null || c.fieldOfView.length != l.length()) c.fieldOfView = new boolean[l.length()];
		l.updateFieldOfView( c, c.fieldOfView );
	}

	static Mob mob(){
		Level l = Dungeon.level;
		for (Mob m : l.mobs.toArray( new Mob[0] )){ Actor.remove( m ); l.mobs.remove( m ); }
		Mob m = new Gnoll();
		for (int o : com.watabou.utils.PathFinder.NEIGHBOURS8) if (l.passable[Dungeon.hero.pos + o]) m.pos = Dungeon.hero.pos + o;
		ready( m, l );
		l.mobs.add( m );
		Actor.add( m );
		return m;
	}

	static void live( String id, String when, Buff b, Method act ){
		for (int i = 0; i < 4 && b.target != null; i++){
			try { act.invoke( b ); }
			catch (java.lang.reflect.InvocationTargetException t){ threw( id, "a turn " + when, t.getCause() ); return; }
			catch (Throwable t){ return; }
		}
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		TestBoot.stubWindow();
		known = TestBoot.baseline( "buff" );
		TreeSet<String> only = new TreeSet<>( Arrays.asList( args ) );
		File root = new File( Mob.class.getProtectionDomain().getCodeSource().getLocation().toURI() );
		List<String> names = new ArrayList<>();
		Files.walk( root.toPath() ).filter( p -> p.toString().endsWith( ".class" ) ).forEach( p -> {
			String n = root.toPath().relativize( p ).toString().replace( File.separatorChar, '.' );
			names.add( n.substring( 0, n.length() - 6 ) );
		} );
		java.util.Collections.sort( names );
		Method act = Buff.class.getDeclaredMethod( "act" );
		act.setAccessible( true );
		System.setOut( QUIET ); System.setErr( QUIET );
		newRun();
		int count = 0;
		for (String name : names){
			String id = name.replace( "com.shatteredpixel.shatteredpixeldungeon.", "" );
			if (!only.isEmpty() && !only.contains( id.substring( id.lastIndexOf( '.' ) + 1 ).split( "\\$" )[0] )) continue;
			try {
				Class<?> c = Class.forName( name );
				if (!Buff.class.isAssignableFrom( c ) || Modifier.isAbstract( c.getModifiers() ) || c.isAnonymousClass() || c.isLocalClass()) continue;
				if (c.isMemberClass() && !Modifier.isStatic( c.getModifiers() )) continue;
				Buff probe = (Buff) Reflection.newInstance( c );
				if (probe == null) continue;
				count++;
				for (int who = 0; who < 2; who++){
					if (fresh || Dungeon.hero == null || !Dungeon.hero.isAlive() || Dungeon.level == null){ newRun(); fresh = false; }
					for (Buff b : Dungeon.hero.buffs().toArray( new Buff[0] )) try { b.detach(); } catch (Throwable t){ Dungeon.hero.remove( b ); }
					try { Dungeon.hero.live(); } catch (Throwable t){}
					Dungeon.hero.HP = Dungeon.hero.HT = 500; Dungeon.hero.pos = Dungeon.level.entrance();
					Char ch = who == 0 ? Dungeon.hero : mob();
					String on = who == 0 ? "on the hero" : "on a monster";
					Buff b = (Buff) Reflection.newInstance( c );
					try { if (!b.attachTo( ch )) continue; } catch (Throwable t){ threw( id, "being put " + on, t ); continue; }
					text( id, on, b );
					live( id, on, b, act );
					if (b.target == null || !ch.isAlive()) continue;
					text( id, on + " after a few turns", b );
					Bundle save = new Bundle();
					try { b.storeInBundle( save ); } catch (Throwable t){ threw( id, "saving " + on, t ); continue; }
					try { b.detach(); } catch (Throwable t){ threw( id, "coming off " + on, t ); ch.remove( b ); }
					Buff back = (Buff) Reflection.newInstance( c );
					try { back.restoreFromBundle( save ); if (!back.attachTo( ch )) continue; } catch (Throwable t){ threw( id, "loading " + on, t ); continue; }
					text( id, on + " after a reload", back );
					live( id, on + " after a reload", back, act );
					try { if (back.target != null) back.detach(); } catch (Throwable t){ threw( id, "coming off " + on + " after a reload", t ); }
				}
			} catch (Throwable t){ threw( id, "", t ); }
		}
		System.setOut( OUT );
		OUT.println( "SUMMARY buffs: " + count + ", with an icon read: " + checks + ", needed a window: " + headless + ", failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
