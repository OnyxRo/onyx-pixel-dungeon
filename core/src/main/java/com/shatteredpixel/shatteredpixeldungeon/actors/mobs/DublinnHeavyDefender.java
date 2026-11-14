package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DublinnHeavyDefenderSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class DublinnHeavyDefender extends DublinnSnifferHound {
    //raw GreatCrab,well that extend sounds stupid

    {
        spriteClass = DublinnHeavyDefenderSprite.class;

        HP = HT = 25;
        defenseSkill = 0; //see damage()
        baseSpeed = 1f;

        EXP = 6;

        state = WANDERING;

        properties.add(Property.MINIBOSS);
    }

    private int moving = 0;

    @Override
    protected boolean getCloser( int target ) {
        //this is used so that the crab remains slower, but still detects the player at the expected rate.
        moving++;
        if (moving < 3) {
            return super.getCloser( target );
        } else {
            moving = 0;
            return true;
        }

    }

    @Override
    public void damage( int dmg, Object src ){
        //crab blocks all attacks originating from the hero or enemy characters or traps if it is alerted.
        //All direct damage from these sources is negated, no exceptions. blob/debuff effects go through as normal.
        if ((enemySeen && state != SLEEPING && paralysed == 0)
                && (src instanceof Wand || src instanceof Char)){
            GLog.n( Messages.get(this, "noticed") );
            sprite.showStatus( CharSprite.NEUTRAL, Messages.get(this, "blocked") );
        } else {
            super.damage( dmg, src );
        }
    }



    @Override
    public void die( Object cause ) {
        super.die( cause );


        Dungeon.level.drop( new MysteryMeat(), pos );
        Dungeon.level.drop( new MysteryMeat(), pos ).sprite.drop();
    }
}
