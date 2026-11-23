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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//Hollow Dungeon's currency. In the mod it replaced gold. Here it is its own stack in the backpack,
//dropped by Hollow monsters and found in place of gold piles on Hollow world floors.
//Cornifer takes it for his map, and shopkeepers buy it for gold one to one.
public class Geo extends Item {

	{
		image = ItemSpriteSheet.GEO;
		stackable = true;
	}

	public Geo() {
		this( 1 );
	}

	public Geo( int value ) {
		this.quantity = value;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		int amount = quantity;
		if (super.doPickUp( hero, pos )) {
			if (hero.sprite != null) hero.sprite.showStatus( CharSprite.NEUTRAL, "%+d", amount );
			Sample.INSTANCE.play( Assets.Sounds.GOLD, 1, 1, Random.Float( 0.9f, 1.1f ) );
			return true;
		}
		return false;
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
		return quantity;
	}

	@Override
	public Item random() {
		quantity = Random.Int( 5, 10 );
		return this;
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get( Geo.class, "spend" );
	}

	//how much Geo the hero carries
	public static int carried( Hero hero ) {
		Geo g = hero.belongings.getItem( Geo.class );
		return g == null ? 0 : g.quantity();
	}

	//takes the price from the hero's Geo, false when there is not enough
	public static boolean spend( Hero hero, int price ) {
		Geo g = hero.belongings.getItem( Geo.class );
		if (g == null || g.quantity() < price) return false;
		if (g.quantity() == price) {
			g.detachAll( hero.belongings.backpack );
		} else {
			g.quantity( g.quantity() - price );
		}
		QuickSlotButton.refresh();
		return true;
	}

	//Hollow world floors have Geo lying about where other floors have gold
	public static void convertGold( Level level ) {
		if (!"hollow".equals( WorldShuffle.modKey( level ) )) return;
		for (Heap heap : level.heaps.valueList()) {
			for (int i = 0; i < heap.items.size(); i++) {
				Item it = heap.items.get( i );
				if (it instanceof Gold) {
					heap.items.set( i, new Geo( Math.max( 1, it.quantity() ) ) );
				}
			}
		}
	}
}
