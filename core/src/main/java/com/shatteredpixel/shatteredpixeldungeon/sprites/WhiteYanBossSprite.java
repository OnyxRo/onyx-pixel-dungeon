package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.peach.WhiteYan;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;

public class WhiteYanBossSprite extends MobSprite {

    private Animation cast;

    public WhiteYanBossSprite() {
        texture( Assets.Sprites.WHITEYAN );

        TextureFilm textureFilm = new TextureFilm(this.texture, 16, 16); //the sheet is 5 frames of 16, Magic Ling asked for 24 and frames past 100, so the sprite never built (crash bfaed6d6)

        idle = new MovieClip.Animation(9, true);
        idle.frames(textureFilm, 0,1,0,1);

        attack = new Animation( 20, false );
        attack.frames( textureFilm, 2, 3, 4 );

        cast = attack.clone();

        run = new MovieClip.Animation(10, true);
        run.frames(textureFilm, 0, 1);

        die = new MovieClip.Animation(10, false);
        die.frames(textureFilm, 0);

        play(this.idle);
    }

    @Override
    public void attack( int cell ) {
        if (!Dungeon.level.adjacent(cell, ch.pos)) {

            MagicMissile.boltFromChar( parent,
                    MagicMissile.SHAMAN_PURPLE,
                    this,
                    cell, () -> ((WhiteYan)ch).onZapComplete());
            Sample.INSTANCE.play( Assets.Sounds.ZAP );
            turnTo( ch.pos , cell );
            play( cast );
        } else {
            super.attack( cell );
        }
    }

    @Override
    public void link( Char ch ) {
        super.link( ch );
        scale.set(0.75f);
    }

}
