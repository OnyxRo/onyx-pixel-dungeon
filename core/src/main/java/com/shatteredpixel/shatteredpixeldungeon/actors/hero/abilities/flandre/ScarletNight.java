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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.flandre;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

//satori, Satori PD's Scarlet Night (the mod's "Red Nightless City"), the special of Flandre's class armor.
//Every enemy she can see within 12 tiles loses health equal to her level and starts bleeding,
//then she heals a quarter of her health for each one. The mod paid 20 mana for it, here it uses
//armor charge like every other class armor. Its three talents are new, the mod had none.
public class ScarletNight extends ArmorAbility {

	public static final int RANGE = 12;

	{
		baseChargeUse = 35f;
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ) {
		int hits = 0;
		float power = 1f + 0.25f * hero.pointsInTalent( Talent.FL_DEEP_WOUNDS );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
			if (Dungeon.level.distance( hero.pos, mob.pos ) <= RANGE
					&& Dungeon.level.heroFOV[mob.pos]
					&& mob.alignment != Char.Alignment.ALLY) {
				Buff.affect( mob, Bleeding.class ).set( Math.max( 1f, power * hero.lvl / 5f ) );
				mob.damage( Math.round( power * hero.lvl ), this );
				if (mob.isAlive() && hero.hasTalent( Talent.FL_NIGHT_TERROR )) {
					Buff.affect( mob, Terror.class, 3f * hero.pointsInTalent( Talent.FL_NIGHT_TERROR ) ).object = hero.id();
				}
				hits++;
			}
		}

		if (hits == 0) {
			GLog.w( Messages.get( this, "no_enemies" ) );
			return;
		}

		float heal = hits * hero.HT / 4f * (1f + 0.2f * hero.pointsInTalent( Talent.FL_CRIMSON_FEAST ));
		Buff.affect( hero, Healing.class ).setHeal( Math.round( heal ), 0.25f, 0 );

		armor.charge -= chargeUse( hero );
		armor.updateQuickslot();
		Invisibility.dispel();
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		if (hero.sprite != null) hero.sprite.zap( hero.pos );
		hero.spendAndNext( Hero.TICK );
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{ Talent.FL_DEEP_WOUNDS, Talent.FL_NIGHT_TERROR, Talent.FL_CRIMSON_FEAST, Talent.HEROIC_ENERGY };
	}
}
