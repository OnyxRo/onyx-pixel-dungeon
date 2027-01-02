package com.shatteredpixel.shatteredpixeldungeon.items.herospells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KeenEye;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

public class AbVision extends HeroSpell {
    {
        image = ItemSpriteSheet.HEROSPELL_INSIGHT;
    }

    @Override
    public void cast() {
        super.cast();
        Sample.INSTANCE.play(Assets.Sounds.READ);
        Buff.affect(Dungeon.hero, MindVision.class, 15 + Dungeon.hero.lvl);
        Buff.affect(Dungeon.hero, KeenEye.class, 15 + Dungeon.hero.lvl);
    }

    @Override
    protected int castCooldown() {
        return 180;
    }
}
