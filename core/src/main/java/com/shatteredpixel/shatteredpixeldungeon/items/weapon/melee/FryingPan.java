/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
 *
 * Survival Pixel Dungeon by CuteLunaMoon, ported into Onyx's Pixel Dungeon.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.DeadRat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.TailedCutlet;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Tinder;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//Survival PD's frying pan. A weak tier 1 weapon that also cooks raw meat.
//Each cooking uses one tinder, or one charge of a wand of fireblast when you have no tinder.
public class FryingPan extends MeleeWeapon {

	public static final String AC_COOK = "COOK";
	public static final float TIME_TO_COOK = 2;

	{
		image = ItemSpriteSheet.FRYING_PAN;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.1f;

		tier = 1;
		bones = false;
		defaultAction = AC_COOK;
	}

	@Override
	public int max(int lvl) {
		return 4 * (tier + 1) + lvl * (tier + 1);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_COOK );
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_COOK)) return Messages.get(this, "ac_cook");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals(AC_COOK)) {
			GameScene.selectItem( itemSelector );
		}
	}

	private static boolean cookable( Item item ) {
		return item instanceof MysteryMeat;
	}

	protected static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(FryingPan.class, "prompt");
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return cookable( item );
		}

		@Override
		public void onSelect( Item item ) {
			if (item == null || !cookable( item )) return;
			Hero hero = Dungeon.hero;

			Tinder tinder = hero.belongings.getItem( Tinder.class );
			WandOfFireblast wand = hero.belongings.getItem( WandOfFireblast.class );
			if (tinder != null) {
				tinder.detach( hero.belongings.backpack );
			} else if (wand != null && wand.curCharges > 0) {
				wand.curCharges--;
				Item.updateQuickslot();
			} else {
				GLog.w( Messages.get(FryingPan.class, "no_fire") );
				return;
			}

			Item cooked = item instanceof DeadRat ? new TailedCutlet() : new ChargrilledMeat();
			item.detach( hero.belongings.backpack );
			if (!cooked.collect( hero.belongings.backpack )) {
				Dungeon.level.drop( cooked, hero.pos ).sprite.drop();
			}
			GLog.p( Messages.get(FryingPan.class, "cooked") );
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( TIME_TO_COOK );
		}
	};
}
