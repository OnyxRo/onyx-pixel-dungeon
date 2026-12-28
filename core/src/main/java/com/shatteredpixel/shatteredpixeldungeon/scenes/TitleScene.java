/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Gallery;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.AvailableUpdateData;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.watabou.glwrap.Texture;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

import java.util.Date;

public class TitleScene extends PixelScene {

	private Image title;
	private RenderedTextBlock tagline;

	private StyledButton btnPlay;
	private StyledButton btnSandbox;
	private StyledButton btnCrawl;
	private StyledButton btnTowers; //tower
	private StyledButton btnSupport;
	private StyledButton btnRankings;
	private StyledButton btnJournal;
	private StyledButton btnNews;
	private StyledButton btnChanges;
	private StyledButton btnSettings;
	private StyledButton btnAbout;

	private BitmapText version;
	private IconButton btnFade;
	private ExitButton btnExit;

	@Override
	public void create() {
		
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground( w, h );
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		//the title art is Onyx's own logo, scaled to fill the space above the buttons
		title = new Image( Assets.Interfaces.ONYX_LOGO );
		title.texture.filter( Texture.LINEAR, Texture.LINEAR );

		float topRegion = Math.max( 80, h*0.47f );
		title.scale.set( Math.min( (topRegion - 12) / title.height, (w - 8) / title.width ) );

		title.x = insets.left + (w - title.width()) / 2f;
		title.y = insets.top + 2;

		align(title);
		add( title );

		final Chrome.Type GREY_TR = Chrome.Type.GREY_BUTTON_TR;
		
		btnPlay = new StyledButton(GREY_TR, Messages.get(this, "enter")){
			@Override
			protected void onClick() {
				if (GamesInProgress.checkAll().size() == 0){
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
				} else {
					ShatteredPixelDungeon.switchNoFade( StartScene.class );
				}
			}
			
			@Override
			protected boolean onLongClick() {
				//making it easier to start runs quickly while debugging
				if (DeviceCompat.isDebug()) {
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
					return true;
				}
				return super.onLongClick();
			}
		};
		btnPlay.icon(Icons.get(Icons.ENTER));
		add(btnPlay);

		//sandbox runs are for playtesting, see Dungeon.sandbox
		btnSandbox = new StyledButton(GREY_TR, Messages.get(this, "sandbox")){
			@Override
			protected void onClick() {
				int slot = GamesInProgress.firstEmpty();
				if (slot == -1){
					ShatteredPixelDungeon.scene().add(new WndMessage(Messages.get(TitleScene.class, "sandbox_full")));
					return;
				}
				Dungeon.sandbox = true;
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			}
		};
		btnSandbox.icon(Icons.get(Icons.STAIRS));
		//the sandbox is for Onyx's playtesting, a copy from GitHub has none
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.publicMode()) add(btnSandbox);

		//a run of boss floors only, easiest to hardest, with the town and its merchant between segments, see BossCrawl
		btnCrawl = new StyledButton(GREY_TR, Messages.get(this, "boss_crawl")){
			@Override
			protected void onClick() {
				int slot = GamesInProgress.firstEmpty();
				if (slot == -1){
					ShatteredPixelDungeon.scene().add(new WndMessage(Messages.get(TitleScene.class, "sandbox_full")));
					return;
				}
				Dungeon.sandbox = false;
				Dungeon.bossCrawl = true;
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			}
		};
		btnCrawl.icon(Icons.get(Icons.SKULL));
		btnCrawl.gold(com.shatteredpixel.shatteredpixeldungeon.ModeWins.crawl());
		//boss crawl and tower defense open with the mods, once Yog is beaten
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) add(btnCrawl);

		//tower, Tower PD's tower defense game as a mode of its own, see TowerDefense
		//the Game Modes grid, every mod's game modes and tower defense in one window (WndModeGrid, 2026-11-13)
		btnTowers = new StyledButton(GREY_TR, Messages.get(this, "game_modes")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndModeGrid());
			}
		};
		btnTowers.icon(Icons.get(Icons.CHALLENGE_COLOR));
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) add(btnTowers);

		btnSupport = new SupportButton(GREY_TR, Messages.get(this, "support"));
		add(btnSupport);

		btnRankings = new StyledButton(GREY_TR,Messages.get(this, "rankings")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( RankingsScene.class );
			}
		};
		btnRankings.icon(Icons.get(Icons.RANKINGS));
		add(btnRankings);
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.sandbox = false;
		Dungeon.bossCrawl = false;
		com.shatteredpixel.shatteredpixeldungeon.TowerDefense.active = false;
		Dungeon.chosenMods.clear();
		com.shatteredpixel.shatteredpixeldungeon.GameModes.loadSettings();

		btnJournal = new StyledButton(GREY_TR, Messages.get(this, "journal")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( JournalScene.class );
			}
		};
		btnJournal.icon(Icons.get(Icons.JOURNAL));
		add(btnJournal);

		//where Shattered had its news, every mod in the game with its summary and a ban for the shuffle
		btnNews = new StyledButton(GREY_TR, Messages.get(this, "mods")){
			@Override
			protected void onClick() {
				//until Yog is beaten the mods list only explains how to open it
				if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndModsLocked(false));
				else ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndModList());
			}
		};
		btnNews.icon(Icons.get(Icons.NEWS));
		add(btnNews);

		btnChanges = new ChangesButton(GREY_TR, Messages.get(this, "changes"));
		btnChanges.icon(Icons.get(Icons.CHANGES));
		add(btnChanges);

		btnSettings = new SettingsButton(GREY_TR, Messages.get(this, "settings"));
		add(btnSettings);

		btnAbout = new StyledButton(GREY_TR, Messages.get(this, "about")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchScene( AboutScene.class );
			}
		};
		btnAbout.icon(Icons.get(Icons.SHPX));
		add(btnAbout);
		
		//slightly shorter than Shattered's 20, to make room for the sandbox row
		final int BTN_HEIGHT = 17;
		int GAP = (int)(h - topRegion - (landscape() ? 4 : 5)*BTN_HEIGHT)/3;
		GAP /= landscape() ? 4 : 6;
		GAP = Math.max(GAP, 2);

		float buttonAreaWidth = landscape() ? PixelScene.MIN_WIDTH_L-6 : PixelScene.MIN_WIDTH_P-2;
		float btnAreaLeft = insets.left + (w - buttonAreaWidth) / 2f;
		if (landscape()) {
			btnPlay.setRect(btnAreaLeft, insets.top + topRegion+GAP, (buttonAreaWidth/2)-1, BTN_HEIGHT);
			align(btnPlay);
			btnSupport.setRect(btnPlay.right()+2, btnPlay.top(), btnPlay.width(), BTN_HEIGHT);
			btnRankings.setRect(btnPlay.left(), btnPlay.bottom()+ GAP, (float) (Math.floor(buttonAreaWidth/3f)-1), BTN_HEIGHT);
			btnJournal.setRect(btnRankings.right()+2, btnRankings.top(), btnRankings.width(), BTN_HEIGHT);
			btnNews.setRect(btnJournal.right()+2, btnJournal.top(), btnRankings.width(), BTN_HEIGHT);
			btnSettings.setRect(btnRankings.left(), btnRankings.bottom() + GAP, btnRankings.width(), BTN_HEIGHT);
			btnChanges.setRect(btnSettings.right()+2, btnSettings.top(), btnRankings.width(), BTN_HEIGHT);
			btnAbout.setRect(btnChanges.right()+2, btnSettings.top(), btnRankings.width(), BTN_HEIGHT);
			btnSandbox.setRect(btnPlay.left(), btnSettings.bottom() + GAP, btnRankings.width(), BTN_HEIGHT);
			btnCrawl.setRect(btnSandbox.right()+2, btnSandbox.top(), btnRankings.width(), BTN_HEIGHT);
			btnTowers.setRect(btnCrawl.right()+2, btnSandbox.top(), btnRankings.width(), BTN_HEIGHT);
		} else {
			btnPlay.setRect(btnAreaLeft, insets.top + topRegion+GAP, buttonAreaWidth, BTN_HEIGHT);
			align(btnPlay);
			btnSupport.setRect(btnPlay.left(), btnPlay.bottom()+ GAP, com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked() ? btnPlay.width() : (btnPlay.width()/2)-1, BTN_HEIGHT);
			btnTowers.setRect(btnSupport.right()+2, btnSupport.top(), btnSupport.width(), BTN_HEIGHT);
			btnRankings.setRect(btnPlay.left(), btnSupport.bottom()+ GAP, (btnPlay.width()/2)-1, BTN_HEIGHT);
			btnJournal.setRect(btnRankings.right()+2, btnRankings.top(), btnRankings.width(), BTN_HEIGHT);
			btnNews.setRect(btnRankings.left(), btnRankings.bottom()+ GAP, btnRankings.width(), BTN_HEIGHT);
			btnChanges.setRect(btnNews.right()+2, btnNews.top(), btnNews.width(), BTN_HEIGHT);
			btnSettings.setRect(btnNews.left(), btnNews.bottom()+GAP, btnRankings.width(), BTN_HEIGHT);
			btnAbout.setRect(btnSettings.right()+2, btnSettings.top(), btnSettings.width(), BTN_HEIGHT);
			btnSandbox.setRect(btnPlay.left(), btnSettings.bottom()+GAP, btnSettings.width(), BTN_HEIGHT);
			btnCrawl.setRect(btnAbout.left(), btnSandbox.top(), btnAbout.width(), BTN_HEIGHT);
		}

		tagline = PixelScene.renderTextBlock(Messages.get(this, "tagline"), 8);
		tagline.hardlight(0xE8C66A);
		float tagY = btnPlay.top() - tagline.height() - 2;
		tagline.setPos(insets.left + (w - tagline.width()) / 2f, tagY);
		align(tagline);
		add(tagline);

		version = new BitmapText( "v" + Game.version, pixelFont);
		version.measure();
		version.hardlight( 0x888888 );
		version.x = insets.left + w - version.width() - (DeviceCompat.isDesktop() ? 4 : 8);
		version.y = insets.top + h - version.height() - (DeviceCompat.isDesktop() ? 2 : 4);
		add( version );

		btnFade = new IconButton(Icons.CHEVRON.get()){
			@Override
			protected void onClick() {
				enable(false);
				parent.add(new Tweener(parent, 0.5f) {
					@Override
					protected void updateValues(float progress) {
						if (!btnFade.active) {
							uiAlpha = 1 - progress;
							updateFade();
						}
					}
				});
			}
		};
		btnFade.icon().originToCenter();
		btnFade.icon().angle = 180f;
		btnFade.setRect(btnAreaLeft + (buttonAreaWidth-16)/2, camera.main.height - 16 - insets.bottom, 16, 16);
		add(btnFade);

		PointerArea fadeResetter = new PointerArea(0, 0, Camera.main.width, Camera.main.height){
			@Override
			public boolean onSignal(PointerEvent event) {
				if (event != null && event.type == PointerEvent.Type.UP && !btnPlay.active){
					parent.add(new Tweener(parent, 0.5f) {
						@Override
						protected void updateValues(float progress) {
							uiAlpha = progress;
							updateFade();
							if (progress >= 1){
								btnFade.enable(true);
							}
						}
					});
				}
				return false;
			}
		};
		add(fadeResetter);

		if (DeviceCompat.isDesktop()) {
			btnExit = new ExitButton();
			btnExit.setPos( w - btnExit.width(), 0 );
			add( btnExit );
		}

		Badges.loadGlobal();
		if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		//a copy from GitHub explains on first launch that the mods open after beating Yog, and says so once they have
		if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.newsDue()) {
			com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.newsShown();
			com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.introShown();
			add(new com.shatteredpixel.shatteredpixeldungeon.windows.WndModsLocked(true));
		} else if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.introDue()) {
			com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.introShown();
			add(new com.shatteredpixel.shatteredpixeldungeon.windows.WndModsLocked(false));
		}

		float smallLeft = insets.left + 2;
		//Onyx's copy only, switches between his game and what a friend's copy from GitHub looks like
		if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.devBuild()) {
			StyledButton btnFriend = new StyledButton(GREY_TR, Messages.get(this,
					com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.friendView() ? "friend_view_on" : "friend_view_off"), 6){
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndFriendView());
				}
			};
			btnFriend.setRect(insets.left + 2, insets.top + 2, btnFriend.reqWidth() + 6, 14);
			add(btnFriend);
			smallLeft = btnFriend.right() + 2;
		}

		//straight to the last part of Cthulhu's fight, for playtesting like the sandbox, see LaserPractice
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.publicMode()) {
			StyledButton btnLaser = new StyledButton(GREY_TR, Messages.get(this, "laser_fight"), 6){
				@Override
				protected void onClick() {
					com.shatteredpixel.shatteredpixeldungeon.LaserPractice.start();
				}
			};
			btnLaser.textColor(Window.TITLE_COLOR);
			btnLaser.setRect(smallLeft, insets.top + 2, btnLaser.reqWidth() + 6, 14);
			add(btnLaser);
		}

		fadeIn();

		Gallery.onTitle();
	}

	//the banner art reads "Pixel Dungeon"; the first word of the name is drawn over it here
	public static RenderedTextBlock addTitleName( PixelScene scene, Image title, boolean landscape ){
		RenderedTextBlock name = PixelScene.renderTextBlock(Messages.get(TitleScene.class, "title_name"), 24);
		name.hardlight(0xC3CF9F);
		name.setPos(title.x + (title.width() - name.width()) / 2f,
				title.y + (landscape ? 11 : 24) - name.height() / 2f);
		PixelScene.align(name);
		scene.add(name);
		return name;
	}

	private float uiAlpha;

	public void updateFade() {
		float alpha = GameMath.gate(0f, uiAlpha, 1f);

		title.am = alpha;
		tagline.alpha(alpha);

		btnPlay.enable(alpha != 0);
		btnSandbox.enable(alpha != 0);
		btnCrawl.enable(alpha != 0);
		btnTowers.enable(alpha != 0);
		btnSupport.enable(alpha != 0);
		btnRankings.enable(alpha != 0);
		btnJournal.enable(alpha != 0);
		btnNews.enable(alpha != 0);
		btnChanges.enable(alpha != 0);
		btnSettings.enable(alpha != 0);
		btnAbout.enable(alpha != 0);

		btnPlay.alpha(alpha);
		btnSandbox.alpha(alpha);
		btnCrawl.alpha(alpha);
		btnTowers.alpha(alpha);
		btnSupport.alpha(alpha);
		btnRankings.alpha(alpha);
		btnJournal.alpha(alpha);
		btnNews.alpha(alpha);
		btnChanges.alpha(alpha);
		btnSettings.alpha(alpha);
		btnAbout.alpha(alpha);

		version.alpha(alpha);
		btnFade.icon().alpha(alpha);
		if (btnExit != null){
			btnExit.enable(alpha != 0);
			btnExit.icon().alpha(alpha);
		}

	}

	private static class NewsButton extends StyledButton {

		public NewsButton(Chrome.Type type, String label ){
			super(type, label);
			if (SPDSettings.news()) News.checkForNews();
		}

		int unreadCount = -1;

		@Override
		public void update() {
			super.update();

			if (unreadCount == -1 && News.articlesAvailable()){
				long lastRead = SPDSettings.newsLastRead();
				if (lastRead == 0){
					if (News.articles().get(0) != null) {
						SPDSettings.newsLastRead(News.articles().get(0).date.getTime());
					}
				} else {
					unreadCount = News.unreadArticles(new Date(SPDSettings.newsLastRead()));
					if (unreadCount > 0) {
						unreadCount = Math.min(unreadCount, 9);
						text(text() + "(" + unreadCount + ")");
					}
				}
			}

			if (unreadCount > 0){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			super.onClick();
			ShatteredPixelDungeon.switchNoFade( NewsScene.class );
		}
	}

	private static class ChangesButton extends StyledButton {

		public ChangesButton( Chrome.Type type, String label ){
			super(type, label);
			if (SPDSettings.updates()) Updates.checkForUpdate();
		}

		boolean updateShown = false;

		@Override
		public void update() {
			super.update();

			if (!updateShown && Updates.updateAvailable()){
				updateShown = true;
				text(Messages.get(TitleScene.class, "update"));
			}

			if (updateShown){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			if (Updates.updateAvailable()){
				AvailableUpdateData update = Updates.updateData();

				ShatteredPixelDungeon.scene().addToFront( new WndOptions(
						Icons.get(Icons.CHANGES),
						update.versionName == null ? Messages.get(this,"title") : Messages.get(this,"versioned_title", update.versionName),
						update.desc == null ? Messages.get(this,"desc") : update.desc,
						Messages.get(this,"update"),
						Messages.get(this,"changes")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							Updates.launchUpdate(Updates.updateData());
						} else if (index == 1){
							ChangesScene.changesSelected = 0;
							ShatteredPixelDungeon.switchNoFade( ChangesScene.class );
						}
					}
				});

			} else {
				ChangesScene.changesSelected = 0;
				ShatteredPixelDungeon.switchNoFade( ChangesScene.class );
			}
		}

	}

	private static class SettingsButton extends StyledButton {

		public SettingsButton( Chrome.Type type, String label ){
			super(type, label);
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				icon(Icons.get(Icons.LANGS));
				icon.hardlight(1.5f, 0, 0);
			} else {
				icon(Icons.get(Icons.PREFS));
			}
		}

		@Override
		public void update() {
			super.update();

			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				textColor(ColorMath.interpolate( 0xFFFFFF, CharSprite.NEGATIVE, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				WndSettings.last_index = 5;
			}
			ShatteredPixelDungeon.scene().add(new WndSettings());
		}
	}

	private static class SupportButton extends StyledButton{

		public SupportButton( Chrome.Type type, String label ){
			super(type, label);
			icon(Icons.get(Icons.GOLD));
			textColor(Window.TITLE_COLOR);
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade(SupporterScene.class);
		}
	}
}
