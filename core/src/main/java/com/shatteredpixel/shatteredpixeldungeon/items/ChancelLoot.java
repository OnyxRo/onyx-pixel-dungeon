/*
 * Onyx's Pixel Dungeon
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

import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfHypnotism;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIllusion;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfLinkage;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Pavise;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Knobkerry;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Kpinga;

//Chancel PD's weapons and runestones in the loot decks. The mod gave Pavise a weight of 4 among
//tier 5 weapons, the two thrown weapons 3 in their tiers and each stone 10, scaled here to fit our
//smaller weights. Its scrolls and potions stay out of the decks, every rune and colour is taken.
//Called from Generator after the other mods' loot. Locked copies never roll these (Generator checks).
public class ChancelLoot {

	public static void apply(){
		CommunityLoot.add(Category.WEP_T5, new Class<?>[]{ Pavise.class }, new float[]{ 1 });
		CommunityLoot.add(Category.MIS_T4, new Class<?>[]{ Knobkerry.class }, new float[]{ 1 });
		CommunityLoot.add(Category.MIS_T5, new Class<?>[]{ Kpinga.class }, new float[]{ 1 });
		CommunityLoot.add(Category.STONE, new Class<?>[]{ StoneOfHypnotism.class, StoneOfIllusion.class,
				StoneOfChallenge.class, StoneOfLinkage.class }, new float[]{ 1, 1, 1, 1 });
	}
}
