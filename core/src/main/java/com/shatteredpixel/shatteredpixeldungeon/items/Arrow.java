/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2018 Evan Debenham
 *
 * Torment Pixel Dungeon
 * Copyright (C) 2018 TrashboxBobylev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Torment PD's arrows, the ammunition for its bows and crossbows (TormentBow).
//The mod kept them as a number in Dungeon, here they are a plain stack in the backpack.
public class Arrow extends Item {

	{
		image = ItemSpriteSheet.ARROW;
		stackable = true;
	}

	public Arrow() {
		this( 1 );
	}

	public Arrow( int value ) {
		this.quantity(value);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_THROW);
		return actions;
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
	public Item random() {
		quantity = Random.IntRange( 20, 50 );
		return this;
	}

	@Override
	public int value() {
		return quantity;
	}
}
