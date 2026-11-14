package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.EnticementGas;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class PotionOfEnticement extends Potion
{
	{
		icon = ItemSpriteSheet.Icons.POTION_SHROUDFOG;
		image = ItemSpriteSheet.POTION_MAGENTA;
		mustThrowPots.add(getClass()); //chancel, harmful, thrown by default

		if(isIdentified()) defaultAction = AC_THROW;
	}

	//outside the colour deck, so always known
	@Override
	public boolean isKnown()
	{
		return true;
	}

	@Override
	public void shatter(int cell)
	{
		if(Dungeon.level.heroFOV[cell])
			splash(cell);

		Dungeon.playAt(Assets.Sounds.SHATTER, cell);

		GameScene.add(Blob.seed(cell, 1000, EnticementGas.class));
	}

	@Override
	public void setKnown()
	{
		super.setKnown();
		if(isIdentified()) defaultAction = AC_THROW;
	}

	@Override
	public int value()
	{
		return isKnown() ? 30 * quantity : super.value();
	}
}
