package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AnyPushableSheepSprite;

//prismatic, Prismatic PD's puzzle sheep, see PuzzleSheep
public class AnyPushablePuzzleSheep extends PuzzleSheep {

	{
		spriteClass = AnyPushableSheepSprite.class;
	}

	@Override
	protected int[] pushSteps(){
		return new int[]{ 1, -1, Dungeon.level.width(), -Dungeon.level.width() };
	}
}
