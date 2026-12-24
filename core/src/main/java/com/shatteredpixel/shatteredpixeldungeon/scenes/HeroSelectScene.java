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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChallenges;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDifficulty;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHeroInfo;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class HeroSelectScene extends PixelScene {

	private Image background;
	private Image fadeLeft, fadeRight;
	private IconButton btnFade; //only on landscape

	//fading UI elements
	private RenderedTextBlock title;
	private ArrayList<StyledButton> heroBtns = new ArrayList<>();
	private static boolean gooShown = false; //lore, whether this screen was built for the Goo's story
	private RenderedTextBlock heroName; //only on landscape
	private RenderedTextBlock heroDesc; //only on landscape
	private StyledButton startBtn;
	private IconButton infoButton;
	private IconButton btnOptions;
	private GameOptions optionsPane;
	private IconButton btnExit;

	private RectF insets;

	private static boolean heroWasRandomized = true;
	private static boolean chalWasRandomized = false;

	@Override
	public void create() {
		super.create();

		Dungeon.hero = null;

		Badges.loadGlobal();
		Journal.loadGlobal();

		insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f/defaultZoom);

		float w = (Camera.main.width - insets.left - insets.right);
		float h = (Camera.main.height - insets.top - insets.bottom);

		background = new Image(TextureCache.createSolid(0xFF2d2f31), 0, 0, 800, 450){
			@Override
			public void update() {
				if (GamesInProgress.selectedClass != null) {
					if (rm > 1f) {
						rm -= Game.elapsed;
						gm = bm = rm;
					} else {
						rm = gm = bm = 1;
					}
				}
			}
		};
		background.scale.set(Camera.main.height/background.height);

		background.x = (Camera.main.width - background.width())/2f;
		background.y = (Camera.main.height - background.height())/2f;
		PixelScene.align(background);
		add(background);

		fadeLeft = new Image(TextureCache.createGradient(0xFF000000, 0xFF000000, 0x00000000));
		fadeLeft.x = background.x-2;
		fadeLeft.scale.set(3, background.height());
		add(fadeLeft);

		fadeRight = new Image(fadeLeft);
		fadeRight.x = background.x + background.width() + 2;
		fadeRight.y = background.y + background.height();
		fadeRight.angle = 180;
		add(fadeRight);

		title = PixelScene.renderTextBlock(Messages.get(this, "title"), 12);
		title.hardlight(Window.TITLE_COLOR);
		PixelScene.align(title);
		add(title);

		startBtn = new StyledButton(Chrome.Type.GREY_BUTTON_TR, ""){
			@Override
			protected void onClick() {
				super.onClick();

				if (GamesInProgress.selectedClass == null) return;

				//a boss crawl asks how many of the bosses to fight first, and the window starts the run
				if (Dungeon.bossCrawl){
					ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndCrawlDifficulty());
					return;
				}
				//tower defense goes on to its level select screen, which starts the run
				if (com.shatteredpixel.shatteredpixeldungeon.TowerDefense.active){
					ShatteredPixelDungeon.switchScene(com.shatteredpixel.shatteredpixeldungeon.scenes.TowerLevelSelectScene.class);
					return;
				}

				startRun();
			}
		};
		
		startBtn.icon(Icons.get(Icons.ENTER));
		startBtn.setSize(80, 21);
		startBtn.textColor(Window.TITLE_COLOR);
		add(startBtn);
		startBtn.visible = startBtn.active = false;

		infoButton = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				HeroClass cls = GamesInProgress.selectedClass;
				if (cls != null) {
					Window info = new WndHeroInfo(GamesInProgress.selectedClass);
					if (landscape()) {
						info.offset((int)(w / 6), 0);
					}
					ShatteredPixelDungeon.scene().addToFront(info);
				}
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}
		};
		infoButton.visible = infoButton.active = false;
		infoButton.setSize(20, 21);
		add(infoButton);

		for (HeroClass cl : HeroClass.values()){
			//mod heroes stay hidden until Yog is beaten in a copy from GitHub
			if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()
					&& !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.isShatteredHero(cl)) continue;
			if (com.shatteredpixel.shatteredpixeldungeon.BlueArchiveModes.hides(cl)) continue; //bluearchive, students only
			if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on() && cl != HeroClass.WARRIOR) continue; //lore, in the Goo's story you are the Goo, one button only
			HeroBtn button = new HeroBtn(cl);
			add(button);
			heroBtns.add(button);
		}

		optionsPane = new GameOptions();
		optionsPane.visible = optionsPane.active = false;
		optionsPane.layout();
		add(optionsPane);

		btnOptions = new IconButton(Icons.get(Icons.PREFS)){
			@Override
			protected void onClick() {
				super.onClick();
				optionsPane.visible = !optionsPane.visible;
				optionsPane.active = !optionsPane.active;
				showInfo();
			}

			@Override
			protected void onPointerDown() {
				super.onPointerDown();
			}

			@Override
			protected void onPointerUp() {
				updateOptionsColor();
			}

			@Override
			protected String hoverText() {
				return Messages.get(HeroSelectScene.class, "options");
			}
		};
		updateOptionsColor();
		btnOptions.visible = false;

		if(!SPDSettings.intro()){
			add(btnOptions);
		}

		if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug() && !Dungeon.sandbox){
			Dungeon.challenges = 0;
			SPDSettings.challenges(0);
			Dungeon.sins = 0;
			SPDSettings.sins(0);
			SPDSettings.customSeed("");
		}

		if (landscape()){
			//the heroes fill the left side on their own. The hero's text, Start, info and settings sit at the bottom
			//right, over the art, so the grid can use the whole height and never runs into them
			float top = insets.top + 4;
			float gridTop = top + title.height() + 4;
			float gridH = insets.top + h - 4 - gridTop;

			//the largest buttons that fit every hero in the height without taking over half the width
			int size = HeroBtn.MIN_WIDTH;
			int cols;
			while (true){
				int fitRows = Math.max(1, (int)((gridH + 1) / (size + 1)));
				cols = Math.max(1, (int)Math.ceil(heroBtns.size()/(float)fitRows));
				if (cols * (size + 1) <= w * 0.5f || size <= 14) break;
				size--;
			}
			//with room to spare, spread out over a third of the screen instead of standing in one tall column
			cols = Math.max(cols, Math.min(heroBtns.size(), (int)((w/3f - 8) / (size + 1))));
			int rows = (int)Math.ceil(heroBtns.size()/(float)cols);
			int btnWidth = size, btnHeight = size;
			if (rows <= 2){
				btnWidth = (int)Math.min(HeroBtn.MIN_WIDTH + 15, (Math.max(100, w/3f) - 8) / cols - 1);
				btnHeight = HeroBtn.HEIGHT + 6;
			}

			leftArea = Math.max(Math.max(100, w/3f), cols * (btnWidth + 1) + 8);
			float spare = Math.max(0, gridH - (rows * (btnHeight + 1) - 1));
			top += Math.min(spare / 2f, h / 6f);
			title.setPos(insets.left + (leftArea - title.width())/2f, top);
			align(title);
			gridTop = title.bottom() + 4;

			for (int i = 0; i < heroBtns.size(); i++){
				int row = i / cols;
				int inRow = Math.min(cols, heroBtns.size() - row*cols);
				float rowX = insets.left + (leftArea - btnWidth * inRow - (inRow-1))/2f;
				StyledButton button = heroBtns.get(i);
				button.setRect(rowX + (i % cols) * (btnWidth+1), gridTop + row * (btnHeight+1), btnWidth, btnHeight);
				align(button);
			}

			infoBack = new ColorBlock(1, 1, 0xFF000000);
			infoBack.visible = false;
			add(infoBack);

			heroName = renderTextBlock(9);
			add(heroName);

			heroDesc = renderTextBlock(6);
			heroDesc.align(RenderedTextBlock.CENTER_ALIGN);
			add(heroDesc);

			for (Gizmo g : new Gizmo[]{startBtn, infoButton}) bringToFront(g);

			startBtn.text(Messages.titleCase(Messages.get(this, "start")));
			startBtn.setSize(startBtn.reqWidth()+8, 21);
			btnFade = new IconButton(Icons.CHEVRON.get()){
				@Override
				protected void onClick() {
					enable(false);
					parent.add(new Tweener(parent, 0.5f) {
						@Override
						protected void updateValues(float progress) {
							uiAlpha = 1 - progress;
							updateFade();
						}
					});
				}
			};
			btnFade.icon().originToCenter();
			btnFade.icon().angle = 270f;
			btnFade.visible = btnFade.active = false;
			btnFade.setSize(20, 21);
			add(btnFade);
			btnOptions.setSize(20, 21);
			if (btnOptions.parent != null) bringToFront(btnOptions);
			bringToFront(optionsPane);
			placeInfo();
		} else {
			background.visible = false;

			int btnWidth = HeroBtn.MIN_WIDTH;

			//rows along the bottom, as many as needed so every class fits
			int cols = Math.max(1, Math.min(heroBtns.size(), (int)(w / btnWidth)));
			int rows = (int)Math.ceil(heroBtns.size()/(float)cols);
			cols = (int)Math.ceil(heroBtns.size()/(float)rows);
			float spare = w - btnWidth * cols;
			if (spare > 0) {
				btnWidth += Math.min(spare / cols, 15);
			}
			float bottomY = insets.top + h - HeroBtn.HEIGHT + 3;

			for (int i = 0; i < heroBtns.size(); i++) {
				int row = i / cols;
				int inRow = Math.min(cols, heroBtns.size() - row*cols);
				float rowX = insets.left + (w - btnWidth * inRow) / 2f;
				float rowY = bottomY - (rows - 1 - row) * HeroBtn.HEIGHT;
				float rowH = row == rows-1 ? HeroBtn.HEIGHT + insets.bottom : HeroBtn.HEIGHT;
				heroBtns.get(i).setRect(rowX + (i % cols) * btnWidth, rowY, btnWidth, rowH);
			}

			//add a darkening bar along bottom
			if (insets.bottom > 0){
				SkinnedBlock bar = new SkinnedBlock(Camera.main.width, insets.bottom, TextureCache.createSolid(0xAA000000));
				bar.y = h + insets.top;
				add(bar);

				PointerArea blocker = new PointerArea(0, Camera.main.width - insets.bottom, Camera.main.width, insets.bottom);
				add(blocker);
			}

			title.setPos(insets.left + (w - title.width()) / 2f, heroBtns.get(0).top() - 3 - title.height() - 4);

			btnOptions.setRect(heroBtns.get(0).left() + 16, Camera.main.height-HeroBtn.HEIGHT-16, 20, 21);
			optionsPane.setPos(heroBtns.get(0).left(), 0);
		}

		btnExit = new ExitButton();
		int ofs = PixelScene.landscape() ? 0 : 4;
		btnExit.setPos( Camera.main.width - btnExit.width() - ofs, ofs );
		add( btnExit );
		btnExit.visible = btnExit.active = !SPDSettings.intro();

		PointerArea fadeResetter = new PointerArea(0, 0, Camera.main.width, Camera.main.height){
			@Override
			public boolean onSignal(PointerEvent event) {
				if (event != null && event.type == PointerEvent.Type.UP){
					if (uiAlpha == 0 && landscape()){
						parent.add(new Tweener(parent, 0.5f) {
							@Override
							protected void updateValues(float progress) {
								uiAlpha = progress;
								updateFade();
							}

							@Override
							protected void onComplete() {
								resetFade();
							}
						});
					} else {
						resetFade();
					}
				}
				return false;
			}
		};
		add(fadeResetter);
		resetFade();

		if (GamesInProgress.selectedClass != null && !GamesInProgress.selectedClass.isUnlocked()){
			GamesInProgress.selectedClass = null;
		}
		gooShown = com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on();
		if (gooShown) GamesInProgress.selectedClass = HeroClass.WARRIOR; //lore, the Goo is picked already
		if (GamesInProgress.selectedClass != null){
			setSelectedHero(GamesInProgress.selectedClass);
		}

		if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		fadeIn();

	}

	private void updateOptionsColor(){
		if (!SPDSettings.customSeed().isEmpty()){
			btnOptions.icon().hardlight(1f, 1.5f, 0.67f);
		} else if (!Dungeon.chosenMods.isEmpty() || com.shatteredpixel.shatteredpixeldungeon.GameModes.count() > 0){
			btnOptions.icon().hardlight(0.67f, 1f, 1.5f);
		} else if (SPDSettings.challenges() != 0 || SPDSettings.difficulty() != 2 || SPDSettings.sins() != 0){
			btnOptions.icon().hardlight(2f, 1.33f, 0.5f);
		} else {
			btnOptions.icon().resetColor();
		}
		//heroes that already beat what this run is set up for are gold
		for (StyledButton b : heroBtns) b.gold(com.shatteredpixel.shatteredpixeldungeon.ModeWins.hero(((HeroBtn) b).cl));
	}

	private float leftArea = 100; //how much of the left side the heroes take, landscape only
	private ColorBlock infoBack; //darkens the art behind the hero's text, landscape only

	//the settings list opens over the hero's text, so the text steps aside while it is up (landscape only)
	private void showInfo(){
		if (!landscape() || GamesInProgress.selectedClass == null) return;
		boolean show = !optionsPane.visible;
		heroName.visible = heroDesc.visible = infoBack.visible = show;
		infoButton.visible = infoButton.active = show && !com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on(); //lore, the Warrior's info means nothing for the Goo
	}

	//the hero's name, info, text and the Start row, stacked up from the bottom right corner (landscape only)
	private void placeInfo(){
		float right = Camera.main.width - insets.right - 4;
		float bottom = Camera.main.height - insets.bottom - 4;
		float room = right - insets.left - leftArea - 4;
		float panelW = Math.min(room, 150);

		//long descriptions widen the panel first, so it never climbs over the exit button
		heroDesc.maxWidth((int)panelW - 10);
		while (bottom - 21 - 4 - heroDesc.height() - 24 < insets.top + 24 && panelW < room){
			panelW = Math.min(room, panelW + 20);
			heroDesc.maxWidth((int)panelW - 10);
		}
		float left = right - panelW;

		float rowW = btnFade.width() + startBtn.width() + btnOptions.width();
		btnFade.setPos(left + (panelW - rowW)/2f, bottom - 23);
		align(btnFade);
		startBtn.setPos(btnFade.right(), btnFade.top());
		align(startBtn);
		btnOptions.setPos(startBtn.right(), btnFade.top());

		heroDesc.setPos(left + (panelW - heroDesc.width())/2f, btnFade.top() - 4 - heroDesc.height());
		align(heroDesc);

		float nameW = heroName.width() + infoButton.width();
		heroName.setPos(left + (panelW - nameW)/2f, heroDesc.top() - 6 - heroName.height());
		align(heroName);
		infoButton.setPos(heroName.right(), heroName.top() + (heroName.height() - infoButton.height())/2f);
		align(infoButton);

		infoBack.x = left;
		infoBack.y = heroName.top() - 6;
		infoBack.size(panelW, bottom - infoBack.y);

		optionsPane.setPos(Math.min(btnOptions.left(), right - optionsPane.width()),
				Math.max(insets.top + 2, btnOptions.top() - optionsPane.height() - 2));
		align(optionsPane);
	}

	//for the screenshot tour
	public void galleryOptions(){
		optionsPane.visible = optionsPane.active = true;
		showInfo();
		resetFade();
	}

	//for the screenshot tour
	public void gallerySelect(HeroClass cl){
		setSelectedHero(cl);
	}

	private void setSelectedHero(HeroClass cl){
		GamesInProgress.selectedClass = cl;
		GamesInProgress.randomizedClass = false;

		try {
			//loading these big jpgs fails sometimes, so we have a catch for it
			background.texture(cl.splashArt());
		} catch (Exception e){
			Game.reportException(e);
			background.texture(TextureCache.createSolid(0xFF2d2f31));
			background.frame(0, 0, 800, 450);
		}
		if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on()){ //lore, no Warrior art behind the Goo
			background.texture(TextureCache.createSolid(0xFF1E2A1C));
			background.frame(0, 0, 800, 450);
		}
		background.visible = true;
		background.hardlight(1.5f,1.5f,1.5f);

		if (landscape()) {
			heroName.text(Messages.titleCase(cl.title()));
			heroName.hardlight(Window.TITLE_COLOR);
			heroDesc.text(cl.shortDesc());
			if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on()){ //lore
				heroName.text(Messages.get(com.shatteredpixel.shatteredpixeldungeon.LoreGoo.class, "hero_name"));
				heroDesc.text(Messages.get(com.shatteredpixel.shatteredpixeldungeon.LoreGoo.class, "hero_desc"));
			}
			btnFade.visible = btnFade.active = true;

			startBtn.visible = startBtn.active = true;

			infoButton.visible = infoButton.active = !com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on(); //lore, the Warrior's info means nothing for the Goo
			placeInfo();
			showInfo();

			btnOptions.visible = btnOptions.active = !SPDSettings.intro();

		} else {
			title.visible = false;

			startBtn.visible = startBtn.active = true;
			startBtn.text(com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on() ? Messages.get(com.shatteredpixel.shatteredpixeldungeon.LoreGoo.class, "hero_name") : Messages.titleCase(cl.title())); //lore
			startBtn.setSize(startBtn.reqWidth() + 8, 21);

			startBtn.setPos((Camera.main.width - startBtn.width())/2f, (heroBtns.get(0).top() - 1 - startBtn.height()));
			PixelScene.align(startBtn);

			infoButton.visible = infoButton.active = !com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on(); //lore
			infoButton.setPos(startBtn.right(), startBtn.top());

			btnOptions.visible = btnOptions.active = !SPDSettings.intro();
			btnOptions.setPos(startBtn.left()-btnOptions.width(), startBtn.top());

			optionsPane.setPos(heroBtns.get(0).left(), startBtn.top() - optionsPane.height() - 2);
			align(optionsPane);
		}

		updateOptionsColor();
	}

	private float uiAlpha;

	@Override
	public void update() {
		super.update();
		com.shatteredpixel.shatteredpixeldungeon.Gallery.onHeroSelect(this);
		if (SPDSettings.intro() && Rankings.INSTANCE.totalNumber > 0){
			SPDSettings.intro(false);
		}
		btnExit.visible = btnExit.active = !SPDSettings.intro();
		//do not fade when a window is open
		for (Object v : members){
			if (v instanceof Window) resetFade();
		}
		if (!PixelScene.landscape() && GamesInProgress.selectedClass != null) {
			if (uiAlpha > 0f){
				uiAlpha -= Game.elapsed/4f;
			}
			updateFade();
		}
	}

	private void updateFade(){
		float alpha = GameMath.gate(0f, uiAlpha, 1f);
		title.alpha(alpha);
		for (StyledButton b : heroBtns){
			b.enable(alpha != 0);
			b.alpha(alpha);
		}
		if (heroName != null){
			heroName.alpha(alpha);
			heroDesc.alpha(alpha);
			btnFade.enable(alpha != 0);
			btnFade.icon().alpha(alpha);
		}
		startBtn.enable(alpha != 0);
		startBtn.alpha(alpha);
		btnExit.enable(btnExit.visible && alpha != 0);
		btnExit.icon().alpha(alpha);
		optionsPane.active = optionsPane.visible && alpha != 0;
		optionsPane.alpha(alpha);
		btnOptions.enable(alpha != 0);
		btnOptions.icon().alpha(alpha);
		infoButton.enable(alpha != 0);
		infoButton.icon().alpha(alpha);

		if (landscape()){

			int w = (int)(Camera.main.width - insets.left - insets.right);

			background.x = insets.left + (w - background.width())/2f;

			background.x += (leftArea/2f)*alpha;

			//the dark side reaches as far as the heroes do
			float fadeLeftScale = 47 * Math.max(1f, leftArea/115f) * (leftArea - (background.x - insets.left))/leftArea;
			infoBack.am = 0.6f * alpha;
			fadeLeft.scale.x = 3 + Math.max(fadeLeftScale, 0)*alpha;
			fadeLeft.x = background.x-4;
			fadeRight.x = background.x + background.width() + 4;
		}

		fadeLeft.x = background.x-5;
		fadeRight.x = background.x + background.width() + 5;

		fadeLeft.visible = background.x > 0 || (alpha > 0 && landscape());
		fadeRight.visible = background.x + background.width() < Camera.main.width;
	}

	private void resetFade(){
		//starts fading after 4 seconds, fades over 4 seconds.
		uiAlpha = 2f;
		updateFade();
	}

	@Override
	protected void onBackPressed() {
		if (btnExit.active){
			ShatteredPixelDungeon.switchScene(TitleScene.class);
		} else {
			super.onBackPressed();
		}
	}

	private class HeroBtn extends StyledButton {

		private HeroClass cl;

		private static final int MIN_WIDTH = 20;
		private static final int HEIGHT = 24;

		HeroBtn ( HeroClass cl ){
			super(Chrome.Type.GREY_BUTTON_TR, "");

			this.cl = cl;

			icon(cl.selectIcon());
			if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on()) icon(com.shatteredpixel.shatteredpixeldungeon.LoreGoo.selectIcon()); //lore, the Goo's own picture

		}

		@Override
		public void update() {
			super.update();
			if (cl != GamesInProgress.selectedClass){
				if (!cl.isUnlocked()){
					icon.brightness(0.1f);
				} else {
					icon.brightness(0.6f);
				}
			} else {
				icon.brightness(1f);
			}
		}

		@Override
		protected void onClick() {
			super.onClick();

			if( !cl.isUnlocked() ){
				ShatteredPixelDungeon.scene().addToFront( new WndMessage(cl.unlockMsg()));
			} else if (GamesInProgress.selectedClass == cl) {
				Window w = new WndHeroInfo(cl);
				if (landscape()){
					w.offset(Camera.main.width/6, 0);
				}
				ShatteredPixelDungeon.scene().addToFront(w);
			} else {
				setSelectedHero(cl);
			}
		}

		@Override
		protected void layout() {
			super.layout();
			icon.scale.set(1);
			if (height > 0 && height < icon.height() + 2) {
				icon.scale.set((height - 2) / icon.height);
				icon.x = x + (width - icon.width()) / 2f;
				icon.y = y + (height - icon.height()) / 2f;
				PixelScene.align(icon);
			}
			//if we're super tall (i.e. rendering into display inset) then put hero at the top
			if (height > 30) {
				icon.y = y + (HEIGHT - icon.height()) / 2f;
			}
		}
	}

	private class GameOptions extends Component {

		private NinePatch bg;

		private ArrayList<StyledButton> buttons;
		private ArrayList<ColorBlock> spacers;

		protected StyledButton challengeButton;
		protected StyledButton difficultyButton;
		protected StyledButton sinButton;

		@Override
		protected void createChildren() {

			bg = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
			add(bg);

			buttons = new ArrayList<>();
			spacers = new ArrayList<>();
			StyledButton seedButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "custom_seed"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug() && !Dungeon.sandbox){
						ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.SEED),
								Messages.get(HeroSelectScene.class, "custom_seed"),
								Messages.get(HeroSelectScene.class, "custom_seed_nowin"))
						);
						return;
					}

					String existingSeedtext = SPDSettings.customSeed();
					ShatteredPixelDungeon.scene().addToFront( new WndTextInput(Messages.get(HeroSelectScene.class, "custom_seed_title"),
							Messages.get(HeroSelectScene.class, "custom_seed_desc"),
							existingSeedtext,
							20,
							false,
							Messages.get(HeroSelectScene.class, "custom_seed_set"),
							Messages.get(HeroSelectScene.class, "custom_seed_clear")){
						@Override
						public void onSelect(boolean positive, String text) {
							text = DungeonSeed.formatText(text);
							long seed = DungeonSeed.convertFromText(text);

							if (positive && seed != -1){

								for (GamesInProgress.Info info : GamesInProgress.checkAll()){
									if (info.customSeed.isEmpty() && info.seed == seed){
										SPDSettings.customSeed("");
										icon.resetColor();
										ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(HeroSelectScene.class, "custom_seed_duplicate")));
										return;
									}
								}

								SPDSettings.customSeed(text);
								icon.hardlight(1f, 1.5f, 0.67f);
							} else {
								SPDSettings.customSeed("");
								icon.resetColor();
							}
							updateOptionsColor();
						}
					});
				}
			};
			seedButton.leftJustify = true;
			seedButton.icon(Icons.get(Icons.SEED));
			if (!SPDSettings.customSeed().isEmpty()) seedButton.icon().hardlight(1f, 1.5f, 0.67f);;
			buttons.add(seedButton);
			add(seedButton);

			StyledButton dailyButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "daily"), 6){

				private static final long SECOND = 1000;
				private static final long MINUTE = 60 * SECOND;
				private static final long HOUR = 60 * MINUTE;
				private static final long DAY = 24 * HOUR;

				@Override
				protected void onClick() {
					super.onClick();

					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug() && !Dungeon.sandbox){
						ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.CALENDAR),
								Messages.get(HeroSelectScene.class, "daily"),
								Messages.get(HeroSelectScene.class, "daily_nowin"))
						);
						return;
					}

					long diff = (SPDSettings.lastDaily() + DAY) - Game.realTime;
					if (diff > 24*HOUR){
						ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(HeroSelectScene.class, "daily_unavailable_long", (diff / DAY)+1)));
						return;
					}

					for (GamesInProgress.Info game : GamesInProgress.checkAll()){
						if (game.daily){
							ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(HeroSelectScene.class, "daily_existing")));
							return;
						}
					}

					Image icon = Icons.get(Icons.CALENDAR);
					if (diff <= 0)  icon.hardlight(0.5f, 1f, 2f);
					else            icon.hardlight(1f, 0.5f, 2f);
					ShatteredPixelDungeon.scene().addToFront(new WndOptions(
							icon,
							Messages.get(HeroSelectScene.class, "daily"),
							diff > 0 ?
								Messages.get(HeroSelectScene.class, "daily_repeat") :
								Messages.get(HeroSelectScene.class, "daily_desc"),
							Messages.get(HeroSelectScene.class, "daily_yes"),
							Messages.get(HeroSelectScene.class, "daily_no")){
						@Override
						protected void onSelect(int index) {
							if (index == 0){
								if (diff <= 0) {
									long time = Game.realTime - (Game.realTime % DAY);

									//earliest possible daily for v4.0 is Apr 01 2026
									//which is 20,544 days after Jan 1 1970
									time = Math.max(time, 20_544 * DAY);

									SPDSettings.lastDaily(time);
									Dungeon.dailyReplay = false;
								} else {
									Dungeon.dailyReplay = true;
								}

								Dungeon.hero = null;
								Dungeon.daily = true;
								Dungeon.initSeed();
								ActionIndicator.clearAction();
								InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

								Game.switchScene( InterlevelScene.class );
							}
						}
					});
				}

				private long timeToUpdate = 0;

				private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.ROOT);
				{
					dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
				}

				@Override
				public void update() {
					super.update();

					if (Game.realTime > timeToUpdate && visible){
						long diff = (SPDSettings.lastDaily() + DAY) - Game.realTime;

						if (diff > 0){
							if (diff > 30*HOUR){
								text("30:00:00+");
							} else {
								text(dateFormat.format(new Date(diff)));
							}
							timeToUpdate = Game.realTime + SECOND;
						} else {
							text(Messages.get(HeroSelectScene.class, "daily"));
							timeToUpdate = Long.MAX_VALUE;
						}
					}

				}
			};
			dailyButton.leftJustify = true;
			dailyButton.icon(Icons.get(Icons.CALENDAR));
			add(dailyButton);
			buttons.add(dailyButton);

			challengeButton = new StyledButton(Chrome.Type.BLANK, Messages.get(WndChallenges.class, "title"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug() && !Dungeon.sandbox){
						ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.CHALLENGE_GREY),
								Messages.get(WndChallenges.class, "title"),
								Messages.get(HeroSelectScene.class, "challenges_nowin")
						));
						return;
					}

					ShatteredPixelDungeon.scene().addToFront(new WndChallenges(SPDSettings.challenges(), true) {
						public void onBackPressed() {
							super.onBackPressed();
							icon(Icons.get(SPDSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
							updateOptionsColor();
						}
					} );
				}
			};
			challengeButton.leftJustify = true;
			challengeButton.icon(Icons.get(SPDSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
			add(challengeButton);
			buttons.add(challengeButton);

			//Matt Edition, the Seven Sins
			sinButton = new StyledButton(Chrome.Type.BLANK, Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndSins.class, "title"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !DeviceCompat.isDebug() && !Dungeon.sandbox){
						ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.SIN_GREY),
								Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndSins.class, "title"),
								Messages.get(HeroSelectScene.class, "challenges_nowin")
						));
						return;
					}

					ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndSins(SPDSettings.sins(), true) {
						public void onBackPressed() {
							super.onBackPressed();
							icon(Icons.get(SPDSettings.sins() > 0 ? Icons.SIN_COLOR : Icons.SIN_GREY));
							updateOptionsColor();
						}
					} );
				}
			};
			sinButton.leftJustify = true;
			sinButton.icon(Icons.get(SPDSettings.sins() > 0 ? Icons.SIN_COLOR : Icons.SIN_GREY));
			//mod options stay hidden until Yog is beaten in a copy from GitHub
			if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) { add(sinButton); buttons.add(sinButton); }

			//Pixel Dungeon Reforged, easy, medium, hard or impossible
			difficultyButton = new StyledButton(Chrome.Type.BLANK, Messages.get(WndDifficulty.class, "difficulty"), 6){
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront(new WndDifficulty(SPDSettings.difficulty(), true, new WndDifficulty.Listener() {
						@Override
						public void onDifficultyChanged() {
							difficultyButton.icon(WndDifficulty.iconFor(SPDSettings.difficulty()));
							updateOptionsColor();
						}
					}));
				}
			};
			difficultyButton.leftJustify = true;
			difficultyButton.icon(WndDifficulty.iconFor(SPDSettings.difficulty()));
			//mod options stay hidden until Yog is beaten in a copy from GitHub
			if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) { add(difficultyButton); buttons.add(difficultyButton); }

			//every mod shuffled floor by floor, or only the mods picked here
			final StyledButton modeButton = new StyledButton(Chrome.Type.BLANK, com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseMods.label(), 6){
				@Override
				protected void onClick() {
					final StyledButton self = this;
					ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseMods(
							new com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseMods.Listener() {
						@Override
						public void onChanged() {
							self.text(com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseMods.label());
							updateOptionsColor();
						}
					}));
				}
			};
			modeButton.leftJustify = true;
			modeButton.icon(Icons.get(Icons.STAIRS));
			//mod options stay hidden until Yog is beaten in a copy from GitHub
			if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) { add(modeButton); buttons.add(modeButton); }

			//game modes from Half PD, Even Shorter PD, Radar, Custom PD and Too Cruel PD
			final StyledButton gameModesButton = new StyledButton(Chrome.Type.BLANK, com.shatteredpixel.shatteredpixeldungeon.windows.WndGameModes.label(), 6){
				@Override
				protected void onClick() {
					final StyledButton self = this;
					ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndGameModes(
							new com.shatteredpixel.shatteredpixeldungeon.windows.WndGameModes.Listener() {
						@Override
						public void onChanged() {
							self.text(com.shatteredpixel.shatteredpixeldungeon.windows.WndGameModes.label());
							updateOptionsColor();
							if (com.shatteredpixel.shatteredpixeldungeon.BlueArchiveModes.rosterChanged()) ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class); //bluearchive
							else if (gooShown != com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on()) ShatteredPixelDungeon.switchNoFade(HeroSelectScene.class); //lore, the Goo's story turned on or off
						}
					}));
				}
			};
			gameModesButton.leftJustify = true;
			gameModesButton.icon(Icons.get(Icons.CHALLENGE_GREY));
			//mod options stay hidden until Yog is beaten in a copy from GitHub
			if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) { add(gameModesButton); buttons.add(gameModesButton); }

			int unlockedCount = 0;
			for (HeroClass cls : HeroClass.values()){
				if (cls.isUnlocked()) unlockedCount++;
			}

			if (unlockedCount >= 2) {
				StyledButton randomButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "randomize"), 6) {
					@Override
					protected void onClick() {

						if (Badges.isUnlocked(Badges.Badge.VICTORY) || DeviceCompat.isDebug() || Dungeon.sandbox){
							ShatteredPixelDungeon.scene().addToFront(new WndRandomize());
						} else {

							HeroClass randomCls;
							do {
								randomCls = Random.oneOf(HeroClass.values());
							} while (!randomCls.isUnlocked());
							setSelectedHero(randomCls);
							GamesInProgress.randomizedClass = true;
						}
					}
				};
				randomButton.leftJustify = true;
				randomButton.icon(Icons.SHUFFLE.get());
				buttons.add(randomButton);
				add(randomButton);
			}

			for (int i = 1; i < buttons.size(); i++){
				ColorBlock spc = new ColorBlock(1, 1, 0xFF000000);
				add(spc);
				spacers.add(spc);
			}
		}


		private class WndRandomize extends Window {

			CheckBox chkHero;
			CheckBox chkChals;
			OptionSlider optChals;

			public WndRandomize(){
				super();

				chkHero = new CheckBox(Messages.get(HeroSelectScene.class, "randomize_hero")){
					@Override
					public void checked(boolean value) {
						super.checked(value);
						heroWasRandomized = value;
					}
				};
				chkHero.setRect(0, 0, 120, 16);
				chkHero.checked(heroWasRandomized);
				add(chkHero);

				chkChals = new CheckBox(Messages.get(HeroSelectScene.class, "randomize_chals")){
					@Override
					public void checked(boolean value) {
						super.checked(value);
						optChals.enable(value);
						chalWasRandomized = value;
					}
				};
				chkChals.setRect(0, 20, 120, 16);
				add(chkChals);

				int max = Challenges.MAX_CHALS;
				optChals = new OptionSlider(Messages.get(HeroSelectScene.class, "randomize_chals_title"), "0", Integer.toString(max), 0, max) {
					@Override
					protected void onChange() {
						//do nothing immediately
					}
				};
				optChals.enable(false);
				optChals.setSelectedValue(Challenges.activeChallenges(SPDSettings.challenges()));
				optChals.setRect(0, 38, 120, 22);
				add(optChals);

				chkChals.checked(chalWasRandomized);

				RedButton btnCancel = new RedButton(Messages.get(HeroSelectScene.class, "randomize_cancel")){
					@Override
					protected void onClick() {
						super.onClick();
						hide();
					}
				};
				btnCancel.setRect(61, 64, 60, 16);
				add(btnCancel);

				RedButton btnConfirm = new RedButton(Messages.get(HeroSelectScene.class, "randomize_confirm")){
					@Override
					protected void onClick() {
						super.onClick();
						hide();

						if (chkChals.checked()){
							int chals = optChals.getSelectedValue();
							ArrayList<Integer> chalMasks = new ArrayList<>();
							for (int i = 0; i < Challenges.MAX_CHALS; i++){
								if ((1 << i) == Challenges.REARRANGED_HEROES) continue; //rearranged, an option rather than a challenge
								if ((1 << i) == Challenges.POLISHED_CHANGES) continue; //polished, an option too
								chalMasks.add((int)Math.pow(2, i));
							}
							Random.shuffle(chalMasks);
							int mask = 0;
							for (int i = 0; i < chals; i++){
								mask += chalMasks.remove(0);
							}
							SPDSettings.challenges(mask);
							challengeButton.icon(Icons.get(SPDSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
							ShatteredPixelDungeon.scene().addToFront(new WndChallenges(mask, false));
						}

						if (chkHero.checked()){
							HeroClass randomCls;
							do {
								randomCls = Random.oneOf(HeroClass.values());
							} while (!randomCls.isUnlocked());
							setSelectedHero(randomCls);
							GamesInProgress.randomizedClass = true;
						} else {
							setSelectedHero(GamesInProgress.selectedClass);
						}
					}
				};
				btnConfirm.setRect(0, 64, 60, 16);
				add(btnConfirm);

				resize(120, (int)btnConfirm.bottom());

			}

		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;

			int width = 0;
			for (StyledButton btn : buttons){
				if (width < btn.reqWidth()) width = (int)btn.reqWidth();
			}
			width += bg.marginHor();

			int top = (int)y + bg.marginTop() - 1;
			int i = 0;
			for (StyledButton btn : buttons){
				btn.setRect(x+bg.marginLeft(), top, width - bg.marginHor(), 16);
				top = (int)btn.bottom();
				if (i < spacers.size()) {
					spacers.get(i).size(btn.width(), 1);
					spacers.get(i).x = btn.left();
					spacers.get(i).y = PixelScene.align(btn.bottom()-0.5f);
					i++;
				}
			}

			this.width = width;
			this.height = top+bg.marginBottom()-y-1;
			bg.size(this.width, this.height);

		}

		private void alpha( float value ){
			bg.alpha(value);

			for (StyledButton btn : buttons){
				btn.alpha(value);
			}

			for (ColorBlock spc : spacers){
				spc.alpha(value);
			}
		}
	}


	/** Starts the run with the hero picked, after the boss crawl's difficulty when there is one. */
	public static void startRun(){
		//radar, try seeds until one holds the items asked for
		if (SPDSettings.customSeed().isEmpty() && com.shatteredpixel.shatteredpixeldungeon.RadarSearch.hasRequirements()){
			ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndRadarSearch());
			return;
		}

		Dungeon.hero = null;
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.initSeed();
		ActionIndicator.clearAction();
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

		Game.switchScene( InterlevelScene.class );
	}
}
