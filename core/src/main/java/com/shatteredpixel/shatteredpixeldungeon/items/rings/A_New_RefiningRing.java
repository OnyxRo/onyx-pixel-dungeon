package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class A_New_RefiningRing extends Ring{//精炼戒指

    {
        icon = ItemSpriteSheet.Icons.RING_ACCURACY;
        //Onyx: outside the ring deck, so it keeps one look and is always known
        image = ItemSpriteSheet.RING_DIAMOND;
        buffClass = ByRingLevelUp.class;//关联buff，告诉游戏，这个戒指关联的是这个buff
    }

    @Override
    public String upgradeStat1(int level) {
        if (cursed && cursedKnown) level = Math.min(-1, level-3);
        return Messages.decimalFormat("#",level+1);
    }

    public static int ByRingLevelUpMultiplier(Char target){
        return getBuffedBonus(target,ByRingLevelUp.class);
    }

    @Override
    public boolean isKnown() {
        return true;
    }

    //Onyx: the bonus the hero's weapons and armor get, called from Weapon and Armor buffedLvl
    public static int bonus(Item item){
        if (Dungeon.hero == null) return 0;
        int b = getBuffedBonus(Dungeon.hero, ByRingLevelUp.class);
        if (b == 0 || !Dungeon.hero.belongings.contains(item)) return 0;
        return b;
    }

    @Override
    protected RingBuff buff() {//创建buff实例
        return new ByRingLevelUp();
    }

    public String statsInfo(){
        if (isIdentified()){
            String info = Messages.get(this, "stats",
                    Messages.decimalFormat("#", soloBonus()));
            if (isEquipped(Dungeon.hero) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero)){
                info += "\n\n" + Messages.get(this, "combined_stats",
                        Messages.decimalFormat("#", combinedBuffedBonus(Dungeon.hero)));
            }
            return info;
        } else {
            return Messages.get(this, "typical_stats", Messages.decimalFormat("#", 1));
        }
    }

    public class ByRingLevelUp extends RingBuff{

    }
}
