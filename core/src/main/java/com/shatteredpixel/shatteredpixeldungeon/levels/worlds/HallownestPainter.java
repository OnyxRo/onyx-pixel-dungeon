package com.shatteredpixel.shatteredpixeldungeon.levels.worlds;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.SewerPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

import java.util.ArrayList;

//ported, hollow. Hollow Dungeon's painter for its Hallownest floors. The sewer decoration, with every
//plain door left open as a gap in the wall, the way Hallownest's tunnels run into each other.
//The mod also put Cornifer the mapmaker by the entrance of one floor, he is left out with the map.
public class HallownestPainter extends SewerPainter {

	@Override
	protected void decorate( Level level, ArrayList<Room> rooms ) {
		super.decorate( level, rooms );
		int[] map = level.map;
		for (int i = 0; i < map.length; i++) {
			if (map[i] == Terrain.DOOR) map[i] = Terrain.EMPTY;
		}
	}
}
