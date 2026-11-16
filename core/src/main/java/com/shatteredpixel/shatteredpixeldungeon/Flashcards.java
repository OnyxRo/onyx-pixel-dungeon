/*
 * Onyx's Pixel Dungeon
 * The Mystical Card from Flashcard PD (andersenj/flashcard-pixel-dungeon), ported 2026-11-16.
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

import com.shatteredpixel.shatteredpixeldungeon.items.MysticalCard;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

/**
 * Flashcard PD put a mystical card on every floor of every run. Here it is a game mode instead, so
 * a quiz only happens when Onyx asks for one.
 */
public class Flashcards {

	public static final String CARDS = "flashcard_cards";
	public static final String MOD = "Flashcard Pixel Dungeon";

	//the mod spawned several a floor. One is plenty, a card is a whole question and answer
	public static final int CARDS_A_FLOOR = 1;

	public static void register() {
		GameModes.register( CARDS, MOD, 1, null );
	}

	public static boolean on() {
		return GameModes.on( CARDS ) && !ModsUnlock.locked();
	}

	//Level.create, the only place cards come from
	public static void addCards( Level level ) {
		if (!on() || Dungeon.bossLevel() || Dungeon.depth == 26) return;
		for (int i = 0; i < CARDS_A_FLOOR; i++) {
			level.addItemToSpawn( new MysticalCard() );
		}
	}
}
