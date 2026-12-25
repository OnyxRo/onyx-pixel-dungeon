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

	//what it took from the hero floats over the tip
	private ItemSprite item;

	@Override
	public void update() {
		super.update();
		com.shatteredpixel.shatteredpixeldungeon.items.Item i = ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm
				? ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm) ch).held() : null;
		if (i != null && item == null && parent != null){
			item = new ItemSprite( i );
			parent.add( item );
		} else if (i == null && item != null){
			item.killAndErase();
			item = null;
		}
		if (item != null){
			item.x = x + (width() - item.width()) / 2;
			item.y = y - 9;
		}
	}

	@Override
	public void kill() {
		if (item != null) item.killAndErase();
		item = null;
		super.kill();
	}

	@Override
	public void turnTo( int from, int to ) {
		//never flipped
	}
}
