package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public abstract class WeaponCurse extends Weapon.Enchantment {
    public static ItemSprite.Glowing GLOWING = new ItemSprite.Glowing( 0x000000 ); // black

    @Override
    public String name() {
        return name( Messages.get(Item.class, "curse"));
    }

    @Override
    public boolean curse() {
        return true;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return GLOWING;
    }
}
