package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class VerticalSheepSprite extends MobSprite {

    public VerticalSheepSprite() {
        super();

        texture( "sprites/prismatic/sheep.png" ); //prismatic, the mod's sheep sheet with the puzzle sheep rows

        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new Animation( 8, true );
        idle.frames(frames, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 9, 10, 11, 8);

        run = idle.clone();
        attack = idle.clone();

        die = new Animation( 20, false );
        die.frames( frames, 4 );

        play( idle );
        curFrame = Random.Int( curAnim.frames.length );
    }
}