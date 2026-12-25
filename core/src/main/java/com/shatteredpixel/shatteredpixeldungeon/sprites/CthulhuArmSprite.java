package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.TextureFilm;

//The soft spot at the end of a caught tentacle. The tentacle itself is drawn by CthulhuSprite.
public class CthulhuArmSprite extends MobSprite {

	public CthulhuArmSprite() {
		super();
		texture( CthulhuSprite.DIR + "wound.png" );
		TextureFilm frames = new TextureFilm( texture, 16, 16 );
		idle = new Animation( 8, true );
		idle.frames( frames, 0, 1, 2, 3, 2, 1 );
		run = idle.clone();
		attack = idle.clone();
		attack.looped = false;
		die = attack.clone();
		perspectiveRaise = 0;
		play( idle );
	}

	@Override
	public void turnTo( int from, int to ) {
		//never flipped
	}
}
