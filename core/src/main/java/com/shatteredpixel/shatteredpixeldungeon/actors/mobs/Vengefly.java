/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
 *
 * Hollow Dungeon
 * Copyright (C) 2020-2021 Pierre Schrodinger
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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SwarmSprite;

public class Vengefly extends Mob {

    {
        spriteClass = SwarmSprite.class;

        HP = HT = 8;

        baseSpeed = 2;
        flying = true;

        loot = new com.shatteredpixel.shatteredpixeldungeon.items.Geo(3);
        lootChance = 1f; //the mod's monsters always dropped their Geo
    }

    //Hollow's combat had no accuracy or armor rolls, every enemy blow landed for one mask (a fifth of
    //the Knight's 5 health). Shattered's Char gives attackSkill 0, so these never landed at all here.
    //Rebuilt on Shattered's scale as an early floor monster that hits like the mod meant.
    @Override
    public int attackSkill( com.shatteredpixel.shatteredpixeldungeon.actors.Char target ) {
        return 12;
    }

    @Override
    public int damageRoll() {
        return com.watabou.utils.Random.NormalIntRange( 1, 3 );
    }
}