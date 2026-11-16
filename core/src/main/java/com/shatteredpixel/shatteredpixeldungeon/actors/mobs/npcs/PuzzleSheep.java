package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

//prismatic, Prismatic PD's puzzle sheep. They never leave, and the hero pushes them one cell by walking into them
//from a side they can be pushed from. The mod copied this code into each of its three sheep.
public abstract class PuzzleSheep extends Sheep {

	@Override
	protected boolean act(){
		spend(TICK);
		return true;
	}

	/** The steps (+1, -1, +width, -width) this sheep can be pushed along. */
	protected abstract int[] pushSteps();

	/** True if the cell can take this sheep. */
	public static boolean free( int cell ){
		return cell >= 0 && cell < Dungeon.level.length()
				&& Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
				&& Actor.findChar(cell) == null;
	}

	/** Pushes the sheep away from the hero if it can go that way. Returns true if it moved. */
	public boolean push( Hero hero ){
		for (int step : pushSteps()) {
			if (hero.pos == pos - step && free(pos + step)) {
				int from = pos;
				int to = pos + step;
				if (sprite != null && sprite.parent != null) sprite.move(from, to);
				move(to, false);
				if (hero.sprite != null && hero.sprite.parent != null) hero.sprite.move(hero.pos, from);
				hero.move(from, false);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean interact( Char c ){
		if (c instanceof Hero && push((Hero) c)) {
			((Hero) c).spendAndNext(1f / ((Hero) c).speed());
			return true;
		}
		return super.interact(c);
	}
}
