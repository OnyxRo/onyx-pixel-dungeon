package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Challenged;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;

public class StoneOfChallenge extends Runestone
{
	{
		image = ItemSpriteSheet.STONE_LAGUZ;
	}

	@Override
	protected void activate(int cell)
	{
		for(int n : PathFinder.NEIGHBOURS9)
		{
			Char ch = Actor.findChar(cell + n);

			if(ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY)
			{
				Buff.affect(ch, Challenged.class, Challenged.DURATION);
				((Mob)ch).beckon(Dungeon.hero.pos);
			}
		}
	}
}
