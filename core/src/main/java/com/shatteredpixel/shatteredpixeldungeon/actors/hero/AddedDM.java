/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * Onyx's Pixel Dungeon
 * The DM hero from Added PD (addedpd-dev/added-pixel-dungeon), ported 2026-11-16.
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
import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.DMArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.watabou.utils.Random;

/**
 * Added PD's DM hero, a walking DM-300. Everything the mod put inside Shattered's own classes for
 * him lives here, one static method per hook, so the edits in Shattered's files stay one line each.
 *
 * The mod gave him no class armor and no talents past tier 1. His tier 1 row is the mod's three
 * (the fourth did nothing in the mod and is left out), tiers 2 and 3 are the Warrior's, and his
 * class armor and armor abilities are the Warrior's too.
 */
public class AddedDM {

	//his armour is the DM plating, which never upgrades and grows with his level instead
	public static void init( Hero hero ) {
		Armor armor = new DMArmor();
		armor.identify();
		hero.belongings.armor = armor;

		Buff.affect( hero, DMArmor.DM_Immunities.class );

		//the mod handed him a Tome of Mastery at the start, Shattered 4.0 turned that into the potion
		new com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery().collect();

		StoneOfShock shocks = new StoneOfShock();
		shocks.quantity( 5 ).collect();

		new VelvetPouch().collect();
		Dungeon.LimitedDrops.VELVET_POUCH.drop();

		new PotionOfHaste().identify();
		new ScrollOfTeleportation().identify();
	}

	private static boolean isDM( Hero hero ) {
		return hero != null && hero.heroClass == HeroClass.ADD_DM && !ModsUnlock.locked();
	}

	//his plating counts as tier 2 once he breaches and tier 3 once he traces, the mod's own rule
	public static int tier( Hero hero ) {
		if (!isDM( hero )) return -1;
		if (!(hero.belongings.armor() instanceof DMArmor)) return -1;
		if (hero.subClass == HeroSubClass.ADD_BREACHER) return 2;
		if (hero.subClass == HeroSubClass.ADD_TRACER) return 3;
		return 0;
	}

	//he fights with his own arms, so bare hands hit harder, harder again with Reinforcing Meal
	public static int unarmedBonus( Hero hero ) {
		if (!isDM( hero )) return 0;
		int dmg = Random.NormalIntRange( 1, 3 );
		int points = hero.pointsInTalent( Talent.ADD_REINFORCING_MEAL );
		if (points > 0) dmg += Random.NormalIntRange( points, 2 * points );
		return dmg;
	}

	//Reinforcing Meal, a meal plates him for a few turns
	public static void onFoodEaten( Hero hero ) {
		if (hero == null || ModsUnlock.locked()) return;
		if (hero.hasTalent( Talent.ADD_REINFORCING_MEAL )) {
			Buff.affect( hero, Barkskin.class ).set( 2, 2 + 3 * hero.pointsInTalent( Talent.ADD_REINFORCING_MEAL ) );
		}
	}

	//Artificial's Intuition, his processor reads an item faster while he is hasted
	public static float idSpeedFactor( Hero hero, float factor ) {
		if (hero == null || ModsUnlock.locked()) return factor;
		if (hero.buff( Haste.class ) != null) {
			factor *= 1f + 2f * hero.pointsInTalent( Talent.ADD_ARTIFICIALS_INTUITION );
		}
		return factor;
	}

	//Machine Learning, he learns from every potion or scroll he drinks or reads blind
	public static void onItemIdentifiedByUse( Hero hero, Item source ) {
		if (hero == null || !hero.isAlive() || ModsUnlock.locked()) return;
		int points = hero.pointsInTalent( Talent.ADD_MACHINE_LEARNING );
		if (points > 0) {
			hero.earnExp( points == 2 ? 4 : 7, source == null ? AddedDM.class : source.getClass() );
		}
	}

	//the Tracer gets the teleport the moment he picks the way
	public static void onSubClassChosen( Hero hero, HeroSubClass way ) {
		if (hero == null || way != HeroSubClass.ADD_TRACER) return;
		DMArmor.DM_Teleport teleport = Buff.affect( hero, DMArmor.DM_Teleport.class );
		ActionIndicator.setAction( teleport );
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
	}
}
