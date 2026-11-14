/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
 *
 * Powered Pixel Dungeon
 * Copyright (C) 2019-2020 Smujb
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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.watabou.utils.PathFinder;

//Powered PD. Golden statues that rise around a shopkeeper who flees from a thief.
//They carry a weapon like any statue but do not drop it, four of them spawn at once.
public class ShopGuardian extends Statue {

	private static final float SPAWN_DELAY = 2f;

	{
		spriteClass = ShopGuardianSprite.class;
		levelGenStatue = false;

		immunities.add( StoneOfAggression.Aggression.class );
		immunities.add( Terror.class );
		immunities.add( Paralysis.class );
		immunities.add( Bleeding.class );
		immunities.add( Poison.class );
	}

	public ShopGuardian() {
		super();
		createWeapon( false );
	}

	@Override
	protected boolean dropsWeapon() {
		return false;
	}

	public static void spawnAround( int pos ) {
		for (int n : PathFinder.NEIGHBOURS4) {
			spawnAt( pos + n );
		}
	}

	public static ShopGuardian spawnAt( int pos ) {
		if (pos < 0 || pos >= Dungeon.level.length()) return null;
		if (!Dungeon.level.passable[pos] || Actor.findChar( pos ) != null) return null;
		ShopGuardian guardian = new ShopGuardian();
		guardian.pos = pos;
		guardian.state = guardian.HUNTING;
		GameScene.add( guardian, SPAWN_DELAY );
		if (guardian.sprite != null) guardian.sprite.emitter().burst( ElmoParticle.FACTORY, 5 );
		return guardian;
	}

	public static class ShopGuardianSprite extends StatueSprite {

		public ShopGuardianSprite(){
			super();
			tint( 1, 1, 0, 0.2f );
		}

		@Override
		public void resetColor() {
			super.resetColor();
			tint( 1, 1, 0, 0.2f );
		}
	}
}
