package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

public class A_New_InstantHeal extends Buff{//每次在角色行动后增加1滴血

    {
        actPriority=1;
    }

    @Override
    public boolean act() {

        int addHp = 1;
        int actualAddHp=Math.min(addHp,target.HT-target.HP);
        target.HP+=actualAddHp;
        detach();
        return true;
    }
}
