/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.mechanics;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;

import java.util.ArrayList;
import java.util.List;

public class Ballistica {

	//note that the path is the FULL path of the projectile, including tiles after collision.
	//make sure to generate a subPath for the common case of going source to collision.
	public ArrayList<Integer> path = new ArrayList<>();
	public Integer sourcePos = null;
	public Integer collisionPos = null;
	public Integer collisionProperties = null;
	public Integer dist = 0;

	//parameters to specify the colliding cell
	public static final int STOP_TARGET = 1;    //ballistica will stop at the target cell
	public static final int STOP_CHARS = 2;     //ballistica will stop on first char hit
	public static final int STOP_SOLID = 4;     //ballistica will stop on solid terrain
	public static final int IGNORE_SOFT_SOLID = 8; //ballistica will ignore soft solid terrain, such as doors and webs

	public static final int PROJECTILE =  	STOP_TARGET	| STOP_CHARS	| STOP_SOLID;

	public static final int MAGIC_BOLT =    STOP_CHARS  | STOP_SOLID;

	public static final int WONT_STOP =     0;
	public static final int DASH =         STOP_TARGET | STOP_SOLID; //rearranged

	//Tower PD shim, a bolt that stops at its target or at the first char or solid in the way
	public static final int TARGETING_BOLT = STOP_TARGET | STOP_CHARS | STOP_SOLID;

	//summoning, Summoning PD's bouncing beams and shots that pass the hero's allies
	public static final int REFLECT = 16; //ballistica will reflect off walls instead of stopping
	public static final int IGNORE_ALLY_CHARS = 32; //ballistica will pass through allies
	public static final int LASER = STOP_SOLID | REFLECT;
	public static final int FRIENDLY_PROJECTILE = STOP_TARGET | STOP_CHARS | STOP_SOLID | IGNORE_ALLY_CHARS;
	public static final int FRIENDLY_MAGIC      = STOP_CHARS  | STOP_SOLID | IGNORE_ALLY_CHARS;
	public static int REFLECTION;
	public ArrayList<Integer> reflectPositions = new ArrayList<>();
	private int reflectTimes = 0;


	//magicling, direction from one cell to the next (dx + dy*3) and one step along it
	public static int direction(int from, int to) {
		int w = Dungeon.level.width();
		int dx = Integer.compare(to % w, from % w);
		int dy = Integer.compare(to / w, from / w);
		return dx + dy * 3;
	}

	public static int step(int pos, int dir) {
		int w = Dungeon.level.width();
		int x = pos % w;
		int y = pos / w;
		switch (dir) {
			case 0: x--; break;
			case 1: x++; break;
			case 3: y--; break;
			case 4: y++; break;
			case -1: x--; y--; break;
			case 2: x++; y--; break;
			case -2: x--; y++; break;
			case 5: x++; y++; break;
		}
		return x + y * w;
	}

	public Ballistica( int from, int to, int params ){
		sourcePos = from;
		collisionProperties = params;
		build(from, to,
				(params & STOP_TARGET) > 0,
				(params & STOP_CHARS) > 0,
				(params & STOP_SOLID) > 0,
				(params & IGNORE_SOFT_SOLID) > 0,
				(params & REFLECT) > 0,
				(params & IGNORE_ALLY_CHARS) > 0);

		if (collisionPos != null) {
			dist = path.indexOf(collisionPos);
		} else if (!path.isEmpty()) {
			collisionPos = path.get(dist = path.size() - 1);
		} else {
			path.add(from);
			collisionPos = from;
			dist = 0;
		}
	}

	private void build( int from, int to, boolean stopTarget, boolean stopChars, boolean stopTerrain, boolean ignoreSoftSolid, boolean reflect, boolean ignoreAllies ) {
		int w = Dungeon.level.width();

		int x0 = from % w;
		int x1 = to % w;
		int y0 = from / w;
		int y1 = to / w;

		int dx = x1 - x0;
		int dy = y1 - y0;

		int stepX = dx > 0 ? +1 : -1;
		int stepY = dy > 0 ? +1 : -1;

		dx = Math.abs( dx );
		dy = Math.abs( dy );

		int stepA;
		int stepB;
		int dA;
		int dB;

		if (dx > dy) {

			stepA = stepX;
			stepB = stepY * w;
			dA = dx;
			dB = dy;

		} else {

			stepA = stepY * w;
			stepB = stepX;
			dA = dy;
			dB = dx;

		}

		int cell = from;

		int err = dA / 2;
		if (reflect){
			//summoning, Summoning PD's beam that bounces off walls
			boolean alreadyReflected = false;
			while (Dungeon.level.insideMap(cell)) {
				if (stopTerrain && cell != sourcePos && !Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell]) {
					int cellBeforeWall = path.get(path.size() - 1);
					alreadyReflected = reflect(stopTarget, stopChars, stopTerrain, ignoreSoftSolid, w, x0, y0, stepX, stepY, cell, alreadyReflected, cellBeforeWall);
				}
				path.add(cell);
				cell += stepA;
				err += dB;
				if (err >= dA) {
					err = err - dA;
					cell = cell + stepB;
				}
			}
			return;
		}
		while (Dungeon.level.insideMap(cell)) {

			//if we're in solid terrain, and there's no char there, collide with the previous cell.
			// we don't use solid here because we don't want to stop short of closed doors.
			if (collisionPos == null
					&& stopTerrain
					&& cell != sourcePos
					&& !Dungeon.level.passable[cell]
					&& !Dungeon.level.avoid[cell]
					&& Actor.findChar(cell) == null) {
				collide(path.get(path.size() - 1));
			}

			path.add(cell);

			if (collisionPos == null && stopTerrain && cell != sourcePos && Dungeon.level.solid[cell]) {
				if (ignoreSoftSolid && (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])) {
					//do nothing
				} else {
					collide(cell);
				}
			}
			if (collisionPos == null && cell != sourcePos && stopChars && Actor.findChar( cell ) != null) {
				//summoning, friendly shots pass the hero's allies unless aimed at one
				if (!(ignoreAllies && Actor.findChar( cell ).alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY)) {
					collide(cell);
				}
			}
			if (collisionPos == null && cell == to && stopTarget){
				collide(cell);
			}

			cell += stepA;

			err += dB;
			if (err >= dA) {
				err = err - dA;
				cell = cell + stepB;
			}
		}
	}

	private boolean solidForReflect(int cell){
		return Dungeon.level.solid[cell];
	}

	//summoning, from Summoning PD
	private boolean reflect(boolean stopTarget, boolean stopChars, boolean stopTerrain, boolean ignoreSoftSolid, int w, int x0, int y0, int stepX, int stepY, int cell, boolean alreadyReflected, int cellBeforeWall) {
		if (!alreadyReflected) {
			int cellAdjacentHorizontal = cellBeforeWall + stepX;
			int cellAdjacentVertical = cellBeforeWall + stepY * w;
			if (solidForReflect(cellAdjacentVertical) && solidForReflect(cellAdjacentHorizontal)) {
				collide(cellBeforeWall);
			} else if (!solidForReflect(cellAdjacentVertical) && !solidForReflect(cellAdjacentHorizontal)) {
				collide(cellBeforeWall);
			} else {
				int destinationX, destinationY;
				if (!solidForReflect(cellAdjacentVertical)) {
					destinationX = x0;
					destinationY = y0 + stepY * Math.abs(y0 - cell / w) * 2;
					if (destinationY == y0){
						collide(cellBeforeWall);
						return true;
					}
				} else {
					destinationY = y0;
					destinationX = x0 + stepX * Math.abs(x0 - cell % w) * 2;
					if (destinationX == x0){
						collide(cellBeforeWall);
						return true;
					}
				}
				reflectPositions.add(cellBeforeWall);
				build(cellBeforeWall, destinationX + destinationY * w, stopTarget, stopChars, stopTerrain, ignoreSoftSolid, ++reflectTimes < REFLECTION, false);
			}
		}
		return true;
	}

	//we only want to record the first position collision occurs at.
	private void collide(int cell){
		if (collisionPos == null) {
			collisionPos = cell;
		}
	}

	//returns a segment of the path from start to end, inclusive.
	//if there is an error, returns an empty arraylist instead.
	public List<Integer> subPath(int start, int end){
		try {
			end = Math.min( end, path.size()-1);
			return path.subList(start, end+1);
		} catch (Exception e){
			ShatteredPixelDungeon.reportException(e);
			return new ArrayList<>();
		}
	}
	//=== old API shims, see build/pipeline/shim-results.md
	@Deprecated //pre-0.6 mod code: Ballistica.STOP_TERRAIN
	public static final int STOP_TERRAIN = STOP_SOLID;
	@Deprecated //pre-0.6 mod code: Ballistica.THROWN_ITEM
	public static final int THROWN_ITEM = PROJECTILE;
	@Deprecated //pre-0.6 mod code: static Ballistica.cast(..) returned the collision cell
	public static int cast( int from, int to, boolean a, boolean b ) { return new Ballistica( from, to, PROJECTILE ).collisionPos; }

}
