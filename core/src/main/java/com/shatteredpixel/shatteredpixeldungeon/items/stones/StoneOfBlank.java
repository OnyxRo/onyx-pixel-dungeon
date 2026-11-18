package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfBlank;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class StoneOfBlank extends Runestone {
    {
        image = ItemSpriteSheet.STONE_BLANK;
    }

    @Override
    protected void activate(int cell) {

    }

    @Override
    public int value() {
        return 1 * quantity;
    }

    @Override
    public int energyVal() {
        return 0;
    }

    //greedy, Greedy PD. A blank runestone comes out of the pot as a runestone of some other kind.
    public static class RuneActivation extends Recipe {

        @Override
        public boolean testIngredients(ArrayList<Item> ingredients) {
            for (Item i : ingredients) {
                if (i instanceof StoneOfBlank) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public int cost(ArrayList<Item> ingredients) {
            return 3;
        }

        @Override
        public Item brew(ArrayList<Item> ingredients) {
            for (Item i : ingredients){
                i.quantity(i.quantity()-1);
            }

            Item w = Generator.randomUsingDefaults(Generator.Category.STONE);
            w.collect();

            return sampleOutput(null);
        }

        @Override
        public Item sampleOutput(ArrayList<Item> ingredients) {
            return new Runestone.PlaceHolder();
        }
    }

}
