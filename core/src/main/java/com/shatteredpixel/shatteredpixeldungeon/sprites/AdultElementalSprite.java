package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class AdultElementalSprite extends MobSprite {
    public AdultElementalSprite() {
        super();

        texture( Assets.Sprites.ADULTELEMENTAL );

        TextureFilm frames = new TextureFilm( texture, 12, 14 );

        idle = new Animation( 10, true );
        idle.frames( frames, 0, 1, 2 );

        run = new Animation( 12, true );
        run.frames( frames, 0, 1, 3 );

        attack = new Animation( 15, false );
        attack.frames( frames, 4, 5, 6 );

        zap = attack.clone();

        die = new Animation( 15, false );
        die.frames( frames, 7, 8, 9, 10, 11, 12, 13, 12 );

        play( idle );
    }

    //without this its fire bolt never landed, and its turn never ended
    @Override
    public void zap( int cell ) {
        super.zap( cell );

        MagicMissile.boltFromChar( parent, MagicMissile.FIRE, this, cell, new Callback() {
            @Override
            public void call() {
                ((Elemental) ch).onZapComplete();
            }
        } );
        Sample.INSTANCE.play( Assets.Sounds.ZAP );
    }

    @Override
    public void onComplete( Animation anim ) {
        if (anim == zap) idle();
        super.onComplete( anim );
    }
}
