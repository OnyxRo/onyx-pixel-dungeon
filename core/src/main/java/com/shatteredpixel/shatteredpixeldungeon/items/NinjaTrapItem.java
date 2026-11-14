/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2018 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.NinjaTrap;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class NinjaTrapItem extends Item
{
	{
		image = ItemSpriteSheet.NINJA_TRAP_ITEM;

		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	{
		stackable = true;
	}

	@Override
	protected void onThrow(int cell)
	{
		Dungeon.level.setTrap(new NinjaTrap().reveal(), cell);
		Dungeon.level.map[cell] = Terrain.TRAP;
	}

	@Override
	public boolean isUpgradable()
	{
		return false;
	}

	@Override
	public boolean isIdentified()
	{
		return true;
	}

	@Override
	public int value()
	{
		return 30 * quantity;
	}
}
