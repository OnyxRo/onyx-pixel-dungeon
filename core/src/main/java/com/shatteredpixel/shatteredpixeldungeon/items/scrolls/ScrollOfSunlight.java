package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Sunlight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class ScrollOfSunlight extends Scroll
{
	{
		icon = ItemSpriteSheet.Icons.SCROLL_FORESIGHT;
		image = ItemSpriteSheet.SCROLL_SOWILO;
	}

	//outside the rune deck, so always known
	@Override
	public boolean isKnown()
	{
		return true;
	}

	@Override
	public void doRead()
	{
		read(false);
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	
	public void doShout()
	{
		read(true);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
	}

	
	public void empoweredRead()
	{
		read(true);
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	private void read(boolean empowered)
	{
		GameScene.add(Blob.seed(curUser.pos, empowered ? 5000 : 1000, Sunlight.class));

		GLog.i(Messages.get(this, "shine"));

		readAnimation();
	}
}
