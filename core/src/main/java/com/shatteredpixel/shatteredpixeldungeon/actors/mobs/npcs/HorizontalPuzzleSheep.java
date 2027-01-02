package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.HorizontalSheepSprite;

//prismatic, Prismatic PD's puzzle sheep, see PuzzleSheep
public class HorizontalPuzzleSheep extends PuzzleSheep {

	{
		spriteClass = HorizontalSheepSprite.class;
	}

	@Override
	protected int[] pushSteps(){
		return new int[]{ 1, -1 };
	}
}
