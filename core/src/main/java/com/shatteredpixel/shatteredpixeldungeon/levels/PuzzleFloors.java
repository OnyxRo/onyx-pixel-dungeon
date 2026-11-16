/*
 * Onyx's Pixel Dungeon
 * Based on Shattered Pixel Dungeon, Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.watabou.utils.Random;

/**
 * prismatic, where Prismatic PD's four puzzle floors turn up in a normal run.
 *
 * The mod gave every region a hand made puzzle floor in the middle of it (its floors 3, 9, 15 and 21 of six
 * floor regions). Onyx's regions are five floors, so the same point of each region is floor 3, 8, 13 and 18,
 * all of them floors the world shuffle is allowed to touch and none of them a quest floor. A puzzle floor
 * replaces the shuffled world for that one floor, with a one in five chance rolled from the dungeon seed, so
 * most runs meet one or two of them.
 *
 * A puzzle floor has no monsters and no loot of its own, it is a break from fighting, so it is worth losing
 * the floor's spawns for. The sandbox can still visit all four from the Floors panel, see SpecialFloors.
 */
public class PuzzleFloors {

	/** The mod's name as the mods picker and the mod info window know it. */
	public static final String MOD = "Prismatic Pixel Dungeon";

	/** The floors a puzzle can replace, the middle floor of each of the first four regions. */
	public static final int[] DEPTHS = { 3, 8, 13, 18 };

	//mixed into the depth seed so the puzzle roll does not follow the world roll
	private static final long SALT = 0x5048555A5A4C4531L;

	private static final int CHANCE = 5; //one in five

	private static int index( int depth ){
		for (int i = 0; i < DEPTHS.length; i++){
			if (DEPTHS[i] == depth) return i;
		}
		return -1;
	}

	/** Whether this mod is off for this run, by the mods picked on the hero select screen or by a ban. */
	private static boolean modOff(){
		if (WorldShuffle.isBanned( MOD )) return true;
		if (!Dungeon.chosenMods.isEmpty()) return !Dungeon.chosenMods.contains( MOD );
		return Dungeon.sandboxOffMods.contains( MOD );
	}

	/** Whether the floor at this depth is one of the puzzle floors. Rolled from the seed, so it never changes. */
	public static boolean builds( int depth ){
		//a copy from GitHub plays plain Shattered until Yog is beaten
		if (ModsUnlock.locked()) return false;
		if (Dungeon.branch != 0) return false;
		if (index( depth ) < 0) return false;
		if (modOff()) return false;
		Random.pushGenerator( Dungeon.seedForDepth( depth, 0 ) ^ SALT );
		boolean on = Random.Int( CHANCE ) == 0;
		Random.popGenerator();
		return on;
	}

	/** The puzzle floor for a depth, the one its region's puzzle was made for. */
	public static Level level( int depth ){
		switch (index( depth )) {
			case 0:  return new SewerPuzzleLevel();
			case 1:  return new PrisonPuzzleLevel();
			case 2:  return new CavesPuzzleLevel();
			case 3:  return new CityPuzzleLevel();
			default: return new SewerPuzzleLevel();
		}
	}
}
