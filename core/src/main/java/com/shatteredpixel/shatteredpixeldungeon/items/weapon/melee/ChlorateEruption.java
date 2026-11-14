/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015  Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2017 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class ChlorateEruption extends MeleeWeapon {

	{
		image = ItemSpriteSheet.CHLORATE_ERUPTION;

		tier = 7;
		ACC = 0.6f; //0.6x accuracy
		//also cannot surprise attack, see Hero.canSurpriseAttack
	}

	@Override
	public int max(int lvl) {
		return  Math.round(7*(tier+1)) +        //56 base, up from 40
				lvl*Math.round(1.5f*(tier+1));  //+12 per level, up from +8
	}

	//in the mod a hit gave off toxic gas one time in five, seeded on the hero (100 per level, so none at +0).
	//Here it bursts on the target instead, and an unupgraded one still gives off a little.
	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Random.Int(5) == 0 && defender.isAlive()) {
			GameScene.add(Blob.seed(defender.pos, 50 + 50*buffedLvl(), ToxicGas.class));
		}
		return super.proc(attacker, defender, damage);
	}
}
