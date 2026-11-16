/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.utils;

/**
 * Old API shim. Shattered dropped this class in 0.5, when Dungeon.fail started taking the cause
 * itself instead of a formatted message. Mod code written before that calls
 * Dungeon.fail(Utils.format(ResultDescriptions.MOB, name, depth)), and Dungeon.fail(Object) still
 * accepts the String it builds, so keeping the message keys here lets that code compile unchanged.
 */
@Deprecated
public class ResultDescriptions {

	public static final String MOB      = "Killed by %s on level %d";
	public static final String BOSS     = "Killed by %s on level %d";
	public static final String NPC      = "Killed by %s on level %d";
	public static final String WAND     = "Killed by %s on level %d";
	public static final String GLYPH    = "Killed by %s on level %d";
	public static final String BOMB     = "Killed by a bomb on level %d";
	public static final String TRAP     = "Killed by %s on level %d";
	public static final String HUNGER   = "Starved to death on level %d";
	public static final String POISON   = "Died from poison on level %d";
	public static final String GAS      = "Died from toxic gas on level %d";
	public static final String BURNING  = "Burned to death on level %d";
	public static final String BLEEDING = "Bled to death on level %d";
	public static final String OOZE     = "Died from caustic ooze on level %d";
	public static final String FALL     = "Fell to death on level %d";
	public static final String ITEM     = "Killed by %s on level %d";
	public static final String SUMMON   = "Killed by %s on level %d";
	public static final String WIN      = "Won the game";

}
