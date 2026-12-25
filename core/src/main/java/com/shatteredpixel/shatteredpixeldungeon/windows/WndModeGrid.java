/*
 * Onyx's Pixel Dungeon
 * The Game Modes button on the title screen. Every mod with game modes, plus Tower PD's tower defense,
 * as a grid of tiles with each mod's app icon. A tile opens that mod's modes (the same list as the
 * hero select Game modes button), and Play starts a new run with what is switched on.
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ModeWins;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.TowerDefense;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TowerLevelSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndModeGrid extends Window {

	private static final int TILE_W = 38;
	private static final int TILE_H = 38;
	private static final int GAP = 2;

	private static final String TOWER = "tower defense";

	//the icon file in interfaces/mods for each mod name, mods not listed get Shattered's icon
	private static final LinkedHashMap<String, String> ICONS = new LinkedHashMap<>();
	static {
		ICONS.put("Half Pixel Dungeon", "half");
		ICONS.put("Even Shorter Pixel Dungeon", "evenshorter");
		ICONS.put("Shattered Pixel Dungeon Radar", "radar");
		ICONS.put("Custom Pixel Dungeon", "custom");
		ICONS.put("Too Cruel Pixel Dungeon Trials", "toocruel");
		ICONS.put("Easier Sprouted Pixel Dungeon", "espd");
		ICONS.put("Deistic Pixel Dungeon", "deistic");
		ICONS.put("Soft Pixel Dungeon", "soft");
		ICONS.put("WuWuWu", "zoidberg");
		ICONS.put("Buttered Pixel Dungeon", "buttered");
		ICONS.put("Music Implant SPD", "musicimplant");
		ICONS.put("Modded Pixel Dungeon", "modded");
		ICONS.put("Speedrun Pixel Dungeon", "speedrun");
		ICONS.put("Old Speedrun Pixel Dungeon", "oldspeedrun");
		ICONS.put("Shattered Pixel Lore", "lore");
		ICONS.put("Shattered Trap Dungeon", "trap");
		ICONS.put("Elemental Pixel Dungeon", "elemental");
		ICONS.put("Re-Remixed Dungeon", "reremixed");
		ICONS.put("Blue Archive Pixel Dungeon", "bluearchive");
		ICONS.put("Re Blue Archive Pixel Dungeon", "rebluearchive");
		ICONS.put("Powered Pixel Dungeon", "powered");
		ICONS.put("Expanded Pixel Dungeon", "expanded");
		ICONS.put("Survival Pixel Dungeon", "survival");
		ICONS.put("Clover Pixel Dungeon", "clover");
		ICONS.put("Serenity Pixel Dungeon", "serenity");
		ICONS.put("Ech Pixel Dungeon", "ech");
		ICONS.put("Pixel Dungeon Rescue", "rescue");
		ICONS.put("Thief Pixel Dungeon", "thief");
		ICONS.put("Too Cruel Pixel Dungeon", "toocruel");
		ICONS.put(TOWER, "tower");
	}


	public static String iconFile( String mod ){
		String key = ICONS.get( mod );
		return key == null ? "interfaces/mods/radar.png" : "interfaces/mods/" + key + ".png";
	}

	public static String shortName( String mod ){
		if (mod.equals( TOWER )) return Messages.get( TowerLevelSelectScene.class, "title_button" );
		String n = mod.replace( " Pixel Dungeon Trials", " Trials" )
				.replace( " Pixel Dungeon Radar", " Radar" )
				.replace( " Pixel Dungeon", "" )
				.replace( " SPD", "" )
				.replace( " Dungeon", "" );
		if (n.startsWith( "Shattered " )) n = n.substring( "Shattered ".length() );
		return n;
	}

	private final ArrayList<ModTile> tiles = new ArrayList<>();

	public WndModeGrid(){
		super();

		ArrayList<String> mods = new ArrayList<>();
		mods.add( TOWER );
		mods.addAll( GameModes.mods() );

		//title, description and buttons stay put, the tiles get what is left of the screen
		int maxW = PixelScene.uiCamera.width - chrome.marginHor() - 8;
		int maxH = PixelScene.uiCamera.height - chrome.marginVer() - 8;
		int most = Math.max( 3, (maxW + GAP) / (TILE_W + GAP) );
		int cols = Math.min( PixelScene.landscape() ? 6 : 4, most );
		while (cols < most && 58 + (mods.size() + cols - 1) / cols * (TILE_H + GAP) > maxH) cols++;
		int width = cols * TILE_W + (cols - 1) * GAP;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( WndGameModes.class, "title" ), 12 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (width - title.width()) / 2, 0 );
		PixelScene.align( title );
		add( title );

		RenderedTextBlock desc = PixelScene.renderTextBlock( Messages.get( this, "desc" ), 6 );
		desc.maxWidth( width );
		desc.setPos( 0, title.bottom() + 3 );
		add( desc );

		float top = desc.bottom() + 4;
		Component content = new Component();
		for (int i = 0; i < mods.size(); i++){
			ModTile tile = new ModTile( mods.get( i ) );
			tile.setRect( (i % cols) * (TILE_W + GAP), (i / cols) * (TILE_H + GAP), TILE_W, TILE_H );
			content.add( tile );
			tiles.add( tile );
		}
		int rows = (mods.size() + cols - 1) / cols;
		float gridH = rows * (TILE_H + GAP) - GAP;
		float paneH = Math.min( gridH, maxH - top - 22 );
		float pos = top + paneH + 4;

		RedButton clear = new RedButton( Messages.get( WndGameModes.class, "clear" ) ){
			@Override
			protected void onClick() {
				GameModes.active.clear();
				GameModes.saveSettings();
				refresh();
			}
		};
		clear.setRect( 0, pos, (width - GAP) / 2f, 18 );
		add( clear );

		StyledButton play = new StyledButton( Chrome.Type.RED_BUTTON, Messages.get( this, "play" ) ){
			@Override
			protected void onClick() {
				startRun();
			}
		};
		play.icon( Icons.get( Icons.ENTER ) );
		play.setRect( clear.right() + GAP, pos, clear.width(), 18 );
		add( play );

		resize( width, (int) play.bottom() );

		//placed after the window has its final size, or it draws off centre
		ScrollPane pane = new ScrollPane( content );
		add( pane );
		content.setSize( width, gridH );
		pane.setRect( 0, top, width, paneH );
		pane.contentTakesClicks();
		refresh();
	}

	private void refresh(){
		for (ModTile t : tiles) t.refresh();
	}

	@Override
	public void hide() {
		GameModes.saveSettings();
		super.hide();
	}

	//a new normal run with the modes that are on, the same as Enter the Dungeon on an empty slot
	private static void startRun(){
		int slot = GamesInProgress.firstEmpty();
		if (slot == -1){
			ShatteredPixelDungeon.scene().add( new WndMessage( Messages.get( TitleScene.class, "sandbox_full" ) ) );
			return;
		}
		GameModes.saveSettings();
		Dungeon.sandbox = false;
		Dungeon.bossCrawl = false;
		TowerDefense.active = false;
		GamesInProgress.selectedClass = null;
		GamesInProgress.curSlot = slot;
		ShatteredPixelDungeon.switchScene( HeroSelectScene.class );
	}

	private class ModTile extends Button {

		private final String mod;
		private NinePatch bg;
		private Image icon;
		private RenderedTextBlock label;

		ModTile( String mod ){
			super();
			this.mod = mod;

			bg = Chrome.get( Chrome.Type.GREY_BUTTON_TR );
			add( bg );

			icon = new Image( TextureCache.get( iconFile( mod ) ) );
			icon.scale.set( 16f / icon.height );
			add( icon );

			label = PixelScene.renderTextBlock( shortName( mod ), 6 );
			add( label );
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size( width, height );

			icon.x = x + (width - icon.width()) / 2f;
			icon.y = y + 4;
			PixelScene.align( icon );

			label.maxWidth( (int) width - 4 );
			label.align( RenderedTextBlock.CENTER_ALIGN );
			label.setPos( x + (width - label.width()) / 2f, icon.y + icon.height() + 2 );
			PixelScene.align( label );
		}

		void refresh(){
			int n = mod.equals( TOWER ) ? 0 : GameModes.count( mod );
			label.hardlight( n > 0 ? TITLE_COLOR : 0xFFFFFF );
			bg.resetColor();
			if (mod.equals( TOWER ) ? ModeWins.towerStory() : ModeWins.mod( mod )) ModeWins.gild( bg );
			else if (n > 0) bg.brightness( 1.25f );
		}

		@Override
		protected void onPointerDown() {
			bg.brightness( 1.4f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			refresh();
		}

		@Override
		protected void onClick() {
			if (mod.equals( TOWER )){
				hide();
				TowerLevelSelectScene.start();
				return;
			}
			ShatteredPixelDungeon.scene().addToFront( new WndGameModes.WndModeList( mod ){
				@Override
				public void hide() {
					super.hide();
					GameModes.saveSettings();
					WndModeGrid.this.refresh();
				}
			});
		}
	}
}
