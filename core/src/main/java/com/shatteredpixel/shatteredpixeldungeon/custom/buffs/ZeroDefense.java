/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. While this is on a character, nothing it wears
 * or grows blocks any of the damage coming at it.
 *
 * Changes from the mod. The mod showed the buff and never read it, so armour kept working as
 * normal. Char.attack asks apply() now, behind the mods unlock gate so a locked copy of the game
 * never runs it.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class ZeroDefense extends FlavourBuff {
    {
        type = buffType.NEUTRAL;
        announced = true;
    }

    /** The armour this defender actually has, which is none while the buff is on. */
    public static int apply( Char defender, int dr ){
        //the cheap check comes first, this runs on every blow anything lands
        if (dr <= 0 || defender == null || defender.buff(ZeroDefense.class) == null) return dr;
        return ModsUnlock.locked() ? dr : 0;
    }

    @Override
    public int icon() {
        return BuffIndicator.VULNERABLE;
    }

    @Override
    public void tintIcon(Image icon) {
        icon.hardlight(.3f, .2f, .5f);
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", dispTurns());
    }
}
