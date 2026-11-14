/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2018 Evan Debenham
 *
 * Torment Pixel Dungeon
 * Copyright (C) 2018 TrashboxBobylev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//Torment PD's paired shortswords. They switch between an accurate stance and a fast one.
//The mod compared the mode strings with == and had a stray space, so the switch never showed, fixed here.
public class DoubleShortswords extends MeleeWeapon {

	public static final String MODE_ACCURACY = "ACCURACY";
	public static final String MODE_SPEED = "SPEED";

	public static final String AC_ACCURACY = "ACCURACY";
	public static final String AC_SPEED = "SPEED";

	public String mode = MODE_ACCURACY;

	{
		image = ItemSpriteSheet.DOUBLE_SHORTSWORDS;
		tier = 7;
		applyMode();
	}

	private boolean speedMode(){
		return MODE_SPEED.equals(mode);
	}

	private void applyMode(){
		DLY = speedMode() ? 0.5f : 1f; //2x speed in speed mode, else normal
		ACC = speedMode() ? 1f : 1.3f; //+30% accuracy in accuracy mode, else normal
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped(hero)) actions.add( speedMode() ? AC_ACCURACY : AC_SPEED );
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_ACCURACY)) return Messages.get(DoubleShortswords.class, "ac_accuracy");
		if (action.equals(AC_SPEED)) return Messages.get(DoubleShortswords.class, "ac_speed");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_SPEED )) {
			mode = MODE_SPEED;
			GLog.i(Messages.get(DoubleShortswords.class, "now_speed"));
		} else if (action.equals( AC_ACCURACY )) {
			mode = MODE_ACCURACY;
			GLog.i(Messages.get(DoubleShortswords.class, "now_accuracy"));
		}
		applyMode();
	}

	@Override
	public int max(int lvl) {
		return Math.round((speedMode() ? 2.5f : 4f)*(tier+1)) +    //20-32 base, down from 40
				lvl*Math.round((speedMode() ? 0.5f : 1f)*(tier+1)); //+4 to +8 per level, down from +8
	}

	@Override
	public int defenseFactor( Char owner ) {
		return 6;	//6 extra defence
	}

	@Override
	public String statsInfo() {
		return Messages.get(DoubleShortswords.class, speedMode() ? "stats_speed" : "stats_accuracy");
	}

	private static final String MODE = "mode";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MODE, mode );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		mode = bundle.contains(MODE) ? bundle.getString( MODE ) : MODE_ACCURACY;
		applyMode();
	}
}
