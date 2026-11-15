package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.sprites.UnknownSprite;
import com.watabou.utils.Random;

public class Unknown extends Mob {

    {
        spriteClass = UnknownSprite.class;

        HP = HT = 6;
        defenseSkill = 25;

        EXP = 3;
        maxLvl = 7;

        loot = Generator.Category.POTION;
        lootChance = 0.25f;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(1, 4);
    }

    @Override
    public int attackSkill(Char target) {
        return 12;
    }

}
