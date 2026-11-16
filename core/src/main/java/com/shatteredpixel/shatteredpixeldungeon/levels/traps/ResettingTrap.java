package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.PuzzleLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//prismatic, Prismatic PD's resetting trap. Rebuilds a puzzle floor so a stuck puzzle can be tried again.
//The mod used its own trap colour, here it is violet.
public class ResettingTrap extends Trap {

	{
		color = VIOLET;
		shape = STARS;
		canBeHidden = false;
	}

	@Override
	public void activate(){
		if (!(Dungeon.level instanceof PuzzleLevel)) return;
		GLog.w(Messages.get(this, "level_shifts"));
		((PuzzleLevel) Dungeon.level).resetFloor();
	}
}
