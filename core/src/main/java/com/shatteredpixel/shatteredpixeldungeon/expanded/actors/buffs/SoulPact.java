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

package com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//Expanded SPD, lowers the hero's max health by the soul spent at a Wanderer's pact room. Lasts the whole run.
public class SoulPact extends Buff {

	private int level;

	private static final String LEVEL = "level";

	{
		type = buffType.NEUTRAL;
		announced = true;
		revivePersists = true;
	}

	@Override
	public int icon() {
		//the mod's own blood pact icon is not ported, Shattered's sacrifice icon tinted red stands in
		return level <= 0 ? BuffIndicator.NONE : BuffIndicator.SACRIFICE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1, 0, 0);
	}

	public void addLevel(int val){
		level += val;
	}

	public int value(){
		return level;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( LEVEL, level );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		level = bundle.getInt(LEVEL);
	}

	@Override
	public String desc(){
		return Messages.get(this, "desc", value());
	}
}
