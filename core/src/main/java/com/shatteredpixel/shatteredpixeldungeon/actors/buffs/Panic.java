package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;


import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;


public class Panic extends FlavourBuff {
    {
        type = buffType.NEGATIVE;
        announced = true;
        revivePersists = false;
    }

    public static final float DURATION=30f;
    @Override
    public int icon() {
        return BuffIndicator.TERROR;
    }
    @Override
    public boolean attachTo( Char target ) {
        GLog.w(Messages.get(this,"get"));
        return super.attachTo(target);
    }
    /*
    @Override
    public  boolean act(){
        Reason.panicReason(target, Random.Int(1,3));
        return true;
    }

     */


}
