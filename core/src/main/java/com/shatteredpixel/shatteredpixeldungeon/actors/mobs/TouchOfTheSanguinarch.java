package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TouchOfTheSanguinarchSprite;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class TouchOfTheSanguinarch extends Mob {

    {
        spriteClass = TouchOfTheSanguinarchSprite.class;

        HP = HT = 4;
        defenseSkill = 6;

        EXP = 4;
        maxLvl = 9;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange( 1, 6 );
    }

    @Override
    public int attackSkill( Char target ) {
        return 15;
    }

    @Override
    public void damage( int dmg, Object src ) {

        if(dmg>0) dmg = 1;

        super.damage(dmg,src);
    }



}
