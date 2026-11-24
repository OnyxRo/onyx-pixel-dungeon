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

package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.utils.Random;

public class PotionOfShockwave extends Potion implements Hero.Doom
{

	{
		icon = ItemSpriteSheet.Icons.POTION_PARAGAS;
		image = ItemSpriteSheet.POTION_SILVER;
		mustThrowPots.add(getClass()); //chancel, harmful, thrown by default

	}

	//outside the colour deck, so always known
	@Override
	public boolean isKnown()
	{
		return true;
	}

	@Override
	public void shatter(int cell)
	{
		splash(cell);
		Dungeon.playAt(Assets.Sounds.SHATTER, cell);

		for(int x = -4; x < 4; x++)
		{
			for(int y = -4 * Dungeon.level.width(); y < 4 * Dungeon.level.width(); y += Dungeon.level.width())
			{
				int falling_rock_cell = cell + x + y;

				if(falling_rock_cell >= 0 && falling_rock_cell < Dungeon.level.map.length)
				{
					CellEmitter.get(falling_rock_cell).start(Speck.factory(Speck.ROCK), 0.07f, 10);

					if(Dungeon.level.water[falling_rock_cell])
						GameScene.ripple(falling_rock_cell);

					//occupyCell( null ) crashed every time the potion shattered (2026-11-23)
					Char ch = Actor.findChar(falling_rock_cell);
					if(ch != null)
					{
						Dungeon.level.occupyCell( ch );
						Buff.prolong(ch, Paralysis.class, 8);
						ch.damage(Random.Int(1, Dungeon.depth), this);
					}
				}
			}
		}

		Camera.main.shake(3, 0.7f);
		Dungeon.playAt(Assets.Sounds.ROCKS, cell);
	}

	@Override
	public void setKnown()
	{
		super.setKnown();
	}


	@Override
	public int value()
	{
		return isKnown() ? 40 * quantity : super.value();
	}

	@Override
	public void onDeath()
	{
		Dungeon.fail(getClass());
		GLog.n(Messages.get(this, "ondeath"));
	}
}
