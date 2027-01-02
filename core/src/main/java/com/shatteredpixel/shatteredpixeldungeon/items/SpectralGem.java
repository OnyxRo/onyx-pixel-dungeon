/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class SpectralGem extends Item {
	public static final String AC_CHANNEL = "CHANNEL";
	{
		image = ItemSpriteSheet.CRYSTAL;
		unique = true;
		defaultAction = AC_CHANNEL;
	}

	@Override
	public ArrayList<String> actions(Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_CHANNEL );
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action ) {
		RatBeacon2 beacon = hero.belongings.getItem( RatBeacon2.class );
		if(beacon!=null){
			beacon.detach(hero.belongings.backpack);
		}
		new RatBeacon3().collect();
		GLog.p("The gem is merged into the beacon, finishing the ritual!");
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.sprite.emitter().burst( Speck.factory( Speck.BLIZZARD ), 12 );
		
		detach( hero.belongings.backpack );
		hero.spendAndNext(1f);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
}
