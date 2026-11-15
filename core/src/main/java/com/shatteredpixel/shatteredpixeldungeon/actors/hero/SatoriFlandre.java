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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dissolve;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mana;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ReagentOfPellouxite;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MahoStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Satori PD's Flandre Scarlet (the mod's MAHOU_SHOUJO). Every hook in Shattered's classes is one line
//calling a method here. The mod predates talents, so all of her talents are new, made to fit her kit.
public class SatoriFlandre {

	public static final String AC_CHARGE = "CHARGE";

	public static void init( Hero hero ) {
		MahoStaff staff = new MahoStaff();
		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate( hero );
		Dungeon.quickslot.setSlot( 0, staff );

		ReagentOfPellouxite lime = new ReagentOfPellouxite();
		lime.quantity( 25 ).collect();
		Dungeon.quickslot.setSlot( 1, lime );

		new ScrollHolder().collect();
		Dungeon.LimitedDrops.SCROLL_HOLDER.drop();

		new ScrollOfTerror().identify();
		new PotionOfHealing().identify();

		Buff.affect( hero, Mana.class ).mana = maxMana( hero );
		Buff.affect( hero, Dissolve.class );
	}

	public static boolean isFlandre( Char ch ) {
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.FLANDRE;
	}

	//--- mana ---

	public static int maxMana( Hero hero ) {
		return 10 + 2 * hero.lvl + 5 * hero.pointsInTalent( Talent.FL_DEEP_MANA );
	}

	//Night Owl, mana comes back a quarter or half again as fast
	public static float manaRegenFactor( Hero hero ) {
		return 1f / (1f + 0.25f * hero.pointsInTalent( Talent.FL_NIGHT_OWL ));
	}

	public static Mana mana( Hero hero ) {
		Mana m = hero.buff( Mana.class );
		if (m == null && isFlandre( hero )) m = Buff.affect( hero, Mana.class );
		return m;
	}

	public static void gainMana( Hero hero, int amount ) {
		Mana m = mana( hero );
		if (m != null && amount > 0) m.gain( amount );
	}

	public static int chargeCost( Hero hero, Wand wand ) {
		return Math.max( 1, 5 + wand.buffedLvl() - hero.pointsInTalent( Talent.FL_THRIFTY_CHARGE ) );
	}

	//--- wands, Flandre's never recharge over time, she pays mana instead ---

	public static boolean wandRecharges( Char target ) {
		return !isFlandre( target );
	}

	public static void addChargeAction( Wand wand, Hero hero, ArrayList<String> actions ) {
		if (isFlandre( hero ) && wand.curCharges < wand.maxCharges) actions.add( AC_CHARGE );
	}

	public static boolean doCharge( Wand wand, Hero hero, String action ) {
		if (!AC_CHARGE.equals( action )) return false;
		chargeWand( hero, wand );
		return true;
	}

	public static boolean chargeWand( Hero hero, Wand wand ) {
		Mana m = mana( hero );
		int cost = chargeCost( hero, wand );
		if (m == null) return false;
		if (wand.curCharges >= wand.maxCharges) {
			GLog.w( Messages.get( SatoriFlandre.class, "charge_full" ) );
			return false;
		}
		if (!m.spend( cost )) {
			GLog.w( Messages.get( SatoriFlandre.class, "not_enough_mana", m.mana, m.max(), cost ) );
			return false;
		}
		int gain = hero.subClass == HeroSubClass.DEVIL ? 2 : 1;
		//Four of a Kind, a chance of one more charge
		if (Random.Float() < 0.15f * hero.pointsInTalent( Talent.FL_FOUR_OF_A_KIND )) gain++;
		wand.gainCharge( gain );
		Item.updateQuickslot();
		GLog.i( Messages.get( SatoriFlandre.class, "use_mana" ) );
		if (hero.sprite != null) hero.sprite.operate( hero.pos );
		hero.spendAndNext( 0.25f );
		return true;
	}

	//--- health ---

	//the mod gives her one health every 8 turns where others get one every 10
	public static float regenDelay( Char target, float delay ) {
		return isFlandre( target ) ? delay * 0.8f : delay;
	}

	//Parasol, water hurts every second turn at +1 and not at all at +2
	public static boolean dissolveHurts( Char target, int turns ) {
		if (!isFlandre( target )) return false;
		int p = ((Hero) target).pointsInTalent( Talent.FL_PARASOL );
		if (p >= 2) return false;
		if (p == 1) return turns % 2 == 0;
		return true;
	}

	//Caustic Lime, the reagent burns whatever it hits for 3 or 6
	public static void causticLime( Char ch ) {
		Hero hero = Dungeon.hero;
		if (hero == null || ch == hero || !isFlandre( hero ) || !hero.hasTalent( Talent.FL_CAUSTIC_LIME )) return;
		ch.damage( 3 * hero.pointsInTalent( Talent.FL_CAUSTIC_LIME ), hero );
	}

	//--- attacks, the subclasses and the melee talents ---

	public static int attackProc( Hero hero, Char enemy, int dmg ) {
		if (!isFlandre( hero ) || enemy == null) return dmg;
		boolean staff = hero.belongings.attackingWeapon() instanceof MahoStaff;

		if (staff && hero.hasTalent( Talent.FL_LAEVATEIN_HUNGER )) {
			gainMana( hero, hero.pointsInTalent( Talent.FL_LAEVATEIN_HUNGER ) );
		}
		if (staff && Random.Float() < 0.1f * hero.pointsInTalent( Talent.FL_SCARLET_FLAMES )) {
			Buff.affect( enemy, Burning.class ).reignite( enemy );
		}

		int lost = Math.max( 0, hero.HT - hero.HP );
		if (hero.subClass == HeroSubClass.DESTROYER) {
			//the mod's Destroyer, a quarter chance of double damage and her lost health added on
			if (Random.Float() < 0.25f + 0.08f * hero.pointsInTalent( Talent.FL_STARBOW_BREAK )) dmg *= 2;
			dmg += Math.round( lost * (1f + 0.1f * hero.pointsInTalent( Talent.FL_RAMPAGE )) );
			if (dmg >= enemy.HP && hero.hasTalent( Talent.FL_CATADIOPTRIC )) {
				gainMana( hero, 2 * hero.pointsInTalent( Talent.FL_CATADIOPTRIC ) );
			}
		} else if (hero.subClass == HeroSubClass.DEVIL) {
			//the mod's Devil, 80% damage plus a quarter of her lost health, heals 40% of it,
			//makes the target bleed a tenth of it and feeds her 40% of it
			dmg = Math.round( dmg * 0.8f + lost * 0.25f );
			int heal = Math.round( dmg * (0.4f + 0.1f * hero.pointsInTalent( Talent.FL_SCARLET_FEAST )) );
			if (heal > 0) Buff.affect( hero, Healing.class ).setHeal( heal, 1f, 0 );
			float bleed = dmg * 0.1f * (1f + 0.5f * hero.pointsInTalent( Talent.FL_VAMPIRE_FANGS ));
			if (bleed >= 1f) Buff.affect( enemy, Bleeding.class ).set( bleed );
			Hunger hunger = hero.buff( Hunger.class );
			if (hunger != null) hunger.satisfy( dmg * 0.4f );
			gainMana( hero, hero.pointsInTalent( Talent.FL_BLOOD_MANA ) );
		}
		return dmg;
	}

	//--- talents ---

	public static void onFoodEaten( Hero hero ) {
		if (!isFlandre( hero )) return;
		//Midnight Snack, 5 or 10 mana
		gainMana( hero, 5 * hero.pointsInTalent( Talent.FL_MIDNIGHT_SNACK ) );
		//Blood Meal, 1 or 2 staff charges
		if (hero.hasTalent( Talent.FL_BLOOD_MEAL )) {
			MahoStaff staff = hero.belongings.getItem( MahoStaff.class );
			if (staff != null) staff.gainCharge( hero.pointsInTalent( Talent.FL_BLOOD_MEAL ) );
		}
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ) {
		//Quicklime Stash, 5 more reagents for each point
		if (talent == Talent.FL_QUICKLIME_STASH) {
			ReagentOfPellouxite lime = new ReagentOfPellouxite();
			lime.quantity( 5 );
			if (!lime.collect()) Dungeon.level.drop( lime, hero.pos );
		}
		if (talent == Talent.FL_DEEP_MANA) {
			gainMana( hero, 5 );
		}
	}
}
