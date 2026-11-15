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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

//satori, Satori PD's quicklime reagent, Flandre's starting throwable.
//It dries every water tile in the 3x3 around where it lands, and whatever it lands on
//catches fire and goes blind for 8 turns.
public class ReagentOfPellouxite extends Item {

	{
		image = ItemSpriteSheet.REAGENTOFPELLOUXITE;
		stackable = true;
		defaultAction = AC_THROW;
	}

	@Override
	protected void onThrow( int cell ) {
		if (Dungeon.level.map[cell] == Terrain.WELL || Dungeon.level.pit[cell]) {
			super.onThrow( cell );
		} else {
			Dungeon.level.pressCell( cell );
			shatter( cell );
		}
	}

	public void shatter( int cell ) {
		if (Dungeon.level.heroFOV[cell]) {
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
		Fire fire = (Fire) Dungeon.level.blobs.get( Fire.class );
		if (fire != null) fire.clear( cell );
		//the water goes first, so the fire is not put out at once
		java.util.ArrayList<Integer> dried = new java.util.ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS9) {
			int c = cell + offset;
			if (c < 0 || c >= Dungeon.level.length()) continue;
			if (Dungeon.level.water[c]) {
				Level.set( c, Terrain.EMPTY );
				GameScene.updateMap( c );
				if (c != cell) dried.add( c );
			}
		}
		react( cell, true );
		for (int c : dried) react( c, false );
	}

	protected void react( int cell, boolean direct ) {
		Char ch = Actor.findChar( cell );
		if (ch != null) {
			Buff.affect( ch, Burning.class ).reignite( ch, 8f );
			Buff.prolong( ch, Blindness.class, 8f );
			if (direct) SatoriFlandre.causticLime( ch );
			if (ch.sprite != null) Splash.at( ch.sprite.center(), 0xFFEEEEDD, 5 );
		} else if (Dungeon.level.heroFOV[cell]) {
			Splash.at( cell, 0xFFEEEEDD, 5 );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 10 * quantity;
	}
}
