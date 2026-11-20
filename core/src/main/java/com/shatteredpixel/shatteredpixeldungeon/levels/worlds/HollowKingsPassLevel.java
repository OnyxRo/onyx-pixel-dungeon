package com.shatteredpixel.shatteredpixeldungeon.levels.worlds;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

//ported, hollow. Hollow Dungeon's King's Pass, where its runs began. The mod drew it by hand as one small
//cave of tunnels and drops, here it is a short floor of narrow passages on the mod's sewer sheet,
//with the dark halls water the mod gave it and few rooms.
public class HollowKingsPassLevel extends WorldLevel {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_hollowsewers.png";
	}

	@Override
	public String waterTex() {
		return "environment/water4.png";
	}

	@Override
	protected RegularPainter basePainter() {
		return new HallownestPainter();
	}

	@Override
	protected float waterFill() {
		return feeling == Feeling.WATER ? 0.85f : 0.15f;
	}

	@Override
	protected float grassFill() {
		return feeling == Feeling.GRASS ? 0.80f : 0.10f;
	}

	@Override
	protected int standardRooms( boolean forceMax ) {
		if (forceMax) return 6;
		return 4 + Random.chances(new float[]{2, 3, 1});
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
		return Ambience.SEWERS;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( HollowKingsPassLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO: return Messages.get( HollowKingsPassLevel.class, "empty_deco_desc" );
			default: return super.tileDesc( tile );
		}
	}
}
