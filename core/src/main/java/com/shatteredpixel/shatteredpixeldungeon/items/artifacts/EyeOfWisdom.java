/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2021 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Insight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;


public class EyeOfWisdom extends Artifact {

	{
		image = ItemSpriteSheet.EYE_OF_WISDOM;

//		exp = 0;
		levelCap = 0;

		charge = 0;
//		partialCharge = 0;
//		chargeCap = 0;

//		defaultAction = AC_SCRY;
	}

//	public static final String AC_SCRY = "SCRY";


	@Override
	public void execute( Hero hero, String action ) {
		super.execute(hero, action);

	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Insight();
	}

	@Override
	public String desc() {
		String desc = super.desc();

		if ( isEquipped( Dungeon.hero ) ){
			if (!cursed) {
				desc += "\n\n" + Messages.get(this, "desc_worn");

			} else {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			}
		}

		return desc;
	}



	private static final String WARN = "warn";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(WARN, warn);
	}
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		warn = bundle.getBoolean(WARN);
	}
	
	private boolean warn = false;
	
	public class Insight extends ArtifactBuff{

		@Override
		public boolean act() {
			spend( TICK );
//
//			boolean smthFound = false;
//
//			int distance = 3;
//
//			int cx = target.pos % Dungeon.level.width();
//			int cy = target.pos / Dungeon.level.width();
//			int ax = cx - distance;
//			if (ax < 0) {
//				ax = 0;
//			}
//			int bx = cx + distance;
//			if (bx >= Dungeon.level.width()) {
//				bx = Dungeon.level.width() - 1;
//			}
//			int ay = cy - distance;
//			if (ay < 0) {
//				ay = 0;
//			}
//			int by = cy + distance;
//			if (by >= Dungeon.level.height()) {
//				by = Dungeon.level.height() - 1;
//			}
//
//			for (int y = ay; y <= by; y++) {
//				for (int x = ax, p = ax + y * Dungeon.level.width(); x <= bx; x++, p++) {
//
//					if (Dungeon.level.heroFOV[p]
//							&& Dungeon.level.secret[p]
//							&& Dungeon.level.map[p] != Terrain.SECRET_DOOR) {
//						if (Dungeon.level.traps.get(p) != null && Dungeon.level.traps.get(p).canBeSearched) {
//							smthFound = true;
//						}
//					}
//				}
//			}
//
//			if (smthFound && !cursed){
//				if (!warn){
//					GLog.w( Messages.get(this, "uneasy") );
//					if (target instanceof Hero){
//						((Hero)target).interrupt();
//					}
//					warn = true;
//				}
//			} else {
//				warn = false;
//			}
//
//			LockedFloor lock = target.buff(LockedFloor.class);
//			if (charge < chargeCap && !cursed && (lock == null || lock.regenOn())) {
//				//fully charges in 2000 turns at +0, scaling to 1000 turns at +10.
//				float chargeGain = (0.05f+(level()*0.005f));
//				chargeGain *= RingOfEnergy.artifactChargeMultiplier(target);
//				partialCharge += chargeGain;
//
//				if (partialCharge > 1 && charge < chargeCap) {
//					partialCharge--;
//					charge++;
//					updateQuickslot();
//				} else if (charge >= chargeCap) {
//					partialCharge = 0;
//					GLog.p( Messages.get(EyeOfWisdom.class, "full_charge") );
//				}
//			}

			return true;
		}

		@Override
		public String toString() {
			return  Messages.get(this, "name");
		}

		@Override
		public int icon() {
			if (warn)
				return BuffIndicator.FORESIGHT;
			else
				return BuffIndicator.NONE;
		}
	}


}
