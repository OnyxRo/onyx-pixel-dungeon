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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;

//Lustrous PD (key lustrous) rebuilt Shattered's four heroes on its 0.7.4d base. Here they are four
//heroes of their own beside Shattered's, LU_WARRIOR, LU_MAGE, LU_ROGUE and LU_HUNTRESS. Each counts as
//its Shattered hero (HeroClass.is), so it keeps that hero's kit, subclasses, talents, class armor and
//pictures. On top come the mod's own changes. Every hero starts with its class bag, as in the mod,
//and each keeps the innate perk its hero had before talents, which Lustrous kept.
public class LustrousHeroes {

	public static HeroClass base( HeroClass cls ){
		if (cls == null) return null;
		switch (cls){
			case LU_WARRIOR:  return HeroClass.WARRIOR;
			case LU_MAGE:     return HeroClass.MAGE;
			case LU_ROGUE:    return HeroClass.ROGUE;
			case LU_HUNTRESS: return HeroClass.HUNTRESS;
			default:          return cls;
		}
	}

	public static boolean isLustrous( HeroClass cls ){
		return cls != null && base( cls ) != cls;
	}

	private static boolean heroIs( Char ch, HeroClass cls ){
		return ch instanceof Hero && ((Hero) ch).heroClass == cls;
	}

	//called after the base hero's kit is handed out
	public static void init( HeroClass cls, Hero hero ){
		switch (cls){
			case LU_WARRIOR:
				new PotionBandolier().collect();
				Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
				break;
			case LU_MAGE:
				new ScrollHolder().collect();
				Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
				break;
			case LU_HUNTRESS:
				new MagicalHolster().collect();
				Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();
				break;
			default:
				//the mod's Rogue started with the velvet pouch, which every hero has here
				break;
		}
	}

	//Mage, zapping a wand shows its level
	public static boolean knowsWandOnZap( Char user ){
		return heroIs( user, HeroClass.LU_MAGE );
	}

	//Rogue, more secret rooms in every region (0.6 more per region, as in the mod)
	public static float extraSecrets(){
		return GamesInProgress.selectedClass == HeroClass.LU_ROGUE ? 0.6f : 0f;
	}

	//Huntress, senses enemies up to 2 tiles away through walls
	public static int senseRange( Hero hero ){
		return hero.heroClass == HeroClass.LU_HUNTRESS ? 2 : 0;
	}

	//Huntress, thrown weapons last 50% longer
	public static float thrownDurability(){
		return Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.LU_HUNTRESS ? 1.5f : 1f;
	}

}
