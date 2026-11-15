/*
 * Hallow world, from Satori Pixel Dungeon by BBleae
 * https://github.com/BBleae/satori-pixel-dungeon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.worlds;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.HallsPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

/** The Hallow, from Satori PD. Its floors 27 to 29 past the Amulet, a holy green and pink redraw of the Halls with golden water and plants. */
public class HallowLevel extends WorldLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_hallow.png";
	}

	@Override
	public String waterTex() {
		return "environment/worlds/water_hallow.png";
	}

	@Override
	protected RegularPainter basePainter() {
		return new HallsPainter();
	}

	@Override
	protected int waterSmoothing() {
		return 6;
	}

	@Override
	protected int grassSmoothing() {
		return 3;
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 10;
		return 8 + Random.chances(new float[]{3, 2, 1});
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 3;
		return 2 + Random.chances(new float[]{2, 1});
	}

	@Override
	protected MusicSet musicSet() {
		return MusicSet.HALLS;
	}

	@Override
	protected Ambience ambience() {
		return Ambience.HALLS;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:      return Messages.get( HallowLevel.class, "water_name" );
			case Terrain.GRASS:      return Messages.get( HallowLevel.class, "grass_name" );
			case Terrain.HIGH_GRASS: return Messages.get( HallowLevel.class, "high_grass_name" );
			case Terrain.STATUE: case Terrain.STATUE_SP: return Messages.get( HallowLevel.class, "statue_name" );
			default: return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WATER:     return Messages.get( HallowLevel.class, "water_desc" );
			case Terrain.STATUE: case Terrain.STATUE_SP: return Messages.get( HallowLevel.class, "statue_desc" );
			case Terrain.BOOKSHELF: return Messages.get( HallowLevel.class, "bookshelf_desc" );
			default: return super.tileDesc( tile );
		}
	}
}
