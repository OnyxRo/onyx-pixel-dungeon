package com.shatteredpixel.shatteredpixeldungeon.items.potions.mini;


import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfEarthenArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShielding;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShroudingFog;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStamina;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class MiniPotion extends Potion {
    {
        //sprite = equivalent potion sprite but one row down
    }

    public static final LinkedHashMap<Class<?extends Potion>, Class<?extends MiniPotion>> regToMini = new LinkedHashMap<>();
    public static final LinkedHashMap<Class<?extends MiniPotion>, Class<?extends Potion>> miniToReg = new LinkedHashMap<>();
    static{
        regToMini.put(PotionOfStrength.class, PotionOfBurst.class);
        miniToReg.put(PotionOfBurst.class, PotionOfStrength.class);

        regToMini.put(PotionOfExperience.class, PotionOfEpiphany.class);
        miniToReg.put(PotionOfEpiphany.class, PotionOfExperience.class);

        regToMini.put(PotionOfFrost.class, PotionOfFrozen.class);
        miniToReg.put(PotionOfFrozen.class, PotionOfFrost.class);

        regToMini.put(PotionOfHaste.class, PotionOfSwift.class);
        miniToReg.put(PotionOfSwift.class, PotionOfHaste.class);

        regToMini.put(PotionOfHealing.class, PotionOfFirstAid.class);
        miniToReg.put(PotionOfFirstAid.class, PotionOfHealing.class);

        regToMini.put(PotionOfInvisibility.class, PotionOfMimicry.class);
        miniToReg.put(PotionOfMimicry.class, PotionOfInvisibility.class);

        regToMini.put(PotionOfLevitation.class, PotionOfPrance.class);
        miniToReg.put(PotionOfPrance.class, PotionOfLevitation.class);

        regToMini.put(PotionOfLiquidFlame.class, PotionOfBurning.class);
        miniToReg.put(PotionOfBurning.class, PotionOfLiquidFlame.class);

        regToMini.put(PotionOfMindVision.class, PotionOfPhantom.class);
        miniToReg.put(PotionOfPhantom.class, PotionOfMindVision.class);

        regToMini.put(PotionOfParalyticGas.class, PotionOfWithstand.class);
        miniToReg.put(PotionOfWithstand.class, PotionOfParalyticGas.class);

        regToMini.put(PotionOfPurity.class, PotionOfDispelling.class);
        miniToReg.put(PotionOfDispelling.class, PotionOfPurity.class);

        regToMini.put(PotionOfToxicGas.class, PotionOfVenom.class);
        miniToReg.put(PotionOfVenom.class, PotionOfToxicGas.class);

    }

    @Override
    //MiniPotion itself is not one of the twelve, so every lookup here has to stand a null
    public boolean isKnown() {
        Class<? extends Potion> reg = miniToReg.get(this.getClass());
        return anonymous || reg == null || (handler != null && handler.isKnown( reg ));
    }

    @Override
    public void setKnown() {
        Class<? extends Potion> reg = miniToReg.get(this.getClass());
        if (reg != null && handler != null && !isKnown()) {
            handler.know(reg);
            updateQuickslot();
        }
    }

    //the mod's sheet keeps a mini copy of every potion colour 48 cells below the potion row. Here the
    //mini row was copied into a row of its own, so the colour is looked up instead of offset.
    private static final int[] MINI_IMAGES = new int[]{
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_CRIMSON,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_AMBER,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_GOLDEN,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_JADE,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_TURQUOISE,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_AZURE,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_INDIGO,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_MAGENTA,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_BISTRE,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_CHARCOAL,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_SILVER,
            com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MINI_IVORY
    };

    @Override
    public void reset() {
        super.reset();
        if (handler != null && handler.contains(miniToReg.get(this.getClass()))) {
            int i = handler.image(miniToReg.get(this.getClass()))
                    - com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.POTION_CRIMSON;
            if (i >= 0 && i < MINI_IMAGES.length) image = MINI_IMAGES[i];
            color = handler.label(miniToReg.get(this.getClass()));
        }
    }

    @Override
    public int value() {
        Potion reg = miniToReg.containsKey(getClass()) ? Reflection.newInstance(miniToReg.get(getClass())) : null;
        return reg == null ? super.value() : (int)(reg.value() * 0.5f);
    }

    @Override
    public int energyVal() {
        Potion reg = miniToReg.containsKey(getClass()) ? Reflection.newInstance(miniToReg.get(getClass())) : null;
        return reg == null ? super.energyVal() : (int)(reg.energyVal() * 0.5f);
    }

    public static class PotionToMini extends Recipe {

        @Override
        public boolean testIngredients(ArrayList<Item> ingredients) {
            //the mod put this behind its own Mini Potions challenge, which was not ported. Here it is
            //the only way to get a mini potion, so it is always on (Recipe locks it in a plain run).
            if (ingredients.size() == 1 &&
                    regToMini.containsKey(ingredients.get(0).getClass())){
                return true;
            }

            return false;
        }

        @Override
        // 合成消耗0点能量
        public int cost(ArrayList<Item> ingredients) {
            return 0;
        }

        @Override
        public Item brew(ArrayList<Item> ingredients) {
            Item ingredient = ingredients.get(0);
            // 消耗1个单位原料药水
            ingredient.quantity(ingredient.quantity() - 1);

            // 生成2个单位的迷你药水
            MiniPotion mini = (MiniPotion)Reflection.newInstance(regToMini.get(ingredient.getClass()));
            if (mini != null) { mini.quantity(2);}
            return mini;
        }

        @Override
        public Item sampleOutput(ArrayList<Item> ingredients) {
            // 返回2个单位的迷你药水
            MiniPotion mini = (MiniPotion)Reflection.newInstance(regToMini.get(ingredients.get(0).getClass()));
            if (mini != null) { mini.quantity(2);}
            return mini;
        }
    }
}
