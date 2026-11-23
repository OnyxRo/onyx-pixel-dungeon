/*
 * Onyx's Pixel Dungeon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingListPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Plays a mod exactly as its author released it. The list is assets/original-mods.txt, each
 * mod's own desktop jar from its GitHub release. The first tap downloads the jar into
 * %LOCALAPPDATA%\OnyxPixelDungeon\originals\(key), later taps just start it. Each mod runs as
 * its own program with user.home pointed at its own folder, so its saves stay beside its jar
 * and can never touch this game's saves or another mod's.
 *
 * On the desktop a mod plays inside this game's own window (desktop OriginalModRunner, set as
 * inWindow). A mod that cannot share the window, or that crashed in it, gets the file
 * "own-window" in its folder and opens as its own program from then on.
 */
public class WndOriginalMods extends Window {

	public interface InWindow {
		void play( File jar, File home, Done onDone ) throws Exception;
	}

	public interface Done {
		void done( Throwable error );
	}

	/** Set by the desktop launcher. */
	public static InWindow inWindow;

	private static final int WIDTH = 160;
	private static final int GAP   = 2;

	public WndOriginalMods() {
		super();

		int height = (int) Math.min( 230, PixelScene.uiCamera.height - 20 );

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title" ), 12 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2, 0 );
		PixelScene.align( title );
		add( title );

		RenderedTextBlock desc = PixelScene.renderTextBlock( Messages.get( this, "desc" ), 6 );
		desc.maxWidth( WIDTH );
		desc.setPos( 0, title.bottom() + GAP );
		add( desc );

		float top = desc.bottom() + 2 * GAP;
		resize( WIDTH, height );

		ScrollingListPane list = new ScrollingListPane();
		add( list );
		for (String line : Gdx.files.internal( "original-mods.txt" ).readString( "UTF-8" ).split( "\n" )) {
			line = line.trim();
			if (line.isEmpty() || line.startsWith( "#" )) continue;
			String[] p = line.split( "\\|" );
			if (p.length == 4) list.addItem( new OriginalItem( p[0], p[1], p[2], p[3] ) );
		}
		list.setRect( 0, top, WIDTH, height - top );
	}

	static File folder( String key ){
		String base = System.getenv( "LOCALAPPDATA" );
		if (base == null) base = System.getProperty( "user.home" );
		return new File( base, "OnyxPixelDungeon" + File.separator + "originals" + File.separator + key );
	}

	private static Image logo( String key ){
		String path = "interfaces/mods/" + key + ".png";
		return Gdx.files.internal( path ).exists() ? new Image( path ) : Icons.get( Icons.NEWS );
	}

	private static class OriginalItem extends ScrollingListPane.ListItem {

		private final String key, name, size, url;
		//written by the download thread, shown by update() on the game thread
		private volatile String status;
		private String shown;
		private volatile boolean busy;

		OriginalItem( String key, String name, String size, String url ) {
			super( logo( key ), "_" + name + "_" );
			this.key = key;
			this.name = name;
			this.size = size;
			this.url = url;
			if (icon.height > 0) icon.scale.set( 14f / icon.height );
			File jar = new File( folder( key ), "mod.jar" );
			status = jar.exists() && String.valueOf( jar.length() / 1048576 ).equals( size )
					? Messages.get( WndOriginalMods.class, "ready" )
					: Messages.get( WndOriginalMods.class, "download", size );
			//two lines from the start, so the list makes the row tall enough before any status change
			shown = status;
			label.text( "_" + name + "_\n" + shown );
		}

		@Override
		public void update() {
			super.update();
			if (status != null && !status.equals( shown )) {
				shown = status;
				label.text( "_" + name + "_\n" + shown );
				if (parent != null) layout();
			}
		}

		@Override
		protected void layout() {
			super.layout();
			label.maxWidth( (int)(width - 18) );
			label.setPos( x + 17, y + (height() - label.height()) / 2f );
			PixelScene.align( label );
			icon.y = y + 2;
			PixelScene.align( icon );
		}

		@Override
		public boolean onClick( float x, float y ) {
			if (!inside( x, y )) return false;
			if (busy) return true;
			busy = true;
			Thread t = new Thread( this::run, "original-" + key );
			t.setDaemon( true );
			t.start();
			return true;
		}

		private void run(){
			boolean handedOff = false;
			try {
				File dir = folder( key );
				File jar = new File( dir, "mod.jar" );
				//a file that was replaced upstream (a different size) is downloaded again
				if (jar.exists() && !String.valueOf( jar.length() / 1048576 ).equals( size )) jar.delete();
				if (!jar.exists()) {
					download( dir, jar );
					unpack( dir, jar );
				}
				File own = new File( dir, "own-window" );
				if (inWindow != null && !own.exists()) {
					status = Messages.get( WndOriginalMods.class, "starting" );
					handedOff = true;
					Game.runOnRenderThread( () -> playInWindow( dir, jar, own ) );
					return;
				}
				Process p = launch( dir, jar );
				status = Messages.get( WndOriginalMods.class, "starting" );
				//a mod that closes at once has crashed, say so instead of claiming it started
				Thread.sleep( 5000 );
				status = Messages.get( WndOriginalMods.class, p.isAlive() ? "started" : "closed" );
			} catch (Exception e) {
				status = Messages.get( WndOriginalMods.class, "failed" );
				Gdx.app.error( "WndOriginalMods", "could not play " + key, e );
			} finally {
				if (!handedOff) busy = false;
			}
		}

		private void playInWindow( File dir, File jar, File own ){
			File home = new File( dir, "home" );
			try {
				inWindow.play( jar, home, error -> {
					if (error == null) {
						status = Messages.get( WndOriginalMods.class, "ready" );
					} else {
						markOwnWindow( own );
						status = Messages.get( WndOriginalMods.class, "crashed" );
					}
					busy = false;
				} );
			} catch (Exception e) {
				//this mod cannot share the window, open it as its own program instead
				Gdx.app.log( "WndOriginalMods", key + " plays in its own window: " + e );
				markOwnWindow( own );
				busy = true;
				Thread t = new Thread( this::run, "original-" + key );
				t.setDaemon( true );
				t.start();
			}
		}

		private static void markOwnWindow( File own ){
			try { own.createNewFile(); } catch (Exception ignored) { }
		}

		private void download( File dir, File jar ) throws Exception {
			dir.mkdirs();
			File part = new File( dir, "mod.jar.part" );
			HttpURLConnection c = (HttpURLConnection) new URL( url ).openConnection();
			c.setInstanceFollowRedirects( true );
			c.setRequestProperty( "User-Agent", "OnyxPixelDungeon" );
			long total = c.getContentLengthLong();
			try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream( part )) {
				byte[] buf = new byte[65536];
				long done = 0;
				int n, lastPct = -1;
				while ((n = in.read( buf )) > 0) {
					out.write( buf, 0, n );
					done += n;
					int pct = total > 0 ? (int)(100 * done / total) : -1;
					if (pct != lastPct) {
						lastPct = pct;
						status = Messages.get( WndOriginalMods.class, "downloading", Math.max( pct, 0 ) );
					}
				}
			}
			if (!part.renameTo( jar )) throw new Exception( "rename failed" );
		}

		//some mods (Remixed) read their art from a folder beside the game instead of from the jar.
		//Their jar carries that folder under onyx-unpack/, copied out once after the download,
		//and an onyx-own-window entry, since a mod reading files from its folder cannot share this window.
		private void unpack( File dir, File jar ) throws Exception {
			try (java.util.zip.ZipFile z = new java.util.zip.ZipFile( jar )) {
				if (z.getEntry( "onyx-own-window" ) != null) markOwnWindow( new File( dir, "own-window" ) );
				String root = dir.getCanonicalPath() + File.separator;
				java.util.Enumeration<? extends java.util.zip.ZipEntry> all = z.entries();
				while (all.hasMoreElements()) {
					java.util.zip.ZipEntry e = all.nextElement();
					if (e.isDirectory() || !e.getName().startsWith( "onyx-unpack/" )) continue;
					File out = new File( dir, e.getName().substring( "onyx-unpack/".length() ) );
					if (!out.getCanonicalPath().startsWith( root )) continue;
					out.getParentFile().mkdirs();
					status = Messages.get( WndOriginalMods.class, "starting" );
					try (InputStream in = z.getInputStream( e ); OutputStream o = new FileOutputStream( out )) {
						byte[] buf = new byte[65536];
						int n;
						while ((n = in.read( buf )) > 0) o.write( buf, 0, n );
					}
				}
			}
		}

		private Process launch( File dir, File jar ) throws Exception {
			File home = new File( dir, "home" );
			home.mkdirs();
			File java = new File( System.getProperty( "java.home" ), "bin" + File.separator + "java.exe" );
			if (!java.exists()) java = new File( System.getProperty( "java.home" ), "bin" + File.separator + "java" );
			String cmd = java.exists() ? java.getAbsolutePath() : "java";
			ProcessBuilder pb = new ProcessBuilder( cmd, "-Duser.home=" + home.getAbsolutePath(), "-jar", jar.getAbsolutePath() );
			pb.directory( dir );
			pb.redirectErrorStream( true );
			pb.redirectOutput( new File( dir, "log.txt" ) );
			return pb.start();
		}
	}
}
