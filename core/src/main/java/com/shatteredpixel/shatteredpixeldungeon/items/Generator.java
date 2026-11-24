/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClericArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.DuelistArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.HuntressArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MageArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.RogueArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.WarriorArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SandalsOfNature;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfClairvoyance;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDeepSleep;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDetectMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFear;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChaoticCenser;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CrackedSpyglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.EyeOfNewt;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FerretTuft;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PetrifiedSeed;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ThirteenLeafClover;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.VialOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorruption;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cudgel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dirk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatshield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarScythe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Warpick;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Bolas;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.FishingSpear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ForceCube;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Javelin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Kunai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingClub;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Tomahawk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Trident;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.WoodenBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class Generator {

	public enum Category {
		TRINKET ( 0, 0, Trinket.class),

		WEAPON	( 2, 2, MeleeWeapon.class),
		WEP_T1	( 0, 0, MeleeWeapon.class),
		WEP_T2	( 0, 0, MeleeWeapon.class),
		WEP_T3	( 0, 0, MeleeWeapon.class),
		WEP_T4	( 0, 0, MeleeWeapon.class),
		WEP_T5	( 0, 0, MeleeWeapon.class),
		//from Transformation PD, the tier 6 weapons its Hunger Knight picks from. Not in normal drops.
		WEP_T6	( 0, 0, MeleeWeapon.class),
		
		ARMOR	( 2, 1, Armor.class ),
		
		MISSILE ( 1, 2, MissileWeapon.class ),
		MIS_T1  ( 0, 0, MissileWeapon.class ),
		MIS_T2  ( 0, 0, MissileWeapon.class ),
		MIS_T3  ( 0, 0, MissileWeapon.class ),
		MIS_T4  ( 0, 0, MissileWeapon.class ),
		MIS_T5  ( 0, 0, MissileWeapon.class ),
		
		WAND	( 1, 1, Wand.class ),
		RING	( 1, 0, Ring.class ),
		ARTIFACT( 0, 1, Artifact.class),
		//from Ryuse's PD
		HELMET	( 1, 1, com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.class ),
		//summoning, Summoning PD's staffs that summon minions, picked by floor like weapon tiers
		STAFF	( 1, 1, com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.Staff.class ),
		
		FOOD	( 0, 0, Food.class ),
		//from Shittened PD. The new foods are not in normal drops, only in loot bags and the like.
		FOOD_NEW( 0, 0, Food.class ),
		EXOTIC	( 0, 0, com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion.class ),
		IDOL	( 0, 0, Item.class ), //Deep PD, what idols drop
		//rearranged, Re-ARranged PD's alchemy weapons, special weapons, spell books and pills, none drop by category
		WEP_AL_T3	( 0, 0, MeleeWeapon.class),
		WEP_AL_T4	( 0, 0, MeleeWeapon.class),
		WEP_AL_T5	( 0, 0, MeleeWeapon.class),
		WEP_AL_T6	( 0, 0, MeleeWeapon.class),
		WEP_AL_T7	( 0, 0, MeleeWeapon.class),
		WEP_SP		( 0, 0, MeleeWeapon.class),
		MIS_SP		( 0, 0, MissileWeapon.class ),
		SPELLBOOK	( 0, 0, com.shatteredpixel.shatteredpixeldungeon.items.spellbook.SpellBook.class ),
		PILL		( 0, 0, com.shatteredpixel.shatteredpixeldungeon.items.pills.Pill.class ),
		POSITIVE_PILL	( 0, 0, com.shatteredpixel.shatteredpixeldungeon.items.pills.Pill.class ),
		
		POTION	( 8, 8, Potion.class ),
		SEED	( 1, 1, Plant.Seed.class ),
		
		SCROLL	( 8, 8, Scroll.class ),
		STONE   ( 1, 1, Runestone.class),
		
		GOLD	( 10, 10,   Gold.class );
		
		public Class<?>[] classes;

		//some item types use a deck-based system, where the probs decrement as items are picked
		// until they are all 0, and then they reset. Those generator classes should define
		// defaultProbs. If defaultProbs is null then a deck system isn't used.
		//Artifacts in particular don't reset, no duplicates!
		public float[] probs;
		public float[] defaultProbs = null;

		//some items types have two decks and swap between them
		// this enforces more consistency while still allowing for better precision
		public float[] defaultProbs2 = null;
		public boolean using2ndProbs = false;
		//but in such cases we still need a reference to the full deck in case of non-deck generation
		public float[] defaultProbsTotal = null;

		//These variables are used as a part of the deck system, to ensure that drops are consistent
		// regardless of when they occur (either as part of seeded levelgen, or random item drops)
		public Long seed = null;
		public int dropped = 0;

		//game has two decks of 35 items for overall category probs
		//one deck has a ring and extra armor, the other has an artifact and extra thrown weapon
		//Note that pure random drops only happen as part of levelgen atm, so no seed is needed here
		public float firstProb;
		public float secondProb;
		public Class<? extends Item> superClass;
		
		private Category( float firstProb, float secondProb, Class<? extends Item> superClass ) {
			this.firstProb = firstProb;
			this.secondProb = secondProb;
			this.superClass = superClass;
		}

		//some generator categories can have ordering within that category as well
		// note that sub category ordering doesn't need to always include items that belong
		// to that categories superclass, e.g. bombs are ordered within thrown weapons
		private static HashMap<Class, ArrayList<Class>> subOrderings = new HashMap<>();
		static {
			subOrderings.put(Trinket.class, new ArrayList<>(Arrays.asList(Trinket.class, TrinketCatalyst.class)));
			subOrderings.put(MissileWeapon.class, new ArrayList<>(Arrays.asList(MissileWeapon.class, Bomb.class)));
			subOrderings.put(Potion.class, new ArrayList<>(Arrays.asList(Waterskin.class, Potion.class, ExoticPotion.class, Brew.class, Elixir.class, LiquidMetal.class)));
			subOrderings.put(Scroll.class, new ArrayList<>(Arrays.asList(Scroll.class, ExoticScroll.class, Spell.class, ArcaneResin.class)));
		}

		//in case there are multiple matches, this will return the latest match
		public static int order( Item item ) {
			int catResult = -1, subResult = 0;
			for (int i=0; i < values().length; i++) {
				ArrayList<Class> subOrdering = subOrderings.get(values()[i].superClass);
				if (subOrdering != null){
					for (int j=0; j < subOrdering.size(); j++){
						if (subOrdering.get(j).isInstance(item)){
							catResult = i;
							subResult = j;
						}
					}
				} else {
					if (values()[i].superClass.isInstance(item)) {
						catResult = i;
						subResult = 0;
					}
				}
			}
			if (catResult != -1) return catResult*100 + subResult;

			//items without a category-defined order are sorted based on the spritesheet
			return Short.MAX_VALUE+item.image();
		}

		//summoning, Summoning PD's staff tiers. Tier one is the Conjurer's froggit staff, the mimic staff only comes from mimics
		static final Class<?>[][] STAFF_TIERS = new Class<?>[][]{
				{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.FroggitStaff.class },
				{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.GreyRatStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.SlimeStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.SheepStaff.class },
				{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.SkeletonStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.GnollHunterStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.ChickenStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.MagicMissileStaff.class },
				{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.FrostElementalStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.WizardStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.RoboStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.RoseStaff.class },
				{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.GooStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.BlasterStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.ImpQueenStaff.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.HacatuStaff.class }
		};

		static {
			GOLD.classes = new Class<?>[]{
					Gold.class };
			GOLD.probs = new float[]{ 1 };
			
			POTION.classes = new Class<?>[]{
					PotionOfStrength.class, //2 drop every chapter, see Dungeon.posNeeded()
					PotionOfHealing.class,
					PotionOfMindVision.class,
					PotionOfFrost.class,
					PotionOfLiquidFlame.class,
					PotionOfToxicGas.class,
					PotionOfHaste.class,
					PotionOfInvisibility.class,
					PotionOfLevitation.class,
					PotionOfParalyticGas.class,
					PotionOfPurity.class,
					PotionOfExperience.class,
					//from Shittened PD. These are not in the normal deck, Shittened's monsters, loot bags and plants give them.
					com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFuel.class,
					com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfKetchup.class,
					com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfAcceleration.class,
					//from Lovecraft PD, only its monsters, plants and the sandbox hand these out
					com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMight.class,
					com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfSteam.class};
			POTION.defaultProbs  = new float[]{ 0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0 };
			POTION.defaultProbs2 = new float[]{ 0, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0 };
			POTION.probs = POTION.defaultProbs.clone();
			
			SEED.classes = new Class<?>[]{
					Rotberry.Seed.class, //quest item
					Sungrass.Seed.class,
					Fadeleaf.Seed.class,
					Icecap.Seed.class,
					Firebloom.Seed.class,
					Sorrowmoss.Seed.class,
					Swiftthistle.Seed.class,
					Blindweed.Seed.class,
					Stormvine.Seed.class,
					Earthroot.Seed.class,
					Mageroyal.Seed.class,
					Starflower.Seed.class,
					//from Shittened PD, not in the normal deck
					com.shatteredpixel.shatteredpixeldungeon.plants.TomatoPlant.Seed.class,
					com.shatteredpixel.shatteredpixeldungeon.plants.PotatoPlant.Seed.class,
					com.shatteredpixel.shatteredpixeldungeon.plants.CoffeeBush.Seed.class,
					//from Lovecraft PD, only its worlds drop these
					com.shatteredpixel.shatteredpixeldungeon.plants.Dreamfoil.Seed.class,
					com.shatteredpixel.shatteredpixeldungeon.plants.Steamweed.Seed.class,
					//elektro, Elektrocheckers PD, weights scaled from the mod's deck
					com.shatteredpixel.shatteredpixeldungeon.plants.Ghostbulb.Seed.class,
					com.shatteredpixel.shatteredpixeldungeon.plants.Voidpearl.Seed.class};
			SEED.defaultProbs = new float[]{ 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0, 0, 0, 2, 1 };
			SEED.probs = SEED.defaultProbs.clone();
			
			SCROLL.classes = new Class<?>[]{
					ScrollOfUpgrade.class, //3 drop every chapter, see Dungeon.souNeeded()
					ScrollOfIdentify.class,
					ScrollOfRemoveCurse.class,
					ScrollOfMirrorImage.class,
					ScrollOfRecharging.class,
					ScrollOfTeleportation.class,
					ScrollOfLullaby.class,
					ScrollOfMagicMapping.class,
					ScrollOfRage.class,
					ScrollOfRetribution.class,
					ScrollOfTerror.class,
					ScrollOfTransmutation.class,
					//from Shittened PD, not in the normal deck
					com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfShit.class,
					//from Pixel Dungeon Reforged, appended so older saves keep their decks. It is in the deck
					//with a small weight, Reforged's own deck gave it one in thirteen
					com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfDecay.class,
					//summoning, Summoning PD's Scroll of Attunement, appended so older saves keep their decks
					com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfAttunement.class,
					//elektro, Elektrocheckers PD's Scroll of Trauma, the mod's weights (1, then 2)
					com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTrauma.class
			};
			SCROLL.defaultProbs  = new float[]{ 0, 3, 2, 1, 2, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1 };
			SCROLL.defaultProbs2 = new float[]{ 0, 3, 2, 2, 1, 2, 1, 1, 1, 1, 1, 0, 0, 1, 1, 2 };
			SCROLL.probs = SCROLL.defaultProbs.clone();
			
			STONE.classes = new Class<?>[]{
					StoneOfEnchantment.class,   //1 is guaranteed to drop on floors 6-19
					StoneOfIntuition.class,     //1 additional stone is also dropped on floors 1-3
					StoneOfDetectMagic.class,
					StoneOfFlock.class,
					StoneOfShock.class,
					StoneOfBlink.class,
					StoneOfDeepSleep.class,
					StoneOfClairvoyance.class,
					StoneOfAggression.class,
					StoneOfBlast.class,
					StoneOfFear.class,
					StoneOfAugmentation.class  //1 is sold in each shop
			};
			STONE.defaultProbs = new float[]{ 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 0 };
			STONE.probs = STONE.defaultProbs.clone();

			WAND.classes = new Class<?>[]{
					WandOfMagicMissile.class,
					WandOfLightning.class,
					WandOfDisintegration.class,
					WandOfFireblast.class,
					WandOfCorrosion.class,
					WandOfBlastWave.class,
					WandOfLivingEarth.class,
					WandOfFrost.class,
					WandOfPrismaticLight.class,
					WandOfWarding.class,
					WandOfTransfusion.class,
					WandOfCorruption.class,
					WandOfRegrowth.class,
					//elektro, Elektrocheckers PD, the mod gave both a weight of 4
					com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfChaos.class,
					com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCosmicTravel.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfAvalanche.class };
			WAND.defaultProbs = new float[]{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 4, 4, 3 };
			WAND.probs = WAND.defaultProbs.clone();
			
			//see generator.randomWeapon
			WEAPON.classes = new Class<?>[]{};
			WEAPON.probs = new float[]{};
			
			WEP_T1.classes = new Class<?>[]{
					WornShortsword.class,
					MagesStaff.class,
					Dagger.class,
					Gloves.class,
					Rapier.class,
					Cudgel.class,
					Warpick.class, //from Devoted Pixel Dungeon,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Fork.class,
					//lustrous, Lustrous PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Cord.class
			};
			WEP_T1.defaultProbs = new float[]{ 2, 0, 2, 2, 2, 2, 2, 1, 1 };
			WEP_T1.probs = WEP_T1.defaultProbs.clone();
			
			WEP_T2.classes = new Class<?>[]{
					Shortsword.class,
					HandAxe.class,
					Spear.class,
					Quarterstaff.class,
					Dirk.class,
					Sickle.class,
					Pickaxe.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Wicker.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.XunNunchaku.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Vineshield.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crabclaw.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Jiewan.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Smallrunicblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Havoc.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.XunStoneHammer.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SleeveArrow.class
			};
			WEP_T2.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			WEP_T2.probs = WEP_T2.defaultProbs.clone();
			
			WEP_T3.classes = new Class<?>[]{
					Sword.class,
					Mace.class,
					Scimitar.class,
					RoundShield.class,
					Sai.class,
					Whip.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Daggeraxe.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Bayonet.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Roguedagger.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortrunicblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.XunKnife.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.XunScythe.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LightFlail.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Windblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Zhouyi.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HiddenBlade.class
			};
			WEP_T3.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			WEP_T3.probs = WEP_T3.defaultProbs.clone();
			
			WEP_T4.classes = new Class<?>[]{
					Longsword.class,
					BattleAxe.class,
					Flail.class,
					RunicBlade.class,
					AssassinsBlade.class,
					Crossbow.class,
					Katana.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.XunHalberd.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.KiteShield.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Twobroadaxe.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Wolftailgrassspear.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Hoe.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Jieniu.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crystalsword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Darkgoldsword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Futsunomitama.class
			};
			WEP_T4.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			WEP_T4.probs = WEP_T4.defaultProbs.clone();
			
			WEP_T5.classes = new Class<?>[]{
					Greatsword.class,
					WarHammer.class,
					Glaive.class,
					Greataxe.class,
					Greatshield.class,
					Gauntlet.class,
					WarScythe.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SummonerWhip.class, //from Ryuse's PD
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Chainwhip.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Ironbar.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longassassinsblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longrunicblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatknife.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Miaoblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.XunHeavyFlail.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Lightsword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.DMdrill.class
			};
			WEP_T5.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			WEP_T5.probs = WEP_T5.defaultProbs.clone();

			WEP_T6.classes = new Class<?>[]{
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.PalermoSword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.SakuraBlossomBlade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.TwoHandedGreatsword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.VenomousSickle.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.GreatGreatGreatsword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.DemonTailWhip.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shangfang.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Doublesword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Jingubang.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Etherealsword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Darknesssword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Ripperclaw.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rake.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Canopy.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dwarvessword.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Erlangknife.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatrunicblade.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Fetter.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.StoneCudgel.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ZhugeCrossbow.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Chixiao.class
			};
			WEP_T6.defaultProbs = new float[]{ 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2 };
			WEP_T6.probs = WEP_T6.defaultProbs.clone();
			
			//see Generator.randomArmor
			ARMOR.classes = new Class<?>[]{
					ClothArmor.class,
					LeatherArmor.class,
					MailArmor.class,
					ScaleArmor.class,
					PlateArmor.class,
					WarriorArmor.class,
					MageArmor.class,
					RogueArmor.class,
					HuntressArmor.class,
					DuelistArmor.class,
					ClericArmor.class
			};
			ARMOR.probs = new float[]{ 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0 };
			
			//see Generator.randomMissile
			MISSILE.classes = new Class<?>[]{};
			MISSILE.probs = new float[]{};
			
			MIS_T1.classes = new Class<?>[]{
					ThrowingStone.class,
					ThrowingKnife.class,
					ThrowingSpike.class,
					Dart.class,
					WoodenBoomerang.class, //from Devoted Pixel Dungeon
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Clay.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.BoneFragment.class
			};
			MIS_T1.defaultProbs = new float[]{ 3, 3, 3, 0, 3, 1, 1 };
			MIS_T1.probs = MIS_T1.defaultProbs.clone();
			
			MIS_T2.classes = new Class<?>[]{
					FishingSpear.class,
					ThrowingClub.class,
					Shuriken.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.LightBoomerang.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Mucus.class
			};
			MIS_T2.defaultProbs = new float[]{ 3, 3, 3, 1, 1 };
			MIS_T2.probs = MIS_T2.defaultProbs.clone();
			
			MIS_T3.classes = new Class<?>[]{
					ThrowingSpear.class,
					Kunai.class,
					Bolas.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.CoinDart.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.SmokeBombWep.class
			};
			MIS_T3.defaultProbs = new float[]{ 3, 3, 3, 1, 1 };
			MIS_T3.probs = MIS_T3.defaultProbs.clone();
			
			MIS_T4.classes = new Class<?>[]{
					Javelin.class,
					Tomahawk.class,
					HeavyBoomerang.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Lancet.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ForceCobble.class
			};
			MIS_T4.defaultProbs = new float[]{ 3, 3, 3, 1, 1 };
			MIS_T4.probs = MIS_T4.defaultProbs.clone();
			
			MIS_T5.classes = new Class<?>[]{
					Trident.class,
					ThrowingHammer.class,
					ForceCube.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Headdart.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.FlyingCymbals.class
			};
			MIS_T5.defaultProbs = new float[]{ 3, 3, 3, 1, 1 };
			MIS_T5.probs = MIS_T5.defaultProbs.clone();
			
			FOOD.classes = new Class<?>[]{
					Food.class,
					Pasty.class,
					MysteryMeat.class };
			FOOD.defaultProbs = new float[]{ 4, 1, 0 };
			FOOD.probs = FOOD.defaultProbs.clone();

			FOOD_NEW.classes = new Class<?>[]{
					com.shatteredpixel.shatteredpixeldungeon.items.food.RatatouilleFood.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.CoffeeBean.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.DeepfriedRat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Egg.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.FriedEgg.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Milk.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Omelet.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.MilkCheese.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Flour.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Pancakes.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.PancakesWithCheese.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Tomato.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Wheat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Bread.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Oil.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Potato.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Hashbrowns.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.CompleteBreakfast.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Bruschetta.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Pizza.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Spaghetti.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Coffee.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.TripleShotEspresso.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.StirFry.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Fish.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.BakedFish.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.CrispyBass.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.BerryBalls.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Sashimi.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Meatballs.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Sugar.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.CookedWarrior.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Cookies.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.IceCream.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.DanishPastry.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.CakeBase.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.BerryCake.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.ChocolateCake.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.BasedCake.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.CheeseSlice.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.SmallMeat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledSmallMeat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.StewedSmallMeat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.SmallFrozenCarpaccio.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.GoldenMeat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.WaxBar.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Nuts.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.Piethon.class,
					com.shatteredpixel.shatteredpixeldungeon.items.food.TidePod.class
			};
			FOOD_NEW.probs = new float[]{ 0.2f, 0.1f, 0.2f, 0.4f, 0.3f, 0.4f, 0.3f, 0.3f, 0.4f, 0.2f, 0.05f, 0.4f, 0.5f, 0.3f, 0.4f, 0.5f, 0.2f, 0.1f, 0.15f, 0.15f, 0.2f, 0.2f, 0.1f, 0.2f, 0.4f, 0.25f, 0.2f, 0.2f, 0.3f, 0.15f, 0.4f, 0.05f, 0.2f, 0.2f, 0.2f, 0.1f, 0.06f, 0.04f, 0.02f, 0.3f, 0.7f, 0.5f, 0.5f, 0.4f, 0.01f, 0.06f, 0.1f, 0.1f, 0.05f };

			EXOTIC.classes = com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion.exoToReg.keySet().toArray(new Class<?>[0]);
			EXOTIC.probs = new float[EXOTIC.classes.length];
			java.util.Arrays.fill(EXOTIC.probs, 1f);
			IDOL.classes = new Class<?>[]{
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Cards.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ShadowShard.class,
					com.shatteredpixel.shatteredpixeldungeon.items.Stylus.class,
					com.shatteredpixel.shatteredpixeldungeon.items.Gold.class,
					com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SacrificialKnife.class };
			IDOL.probs = new float[]{ 20, 10, 15, 15, 20 };
			
			RING.classes = new Class<?>[]{
					RingOfAccuracy.class,
					RingOfArcana.class,
					RingOfElements.class,
					RingOfEnergy.class,
					RingOfEvasion.class,
					RingOfForce.class,
					RingOfFuror.class,
					RingOfHaste.class,
					RingOfMight.class,
					RingOfSharpshooting.class,
					RingOfTenacity.class,
					RingOfWealth.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfVision.class,
					com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSkill.class}; //fellow
			RING.defaultProbs = new float[]{ 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3 };
			RING.probs = RING.defaultProbs.clone();
			
			ARTIFACT.classes = new Class<?>[]{
					AlchemistsToolkit.class,
					ChaliceOfBlood.class,
					CloakOfShadows.class,
					DriedRose.class,
					EtherealChains.class,
					HolyTome.class,
					HornOfPlenty.class,
					MasterThievesArmband.class,
					SandalsOfNature.class,
					SkeletonKey.class,
					TalismanOfForesight.class,
					TimekeepersHourglass.class,
					UnstableSpellbook.class,
					//elektro, Elektrocheckers PD
					com.shatteredpixel.shatteredpixeldungeon.items.artifacts.BloodOrb.class,
					com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrackedGeode.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ElementalMask.class
			};
			ARTIFACT.defaultProbs = new float[]{ 1, 1, 0, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			ARTIFACT.probs = ARTIFACT.defaultProbs.clone();

			HELMET.classes = new Class<?>[]{
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.CircletEmerald.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.CrownOfDwarf.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.GuardHelmet.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.HeaddressRegeneration.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.HelmetBarbarian.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.HelmetCrusader.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.HoodApprentice.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.LittlePail.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.MaskOfClown.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.MaskOfHorror.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.MaskOfLider.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.MaskOfMadness.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.RangerHat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.StrawHat.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.TurtleScarf.class,
					com.shatteredpixel.shatteredpixeldungeon.items.helmets.WizardHat.class
			};
			//the crown and the mask of madness never drop on their own, as in Ryuse's PD
			HELMET.defaultProbs = new float[]{ 1, 0, 0.1f, 1, 1, 1, 1, 1, 1, 1, 0.1f, 0, 0.2f, 0.1f, 1, 1 };
			HELMET.probs = HELMET.defaultProbs.clone();

			//summoning
			STAFF.classes = new Class<?>[]{};
			for (Class<?>[] tier : STAFF_TIERS) {
				Class<?>[] grown = java.util.Arrays.copyOf(STAFF.classes, STAFF.classes.length + tier.length);
				System.arraycopy(tier, 0, grown, STAFF.classes.length, tier.length);
				STAFF.classes = grown;
			}
			STAFF.defaultProbs = new float[STAFF.classes.length];
			java.util.Arrays.fill(STAFF.defaultProbs, 1);
			STAFF.probs = STAFF.defaultProbs.clone();

			//Trinkets are unique like artifacts, but unlike them you can only have one at once
			//So we don't need the same enforcement of uniqueness
			TRINKET.classes = new Class<?>[]{
					RatSkull.class,
					ParchmentScrap.class,
					PetrifiedSeed.class,
					ExoticCrystals.class,
					MossyClump.class,
					DimensionalSundial.class,
					ThirteenLeafClover.class,
					TrapMechanism.class,
					MimicTooth.class,
					WondrousResin.class,
					EyeOfNewt.class,
					SaltCube.class,
					VialOfBlood.class,
					ShardOfOblivion.class,
					ChaoticCenser.class,
					FerretTuft.class,
					CrackedSpyglass.class,
					//xun, Xun's PD
					com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WornLock.class,
					com.shatteredpixel.shatteredpixeldungeon.items.trinkets.StoneofIntelligence.class,
					com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MemberCard.class,
					com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MagicalGem.class,
					com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CursedCoin.class,
					com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SolidifiedMetal.class
			};
			TRINKET.defaultProbs = new float[]{ 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 };
			TRINKET.probs = TRINKET.defaultProbs.clone();

			RearrangedLoot.apply(); //rearranged, Re-ARranged PD's weapons, trinkets and new categories
			CommunityLoot.apply(); //Community PD's two tier 4 weapons, Necklace of Ice and Broken Treasure Box
			ChancelLoot.apply(); //Chancel PD's pavise, knobkerry, kpinga and four runestones
			ExpandedLoot.apply(); //expanded, claymore, monkey fist, Spectronomicon and wooden spoon
			RingedLoot.apply(); //ringed, Shard of Hunger
			TormentLoot.apply(); //torment, bows, tier 6 and 7 weapons, wand of plasma, experience belt
			CommunityLoot.add(Category.WEP_T1, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.FryingPan.class }, new float[]{ 1 }); //survival, frying pan
			CommunityLoot.add(Category.WEP_T5, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ThreeDirectionsword.class }, new float[]{ 1 }); //satori, serpent blade
			CommunityLoot.add(Category.WEP_T5, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AdvancedRapier.class }, new float[]{ 1 }); //shutter, advanced rapier
			CommunityLoot.add(Category.WEP_T1, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.A_New_DesperateThreeBlades.class }, new float[]{ 2 }); //pushpull, desperate three blades, weight 2 as in the mod
			CommunityLoot.add(Category.WEP_T2, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.A_New_DesperateThreeBlades.class }, new float[]{ 2 }); //pushpull
			CommunityLoot.add(Category.WAND, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfHumor.class }, new float[]{ 3 }); //satori, peachwood sword
			CommunityLoot.add(Category.WAND, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfAntiMagic.class }, new float[]{ 3 }); //clover, wand of anti-magic
			CommunityLoot.add(Category.ARTIFACT, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.artifacts.FlyingCarpet.class }, new float[]{ 1 }); //clover, flying carpet
			CommunityLoot.add(Category.WAND, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfSapping.class, com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfChanneling.class }, new float[]{ 3, 2 }); //prismatic, wands of sapping and channeling, weights as in the mod
			CommunityLoot.add(Category.WEP_T1, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HeroLongSword.class }, new float[]{ 1 }); //greedy, hero's longsword
			CommunityLoot.add(Category.WEP_T2, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.TendonHookSickle.class }, new float[]{ 1 }); //greedy, tendon hook sickle
			CommunityLoot.add(Category.ARTIFACT, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.artifacts.WheelChair.class }, new float[]{ 1 }); //greedy, wheelchair
			CommunityLoot.add(Category.ARTIFACT, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.class }, new float[]{ 1 }); //greedy, shiva bangle

			for (Category cat : Category.values()){
				if (cat.defaultProbs2 != null){
					cat.defaultProbsTotal = new float[cat.defaultProbs.length];
					for (int i = 0; i < cat.defaultProbs.length; i++){
						cat.defaultProbsTotal[i] = cat.defaultProbs[i] + cat.defaultProbs2[i];
					}
				}
			}
		}
	}

	private static final float[][] floorSetTierProbs = new float[][] {
			{0, 75, 20,  4,  1},
			{0, 25, 50, 20,  5},
			{0,  0, 40, 50, 10},
			{0,  0, 20, 40, 40},
			{0,  0,  0, 20, 80}
	};

	//even shorter only finds tier 1 to 3 gear
	private static float[] tierProbs( int floorSet ){
		float[] modes = com.shatteredpixel.shatteredpixeldungeon.GameModes.tierProbs(floorSet);
		return modes != null ? modes : floorSetTierProbs[floorSet];
	}

	private static boolean usingFirstDeck = false;
	private static HashMap<Category,Float> defaultCatProbs = new LinkedHashMap<>();
	private static HashMap<Category,Float> categoryProbs = new LinkedHashMap<>();

	public static void fullReset() {
		usingFirstDeck = Random.Int(2) == 0;
		generalReset();
		for (Category cat : Category.values()) {
			cat.using2ndProbs =  cat.defaultProbs2 != null && Random.Int(2) == 0;
			reset(cat);
			if (cat.defaultProbs != null) {
				cat.seed = Random.Long();
				cat.dropped = 0;
			}
		}
	}

	public static void generalReset(){
		for (Category cat : Category.values()) {
			categoryProbs.put( cat, usingFirstDeck ? cat.firstProb : cat.secondProb );
			defaultCatProbs.put( cat, cat.firstProb + cat.secondProb );
		}
	}

	public static void reset(Category cat){
		if (cat.defaultProbs != null) {
			if (cat.defaultProbs2 != null){
				cat.using2ndProbs = !cat.using2ndProbs;
				cat.probs = cat.using2ndProbs ? cat.defaultProbs2.clone() : cat.defaultProbs.clone();
			} else {
				cat.probs = cat.defaultProbs.clone();
			}
		}
	}

	//reverts changes to drop chances generates by this item
	//equivalent of shuffling the card back into the deck, does not preserve order!
	public static void undoDrop(Item item){
		undoDrop(item.getClass());
	}

	public static void undoDrop(Class cls){
		for (Category cat : Category.values()){
			if (cls.isAssignableFrom(cat.superClass)){
				if (cat.defaultProbs == null) continue;
				for (int i = 0; i < cat.classes.length; i++){
					if (cls == cat.classes[i]){
						cat.probs[i]++;
					}
				}
			}
		}
	}
	
	public static Item random() {
		Category cat = Random.chances( categoryProbs );
		if (cat == null){
			usingFirstDeck = !usingFirstDeck;
			generalReset();
			cat = Random.chances( categoryProbs );
		}
		categoryProbs.put( cat, categoryProbs.get( cat ) - 1);
		//categories the mods added are skipped until Yog is beaten in a copy from GitHub, see ModsUnlock
		for (int tries = 0; tries < 20 && com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked() && !shatteredCategory(cat); tries++){
			cat = Random.chances( categoryProbs );
			if (cat == null){
				usingFirstDeck = !usingFirstDeck;
				generalReset();
				cat = Random.chances( categoryProbs );
			}
			categoryProbs.put( cat, categoryProbs.get( cat ) - 1);
		}

		if (cat == Category.SEED) {
			//We specifically use defaults for seeds here because, unlike other item categories
			// their predominant source of drops is grass, not levelgen. This way the majority
			// of seed drops still use a deck, but the few that are spawned by levelgen are consistent
			return randomUsingDefaults(cat);
		} else {
			return random(cat);
		}
	}

	public static Item randomUsingDefaults(){
		Category cat = Random.chances( defaultCatProbs );
		//categories the mods added are skipped until Yog is beaten in a copy from GitHub, see ModsUnlock
		for (int tries = 0; tries < 20 && com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked() && !shatteredCategory(cat); tries++){
			cat = Random.chances( defaultCatProbs );
		}
		return randomUsingDefaults(cat);
	}
	
	public static Item random( Category cat ) {
		Item item = com.shatteredpixel.shatteredpixeldungeon.MusicImplant.unlucky(randomForCategory(cat)); //musicimplant, unlucky
		for (int tries = 0; tries < 20 && modded(item); tries++){
			item = com.shatteredpixel.shatteredpixeldungeon.MusicImplant.unlucky(randomForCategory(cat));
		}
		return item;
	}

	private static final java.util.List<String> SHATTERED_CATEGORIES = java.util.Arrays.asList(
			"TRINKET", "WEAPON", "WEP_T1", "WEP_T2", "WEP_T3", "WEP_T4", "WEP_T5", "ARMOR", "MISSILE",
			"MIS_T1", "MIS_T2", "MIS_T3", "MIS_T4", "MIS_T5", "WAND", "RING", "ARTIFACT", "FOOD", "POTION", "SEED");

	private static boolean shatteredCategory( Category cat ){
		return cat == null || SHATTERED_CATEGORIES.contains(cat.name());
	}

	//a copy from GitHub only finds Shattered's own items until Yog is beaten, see ModsUnlock
	private static boolean modded( Item item ){
		return item != null && com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()
				&& !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.isOriginal(item.getClass());
	}

	private static Item randomForCategory( Category cat ) {
		Item ringed = RingedLoot.ringFor(cat); //ringed, Ringed PD's four rings
		if (ringed != null) return ringed;
		Item arrows = TormentLoot.arrowsFor(cat); //torment, arrows while the hero has a bow
		if (arrows != null) return arrows;
		Item rbaGun = RBALoot.gunFor(cat); //rebluearchive, students with guns find guns
		if (rbaGun != null) return rbaGun;
		Item basis = com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.basisWandInstead(cat); //toocruelold, Nature Wands
		if (basis != null) return basis;
		switch (cat) {
			case ARMOR:
				return randomArmor();
			case WEAPON:
				return randomWeapon();
			//summoning
			case STAFF:
				return randomStaff();
			case MISSILE: {
				Item thrown = com.shatteredpixel.shatteredpixeldungeon.items.weapon.thrown.CombustedLoot.maybeRoll(); //Combusted
				return thrown != null ? thrown : randomMissile();
			}
			case ARTIFACT:
				Item item = randomArtifact();
				//if we're out of artifacts, return a ring instead.
				//do not use decks for that ring, as the # of artifacts genned can vary by gameplay
				return item != null ? item : randomUsingDefaults(Category.RING);
			default:
				if (cat.defaultProbs != null && cat.seed != null){
					Random.pushGenerator(cat.seed);
					for (int i = 0; i < cat.dropped; i++) Random.Long();
				}

				int i = Random.chances(cat.probs);
				if (i == -1) {
					reset(cat);
					i = Random.chances(cat.probs);
				}
				if (cat.defaultProbs != null) cat.probs[i]--;
				Class<?> itemCls = cat.classes[i];

				if (cat.defaultProbs != null && cat.seed != null){
					Random.popGenerator();
					cat.dropped++;
				}
				itemCls = com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.foodVariant(itemCls); //expanded, wooden spoon foods

				if (ExoticPotion.regToExo.containsKey(itemCls)){
					if (Random.Float() < ExoticCrystals.consumableExoticChance()){
						itemCls = ExoticPotion.regToExo.get(itemCls);
					}
				} else if (ExoticScroll.regToExo.containsKey(itemCls)){
					if (Random.Float() < ExoticCrystals.consumableExoticChance()){
						itemCls = ExoticScroll.regToExo.get(itemCls);
					}
				}

				return ((Item) Reflection.newInstance(itemCls)).random();
		}
	}

	//overrides any deck systems and always uses default probs
	// except for artifacts, which must always use a deck
	public static Item randomUsingDefaults( Category cat ){
		Item item = randomUsingDefaultsOnce(cat);
		for (int tries = 0; tries < 20 && modded(item); tries++) item = randomUsingDefaultsOnce(cat);
		return item;
	}

	private static Item randomUsingDefaultsOnce( Category cat ){
		Item rbaGun = RBALoot.gunFor(cat); //rebluearchive, students with guns find guns
		if (rbaGun != null) return rbaGun;
		if (cat == Category.WEAPON){
			return randomWeapon(true);
		} else if (cat == Category.MISSILE){
			return randomMissile(true);
		} else if (cat.defaultProbs == null || cat == Category.ARTIFACT) {
			return random(cat);
		} else if (cat.defaultProbsTotal != null){
			return ((Item) Reflection.newInstance(cat.classes[Random.chances(cat.defaultProbsTotal)])).random();
		} else {
			Class<?> itemCls = com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.foodVariant(cat.classes[Random.chances(cat.defaultProbs)]); //expanded, wooden spoon foods

			if (ExoticPotion.regToExo.containsKey(itemCls)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					itemCls = ExoticPotion.regToExo.get(itemCls);
				}
			} else if (ExoticScroll.regToExo.containsKey(itemCls)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					itemCls = ExoticScroll.regToExo.get(itemCls);
				}
			}

			return ((Item) Reflection.newInstance(itemCls)).random();
		}
	}
	
	public static Item random( Class<? extends Item> cl ) {
		return Reflection.newInstance(cl).random();
	}

	public static Armor randomArmor(){
		return randomArmor(Dungeon.depth / 5);
	}
	
	public static Armor randomArmor(int floorSet) {

		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length-1);
		
		Armor a = (Armor)Reflection.newInstance(Category.ARMOR.classes[Random.chances(tierProbs(floorSet))]);
		a.random();
		return com.shatteredpixel.shatteredpixeldungeon.TrapDungeon.armorVariant(a); //trap dungeon
	}

	//weapons from mods have tiers 0, 6 and 7, outside these tables. Indexing the tables with their tier crashed
	//transmutation and the other tier lookups for 161 weapons (2026-11-23), these clamp to the nearest tier
	public static Category wepTierAt( int index ){
		return wepTiers[Math.max(0, Math.min(wepTiers.length - 1, index))];
	}

	public static Category misTierAt( int index ){
		return misTiers[Math.max(0, Math.min(misTiers.length - 1, index))];
	}

	public static final Category[] wepTiers = new Category[]{
			Category.WEP_T1,
			Category.WEP_T2,
			Category.WEP_T3,
			Category.WEP_T4,
			Category.WEP_T5
	};

	public static MeleeWeapon randomWeapon(){
		return randomWeapon(Dungeon.depth / 5);
	}

	public static Item randomStaff(){
		int floorSet = (int)GameMath.gate(0, Dungeon.depth / 5, floorSetTierProbs.length-1);
		int tier = Random.chances(tierProbs(floorSet));
		//the froggit staff tier is the Conjurer's own, a found staff is one tier up
		tier = Math.max(1, tier);
		Class<?>[] choices = Category.STAFF_TIERS[Math.min(tier, Category.STAFF_TIERS.length - 1)];
		Item staff = (Item) Reflection.newInstance(choices[Random.Int(choices.length)]);
		return staff == null ? null : staff.random();
	}

	public static MeleeWeapon randomWeapon(int floorSet) {
		return randomWeapon(floorSet, false);
	}

	public static MeleeWeapon randomWeapon(boolean useDefaults) {
		return randomWeapon(Dungeon.depth / 5, useDefaults);
	}
	
	public static MeleeWeapon randomWeapon(int floorSet, boolean useDefaults) {

		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length-1);

		MeleeWeapon w;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHeroes.usesGuns()) return com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.randomGun(1 + Random.chances(tierProbs(floorSet))); //bluearchive
		if (useDefaults){
			w = (MeleeWeapon) randomUsingDefaults(wepTiers[Random.chances(tierProbs(floorSet))]);
		} else {
			w = (MeleeWeapon) random(wepTiers[Random.chances(tierProbs(floorSet))]);
		}
		return w;
	}
	
	public static final Category[] misTiers = new Category[]{
			Category.MIS_T1,
			Category.MIS_T2,
			Category.MIS_T3,
			Category.MIS_T4,
			Category.MIS_T5
	};
	
	public static MissileWeapon randomMissile(){
		return randomMissile(Dungeon.depth / 5);
	}

	public static MissileWeapon randomMissile(int floorSet) {
		return randomMissile(floorSet, false);
	}

	public static MissileWeapon randomMissile(boolean useDefaults) {
		return randomMissile(Dungeon.depth / 5, useDefaults);
	}

	public static MissileWeapon randomMissile(int floorSet, boolean useDefaults) {
		
		floorSet = (int)GameMath.gate(0, floorSet, floorSetTierProbs.length-1);

		//torment, a thrown weapon roll can come back as a bundle of arrows (TormentLoot.arrowsFor), roll again for a weapon
		Item w;
		int tries = 0;
		do {
			if (useDefaults){
				w = randomUsingDefaults(misTiers[Random.chances(tierProbs(floorSet))]);
			} else {
				w = random(misTiers[Random.chances(tierProbs(floorSet))]);
			}
		} while (!(w instanceof MissileWeapon) && ++tries < 20);
		return w instanceof MissileWeapon ? (MissileWeapon)w : new ThrowingStone();
	}

	//enforces uniqueness of artifacts throughout a run.
	public static Artifact randomArtifact() {
		Artifact a = randomArtifactOnce();
		for (int tries = 0; tries < 20 && modded(a); tries++) a = randomArtifactOnce();
		return modded(a) ? null : a;
	}

	private static Artifact randomArtifactOnce() {

		Category cat = Category.ARTIFACT;

		if (cat.defaultProbs != null && cat.seed != null){
			Random.pushGenerator(cat.seed);
			for (int i = 0; i < cat.dropped; i++) Random.Long();
		}

		int i = Random.chances( cat.probs );

		if (cat.defaultProbs != null && cat.seed != null){
			Random.popGenerator();
			cat.dropped++;
		}

		//if no artifacts are left, return null
		if (i == -1){
			return null;
		}

		cat.probs[i]--;
		return (Artifact) Reflection.newInstance((Class<? extends Artifact>) cat.classes[i]).random();

	}

	public static boolean claimArtifact(Class<?extends Artifact> artifact) {
		return removeArtifact(artifact);
	}

	public static boolean removeArtifact(Class<?extends Artifact> artifact) {
		Category cat = Category.ARTIFACT;
		for (int i = 0; i < cat.classes.length; i++){
			if (cat.classes[i].equals(artifact) && cat.probs[i] > 0) {
				cat.probs[i] = 0;
				return true;
			}
		}
		return false;
	}

	//puts an artifact back in the pool, for rewards that were offered but not taken. Assumes all artifacts weigh the same.
	public static boolean readdArtifact(Class<?extends Artifact> artifact) {
		Category cat = Category.ARTIFACT;
		for (int i = 0; i < cat.classes.length; i++){
			if (cat.classes[i].equals(artifact) && cat.probs[i] == 0) {
				cat.probs[i] = 1;
				return true;
			}
		}
		return false;
	}

	private static final String FIRST_DECK = "first_deck";
	private static final String GENERAL_PROBS = "general_probs";
	private static final String CATEGORY_PROBS = "_probs";
	private static final String CATEGORY_USING_PROBS2 = "_using_probs2";
	private static final String CATEGORY_SEED = "_seed";
	private static final String CATEGORY_DROPPED = "_dropped";

	public static void storeInBundle(Bundle bundle) {
		bundle.put(FIRST_DECK, usingFirstDeck);

		Float[] genProbs = categoryProbs.values().toArray(new Float[0]);
		float[] storeProbs = new float[genProbs.length];
		for (int i = 0; i < storeProbs.length; i++){
			storeProbs[i] = genProbs[i];
		}
		bundle.put( GENERAL_PROBS, storeProbs);

		for (Category cat : Category.values()){
			if (cat.defaultProbs == null) continue;

			bundle.put(cat.name().toLowerCase() + CATEGORY_PROBS, cat.probs);

			if (cat.defaultProbs2 != null){
				bundle.put(cat.name().toLowerCase() + CATEGORY_USING_PROBS2, cat.using2ndProbs);
			}

			if (cat.seed != null) {
				bundle.put(cat.name().toLowerCase() + CATEGORY_SEED, cat.seed);
				bundle.put(cat.name().toLowerCase() + CATEGORY_DROPPED, cat.dropped);
			}
		}
	}

	public static void restoreFromBundle(Bundle bundle) {
		fullReset();

		usingFirstDeck = bundle.getBoolean(FIRST_DECK);

		if (bundle.contains(GENERAL_PROBS)){
			float[] probs = bundle.getFloatArray(GENERAL_PROBS);
			if (probs.length == Category.values().length) {
				for (int i = 0; i < probs.length; i++) {
					categoryProbs.put(Category.values()[i], probs[i]);
				}
			}
		}

		for (Category cat : Category.values()){
			if (bundle.contains(cat.name().toLowerCase() + CATEGORY_PROBS)){
				float[] probs = bundle.getFloatArray(cat.name().toLowerCase() + CATEGORY_PROBS);
				if (cat.defaultProbs != null && probs.length == cat.defaultProbs.length){
					cat.probs = probs;
				}
				if (bundle.contains(cat.name().toLowerCase() + CATEGORY_USING_PROBS2)){
					cat.using2ndProbs = bundle.getBoolean(cat.name().toLowerCase() + CATEGORY_USING_PROBS2);
				} else {
					cat.using2ndProbs = false;
				}
				if (bundle.contains(cat.name().toLowerCase() + CATEGORY_SEED)){
					cat.seed = bundle.getLong(cat.name().toLowerCase() + CATEGORY_SEED);
					cat.dropped = bundle.getInt(cat.name().toLowerCase() + CATEGORY_DROPPED);
				}

				//pre-v3.3.0 conversion for artifacts (addition of tome and key)
				if (cat == Category.ARTIFACT && probs.length != cat.defaultProbs.length){
					int keyIDX = 9;
					int j = 0;
					for (int i = 0; i < probs.length; i++){
						if (j == keyIDX){
							cat.probs[j] = 1;
							j++;
						}
						cat.probs[j] = probs[i];
						j++;
					}
				}

			}
		}
		
	}
}
