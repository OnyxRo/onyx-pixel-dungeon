/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EchNightmare;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

//ech, Ech PD's Nightmare buff. A possessed monster rages, burns out over about 30 turns,
//and an abyssal nightmare climbs out of its body when it dies.
//In the mod it was a kind of corruption that kept the monster hostile, here it is its own buff.
public class EchPossessed extends Buff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private float partialDamage = 0f;

	@Override
	public boolean act() {
		partialDamage += target.HT/30f;
		int damage = (int)partialDamage;
		partialDamage -= damage;
		if (damage > 0) {
			target.damage(damage, this);
		}
		spend(TICK);
		return true;
	}

	//called from Mob.die
	public static void onDeath( Char ch ){
		if (ch.buff(EchPossessed.class) == null || Dungeon.level == null) return;
		EchNightmare.spawnAt(ch.pos);
		if (Dungeon.level.heroFOV[ch.pos]) {
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
		}
	}

	@Override
	public void fx(boolean on) {
		if (on) target.sprite.add( CharSprite.State.DARKENED );
		else if (target.invisible == 0) target.sprite.remove( CharSprite.State.DARKENED );
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon(com.watabou.noosa.Image icon) {
		icon.hardlight(0x660022);
	}

	private static final String PARTIAL = "partial";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PARTIAL, partialDamage);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		partialDamage = bundle.getFloat(PARTIAL);
	}
}
