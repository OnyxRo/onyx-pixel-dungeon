package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class A_New_Gravitometer extends Trinket{

    {
        image = ItemSpriteSheet.A_New_Gravitometer;
    }

    @Override
    protected void onDetach() {
        super.onDetach();
        if(Dungeon.hero!=null){
            Buff.detach(Dungeon.hero, GravitiFloating.class);
        }

    }

    @Override
    public boolean collect(Bag container) {
        if(Dungeon.hero==null){
            return super.collect(container);
        }
        Buff.affect(Dungeon.hero,GravitiFloating.class);
        return super.collect(container);
    }

    @Override
    protected int upgradeEnergyCost() {
        return Integer.MAX_VALUE;
    }

    @Override
    public int level() {//锁死等级，无法升级
        return 0;
    }

    @Override
    public String statsDesc() {
        return Messages.get(this,"stats_desc");
    }

    public static class GravitiFloating extends Buff{
        {
            actPriority=101;
        }

        @Override
        public boolean attachTo(Char target) {
            if (super.attachTo(target)) {
                target.flying = true;
                Roots.detach(target, Roots.class);
                return true;
            }
            return false;
        }

        @Override
        public void detach() {
            boolean hasLevitation = false;
            for (Buff buff : target.buffs()) {
                if (buff instanceof Levitation) {
                    hasLevitation = true;
                    break;
                }
            }
            if (!hasLevitation) {
                target.flying = false;
            }
            super.detach();
        }
    }
}
