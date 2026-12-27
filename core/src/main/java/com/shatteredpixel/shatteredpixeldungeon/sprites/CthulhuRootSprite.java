package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.TextureFilm;

//One of the eight round him, as something to hit. CthulhuSprite draws the tentacle, this is only where it stands
public class CthulhuRootSprite extends MobSprite {

	public CthulhuRootSprite() {
		super();
		texture( CthulhuSprite.DIR + "wound.png" );
		idle = new Animation( 1, true );
		idle.frames( new TextureFilm( texture, 16, 16 ), 0 );
		run = attack = die = operate = zap = idle.clone();
		attack.looped = false;
		perspectiveRaise = 0;
		renderShadow = false;
		play( idle );
	}

	@Override
	protected void setupMonsterUnknown() {
	}

	@Override
	public void draw() {
		//nothing of its own
	}

	@Override
	public void turnTo( int from, int to ) {
	}
}
