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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Explosive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;

public class Badges {

	public enum BadgeType {
		HIDDEN, //internal badges used for data tracking
		LOCAL,  //unlocked on a per-run basis and added to overall player profile
		GLOBAL, //unlocked for the save profile only, usually over multiple runs
		JOURNAL //profile-based and also tied to the journal, which means they even unlock in seeded runs
	}

	public enum Badge {
		MASTERY_WARRIOR,
		MASTERY_MAGE,
		MASTERY_ROGUE,
		MASTERY_HUNTRESS,
		MASTERY_DUELIST,
		MASTERY_CLERIC,
		MASTERY_ZEALOT,
		MASTERY_ARTIFICER,
		MASTERY_SUMMONER,
		MASTERY_ALCHEMIST,
		MASTERY_VIKING,
		MASTERY_DRAGONKNIGHT,
		MASTERY_FRIAR,
		MASTERY_SLIMEGIRL,
		MASTERY_NINJA,
		MASTERY_DM400,
		MASTERY_PRINCESS,
		//rearranged
		MASTERY_GUNNER,
		MASTERY_SAMURAI,
		MASTERY_ADVENTURER,
		MASTERY_KNIGHT,
		MASTERY_MEDIC,
		MASTERY_ARCHER,
		//summoning
		MASTERY_CONJURER,
		MASTERY_FREEMAN, //transformation
		MASTERY_NECROHERO, //tower
		MASTERY_TANK, //tower
		MASTERY_APPRENTICE, //clairvoyant
		MASTERY_ELF, MASTERY_NECROMANCER, MASTERY_GNOLL, //reremixed
		MASTERY_HACKER, //ringed
		MASTERY_HERETIC, //scorched
		MASTERY_TROLL, //scorched
		MASTERY_SC_ALCHEMIST, //scorched
		MASTERY_SC_ELEMENTALIST, //scorched
		MASTERY_FLANDRE, //satori
		MASTERY_SR_CLERIC, //serenity
		MASTERY_ECH_ADVENTURER, //ech
		MASTERY_TM_ARCHER, //torment
		MASTERY_PUSHER, //pushpull
		MASTERY_ADD_DM, //added
		MASTERY_LU_WARRIOR, MASTERY_LU_MAGE, MASTERY_LU_ROGUE, MASTERY_LU_HUNTRESS, //lustrous
		MASTERY_TOWERPRIEST, //tower
		//bluearchive
		MASTERY_BA_ARIS, MASTERY_BA_NONOMI, MASTERY_BA_MIYAKO, MASTERY_BA_HOSHINO, MASTERY_BA_SHIROKO,
		MASTERY_BA_NOA, MASTERY_BA_MIYU, MASTERY_BA_YUZU, MASTERY_BA_IZUNA,
		MASTERY_RAT_KING, //deranged
		MASTERY_EXPLORER, //xun
		MASTERY_WRAITH, //xun
		MASTERY_ENGINEER, //xun
		FOUND_RATMOGRIFY,

		//bronze
		UNLOCK_MAGE                 ( 1 ),
		UNLOCK_ROGUE                ( 2 ),
		UNLOCK_HUNTRESS             ( 3 ),
		UNLOCK_DUELIST              ( 4 ),
		UNLOCK_CLERIC               ( 5 ),
		UNLOCK_ZEALOT               ( 25 ),
		UNLOCK_ARTIFICER            ( 6 ),
		UNLOCK_SUMMONER             ( 5 ),
		UNLOCK_ALCHEMIST            ( 6 ),
		UNLOCK_VIKING               ( 6 ),
		UNLOCK_DRAGONKNIGHT         ( 4 ),
		UNLOCK_FRIAR                ( 5 ),
		UNLOCK_SLIMEGIRL            ( 6 ),
		UNLOCK_NINJA                ( 4 ),
		UNLOCK_DM400                ( 3 ),
		UNLOCK_PRINCESS             ( 5 ),
		//rearranged, Re-ARranged PD's heroes, drawn with the existing unlock pictures
		UNLOCK_GUNNER               ( 1 ),
		UNLOCK_SAMURAI              ( 2 ),
		UNLOCK_ADVENTURER           ( 3 ),
		UNLOCK_KNIGHT               ( 4 ),
		UNLOCK_MEDIC                ( 5 ),
		UNLOCK_ARCHER               ( 6 ),
		UNLOCK_FREEMAN              ( 5 ), //transformation
		UNLOCK_NECROHERO            ( 3 ), //tower
		UNLOCK_TANK                 ( 1 ), //tower
		UNLOCK_TOWERPRIEST          ( 4 ), //tower
		UNLOCK_EXPLORER             ( 3 ), //xun
		UNLOCK_WRAITH               ( 2 ), //xun
		UNLOCK_ENGINEER             ( 5 ), //xun
		UNLOCK_ELF                  ( 3 ), //reremixed
		UNLOCK_NECROMANCER          ( 2 ), //reremixed
		UNLOCK_GNOLL                ( 1 ), //reremixed
		MONSTERS_SLAIN_1            ( 6 ),
		MONSTERS_SLAIN_2            ( 7 ),
		GOLD_COLLECTED_1            ( 8 ),
		GOLD_COLLECTED_2            ( 9 ),
		ITEM_LEVEL_1                ( 10 ),
		LEVEL_REACHED_1             ( 11 ),
		STRENGTH_ATTAINED_1         ( 12 ),
		FOOD_EATEN_1                ( 13 ),
		ITEMS_CRAFTED_1             ( 14 ),
		BOSS_SLAIN_1                ( 15 ),
		CATALOG_ONE_EQUIPMENT       ( 16, BadgeType.JOURNAL ),
		DEATH_FROM_FIRE             ( 17 ),
		DEATH_FROM_POISON           ( 18 ),
		DEATH_FROM_GAS              ( 19 ),
		DEATH_FROM_HUNGER           ( 20 ),
		DEATH_FROM_FALLING          ( 21 ),
		RESEARCHER_1                ( 22, BadgeType.JOURNAL ),
		GAMES_PLAYED_1              ( 23, BadgeType.GLOBAL ),
		HIGH_SCORE_1                ( 24 ),

		//silver
		NO_MONSTERS_SLAIN           ( 32 ),
		BOSS_SLAIN_REMAINS          ( 33 ),
		MONSTERS_SLAIN_3            ( 34 ),
		MONSTERS_SLAIN_4            ( 35 ),
		GOLD_COLLECTED_3            ( 36 ),
		GOLD_COLLECTED_4            ( 37 ),
		ITEM_LEVEL_2                ( 38 ),
		ITEM_LEVEL_3                ( 39 ),
		LEVEL_REACHED_2             ( 40 ),
		LEVEL_REACHED_3             ( 41 ),
		STRENGTH_ATTAINED_2         ( 42 ),
		STRENGTH_ATTAINED_3         ( 43 ),
		FOOD_EATEN_2                ( 44 ),
		FOOD_EATEN_3                ( 45 ),
		ITEMS_CRAFTED_2             ( 46 ),
		ITEMS_CRAFTED_3             ( 47 ),
		BOSS_SLAIN_2                ( 48 ),
		BOSS_SLAIN_3                ( 49 ),
		CATALOG_POTIONS_SCROLLS     ( 50 ),
		DEATH_FROM_ENEMY_MAGIC      ( 51 ),
		DEATH_FROM_FRIENDLY_MAGIC   ( 52 ),
		DEATH_FROM_SACRIFICE        ( 53 ),
		BOSS_SLAIN_1_WARRIOR,
		BOSS_SLAIN_1_MAGE,
		BOSS_SLAIN_1_ROGUE,
		BOSS_SLAIN_1_HUNTRESS,
		BOSS_SLAIN_1_DUELIST,
		BOSS_SLAIN_1_CLERIC,
		BOSS_SLAIN_1_ZEALOT,
		BOSS_SLAIN_1_ARTIFICER,
		BOSS_SLAIN_1_SUMMONER,
		BOSS_SLAIN_1_ALCHEMIST,
		BOSS_SLAIN_1_FRIAR,
		BOSS_SLAIN_1_SLIMEGIRL,
		BOSS_SLAIN_1_NINJA,
		BOSS_SLAIN_1_DM400,
		BOSS_SLAIN_1_PRINCESS,
		BOSS_SLAIN_1_GUNNER, //rearranged
		BOSS_SLAIN_1_SAMURAI,
		BOSS_SLAIN_1_ADVENTURER,
		BOSS_SLAIN_1_KNIGHT,
		BOSS_SLAIN_1_MEDIC,
		BOSS_SLAIN_1_ARCHER,
		//summoning
		BOSS_SLAIN_1_CONJURER,
		BOSS_SLAIN_1_FREEMAN, //transformation
		BOSS_SLAIN_1_NECROHERO, //tower
		BOSS_SLAIN_1_TANK, //tower
		BOSS_SLAIN_1_TOWERPRIEST, //tower
		BOSS_SLAIN_1_RAT_KING, //deranged
		BOSS_SLAIN_1_EXPLORER, //xun
		BOSS_SLAIN_1_WRAITH, //xun
		BOSS_SLAIN_1_ENGINEER, //xun
		BOSS_SLAIN_1_ELF, BOSS_SLAIN_1_NECROMANCER, BOSS_SLAIN_1_GNOLL, //reremixed
		BOSS_SLAIN_1_HACKER, //ringed
		BOSS_SLAIN_1_HERETIC, //scorched
		BOSS_SLAIN_1_TROLL, //scorched
		BOSS_SLAIN_1_SC_ALCHEMIST, //scorched
		BOSS_SLAIN_1_SC_ELEMENTALIST, //scorched
		BOSS_SLAIN_1_FLANDRE, //satori
		BOSS_SLAIN_1_SR_CLERIC, //serenity
		BOSS_SLAIN_1_ECH_ADVENTURER, //ech
		BOSS_SLAIN_1_TM_ARCHER, //torment
		BOSS_SLAIN_1_PUSHER, //pushpull
		BOSS_SLAIN_1_ADD_DM, //added
		BOSS_SLAIN_1_LU_WARRIOR, BOSS_SLAIN_1_LU_MAGE, BOSS_SLAIN_1_LU_ROGUE, BOSS_SLAIN_1_LU_HUNTRESS, //lustrous
		BOSS_SLAIN_1_VIKING,
		BOSS_SLAIN_1_DRAGONKNIGHT,
		BOSS_SLAIN_1_ALL_CLASSES    ( 54, BadgeType.GLOBAL ),
		RESEARCHER_2                ( 55, BadgeType.JOURNAL ),
		GAMES_PLAYED_2              ( 56, BadgeType.GLOBAL ),
		HIGH_SCORE_2                ( 57 ),

		//gold
		ENEMY_HAZARDS               ( 64 ),
		PIRANHAS                    ( 65 ),
		GRIM_WEAPON                 ( 66 ),
		BAG_BOUGHT_VELVET_POUCH,
		BAG_BOUGHT_SCROLL_HOLDER,
		BAG_BOUGHT_POTION_BANDOLIER,
		BAG_BOUGHT_MAGICAL_HOLSTER,
		ALL_BAGS_BOUGHT             ( 67 ),
		MASTERY_COMBO               ( 68 ),
		MONSTERS_SLAIN_5            ( 69 ),
		GOLD_COLLECTED_5            ( 70 ),
		ITEM_LEVEL_4                ( 71 ),
		LEVEL_REACHED_4             ( 72 ),
		STRENGTH_ATTAINED_4         ( 73 ),
		STRENGTH_ATTAINED_5         ( 74 ),
		FOOD_EATEN_4                ( 75 ),
		FOOD_EATEN_5                ( 76 ),
		ITEMS_CRAFTED_4             ( 77 ),
		ITEMS_CRAFTED_5             ( 78 ),
		BOSS_SLAIN_4                ( 79 ),
		ALL_RARE_ENEMIES            ( 80, BadgeType.JOURNAL ), //no longer all, just 10 as of v3.1
		DEATH_FROM_GRIM_TRAP        ( 81 ), //also disintegration traps
		VICTORY                     ( 82 ),
		BOSS_CHALLENGE_1            ( 83 ),
		BOSS_CHALLENGE_2            ( 84 ),
		RESEARCHER_3                ( 85, BadgeType.JOURNAL ),
		GAMES_PLAYED_3              ( 86, BadgeType.GLOBAL ),
		HIGH_SCORE_3                ( 87 ),

		//platinum
		MANY_BUFFS                  ( 96 ),
		ITEM_LEVEL_5                ( 97 ),
		LEVEL_REACHED_5             ( 98 ),
		HAPPY_END                   ( 99 ),
		VICTORY_RANDOM              ( 100 ),
		HAPPY_END_REMAINS           ( 101 ),
		RODNEY                      ( 102, BadgeType.JOURNAL ),
		VICTORY_WARRIOR,
		VICTORY_MAGE,
		VICTORY_ROGUE,
		VICTORY_HUNTRESS,
		VICTORY_DUELIST,
		VICTORY_CLERIC,
		VICTORY_ZEALOT,
		VICTORY_ARTIFICER,
		VICTORY_SUMMONER,
		VICTORY_ALCHEMIST,
		VICTORY_FRIAR,
		VICTORY_SLIMEGIRL,
		VICTORY_NINJA,
		VICTORY_DM400,
		VICTORY_PRINCESS,
		VICTORY_GUNNER, //rearranged
		VICTORY_SAMURAI,
		VICTORY_ADVENTURER,
		VICTORY_KNIGHT,
		VICTORY_MEDIC,
		VICTORY_ARCHER,
		//summoning
		VICTORY_CONJURER,
		VICTORY_FREEMAN, //transformation
		VICTORY_NECROHERO, //tower
		VICTORY_TANK, //tower
		VICTORY_TOWERPRIEST, //tower
		VICTORY_RAT_KING, //deranged
		VICTORY_EXPLORER, //xun
		VICTORY_WRAITH, //xun
		VICTORY_ENGINEER, //xun
		VICTORY_ELF, VICTORY_NECROMANCER, VICTORY_GNOLL, //reremixed
		VICTORY_HACKER, //ringed
		VICTORY_HERETIC, //scorched
		VICTORY_TROLL, //scorched
		VICTORY_SC_ALCHEMIST, //scorched
		VICTORY_SC_ELEMENTALIST, //scorched
		VICTORY_FLANDRE, //satori
		VICTORY_SR_CLERIC, //serenity
		VICTORY_ECH_ADVENTURER, //ech
		VICTORY_TM_ARCHER, //torment
		VICTORY_PUSHER, //pushpull
		VICTORY_ADD_DM, //added
		VICTORY_LU_WARRIOR, VICTORY_LU_MAGE, VICTORY_LU_ROGUE, VICTORY_LU_HUNTRESS, //lustrous
		VICTORY_VIKING,
		VICTORY_DRAGONKNIGHT,
		VICTORY_ALL_CLASSES         ( 103, BadgeType.GLOBAL ),
		DEATH_FROM_ALL              ( 104, BadgeType.GLOBAL ),
		BOSS_SLAIN_3_GLADIATOR,
		BOSS_SLAIN_3_BERSERKER,
		BOSS_SLAIN_3_WARLOCK,
		BOSS_SLAIN_3_BATTLEMAGE,
		BOSS_SLAIN_3_FREERUNNER,
		BOSS_SLAIN_3_ASSASSIN,
		BOSS_SLAIN_3_SNIPER,
		BOSS_SLAIN_3_WARDEN,
		BOSS_SLAIN_3_CHAMPION,
		BOSS_SLAIN_3_MONK,
		BOSS_SLAIN_3_PRIEST,
		BOSS_SLAIN_3_PALADIN,
		BOSS_SLAIN_3_CONJURER,
		BOSS_SLAIN_3_DEVOTEE,
		BOSS_SLAIN_3_ALL_SUBCLASSES ( 105, BadgeType.GLOBAL ),
		BOSS_CHALLENGE_3            ( 106 ),
		BOSS_CHALLENGE_4            ( 107 ),
		RESEARCHER_4                ( 108, BadgeType.JOURNAL ),
		GAMES_PLAYED_4              ( 109, BadgeType.GLOBAL ),
		HIGH_SCORE_4                ( 110 ),
		CHAMPION_1                  ( 111 ),

		//diamond
		PACIFIST_ASCENT             ( 120 ),
		TAKING_THE_MICK             ( 121 ), //This might be the most obscure game reference I've made
		BOSS_CHALLENGE_5            ( 122 ),
		RESEARCHER_5                ( 123, BadgeType.JOURNAL ),
		GAMES_PLAYED_5              ( 124, BadgeType.GLOBAL ),
		HIGH_SCORE_5                ( 125 ),
		CHAMPION_2                  ( 126 ),
		CHAMPION_3                  ( 127 ),

		//Shittened PD
		VICTORY_SAUL                ( 128 ),
		BOREDOM                     ( 129 ),
		FRIEND                      ( 130 ),
		TURD_1                      ( 131 ),
		TURD_2                      ( 132 ),
		TURD_3                      ( 133 ),
		NOT_SHITTENED               ( 134 ),
		RATATOUILLE                 ( 135 ),
		RATS_1                      ( 136 ),
		RATS_2                      ( 137 ),
		RATS_3                      ( 138 ),
		RATS_4                      ( 139 ),
		PAT_RAT                     ( 140 ),
		KETCHUP                     ( 141 ),
		//Shittened PD item skins, kept in the journal like the catalog badges
		ALL_SEAL_SKINS              ( 142, BadgeType.JOURNAL ),
		ALL_CLOAK_SKINS             ( 143, BadgeType.JOURNAL ),
		ALL_BOW_SKINS               ( 144, BadgeType.JOURNAL ),
		ALL_WAND_SKINS              ( 145, BadgeType.JOURNAL ),
		ALL_ARMOR_SKINS             ( 146, BadgeType.JOURNAL ),
		ALL_BOOK_SKINS              ( 147, BadgeType.JOURNAL ),
		ALL_RUNIC_SKINS             ( 148, BadgeType.JOURNAL ),
		ALL_LSWORD_SKINS            ( 149, BadgeType.JOURNAL ),
		ALL_GLAIVE_SKINS            ( 150, BadgeType.JOURNAL ),
		ALL_AXE_SKINS               ( 151, BadgeType.JOURNAL ),
		SKINS_1                     ( 152, BadgeType.JOURNAL ),
		SKINS_2                     ( 153, BadgeType.JOURNAL ),
		SKINS_3                     ( 154, BadgeType.JOURNAL ),
		SKINS_4                     ( 155, BadgeType.JOURNAL ),
		ALL_SKINS                   ( 156, BadgeType.JOURNAL ),
		ALL_HAMMER_SKINS            ( 157, BadgeType.JOURNAL ),
		JACKPOT                     ( 160 ),
		NIGHTMARE_SLAIN             ( 161 ), //summoning
		SPIRIT_SLAIN                ( 162 ), //summoning

		//Onyx's Pixel Dungeon, all drawn with the onyx gem
		WORLD_HOPPER                ( 163 ),
		MOD_SAMPLER                 ( 164 ),
		EVERY_WORLD                 ( 165, BadgeType.GLOBAL ),
		BOSS_BUFFET                 ( 166 ),
		ALL_BOSSES                  ( 167, BadgeType.GLOBAL ),
		CURIOUS                     ( 168, BadgeType.GLOBAL ),
		SHARPSHOOTER                ( 169 ),
		INSCRIBED                   ( 170 ),
		TRUE_LOVE                   ( 171, BadgeType.GLOBAL ),
		CAPYBARA_FRIEND             ( 172 ),
		SHORT_STORY                 ( 173 ),
		MIXTAPE                     ( 174, BadgeType.GLOBAL ),
		//bluearchive and rebluearchive, hidden badges for the students as in both mods (see BlueArchiveBadges)
		BOSS_SLAIN_1_BA_ARIS, BOSS_SLAIN_1_BA_NONOMI, BOSS_SLAIN_1_BA_MIYAKO, BOSS_SLAIN_1_BA_HOSHINO, BOSS_SLAIN_1_BA_SHIROKO, BOSS_SLAIN_1_BA_NOA, BOSS_SLAIN_1_BA_MIYU, BOSS_SLAIN_1_BA_YUZU, BOSS_SLAIN_1_BA_IZUNA,
		VICTORY_BA_ARIS, VICTORY_BA_NONOMI, VICTORY_BA_MIYAKO, VICTORY_BA_HOSHINO, VICTORY_BA_SHIROKO, VICTORY_BA_NOA, VICTORY_BA_MIYU, VICTORY_BA_YUZU, VICTORY_BA_IZUNA,
		MASTERY_RBA_ARIS, MASTERY_RBA_NONOMI, MASTERY_RBA_MIYAKO, MASTERY_RBA_HOSHINO, MASTERY_RBA_SHIROKO, MASTERY_RBA_NOA, MASTERY_RBA_MIYU, MASTERY_RBA_YUZU, MASTERY_RBA_IZUNA, MASTERY_RBA_MIKA, MASTERY_RBA_MARI,
		BOSS_SLAIN_1_RBA_ARIS, BOSS_SLAIN_1_RBA_NONOMI, BOSS_SLAIN_1_RBA_MIYAKO, BOSS_SLAIN_1_RBA_HOSHINO, BOSS_SLAIN_1_RBA_SHIROKO, BOSS_SLAIN_1_RBA_NOA, BOSS_SLAIN_1_RBA_MIYU, BOSS_SLAIN_1_RBA_YUZU, BOSS_SLAIN_1_RBA_IZUNA, BOSS_SLAIN_1_RBA_MIKA, BOSS_SLAIN_1_RBA_MARI,
		VICTORY_RBA_ARIS, VICTORY_RBA_NONOMI, VICTORY_RBA_MIYAKO, VICTORY_RBA_HOSHINO, VICTORY_RBA_SHIROKO, VICTORY_RBA_NOA, VICTORY_RBA_MIYU, VICTORY_RBA_YUZU, VICTORY_RBA_IZUNA, VICTORY_RBA_MIKA, VICTORY_RBA_MARI,
		BOSS_SLAIN_3_RBA_LIGHT_HERO, BOSS_SLAIN_3_RBA_BATTERY_CHARGE, BOSS_SLAIN_3_RBA_SHOOT_ALL, BOSS_SLAIN_3_RBA_SPREAD_SHOT, BOSS_SLAIN_3_RBA_RABBIT_SQUAD,
		BOSS_SLAIN_3_RBA_SUPPORT_DRONE, BOSS_SLAIN_3_RBA_SHIELD_BASH, BOSS_SLAIN_3_RBA_SWIFT_MOVEMENT, BOSS_SLAIN_3_RBA_PROFESSIONAL_RIDING, BOSS_SLAIN_3_RBA_BANK_ROBBER,
		BOSS_SLAIN_3_RBA_DOUBLE_BARREL, BOSS_SLAIN_3_RBA_CONVERSATION, BOSS_SLAIN_3_RBA_TELESCOPE, BOSS_SLAIN_3_RBA_CAMOUFLAGE, BOSS_SLAIN_3_RBA_AVANT_GARDE_KUN,
		BOSS_SLAIN_3_RBA_GAME_START, BOSS_SLAIN_3_RBA_SWITCHING, BOSS_SLAIN_3_RBA_CHASE, BOSS_SLAIN_3_RBA_CALL_OF_STAR, BOSS_SLAIN_3_RBA_LITTLE_ANGRY;

		public boolean meta;

		public int image;
		public BadgeType type;

		Badge(){
			this(-1, BadgeType.HIDDEN);
		}

		Badge( int image ) {
			this( image, BadgeType.LOCAL );
		}

		Badge( int image, BadgeType type ) {
			this.image = image;
			this.type = type;
		}

		public String title(){
			return Messages.get(this, name()+".title");
		}

		public String desc(){
			return Messages.get(this, name()+".desc");
		}
	}
	
	private static HashSet<Badge> global;
	private static HashSet<Badge> local = new HashSet<>();
	
	private static boolean saveNeeded = false;

	public static void reset() {
		local.clear();
		loadGlobal();
	}
	
	public static final String BADGES_FILE	= "badges.dat";
	private static final String BADGES		= "badges";
	
	private static final HashSet<String> removedBadges = new HashSet<>();
	static{
		//used only for save conversion since v2.5.0, actually removed in v4.0.0
		removedBadges.add("ALL_WEAPONS_IDENTIFIED");
		removedBadges.add("ALL_ARMOR_IDENTIFIED");
		removedBadges.add("ALL_WANDS_IDENTIFIED");
		removedBadges.add("ALL_RINGS_IDENTIFIED");
		removedBadges.add("ALL_ARTIFACTS_IDENTIFIED");
		removedBadges.add("ALL_POTIONS_IDENTIFIED");
		removedBadges.add("ALL_SCROLLS_IDENTIFIED");
		removedBadges.add("ALL_ITEMS_IDENTIFIED");
	}

	private static final HashMap<String, String> renamedBadges = new HashMap<>();
	static{
		//no renamed badges currently
	}

	public static HashSet<Badge> restore( Bundle bundle ) {
		HashSet<Badge> badges = new HashSet<>();
		if (bundle == null) return badges;
		
		String[] names = bundle.getStringArray( BADGES );
		if (names == null) return badges;

		for (int i=0; i < names.length; i++) {
			try {
				if (renamedBadges.containsKey(names[i])){
					names[i] = renamedBadges.get(names[i]);
				}
				if (!removedBadges.contains(names[i])){
					badges.add( Badge.valueOf( names[i] ) );
				}
			} catch (Exception e) {
				ShatteredPixelDungeon.reportException(e);
			}
		}

		addReplacedBadges(badges);
	
		return badges;
	}
	
	public static void store( Bundle bundle, HashSet<Badge> badges ) {
		addReplacedBadges(badges);

		int count = 0;
		String names[] = new String[badges.size()];
		
		for (Badge badge:badges) {
			names[count++] = badge.name();
		}
		bundle.put( BADGES, names );
	}
	
	public static void loadLocal( Bundle bundle ) {
		local = restore( bundle );
	}
	
	public static void saveLocal( Bundle bundle ) {
		store( bundle, local );
	}
	
	public static void loadGlobal() {
		if (global == null) {
			try {
				Bundle bundle = FileUtils.bundleFromFile( BADGES_FILE );
				global = restore( bundle );
				restoreProgress( bundle );

			} catch (IOException e) {
				global = new HashSet<>();
			}
		}
	}

	public static void saveGlobal(){
		saveGlobal(false);
	}

	public static void saveGlobal(boolean force) {
		if (saveNeeded || force) {
			
			Bundle bundle = new Bundle();
			store( bundle, global );
			storeProgress( bundle );
			
			try {
				FileUtils.bundleToFile(BADGES_FILE, bundle);
				saveNeeded = false;
			} catch (IOException e) {
				ShatteredPixelDungeon.reportException(e);
			}
		}
	}

	public static int totalUnlocked(boolean global){
		if (global) return Badges.global.size();
		else        return Badges.local.size();
	}

	public static void validateMonstersSlain() {
		validateVikingUnlock();
		Badge badge = null;
		
		if (!local.contains( Badge.MONSTERS_SLAIN_1 ) && Statistics.enemiesSlain >= 10) {
			badge = Badge.MONSTERS_SLAIN_1;
			local.add( badge );
		}
		if (!local.contains( Badge.MONSTERS_SLAIN_2 ) && Statistics.enemiesSlain >= 50) {
			if (badge != null) unlock(badge);
			badge = Badge.MONSTERS_SLAIN_2;
			local.add( badge );
		}
		if (!local.contains( Badge.MONSTERS_SLAIN_3 ) && Statistics.enemiesSlain >= 100) {
			if (badge != null) unlock(badge);
			badge = Badge.MONSTERS_SLAIN_3;
			local.add( badge );
		}
		if (!local.contains( Badge.MONSTERS_SLAIN_4 ) && Statistics.enemiesSlain >= 250) {
			if (badge != null) unlock(badge);
			badge = Badge.MONSTERS_SLAIN_4;
			local.add( badge );
		}
		if (!local.contains( Badge.MONSTERS_SLAIN_5 ) && Statistics.enemiesSlain >= 500) {
			if (badge != null) unlock(badge);
			badge = Badge.MONSTERS_SLAIN_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	public static void validateGoldCollected() {
		Badge badge = null;
		
		if (!local.contains( Badge.GOLD_COLLECTED_1 ) && Statistics.goldCollected >= 250) {
			if (badge != null) unlock(badge);
			badge = Badge.GOLD_COLLECTED_1;
			local.add( badge );
		}
		if (!local.contains( Badge.GOLD_COLLECTED_2 ) && Statistics.goldCollected >= 1000) {
			if (badge != null) unlock(badge);
			badge = Badge.GOLD_COLLECTED_2;
			local.add( badge );
		}
		if (!local.contains( Badge.GOLD_COLLECTED_3 ) && Statistics.goldCollected >= 2500) {
			if (badge != null) unlock(badge);
			badge = Badge.GOLD_COLLECTED_3;
			local.add( badge );
		}
		if (!local.contains( Badge.GOLD_COLLECTED_4 ) && Statistics.goldCollected >= 7500) {
			if (badge != null) unlock(badge);
			badge = Badge.GOLD_COLLECTED_4;
			local.add( badge );
		}
		if (!local.contains( Badge.GOLD_COLLECTED_5 ) && Statistics.goldCollected >= 15_000) {
			if (badge != null) unlock(badge);
			badge = Badge.GOLD_COLLECTED_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	public static void validateLevelReached() {
		Badge badge = null;
		
		if (!local.contains( Badge.LEVEL_REACHED_1 ) && Dungeon.hero.lvl >= 6) {
			badge = Badge.LEVEL_REACHED_1;
			local.add( badge );
		}
		if (!local.contains( Badge.LEVEL_REACHED_2 ) && Dungeon.hero.lvl >= 12) {
			if (badge != null) unlock(badge);
			badge = Badge.LEVEL_REACHED_2;
			local.add( badge );
		}
		if (!local.contains( Badge.LEVEL_REACHED_3 ) && Dungeon.hero.lvl >= 18) {
			if (badge != null) unlock(badge);
			badge = Badge.LEVEL_REACHED_3;
			local.add( badge );
		}
		if (!local.contains( Badge.LEVEL_REACHED_4 ) && Dungeon.hero.lvl >= 24) {
			if (badge != null) unlock(badge);
			badge = Badge.LEVEL_REACHED_4;
			local.add( badge );
		}
		if (!local.contains( Badge.LEVEL_REACHED_5 ) && Dungeon.hero.lvl >= 30) {
			if (badge != null) unlock(badge);
			badge = Badge.LEVEL_REACHED_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	public static void validateStrengthAttained() {
		Badge badge = null;
		
		if (!local.contains( Badge.STRENGTH_ATTAINED_1 ) && Dungeon.hero.STR >= 12) {
			badge = Badge.STRENGTH_ATTAINED_1;
			local.add( badge );
		}
		if (!local.contains( Badge.STRENGTH_ATTAINED_2 ) && Dungeon.hero.STR >= 14) {
			if (badge != null) unlock(badge);
			badge = Badge.STRENGTH_ATTAINED_2;
			local.add( badge );
		}
		if (!local.contains( Badge.STRENGTH_ATTAINED_3 ) && Dungeon.hero.STR >= 16) {
			if (badge != null) unlock(badge);
			badge = Badge.STRENGTH_ATTAINED_3;
			local.add( badge );
		}
		if (!local.contains( Badge.STRENGTH_ATTAINED_4 ) && Dungeon.hero.STR >= 18) {
			if (badge != null) unlock(badge);
			badge = Badge.STRENGTH_ATTAINED_4;
			local.add( badge );
		}
		if (!local.contains( Badge.STRENGTH_ATTAINED_5 ) && Dungeon.hero.STR >= 20) {
			if (badge != null) unlock(badge);
			badge = Badge.STRENGTH_ATTAINED_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	public static void validateFoodEaten() {
		Badge badge = null;
		
		if (!local.contains( Badge.FOOD_EATEN_1 ) && Statistics.foodEaten >= 10) {
			badge = Badge.FOOD_EATEN_1;
			local.add( badge );
		}
		if (!local.contains( Badge.FOOD_EATEN_2 ) && Statistics.foodEaten >= 20) {
			if (badge != null) unlock(badge);
			badge = Badge.FOOD_EATEN_2;
			local.add( badge );
		}
		if (!local.contains( Badge.FOOD_EATEN_3 ) && Statistics.foodEaten >= 30) {
			if (badge != null) unlock(badge);
			badge = Badge.FOOD_EATEN_3;
			local.add( badge );
		}
		if (!local.contains( Badge.FOOD_EATEN_4 ) && Statistics.foodEaten >= 40) {
			if (badge != null) unlock(badge);
			badge = Badge.FOOD_EATEN_4;
			local.add( badge );
		}
		if (!local.contains( Badge.FOOD_EATEN_5 ) && Statistics.foodEaten >= 50) {
			if (badge != null) unlock(badge);
			badge = Badge.FOOD_EATEN_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	public static void validateItemsCrafted() {
		validateAlchemistUnlock(); //elemental
		//Reforged PD unlocks the Artificer by crafting anything
		validateArtificerUnlock();

		Badge badge = null;
		
		if (!local.contains( Badge.ITEMS_CRAFTED_1 ) && Statistics.itemsCrafted >= 3) {
			badge = Badge.ITEMS_CRAFTED_1;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEMS_CRAFTED_2 ) && Statistics.itemsCrafted >= 8) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEMS_CRAFTED_2;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEMS_CRAFTED_3 ) && Statistics.itemsCrafted >= 15) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEMS_CRAFTED_3;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEMS_CRAFTED_4 ) && Statistics.itemsCrafted >= 24) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEMS_CRAFTED_4;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEMS_CRAFTED_5 ) && Statistics.itemsCrafted >= 35) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEMS_CRAFTED_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}

	public static void validateHazardAssists() {
		if (!local.contains( Badge.ENEMY_HAZARDS ) && Statistics.hazardAssistedKills >= 10) {
			local.add( Badge.ENEMY_HAZARDS );
			displayBadge( Badge.ENEMY_HAZARDS );
		}
	}
	
	public static void validatePiranhasKilled() {
		Badge badge = null;
		
		if (!local.contains( Badge.PIRANHAS ) && Statistics.piranhasKilled >= 6) {
			badge = Badge.PIRANHAS;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	//summoning, Summoning PD's badges for its two rare bosses
	public static void validateNightmare(){
		if (!local.contains( Badge.NIGHTMARE_SLAIN )) {
			local.add( Badge.NIGHTMARE_SLAIN );
			displayBadge( Badge.NIGHTMARE_SLAIN );
		}
	}
	public static void validateSpirit(){
		if (!local.contains( Badge.SPIRIT_SLAIN )) {
			local.add( Badge.SPIRIT_SLAIN );
			displayBadge( Badge.SPIRIT_SLAIN );
		}
	}

	public static void validateItemLevelAquired( Item item ) {
		
		// This method should be called:
		// 1) When an item is obtained (Item.collect)
		// 2) When an item is upgraded (ScrollOfUpgrade, ScrollOfWeaponUpgrade, ShortSword, WandOfMagicMissile)
		// 3) When an item is identified

		// Note that artifacts should never trigger this badge as they are alternatively upgraded
		if (!item.levelKnown || item instanceof Artifact) {
			return;
		}

		if (item instanceof MeleeWeapon){
			validateDuelistUnlock();
		}
		
		Badge badge = null;
		if (!local.contains( Badge.ITEM_LEVEL_1 ) && item.level() >= 3) {
			badge = Badge.ITEM_LEVEL_1;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEM_LEVEL_2 ) && item.level() >= 6) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEM_LEVEL_2;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEM_LEVEL_3 ) && item.level() >= 9) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEM_LEVEL_3;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEM_LEVEL_4 ) && item.level() >= 12) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEM_LEVEL_4;
			local.add( badge );
		}
		if (!local.contains( Badge.ITEM_LEVEL_5 ) && item.level() >= 15) {
			if (badge != null) unlock(badge);
			badge = Badge.ITEM_LEVEL_5;
			local.add( badge );
		}
		
		displayBadge( badge );
	}
	
	public static void validateAllBagsBought( Item bag ) {
		
		Badge badge = null;
		if (bag instanceof VelvetPouch) {
			badge = Badge.BAG_BOUGHT_VELVET_POUCH;
		} else if (bag instanceof ScrollHolder) {
			badge = Badge.BAG_BOUGHT_SCROLL_HOLDER;
		} else if (bag instanceof PotionBandolier) {
			badge = Badge.BAG_BOUGHT_POTION_BANDOLIER;
		} else if (bag instanceof MagicalHolster) {
			badge = Badge.BAG_BOUGHT_MAGICAL_HOLSTER;
		}
		
		if (badge != null) {
			
			local.add( badge );
			
			if (!local.contains( Badge.ALL_BAGS_BOUGHT ) &&
				local.contains( Badge.BAG_BOUGHT_VELVET_POUCH ) &&
				local.contains( Badge.BAG_BOUGHT_SCROLL_HOLDER ) &&
				local.contains( Badge.BAG_BOUGHT_POTION_BANDOLIER ) &&
				local.contains( Badge.BAG_BOUGHT_MAGICAL_HOLSTER )) {
						
					badge = Badge.ALL_BAGS_BOUGHT;
					local.add( badge );
					displayBadge( badge );
			}
		}
	}

	//several badges all tie into catalog completion
	public static void validateCatalogBadges(){

		int totalSeen = 0;
		int totalThings = 0;

		for (Catalog cat : Catalog.values()){
			totalSeen += cat.totalSeen();
			totalThings += cat.totalItems();
		}

		for (Bestiary cat : Bestiary.values()){
			totalSeen += cat.totalSeen();
			totalThings += cat.totalEntities();
		}

		for (Document doc : Document.values()){
			if (!doc.isLoreDoc()) {
				for (String page : doc.pageNames()){
					if (doc.isPageFound(page)) totalSeen++;
					totalThings++;
				}
			}
		}

		//overall unlock badges
		Badge badge = null;
		if (totalSeen >= 40) {
			badge = Badge.RESEARCHER_1;
		}
		if (totalSeen >= 80) {
			unlock(badge);
			badge = Badge.RESEARCHER_2;
		}
		if (totalSeen >= 160) {
			unlock(badge);
			badge = Badge.RESEARCHER_3;
		}
		if (totalSeen >= 320) {
			unlock(badge);
			badge = Badge.RESEARCHER_4;
		}
		if (totalSeen == totalThings) {
			unlock(badge);
			badge = Badge.RESEARCHER_5;
		}
		displayBadge( badge );

		//specific task badges

		boolean qualified = true;
		for (Catalog cat : Catalog.equipmentCatalogs) {
			if (cat != Catalog.ENCHANTMENTS && cat != Catalog.GLYPHS) {
				if (cat.totalSeen() == 0) {
					qualified = false;
					break;
				}
			}
		}
		if (qualified) {
			displayBadge(Badge.CATALOG_ONE_EQUIPMENT);
		}

		//doesn't actually use catalogs, but triggers at the same time effectively
		if (!local.contains(Badge.CATALOG_POTIONS_SCROLLS)
				&& Potion.allKnown() && Scroll.allKnown()
				&& Dungeon.hero != null && Dungeon.hero.isAlive()){
			local.add(Badge.CATALOG_POTIONS_SCROLLS);
			displayBadge(Badge.CATALOG_POTIONS_SCROLLS);
		}

		if (Bestiary.RARE.totalSeen() >= 10){
			displayBadge(Badge.ALL_RARE_ENEMIES);
		}

		if (Document.HALLS_KING.isPageRead(Document.KING_ATTRITION)){
			displayBadge(Badge.RODNEY);
		}

	}
	
	public static void validateDeathFromFire() {
		Badge badge = Badge.DEATH_FROM_FIRE;
		local.add( badge );
		displayBadge( badge );
		
		validateDeathFromAll();
	}
	
	public static void validateDeathFromPoison() {
		Badge badge = Badge.DEATH_FROM_POISON;
		local.add( badge );
		displayBadge( badge );
		
		validateDeathFromAll();
	}
	
	public static void validateDeathFromGas() {
		Badge badge = Badge.DEATH_FROM_GAS;
		local.add( badge );
		displayBadge( badge );
		
		validateDeathFromAll();
	}
	
	public static void validateDeathFromHunger() {
		Badge badge = Badge.DEATH_FROM_HUNGER;
		local.add( badge );
		displayBadge( badge );
		
		validateDeathFromAll();
	}

	public static void validateDeathFromFalling() {
		Badge badge = Badge.DEATH_FROM_FALLING;
		local.add( badge );
		displayBadge( badge );

		validateDeathFromAll();
	}

	public static void validateDeathFromEnemyMagic() {
		Badge badge = Badge.DEATH_FROM_ENEMY_MAGIC;
		local.add( badge );
		displayBadge( badge );

		validateDeathFromAll();
	}
	
	public static void validateDeathFromFriendlyMagic() {
		Badge badge = Badge.DEATH_FROM_FRIENDLY_MAGIC;
		local.add( badge );
		displayBadge( badge );

		validateDeathFromAll();
	}

	public static void validateDeathFromSacrifice() {
		Badge badge = Badge.DEATH_FROM_SACRIFICE;
		local.add( badge );
		displayBadge( badge );

		validateDeathFromAll();
	}

	public static void validateDeathFromGrimOrDisintTrap() {
		Badge badge = Badge.DEATH_FROM_GRIM_TRAP;
		local.add( badge );
		displayBadge( badge );

		validateDeathFromAll();
	}
	
	private static void validateDeathFromAll() {
		if (isUnlocked( Badge.DEATH_FROM_FIRE ) &&
				isUnlocked( Badge.DEATH_FROM_POISON ) &&
				isUnlocked( Badge.DEATH_FROM_GAS ) &&
				isUnlocked( Badge.DEATH_FROM_HUNGER) &&
				isUnlocked( Badge.DEATH_FROM_FALLING) &&
				isUnlocked( Badge.DEATH_FROM_ENEMY_MAGIC) &&
				isUnlocked( Badge.DEATH_FROM_FRIENDLY_MAGIC) &&
				isUnlocked( Badge.DEATH_FROM_SACRIFICE) &&
				isUnlocked( Badge.DEATH_FROM_GRIM_TRAP)) {

			Badge badge = Badge.DEATH_FROM_ALL;
			if (!isUnlocked( badge )) {
				displayBadge( badge );
			}
		}
	}

	private static LinkedHashMap<HeroClass, Badge> firstBossClassBadges = new LinkedHashMap<>();
	static {
		firstBossClassBadges.put(HeroClass.WARRIOR, Badge.BOSS_SLAIN_1_WARRIOR);
		firstBossClassBadges.put(HeroClass.MAGE, Badge.BOSS_SLAIN_1_MAGE);
		firstBossClassBadges.put(HeroClass.ROGUE, Badge.BOSS_SLAIN_1_ROGUE);
		firstBossClassBadges.put(HeroClass.HUNTRESS, Badge.BOSS_SLAIN_1_HUNTRESS);
		firstBossClassBadges.put(HeroClass.DUELIST, Badge.BOSS_SLAIN_1_DUELIST);
		firstBossClassBadges.put(HeroClass.CLERIC, Badge.BOSS_SLAIN_1_CLERIC);
		firstBossClassBadges.put(HeroClass.ZEALOT, Badge.BOSS_SLAIN_1_ZEALOT);
		firstBossClassBadges.put(HeroClass.ARTIFICER, Badge.BOSS_SLAIN_1_ARTIFICER);
		firstBossClassBadges.put(HeroClass.SUMMONER, Badge.BOSS_SLAIN_1_SUMMONER);
		firstBossClassBadges.put(HeroClass.ALCHEMIST, Badge.BOSS_SLAIN_1_ALCHEMIST);
		firstBossClassBadges.put(HeroClass.FRIAR, Badge.BOSS_SLAIN_1_FRIAR);
		firstBossClassBadges.put(HeroClass.SLIMEGIRL, Badge.BOSS_SLAIN_1_SLIMEGIRL);
		firstBossClassBadges.put(HeroClass.NINJA, Badge.BOSS_SLAIN_1_NINJA);
		firstBossClassBadges.put(HeroClass.DM400, Badge.BOSS_SLAIN_1_DM400);
		firstBossClassBadges.put(HeroClass.PRINCESS, Badge.BOSS_SLAIN_1_PRINCESS);
		//summoning
		firstBossClassBadges.put(HeroClass.CONJURER, Badge.BOSS_SLAIN_1_CONJURER);
		firstBossClassBadges.put(HeroClass.FREEMAN, Badge.BOSS_SLAIN_1_FREEMAN);
		firstBossClassBadges.put(HeroClass.NECROHERO, Badge.BOSS_SLAIN_1_NECROHERO);
		firstBossClassBadges.put(HeroClass.TANK, Badge.BOSS_SLAIN_1_TANK);
		firstBossClassBadges.put(HeroClass.TOWERPRIEST, Badge.BOSS_SLAIN_1_TOWERPRIEST);
		firstBossClassBadges.put(HeroClass.RAT_KING, Badge.BOSS_SLAIN_1_RAT_KING); //deranged
		firstBossClassBadges.put(HeroClass.EXPLORER, Badge.BOSS_SLAIN_1_EXPLORER); //xun
		firstBossClassBadges.put(HeroClass.WRAITH, Badge.BOSS_SLAIN_1_WRAITH);
		firstBossClassBadges.put(HeroClass.ENGINEER, Badge.BOSS_SLAIN_1_ENGINEER);
		firstBossClassBadges.put(HeroClass.ELF, Badge.BOSS_SLAIN_1_ELF); //reremixed
		firstBossClassBadges.put(HeroClass.NECROMANCER, Badge.BOSS_SLAIN_1_NECROMANCER);
		firstBossClassBadges.put(HeroClass.GNOLL, Badge.BOSS_SLAIN_1_GNOLL);
		firstBossClassBadges.put(HeroClass.HACKER, Badge.BOSS_SLAIN_1_HACKER); //ringed
		firstBossClassBadges.put(HeroClass.HERETIC, Badge.BOSS_SLAIN_1_HERETIC); //scorched
		firstBossClassBadges.put(HeroClass.TROLL, Badge.BOSS_SLAIN_1_TROLL); //scorched
		firstBossClassBadges.put(HeroClass.SC_ALCHEMIST, Badge.BOSS_SLAIN_1_SC_ALCHEMIST); //scorched
		firstBossClassBadges.put(HeroClass.SC_ELEMENTALIST, Badge.BOSS_SLAIN_1_SC_ELEMENTALIST); //scorched
		firstBossClassBadges.put(HeroClass.FLANDRE, Badge.BOSS_SLAIN_1_FLANDRE); //satori
		firstBossClassBadges.put(HeroClass.SR_CLERIC, Badge.BOSS_SLAIN_1_SR_CLERIC); //serenity
		firstBossClassBadges.put(HeroClass.TM_ARCHER, Badge.BOSS_SLAIN_1_TM_ARCHER); //torment
		firstBossClassBadges.put(HeroClass.PUSHER, Badge.BOSS_SLAIN_1_PUSHER); //pushpull
		firstBossClassBadges.put(HeroClass.ADD_DM, Badge.BOSS_SLAIN_1_ADD_DM); //added
		firstBossClassBadges.put(HeroClass.LU_WARRIOR, Badge.BOSS_SLAIN_1_LU_WARRIOR); //lustrous
		firstBossClassBadges.put(HeroClass.LU_MAGE, Badge.BOSS_SLAIN_1_LU_MAGE); //lustrous
		firstBossClassBadges.put(HeroClass.LU_ROGUE, Badge.BOSS_SLAIN_1_LU_ROGUE); //lustrous
		firstBossClassBadges.put(HeroClass.LU_HUNTRESS, Badge.BOSS_SLAIN_1_LU_HUNTRESS); //lustrous
		firstBossClassBadges.put(HeroClass.ECH_ADVENTURER, Badge.BOSS_SLAIN_1_ECH_ADVENTURER); //ech
		firstBossClassBadges.put(HeroClass.VIKING, Badge.BOSS_SLAIN_1_VIKING);
		firstBossClassBadges.put(HeroClass.DRAGONKNIGHT, Badge.BOSS_SLAIN_1_DRAGONKNIGHT);
		//rearranged
		firstBossClassBadges.put(HeroClass.GUNNER, Badge.BOSS_SLAIN_1_GUNNER);
		firstBossClassBadges.put(HeroClass.SAMURAI, Badge.BOSS_SLAIN_1_SAMURAI);
		firstBossClassBadges.put(HeroClass.ADVENTURER, Badge.BOSS_SLAIN_1_ADVENTURER);
		firstBossClassBadges.put(HeroClass.KNIGHT, Badge.BOSS_SLAIN_1_KNIGHT);
		firstBossClassBadges.put(HeroClass.MEDIC, Badge.BOSS_SLAIN_1_MEDIC);
		firstBossClassBadges.put(HeroClass.ARCHER, Badge.BOSS_SLAIN_1_ARCHER);
	}

	private static LinkedHashMap<HeroClass, Badge> victoryClassBadges = new LinkedHashMap<>();
	static {
		victoryClassBadges.put(HeroClass.WARRIOR, Badge.VICTORY_WARRIOR);
		victoryClassBadges.put(HeroClass.MAGE, Badge.VICTORY_MAGE);
		victoryClassBadges.put(HeroClass.ROGUE, Badge.VICTORY_ROGUE);
		victoryClassBadges.put(HeroClass.HUNTRESS, Badge.VICTORY_HUNTRESS);
		victoryClassBadges.put(HeroClass.DUELIST, Badge.VICTORY_DUELIST);
		victoryClassBadges.put(HeroClass.CLERIC, Badge.VICTORY_CLERIC);
		victoryClassBadges.put(HeroClass.ZEALOT, Badge.VICTORY_ZEALOT);
		victoryClassBadges.put(HeroClass.ARTIFICER, Badge.VICTORY_ARTIFICER);
		victoryClassBadges.put(HeroClass.SUMMONER, Badge.VICTORY_SUMMONER);
		victoryClassBadges.put(HeroClass.ALCHEMIST, Badge.VICTORY_ALCHEMIST);
		victoryClassBadges.put(HeroClass.FRIAR, Badge.VICTORY_FRIAR);
		victoryClassBadges.put(HeroClass.SLIMEGIRL, Badge.VICTORY_SLIMEGIRL);
		victoryClassBadges.put(HeroClass.NINJA, Badge.VICTORY_NINJA);
		victoryClassBadges.put(HeroClass.DM400, Badge.VICTORY_DM400);
		victoryClassBadges.put(HeroClass.PRINCESS, Badge.VICTORY_PRINCESS);
		//summoning
		victoryClassBadges.put(HeroClass.CONJURER, Badge.VICTORY_CONJURER);
		victoryClassBadges.put(HeroClass.FREEMAN, Badge.VICTORY_FREEMAN);
		victoryClassBadges.put(HeroClass.NECROHERO, Badge.VICTORY_NECROHERO);
		victoryClassBadges.put(HeroClass.TANK, Badge.VICTORY_TANK);
		victoryClassBadges.put(HeroClass.TOWERPRIEST, Badge.VICTORY_TOWERPRIEST);
		victoryClassBadges.put(HeroClass.RAT_KING, Badge.VICTORY_RAT_KING); //deranged
		victoryClassBadges.put(HeroClass.EXPLORER, Badge.VICTORY_EXPLORER); //xun
		victoryClassBadges.put(HeroClass.WRAITH, Badge.VICTORY_WRAITH);
		victoryClassBadges.put(HeroClass.ENGINEER, Badge.VICTORY_ENGINEER);
		victoryClassBadges.put(HeroClass.ELF, Badge.VICTORY_ELF); //reremixed
		victoryClassBadges.put(HeroClass.NECROMANCER, Badge.VICTORY_NECROMANCER);
		victoryClassBadges.put(HeroClass.GNOLL, Badge.VICTORY_GNOLL);
		victoryClassBadges.put(HeroClass.HACKER, Badge.VICTORY_HACKER); //ringed
		victoryClassBadges.put(HeroClass.HERETIC, Badge.VICTORY_HERETIC); //scorched
		victoryClassBadges.put(HeroClass.TROLL, Badge.VICTORY_TROLL); //scorched
		victoryClassBadges.put(HeroClass.SC_ALCHEMIST, Badge.VICTORY_SC_ALCHEMIST); //scorched
		victoryClassBadges.put(HeroClass.SC_ELEMENTALIST, Badge.VICTORY_SC_ELEMENTALIST); //scorched
		victoryClassBadges.put(HeroClass.FLANDRE, Badge.VICTORY_FLANDRE); //satori
		victoryClassBadges.put(HeroClass.SR_CLERIC, Badge.VICTORY_SR_CLERIC); //serenity
		victoryClassBadges.put(HeroClass.TM_ARCHER, Badge.VICTORY_TM_ARCHER); //torment
		victoryClassBadges.put(HeroClass.PUSHER, Badge.VICTORY_PUSHER); //pushpull
		victoryClassBadges.put(HeroClass.ADD_DM, Badge.VICTORY_ADD_DM); //added
		victoryClassBadges.put(HeroClass.LU_WARRIOR, Badge.VICTORY_LU_WARRIOR); //lustrous
		victoryClassBadges.put(HeroClass.LU_MAGE, Badge.VICTORY_LU_MAGE); //lustrous
		victoryClassBadges.put(HeroClass.LU_ROGUE, Badge.VICTORY_LU_ROGUE); //lustrous
		victoryClassBadges.put(HeroClass.LU_HUNTRESS, Badge.VICTORY_LU_HUNTRESS); //lustrous
		victoryClassBadges.put(HeroClass.ECH_ADVENTURER, Badge.VICTORY_ECH_ADVENTURER); //ech
		victoryClassBadges.put(HeroClass.VIKING, Badge.VICTORY_VIKING);
		victoryClassBadges.put(HeroClass.DRAGONKNIGHT, Badge.VICTORY_DRAGONKNIGHT);
		//rearranged
		victoryClassBadges.put(HeroClass.GUNNER, Badge.VICTORY_GUNNER);
		victoryClassBadges.put(HeroClass.SAMURAI, Badge.VICTORY_SAMURAI);
		victoryClassBadges.put(HeroClass.ADVENTURER, Badge.VICTORY_ADVENTURER);
		victoryClassBadges.put(HeroClass.KNIGHT, Badge.VICTORY_KNIGHT);
		victoryClassBadges.put(HeroClass.MEDIC, Badge.VICTORY_MEDIC);
		victoryClassBadges.put(HeroClass.ARCHER, Badge.VICTORY_ARCHER);
	}

	private static LinkedHashMap<HeroSubClass, Badge> thirdBossSubclassBadges = new LinkedHashMap<>();
	static {
		thirdBossSubclassBadges.put(HeroSubClass.BERSERKER, Badge.BOSS_SLAIN_3_BERSERKER);
		thirdBossSubclassBadges.put(HeroSubClass.GLADIATOR, Badge.BOSS_SLAIN_3_GLADIATOR);
		thirdBossSubclassBadges.put(HeroSubClass.BATTLEMAGE, Badge.BOSS_SLAIN_3_BATTLEMAGE);
		thirdBossSubclassBadges.put(HeroSubClass.WARLOCK, Badge.BOSS_SLAIN_3_WARLOCK);
		thirdBossSubclassBadges.put(HeroSubClass.ASSASSIN, Badge.BOSS_SLAIN_3_ASSASSIN);
		thirdBossSubclassBadges.put(HeroSubClass.FREERUNNER, Badge.BOSS_SLAIN_3_FREERUNNER);
		thirdBossSubclassBadges.put(HeroSubClass.SNIPER, Badge.BOSS_SLAIN_3_SNIPER);
		thirdBossSubclassBadges.put(HeroSubClass.WARDEN, Badge.BOSS_SLAIN_3_WARDEN);
		thirdBossSubclassBadges.put(HeroSubClass.CHAMPION, Badge.BOSS_SLAIN_3_CHAMPION);
		thirdBossSubclassBadges.put(HeroSubClass.MONK, Badge.BOSS_SLAIN_3_MONK);
		thirdBossSubclassBadges.put(HeroSubClass.PRIEST, Badge.BOSS_SLAIN_3_PRIEST);
		thirdBossSubclassBadges.put(HeroSubClass.PALADIN, Badge.BOSS_SLAIN_3_PALADIN);
		thirdBossSubclassBadges.put(HeroSubClass.CONJURER, Badge.BOSS_SLAIN_3_CONJURER);
		thirdBossSubclassBadges.put(HeroSubClass.DEVOTEE, Badge.BOSS_SLAIN_3_DEVOTEE);
		BlueArchiveBadges.register(firstBossClassBadges, victoryClassBadges, thirdBossSubclassBadges); //bluearchive and rebluearchive
	}
	
	public static void validateBossSlain() {
		validateDragonKnightUnlock();
		Badge badge = null;
		switch (Dungeon.depth) {
		case 5:
			badge = Badge.BOSS_SLAIN_1;
			break;
		case 10:
			badge = Badge.BOSS_SLAIN_2;
			break;
		case 15:
			badge = Badge.BOSS_SLAIN_3;
			break;
		case 20:
			badge = Badge.BOSS_SLAIN_4;
			break;
		}
		
		if (badge != null) {
			local.add( badge );
			displayBadge( badge );
			
			if (badge == Badge.BOSS_SLAIN_1) {
				badge = firstBossClassBadges.get(Dungeon.hero.heroClass);
				if (badge == null) return;
				local.add( badge );
				unlock(badge);

				boolean allUnlocked = true;
				for (Badge b : firstBossClassBadges.values()){
					if (!isUnlocked(b)){
						allUnlocked = false;
						break;
					}
				}
				if (allUnlocked) {
					
					badge = Badge.BOSS_SLAIN_1_ALL_CLASSES;
					if (!isUnlocked( badge )) {
						displayBadge( badge );
					}
				}
			} else if (badge == Badge.BOSS_SLAIN_3) {

				badge = thirdBossSubclassBadges.get(Dungeon.hero.subClass);
				if (badge == null) return;
				local.add( badge );
				unlock(badge);

				boolean allUnlocked = true;
				for (Badge b : thirdBossSubclassBadges.values()){
					if (!isUnlocked(b)){
						allUnlocked = false;
						break;
					}
				}
				if (allUnlocked) {
					badge = Badge.BOSS_SLAIN_3_ALL_SUBCLASSES;
					if (!isUnlocked( badge )) {
						displayBadge( badge );
					}
				}
			}

			if (Statistics.qualifiedForBossRemainsBadge && Dungeon.hero.belongings.getItem(RemainsItem.class) != null){
				badge = Badge.BOSS_SLAIN_REMAINS;
				local.add( badge );
				displayBadge( badge );
			}

		}
	}

	public static void validateBossChallengeCompleted(){
		Badge badge = null;
		switch (Dungeon.depth) {
			case 5:
				badge = Badge.BOSS_CHALLENGE_1;
				break;
			case 10:
				badge = Badge.BOSS_CHALLENGE_2;
				break;
			case 15:
				badge = Badge.BOSS_CHALLENGE_3;
				break;
			case 20:
				badge = Badge.BOSS_CHALLENGE_4;
				break;
			case 25:
				badge = Badge.BOSS_CHALLENGE_5;
				break;
		}

		if (badge != null) {
			local.add(badge);
			displayBadge(badge);
		}
	}
	
	public static void validateMastery() {
		
		Badge badge = null;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHeroes.isBA(Dungeon.hero.heroClass)) badge = Dungeon.hero.heroClass.masteryBadge(); //bluearchive
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.isStudent(Dungeon.hero.heroClass)) badge = Dungeon.hero.heroClass.masteryBadge(); //rebluearchive
		switch (Dungeon.hero.heroClass) {
			case WARRIOR:
				badge = Badge.MASTERY_WARRIOR;
				break;
			case MAGE:
				badge = Badge.MASTERY_MAGE;
				break;
			case ROGUE:
				badge = Badge.MASTERY_ROGUE;
				break;
			case HUNTRESS:
				badge = Badge.MASTERY_HUNTRESS;
				break;
			case DUELIST:
				badge = Badge.MASTERY_DUELIST;
				break;
			case CLERIC:
				badge = Badge.MASTERY_CLERIC;
				break;
			case ZEALOT:
				badge = Badge.MASTERY_ZEALOT;
				break;
			case ARTIFICER:
				badge = Badge.MASTERY_ARTIFICER;
				break;
			case SUMMONER:
				badge = Badge.MASTERY_SUMMONER;
				break;
			case ALCHEMIST:
				badge = Badge.MASTERY_ALCHEMIST;
				break;
			case FRIAR:
				badge = Badge.MASTERY_FRIAR;
				break;
			case SLIMEGIRL:
				badge = Badge.MASTERY_SLIMEGIRL;
				break;
			case NINJA:
				badge = Badge.MASTERY_NINJA;
				break;
			case DM400:
				badge = Badge.MASTERY_DM400;
				break;
			case PRINCESS:
				badge = Badge.MASTERY_PRINCESS;
				break;
			//rearranged
			case GUNNER:
				badge = Badge.MASTERY_GUNNER;
				break;
			case SAMURAI:
				badge = Badge.MASTERY_SAMURAI;
				break;
			case ADVENTURER:
				badge = Badge.MASTERY_ADVENTURER;
				break;
			case KNIGHT:
				badge = Badge.MASTERY_KNIGHT;
				break;
			case MEDIC:
				badge = Badge.MASTERY_MEDIC;
				break;
			case ARCHER:
				badge = Badge.MASTERY_ARCHER;
				break;
			//summoning
			case CONJURER:
				badge = Badge.MASTERY_CONJURER;
				break;
			case FREEMAN:
				badge = Badge.MASTERY_FREEMAN;
				break;
			case NECROHERO:
				badge = Badge.MASTERY_NECROHERO;
				break;
			case TANK:
				badge = Badge.MASTERY_TANK;
				break;
			case APPRENTICE: //clairvoyant
				badge = Badge.MASTERY_APPRENTICE;
				break;
			case ELF: case NECROMANCER: case GNOLL: //reremixed
				badge = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RemixedHeroes.masteryBadge( Dungeon.hero.heroClass );
				break;
			case HACKER: //ringed
				badge = Badge.MASTERY_HACKER;
				break;
			case HERETIC: //scorched
				badge = Badge.MASTERY_HERETIC;
				break;
			case TROLL: //scorched
				badge = Badge.MASTERY_TROLL;
				break;
			case SC_ALCHEMIST: //scorched
				badge = Badge.MASTERY_SC_ALCHEMIST;
				break;
			case SC_ELEMENTALIST: //scorched
				badge = Badge.MASTERY_SC_ELEMENTALIST;
				break;
			case FLANDRE: //satori
				badge = Badge.MASTERY_FLANDRE;
				break;
			case SR_CLERIC: //serenity
				badge = Badge.MASTERY_SR_CLERIC;
				break;
			case TM_ARCHER: //torment
				badge = Badge.MASTERY_TM_ARCHER;
				break;
			case ADD_DM: //added
				badge = Badge.MASTERY_ADD_DM;
				break;
			case LU_WARRIOR: //lustrous
				badge = Badge.MASTERY_LU_WARRIOR;
				break;
			case LU_MAGE: //lustrous
				badge = Badge.MASTERY_LU_MAGE;
				break;
			case LU_ROGUE: //lustrous
				badge = Badge.MASTERY_LU_ROGUE;
				break;
			case LU_HUNTRESS: //lustrous
				badge = Badge.MASTERY_LU_HUNTRESS;
				break;
			case PUSHER: //pushpull
				badge = Badge.MASTERY_PUSHER;
				break;
			case ECH_ADVENTURER: //ech
				badge = Badge.MASTERY_ECH_ADVENTURER;
				break;
			case TOWERPRIEST:
				badge = Badge.MASTERY_TOWERPRIEST;
				break;
			case RAT_KING: //deranged
				badge = Badge.MASTERY_RAT_KING;
			//xun
			case EXPLORER:
				badge = Badge.MASTERY_EXPLORER;
				break;
			case WRAITH:
				badge = Badge.MASTERY_WRAITH;
				break;
			case ENGINEER:
				badge = Badge.MASTERY_ENGINEER;
				break;
			case VIKING:
				badge = Badge.MASTERY_VIKING;
				break;
			case DRAGONKNIGHT:
				badge = Badge.MASTERY_DRAGONKNIGHT;
				break;
		}
		
		unlock(badge);
	}

	public static void validateRatmogrify(){
		unlock(Badge.FOUND_RATMOGRIFY);
	}
	
	public static void validateMageUnlock(){
		if (Statistics.upgradesUsed >= 1 && !isUnlocked(Badge.UNLOCK_MAGE)){
			displayBadge( Badge.UNLOCK_MAGE );
		}
	}
	
	public static void validateRogueUnlock(){
		if (Statistics.sneakAttacks >= 10 && !isUnlocked(Badge.UNLOCK_ROGUE)){
			displayBadge( Badge.UNLOCK_ROGUE );
		}
	}
	
	public static void validateHuntressUnlock(){
		if (Statistics.thrownAttacks >= 10 && !isUnlocked(Badge.UNLOCK_HUNTRESS)){
			displayBadge( Badge.UNLOCK_HUNTRESS );
		}
	}

	public static void validateDuelistUnlock(){
		if (!isUnlocked(Badge.UNLOCK_DUELIST) && Dungeon.hero != null
				&& Dungeon.hero.belongings.weapon instanceof MeleeWeapon
				&& ((MeleeWeapon) Dungeon.hero.belongings.weapon).tier >= 2
				&& ((MeleeWeapon) Dungeon.hero.belongings.weapon).STRReq() <= Dungeon.hero.STR()){

			if (Dungeon.hero.belongings.weapon.isIdentified() &&
					((MeleeWeapon) Dungeon.hero.belongings.weapon).STRReq() <= Dungeon.hero.STR()) {
				displayBadge(Badge.UNLOCK_DUELIST);

			} else if (!Dungeon.hero.belongings.weapon.isIdentified() &&
					((MeleeWeapon) Dungeon.hero.belongings.weapon).STRReq(0) <= Dungeon.hero.STR()){
				displayBadge(Badge.UNLOCK_DUELIST);
			}
		}
	}

	//Onyx's Pixel Dungeon badges. Progress that builds up over many runs is kept in badges.dat beside the badges.
	private static final java.util.HashSet<String> worldsSeen = new java.util.HashSet<>();
	private static final java.util.HashSet<String> bossFloorsBeaten = new java.util.HashSet<>();
	private static final java.util.HashSet<String> modInfoRead = new java.util.HashSet<>();
	private static final java.util.HashSet<String> loverQuests = new java.util.HashSet<>();

	private static void restoreProgress( Bundle bundle ){
		restoreSet( bundle, "onyx_worlds", worldsSeen );
		restoreSet( bundle, "onyx_bosses", bossFloorsBeaten );
		restoreSet( bundle, "onyx_modinfo", modInfoRead );
		restoreSet( bundle, "onyx_lover", loverQuests );
	}

	private static void restoreSet( Bundle bundle, String key, java.util.HashSet<String> set ){
		set.clear();
		if (bundle != null && bundle.contains( key )) java.util.Collections.addAll( set, bundle.getStringArray( key ) );
	}

	private static void storeProgress( Bundle bundle ){
		bundle.put( "onyx_worlds", worldsSeen.toArray( new String[0] ) );
		bundle.put( "onyx_bosses", bossFloorsBeaten.toArray( new String[0] ) );
		bundle.put( "onyx_modinfo", modInfoRead.toArray( new String[0] ) );
		bundle.put( "onyx_lover", loverQuests.toArray( new String[0] ) );
	}

	//progress across runs only counts where badges can be earned
	private static boolean countsProgress(){
		return !Dungeon.sandbox && Dungeon.customSeedText.isEmpty();
	}

	private static void addProgress( java.util.HashSet<String> set, String entry ){
		loadGlobal();
		if (countsProgress() && set.add( entry )) saveNeeded = true;
	}

	private static void validateOnce( Badge badge ){
		if (!local.contains( badge )) {
			local.add( badge );
			displayBadge( badge );
		}
	}

	/** Called on arriving on a floor. World Hopper, Mod Sampler and Every Floor a New World. */
	public static void validateWorldVisited( com.shatteredpixel.shatteredpixeldungeon.levels.Level level ){
		if (level == null || Dungeon.branch != 0) return;
		int world = com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.worldOf( level );
		if (world < 0) return;
		String name = com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.worldClassName( world );
		Statistics.worldsVisited.add( name );
		addProgress( worldsSeen, name );

		if (Statistics.worldsVisited.size() >= 10) validateOnce( Badge.WORLD_HOPPER );

		java.util.HashSet<String> mods = new java.util.HashSet<>();
		boolean everyWorld = true;
		int count = com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.worldCount();
		for (int w = 0; w < count; w++){
			String cls = com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.worldClassName( w );
			if (w > com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.HALLS && Statistics.worldsVisited.contains( cls )) {
				mods.add( com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.modName( w ) );
			}
			if (!worldsSeen.contains( cls )) everyWorld = false;
		}
		if (mods.size() >= 6) validateOnce( Badge.MOD_SAMPLER );
		if (everyWorld) displayBadge( Badge.EVERY_WORLD );
	}

	/** Called whenever a boss falls. Boss Buffet and Complete All Bosses. */
	public static void validateBossFloor(){
		com.shatteredpixel.shatteredpixeldungeon.levels.Level level = Dungeon.level;
		if (level == null || Dungeon.branch != 0 || !Dungeon.bossLevel()) return;
		String mod = level.modWorld >= 0
				? com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.modName( level.modWorld )
				: "Shattered Pixel Dungeon";
		Statistics.bossModsBeaten.add( mod );
		if (Statistics.bossModsBeaten.size() >= 3) validateOnce( Badge.BOSS_BUFFET );

		addProgress( bossFloorsBeaten, level.getClass().getName() );
		if (bossFloorsBeaten.containsAll( com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.runBossFloors() )) {
			displayBadge( Badge.ALL_BOSSES );
		}
	}

	/** Called when a mod's summary window opens. Curious, for reading 10 of them. */
	public static void validateModInfoRead( String mod ){
		addProgress( modInfoRead, mod );
		if (modInfoRead.size() >= 10) displayBadge( Badge.CURIOUS );
	}

	/** Called for each enemy that dies. Sharpshooter, 5 gun kills on one floor. */
	public static void validateGunKill( Object cause ){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero = Dungeon.hero;
		boolean gun = cause instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Gun
				|| (cause == hero && hero != null
					&& hero.belongings.thrownWeapon instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun.Bullet);
		if (!gun) return;
		String floor = Dungeon.branch + "/" + Dungeon.depth;
		if (!floor.equals( Statistics.gunKillsFloor )) {
			Statistics.gunKillsFloor = floor;
			Statistics.gunKills = 0;
		}
		Statistics.gunKills++;
		if (Statistics.gunKills >= 5) validateOnce( Badge.SHARPSHOOTER );
	}

	/** Called when an inscription goes onto a helmet. */
	public static void validateInscribed(){
		validateOnce( Badge.INSCRIBED );
	}

	/** Called when the Ghost's quest is finished. True Love, all three of the lover's quests as the Summoner. */
	public static void validateLoverQuest( int type ){
		if (Dungeon.hero == null || Dungeon.hero.heroClass != HeroClass.SUMMONER) return;
		addProgress( loverQuests, Integer.toString( type ) );
		if (loverQuests.contains( "1" ) && loverQuests.contains( "2" ) && loverQuests.contains( "3" )) {
			displayBadge( Badge.TRUE_LOVE );
		}
	}

	/** Called when the hero steps into a capybara nest. */
	public static void validateCapybaraNest(){
		validateOnce( Badge.CAPYBARA_FRIEND );
	}

	/** Called when a playlist changes. Mixtape, songs from 5 different mods in one playlist. */
	public static void validateMixtape( java.util.Collection<String> mods ){
		if (new java.util.HashSet<>( mods ).size() >= 5) displayBadge( Badge.MIXTAPE );
	}

	//Shittened PD item skins, called whenever a skin is seen for the first time. The mod had this switched off.
	public static void validateSkinsFound() {
		com.shatteredpixel.shatteredpixeldungeon.journal.SkinCatalog[] cats = com.shatteredpixel.shatteredpixeldungeon.journal.SkinCatalog.values();
		boolean allKinds = true;
		for (com.shatteredpixel.shatteredpixeldungeon.journal.SkinCatalog cat : cats) {
			Badge b = cat.badge();
			if (b == null) continue;
			if (cat.allSeen()) {
				if (!isUnlocked(b)) displayBadge(b);
			} else {
				allKinds = false;
			}
		}
		int found = com.shatteredpixel.shatteredpixeldungeon.journal.SkinCatalog.totalFound();
		Badge badge = null;
		if (found >= 25)  badge = Badge.SKINS_1;
		if (found >= 100) { unlock(badge); badge = Badge.SKINS_2; }
		if (found >= 200) { unlock(badge); badge = Badge.SKINS_3; }
		if (found >= 350) { unlock(badge); badge = Badge.SKINS_4; }
		if (allKinds)     { unlock(badge); badge = Badge.ALL_SKINS; }
		if (badge != null && !isUnlocked(badge)) displayBadge(badge);
	}

	//Shittened PD
	public static void validateVictoryWithSaul() {
		Badge badge = Badge.VICTORY_SAUL;
		local.add( badge );
		displayBadge( badge );
		unlock( badge );
	}

	public static void validateBoredom() {
		Badge badge = Badge.BOREDOM;
		local.add( badge );
		displayBadge( badge );
		unlock( badge );
	}

	public static void validateFriend() {
		Badge badge = Badge.FRIEND;
		local.add( badge );
		displayBadge( badge );
		unlock( badge );
	}

	public static void validateTurd() {

		Badge badge = null;

		if (!local.contains( Badge.TURD_1 ) && Statistics.shitsTaken >= 1) {
			badge = Badge.TURD_1;
			local.add( badge );
		}
		if (!local.contains( Badge.TURD_2 ) && Statistics.shitsTaken >= 3) {
			if (badge != null) unlock(badge);
			badge = Badge.TURD_2;
			local.add( badge );
		}
		if (!local.contains( Badge.TURD_3 ) && Statistics.shitsTaken >= 6) {
			if (badge != null) unlock(badge);
			badge = Badge.TURD_3;
			local.add( badge );
		}

		displayBadge(badge);
	}

	//Shittened's own game never called this, here it is checked when the run is won
	public static void validateNotShittened() {
		if (!local.contains( Badge.NOT_SHITTENED ) && !Statistics.audioDisabled
				&& SPDSettings.SFXVol() != 0 && SPDSettings.musicVol() != 0
				&& SPDSettings.music() && SPDSettings.soundFx()) {
			Badge badge = Badge.NOT_SHITTENED;
			local.add( badge );
			displayBadge( badge );
		}
	}

	public static void validateRatatouille() {
		if (!local.contains( Badge.RATATOUILLE )) {
			Badge badge = Badge.RATATOUILLE;
			local.add( badge );
			displayBadge( badge );
		}
	}

	public static void validateRats() {

		Badge badge = null;

		if (!local.contains( Badge.RATS_1 ) && Statistics.ratsSlain >= 5) {
			badge = Badge.RATS_1;
			local.add( badge );
		}
		if (!local.contains( Badge.RATS_2 ) && Statistics.ratsSlain >= 15) {
			if (badge != null) unlock(badge);
			badge = Badge.RATS_2;
			local.add( badge );
		}
		if (!local.contains( Badge.RATS_3 ) && Statistics.ratsSlain >= 25) {
			if (badge != null) unlock(badge);
			badge = Badge.RATS_3;
			local.add( badge );
		}
		if (!local.contains( Badge.RATS_4 ) && Statistics.ratsSlain >= 40) {
			if (badge != null) unlock(badge);
			badge = Badge.RATS_4;
			local.add( badge );
		}

		displayBadge(badge);
	}

	public static void validatePatRat() {
		if (!local.contains( Badge.PAT_RAT )) {
			Badge badge = Badge.PAT_RAT;
			local.add( badge );
			displayBadge( badge );
		}
	}

	public static void validateDeathWithKetchup() {
		if (!local.contains( Badge.KETCHUP )) {
			Badge badge = Badge.KETCHUP;
			local.add( badge );
			displayBadge( badge );
		}
	}

	public static void validateJackpot() {
		Badge badge = Badge.JACKPOT;
		local.add( badge );
		displayBadge( badge );
	}

	//Dragonic PD, kill 50 enemies in one run to unlock the Viking, slay any boss to unlock the Dragon Knight
	public static void validateVikingUnlock(){
		if (Statistics.enemiesSlain >= 50 && !isUnlocked(Badge.UNLOCK_VIKING)){
			displayBadge( Badge.UNLOCK_VIKING );
		}
	}

	public static void validateDragonKnightUnlock(){
		if (!isUnlocked(Badge.UNLOCK_DRAGONKNIGHT)){
			displayBadge( Badge.UNLOCK_DRAGONKNIGHT );
		}
	}

	//Ryuse's PD, read three scrolls of mirror image in one run to unlock the Summoner
	public static void validateSummonerUnlock(){
		if (Statistics.mirrorImageScrollUsed >= 3 && !isUnlocked(Badge.UNLOCK_SUMMONER)){
			displayBadge( Badge.UNLOCK_SUMMONER );
		}
	}

	//Elemental PD, craft four items in alchemy pots to unlock the Alchemist
	public static void validateAlchemistUnlock(){
		if (Statistics.itemsCrafted >= 4 && !isUnlocked(Badge.UNLOCK_ALCHEMIST)){
			displayBadge( Badge.UNLOCK_ALCHEMIST );
		}
	}

	public static void validateArtificerUnlock(){
		if (!isUnlocked(Badge.UNLOCK_ARTIFICER)){
			displayBadge( Badge.UNLOCK_ARTIFICER );
		}
	}

	//Transformation PD, defeat Yog-Dzewa to unlock the Friar
	public static void validateFriarUnlock(){
		if (!isUnlocked(Badge.UNLOCK_FRIAR)){
			displayBadge( Badge.UNLOCK_FRIAR );
		}
	}

	//Transformation PD, defeat Goo to unlock the Slime Girl
	public static void validateSlimeUnlock(){
		if (!isUnlocked(Badge.UNLOCK_SLIMEGIRL)){
			displayBadge( Badge.UNLOCK_SLIMEGIRL );
		}
	}

	//Transformation PD, defeat Tengu to unlock the Ninja
	public static void validateNinjaUnlock(){
		if (!isUnlocked(Badge.UNLOCK_NINJA)){
			displayBadge( Badge.UNLOCK_NINJA );
		}
	}

	//Transformation PD, defeat DM-300 to unlock the DM400
	public static void validateDM400Unlock(){
		if (!isUnlocked(Badge.UNLOCK_DM400)){
			displayBadge( Badge.UNLOCK_DM400 );
		}
	}

	//Transformation PD, tower boss badges are not here
	public static void validateTowerBossSlain(String bossId, HeroClass heroClass){
	}

	public static void validateChainMaceSixTargets(){
	}

	//rearranged, Re-ARranged PD's unlocks. Modify a gun, find a katana, trigger ten plants, find plate armor,
	//brew five pills, find a bow
	public static void validateGunnerUnlock() {
		if (Statistics.gunModified && !isUnlocked(Badge.UNLOCK_GUNNER)) displayBadge(Badge.UNLOCK_GUNNER);
	}
	public static void validateSamuraiUnlock() {
		if (Statistics.katanaObtained && !isUnlocked(Badge.UNLOCK_SAMURAI)) displayBadge(Badge.UNLOCK_SAMURAI);
	}
	public static void validateAdventurerUnlock() {
		if (Statistics.plantTriggered >= 10 && !isUnlocked(Badge.UNLOCK_ADVENTURER)) displayBadge(Badge.UNLOCK_ADVENTURER);
	}
	public static void validateKnightUnlock() {
		if (Statistics.plateObtained && !isUnlocked(Badge.UNLOCK_KNIGHT)) displayBadge(Badge.UNLOCK_KNIGHT);
	}
	public static void validateMedicUnlock() {
		if (Statistics.pillsMade > 4 && !isUnlocked(Badge.UNLOCK_MEDIC)) displayBadge(Badge.UNLOCK_MEDIC);
	}
	public static void validateArcherUnlock() {
		if (Statistics.bowObtained && !isUnlocked(Badge.UNLOCK_ARCHER)) displayBadge(Badge.UNLOCK_ARCHER);
	}
	//Re-ARranged's Hedgehog badge, for pinning ten arrows in one enemy, is not here
	public static void validateHedgehog() {
	}

	//Transformation PD, metamorphose a talent to unlock the Freeman
	//Tower PD unlocked its heroes by story stage. Here they open by reaching floors 8, 13 and 18
	public static void validateTowerHeroUnlocks( int depth ){
		if (depth >= 8 && !isUnlocked(Badge.UNLOCK_NECROHERO)) displayBadge( Badge.UNLOCK_NECROHERO );
		if (depth >= 13 && !isUnlocked(Badge.UNLOCK_TANK)) displayBadge( Badge.UNLOCK_TANK );
		if (depth >= 18 && !isUnlocked(Badge.UNLOCK_TOWERPRIEST)) displayBadge( Badge.UNLOCK_TOWERPRIEST );
	}

	public static void validateFreemanUnlock(){
		if (!isUnlocked(Badge.UNLOCK_FREEMAN)){
			displayBadge( Badge.UNLOCK_FREEMAN );
		}
	}

	//Transformation PD, defeat the Dwarf King to unlock the Princess
	public static void validatePrincessUnlock(){
		if (!isUnlocked(Badge.UNLOCK_PRINCESS)){
			displayBadge( Badge.UNLOCK_PRINCESS );
		}
	}

	public static void validateZealotUnlock(){
		if (!isUnlocked(Badge.UNLOCK_ZEALOT)){
			displayBadge( Badge.UNLOCK_ZEALOT );
		}
	}

	public static void validateClericUnlock(){
		if (!isUnlocked(Badge.UNLOCK_CLERIC)){
			displayBadge( Badge.UNLOCK_CLERIC );
		}
	}
	
	//xun, Xun's PD's heroes unlock by putting out fire or ooze in water (Explorer), dropping to a fifth of health
	//(Wraith) and setting off five traps in one run (Engineer)
	public static void validateXunUnlock( Badge badge ){
		if (!isUnlocked( badge )) displayBadge( badge );
	}

	public static void validateMasteryCombo( int n ) {
		if (!local.contains( Badge.MASTERY_COMBO ) && n == 10) {
			Badge badge = Badge.MASTERY_COMBO;
			local.add( badge );
			displayBadge( badge );
		}
	}
	
	public static void validateVictory() {

		Badge badge = Badge.VICTORY;
		local.add( badge );
		displayBadge( badge );

		//technically player can also not spend talent points if they want for some reason
		if (Statistics.qualifiedForRandomVictoryBadge
				&& Dungeon.hero.subClass != null
				&& Dungeon.hero.armorAbility != null){
			badge = Badge.VICTORY_RANDOM;
			local.add( badge );
			displayBadge( badge );
		}

		validateNotShittened();

		if (GameModes.on( GameModes.HALF ) || GameModes.on( GameModes.EVEN_SHORTER ) || GameModes.on( GameModes.SHORTER )) {
			validateOnce( Badge.SHORT_STORY );
		}

		badge = victoryClassBadges.get(Dungeon.hero.heroClass);
		if (badge == null) return;
		local.add( badge );
		unlock(badge);

		boolean allUnlocked = true;
		for (Badge b : victoryClassBadges.values()){
			if (!isUnlocked(b)){
				allUnlocked = false;
				break;
			}
		}
		if (allUnlocked){
			badge = Badge.VICTORY_ALL_CLASSES;
			displayBadge( badge );
		}
	}

	public static void validateTakingTheMick(Object cause){
		if ((cause == Dungeon.hero || cause instanceof Explosive.ExplosiveCurseBomb)
				&& Dungeon.hero.belongings.attackingWeapon() instanceof Pickaxe
				&& Dungeon.hero.belongings.attackingWeapon().level() >= 20){
			local.add( Badge.TAKING_THE_MICK );
			displayBadge(Badge.TAKING_THE_MICK);
		}
	}

	public static void validateNoKilling() {
		if (!local.contains( Badge.NO_MONSTERS_SLAIN ) && Statistics.completedWithNoKilling) {
			Badge badge = Badge.NO_MONSTERS_SLAIN;
			local.add( badge );
			displayBadge( badge );
			Statistics.completedWithNoKilling = false;
		}
	}
	
	public static void validateGrimWeapon() {
		if (!local.contains( Badge.GRIM_WEAPON )) {
			Badge badge = Badge.GRIM_WEAPON;
			local.add( badge );
			displayBadge( badge );
		}
	}

	public static void validateManyBuffs(){
		if (!local.contains( Badge.MANY_BUFFS )) {
			Badge badge = Badge.MANY_BUFFS;
			local.add( badge );
			displayBadge( badge );
		}
	}
	
	public static void validateGamesPlayed() {
		Badge badge = null;
		if (Rankings.INSTANCE.totalNumber >= 10 || Rankings.INSTANCE.wonNumber >= 1) {
			badge = Badge.GAMES_PLAYED_1;
		}
		if (Rankings.INSTANCE.totalNumber >= 25 || Rankings.INSTANCE.wonNumber >= 3) {
			unlock(badge);
			badge = Badge.GAMES_PLAYED_2;
		}
		if (Rankings.INSTANCE.totalNumber >= 50 || Rankings.INSTANCE.wonNumber >= 5) {
			unlock(badge);
			badge = Badge.GAMES_PLAYED_3;
		}
		if (Rankings.INSTANCE.totalNumber >= 200 || Rankings.INSTANCE.wonNumber >= 10) {
			unlock(badge);
			badge = Badge.GAMES_PLAYED_4;
		}
		if (Rankings.INSTANCE.totalNumber >= 1000 || Rankings.INSTANCE.wonNumber >= 25) {
			unlock(badge);
			badge = Badge.GAMES_PLAYED_5;
		}
		
		displayBadge( badge );
	}

	//from Transformation PD, these badges are not here
	public static void validateDeathFromAlienatedPrismaticGuard() {}
	public static void validateCorpseSlain() {}
	public static void validateBack() {}
	public enum BossIdentity { WARRIOR_HERO, ROGUE_HERO, HUNTRESS_HERO, MAGE_HERO }
	public static void validateHeroBossSlain(BossIdentity id) {}

	public static void validateHighScore( int score ){
		Badge badge = null;
		if (score >= 5000) {
			badge = Badge.HIGH_SCORE_1;
			local.add( badge );
		}
		if (score >= 25_000) {
			unlock(badge);
			badge = Badge.HIGH_SCORE_2;
			local.add( badge );
		}
		if (score >= 100_000) {
			unlock(badge);
			badge = Badge.HIGH_SCORE_3;
			local.add( badge );
		}
		if (score >= 250_000) {
			unlock(badge);
			badge = Badge.HIGH_SCORE_4;
			local.add( badge );
		}
		if (score >= 1_000_000) {
			unlock(badge);
			badge = Badge.HIGH_SCORE_5;
			local.add( badge );
		}

		displayBadge( badge );
	}
	
	public static void validateHappyEnd() {
		local.add( Badge.HAPPY_END );
		displayBadge( Badge.HAPPY_END );

		if( Dungeon.hero.belongings.getItem(RemainsItem.class) != null ){
			local.add( Badge.HAPPY_END_REMAINS );
			displayBadge( Badge.HAPPY_END_REMAINS );
		}

		if (AscensionChallenge.qualifiedForPacifist()) {
			local.add( Badge.PACIFIST_ASCENT );
			displayBadge( Badge.PACIFIST_ASCENT );
		}
	}

	public static void validateChampion( int challenges ) {
		if (challenges == 0) return;
		Badge badge = null;
		if (challenges >= 1) {
			badge = Badge.CHAMPION_1;
		}
		if (challenges >= 3){
			unlock(badge);
			badge = Badge.CHAMPION_2;
		}
		if (challenges >= 6){
			unlock(badge);
			badge = Badge.CHAMPION_3;
		}
		local.add(badge);
		displayBadge( badge );
	}
	
	private static void displayBadge( Badge badge ) {
		if (badge != null && ModsUnlock.locked() && !ModsUnlock.isOriginalBadge(badge)) return; //a copy from GitHub, see ModsUnlock

		if (badge == null || (badge.type != BadgeType.JOURNAL && !Dungeon.customSeedText.isEmpty())) {
			return;
		}

		//sandbox runs never earn badges
		if (Dungeon.sandbox) {
			return;
		}
		
		if (isUnlocked( badge )) {
			
			if (badge.type == BadgeType.LOCAL) {
				GLog.h( Messages.get(Badges.class, "endorsed", badge.title()) );
				GLog.newLine();
			}
			
		} else {
			
			unlock(badge);
			
			GLog.h( Messages.get(Badges.class, "new", badge.title() + " (" + badge.desc() + ")") );
			GLog.newLine();
			PixelScene.showBadge( badge );
		}
	}
	
	public static boolean isUnlocked( Badge badge ) {
		return global.contains( badge );
	}
	
	public static HashSet<Badge> allUnlocked(){
		loadGlobal();
		return new HashSet<>(global);
	}
	
	public static void disown( Badge badge ) {
		loadGlobal();
		global.remove( badge );
		saveNeeded = true;
	}
	
	public static void unlock( Badge badge ){
		if (badge != null && ModsUnlock.locked() && !ModsUnlock.isOriginalBadge(badge)) return; //a copy from GitHub, see ModsUnlock
		if (!isUnlocked(badge) && !Dungeon.sandbox && (badge.type == BadgeType.JOURNAL || Dungeon.customSeedText.isEmpty())){
			global.add( badge );
			saveNeeded = true;
		}
	}

	public static List<Badge> filterReplacedBadges( boolean global ) {

		ArrayList<Badge> badges = new ArrayList<>(global ? Badges.global : Badges.local);

		Iterator<Badge> iterator = badges.iterator();
		while (iterator.hasNext()) {
			Badge badge = iterator.next();
			if ((!global && badge.type != BadgeType.LOCAL) || badge.type == BadgeType.HIDDEN) {
				iterator.remove();
			}
		}

		Collections.sort(badges);

		return filterReplacedBadges(badges);

	}

	//only show the highest unlocked and the lowest locked
	private static final Badge[][] tierBadgeReplacements = new Badge[][]{
			{Badge.MONSTERS_SLAIN_1, Badge.MONSTERS_SLAIN_2, Badge.MONSTERS_SLAIN_3, Badge.MONSTERS_SLAIN_4, Badge.MONSTERS_SLAIN_5},
			{Badge.GOLD_COLLECTED_1, Badge.GOLD_COLLECTED_2, Badge.GOLD_COLLECTED_3, Badge.GOLD_COLLECTED_4, Badge.GOLD_COLLECTED_5},
			{Badge.ITEM_LEVEL_1, Badge.ITEM_LEVEL_2, Badge.ITEM_LEVEL_3, Badge.ITEM_LEVEL_4, Badge.ITEM_LEVEL_5},
			{Badge.LEVEL_REACHED_1, Badge.LEVEL_REACHED_2, Badge.LEVEL_REACHED_3, Badge.LEVEL_REACHED_4, Badge.LEVEL_REACHED_5},
			{Badge.STRENGTH_ATTAINED_1, Badge.STRENGTH_ATTAINED_2, Badge.STRENGTH_ATTAINED_3, Badge.STRENGTH_ATTAINED_4, Badge.STRENGTH_ATTAINED_5},
			{Badge.FOOD_EATEN_1, Badge.FOOD_EATEN_2, Badge.FOOD_EATEN_3, Badge.FOOD_EATEN_4, Badge.FOOD_EATEN_5},
			{Badge.ITEMS_CRAFTED_1, Badge.ITEMS_CRAFTED_2, Badge.ITEMS_CRAFTED_3, Badge.ITEMS_CRAFTED_4, Badge.ITEMS_CRAFTED_5},
			{Badge.BOSS_SLAIN_1, Badge.BOSS_SLAIN_2, Badge.BOSS_SLAIN_3, Badge.BOSS_SLAIN_4},
			{Badge.RESEARCHER_1, Badge.RESEARCHER_2, Badge.RESEARCHER_3, Badge.RESEARCHER_4, Badge.RESEARCHER_5},
			{Badge.HIGH_SCORE_1, Badge.HIGH_SCORE_2, Badge.HIGH_SCORE_3, Badge.HIGH_SCORE_4, Badge.HIGH_SCORE_5},
			{Badge.GAMES_PLAYED_1, Badge.GAMES_PLAYED_2, Badge.GAMES_PLAYED_3, Badge.GAMES_PLAYED_4, Badge.GAMES_PLAYED_5},
			{Badge.CHAMPION_1, Badge.CHAMPION_2, Badge.CHAMPION_3},
			{Badge.TURD_1, Badge.TURD_2, Badge.TURD_3},
			{Badge.RATS_1, Badge.RATS_2, Badge.RATS_3, Badge.RATS_4},
			{Badge.SKINS_1, Badge.SKINS_2, Badge.SKINS_3, Badge.SKINS_4, Badge.ALL_SKINS}
	};

	//don't show the later badge if the earlier one isn't unlocked
	//we aren't too aggressive with this, mainly just want to prevent boss spoilers,
	// and all diamond tier badges must have a gold/plat prerequisite
	private static final Badge[][] prerequisiteBadges = new Badge[][]{
			{Badge.BOSS_SLAIN_1, Badge.BOSS_CHALLENGE_1},
			{Badge.BOSS_SLAIN_2, Badge.BOSS_CHALLENGE_2},
			{Badge.BOSS_SLAIN_3, Badge.BOSS_CHALLENGE_3},
			{Badge.BOSS_SLAIN_4, Badge.BOSS_CHALLENGE_4},
			{Badge.VICTORY,      Badge.BOSS_CHALLENGE_5},
			{Badge.HAPPY_END,    Badge.PACIFIST_ASCENT},
			{Badge.VICTORY,      Badge.TAKING_THE_MICK}
	};

	//If the summary badge is unlocked, don't show the component badges
	private static final Badge[][] summaryBadgeReplacements = new Badge[][]{
			{Badge.DEATH_FROM_FIRE, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_GAS, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_HUNGER, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_POISON, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_FALLING, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_ENEMY_MAGIC, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_FRIENDLY_MAGIC, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_SACRIFICE, Badge.DEATH_FROM_ALL},
			{Badge.DEATH_FROM_GRIM_TRAP, Badge.DEATH_FROM_ALL}
	};
	
	public static List<Badge> filterReplacedBadges( List<Badge> badges ) {

		for (Badge[] tierReplace : tierBadgeReplacements){
			leaveBest( badges, tierReplace );
		}

		for (Badge[] metaReplace : summaryBadgeReplacements){
			leaveBest( badges, metaReplace );
		}
		
		return badges;
	}
	
	private static void leaveBest( Collection<Badge> list, Badge...badges ) {
		for (int i=badges.length-1; i > 0; i--) {
			if (list.contains( badges[i])) {
				for (int j=0; j < i; j++) {
					list.remove( badges[j] );
				}
				break;
			}
		}
	}

	public static List<Badge> filterBadgesWithoutPrerequisites(List<Badges.Badge> badges ) {

		for (Badge[] prereqReplace : prerequisiteBadges){
			leaveWorst( badges, prereqReplace );
		}

		for (Badge[] tierReplace : tierBadgeReplacements){
			leaveWorst( badges, tierReplace );
		}

		Collections.sort( badges );

		return badges;
	}

	private static void leaveWorst( Collection<Badge> list, Badge...badges ) {
		for (int i=0; i < badges.length; i++) {
			if (list.contains( badges[i])) {
				for (int j=i+1; j < badges.length; j++) {
					list.remove( badges[j] );
				}
				break;
			}
		}
	}

	public static Collection<Badge> addReplacedBadges(Collection<Badges.Badge> badges ) {

		for (Badge[] tierReplace : tierBadgeReplacements){
			addLower( badges, tierReplace );
		}

		for (Badge[] metaReplace : summaryBadgeReplacements){
			addLower( badges, metaReplace );
		}

		return badges;
	}

	private static void addLower( Collection<Badge> list, Badge...badges ) {
		for (int i=badges.length-1; i > 0; i--) {
			if (list.contains( badges[i])) {
				for (int j=0; j < i; j++) {
					list.add( badges[j] );
				}
				break;
			}
		}
	}

	//used for badges with completion progress that would otherwise be hard to track
	public static String showCompletionProgress( Badge badge ){
		if (isUnlocked(badge)) return null;

		String result = "\n";

		if (badge == Badge.BOSS_SLAIN_1_ALL_CLASSES){
			for (HeroClass cls : HeroClass.values()){
				result += "\n";
				if (isUnlocked(firstBossClassBadges.get(cls)))  result += "_" + Messages.titleCase(cls.title()) + "_";
				else                                            result += Messages.titleCase(cls.title());
			}

			return result;

		} else if (badge == Badge.VICTORY_ALL_CLASSES) {

			for (HeroClass cls : HeroClass.values()){
				result += "\n";
				if (isUnlocked(victoryClassBadges.get(cls)))    result += "_" + Messages.titleCase(cls.title()) + "_";
				else                                            result += Messages.titleCase(cls.title());
			}

			return result;

		} else if (badge == Badge.BOSS_SLAIN_3_ALL_SUBCLASSES){

			for (HeroSubClass cls : HeroSubClass.values()){
				if (cls == HeroSubClass.NONE) continue;
				result += "\n";
				if (isUnlocked(thirdBossSubclassBadges.get(cls)))   result += "_" + Messages.titleCase(cls.title()) + "_";
				else                                                result += Messages.titleCase(cls.title()) ;
			}

			return result;
		}

		return null;
	}
}
