package com.shatteredpixel.shatteredpixeldungeon;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Point;

import java.util.ArrayList;

/**
 * The menu part of the screenshot tour, -Donyx.gallery=folder -Donyx.gallery.only=menus -Donyx.gallery.size=1366x745.
 * Opens every menu screen and its windows, pictures each one and prints a [CUT] line for any button or text that
 * runs past the screen or past its window, and a [DEAD] line for any button a click would not reach. The hero select is checked with every hero.
 */
public class GalleryMenus {

	private static class Step {
		final String name;
		final Class<? extends PixelScene> scene;
		final Runnable open;
		Step( String name, Class<? extends PixelScene> scene, Runnable open ){
			this.name = name;
			this.scene = scene;
			this.open = open;
		}
	}

	private static final ArrayList<Step> steps = new ArrayList<>();
	private static int at = -1;
	private static int frames = 0;
	private static int cut = 0;
	private static int pressed = 0;
	private static int dead = 0;
	private static int hero = -1;

	public static boolean on(){
		return Gallery.active() && "menus".equals( System.getProperty( "onyx.gallery.only" ) );
	}

	private static void scene( String name, Class<? extends PixelScene> scene ){
		steps.add( new Step( name, scene, null ) );
	}

	private interface Maker { Window make(); }

	private static void window( String name, Class<? extends PixelScene> scene, Maker maker ){
		steps.add( new Step( name, scene, () -> ShatteredPixelDungeon.scene().addToFront( maker.make() ) ) );
	}

	static void start(){
		//some pretend wins, so the pictures show the gold ones too
		Dungeon.hero = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero();
		Dungeon.hero.heroClass = HeroClass.MAGE;
		GameModes.active.clear();
		GameModes.active.put( GameModes.HALF, 1 );
		GameModes.active.put( GameModes.KIT_CAPE, 1 );
		Dungeon.bossCrawl = true;
		BossCrawl.difficulty = 1;
		ModeWins.onRunWon();
		ModeWins.onCrawlBossBeaten( BossCrawl.name( 1 ) );
		GameModes.active.clear();
		GameModes.saveSettings();
		Dungeon.bossCrawl = false;
		Dungeon.hero = null;
		SPDSettings.put( "td_unlocked_normal", 3 );

		scene( "title", TitleScene.class );
		window( "game_modes", TitleScene.class, WndModeGrid::new );
		window( "mods", TitleScene.class, WndModList::new );
		window( "originals", TitleScene.class, WndOriginalMods::new );
		window( "settings", TitleScene.class, WndSettings::new );
		window( "friend_view", TitleScene.class, WndFriendView::new );
		for (String mod : GameModes.mods()) {
			window( "modes_" + mod.replaceAll( "[^A-Za-z]", "" ), TitleScene.class, () -> new WndGameModes.WndModeList( mod ) );
		}
		window( "trials", TitleScene.class, () -> new WndGameModes.WndTrials( null ) );
		window( "radar_items", TitleScene.class, WndRadarItems::new );
		window( "soul_shop", TitleScene.class, WndSoulShop::new );
		window( "boss_list", TitleScene.class, WndBossCrawl::new );
		scene( "hero_select", HeroSelectScene.class );
		window( "crawl_difficulty", HeroSelectScene.class, WndCrawlDifficulty::new );
		window( "pick_modes", HeroSelectScene.class, () -> new WndGameModes( null ) );
		window( "pick_mods", HeroSelectScene.class, () -> new WndChooseMods( null ) );
		window( "challenges", HeroSelectScene.class, () -> new WndChallenges( 0, true ) );
		window( "sins", HeroSelectScene.class, () -> new WndSins( 0, true ) );
		window( "difficulty", HeroSelectScene.class, () -> new WndDifficulty( 2, true, null ) );
		window( "hero_info", HeroSelectScene.class, () -> new WndHeroInfo( HeroClass.WARRIOR ) );
		scene( "tower_level", TowerLevelSelectScene.class );
		window( "tower_branches", TowerLevelSelectScene.class, TowerLevelSelectScene.WndBranches::new );
		window( "tower_modes", TowerLevelSelectScene.class, () -> new WndModes( m -> {} ) );
		scene( "tower_towers", TowerSelectScene.class );
		scene( "start", StartScene.class );
		scene( "rankings", RankingsScene.class );
		scene( "journal", JournalScene.class );
		scene( "badges", JournalScene.class );
		scene( "changes", ChangesScene.class );
		scene( "about", AboutScene.class );
		scene( "supporter", SupporterScene.class );
		next();
	}

	private static void next(){
		at++;
		frames = 0;
		if (at >= steps.size()) {
			System.out.println( "[MENU] done, " + steps.size() + " screens, " + cut + " cut off, " + pressed + " buttons tried, " + dead + " can't be clicked" );
			Gdx.app.exit();
			return;
		}
		Step s = steps.get( at );
		if (s.name.equals( "hero_select" )) Dungeon.bossCrawl = true; //with the crawl's gold heroes
		if (s.name.equals( "tower_level" )) {
			Dungeon.bossCrawl = false;
			TowerDefense.active = true;
			TowerDefense.arena = 2;
		}
		if (s.name.equals( "badges" )) WndJournal.last_index = 4;
		if (s.open != null && Game.scene() != null && Game.scene().getClass() == s.scene) {
			closeWindows();
			s.open.run();
		} else {
			ShatteredPixelDungeon.switchNoFade( s.scene );
		}
	}

	private static void closeWindows(){
		ArrayList<Window> open = new ArrayList<>();
		collect( Game.scene(), open );
		for (Window w : open) w.hide();
	}

	private static void collect( Group g, ArrayList<Window> to ){
		for (int i = 0; i < g.length; i++) {
			Gizmo m = g.getByIndex( i );
			if (m instanceof Window) to.add( (Window) m );
		}
	}

	/** Called once per frame on every screen. */
	public static void onFrame( PixelScene scene ){
		if (!on() || at < 0 || at >= steps.size()) return;
		Step s = steps.get( at );
		if (scene.getClass() != s.scene) return;
		frames++;

		if (s.name.equals( "hero_select" ) && hero < HeroClass.values().length) {
			//every hero is laid out and checked, a few are pictured
			if (frames < 3) return;
			frames = 1;
			if (hero >= 0) {
				HeroClass cl = HeroClass.values()[hero];
				check( scene, "hero " + cl.name() );
				if (hero % 24 == 0) Gallery.capture( "hero_" + cl.name() );
			}
			hero++;
			if (hero < HeroClass.values().length) ((HeroSelectScene) scene).gallerySelect( HeroClass.values()[hero] );
			else ((HeroSelectScene) scene).galleryOptions();
			return;
		}
		if (frames == 1 && s.open != null) {
			ArrayList<Window> open = new ArrayList<>();
			collect( scene, open );
			if (open.isEmpty()) s.open.run();
		}
		if (frames < 12) return;

		check( scene, s.name );
		Gallery.capture( String.format( "%02d_%s", at, s.name ) );
		next();
	}

	private static void check( PixelScene scene, String name ){
		ArrayList<Window> open = new ArrayList<>();
		collect( scene, open );
		if (open.isEmpty()) {
			walk( scene, name );
			return;
		}
		for (Window w : open) {
			Camera c = w.camera;
			if (c.x < 0 || c.y < 0 || c.x + c.screenWidth() > Game.width || c.y + c.screenHeight() > Game.height) {
				report( name, w.getClass().getSimpleName() + " is bigger than the screen" );
			}
			walk( w, name );
		}
	}

	private static void walk( Group g, String name ){
		for (int i = 0; i < g.length; i++) {
			Gizmo m = g.getByIndex( i );
			if (m == null || !m.exists || !m.visible) continue;
			if (m instanceof Button && m.isActive()) checkClick( (Button) m, name );
			if (m instanceof StyledButton || m instanceof RenderedTextBlock || m instanceof IconButton) {
				Component b = (Component) m;
				Camera c = b.camera();
				if (c == null || b.width() == 0 || b.height() == 0) continue;
				float left = b.left() - c.scroll.x, top = b.top() - c.scroll.y;
				//a scrolling list may run past the top and bottom, only its sides count
				boolean sides = left < -1 || left + b.width() > c.width + 1;
				boolean ends = !scrolls( m ) && (top < -1 || top + b.height() > c.height + 1);
				if (sides || ends) {
					String text = m instanceof StyledButton ? ((StyledButton) m).text() : m instanceof RenderedTextBlock ? ((RenderedTextBlock) m).text() : "icon";
					text = text.replace( '\n', ' ' );
					report( name, m.getClass().getSuperclass().getSimpleName() + " \"" + text.substring( 0, Math.min( 40, text.length() ) ) + "\" at "
							+ (int) left + "," + (int) top + " size " + (int) b.width() + "x" + (int) b.height() + " in " + c.width + "x" + c.height );
				}
			}
			if (m instanceof Group && !(m instanceof RenderedTextBlock) && !(m instanceof Window)) walk( (Group) m, name );
		}
	}

	/** Would a press on the middle of this button reach it, and not something lying over it. */
	private static void checkClick( Button b, String name ){
		Camera c = b.camera();
		if (c == null || b.width() == 0 || b.height() == 0) return;
		Point p = c.cameraToScreen( b.centerX(), b.centerY() );
		if (scrolls( b ) && !c.hitTest( p.x, p.y )) return; //scrolled out of sight
		pressed++;
		ArrayList<PointerArea> hit = PointerEvent.areasAt( p.x, p.y );
		for (PointerArea a : hit) {
			for (Gizmo g = a; g != null; g = g.parent) if (g == b) return;
			//a list with its own onClick hands the press to its buttons itself
			if (a.parent instanceof ScrollPane && a.parent.getClass() != ScrollPane.class && scrolls( b )) return;
		}
		String text = b instanceof StyledButton ? ((StyledButton) b).text() : b.getClass().getSimpleName();
		dead++;
		System.out.println( "[DEAD] " + name + ", \"" + text + "\" can't be clicked, "
				+ (hit.isEmpty() ? "nothing" : hit.get( hit.size() - 1 ).getClass().getName()) + " takes the press" );
	}

	private static boolean scrolls( Gizmo g ){
		for (Group p = g.parent; p != null; p = p.parent) if (p instanceof ScrollPane) return true;
		return false;
	}

	private static void report( String name, String what ){
		cut++;
		System.out.println( "[CUT] " + name + ", " + what );
	}
}
