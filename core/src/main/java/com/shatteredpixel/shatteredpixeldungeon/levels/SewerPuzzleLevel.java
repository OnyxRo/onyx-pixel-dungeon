package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;

//prismatic, Prismatic PD's sewer puzzle floor (its floor 3). The map and the pads are in PuzzleLevel.
public class SewerPuzzleLevel extends PuzzleLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex(){
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_SEWERS;
	}
}
