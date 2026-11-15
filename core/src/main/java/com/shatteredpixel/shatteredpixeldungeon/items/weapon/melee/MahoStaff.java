/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//satori, Satori PD's Laevatein, Flandre's starting staff. It is a mage's staff that always holds
//a wand of disintegration. Scrolls of upgrade do not work on it. Feeding it another wand raises it
//by that wand's level plus one, up to +10, and fills its charges. Flandre's wands do not recharge
//over time, she pays mana to charge them (see SatoriFlandre).
public class MahoStaff extends MagesStaff {

	public static final String AC_CHARGE = "CHARGE";

	public MahoStaff() {
		super( new WandOfDisintegration() );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (wand != null && wand.curCharges < wand.maxCharges && SatoriFlandre.isFlandre( hero )) {
			actions.add( AC_CHARGE );
		}
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_IMBUE )) {
			curUser = hero;
			GameScene.selectItem( feeder );
		} else if (action.equals( AC_CHARGE )) {
			curUser = hero;
			curItem = this;
			if (wand != null) SatoriFlandre.chargeWand( hero, wand );
		} else {
			super.execute( hero, action );
		}
	}

	@Override
	public String name() {
		String name = Messages.get( MahoStaff.class, "name" );
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name( name ) : name;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	public int fedLevel( Wand food ) {
		return Math.min( 10, Math.max( trueLevel(), Math.min( 10, trueLevel() + Math.max( 0, food.trueLevel() ) + 1 ) ) );
	}

	//the mod's imbue, the staff keeps its own wand and takes the eaten wand's levels
	public Item feedWand( Wand food, Char owner ) {
		level( fedLevel( food ) );
		if (!(wand instanceof WandOfDisintegration)) {
			wand = new WandOfDisintegration();
		}
		wand.identify();
		wand.cursed = false;
		updateWand( false );
		wand.curCharges = wand.maxCharges;
		if (owner != null) applyWandChargeBuff( owner );

		int slot = Dungeon.quickslot.getSlot( this );
		if (slot != -1) {
			Dungeon.quickslot.clearSlot( slot );
			updateQuickslot();
			Dungeon.quickslot.setSlot( slot, this );
			updateQuickslot();
		}
		Badges.validateItemLevelAquired( this );
		return this;
	}

	private final WndBag.ItemSelector feeder = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get( MahoStaff.class, "prompt" );
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return MagicalHolster.class;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return item instanceof Wand;
		}

		@Override
		public void onSelect( final Item item ) {
			if (!(item instanceof Wand)) return;
			if (!item.isIdentified()) {
				GLog.w( Messages.get( MahoStaff.class, "id_first" ) );
				return;
			} else if (item.cursed) {
				GLog.w( Messages.get( MahoStaff.class, "cursed" ) );
				return;
			}
			GameScene.show( new WndOptions( new ItemSprite( item ),
					Messages.titleCase( item.name() ),
					Messages.get( MahoStaff.class, "warning", fedLevel( (Wand) item ) ),
					Messages.get( MahoStaff.class, "yes" ),
					Messages.get( MahoStaff.class, "no" ) ) {
				@Override
				protected void onSelect( int index ) {
					if (index == 0) eat( (Wand) item );
				}
			} );
		}
	};

	public void eat( Wand food ) {
		Hero hero = curUser != null ? curUser : Dungeon.hero;
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		if (hero.sprite != null) {
			hero.sprite.emitter().burst( ElmoParticle.FACTORY, 12 );
			evoke( hero );
		}
		Dungeon.quickslot.clearItem( food );
		food.detach( hero.belongings.backpack );
		GLog.p( Messages.get( MahoStaff.class, "imbue", food.name() ) );
		feedWand( food, hero );
		updateQuickslot();
	}
}
