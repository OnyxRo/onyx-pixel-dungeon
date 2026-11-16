package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;

public class AbyssCreationSprite extends MobSprite{
    private Emitter teleParticles;
    public AbyssCreationSprite(){
        super();
        texture(Assets.Sprites.ABYSS_CREATION);
        TextureFilm frames = new TextureFilm( texture, 32, 32 );

        idle = new Animation( 2, true );
        idle.frames( frames, 0, 0, 0, 1 );

        run = new Animation( 7, true );
        run.frames( frames, 0,8, 9, 10, 10, 12 );

        attack = new Animation( 15, false );
        attack.frames( frames, 3, 4, 5, 6, 7 );

        die = new Animation( 10, false );
        die.frames( frames, 13, 14, 15, 16,17,18,19 );

        play( idle );
    }
    @Override
    public void link(Char ch) {
        super.link(ch);

        teleParticles = emitter();
        teleParticles.autoKill = false;
        teleParticles.pour(ElmoParticle.FACTORY, 0.05f);
        teleParticles.on = false;
    }
    @Override
    public void update() {
        super.update();
        if (teleParticles != null){
            teleParticles.pos( this );
            teleParticles.visible = visible;
        }
    }
    public void teleParticles(boolean value){
        if (teleParticles != null) teleParticles.on = value;
    }
    @Override
    public synchronized void play(Animation anim, boolean force) {
        if (teleParticles != null) teleParticles.on = false; // 切换动画时关闭传送粒子
        super.play(anim, force);
    }
    @Override
    public void kill() {
        super.kill();
        if (teleParticles != null) {
            teleParticles.on = false; // 死亡后关闭粒子
        }
    }

}
