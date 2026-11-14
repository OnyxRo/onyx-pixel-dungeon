package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class HeavyDart extends TippedDart
{
	{
		image = ItemSpriteSheet.HEAVY_DART;
	}

	@Override
	public int max(int lvl)
	{
		return super.max(lvl) * 2;
	}
}
