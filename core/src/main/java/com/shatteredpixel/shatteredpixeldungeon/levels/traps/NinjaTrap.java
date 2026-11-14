package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.items.NinjaTrapItem;

public class NinjaTrap extends Trap
{
	private static final int DURATION = 20;

	{
		color = YELLOW;
		shape = LARGE_DOT;
	}

	@Override
	public void activate()
	{
		Char ch = Actor.findChar(pos);

		if(ch != null)
		{
			Buff.affect(ch, Roots.class, DURATION);
		}

		Dungeon.level.drop(new NinjaTrapItem(), pos);
	}
}
