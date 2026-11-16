package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

import java.util.HashMap;

public class HolyProvidence extends Armor.Glyph {
    private static ItemSprite.Glowing GOLDEN_YELLOW = new ItemSprite.Glowing(0xffbb00);

    @SuppressWarnings("unchecked")
    private static HashMap<Class<?extends FlavourBuff>,Integer> procEffects = new HashMap() {
        { // keys are buff types (which can actually be active if I want), values are duration
            put(FrostImbue.class,      12);
            put(Bless.class,           10);
            put(Adrenaline.class,       8);
        }
    };

    @Override
    public ItemSprite.Glowing glowing() {
        return GOLDEN_YELLOW;
    }

    @SuppressWarnings({"unchecked", "ConstantConditions"})
    @Override
    public int proc(Armor armor, Char attacker, Char defender, int damage) {
        Class<? extends FlavourBuff> buffClass = (Class<?extends FlavourBuff>)Random.oneOf( procEffects.keySet().toArray() );
        if(Random.Int(armor.level()+40) >= 38)
            Buff.prolong(defender, buffClass, Random.Int(6, procEffects.get(buffClass)));
        return damage;
    }
}
