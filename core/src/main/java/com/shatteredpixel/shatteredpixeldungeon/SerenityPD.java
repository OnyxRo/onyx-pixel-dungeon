/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * Serenity Pixel Dungeon
 * Copyright (C) 2021-2021 Mikael Hjønnevåg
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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;

//Serenity PD (mikkehj, key serenity). Its Cleric is a hero class, see SerenityCleric.
//The mod also changed a rule for every hero, kept here as a game mode that is off unless picked.
public class SerenityPD {

	public static final String MOD = "Serenity Pixel Dungeon";
	//every hero has 25 max health at level 1 instead of 20, and starts with a second ration
	//(the mod gave the second ration once the Gourmand badge for eating 4 kinds of food was earned)
	public static final String HARDY = "serenity_hardy";

	public static void register(){
		GameModes.register(HARDY, MOD, 1, null);
	}

	public static int bonusHT(){
		return GameModes.on(HARDY) ? 5 : 0;
	}

	public static void onStart( Hero hero ){
		if (!GameModes.on(HARDY)) return;
		new Food().collect();
		hero.updateHT(true);
	}
}
