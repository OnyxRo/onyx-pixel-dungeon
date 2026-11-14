/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * Expanded Shattered Pixel Dungeon, by ArmandosLP
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.expanded.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs.SoulPact;
import com.shatteredpixel.shatteredpixeldungeon.expanded.rooms.SoulPactRoom;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;

//Expanded SPD, the buy window for an item in a soul pact room. The price is max health, not gold.
public class WndSoulTradeItem extends WndInfoItem {

	private static final float GAP		= 2;
	private static final int BTN_HEIGHT	= 18;

	public WndSoulTradeItem( final Heap heap ) {

		super(heap);

		Item item = heap.peek();
		float pos = height;

		int price = SoulPactRoom.soulValue(item);

		RedButton btnBuy = new RedButton(Messages.get(this, "pact", price)){
			@Override
			protected void onClick() {
				hide();
				buy( heap );
			}
		};
		btnBuy.setRect( 0, pos + GAP, width, BTN_HEIGHT );
		btnBuy.icon(new ItemSprite(ItemSpriteSheet.PACT_ICON));
		add( btnBuy );

		pos = btnBuy.bottom();

		resize(width, (int) pos);
	}

	private void buy( Heap heap ) {

		Item item = heap.pickUp();
		if (item == null) return;

		int price = SoulPactRoom.soulValue(item);

		SoulPact buff = Buff.affect(Dungeon.hero, SoulPact.class);
		buff.addLevel(price);
		Dungeon.hero.updateHT( false );

		if (!item.doPickUp( Dungeon.hero )) {
			Dungeon.level.drop( item, heap.pos ).sprite.drop();
		}
	}
}
