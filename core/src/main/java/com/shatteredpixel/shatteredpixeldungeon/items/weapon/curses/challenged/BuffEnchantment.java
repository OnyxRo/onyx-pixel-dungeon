package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;

//a curse that keeps a buff on whoever holds the weapon. In the mod the buff was an inner class,
//here it is a static one so it survives a save, and it removes itself once the weapon is gone
public abstract class BuffEnchantment extends ChallengedCurse {

	@Override
	public void activate( Char ch ) {
		super.activate( ch );
		Buff.affect( ch, buffClass() ).source = getClass();
	}

	@Override
	public void deactivate( Char ch ) {
		super.deactivate( ch );
		Buff.detach( ch, buffClass() );
	}

	protected abstract Class<? extends EnchantmentBuff> buffClass();

	public static class EnchantmentBuff extends Buff {

		public Class<? extends Weapon.Enchantment> source;

		@Override
		public boolean act() {
			if (source != null && target instanceof Hero && !holds( (Hero) target, source )) {
				detach();
				return true;
			}
			spend( TICK );
			return true;
		}

		private static boolean holds( Hero hero, Class<? extends Weapon.Enchantment> c ){
			KindOfWeapon a = hero.belongings.weapon();
			KindOfWeapon b = hero.belongings.secondWep();
			return (a instanceof Weapon && ((Weapon) a).hasEnchant( c, hero ))
					|| (b instanceof Weapon && ((Weapon) b).hasEnchant( c, hero ));
		}

		private static final String SOURCE = "source";

		@Override
		public void storeInBundle( com.watabou.utils.Bundle bundle ) {
			super.storeInBundle( bundle );
			if (source != null) bundle.put( SOURCE, source );
		}

		@Override
		@SuppressWarnings("unchecked")
		public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
			super.restoreFromBundle( bundle );
			if (bundle.contains( SOURCE )) source = (Class<? extends Weapon.Enchantment>) bundle.getClass( SOURCE );
		}
	}
}
