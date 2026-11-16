package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class AnyPushableSheepSprite extends MobSprite {

    public AnyPushableSheepSprite() {
        super();

        texture( "sprites/prismatic/sheep.png" ); //prismatic, the mod's sheep sheet with the puzzle sheep rows

        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new Animation( 8, true );
        idle.frames(frames, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 13, 14, 15, 12);

        run = idle.clone();
        attack = idle.clone();

        die = new Animation( 20, false );
        die.frames( frames, 4 );

        play( idle );
        curFrame = Random.Int( curAnim.frames.length );
    }
}