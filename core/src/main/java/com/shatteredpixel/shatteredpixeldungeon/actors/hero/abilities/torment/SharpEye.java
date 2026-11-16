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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.torment;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//Torment PD, the Archer's class armor special (ArcherArmor.doSpecial). Every enemy in sight catches fire
//and is rooted for 3 turns. The three talents are new, the mod had none.
public class SharpEye extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	@Override
	public float chargeUse( Hero hero ){
		//Quick Eye, 10% less charge per point
		return super.chargeUse( hero ) * (1f - 0.1f * hero.pointsInTalent( Talent.TM_QUICK_EYE ));
	}

	@Override
	protected void activate( ClassArmor armor, Hero hero, Integer target ){
		int roots = 3 + hero.pointsInTalent( Talent.TM_ROOTING_GAZE );
		int blind = 2 * hero.pointsInTalent( Talent.TM_BLINDING_GAZE );

		for (Mob mob : new ArrayList<>( Dungeon.level.mobs )) {
			if (mob.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY
					&& Dungeon.level.heroFOV[mob.pos]) {
				Buff.affect( mob, Burning.class ).reignite( mob );
				Buff.prolong( mob, Roots.class, roots );
				if (blind > 0) Buff.prolong( mob, Blindness.class, blind );
			}
		}

		armor.charge -= chargeUse( hero );
		armor.updateQuickslot();
		Invisibility.dispel();

		hero.spend( Actor.TICK );
		hero.sprite.operate( hero.pos );
		hero.busy();

		hero.sprite.centerEmitter().start( ElmoParticle.FACTORY, 0.15f, 4 );
		Sample.INSTANCE.play( Assets.Sounds.READ );
	}

	@Override
	public int icon(){
		return HeroIcon.NATURES_POWER;
	}

	@Override
	public Talent[] talents(){
		return new Talent[]{Talent.TM_ROOTING_GAZE, Talent.TM_BLINDING_GAZE, Talent.TM_QUICK_EYE, Talent.HEROIC_ENERGY};
	}
}
