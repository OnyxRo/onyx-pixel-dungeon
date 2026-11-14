package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class DublinnSniperSprite extends MobSprite {

    public DublinnSniperSprite() {
        super();

        texture(Assets.Sprites.DUBLINNSNIPER);

        TextureFilm frames = new TextureFilm(texture, 40, 40);

        idle = new Animation(5, true);
        idle.frames(frames, 0,1,2,3,4);

        run = new Animation(10, true);
        run.frames(frames, 9,10,11,12,13,14);

        attack = new Animation(10, false);
        attack.frames(frames, 18, 19, 20, 21, 22, 23, 24,25,26);

        die = new Animation(10, false);
        die.frames(frames, 27, 28, 29, 30, 31);

        play(idle);
    }

    private Animation cast;

    @Override
    public void attack( int cell ) {
        if (!Dungeon.level.adjacent(cell, ch.pos)) {
            ((MissileSprite)parent.recycle( MissileSprite.class )).
                    reset( ch.pos, cell, new Item(){
                    {
                        image = ItemSpriteSheet.RBA_SINGLE_BULLET;
                    }
                    }, new Callback() {
                        @Override
                        public void call() {
                            ch.onAttackComplete();
                        }
                    });
            play( cast );
            turnTo( ch.pos , cell );
        } else {
            super.attack( cell );
        }
    }
}
