package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//Ringed PD, a ring whose gem was pried off. It does nothing and is worn for looks.
//The slime with a ring drops the first one of a run.
public class OldRing extends RingedRing {

	{
		icon = ItemSpriteSheet.Icons.RING_WEALTH;
		buffClass = Oldring.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.RING_VOID;
	}

	@Override
	public String statsInfo() {
		return "";
	}

	@Override
	protected RingBuff buff() {
		return new Oldring();
	}

	public class Oldring extends RingedBuff {
	}
}
