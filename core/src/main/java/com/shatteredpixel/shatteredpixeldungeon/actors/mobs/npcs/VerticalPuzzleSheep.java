package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VerticalSheepSprite;

//prismatic, Prismatic PD's puzzle sheep, see PuzzleSheep
public class VerticalPuzzleSheep extends PuzzleSheep {

	{
		spriteClass = VerticalSheepSprite.class;
	}

	@Override
	protected int[] pushSteps(){
		return new int[]{ Dungeon.level.width(), -Dungeon.level.width() };
	}
}
