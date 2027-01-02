package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;

public class TestStatue extends Mob {
    {
        spriteClass = StatueSprite.class;

        HP = HT = 2100000000;
        defenseSkill = 0;

        EXP = 4;

        state = PASSIVE;

        properties.add(Property.IMMOVABLE);
        properties.add(Property.BOSS);
        properties.add(Property.STATIC);
    }
    @Override
    protected boolean act() {
        alerted = false;
        HP=HT;
        return super.act();

    }




    @Override
    public void beckon(int cell) {
        //do nothing
    }

    @Override
    protected boolean getCloser(int target) {
        return false;
    }

    public static void spawn(Level level) {
        if (Dungeon.depth == 0 ) {

            TestStatue testStatue = new TestStatue();
            //level.randomRespawnCell(testStatue);
            testStatue.pos=level.width()+1;
            level.mobs.add( testStatue );

        }
    }





    @Override
    public boolean reset() {
        return true;
    }

    @Override
    public int damageRoll() {
        return 0;
    }

    @Override
    public int drRoll() {
        return super.drRoll();
    }


}
