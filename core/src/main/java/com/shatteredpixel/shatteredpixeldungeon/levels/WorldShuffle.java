/*
 * Onyx's Pixel Dungeon
 * Copyright (C) 2026 Onyx Rothman
 *
 * Based on Shattered Pixel Dungeon, Copyright (C) 2014-2026 Evan Debenham
 * and Pixel Dungeon, Copyright (C) 2012-2015 Oleg Dolya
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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AncientCityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AstralLibraryLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ChineseHallLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.CitadelLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ColdhouseLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DragonCaveLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ForgeLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.FrostArchiveLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GardensLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GothicCastleLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HollowLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.IceCavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.LostTombLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ModWorld;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GuildLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SnowfieldLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.KoboldCavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ChristmasCavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AbyssLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.LabsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ArrangedTempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.BeachLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SurfaceLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.CursedTempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DolyaHavenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DragonLairLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.PollutedSewersLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.UesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.LushSurfaceLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GoldenCityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.WildsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ColdLandsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DiedLandsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GhostManorLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ColdChestLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.LingGardenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TenguHideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TrueVoidLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AbyssalSewersLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AbyssalPrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AbyssalCavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AbyssalCityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AbyssalHallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.RatKingSewersLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerSewersLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.OozySewersLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerPrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerTempleLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerCavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GoblinGrottoLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerMinesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerCityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DwarvenGatesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.MagesQuarterLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerHallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SoulDesertLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.OverworldLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.EldritchSewersLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.EldritchPrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.EldritchCavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.EldritchCityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.EldritchHallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.NecropolisLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.PalePalaceLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SkyAlchemyGreenhouseLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpiderNestLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.TowerCoreGearworksLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.worlds.VoidLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/**
 * "Every floor a new world."
 *
 * Most regular floors are built in a world other than the one their depth normally uses,
 * picked from the worlds that were made for that stage of the dungeon. Each ported world
 * keeps the region its own mod built it for, so a sewer-stage floor gets a sewer-stage
 * world (like Devoted's Gardens), a prison-stage floor gets a prison-stage world (like
 * Combusted's Necropolis), and so on. Transformation's tower styles weren't tied to a
 * depth in their mod, so they can appear in any region, sharing one slot between them.
 *
 * The world decides the look of the floor, meaning its tileset, layout style, terrain
 * decoration, ambient effects and music. Monsters, loot and trap danger follow the
 * actual depth.
 *
 * Floors that stay in their home world:
 *  - depth 1 (the start, and the exit to the surface when you win)
 *  - every boss floor (5, 10, 15, 20, 25) and the last floor (26)
 *  - the last regular floor of each region (4, 9, 14, 19), because the Ghost,
 *    Wandmaker, Blacksmith and Imp quests are guaranteed to appear by then
 *
 * The roll is seeded from the dungeon seed, so a given seed always produces the
 * same sequence of worlds.
 *
 * To add a world, write a level class for it, add the class to WORLDS and its region
 * to REGIONS.
 */
public class WorldShuffle {

	public static final int SEWERS = 0;
	public static final int PRISON = 1;
	public static final int CAVES  = 2;
	public static final int CITY   = 3;
	public static final int HALLS  = 4;

	//the first five are Shattered's own worlds, in depth order. Ported worlds follow.
	//Appending is safe. Reordering changes which world a given seed rolls.
	private static final Class<?>[] WORLDS = {
			SewerLevel.class, PrisonLevel.class, CavesLevel.class, CityLevel.class, HallsLevel.class,
			//Combusted Pixel Dungeon
			IceCavesLevel.class, NecropolisLevel.class, SpiderNestLevel.class,
			//Devoted Pixel Dungeon
			GardensLevel.class, ColdhouseLevel.class, ForgeLevel.class, CitadelLevel.class, VoidLevel.class,
			//Magic Ling Pixel Dungeon
			AncientCityLevel.class, DragonCaveLevel.class, PalePalaceLevel.class, LostTombLevel.class, HollowLevel.class,
			//Transformation Pixel Dungeon
			AstralLibraryLevel.class, FrostArchiveLevel.class, GothicCastleLevel.class,
			SkyAlchemyGreenhouseLevel.class, TowerCoreGearworksLevel.class, ChineseHallLevel.class,
			//second wave, worlds from more of the Shattered family of mods
			//Shattered Pixel Dungeon Matt Edition
			GuildLevel.class, SnowfieldLevel.class,
			//Pixel Dungeon Reforged
			KoboldCavesLevel.class,
			//Shittened Pixel Dungeon
			ChristmasCavesLevel.class,
			//Summoning Pixel Dungeon Reincarnated
			AbyssLevel.class,
			//Re-ARranged Pixel Dungeon
			LabsLevel.class, ArrangedTempleLevel.class,
			//Experienced Pixel Dungeon
			ArenaLevel.class,
			//Cursed Pixel Dungeon
			BeachLevel.class, SurfaceLevel.class, CursedTempleLevel.class, DolyaHavenLevel.class,
			//Ryuse's Pixel Dungeon
			PollutedSewersLevel.class,
			//Transformation Pixel Dungeon
			UesLevel.class, LushSurfaceLevel.class,
			//Magic Ling Pixel Dungeon
			GoldenCityLevel.class, WildsLevel.class, ColdLandsLevel.class, DiedLandsLevel.class, GhostManorLevel.class, ColdChestLevel.class, LingGardenLevel.class, TenguHideoutLevel.class,
			//Devoted Pixel Dungeon
			TrueVoidLevel.class,
			//Abyssalnite Pixel Dungeon
			AbyssalSewersLevel.class, AbyssalPrisonLevel.class, AbyssalCavesLevel.class, AbyssalCityLevel.class, AbyssalHallsLevel.class,
			//Rat King Pixel Dungeon 2
			RatKingSewersLevel.class,
			//Dragonic Pixel Dungeon
			DragonLairLevel.class,
			//Tower Pixel Dungeon
			TowerSewersLevel.class, OozySewersLevel.class, TowerPrisonLevel.class, TowerTempleLevel.class, TowerCavesLevel.class, GoblinGrottoLevel.class, TowerMinesLevel.class, TowerCityLevel.class, DwarvenGatesLevel.class, MagesQuarterLevel.class, TowerHallsLevel.class, SoulDesertLevel.class,
			//Lovecraft Pixel Dungeon
			OverworldLevel.class, EldritchSewersLevel.class, EldritchPrisonLevel.class, EldritchCavesLevel.class, EldritchCityLevel.class, EldritchHallsLevel.class,
			//Dragonic Pixel Dungeon, second part
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.NilheimLevel.class,
			//Deep Pixel Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DeepForestLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.GnollCampLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.CavesAnnexLevel.class,
			//Deep Pixel Dungeon, redrawn stage sheets
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DeepSewersLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DeepPrisonLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DeepCavesLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DeepCityLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.DeepHallsLevel.class,
			//Unleashed Pixel Dungeon (Goblins PD shares these sheets)
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.UnleashedSewersLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.UnleashedPrisonLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.UnleashedCavesLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.UnleashedCityLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.FrozenCavesLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.UnleashedHallsLevel.class,
			//Pixel Spacebase
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.MaintenanceDeckLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SecurityBlockLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.EngineeringDeckLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HabitationRingLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ContainmentDeckLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HolodeckLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.AlienPlanetLevel.class,
			//SPecial Surprise Pixel Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsSewersLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsPrisonLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsCavesLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsCityLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsHallsLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsForestLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsTownLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpringFestivalLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HoneyPotLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SkeletonArenaLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsBeachLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.MagicCaveLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SnowTownLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpsVaultLevel.class,
			//Blue Archive Pixel Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.BlueArchiveCavesLevel.class,
			//Re Blue Archive Pixel Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.RBADarkSewersLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.RBADesertPrisonLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.RBABlossomCavesLevel.class,
			//Shattered Ice Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.IceSewersLevel.class,
			//Satori Pixel Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HallowLevel.class,
			//Hollow Dungeon
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HollowCrossroadsLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HollowKingsPassLevel.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HollowDirtmouthLevel.class
	};

	/** A world that fits any region, used for Transformation's tower styles. */
	public static final int ANY_REGION = -1;

	//the region each world was made for, in the same order as WORLDS
	private static final int[] REGIONS = {
			SEWERS, PRISON, CAVES, CITY, HALLS,
			//Combusted: replaced the Caves, Prison and City in their mod
			CAVES, PRISON, CITY,
			//Devoted: replaced all five regions in their mod
			SEWERS, PRISON, CAVES, CITY, HALLS,
			//Magic Ling: Ancient City was a side area at floors 17 and 18, Dragon Cave one off
			//floor 5, Pale Palace (their Church) replaced the City, Lost Tomb the Caves, and
			//the Hollow was a deep holiday area past floor 26
			CITY, SEWERS, CITY, CAVES, HALLS,
			//Transformation: tower styles rotated freely in their mod
			ANY_REGION, ANY_REGION, ANY_REGION, ANY_REGION, ANY_REGION, ANY_REGION,
			//second wave. These regions were picked from each tile set's look and name, not checked against the mods
			//Shattered Pixel Dungeon Matt Edition
			PRISON, CAVES,
			//Pixel Dungeon Reforged
			CAVES,
			//Shittened Pixel Dungeon
			CAVES,
			//Summoning Pixel Dungeon Reincarnated
			HALLS,
			//Re-ARranged Pixel Dungeon
			HALLS, CITY,
			//Experienced Pixel Dungeon
			PRISON,
			//Cursed Pixel Dungeon
			SEWERS, SEWERS, CAVES, CITY,
			//Ryuse's Pixel Dungeon
			SEWERS,
			//Transformation Pixel Dungeon
			ANY_REGION, ANY_REGION,
			//Magic Ling Pixel Dungeon
			CITY, CAVES, PRISON, HALLS, PRISON, CAVES, SEWERS, PRISON,
			//Devoted Pixel Dungeon
			HALLS,
			//Abyssalnite Pixel Dungeon
			SEWERS, PRISON, CAVES, CITY, HALLS,
			//Rat King Pixel Dungeon 2
			SEWERS,
			//Dragonic Pixel Dungeon, its lair sat past the Halls
			HALLS,
			//Tower Pixel Dungeon
			SEWERS, SEWERS, PRISON, PRISON, CAVES, CAVES, CAVES, CITY, CITY, CITY, HALLS, HALLS,
			//Lovecraft Pixel Dungeon
			SEWERS, SEWERS, PRISON, CAVES, CITY, HALLS,
			//Dragonic Pixel Dungeon, Nilheim
			PRISON,
			//Deep Pixel Dungeon. The Forest was its floors 1 to 7, the Gnoll Camp was never linked in (its gnolls roam floors 2 to 9), the Annex branched off the caves
			SEWERS, PRISON, CAVES,
			//Deep Pixel Dungeon, its five stage sheets
			SEWERS, PRISON, CAVES, CITY, HALLS,
			//Unleashed Pixel Dungeon. The Frozen stage was an extra ice stage near the bottom of its 36 floors
			SEWERS, PRISON, CAVES, CITY, CAVES, HALLS,
			//Pixel Spacebase. The Holodeck was its habitation ring boss floor, the Alien Planet the security boss arena
			SEWERS, PRISON, CAVES, CITY, HALLS, CITY, PRISON,
			//SPecial Surprise Pixel Dungeon. Stage sheets, then its side floors. Forest, Beach and Vault were its sewer, cave and city challenge floors, the rest are guesses
			SEWERS, PRISON, CAVES, CITY, HALLS, SEWERS, SEWERS, SEWERS, PRISON, PRISON, CAVES, CAVES, CAVES, CITY,
			//Blue Archive Pixel Dungeon, its caves sheet (the mod's only new tile sheet)
			CAVES,
			//Re Blue Archive Pixel Dungeon, its redraws of the sewers, prison and caves sheets
			SEWERS, PRISON, CAVES,
			//Shattered Ice Dungeon, its snowy sewers sheet for floors 1 to 5
			SEWERS,
			//Satori Pixel Dungeon, the Hallow was its floors 27 to 30, past the Amulet
			HALLS,
			//Hollow Dungeon. King's Pass, Dirtmouth and the Forgotten Crossroads were the first areas of its map, all on its sewer sheets
			SEWERS, SEWERS, SEWERS
	};

	//the source mod's app icon for each world, in the same order as WORLDS. Null for Shattered's own
	private static final String COMBUSTED      = "interfaces/mods/combusted.png";
	private static final String DEVOTED        = "interfaces/mods/devoted.png";
	private static final String MAGIC_LING     = "interfaces/mods/magicling.png";
	private static final String TRANSFORMATION = "interfaces/mods/transformation.png";
	private static final String MATT = "interfaces/mods/matt.png";
	private static final String REFORGED = "interfaces/mods/reforged.png";
	private static final String SHITTENED = "interfaces/mods/shittened.png";
	private static final String SUMMONING = "interfaces/mods/summoning.png";
	private static final String REARRANGED = "interfaces/mods/rearranged.png";
	private static final String EXPERIENCED = "interfaces/mods/experienced.png";
	private static final String RYUSE = "interfaces/mods/ryuse.png";
	private static final String ABYSSALNITE = "interfaces/mods/abyssalnite.png";
	private static final String RKPD2 = "interfaces/mods/rkpd2.png";
	private static final String DRAGONIC = "interfaces/mods/dragonic.png";
	private static final String LOVECRAFT = "interfaces/mods/lovecraft.png";
	private static final String CURSED = "interfaces/mods/cursed.png";
	private static final String TOWER = "interfaces/mods/tower.png";
	private static final String DEEP = "interfaces/mods/deep.png";
	private static final String UNLEASHED = "interfaces/mods/unleashed.png";
	private static final String SPACEBASE = "interfaces/mods/spacebase.png";
	private static final String SPS = "interfaces/mods/sps.png";
	private static final String BLUEARCHIVE = "interfaces/mods/bluearchive.png";
	private static final String REBLUEARCHIVE = "interfaces/mods/rebluearchive.png";
	private static final String ICEDUNGEON = "interfaces/mods/icedungeon.png";
	private static final String SATORI = "interfaces/mods/satori.png";
	private static final String HOLLOW = "interfaces/mods/hollow.png";
	//prismatic, the puzzle floors are not worlds, so their icon is not in LOGOS
	private static final String PRISMATIC = "interfaces/mods/prismatic.png";
	//greedy, the hard boss arenas are a game mode, not a world, so their icon is not in LOGOS either
	private static final String GREEDY = "interfaces/mods/greedy.png";
	private static final String[] LOGOS = {
			null, null, null, null, null,
			COMBUSTED, COMBUSTED, COMBUSTED,
			DEVOTED, DEVOTED, DEVOTED, DEVOTED, DEVOTED,
			MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING,
			TRANSFORMATION, TRANSFORMATION, TRANSFORMATION, TRANSFORMATION, TRANSFORMATION, TRANSFORMATION,
			//Shattered Pixel Dungeon Matt Edition
			MATT, MATT,
			//Pixel Dungeon Reforged
			REFORGED,
			//Shittened Pixel Dungeon
			SHITTENED,
			//Summoning Pixel Dungeon Reincarnated
			SUMMONING,
			//Re-ARranged Pixel Dungeon
			REARRANGED, REARRANGED,
			//Experienced Pixel Dungeon
			EXPERIENCED,
			//Cursed Pixel Dungeon
			CURSED, CURSED, CURSED, CURSED,
			//Ryuse's Pixel Dungeon
			RYUSE,
			//Transformation Pixel Dungeon
			TRANSFORMATION, TRANSFORMATION,
			//Magic Ling Pixel Dungeon
			MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING, MAGIC_LING,
			//Devoted Pixel Dungeon
			DEVOTED,
			//Abyssalnite Pixel Dungeon
			ABYSSALNITE, ABYSSALNITE, ABYSSALNITE, ABYSSALNITE, ABYSSALNITE,
			//Rat King Pixel Dungeon 2
			RKPD2,
			//Dragonic Pixel Dungeon
			DRAGONIC,
			//Tower Pixel Dungeon
			TOWER, TOWER, TOWER, TOWER, TOWER, TOWER, TOWER, TOWER, TOWER, TOWER, TOWER, TOWER,
			//Lovecraft Pixel Dungeon
			LOVECRAFT, LOVECRAFT, LOVECRAFT, LOVECRAFT, LOVECRAFT, LOVECRAFT,
			//Dragonic Pixel Dungeon, second part
			DRAGONIC,
			//Deep Pixel Dungeon
			DEEP, DEEP, DEEP,
			DEEP, DEEP, DEEP, DEEP, DEEP,
			//Unleashed Pixel Dungeon
			UNLEASHED, UNLEASHED, UNLEASHED, UNLEASHED, UNLEASHED, UNLEASHED,
			//Pixel Spacebase
			SPACEBASE, SPACEBASE, SPACEBASE, SPACEBASE, SPACEBASE, SPACEBASE, SPACEBASE,
			//SPecial Surprise Pixel Dungeon
			SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS, SPS,
			//Blue Archive Pixel Dungeon
			BLUEARCHIVE,
			//Re Blue Archive Pixel Dungeon
			REBLUEARCHIVE, REBLUEARCHIVE, REBLUEARCHIVE,
			//Shattered Ice Dungeon
			ICEDUNGEON,
			//Satori Pixel Dungeon
			SATORI,
			//Hollow Dungeon
			HOLLOW, HOLLOW, HOLLOW
	};

	/** The asset path of the icon of the mod a floor's world comes from, or null for Shattered's own worlds. */
	public static String modLogo( Level level ){
		if (level instanceof PuzzleLevel) return PRISMATIC; //prismatic, Prismatic PD's puzzle floors
		//greedy, a hard boss arena shows Greedy's icon whatever world the rest of the run is in
		if (com.shatteredpixel.shatteredpixeldungeon.GreedyHardBosses.isArena(level)) return GREEDY;
		int world = modWorldOf(level);
		return world >= 0 && world < LOGOS.length ? LOGOS[world] : null;
	}

	//the logo of a floor's own world only, for gameplay (monsters, traps), a mod boss floor keeps Shattered's rules
	private static String worldLogo( Level level ){
		if (level instanceof PuzzleLevel) return PRISMATIC; //prismatic, so modKey() gives "prismatic"
		int world = worldOf(level);
		return world >= 0 && world < LOGOS.length ? LOGOS[world] : null;
	}

	/** The world a floor belongs to for its mod logo. A ported world itself, or the world whose mod supplied a boss floor. */
	public static int modWorldOf( Level level ){
		int world = worldOf(level);
		if (world >= 0) return world;
		return level.modWorld >= 0 && level.modWorld < LOGOS.length && LOGOS[level.modWorld] != null ? level.modWorld : -1;
	}

	/** The mod a ported world or mod boss floor comes from, without the "Pixel Dungeon" part, like "Devoted". */
	public static String modShortName( Level level ){
		return modNameOf(level).replace(" Pixel Dungeon", "");
	}

	/**
	 * The mod a built floor comes from. Usually the mod of its world, but a few mods supply a floor
	 * without owning a world, Prismatic's puzzles and Greedy's hard boss arenas among them.
	 */
	public static String modNameOf( Level level ){
		if (level instanceof PuzzleLevel) return "Prismatic Pixel Dungeon";
		if (com.shatteredpixel.shatteredpixeldungeon.GreedyHardBosses.isArena(level)) {
			return com.shatteredpixel.shatteredpixeldungeon.GreedyHardBosses.MOD;
		}
		return modName(modWorldOf(level));
	}

	/**
	 * The monsters a floor spawns. A floor built in a mod's world spawns what that mod spawned on the
	 * same floor of its own dungeon (Devoted, Matt, Lovecraft and Magic Ling have their own spawners, the
	 * rest come from ModSpawns). Shattered's own worlds, and mods with no table for the floor, use Shattered's.
	 */
	public static java.util.ArrayList<Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob>> mobRotation( Level level, int depth ){
		if (com.shatteredpixel.shatteredpixeldungeon.ThiefPD.on()) { //thief, Thieves Only
			return com.shatteredpixel.shatteredpixeldungeon.ThiefPD.rotation(depth);
		}
		if (Dungeon.branch == 0 && DEVOTED.equals(worldLogo(level))) {
			return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.DevotedSpawner.getMobRotation(depth);
		}
		if (Dungeon.branch == 0 && MATT.equals(worldLogo(level))) {
			return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MattSpawner.getMobRotation(level);
		}
		if (Dungeon.branch == 0 && LOVECRAFT.equals(worldLogo(level))) {
			return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.LovecraftSpawner.getMobRotation(depth);
		}
		if (Dungeon.branch == 0 && MAGIC_LING.equals(worldLogo(level))) {
			return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MagicLingSpawner.getMobRotation(depth);
		}
		//any other mod, its own spawn table for this floor (ModSpawns, made by scripts/mod-spawns.py). A level from a
		//part of a mod this game has no region for (Unleashed's frozen caves, Cursed's challenge floors) has its own table
		java.util.ArrayList<Class<? extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob>> mobs =
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ModSpawns.rotation(level.getClass().getSimpleName(), depth);
		if (mobs != null) return mobs;
		String key = modKey(level);
		if (Dungeon.branch == 0 && key != null) {
			mobs = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ModSpawns.rotation(key, depth);
			if (mobs != null) return mobs;
		}
		return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner.getMobRotation(depth);
	}

	/** The short key of the mod a world number comes from, like "dragonic", or null for Shattered's own worlds. */
	public static String keyOfWorld( int world ){
		String logo = world >= 0 && world < LOGOS.length ? LOGOS[world] : null;
		return logo == null ? null : logo.substring(logo.lastIndexOf('/') + 1).replace(".png", "");
	}

	/** The mod a world comes from as a short key like "reforged", or null for Shattered's own worlds. */
	public static String modKey( Level level ){
		String logo = worldLogo(level);
		if (logo == null) return null;
		return logo.substring(logo.lastIndexOf('/') + 1).replace(".png", "");
	}

	public static int regionOf( int world ){
		return world >= 0 && world < REGIONS.length ? REGIONS[world] : ANY_REGION;
	}

	//mixed into the depth seed so world rolls don't correlate with other per-depth rolls
	private static final long SALT = 0x0A1B2C3D4E5F6071L;

	public static int worldCount(){
		return WORLDS.length;
	}

	/** The class name of a world, how the badges remember which worlds were visited. */
	public static String worldClassName( int world ){
		return world >= 0 && world < WORLDS.length ? WORLDS[world].getName() : null;
	}

	private static java.util.LinkedHashSet<String> runBossFloors = null;

	/**
	 * Every boss floor a normal run can reach, as class names. Shattered's five, and every fight of the mods whose
	 * boss floors are on in normal runs (see bossPlaytested). Used by the badge for beating every boss.
	 */
	public static java.util.LinkedHashSet<String> runBossFloors(){
		if (runBossFloors != null) return runBossFloors;
		java.util.LinkedHashSet<String> floors = new java.util.LinkedHashSet<>();
		floors.add( SewerBossLevel.class.getName() );
		floors.add( PrisonBossLevel.class.getName() );
		floors.add( CavesBossLevel.class.getName() );
		floors.add( CityBossLevel.class.getName() );
		floors.add( HallsBossLevel.class.getName() );
		java.util.HashSet<String> modsDone = new java.util.HashSet<>();
		for (int w = HALLS + 1; w < WORLDS.length; w++){
			if (LOGOS[w] == null || !bossPlaytested(w) || !modsDone.add(LOGOS[w])) continue;
			for (int depth = 5; depth <= 25; depth += 5){
				Level[] fights = modBossVariants( w, depth );
				//normal runs keep Reforged's Usurper, and never roll Abyssalnite's or Cursed's third fight
				int count = fights.length;
				if (REFORGED.equals(LOGOS[w])) count = Math.min(count, 1);
				if (ABYSSALNITE.equals(LOGOS[w]) || CURSED.equals(LOGOS[w])) count = Math.min(count, 2);
				for (int i = 0; i < count; i++) floors.add( fights[i].getClass().getName() );
			}
		}
		runBossFloors = floors;
		return floors;
	}

	public static int homeWorld( int depth ){
		return Math.max(0, Math.min(HALLS, (depth - 1) / 5));
	}

	public static boolean shuffles( int depth ){
		//a copy from GitHub plays plain Shattered until Yog is beaten
		if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) return false;
		if (depth <= 1 || depth >= 25) return false;
		if (depth % 5 == 0) return false;      //boss floors
		//quest floors, since each region's quest is guaranteed to spawn by its 4th floor
		if (depth == 4 || depth == 9 || depth == 14 || depth == 19) return false;
		//prismatic, a floor that rolled one of Prismatic PD's puzzles is that puzzle, not a shuffled world
		if (PuzzleFloors.builds(depth)) return false;
		return true;
	}

	/** Set by the boss fight test to build one particular variant, -1 lets the seed decide. */
	public static int forcedVariant = -1;

	/** Every boss floor a world's mod can give at this depth, for mods that have more than one version of a fight. */
	public static Level[] modBossVariants( int world, int depth ){
		if (world >= 0 && world < LOGOS.length && REFORGED.equals(LOGOS[world])) {
			return depth == 5 ? new Level[]{ new SewerBossUsurperLevel(), new SewerBossGooLevel() } : new Level[0];
		}
		if (world >= 0 && world < LOGOS.length && CURSED.equals(LOGOS[world])) {
			//Cursed PD's own versions of the five boss floors, with its own harder bosses
			switch (depth) {
				case 5:  return new Level[]{ new CursedSewerBossLevel() };
				case 10: return new Level[]{ new CursedPrisonBossLevel(), new CursedTenguBossLevel() };
				case 15: return new Level[]{ new CursedCavesBossLevel() };
				case 20: return new Level[]{ new CursedCityBossLevel() };
				case 25: return new Level[]{ new CursedHallsBossLevel() };
				default: return new Level[0];
			}
		}
		if (world >= 0 && world < LOGOS.length && ABYSSALNITE.equals(LOGOS[world])) {
			switch (depth) {
				case 10: return new Level[]{ new OldPrisonBossLevel(), new NewPrisonBossLevel() };
				case 15: return new Level[]{ new OldCavesBossLevel(), new NewCavesBossLevel() };
				case 20: return new Level[]{ new OldCityBossLevel(), new NewCityBossLevel() };
				case 25: return new Level[]{ new OldHallsBossLevel(), new NewHallsBossLevel(), new FinalLevel() };
				default: return new Level[0];
			}
		}
		if (world >= 0 && world < LOGOS.length && TRANSFORMATION.equals(LOGOS[world])) {
			//Transformation PD's tower bosses, one for each floor from 10 down, then the mod's own versions of
			//Shattered's boss floors. The Warrior in Goo's room, the Rogue's prison, the Huntress in the caves,
			//and the shop owner and the Great Imp who wait after the Dwarf King and Yog
			switch (depth) {
				case 5:  return new Level[]{ new TransformationSewerBossLevel() };
				case 10: return new Level[]{ new com.shatteredpixel.shatteredpixeldungeon.levels.towers.TransformationRunBossLevel(), new PrisonNewBossLevel() };
				case 15: return new Level[]{ new com.shatteredpixel.shatteredpixeldungeon.levels.towers.TransformationRunBossLevel(), new HuntressBossLevel() };
				case 20: return new Level[]{ new com.shatteredpixel.shatteredpixeldungeon.levels.towers.TransformationRunBossLevel(), new TransformationCityBossLevel() };
				case 25: return new Level[]{ new com.shatteredpixel.shatteredpixeldungeon.levels.towers.TransformationRunBossLevel(), new TransformationHallsBossLevel() };
				default: return new Level[0];
			}
		}
		if (world >= 0 && world < LOGOS.length && SPS.equals(LOGOS[world])) {
			//sps, the boss floors of SPecial Surprise PD with the bosses it added. Its Goo, DM-300 and King are left to Shattered
			switch (depth) {
				case 5:  return new Level[]{ new SpsSewerBossLevel() };
				case 10: return new Level[]{ new SpsPrisonBossLevel() };
				case 15: return new Level[]{ new SpsCavesBossLevel(), new SpsCavesBossLevel.Queen() };
				case 20: return new Level[]{ new SpsCityBossLevel(), new SpsCityBossLevel.Avatar() };
				default: return new Level[0];
			}
		}
		if (world >= 0 && world < LOGOS.length && MAGIC_LING.equals(LOGOS[world])) {
			//magicling, the mod's floor 5 fights. Qliphoth and Crivus Fruits in the jungle (the mod's usual pick), the Slime Prince
			//in the sewers, Sky Goo in the jungle, the Crab King on the shore
			switch (depth) {
				case 5: return new Level[]{
						new com.shatteredpixel.shatteredpixeldungeon.levels.ForestPoisonBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.ForestBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.SLMKingLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.nosync.SkyGooBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.nosync.CrabKingBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.nosync.ForestHardBossLevel() };
				//floor 10, the Diamond Knight's chest maze, the Diamond King and the Rival in the deep shadow
				case 10: return new Level[]{
						new com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.GreenStlingBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.nosync.DeepShadowLevel() };
				//floor 15, DM-720 and its pylons, Roger in the ancient tomb, the Magic Girl in the cold caves, the Fire Magic Girl in the hall and the Saka Fish in the ancient city
				case 15: return new Level[]{
						new com.shatteredpixel.shatteredpixeldungeon.levels.CaveTwoBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.tomb.RogerBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.CavesGirlDeadLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.ShopBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.AncientMysteryCityBossLevel() };
				//floor 20, the Dwarf General in his parliament and the Dwarf Master
				case 20: return new Level[]{
						new com.shatteredpixel.shatteredpixeldungeon.levels.DwarfGeneralBossLevel(),
						new com.shatteredpixel.shatteredpixeldungeon.levels.DwarfMasterBossLevel() };
				//floor 25, Yog in its harder form
				case 25: return new Level[]{
						new com.shatteredpixel.shatteredpixeldungeon.levels.YogGodHardBossLevel() };
				default: return new Level[0];
			}
		}
		if (world >= 0 && world < LOGOS.length && HOLLOW.equals(LOGOS[world])) {
			//hollow, the False Knight's arena after the Forgotten Crossroads
			return depth == 5 ? new Level[]{ new FalseknightLevel() } : new Level[0];
		}
		Level single = world >= 0 && world < LOGOS.length ? modBossLevel( world, depth ) : null;
		return single == null ? new Level[0] : new Level[]{ single };
	}

	/**
	 * The boss floor that belongs with a world, for mods whose bosses are ported, or null.
	 * Devoted has one boss for each of its five worlds, on the same floors as Shattered's.
	 */
	public static Level modBossLevel( int world, int depth ){
		Level level = modBossLevelFor( world, depth );
		if (level != null) level.modWorld = world;
		return level;
	}

	private static Level modBossLevelFor( int world, int depth ){
		if (world >= 0 && world < LOGOS.length && REFORGED.equals(LOGOS[world])) {
			//Reforged only has the one boss floor, the Rat Usurper in place of Goo
			//normal runs keep the Usurper they have played. A sandbox run, or the boss test, may get Reforged's Goo fight too.
			Level[] reforgedBosses = modBossVariants( world, depth );
			if (reforgedBosses.length == 0) return null;
			if (Dungeon.sandbox || forcedVariant >= 0) {
				int pick = forcedVariant >= 0 ? forcedVariant : (int)((Math.abs( Dungeon.seed ) / 7 + depth) & 1);
				return reforgedBosses[pick % reforgedBosses.length];
			}
			return reforgedBosses[0];
		}
		if (world >= 0 && world < LOGOS.length && (ABYSSALNITE.equals(LOGOS[world]) || CURSED.equals(LOGOS[world]))) {
			//Abyssalnite has two fights for each boss floor, its own harder ones and the older sealed arena style.
			//Which one a floor gets is decided by the dungeon seed, the same every time the floor is built.
			Level[] both = modBossVariants( world, depth );
			if (both.length == 0) return null;
			int pick = forcedVariant >= 0 ? forcedVariant : (int)((Math.abs( Dungeon.seed ) / 7 + depth) & 1);
			//a third variant is the final arena, only built when asked for by name (the boss test), never by the seed
			return both[forcedVariant >= 0 ? pick % both.length : pick % Math.min(both.length, 2)];
		}
		if (world >= 0 && world < LOGOS.length && SPS.equals(LOGOS[world])) {
			//sps, SPS's own arenas with its new bosses, picked by the dungeon seed like Magic Ling's
			Level[] sp = modBossVariants( world, depth );
			if (sp.length == 0) return null;
			int pick = forcedVariant >= 0 ? forcedVariant : (int)((Math.abs( Dungeon.seed ) / 7 + depth) % sp.length);
			return sp[pick % sp.length];
		}
		if (world >= 0 && world < LOGOS.length && MAGIC_LING.equals(LOGOS[world])) {
			//magicling, one of its fights for the floor, picked by the dungeon seed so the floor is the same each time it is built
			Level[] ml = modBossVariants( world, depth );
			if (ml.length == 0) return null;
			int pick = forcedVariant >= 0 ? forcedVariant : (int)((Math.abs( Dungeon.seed ) / 7 + depth) % ml.length);
			return ml[pick % ml.length];
		}
		if (world >= 0 && world < LOGOS.length && DEEP.equals(LOGOS[world])) {
			//Deep's Elder Shroom guards the end of its Forest, its Shaman Leader the end of the Gnoll Camp
			switch (depth) {
				case 5:  return new DeepBossLevel.Forest();
				case 10: return new DeepBossLevel.Gnoll();
				default: return null;
			}
		}
		if (world >= 0 && world < LOGOS.length && HOLLOW.equals(LOGOS[world])) {
			//hollow, Hollow Dungeon's False Knight guards floor 5 after a Hollow world
			return depth == 5 ? new FalseknightLevel() : null;
		}
		if (world >= 0 && world < LOGOS.length && DRAGONIC.equals(LOGOS[world])) {
			//Dragonic's Dragon guards the floor 25 gate in place of Yog, it was the last floor of its own game
			return depth == 25 ? new DragonBossLevel() : null;
		}
		if (world >= 0 && world < LOGOS.length && TRANSFORMATION.equals(LOGOS[world])) {
			Level[] run = modBossVariants( world, depth );
			//normal runs get the tower boss, the boss crawl and the tour ask for the mod's own floor by variant
			if (run.length == 0) return null;
			return run[forcedVariant >= 0 ? forcedVariant % run.length : 0];
		}
		//reremixed, Re-Remixed Dungeon's boss arenas for the three alternate regions that Combusted's worlds come from
		if (world >= 0 && world < WORLDS.length) {
			if (WORLDS[world] == com.shatteredpixel.shatteredpixeldungeon.levels.worlds.NecropolisLevel.class) return depth == 10 ? new NecropolisBossLevel() : null;
			if (WORLDS[world] == com.shatteredpixel.shatteredpixeldungeon.levels.worlds.IceCavesLevel.class) return depth == 15 ? new IceCavesBossLevel() : null;
			if (WORLDS[world] == com.shatteredpixel.shatteredpixeldungeon.levels.worlds.SpiderNestLevel.class) return depth == 20 ? new SpiderNestBossLevel() : null;
		}
		//rearranged, Re-ARranged PD's Rebel leader guards the labs, in place of Yog on floor 25 after a Labs world
		//satori, Satori PD's Author waits at the end of the Hallow with his three mazes, in place of Yog on floor 25 after a Hallow world
		if (world >= 0 && world < WORLDS.length && WORLDS[world] == com.shatteredpixel.shatteredpixeldungeon.levels.worlds.HallowLevel.class) {
			return depth == 25 ? new HallowBossLevel() : null;
		}
		if (world >= 0 && world < WORLDS.length && WORLDS[world] == LabsLevel.class) {
			return depth == 25 ? new LabsBossLevel() : null;
		}
		if (world < 0 || world >= LOGOS.length || !DEVOTED.equals(LOGOS[world])) return null;
		switch (depth) {
			case 5:  return new GardenBossLevel();
			case 10: return new ColdhouseBossLevel();
			case 15: return new ForgeBossLevel();
			case 20: return new CitadelBossLevel();
			case 25: return new VoidBossLevel();
			default: return null;
		}
	}

	/**
	 * Boss floors from mods that Onyx has played through. A newly ported boss level is only reachable in the
	 * sandbox (forced world, or the mod switched on alone with the floor skipped to) until it is added here,
	 * since a broken boss level could trap a normal run.
	 */
	private static boolean bossPlaytested( int world ){
		String logo = LOGOS[world];
		return DEVOTED.equals(logo) || REFORGED.equals(logo); //Abyssalnite's and Cursed's boss floors wait for Onyx to play them
	}

	/**
	 * The world whose mod supplies this boss floor's boss, or -1 for Shattered's own boss.
	 * If any shuffled floor of the region leading up to the boss was built in a world from a
	 * mod with ported bosses, that mod's boss guards the region.
	 */
	public static int bossWorldFor( int depth ){
		if (!Dungeon.bossLevel(depth)) return -1;
		if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on() && depth == 5) return -1; //lore, the Goo's story ends at Shattered's Goo
		for (int d = depth - 4; d < depth; d++) {
			if (!shuffles(d)) continue;
			int world = worldFor(d);
			if (modBossLevel(world, depth) != null && bossPlaytested(world)) return world;
		}
		return -1;
	}

	/**
	 * Shattered's bosses hand out the items a run needs to progress, the mask on floor 10 that
	 * picks a subclass and the crown on floor 20 that picks an armor ability. Mods' bosses drop
	 * their own things instead, so their boss floors call this when the boss falls.
	 */
	public static void dropProgressionItem( Level level ){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.branch != 0) return;

		com.shatteredpixel.shatteredpixeldungeon.items.Item item = null;
		if (Dungeon.depth == 10 && hero.subClass == com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.NONE) {
			item = new com.shatteredpixel.shatteredpixeldungeon.items.TengusMask();
		} else if (Dungeon.depth == 20 && hero.armorAbility == null) {
			item = new com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown();
		}
		if (item == null) return;

		//only ever one, however many times the floor is unsealed
		if (hero.belongings.getItem(item.getClass()) != null) return;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Heap heap : level.heaps.valueList()) {
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item i : heap.items) {
				if (i.getClass() == item.getClass()) return;
			}
		}
		com.shatteredpixel.shatteredpixeldungeon.items.Heap dropped = level.drop( item, hero.pos );
		if (dropped.sprite != null) dropped.sprite.drop(); //no sprite in the headless tests
	}

	/** Whether a sandbox run can force a world onto this floor. Boss floors and the last two floors keep their own levels. */
	public static boolean canForce( int depth ){
		return depth >= 1 && depth < 25 && depth % 5 != 0;
	}

	/** A world's name for menus, like "Astral Library". */
	public static String menuName( int world ){
		if (world < 0 || world >= WORLDS.length) return "";
		String name = world <= HALLS
				? Messages.get(WorldShuffle.class, "home_" + world)
				: Messages.get(WORLDS[world], "name");
		if (name.startsWith("the ")) name = name.substring(4);
		return name;
	}

	/** The mod a world comes from, for menus. */
	public static String modName( int world ){
		if (world < 0 || world >= WORLDS.length) return "";
		return world <= HALLS ? "Shattered Pixel Dungeon" : Messages.get(WORLDS[world], "mod");
	}

	/** The mods that worlds have been ported from, in the order they were added. */
	public static java.util.ArrayList<String> mods(){
		java.util.ArrayList<String> mods = new java.util.ArrayList<>();
		for (int w = HALLS + 1; w < WORLDS.length; w++){
			if (!mods.contains(modName(w))) mods.add(modName(w));
		}
		return mods;
	}

	/** The icon of the mod a world comes from, or null for Shattered's own. */
	public static String modLogo( int world ){
		return world >= 0 && world < LOGOS.length ? LOGOS[world] : null;
	}

	/** Whether a world's mod is left out of the roll, by the mods picked for the run or by the sandbox mod toggles. */
	private static boolean modOff( int w ){
		if (isBanned(modName(w))) return true;
		if (!Dungeon.chosenMods.isEmpty()) return !Dungeon.chosenMods.contains(modName(w));
		return Dungeon.sandboxOffMods.contains(modName(w));
	}

	// mods banned from the shuffle in the title screen's mods list, kept in the settings for every run

	private static final String KEY_BANNED = "banned_mods";
	private static java.util.LinkedHashSet<String> banned = null;

	private static java.util.LinkedHashSet<String> bannedSet(){
		if (banned == null) {
			banned = new java.util.LinkedHashSet<>();
			for (String m : com.shatteredpixel.shatteredpixeldungeon.SPDSettings.getString( KEY_BANNED, "", 20000 ).split( "\\|" )) {
				if (!m.isEmpty()) banned.add( m );
			}
		}
		return banned;
	}

	/** Whether a mod is banned, so none of its worlds come up in the shuffle. */
	public static boolean isBanned( String mod ){
		return bannedSet().contains( mod );
	}

	public static void toggleBanned( String mod ){
		if (!bannedSet().remove( mod )) bannedSet().add( mod );
		StringBuilder sb = new StringBuilder();
		for (String m : bannedSet()) sb.append( m ).append( '|' );
		com.shatteredpixel.shatteredpixeldungeon.SPDSettings.put( KEY_BANNED, sb.toString() );
	}

	public static int worldFor( int depth ){
		if (!shuffles(depth)) return homeWorld(depth);

		int home = homeWorld(depth);

		//worlds made for this region, except the home world itself. Worlds that fit any
		//region share one slot, so they don't crowd out the region's own worlds
		java.util.ArrayList<Integer> regional = new java.util.ArrayList<>();
		java.util.ArrayList<Integer> anywhere = new java.util.ArrayList<>();
		//a sandbox run can switch mods off, which leaves their worlds out of the roll
		boolean single = !Dungeon.chosenMods.isEmpty();
		boolean filtered = single || (Dungeon.sandbox && !Dungeon.sandboxOffMods.isEmpty());
		for (int w = 0; w < WORLDS.length; w++){
			if (w == home) continue;
			if (filtered && (w <= HALLS || modOff(w))) continue;
			//a mod banned from the title screen's mods list never shows up, the floor keeps its home world instead
			if (w > HALLS && isBanned(modName(w))) continue;
			if (REGIONS[w] == home) regional.add(w);
			else if (REGIONS[w] == ANY_REGION) anywhere.add(w);
		}
		//if the mods left on have nothing made for this stage, use any of their worlds
		if (filtered && regional.isEmpty() && anywhere.isEmpty()) {
			for (int w = HALLS + 1; w < WORLDS.length; w++){
				if (!modOff(w)) regional.add(w);
			}
		}

		Random.pushGenerator( Dungeon.seedForDepth(depth, 0) ^ SALT );
		int slots = regional.size() + (anywhere.isEmpty() ? 0 : 1);
		int world;
		if (slots == 0) {
			world = home;
		} else {
			int slot = Random.Int(slots);
			world = slot < regional.size() ? regional.get(slot) : anywhere.get(Random.Int(anywhere.size()));
		}
		Random.popGenerator();
		return world;
	}

	public static RegularLevel create( int world ){
		if (world < 0 || world >= WORLDS.length) world = SEWERS;
		return (RegularLevel) Reflection.newInstance(WORLDS[world]);
	}

	/** The world index of a level, or -1 if it isn't one of the shuffle's worlds. */
	public static int worldOf( Level level ){
		for (int i = 0; i < WORLDS.length; i++){
			if (WORLDS[i] == level.getClass()) return i;
		}
		return -1;
	}

	public static boolean isPortedWorld( Level level ){
		return level instanceof ModWorld;
	}

	//traps never get more dangerous than the actual depth allows. A deeper Shattered world
	//rolled on a shallow floor, or any ported world, uses the home world's trap list.
	private static RegularLevel trapSource( RegularLevel level ){
		if (Dungeon.branch != 0) return level;
		int home = homeWorld(Dungeon.depth);
		int world = worldOf(level);
		if (isPortedWorld(level) || world > home){
			return create(home);
		}
		return level;
	}

	public static Class<?>[] trapClasses( RegularLevel level ){
		Class<?>[] classes = trapSource(level).trapClasses();
		//Dragonic PD's lair adds its venom gas trap to the usual list
		if (level instanceof DragonLairLevel) {
			classes = java.util.Arrays.copyOf( classes, classes.length + 1 );
			classes[classes.length - 1] = com.shatteredpixel.shatteredpixeldungeon.levels.traps.VenomTrap.class;
		}
		//transformation, its worlds add the transformation trap
		if ("transformation".equals(modKey(level))) {
			classes = java.util.Arrays.copyOf( classes, classes.length + 1 );
			classes[classes.length - 1] = com.shatteredpixel.shatteredpixeldungeon.levels.traps.TransformationTrap.class;
		}
		//Community PD, its regrowth trap joins the caves and city trap lists
		if (communityRegrowth()) {
			classes = java.util.Arrays.copyOf( classes, classes.length + 1 );
			classes[classes.length - 1] = com.shatteredpixel.shatteredpixeldungeon.levels.traps.RegrowthTrap.class;
		}
		return classes;
	}

	public static float[] trapChances( RegularLevel level ){
		float[] chances = trapSource(level).trapChances();
		if (level instanceof DragonLairLevel) {
			chances = java.util.Arrays.copyOf( chances, chances.length + 1 );
			chances[chances.length - 1] = 4f;
		}
		if ("transformation".equals(modKey(level))) {
			chances = java.util.Arrays.copyOf( chances, chances.length + 1 );
			chances[chances.length - 1] = 1f;
		}
		if (communityRegrowth()) {
			chances = java.util.Arrays.copyOf( chances, chances.length + 1 );
			chances[chances.length - 1] = 1f;
		}
		return chances;
	}

	//Community PD put its regrowth trap on caves and city floors, as an uncommon trap
	private static boolean communityRegrowth(){
		return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CommunitySpawner.active()
				&& Dungeon.depth > 10 && Dungeon.depth < 20;
	}

	/** The floor's world name, like "The Astral Library", or null for Shattered's own worlds. */
	public static String worldName( Level level ){
		return isPortedWorld(level) ? Messages.get(level.getClass(), "name") : null;
	}

	/** Logs which world the hero has arrived in, when the floor is a ported world. */
	public static void announce( Level level ){
		if (Dungeon.branch != 0 || !isPortedWorld(level)) return;
		GLog.p(Messages.get(WorldShuffle.class, "arrive",
				Messages.get(level.getClass(), "name"), Messages.get(level.getClass(), "mod")));
	}

}
