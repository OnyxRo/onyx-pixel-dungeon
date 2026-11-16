package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Reborn extends ChallengedCurse {
	private static final ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x000000 );

	@Override
	public boolean curse() {
		return true;
	}

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		if ( !(attacker instanceof Hero) ) return damage;
		if ( weapon.unique || ((Hero) attacker).belongings.weapon != weapon ) {
			weapon.enchant( com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.randomCurse( java.util.Collections.singletonList( Reborn.class ) ) );
		} else {
			Item changed = ScrollOfTransmutation.changeItem( weapon );
			if ( changed instanceof Weapon ) {
				Weapon w = (Weapon) changed;
				//the new weapon keeps the curse, as the mod's transmutation did under its challenge
				w.cursed = true;
				if ( !w.hasCurseEnchant() ) w.enchant( com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.randomCurse( java.util.Collections.<Class<? extends Weapon.Enchantment>>emptyList() ) );
				((Hero) attacker).belongings.weapon = w;
				w.activate( attacker );
				Item.updateQuickslot();
			} else {
				weapon.enchant( com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.randomCurse( java.util.Collections.singletonList( Reborn.class ) ) );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}