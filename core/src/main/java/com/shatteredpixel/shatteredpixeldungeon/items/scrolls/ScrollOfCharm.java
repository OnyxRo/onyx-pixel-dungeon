package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class ScrollOfCharm extends Scroll
{
	{
		icon = ItemSpriteSheet.Icons.SCROLL_SIREN;
		image = ItemSpriteSheet.SCROLL_BERKANAN;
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
		charm(false);
	}

	
	public void doShout()
	{
		curUser.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.3f, 5);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		GLog.i(Messages.get(this, "too_loud"));
		readAnimation();
	}

	
	public void empoweredRead()
	{
		charm(true);
	}

	private void charm(boolean empowered)
	{
		for(Mob m : Dungeon.level.mobs)
		{
			if(Dungeon.level.heroFOV[m.pos] || empowered)
			{
				Buff.affect(m, Charm.class, 10).object = curUser.id();

				m.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.3f, 5);
			}
		}

		curUser.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.3f, 5);
		Sample.INSTANCE.play(Assets.Sounds.CHARMS);
		GLog.i(Messages.get(this, "charm"));
		readAnimation();
	}
}
