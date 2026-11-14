package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

public class StoneOfHypnotism extends Runestone
{
	{
		image = ItemSpriteSheet.STONE_HAGLAZ;
	}

	@Override
	protected void activate(int cell)
	{
		Char ch = Actor.findChar(cell);

		int amt = 10;
		if(ch != null)
		{
			Buff.affect(ch, Charm.class, amt).object = curUser.id();
			ch.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, amt);

			amt /= 2;
			Buff.affect(curUser, Charm.class, amt).object = ch.id();
			curUser.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, amt);
		}
		else
			CellEmitter.center(cell).start(Speck.factory(Speck.HEART), 0.2f, amt);

		Sample.INSTANCE.play(Assets.Sounds.CHARMS);
	}
}
