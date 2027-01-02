package com.shatteredpixel.shatteredpixeldungeon.items.herospells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.towers.TowerTntLog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

import java.util.HashSet;

public class AbTrPlanB extends HeroSpell{

    {
        image = ItemSpriteSheet.HEROSPELL_TR_PLANB;
    }

    @Override
    public void cast() {
        super.cast();
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
        HashSet<Mob> mobsmoconcur = new HashSet<>(com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.mobs);
        HashSet<Mob> mobsmoconcurfiltered = new HashSet<>();
        for (Mob mob : mobsmoconcur){
            if (mob instanceof TowerTntLog && mob.alignment == Char.Alignment.ALLY){
                mobsmoconcurfiltered.add(mob);
            }
        }
        for (Mob mob : mobsmoconcurfiltered){
            mob.die(this);
        }
    }

    @Override
    protected int castCooldown() {
        return 50;
    }
}
