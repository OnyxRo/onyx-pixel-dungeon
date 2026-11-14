package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DublinnPhalanxInfantrySprite;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class DublinnPhalanxInfantry extends Mob {

    //raw Slime

    {
        spriteClass = DublinnPhalanxInfantrySprite.class;

        HP = HT = 22;
        defenseSkill = 5;

        EXP = 4;
        maxLvl = 9;

        lootChance = 0.2f; //by default, see lootChance()
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange( 2, 6 );
    }

    @Override
    public int attackSkill( Char target ) {
        return 12;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (dmg >= 6){
            //takes 6/7/8/9/10/11 dmg at 6/8/11/15/20/26 incoming dmg
            dmg = 5 + (int)(Math.sqrt(8*(dmg - 5) + 1) - 1)/2;
        }
        super.damage(dmg, src);
    }


    @Override
    public float lootChance(){
        //each drop makes future drops 1/3 as likely
        // so loot chance looks like: 1/5, 1/15, 1/45, 1/135, etc.
        return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.SLIME_WEP.count);
    }

    @Override
    public Item createLoot() {
        Dungeon.LimitedDrops.SLIME_WEP.count++;
        Generator.Category c = Generator.Category.WEP_T2;
        MeleeWeapon w = (MeleeWeapon) Reflection.newInstance(c.classes[Random.chances(c.probs)]);
        w.random();
        w.level(0);
        return w;
    }

}
