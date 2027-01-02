package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

//magicling, the item button from Magic Ling's blacksmith window, the pac-man start window uses it
public class ItemButtonX extends Component {

	protected NinePatch bg;
	protected ItemSlot slot;

	public Item item = null;

	@Override
	protected void createChildren() {
		super.createChildren();

		bg = Chrome.get( Chrome.Type.RED_BUTTON);
		add( bg );

		slot = new ItemSlot() {
			@Override
			protected void onPointerDown() {
				bg.brightness( 1.2f );
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
			}
			@Override
			protected void onPointerUp() {
				bg.resetColor();
			}
			@Override
			protected void onClick() {
				ItemButtonX.this.onClick();
			}
		};
		slot.enable(true);
		add( slot );
	}

	protected void onClick() {}

	@Override
	protected void layout() {
		super.layout();

		bg.x = x;
		bg.y = y;
		bg.size( width, height );

		slot.setRect( x + 2, y + 2, width - 4, height - 4 );
	}

	public void item( Item item ) {
		slot.item( this.item = item );
	}

	public void clear(){
		slot.clear();
	}
}
