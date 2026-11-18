package com.shatteredpixel.shatteredpixeldungeon.items.potions.mini;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class PotionOfPhantom extends MiniPotion {
    //明目试剂
    {
        icon = ItemSpriteSheet.Icons.POTION_PHANTOM;

    }

    @Override
    public void apply(Hero hero) {
        identify();
        Buff.affect(hero, PotionOfPhantom.PhantomMini.class).set(1);
    }

    public static class PhantomMini extends Buff {

        {
            type = buffType.POSITIVE;
        }

        private int levelsLeft;
        public static final int VISION_BONUS = 2;


        public void set(int levels) {
            levelsLeft = levels;
        }

        //the mod added Buff.visionModifier() to its own core. Here the buff sets viewDistance
        //itself, the way Light does.
        @Override
        public boolean attachTo( Char target ) {
            if (super.attachTo( target )) {
                heroLvl = (target instanceof Hero) ? ((Hero) target).lvl : 0;
                if (target instanceof Hero && Dungeon.level != null) {
                    target.viewDistance = Math.max(Dungeon.level.viewDistance,
                            Dungeon.level.viewDistance + VISION_BONUS);
                    Dungeon.observe();
                }
                return true;
            }
            return false;
        }

        @Override
        public void detach() {
            Char t = target;
            super.detach();
            if (t instanceof Hero && Dungeon.level != null) {
                t.viewDistance = Dungeon.level.viewDistance;
                Dungeon.observe();
            }
        }

        @Override
        public int icon() {
            return BuffIndicator.MINIPOTION;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0.6f, 0.94f, 1.0f);
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(levelsLeft);
        }

        private int heroLvl;

        //the mod hooked Hero.lvlUp for this. Watching the hero's level here keeps it out of core.
        @Override
        public boolean act() {
            spend(TICK);
            if (target instanceof Hero) {
                if (Dungeon.level != null) {
                    target.viewDistance = Math.max(Dungeon.level.viewDistance,
                            Dungeon.level.viewDistance + VISION_BONUS);
                }
                while (((Hero) target).lvl > heroLvl) {
                    heroLvl++;
                    onLevelUp();
                    if (target == null) return true;
                }
            }
            return true;
        }

        public void onLevelUp(){
            levelsLeft --;
            if (levelsLeft <= 0){
                detach();
            }
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", levelsLeft);
        }

        private static final String LEVELS_LEFT = "levelsLeft";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(LEVELS_LEFT, levelsLeft);
            bundle.put("heroLvl", heroLvl);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            levelsLeft = bundle.getInt(LEVELS_LEFT);
            heroLvl = bundle.getInt("heroLvl");
        }
    }
}
