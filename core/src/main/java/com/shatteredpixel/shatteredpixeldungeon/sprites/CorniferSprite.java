/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2020 Evan Debenham
 *
 * Hollow Dungeon
 * Copyright (C) 2020-2020 Pierre Schrodinger
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

//ported from Hollow Dungeon, the mapmaker Cornifer
public class CorniferSprite extends MobSprite {

	public CorniferSprite() {
		super();

		texture( Assets.Sprites.CORNIFER );

		TextureFilm frames = new TextureFilm( texture, 58, 31 );

		idle = new Animation( 8, true );
		idle.frames( frames, 0, 1, 2, 1, 1, 0, 0, 0, 0, 0, 0, 0, 3, 3, 3, 0, 0 );

		run = new Animation( 12, true );
		run.frames( frames, 0 );

		attack = new Animation( 12, false );
		attack.frames( frames, 0 );

		die = new Animation( 12, false );
		die.frames( frames, 0 );

		play( idle );
	}
}
