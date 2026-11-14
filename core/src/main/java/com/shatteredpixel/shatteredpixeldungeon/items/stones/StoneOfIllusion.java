package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class StoneOfIllusion extends Runestone
{
	{
		image = ItemSpriteSheet.STONE_NAUDIZ;
	}

	@Override
	protected void activate(int cell)
	{
		Char ch = Actor.findChar(cell);

		if(ch != null)
		{
			Buff.affect(ch, Blindness.class, Vertigo.DURATION);
			Buff.affect(ch, Vertigo.class, Vertigo.DURATION);
		}
	}
}
