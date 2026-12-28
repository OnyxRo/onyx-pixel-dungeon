package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EyeOfYendor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuEyeSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//The two endings of the talk inside Cthulhu's head. Leave him his eye and it sees you out, or put it out and take his place,
//which is the secret one. Either way the player can end the run here or go back and walk on
public class CthulhuEndScene extends PixelScene {

	private static final int WIDTH = 140, BTN_HEIGHT = 18;
	private static final float GAP = 8;

	private static boolean spared = true;

	{
		inGameScene = true;
	}

	/** Saves the game and shows one of the endings, true for the one where he lives. */
	public static void show( boolean lives ){
		spared = lives;
		Game.switchScene( CthulhuEndScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {}

			@Override
			public void afterCreate() {
				try {
					Dungeon.saveAll();
					Badges.saveGlobal();
				} catch (Exception e) {
					ShatteredPixelDungeon.reportException( e );
				}
			}
		} );
	}

	private RedButton btnEnd, btnStay;

	@Override
	public void create() {
		super.create();
		final String key = spared ? "spared_" : "secret_";

		RenderedTextBlock title = renderTextBlock( Messages.get( this, key + "title" ), 9 );
		title.hardlight( spared ? 0xFFE08A : 0xB98AF0 );
		add( title );
		RenderedTextBlock text = renderTextBlock( Messages.get( this, key + "text" ), 6 );
		text.maxWidth( landscape() ? WIDTH * 3 / 2 : WIDTH - 10 );
		add( text );
		Image eye = spared ? new ItemSprite( new EyeOfYendor() ) : new CthulhuEyeSprite();
		add( eye );

		btnEnd = new RedButton( Messages.get( this, key + "end" ) ){
			@Override
			protected void onClick() {
				end();
			}
		};
		btnEnd.setSize( WIDTH - 10, BTN_HEIGHT );
		add( btnEnd );
		btnStay = new RedButton( Messages.get( this, key + "stay" ) ){
			@Override
			protected void onClick() {
				onBackPressed();
			}
		};
		btnStay.setSize( WIDTH - 10, BTN_HEIGHT );
		add( btnStay );

		float cw = Camera.main.width, h = eye.height() + GAP + title.height() + GAP + text.height() + GAP + BTN_HEIGHT * 2 + 2;
		float y = Math.max( 2, (Camera.main.height - h) / 2 );
		eye.x = (cw - eye.width()) / 2;
		eye.y = y;
		align( eye );
		title.setPos( (cw - title.width()) / 2, eye.y + eye.height() + GAP );
		align( title );
		text.setPos( (cw - text.width()) / 2, title.bottom() + GAP );
		align( text );
		btnEnd.setPos( (cw - btnEnd.width()) / 2, text.bottom() + GAP );
		btnStay.setPos( btnEnd.left(), btnEnd.bottom() + 2 );

		new Flare( 8, 40 ).color( spared ? 0xFFDD88 : 0x7A20C8, true ).show( eye, 0 ).angularSpeed = 30;
		fadeIn();
	}

	/** The run ends here. */
	public void end(){
		btnEnd.enable( false );
		btnStay.enable( false );
		//the title screen's laser fight goes back there, it is never ranked
		if (com.shatteredpixel.shatteredpixeldungeon.LaserPractice.on()){
			Dungeon.deleteGame( GamesInProgress.curSlot, true );
			Game.switchScene( TitleScene.class );
			return;
		}
		Dungeon.win( spared ? EyeOfYendor.class : CthulhuEye.class );
		Dungeon.deleteGame( GamesInProgress.curSlot, true );
		Badges.saveGlobal();
		Game.switchScene( RankingsScene.class );
	}

	/** Back to the game, the run goes on. */
	public void stay(){
		onBackPressed();
	}

	@Override
	public void update() {
		super.update();
		com.shatteredpixel.shatteredpixeldungeon.Gallery.onGameFrame(); //the fight that plays itself pictures this too
	}

	@Override
	protected void onBackPressed() {
		if (!btnStay.active) return;
		btnEnd.enable( false );
		btnStay.enable( false );
		InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
		Game.switchScene( InterlevelScene.class );
	}
}
