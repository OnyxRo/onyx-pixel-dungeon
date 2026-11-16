package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

public class A_New_Prayer extends FlavourBuff{//祷告



    {
        type = buffType.POSITIVE;
        actPriority=BUFF_PRIO;
    }
    @Override
    public int icon() {
        return BuffIndicator.BLESS;
    }


}
