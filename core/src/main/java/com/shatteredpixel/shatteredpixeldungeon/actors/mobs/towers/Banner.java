package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Inspired;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FlagFriendSprite;
import com.watabou.utils.PathFinder;

public class Banner extends TowerCTotem{
    //gives a bit of damage speed boost
    {
        HP = HT = 10;
        spriteClass = FlagFriendSprite.class;
        abTimeMax = 15;
        upgCount = 0;
        sellable = false;
    }
    protected void useAbility(int cell){
        Char ch = Char.findChar(cell);
        if (ch!=null){
            if (!(ch instanceof TowerNotliving)){
                if (ch.buff(Inspired.class) == null) Buff.affect(ch, Inspired.class);
                else ch.buff(Inspired.class).add(1);
            }
            ch.heal(1 + Dungeon.hero.lvl/3);
        }
    }
    protected void searchAndUse(){
        WandOfBlastWave.BlastWave.blast(pos);
        for (int i : PathFinder.NEIGHBOURS25) if (Char.findChar(pos+i)!=null){
            Char ch = Char.findChar(pos + i);
            if (ch.alignment==alignment && ch != this)
                useAbility(pos+i);
        }
    }
}
