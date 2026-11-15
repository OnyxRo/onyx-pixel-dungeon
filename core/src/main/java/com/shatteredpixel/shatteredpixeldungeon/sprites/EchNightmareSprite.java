/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

//ech, Ech PD's abyssal nightmare, drawn as a pseudo rat (the mod's AbyssalSprite)
public class EchNightmareSprite extends MobSprite {

	public static final String TEXTURE = "sprites/ech/pseudo_rat.png";
	private static final String[] SOUNDS = {
			"sounds/ech/abyssal_1.mp3", "sounds/ech/abyssal_2.mp3", "sounds/ech/abyssal_3.mp3",
			"sounds/ech/abyssal_4.mp3", "sounds/ech/abyssal_5.mp3", "sounds/ech/abyssal_6.mp3"};

	private Emitter cloud;

	public EchNightmareSprite() {
		super();

		texture( TEXTURE );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 10, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 15, true );
		run.frames( frames, 6, 7, 8, 9, 10);

		attack = new Animation( 15, false );
		attack.frames( frames, 2, 3, 4, 5, 0 );

		die = new Animation( 32, false );
		die.frames( frames, 11, 12, 13, 14 );

		play( idle );
	}

	@Override
	public int blood() {
		return 0x88000000;
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (cloud == null) {
			cloud = emitter();
			cloud.pour( Speck.factory( Speck.SMOKE ), 0.105f );
		}
	}

	@Override
	public void update() {
		super.update();
		if (cloud != null) {
			cloud.visible = visible;
		}
		if (visible){
			//the mod pushed a generator here and never popped it, this keeps the dungeon's rolls apart
			Random.pushGenerator();
			if (Random.Int(48) == 0) Sample.INSTANCE.play(Random.element(SOUNDS), 0.5f);
			Random.popGenerator();
		}
	}

	@Override
	public void kill() {
		super.kill();
		if (cloud != null) {
			cloud.on = false;
		}
	}
}
