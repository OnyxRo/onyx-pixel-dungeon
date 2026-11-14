/*
 * Expanded Shattered Pixel Dungeon, by ArmandosLP. Sprite credit @D3aht.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.expanded.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class WanderingImpSprite extends MobSprite {

	public WanderingImpSprite() {
		super();

		//the mod's imp sheet, the Wanderer is drawn on its second row
		texture( Assets.Sprites.WANDERING_IMP );

		TextureFilm frames = new TextureFilm( texture, 12, 14 );
		int c = 5;

		idle = new Animation( 5, true );
		idle.frames( frames,
				c, c, c, c, c, c, c, c, c, c, c, c, c, c, c+1, c+1, c+1,
				c, c, c, c, c, c, c, c, c, c, c, c, c, c, c+2, c+2 );

		run = new Animation( 20, true );
		run.frames( frames, c );

		attack = new Animation( 20, false );
		attack.frames( frames, c );

		die = new Animation( 10, false );
		die.frames( frames, c, c, c, c, c, c, c, c+1, c+1 );

		play( idle );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == die) {
			emitter().burst( Speck.factory( Speck.WOOL ), 15 );
			killAndErase();
		} else {
			super.onComplete( anim );
		}
	}
}
