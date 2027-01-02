package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class DamageGear  extends MissileWeapon{
    {
        image = ItemSpriteSheet.GEAR;
        hitSound = Assets.Sounds.HIT;
        hitSoundPitch = 1.1f;

        bones = false;

        tier = 1;
        baseUses = 5;
        sticky = false;
    }


    @Override
    public int max(int lvl) {
        return  4 + 2*lvl;
    }

    @Override
    public int min(int lvl) {
        return  2 + lvl;
    }
    public static final String AC_FIX = "fix";
    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions( hero );
        if(hero.heroClass== HeroClass.DM400){
            actions.add(AC_FIX);
        }

        return actions;
    }
    @Override
    public void execute( Hero hero, String action ) {

        super.execute(hero, action);

        if (action.equals(AC_FIX)) {
            int heal=Math.min((int) Math.ceil(durability / durabilityPerUse()),hero.HT/2);
            detach(hero.belongings.backpack);
            hero.heal(heal);
            durability=MAX_DURABILITY;
            hero.spendAndNext(1f);
        }
    }
}
