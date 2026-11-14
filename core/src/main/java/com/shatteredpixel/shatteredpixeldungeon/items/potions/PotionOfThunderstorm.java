package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ThunderCloud;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class PotionOfThunderstorm extends Potion
{
	{
		icon = ItemSpriteSheet.Icons.POTION_STRMCLOUD;
		image = ItemSpriteSheet.POTION_INDIGO;
		mustThrowPots.add(getClass()); //chancel, harmful, thrown by default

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

		GameScene.add(Blob.seed(cell, 1000, ThunderCloud.class));
	}

	@Override
	public void setKnown()
	{
		super.setKnown();
	}


	@Override
	public int value()
	{
		return isKnown() ? 30 * quantity : super.value();
	}
}
