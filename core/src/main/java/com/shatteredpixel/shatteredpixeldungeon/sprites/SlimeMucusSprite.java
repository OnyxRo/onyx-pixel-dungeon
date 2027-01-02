package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class SlimeMucusSprite extends MobSprite{



    public SlimeMucusSprite(){
        super();
        if(0==1){
            texture( Assets.Sprites.SLIMEMUCUS1 );
        }else if(0==2){
            texture( Assets.Sprites.SLIMEMUCUS2 );
        }else if(0==3){
            texture( Assets.Sprites.SLIMEMUCUS3 );
        }else if(0==4){
            texture( Assets.Sprites.SLIMEMUCUS4 );
        }else{
            texture( Assets.Sprites.SLIMEMUCUS );
        }

        TextureFilm frames = new TextureFilm( texture, 20, 16 );

        idle = new Animation( 8, true );
        idle.frames( frames, 0);

        run = idle.clone();
        attack = idle.clone();

        die = new Animation( 20, false );
        die.frames( frames, 0 );

        play( idle );
        curFrame = Random.Int( curAnim.frames.length );

    }

    @Override
    public int blood() {
        return 0x000800FF;
    }
}
