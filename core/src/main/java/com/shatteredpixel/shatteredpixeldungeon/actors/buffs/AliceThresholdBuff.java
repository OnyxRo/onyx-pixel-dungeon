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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//ringed, Ringed PD's Threshold Line challenge. The hero starts with a 1000 gold loan, loses 1 gold
//every 10 turns, pays back 100 gold per level up to level 30, and dies when the gold runs out.
//While below 1000 gold every pickup is scaled by gold / 1000, and every kill drops gold equal to the hero's level.
public class AliceThresholdBuff extends Buff implements Hero.Doom {

	{
		revivePersists = true;
	}

	private static final float DEBT_PERIOD = 10f;
	private static final int INITIAL_DEBT = 1000;
	private static final int LEVEL_REPAY = 100;
	private static final int MAX_LEVEL_REPAY = 30;

	private float turnCounter = 0;

	public static boolean on(){
		return Dungeon.isChallenged(Challenges.ALICE_THRESHOLD);
	}

	//new run, the loan arrives with the buff
	public static void start( Hero hero ){
		if (!on() || hero.buff(AliceThresholdBuff.class) != null) return;
		Dungeon.gold += INITIAL_DEBT;
		Buff.affect(hero, AliceThresholdBuff.class);
	}

	public static void onLevelUp( Hero hero ){
		if (!on()) return;
		AliceThresholdBuff debt = hero.buff(AliceThresholdBuff.class);
		if (debt != null && hero.lvl <= MAX_LEVEL_REPAY){
			int repay = Math.min(LEVEL_REPAY, Dungeon.gold);
			Dungeon.gold -= repay;
			GLog.w(Messages.get(AliceThresholdBuff.class, "repay", repay));
			debt.checkDeath();
		}
	}

	//gold picked up while below the loan is scaled down
	public static int scaleGold( int quantity ){
		if (!on() || Dungeon.gold >= INITIAL_DEBT) return quantity;
		return (int)Math.ceil(quantity * (float)Dungeon.gold / INITIAL_DEBT);
	}

	public static void onMobDied( Mob mob ){
		if (!on() || Dungeon.hero == null || Dungeon.level == null || mob.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) return;
		int extra = Dungeon.hero.lvl;
		if (extra > 0 && Dungeon.level.insideMap(mob.pos)){
			com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.drop(new Gold(extra), mob.pos);
			if (heap.sprite != null) heap.sprite.drop();
		}
	}

	@Override
	public boolean act() {
		if (target.isAlive() && target instanceof Hero){
			turnCounter++;
			if (turnCounter >= DEBT_PERIOD){
				turnCounter = 0;
				Dungeon.gold--;
				checkDeath();
			}
			spend(TICK);
		} else {
			diactivate();
		}
		return true;
	}

	public void checkDeath(){
		if (Dungeon.gold <= 0){
			Dungeon.gold = 0;
			target.damage(target.HT + 1, this);
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}

	@Override
	public String name() {
		return Messages.get(this, "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", Dungeon.gold, (int)(DEBT_PERIOD - turnCounter));
	}

	@Override
	public void onDeath() {
		Dungeon.fail(this);
		GLog.n(Messages.get(this, "ondeath"));
	}

	private static final String TURN_COUNTER = "turn_counter";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put(TURN_COUNTER, turnCounter);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		turnCounter = bundle.getFloat(TURN_COUNTER);
	}
}
