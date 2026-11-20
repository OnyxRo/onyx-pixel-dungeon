package com.shatteredpixel.shatteredpixeldungeon.levels.worlds;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

//ported, hollow. Hollow Dungeon's Dirtmouth, the quiet town on the surface above Hallownest. The mod drew
//it by hand as one wide street with Elderbug and the well down, here it is a floor of open rough
//rooms on the mod's caves sheet with the dark halls water it used.
public class HollowDirtmouthLevel extends WorldLevel {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_hollowcaves.png";
	}

	@Override
	public String waterTex() {
		return "environment/water4.png";
	}

	@Override
	protected RegularPainter basePainter() {
		return new CavesPainter();
	}

	@Override
	protected float waterFill() {
		return feeling == Feeling.WATER ? 0.85f : 0.10f;
	}

	@Override
	protected int standardRooms( boolean forceMax ) {
		if (forceMax) return 7;
		return 5 + Random.chances(new float[]{2, 3, 1});
	}

	@Override
	protected int specialRooms( boolean forceMax ) {
		if (forceMax) return 2;
		return 1 + Random.chances(new float[]{3, 2});
	}

	@Override
	protected MusicSet musicSet() {
		return MusicSet.SEWERS;
	}

	@Override
	protected Ambience ambience() {
		return Ambience.NONE;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( HollowDirtmouthLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO: return Messages.get( HollowDirtmouthLevel.class, "empty_deco_desc" );
			default: return super.tileDesc( tile );
		}
	}
}
