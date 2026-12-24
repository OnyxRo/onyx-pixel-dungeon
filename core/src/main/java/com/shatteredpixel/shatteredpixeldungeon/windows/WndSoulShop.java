/*
 * Smashed PD's soul shop. One row per ability, with its price and whether the wallet has bought it.
 * Opened from the Smashed Pixel Dungeon entry in the Game modes window.
 */
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.SmashedSouls;
import com.shatteredpixel.shatteredpixeldungeon.SoulStoneWallet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

public class WndSoulShop extends Window {

	private static final int WIDTH      = 120;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP        = 2;

	private RenderedTextBlock purse;

	private final java.util.ArrayList<RedButton> buttons = new java.util.ArrayList<>();
	private final java.util.ArrayList<SmashedSouls.Ability> abilities = new java.util.ArrayList<>();

	public WndSoulShop(){
		super();

		resize( WIDTH, 0 );

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight( TITLE_COLOR );
		title.maxWidth( WIDTH );
		title.setPos( (WIDTH - title.width()) / 2, 0 );
		PixelScene.align( title );
		add( title );

		purse = PixelScene.renderTextBlock( 6 );
		purse.text( Messages.get(this, "purse", SoulStoneWallet.soulStones) ); //has its height before the rows below are placed
		purse.maxWidth( WIDTH );
		purse.setPos( 0, title.bottom() + GAP );
		add( purse );

		float pos = purse.bottom() + 2*GAP;

		for (final SmashedSouls.Ability ability : SmashedSouls.Ability.values()){

			RenderedTextBlock desc = PixelScene.renderTextBlock( ability.desc(), 6 );
			desc.maxWidth( WIDTH );
			desc.setPos( 0, pos );
			add( desc );
			pos = desc.bottom() + GAP;

			final RedButton button = new RedButton( "" ){
				@Override
				protected void onClick() {
					if (SmashedSouls.buy( ability )){
						refresh();
					}
				}
			};
			button.setRect( 0, pos, WIDTH, BTN_HEIGHT );
			add( button );
			buttons.add( button );
			abilities.add( ability );
			pos = button.bottom() + 2*GAP;
		}

		resize( WIDTH, (int)pos );
		refresh();
	}

	private void refresh(){
		purse.text( Messages.get(this, "purse", SoulStoneWallet.soulStones) );
		for (int i = 0; i < buttons.size(); i++){
			SmashedSouls.Ability ability = abilities.get(i);
			RedButton button = buttons.get(i);
			if (SoulStoneWallet.unlocked( ability )){
				button.text( Messages.get(this, "bought", ability.title()) );
				button.enable( false );
			} else {
				button.text( Messages.get(this, "buy", ability.title(), ability.price()) );
				button.enable( SoulStoneWallet.soulStones >= ability.price() );
			}
		}
	}
}
