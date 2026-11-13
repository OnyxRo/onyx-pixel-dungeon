/*
 * Onyx's Pixel Dungeon
 *
 * Frozen Sewers world, from Shattered Ice Dungeon by Sarius997, built from PD-ice by ndachel
 * (https://github.com/Meduris/shattered-ice-dungeon, GPLv3).
 * Tile art, water and the drifting snow are the mod's own. Its old 16x4 tile sheet was
 * moved into this game's layout with scripts/convert-oldtiles.py.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.worlds;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

/** The Frozen Sewers, from Shattered Ice Dungeon. Snowy sewers with icy water and two layers of drifting snow. */
public class IceSewersLevel extends WorldLevel {

	private static final String SNOW = "environment/worlds/snow_icesewers.png";

	{
		color1 = 0x8fa8b8;
		color2 = 0xc8d8e0;
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_icesewers.png";
	}

	@Override
	public String waterTex() {
		return "environment/worlds/water_icesewers.png";
	}

	@Override
	protected RegularPainter basePainter() {
		return new SewerPainter();
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		if (forceMax) return 6;
		return 4 + Random.chances(new float[]{1, 3, 1});
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		if (forceMax) return 2;
		return 1 + Random.chances(new float[]{1, 4});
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
	public Group addVisuals() {
		super.addVisuals();
		//the mod's snow overlay, two copies drifting up and sideways at different speeds
		visuals.add( new Snow( width() * DungeonTilemap.SIZE, height() * DungeonTilemap.SIZE, 1, -6 ) );
		visuals.add( new Snow( width() * DungeonTilemap.SIZE, height() * DungeonTilemap.SIZE, 2, -10 ) );
		return visuals;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( IceSewersLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO: return Messages.get( IceSewersLevel.class, "empty_deco_desc" );
			case Terrain.BOOKSHELF:  return Messages.get( IceSewersLevel.class, "bookshelf_desc" );
			default: return super.tileDesc( tile );
		}
	}

	private static class Snow extends SkinnedBlock {

		private final float dx, dy;

		Snow( float w, float h, float dx, float dy ) {
			super( w, h, SNOW );
			this.dx = dx;
			this.dy = dy;
		}

		@Override
		public void update() {
			super.update();
			if (!Emitter.freezeEmitters) offset( dx * Game.elapsed, dy * Game.elapsed );
		}
	}
}
