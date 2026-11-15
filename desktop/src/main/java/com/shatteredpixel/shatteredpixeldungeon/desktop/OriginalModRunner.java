/*
 * Onyx's Pixel Dungeon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3FileHandle;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences;
import com.badlogic.gdx.controllers.ControllerListener;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Clipboard;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.ObjectMap;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.glscripts.Script;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.input.InputHandler;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Plays an original mod inside this game's own window. The mod's game classes are loaded from
 * its jar in their own class loader, while libGDX and LWJGL stay shared, so the mod draws into
 * the same window and GL context. While it runs Gdx.app and Gdx.files are swapped for versions
 * that read the mod's pictures and sounds from its jar and keep its saves and settings in its
 * own folder. When the mod quits (its exit button calls Gdx.app.exit) this game comes back.
 */
public class OriginalModRunner {

	/** Sits between libGDX and whichever game is showing. */
	public static class Switch implements ApplicationListener {
		final ApplicationListener main;
		ApplicationListener current;
		Session session;

		public Switch( ApplicationListener main ){
			this.main = main;
			this.current = main;
		}

		@Override public void create() { main.create(); }

		@Override
		public void resize( int width, int height ) {
			if (session == null) { main.resize( width, height ); return; }
			try { current.resize( width, height ); } catch (Throwable t) { session.fail( t ); }
		}

		@Override
		public void render() {
			if (TEST != null) test();
			if (session == null) { main.render(); return; }
			Session s = session;
			try {
				s.catchEscape();
				current.render();
			} catch (Throwable t) {
				s.fail( t );
			}
			if (s.exitRequested) back( s.error );
		}

		@Override
		public void pause() {
			if (session == null) { main.pause(); return; }
			try { current.pause(); } catch (Throwable t) { session.fail( t ); }
		}

		@Override
		public void resume() {
			if (session == null) { main.resume(); return; }
			try { current.resume(); } catch (Throwable t) { session.fail( t ); }
		}

		@Override
		public void dispose() {
			if (session != null) back( null );
			main.dispose();
		}

		void back( Throwable error ){
			Session s = session;
			session = null;
			current = main;
			s.close();
			restoreMain();
			if (s.onDone != null) s.onDone.done( error );
		}
	}

	public interface Done { void done( Throwable error ); }

	/**
	 * -Donyx.original.test=jar1;jar2;... (with -Donyx.hidden=true) plays each mod in a hidden
	 * window for a few seconds, prints "[ORIG] name scene" lines, then quits.
	 */
	static final String TEST = System.getProperty( "onyx.original.test" );
	static int testFrame, testIndex;

	static void test(){
		String[] jars = TEST.split( ";" );
		testFrame++;
		if (testFrame < 120) return;
		int step = (testFrame - 120) % 600;
		if (testIndex >= jars.length) {
			if (step == 0) { System.out.println( "[ORIG] done" ); System.exit( 0 ); }
			return;
		}
		File jar = new File( jars[testIndex] );
		if (step == 0) {
			try {
				play( jar, new File( jar.getParentFile(), "home-" + jar.getName() ), e ->
						System.out.println( "[ORIG] " + jar.getName() + " back" + (e == null ? "" : " after crash " + e) ) );
				System.out.println( "[ORIG] " + jar.getName() + " started" );
			} catch (Throwable t) {
				System.out.println( "[ORIG] " + jar.getName() + " cannot share window: " + t );
				testIndex++;
				testFrame = 119;
			}
		} else if (step == 300 && sw.session != null && System.getProperty( "onyx.original.probe" ) != null) {
			//loads a class of the mod on a background thread, the way its level loading thread does
			final ClassLoader l = sw.session.loader;
			Thread t = new Thread( () -> {
				try {
					//saves name their classes, the mod must get its own class back, not this game's
					Class<?> c = (Class<?>) l.loadClass( "com.watabou.utils.Reflection" )
							.getMethod( "forName", String.class ).invoke( null, System.getProperty( "onyx.original.probe" ) );
					System.out.println( "[ORIG] probe " + (c != null && c.getClassLoader() == l ? "ok, the mod's own class" : "WRONG, got " + (c == null ? "null" : c.getClassLoader())) );
				} catch (Throwable e) {
					System.out.println( "[ORIG] probe failed " + e );
					e.printStackTrace( System.out );
				}
			} );
			t.start();
		} else if (step == 470 && sw.session != null && System.getProperty( "onyx.original.shots" ) != null) {
			try {
				com.badlogic.gdx.graphics.Pixmap pm = com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixmap(
						0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight() );
				com.badlogic.gdx.graphics.PixmapIO.writePNG( new FileHandle( new File( System.getProperty( "onyx.original.shots" ), jar.getName() + ".png" ) ), pm, 0, true );
				pm.dispose();
			} catch (Throwable t) { System.out.println( "[ORIG] shot failed " + t ); }
		} else if (step == 480 && sw.session != null) {
			Object scene = null;
			try {
				Class<?> g = sw.session.loader.loadClass( "com.watabou.noosa.Game" );
				scene = g.getMethod( "scene" ).invoke( null );
			} catch (Throwable t) { scene = "?" + t; }
			System.out.println( "[ORIG] " + jar.getName() + " scene " + (scene == null ? "null" : scene.getClass().getSimpleName()) );
			boolean esc = sw.session.catcher != null && sw.session.catcher.keyDown( Input.Keys.ESCAPE );
			System.out.println( "[ORIG] " + jar.getName() + " esc " + esc );
			sw.session.exitRequested = true;
		} else if (step == 540) {
			System.out.println( "[ORIG] " + jar.getName() + " ours " + Game.scene().getClass().getSimpleName() );
			//after coming back, this game must still read its own pictures
			Thread t = new Thread( () -> {
				com.badlogic.gdx.graphics.Pixmap pm = TextureCache.getBitmap( "sprites/prefix_icons.png" );
				System.out.println( "[ORIG] ours picture " + (pm == null ? "FAILED" : "ok") + " files " + Gdx.files.getClass().getSimpleName() );
			} );
			t.start();
			testIndex++;
		}
	}

	static Switch sw;

	/** A crash on another thread while a mod plays ends the mod, returns true if it did. */
	public static boolean crashed( Throwable t ){
		Switch s = sw;
		if (s == null || s.session == null) return false;
		s.session.fail( t );
		return true;
	}

	public static boolean active(){
		return sw != null && sw.session != null;
	}

	/** Called on the game thread. Throws if the mod cannot share this window, then the caller opens it in its own. */
	public static void play( File jarFile, File home, Done onDone ) throws Exception {
		if (sw == null) throw new IllegalStateException( "no switch" );
		if (sw.session != null) throw new IllegalStateException( "a mod is already running" );
		Session s = new Session( jarFile, home, onDone );
		try {
			s.start();
		} catch (Throwable t) {
			s.close();
			restoreMain();
			if (t instanceof Exception) throw (Exception) t;
			throw new Exception( t );
		}
	}

	private static void restoreMain(){
		Gdx.input.setInputProcessor( null );
		//the mod used the same GL context, so every cached binding on this side is stale
		Script.reset();
		Texture.clear();
		Blending.useDefault();
		TextureCache.reload();
		Vertexbuffer.reload();
		Game.inputHandler = new InputHandler( Gdx.input );
		Game.instance.resize( Gdx.graphics.getWidth(), Gdx.graphics.getHeight() );
		ShatteredPixelDungeon.updateSystemUI();
		Game.instance.resume();
		Music.INSTANCE.resume();
	}

	static class Session {
		final File jarFile, home;
		final Done onDone;
		JarFile jar;
		ModLoader loader;
		Application realApp, modApp;
		Files realFiles;
		ApplicationListener game;
		HashSet<ControllerListener> oldControllers = new HashSet<>();
		volatile boolean exitRequested;
		Throwable error;

		Session( File jarFile, File home, Done onDone ){
			this.jarFile = jarFile;
			this.home = home;
			this.onDone = onDone;
		}

		void start() throws Exception {
			jar = new JarFile( jarFile );
			//mods from before Shattered moved to LWJGL3 need their own older engine
			if (jar.getEntry( "com/badlogic/gdx/backends/lwjgl3/Lwjgl3Application.class" ) == null) {
				throw new Exception( "built for an older engine" );
			}
			Attributes mf = jar.getManifest() == null ? new Attributes() : jar.getManifest().getMainAttributes();
			String main = mf.getValue( "Main-Class" );
			if (main == null) throw new Exception( "no Main-Class" );

			loader = new ModLoader( jarFile, OriginalModRunner.class.getClassLoader() );
			Class<?> gameBase = loader.loadClass( "com.watabou.noosa.Game" );
			Class<?> platformBase = loader.loadClass( "com.watabou.utils.PlatformSupport" );

			Class<?> gameClass = null, platformClass = null;
			for (String name : classRefs( main )) {
				Class<?> c;
				try { c = Class.forName( name, false, loader ); } catch (Throwable t) { continue; }
				if (gameClass == null && gameBase.isAssignableFrom( c ) && c != gameBase) gameClass = c;
				if (platformClass == null && platformBase.isAssignableFrom( c ) && !c.isInterface()) platformClass = c;
			}
			if (platformClass == null) {
				for (Enumeration<JarEntry> e = jar.entries(); e.hasMoreElements() && platformClass == null; ) {
					String n = e.nextElement().getName();
					if (n.endsWith( "DesktopPlatformSupport.class" )) {
						platformClass = Class.forName( n.substring( 0, n.length() - 6 ).replace( '/', '.' ), false, loader );
					}
				}
			}
			if (gameClass == null) throw new Exception( "no game class found in " + main );

			//where the mod keeps saves, the same place its own launcher would use under home
			String title = mf.getValue( "Specification-Title" );
			String vendor = mf.getValue( "Implementation-Title" );
			String base = "";
			if (title != null && vendor != null && vendor.split( "\\." ).length > 1) {
				base = "AppData/Roaming/." + vendor.split( "\\." )[1] + "/" + title + "/";
			}
			home.mkdirs();

			//pause this game and hand the window over
			Music.INSTANCE.pause();
			Game.instance.pause();
			realApp = Gdx.app;
			realFiles = Gdx.files;
			for (ControllerListener l : Controllers.getListeners()) oldControllers.add( l );
			modApp = new ModApp( this, base );
			Gdx.app = modApp;
			Gdx.files = new ModFiles( this );
			//controllers are kept per Gdx.app, the mod shares this game's instead of starting a second one
			ObjectMap<Application, Object> managers = controllerManagers();
			if (managers != null && managers.get( realApp ) != null) managers.put( modApp, managers.get( realApp ) );

			setStatic( gameBase, "version", mf.getValue( "Specification-Version" ) );
			String code = mf.getValue( "Implementation-Version" );
			if (code != null) {
				try { setStatic( gameBase, "versionCode", Integer.parseInt( code.trim() ) ); } catch (NumberFormatException ignored) { }
			}

			String prefsName = "settings.xml";
			try {
				Field f = Class.forName( "com.shatteredpixel.shatteredpixeldungeon.SPDSettings", true, loader ).getField( "DEFAULT_PREFS_FILE" );
				prefsName = (String) f.get( null );
			} catch (Throwable ignored) { }
			Preferences prefs = new Lwjgl3Preferences( new Lwjgl3FileHandle( new File( home, base + prefsName ), Files.FileType.Absolute ) );
			//start in the same window mode this game is in, instead of the mod's own default size
			prefs.putBoolean( "fullscreen", SPDSettings.fullscreen() );
			prefs.putInteger( "window_width", Gdx.graphics.getWidth() );
			prefs.putInteger( "window_height", Gdx.graphics.getHeight() );
			prefs.flush();
			try {
				Class<?> gs = loader.loadClass( "com.watabou.utils.GameSettings" );
				gs.getMethod( "set", Preferences.class ).invoke( null, prefs );
			} catch (NoSuchMethodException | ClassNotFoundException ignored) { }
			try {
				Class<?> fu = loader.loadClass( "com.watabou.utils.FileUtils" );
				fu.getMethod( "setDefaultFileProperties", Files.FileType.class, String.class ).invoke( null, Files.FileType.External, base );
			} catch (NoSuchMethodException | ClassNotFoundException ignored) { }

			Object platform = null;
			if (platformClass != null) {
				Constructor<?> pc = platformClass.getDeclaredConstructor();
				pc.setAccessible( true );
				platform = pc.newInstance();
			}
			Object g = null;
			for (Constructor<?> c : gameClass.getConstructors()) {
				Class<?>[] p = c.getParameterTypes();
				if (p.length == 1 && platform != null && p[0].isInstance( platform )) { g = c.newInstance( platform ); break; }
			}
			if (g == null) g = gameClass.getConstructor().newInstance();
			game = (ApplicationListener) g;

			sw.session = this;
			sw.current = game;
			game.create();
			game.resize( Gdx.graphics.getWidth(), Gdx.graphics.getHeight() );
		}

		InputProcessor catcher;
		Method sceneMethod;

		/** Esc on the mod's title screen comes back here, older mods have no quit button. */
		void catchEscape(){
			InputProcessor ip = Gdx.input.getInputProcessor();
			if (ip == catcher || ip == null) return;
			catcher = new InputMultiplexer( new InputAdapter(){
				@Override
				public boolean keyDown( int keycode ) {
					if (keycode != Input.Keys.ESCAPE && keycode != Input.Keys.BACK) return false;
					try {
						if (sceneMethod == null) sceneMethod = loader.loadClass( "com.watabou.noosa.Game" ).getMethod( "scene" );
						Object scene = sceneMethod.invoke( null );
						if (scene != null && scene.getClass().getSimpleName().equals( "TitleScene" )) {
							exitRequested = true;
							return true;
						}
					} catch (Throwable ignored) { }
					return false;
				}
			}, ip );
			Gdx.input.setInputProcessor( catcher );
		}

		void fail( Throwable t ){
			if (error == null) error = t;
			Gdx.app.error( "OriginalMod", "mod crashed in this window", t );
			exitRequested = true;
		}

		void close(){
			if (game != null) {
				try { game.pause(); } catch (Throwable ignored) { }
				try { game.dispose(); } catch (Throwable ignored) { }
			}
			try {
				Array<ControllerListener> now = new Array<>( Controllers.getListeners() );
				for (ControllerListener l : now) if (!oldControllers.contains( l )) Controllers.removeListener( l );
			} catch (Throwable ignored) { }
			ObjectMap<Application, Object> managers = controllerManagers();
			if (managers != null && modApp != null) managers.remove( modApp );
			if (realApp != null) Gdx.app = realApp;
			if (realFiles != null) Gdx.files = realFiles;
			try { if (loader != null) loader.close(); } catch (IOException ignored) { }
			try { if (jar != null) jar.close(); } catch (IOException ignored) { }
		}

		/** Class names the launcher refers to, read straight from its class file. */
		ArrayList<String> classRefs( String mainClass ) throws IOException {
			ArrayList<String> out = new ArrayList<>();
			JarEntry e = jar.getJarEntry( mainClass.replace( '.', '/' ) + ".class" );
			if (e == null) return out;
			try (DataInputStream in = new DataInputStream( jar.getInputStream( e ) )) {
				in.readInt(); in.readUnsignedShort(); in.readUnsignedShort();
				int count = in.readUnsignedShort();
				String[] utf = new String[count];
				ArrayList<Integer> classIdx = new ArrayList<>();
				for (int i = 1; i < count; i++) {
					int tag = in.readUnsignedByte();
					switch (tag) {
						case 1: utf[i] = in.readUTF(); break;
						case 7: classIdx.add( in.readUnsignedShort() ); break;
						case 8: case 16: case 19: case 20: in.readUnsignedShort(); break;
						case 15: in.readUnsignedByte(); in.readUnsignedShort(); break;
						case 3: case 4: case 9: case 10: case 11: case 12: case 17: case 18: in.readInt(); break;
						case 5: case 6: in.readLong(); i++; break;
						default: return out;
					}
				}
				for (int idx : classIdx) if (utf[idx] != null && !utf[idx].startsWith( "[" )) out.add( utf[idx].replace( '/', '.' ) );
			}
			return out;
		}
	}

	@SuppressWarnings("unchecked")
	private static ObjectMap<Application, Object> controllerManagers(){
		try {
			Field f = Controllers.class.getDeclaredField( "managers" );
			f.setAccessible( true );
			return (ObjectMap<Application, Object>) f.get( null );
		} catch (Throwable t) {
			return null;
		}
	}

	private static void setStatic( Class<?> c, String name, Object value ){
		if (value == null) return;
		try {
			Field f = c.getField( name );
			f.set( null, value );
		} catch (Throwable ignored) { }
	}

	/** The mod's own classes come from its jar, the engine (libGDX, LWJGL) is shared with this game. */
	static class ModLoader extends URLClassLoader {
		private static final String[] SHARED = { "java.", "javax.", "jdk.", "sun.", "com.sun.",
				"com.badlogic.", "org.lwjgl.", "com.studiohartman.", "uk.co.electronstudio." };
		//libGDX's reflection finds classes by name with its own class loader, a shared copy would hand
		//the mod this game's classes when it loads a save (crash 7ea5042b), so each mod gets its own copy
		private static final String[] OWN = { "com.badlogic.gdx.utils.reflect." };

		ModLoader( File jar, ClassLoader parent ) throws IOException {
			super( new URL[]{ jar.toURI().toURL() }, parent );
		}

		@Override
		protected Class<?> loadClass( String name, boolean resolve ) throws ClassNotFoundException {
			synchronized (getClassLoadingLock( name )) {
				boolean own = false;
				for (String s : OWN) if (name.startsWith( s )) own = true;
				if (!own) for (String s : SHARED) if (name.startsWith( s )) return super.loadClass( name, resolve );
				Class<?> c = findLoadedClass( name );
				if (c == null) {
					try {
						c = findClass( name );
					} catch (ClassNotFoundException e) {
						//a game class the mod does not have must not be borrowed from this game
						if (name.startsWith( "com.shatteredpixel." ) || name.startsWith( "com.watabou." )) throw e;
						return super.loadClass( name, resolve );
					}
				}
				if (resolve) resolveClass( c );
				return c;
			}
		}

		@Override
		public URL getResource( String name ) {
			URL u = findResource( name );
			return u != null ? u : super.getResource( name );
		}
	}

	/** Reads the mod's assets from its jar, never from this game's. */
	static class ModFileHandle extends FileHandle {
		final JarFile jar;

		ModFileHandle( JarFile jar, String path ){
			super( clean( path ), Files.FileType.Internal );
			this.jar = jar;
		}

		static String clean( String p ){
			p = p.replace( '\\', '/' );
			while (p.startsWith( "/" )) p = p.substring( 1 );
			while (p.startsWith( "./" )) p = p.substring( 2 );
			return p;
		}

		String p(){ return clean( file.getPath() ); }

		JarEntry entry(){
			JarEntry e = jar.getJarEntry( p() );
			return e == null || e.isDirectory() ? null : e;
		}

		@Override
		public InputStream read() {
			JarEntry e = entry();
			if (e == null) throw new GdxRuntimeException( "File not found: " + p() + " (Internal)" );
			try {
				return jar.getInputStream( e );
			} catch (IOException ex) {
				throw new GdxRuntimeException( "Error reading file: " + p(), ex );
			}
		}

		@Override
		public java.nio.ByteBuffer map( java.nio.channels.FileChannel.MapMode mode ) {
			throw new GdxRuntimeException( "Cannot map a file inside a jar" );
		}

		@Override public boolean exists() { return entry() != null || isDirectory(); }

		@Override
		public boolean isDirectory() {
			String d = p();
			if (d.isEmpty()) return true;
			if (!d.endsWith( "/" )) d += "/";
			if (jar.getJarEntry( d ) != null) return true;
			for (Enumeration<JarEntry> en = jar.entries(); en.hasMoreElements(); ) {
				if (en.nextElement().getName().startsWith( d )) return true;
			}
			return false;
		}

		@Override
		public long length() {
			JarEntry e = entry();
			return e == null || e.getSize() < 0 ? 0 : e.getSize();
		}

		@Override public long lastModified() { return 0; }

		@Override
		public FileHandle child( String name ) {
			String d = p();
			return new ModFileHandle( jar, d.isEmpty() ? name : d + "/" + name );
		}

		@Override
		public FileHandle sibling( String name ) {
			return parent().child( name );
		}

		@Override
		public FileHandle parent() {
			File parent = file.getParentFile();
			return new ModFileHandle( jar, parent == null ? "" : parent.getPath() );
		}

		@Override
		public FileHandle[] list() {
			String d = p();
			if (!d.isEmpty() && !d.endsWith( "/" )) d += "/";
			HashMap<String, Boolean> names = new HashMap<>();
			for (Enumeration<JarEntry> en = jar.entries(); en.hasMoreElements(); ) {
				String n = en.nextElement().getName();
				if (!n.startsWith( d ) || n.length() == d.length()) continue;
				String rest = n.substring( d.length() );
				int slash = rest.indexOf( '/' );
				names.put( slash < 0 ? rest : rest.substring( 0, slash ), true );
			}
			FileHandle[] out = new FileHandle[names.size()];
			int i = 0;
			for (String n : names.keySet()) out[i++] = child( n );
			return out;
		}
	}

	/** Internal files come from the mod's jar, external and local files live in its own folder. */
	static class ModFiles implements Files {
		final Session s;

		ModFiles( Session s ){ this.s = s; }

		@Override
		public FileHandle getFileHandle( String path, FileType type ) {
			switch (type) {
				case Classpath: return classpath( path );
				case Internal: return internal( path );
				case External: return external( path );
				case Local: return local( path );
				default: return absolute( path );
			}
		}

		@Override public FileHandle classpath( String path ) { return new ModFileHandle( s.jar, path ); }
		@Override public FileHandle internal( String path ) { return new ModFileHandle( s.jar, path ); }
		@Override public FileHandle external( String path ) { return new Lwjgl3FileHandle( new File( s.home, path ), FileType.Absolute ); }
		@Override public FileHandle absolute( String path ) { return s.realFiles.absolute( path ); }
		@Override public FileHandle local( String path ) { return new Lwjgl3FileHandle( new File( s.home, path ), FileType.Absolute ); }
		@Override public String getExternalStoragePath() { return s.home.getAbsolutePath() + File.separator; }
		@Override public boolean isExternalStorageAvailable() { return true; }
		@Override public String getLocalStoragePath() { return s.home.getAbsolutePath() + File.separator; }
		@Override public boolean isLocalStorageAvailable() { return true; }
	}

	/** The real application, except quitting returns to this game and preferences stay in the mod's folder. */
	static class ModApp implements Application {
		final Session s;
		final Application real;
		final String base;
		final HashMap<String, Preferences> prefs = new HashMap<>();

		ModApp( Session s, String base ){
			this.s = s;
			this.real = s.realApp;
			this.base = base;
		}

		@Override public ApplicationListener getApplicationListener() { return s.game; }
		@Override public Graphics getGraphics() { return real.getGraphics(); }
		@Override public Audio getAudio() { return real.getAudio(); }
		@Override public Input getInput() { return real.getInput(); }
		@Override public Files getFiles() { return Gdx.files; }
		@Override public Net getNet() { return real.getNet(); }
		@Override public void log( String tag, String message ) { real.log( tag, message ); }
		@Override public void log( String tag, String message, Throwable exception ) { real.log( tag, message, exception ); }
		@Override public void error( String tag, String message ) { real.error( tag, message ); }
		@Override public void error( String tag, String message, Throwable exception ) { real.error( tag, message, exception ); }
		@Override public void debug( String tag, String message ) { real.debug( tag, message ); }
		@Override public void debug( String tag, String message, Throwable exception ) { real.debug( tag, message, exception ); }
		@Override public void setLogLevel( int logLevel ) { }
		@Override public int getLogLevel() { return real.getLogLevel(); }
		@Override public void setApplicationLogger( ApplicationLogger applicationLogger ) { }
		@Override public ApplicationLogger getApplicationLogger() { return real.getApplicationLogger(); }
		@Override public ApplicationType getType() { return real.getType(); }
		@Override public int getVersion() { return real.getVersion(); }
		@Override public long getJavaHeap() { return real.getJavaHeap(); }
		@Override public long getNativeHeap() { return real.getNativeHeap(); }
		@Override public Clipboard getClipboard() { return real.getClipboard(); }
		@Override public void postRunnable( Runnable runnable ) { real.postRunnable( runnable ); }
		@Override public void addLifecycleListener( LifecycleListener listener ) { }
		@Override public void removeLifecycleListener( LifecycleListener listener ) { }

		@Override
		public Preferences getPreferences( String name ) {
			Preferences p = prefs.get( name );
			if (p == null) {
				p = new Lwjgl3Preferences( new Lwjgl3FileHandle( new File( s.home, base + ".prefs/" + name ), Files.FileType.Absolute ) );
				prefs.put( name, p );
			}
			return p;
		}

		@Override
		public void exit() {
			s.exitRequested = true;
		}
	}
}
