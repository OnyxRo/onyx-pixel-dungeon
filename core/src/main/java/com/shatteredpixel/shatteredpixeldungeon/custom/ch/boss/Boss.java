/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. The base class its hard boss arenas share.
 *
 * The mod kept these base stats in static fields, so two bosses alive at once would overwrite each
 * other's numbers and a reloaded save would read whichever boss was built last. They are instance
 * fields here. Each boss still sets them in its own instance initializer, so the behaviour of a
 * single fight is unchanged, and a save and reload rebuilds them with the rest of the monster.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.watabou.utils.Random;

public class Boss extends Mob {

    protected float baseMin;
    protected float baseMax;
    protected float baseAcc;
    protected float baseEva;
    protected float baseHT;
    protected float baseMinDef;
    protected float baseMaxDef;

    protected void initProperty() {
        properties.add(Property.BOSS);
        immunities.add(Grim.class);
        immunities.add(ScrollOfPsionicBlast.class);
        immunities.add(ScrollOfRetribution.class);
        immunities.add(Dread.class);
    }

    protected void initBaseStatus(float min, float max, float acc, float eva, float ht, float mid, float mad) {
        baseMin = min;
        baseMax = max;
        baseAcc = acc;
        baseEva = eva;
        baseHT = ht;
        baseMinDef = mid;
        baseMaxDef = mad;
    }

    protected void initStatus(int exp) {
        defenseSkill = Math.round(baseEva);
        EXP = exp;
        HP = HT = Math.round(baseHT);
    }

    @Override
    public int damageRoll() {
        return Math.round(Random.NormalFloat( baseMin, baseMax ));
    }

    @Override
    public int attackSkill( Char target ) {
        return Math.round(baseAcc);
    }

    @Override
    public int drRoll() {
        return Math.round(Random.NormalFloat(baseMinDef, baseMaxDef));
    }
}
