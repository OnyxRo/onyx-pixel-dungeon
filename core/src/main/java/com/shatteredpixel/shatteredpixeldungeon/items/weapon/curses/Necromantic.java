package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;

// @see Mob#die
public class Necromantic extends WeaponCurse {
    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
        Buff.affect(defender, Proc.class);
        return damage;
    }

    public static class Proc extends FlavourBuff { }
}
