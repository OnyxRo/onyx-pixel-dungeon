package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
public class BASnipingBullet extends Buff {

    {
        type = buffType.POSITIVE;
    }

    @Override
    public int icon() { return BuffIndicator.BA_SNIPING; }

}
