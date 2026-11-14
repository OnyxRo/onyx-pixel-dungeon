package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Linkage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class StoneOfLinkage extends Runestone
{
	{
		image = ItemSpriteSheet.STONE_SOWILO;
	}

	@Override
	protected void activate(int cell)
	{
		Char ch = Actor.findChar(cell);

		if(ch instanceof Mob)
		{
			Buff.affect(curUser, Linkage.class, Linkage.DURATION).object = ch.id();
			Buff.affect(ch, Linkage.class, Linkage.DURATION).object = curUser.id();
		}
	}
}
