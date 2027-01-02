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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.BlackMimicLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.Game;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.TimeZone;

public class Dungeon {

	//enum of items which have limited spawns, records how many have spawned
	//could all be their own separate numbers, but this allows iterating, much nicer for bundling/initializing.
	public static enum LimitedDrops {
		//from Ringed PD, the slime with a ring's old ring
		SLIME_RING,
		//from Fellow PD, the armed skeleton's cursed wand
		Skeleton_WAND,
		//from Magic Ling PD, the Shield Huntsman's drop and its necromancer drops
		HUNR_HP,
		NSR,
		WORM_HP,
		//from Magic Ling PD, the Cold Magic Rat's potions and the Skeleton Demon's dragon's breath
		ICERAT_HP,
		WISP_PHANTOM_FIRE,
		//from Magic Ling PD, the High Necromancer's scroll drops
		scrollDropCount,
		//from Shittened PD
		FOODCRATE,
		TWINGO_ALBUM,
		RAT_ALBUM,
		SYNTH_ALBUM,
		CHAIR_ALBUM,
		POP_ALBUM,
		NONSENSE_ALBUM,
		//limited world drops
		STRENGTH_POTIONS,
		UPGRADE_SCROLLS,
		MAGIC_UPGRADE_SCROLLS, //Matt Edition
		ARCANE_STYLI,
		ENCH_STONE,
		INT_STONE,
		TRINKET_CATA,
		LAB_ROOM, //actually a room, but logic is the same

		//Health potion sources
		//enemies
		SWARM_HP,
		NECRO_HP,
		BAT_HP,
		WARLOCK_HP,
		//Demon spawners are already limited in their spawnrate, no need to limit their health drops
		//alchemy
		COOKING_HP,
		BLANDFRUIT_SEED,

		//Other limited enemy drops
		SLIME_WEP,
		SKELE_WEP,
		THEIF_MISC,
		GUARD_ARM,
		SHAMAN_WAND,
		DM200_EQUIP,
		GOLEM_EQUIP,

		//containers
		VELVET_POUCH,
		SCROLL_HOLDER,
		POTION_BANDOLIER,
		MAGICAL_HOLSTER,

		//lore documents
		LORE_SEWERS,
		LORE_PRISON,
		LORE_CAVES,
		LORE_CITY,
		LORE_HALLS,

		//Experienced PD's bags and the items its bosses hand out
		CHEESY_CHEEST,
		ARMOR_KIT,
		DK_DROPS,
		DM_DROPS,
		TOME_OF_MASTERY,

		//Experienced PD
		OOF_DROP,
		//Pixel Spacebase
		SB_REPLICATOR_HP,
		SB_SIPHON_HP,
		SB_SCORPIO_HP,
		SB_MAKING_HP,
		SB_ALIEN_TECH,
		SB_ARMBAND,
		SB_AIR_TANK,
		SB_ORDNANCE_KIT,
		SB_UTILITY_KIT,
		SB_PLASMID_KIT,
		SB_BLASTER_HOLSTER,
		SB_GUARD_HP,
		SB_ALL_GEAR_UPGRADE,

		//Transformation PD, the roast lamb warlock's wands
		ROAST_LAMB_WAND,

		//rearranged, Re-ARranged PD's bullet belts, soldier weapons and medic healing potions
		BULLET_BELT,
		SOLDIER_WEP,
		MEDIC_HP,
		//summoning, Summoning PD's phantom gear and spectre rat drops
		PHANTOM_EQUIP,
		SPECTRE_RAT,
		//xun, Xun's PD's food pouch
		FOOD_POCKET,
		XUN_PARA_MISSILE,
		//expanded, Expanded SPD's soul pact room chance, saved up floor by floor
		EXPANDED_PACT_CHANCE,
		//fellow, Fellow PD's food bag
		FELLOW_FOOD_BAG;

		public int count = 0;

		//for items which can only be dropped once, should directly access count otherwise.
		public boolean dropped(){
			return count != 0;
		}
		public void drop(){
			count = 1;
		}

		public static void reset(){
			for (LimitedDrops lim : values()){
				lim.count = 0;
			}
		}

		public static void store( Bundle bundle ){
			for (LimitedDrops lim : values()){
				bundle.put(lim.name(), lim.count);
			}
		}

		public static void restore( Bundle bundle ){
			for (LimitedDrops lim : values()){
				if (bundle.contains(lim.name())){
					lim.count = bundle.getInt(lim.name());
				} else {
					lim.count = 0;
				}
				
			}
		}

	}

	public static int challenges;
	//Pixel Dungeon Reforged. 1 easy, 2 medium (the way Shattered plays), 3 hard, 4 impossible
	public static int difficulty = 2;
	//Pixel Dungeon Reforged's Randomizer challenge, see Randomizer for how the bits are laid out
	public static long randomizer;
	//Matt Edition, the Seven Sins mode
	public static int sins;
	public static float mobsToChampion;

	public static Hero hero;
	public static Level level;

	public static QuickSlot quickslot = new QuickSlot();
	
	public static int depth;
	//determines path the hero is on. Current uses:
	// 0 is the default path
	// 1 is for quest sub-floors
	public static final int BRANCH_NORMAL = 0;
	public static final int BRANCH_ARENA  = 2; //Experienced PD's arena, reached with a ticket
	public static final int BRANCH_BLACK  = 3; //Experienced PD's black mimic, reached with the black psyche chest

	public static int branch;

	//keeps track of what levels the game should try to load instead of creating fresh
	public static ArrayList<Integer> generatedLevels = new ArrayList<>();

	//Experienced PD boosters, set by its respawn and fire boosting spells
	public static float respawnBoost = 1f;
	//Transformation PD tower floors. The tower run mode is not here, so any floor can reach any other and tiles follow the level class.
	public static String towerTilesTexForLocation( int depth, int branch ){
		return null;
	}

	public static String towerWaterTexForLocation( int depth, int branch ){
		return null;
	}

	public static boolean towerTransitionAllowed( int fromDepth, int fromBranch, int toDepth, int toBranch ){
		return true;
	}

	public static boolean droneVison = true; //Transformation PD, the DM400's drones share their sight
	public static int vitalityPotionsUsed = 0; //Matt Edition's Potion of Vitality, each one used gives less
	public static int additionalMobs = 0;
	public static float fireDamage = 1f;
	//Experienced PD's cycle, 0 is the normal game, see mechanics/Cycles and goForNewCycle
	public static int cycle = 0;

	public static int gold;
	public static int energy;
	
	public static HashSet<Integer> chapters;

	//what the Experienced PD oof thief has taken from the hero
	public static ArrayList<Item> oofedItems = new ArrayList<>();

	public static SparseArray<ArrayList<Item>> droppedItems;

	//first variable is only assigned when game is started, second is updated every time game is saved
	public static int initialVersion;
	public static int version;

	public static boolean daily;
	public static boolean dailyReplay;
	public static String customSeedText = "";

	//sandbox runs are for playtesting. They never earn badges, rankings or remains.
	//set from the title screen before a run starts, then kept in the save
	public static boolean sandbox;

	//rearranged, Re-ARranged PD's spare bullets for guns, and whether its temple was cleared
	public static int bullet;
	public static boolean templeCompleted;

	//rearranged, one bullet belt for each set of five floors, like the mod
	public static boolean beltNeeded() {
		int leftThisSet = 1 - (LimitedDrops.BULLET_BELT.count - (depth / 5));
		if (leftThisSet <= 0) return false;
		int floorThisSet = (depth % 5);
		return com.watabou.utils.Random.Int(5 - floorThisSet) < leftThisSet;
	}

	//The mods a run's shuffled floors are built from, picked on the hero select screen (WndChooseMods).
	//Empty means every mod, the normal shuffle. Set before init(), so init() leaves it alone.
	//Older saves kept one name under single_mod, that is read into this set.
	public static HashSet<String> chosenMods = new HashSet<>();
	//the world every newly built floor is forced into during a sandbox run, or -1 to shuffle as normal
	public static int sandboxWorld = -1;
	/** A run made of boss floors only, see BossCrawl. Set by the title screen, so init leaves it alone. */
	public static boolean bossCrawl = false;
	//god mode for sandbox runs. The hero takes no damage, cannot die and never gets hungry
	public static boolean sandboxGod = true;

	public static boolean godMode(){
		return sandbox && sandboxGod;
	}

	//a level from a mod that is not part of a normal run, built in place of the next floor. See SpecialFloors.
	public static java.util.function.Supplier<Level> sandboxSpecial = null;

	//full sight for sandbox runs. The hero sees every part of the floor at once
	public static boolean sandboxSight = true;

	public static boolean seeAll(){
		return sandbox && sandboxSight;
	}

	//mods whose worlds are left out of the shuffle in a sandbox run, by mod name
	public static HashSet<String> sandboxOffMods = new HashSet<>();

	//mixed into every floor's seed in a sandbox run, so Ctrl+R can build the same floor again differently.
	//Changing it also re-rolls which world an unforced floor gets
	public static int sandboxSalt = 0;
	//a world for the very next floor built and no other, used by Ctrl+N. -1 for none
	public static int sandboxOnceWorld = -1;
	public static long seed;
	public static long lastPlayed;

	//we initialize the seed separately so that things like interlevelscene can access it early
	public static void initSeed(){
		if (daily) {
			//Ensures that daily seeds are not in the range of user-enterable seeds
			seed = SPDSettings.lastDaily() + DungeonSeed.TOTAL_SEEDS;
			DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
			format.setTimeZone(TimeZone.getTimeZone("UTC"));
			customSeedText = format.format(new Date(SPDSettings.lastDaily()));
		} else if (!SPDSettings.customSeed().isEmpty()){
			customSeedText = SPDSettings.customSeed();
			seed = DungeonSeed.convertFromText(customSeedText);
		} else {
			customSeedText = "";
			seed = DungeonSeed.randomSeed();
		}
	}
	
	public static void init() {

		initialVersion = version = Game.versionCode;
		challenges = SPDSettings.challenges();
		difficulty = SPDSettings.difficulty();
		sins = SPDSettings.sins();
		//a copy from GitHub plays plain Shattered until Yog is beaten, see ModsUnlock
		if (ModsUnlock.locked()) {
			challenges &= Challenges.SHATTERED_MASK;
			difficulty = 2;
			sins = 0;
		}
		mobsToChampion = 1;
		bullet = 0; //rearranged
		templeCompleted = false;
		Randomizer.initialize();

		Actor.clear();
		Actor.resetNextID();

		//offset seed slightly to avoid output patterns
		Random.pushGenerator( seed+1 );

			Scroll.initLabels();
			Potion.initColors();
			Ring.initGems();

			SpecialRoom.initForRun();
			SecretRoom.initForRun();
			com.shatteredpixel.shatteredpixeldungeon.levels.rooms.modifierunlocks.ModifierUnlockRoom.initForRun();

			Generator.fullReset();
			com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SuspiciousKey.initForRun(); //last, so it shifts no other roll

		Random.resetGenerators();
		
		Statistics.reset();
		MagicLingStats.reset();
		com.shatteredpixel.shatteredpixeldungeon.RBAHooks.reset(); //rebluearchive
		Notes.reset();

		quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;
		
		depth = 1;
		branch = 0;
		generatedLevels.clear();

		sandboxWorld = -1;
		BossCrawl.step = 0;
		sandboxGod = true;
		sandboxSight = true;
		sandboxOffMods.clear();
		sandboxSalt = 0;
		sandboxOnceWorld = -1;
		com.shatteredpixel.shatteredpixeldungeon.windows.WndSongs.clearChoice();

		gold = 0;
		energy = 0;

		respawnBoost = 1f;
		vitalityPotionsUsed = 0;
		droneVison = true;
		additionalMobs = 0;
		fireDamage = 1f;
		cycle = 0;

		droppedItems = new SparseArray<>();
		oofedItems = new ArrayList<>();

		LimitedDrops.reset();
		
		chapters = new HashSet<>();
		
		Ghost.Quest.reset();
		Wandmaker.Quest.reset();
		Blacksmith.Quest.reset();
		Imp.Quest.reset();
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.FriendlyThief.Quest.reset();
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.reset();
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BountyHunter.Quest.reset();
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MysteryMerchant.Stats.reset(); //deranged

		hero = new Hero();
		hero.live();
		
		Badges.reset();
		
		GamesInProgress.selectedClass.initHero( hero );
		GameModes.applyStartKits( hero ); //custom pd starting kits
		EspdModes.onStart( hero ); //espd easy options
		DeisticPD.onStart( hero ); //deistic races
		SmallModes.applyStartKits( hero ); //modded pd test kit
		SmallModes.reset(); //speedrun pd timer
		LoreGoo.initHero( hero ); //lore, the hero becomes the Goo
		SmashedSouls.applyToHero( hero ); //smashed, the abilities the wallet has bought
		TrapDungeon.reset(); //trap dungeon, trap skill
		ElementalPD.onStart( hero ); //elemental, dew vial and flasks
		SurvivalPD.onStart( hero ); //survival, frying pan and tinder
		CloverPD.onStart( hero ); //clover, Forgetful
		SerenityPD.onStart( hero ); //serenity, Hardier Heroes
		RemixedLayout.onStart( hero ); //reremixed, the run starts in the town
		TooCruel.postInit( hero ); //toocruel
	}

	public static boolean isSinActive( int sinMask ){
		return (sins & sinMask) != 0;
	}

	public static boolean isChallenged( int mask ) {
		return (challenges & mask) != 0;
	}

	//summoning, Summoning PD's conducts and game modes are not here, so its checks are always off
	public static boolean isChallenged( Conducts.Conduct conduct ) {
		return false;
	}
	public enum GameMode { NORMAL, SMALL, BIGGER, CAVES, GAUNTLET, EXPLORE, LOL, NO_SOU, NO_EXP, HELL, DIFFICULT, REALTIME, CHAOS }
	public static GameMode mode = GameMode.NORMAL;

	public static boolean levelHasBeenGenerated(int depth, int branch){
		return generatedLevels.contains(depth + 1000*branch);
	}
	
	public static Level newLevel() {

		if (hero != null) com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onNewFloor(hero); //transformation, Usury and Treasure Sense
		Dungeon.level = null;
		Actor.clear();
		
		Level level;
		//a world picked for this one floor wins over the forced world, and is used up by it
		int forcedWorld = sandbox ? (sandboxOnceWorld != -1 ? sandboxOnceWorld : sandboxWorld) : -1;
		sandboxOnceWorld = -1;
		Level crawl = bossCrawl && branch == 0 ? BossCrawl.build(depth) : null;
		//the boss crawl's town has a side door to the hotel, which travels the way the sandbox does
		//tower, a tower defense run is only its chosen arena, see TowerDefense
		Level towers = TowerDefense.active && branch == 0 ? TowerDefense.build() : null;
		if (towers != null) {
			level = towers;
		} else if ((sandbox || bossCrawl) && sandboxSpecial != null) {
			level = sandboxSpecial.get();
			sandboxSpecial = null;
		} else if (branch == 0 && ButteredArena.builds(depth)) {
			//buttered, the arena on floor 1 and its shops
			level = ButteredArena.level(depth);
		} else if (branch == 0 && RemixedLayout.builds(depth)) {
			//reremixed, the town on floor 0 and the true amulet's floor 27
			level = RemixedLayout.level(depth);
		} else if (branch == 0 && WuWuWu.skipsBoss(depth)) {
			//zoidberg, a boss floor that rolled a plain floor instead
			level = WuWuWu.plainFloor(depth);
		} else if (crawl != null) {
			level = crawl;
		} else if (branch == 0 && GreedyHardBosses.builds(depth)) {
			//greedy, a hard boss arena picked in the Game modes window, in place of this floor's boss
			level = GreedyHardBosses.level(depth);
		} else if (branch == 0 && sandbox && forcedWorld != -1 && WorldShuffle.canForce(depth)) {
			level = WorldShuffle.create(forcedWorld);
		} else if (branch == 0 && sandbox && WorldShuffle.modBossLevel(forcedWorld, depth) != null) {
			//a forced world from a mod with its own bosses brings that mod's boss floor too
			level = WorldShuffle.modBossLevel(forcedWorld, depth);
		} else if (branch == 0 && WorldShuffle.bossWorldFor(depth) != -1) {
			//a region that led through a world from a mod with its own bosses ends in that mod's boss
			level = WorldShuffle.modBossLevel(WorldShuffle.bossWorldFor(depth), depth);
		} else if (branch == 0 && com.shatteredpixel.shatteredpixeldungeon.levels.PuzzleFloors.builds(depth)) {
			//prismatic, one of Prismatic PD's hand made puzzle floors instead of this floor's world
			level = com.shatteredpixel.shatteredpixeldungeon.levels.PuzzleFloors.level(depth);
		} else if (branch == 0 && WorldShuffle.shuffles(depth)) {
			//every floor a new world, see WorldShuffle
			level = WorldShuffle.create(WorldShuffle.worldFor(depth));
		} else if (branch == 0) {
			switch (depth) {
				case 1:
				case 2:
				case 3:
				case 4:
					level = new SewerLevel();
					break;
				case 5:
					level = new SewerBossLevel();
					break;
				case 6:
				case 7:
				case 8:
				case 9:
					level = new PrisonLevel();
					break;
				case 10:
					level = new PrisonBossLevel();
					break;
				case 11:
				case 12:
				case 13:
				case 14:
					level = new CavesLevel();
					break;
				case 15:
					level = new CavesBossLevel();
					break;
				case 16:
				case 17:
				case 18:
				case 19:
					level = new CityLevel();
					break;
				case 20:
					level = new CityBossLevel();
					break;
				case 21:
				case 22:
				case 23:
				case 24:
					level = new HallsLevel();
					break;
				case 25:
					level = new HallsBossLevel();
					break;
				case 26:
					level = new LastLevel();
					break;
				default:
					level = new DeadEndLevel();
			}
		} else if (branch == 1) {
			switch (depth) {
				case 11:
				case 12:
				case 13:
				case 14:
					level = new MiningLevel();
					break;
				case 16:
				case 17:
				case 18:
				case 19:
					level = new VaultLevel();
					break;
				default:
					level = new DeadEndLevel();
			}
		} else if (branch == BRANCH_BLACK) {
			level = depth == 27 ? new BlackMimicLevel() : new DeadEndLevel();
		} else if (branch == BRANCH_ARENA) {
			//branch 2 also holds Matt Edition's Thieves Guild (floors 8 and 9) and Ice Caves (floors 14 to 18)
			if (depth == 28) {
				level = new ArenaLevel();
			} else if (depth == 8 || depth == 9) {
				level = new com.shatteredpixel.shatteredpixeldungeon.levels.ThievesGuildLevel();
			} else if (depth >= 14 && depth <= 18) {
				level = new com.shatteredpixel.shatteredpixeldungeon.levels.MattIceCavesLevel();
			} else {
				level = new DeadEndLevel();
			}
		} else if (branch == 4 && (depth == 10 || depth == 11 || depth == 13)) {
			//magicling, the Diamond Knight's portal leads to its mimic maze
			level = new com.shatteredpixel.shatteredpixeldungeon.levels.minilevels.MiniChestMazeLevel();
		} else {
			level = new DeadEndLevel();
		}

		//dead end levels get cleared, don't count as generated
		if (!(level instanceof DeadEndLevel)){
			//this assumes that we will never have a depth value outside the range 0 to 999
			// or -500 to 499, etc.
			if (!generatedLevels.contains(depth + 1000*branch)) {
				generatedLevels.add(depth + 1000 * branch);
			}

			if (depth > Statistics.deepestFloor && branch == 0) {
				Statistics.deepestFloor = depth;
				if (!sandbox) Badges.validateTowerHeroUnlocks( depth ); //tower

				if (Statistics.qualifiedForNoKilling) {
					Statistics.completedWithNoKilling = true;
				} else {
					Statistics.completedWithNoKilling = false;
				}
			}
		}

		Statistics.qualifiedForBossRemainsBadge = false;
		
		level.create();
		com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.afterNewLevel(); //expanded, soul pact room chance
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ElementalTalents.onNewFloor( hero ); //elemental, Fluid Moves

		if (branch == 0) Statistics.qualifiedForNoKilling = !bossLevel();
		Statistics.qualifiedForBossChallengeBadge = false;

		//Reforged's Mechanical Goggles, the Artificer sees monsters for a moment on arriving on a new floor
		if (hero != null && hero.pointsInTalent(Talent.MECHANICAL_GOGGLES) == 3) {
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( hero, MindVision.class, 0.0f );
		}

		return level;
	}
	
	public static void resetLevel() {
		
		Actor.clear();
		
		level.reset();
		switchLevel( level, level.entrance() );
	}

	public static long seedCurDepth(){
		return seedForDepth(depth, branch);
	}

	public static long seedForDepth(int depth, int branch){
		int lookAhead = depth;
		lookAhead += 30*branch; //Assumes depth is always 1-30, and branch is always 0 or higher

		Random.pushGenerator( seed );

			for (int i = 0; i < lookAhead; i ++) {
				Random.Long(); //we don't care about these values, just need to go through them
			}
			long result = Random.Long();

		Random.popGenerator();
		return sandbox ? result ^ (sandboxSalt * 0x9E3779B97F4A7C15L) : result;
	}
	
	public static boolean shopOnLevel() {
		return depth == 6 || depth == 11 || depth == 16 || EspdModes.moreShops(); //espd more shops
	}
	
	//summoning, Summoning PD can change the chapter length, here it is always 5
	public static int chapterSize(){ return 5; }
	public static int chapterNumber(){ return Math.max(depth / 5, 0); }
	public static int scaledDepth(){ return depth; }

	public static boolean bossLevel() {
		return bossLevel( depth );
	}
	
	public static boolean bossLevel( int depth ) {
		return depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth == 25;
	}

	//value used for scaling of damage values and other effects.
	//is usually the dungeon depth, but can be set to 26 when ascending
	public static int scalingDepth(){
		if (Dungeon.hero != null && Dungeon.hero.buff(AscensionChallenge.class) != null){
			return 26 + TooCruel.depthBonus(); //toocruel, Deeper Danger
		} else {
			return depth + TooCruel.depthBonus(); //toocruel
		}
	}

	public static boolean interfloorTeleportAllowed(){
		if (TooCruel.blockInterfloor()) return false; //toocruel, Crumbled Stairs
		return !(Dungeon.branch == BRANCH_ARENA || Dungeon.branch == BRANCH_BLACK
				|| Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.ThievesGuildLevel
				|| Dungeon.level.locked
				|| Dungeon.level instanceof MiningLevel || Dungeon.level instanceof VaultLevel
				|| (Dungeon.hero != null && Dungeon.hero.belongings.getItem(Amulet.class) != null));
	}
	
	public static void switchLevel( final Level level, int pos ) {

		//Position of -2 specifically means trying to place the hero the exit
		if (pos == -2){
			LevelTransition t = level.getTransition(LevelTransition.Type.REGULAR_EXIT);
			if (t != null) pos = t.cell();
		}

		//Place hero at the entrance if they are out of the map (often used for pos = -1)
		// or if they are in invalid terrain terrain (except in the mining level, where that happens normally)
		if (pos < 0 || pos >= level.length() || level.invalidHeroPos(pos)){
			pos = level.getTransition(null).cell();
		}
		
		PathFinder.setMapSize(level.width(), level.height());

		//Pixel Dungeon Reforged's Half Ripper. Leaving its floor without it, in a way it did not follow, fails the quest
		if (Dungeon.depth != com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.depth()
				&& com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.started()
				&& !com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.completed()
				&& !com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.failed()) {
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.abandon();
		}

		Dungeon.level = level;
		hero.pos = pos;

		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.spawn(level);
		SmallModes.onArrive(depth); //speedrun pd splits
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.checkNeedToKill();

		if (hero.buff(AscensionChallenge.class) != null){
			hero.buff(AscensionChallenge.class).onLevelSwitch();
		}

		Mob.restoreAllies( level, pos );

		Actor.init();

		level.addRespawner();
		
		for(Mob m : level.mobs){
			if (m.pos == hero.pos && !Char.hasProp(m, Char.Property.IMMOVABLE)){
				//displace mob
				for(int i : PathFinder.NEIGHBOURS8){
					if (Actor.findChar(m.pos+i) == null && level.passable[m.pos + i]){
						m.pos += i;
						break;
					}
				}
			}
		}
		
		Light light = hero.buff( Light.class );
		hero.viewDistance = light == null ? level.viewDistance : Math.max( Light.DISTANCE, level.viewDistance );
		hero.viewDistance += com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunHeroes.viewBonus(hero); //xun, the Explorer sees a tile further
		hero.viewDistance = MusicImplant.viewDistance(hero, hero.viewDistance); //musicimplant, light sources and sight perks
		
		hero.curAction = hero.lastAction = null;
		TooCruel.switchLevel( hero ); //toocruel
		WuWuWu.topUpGold(); //zoidberg

		observe();
		try {
			saveAll();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
			/*This only catches IO errors. Yes, this means things can go wrong, and they can go wrong catastrophically.
			But when they do the user will get a nice 'report this issue' dialogue, and I can fix the bug.*/
		}
	}

	public static void dropToChasm( Item item ) {
		int depth = GameModes.nextDepth(Dungeon.depth);
		ArrayList<Item> dropped = Dungeon.droppedItems.get( depth );
		if (dropped == null) {
			Dungeon.droppedItems.put( depth, dropped = new ArrayList<>() );
		}
		dropped.add( item );
	}

	public static boolean posNeeded() {
		//2 POS each floor set
		int posLeftThisSet = 2 - (LimitedDrops.STRENGTH_POTIONS.count - (depth / 5) * 2);
		if (posLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);

		//pos drops every two floors, (numbers 1-2, and 3-4) with a 50% chance for the earlier one each time.
		int targetPOSLeft = 2 - floorThisSet/2;
		if (floorThisSet % 2 == 1 && Random.Int(2) == 0) targetPOSLeft --;

		return targetPOSLeft < posLeftThisSet;

	}
	
	public static boolean souNeeded() {
		int souLeftThisSet;
		//3 SOU each floor set
		souLeftThisSet = 3 - (LimitedDrops.UPGRADE_SCROLLS.count - (depth / 5) * 3);
		if (souLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < souLeftThisSet;
	}
	
	//Matt Edition, 2 scrolls of magic upgrade each floor set, limited like the scroll of upgrade
	public static boolean msouNeeded() {
		int left = 2 - (LimitedDrops.MAGIC_UPGRADE_SCROLLS.count - (depth / 5) * 2);
		if (left <= 0) return false;

		int floorThisSet = (depth % 5);
		return Random.Int(5 - floorThisSet) < left;
	}

	public static boolean asNeeded() {
		//1 AS each floor set
		int asLeftThisSet = 1 - (LimitedDrops.ARCANE_STYLI.count - (depth / 5));
		if (asLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < asLeftThisSet;
	}

	public static boolean enchStoneNeeded(){
		//1 enchantment stone, spawns on chapter 2 or 3
		if (!LimitedDrops.ENCH_STONE.dropped()){
			int region = 1+depth/5;
			if (region > 1){
				int floorsVisited = depth - 5;
				if (floorsVisited > 4) floorsVisited--; //skip floor 10
				return Random.Int(9-floorsVisited) == 0; //1/8 chance each floor
			}
		}
		return false;
	}

	public static boolean intStoneNeeded(){
		//one stone on floors 1-3
		return depth < 5 && !LimitedDrops.INT_STONE.dropped() && Random.Int(4-depth) == 0;
	}

	public static boolean trinketCataNeeded(){
		//one trinket catalyst on floors 1-3
		return depth < 5 && !LimitedDrops.TRINKET_CATA.dropped() && Random.Int(4-depth) == 0
				&& !Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.TRINKET_MADNESS);
	}

	public static boolean labRoomNeeded(){
		//one laboratory each floor set, in floor 3 or 4, 1/2 chance each floor
		int region = 1+depth/5;
		if (region > LimitedDrops.LAB_ROOM.count){
			int floorThisRegion = depth%5;
			if (floorThisRegion >= 4 || (floorThisRegion == 3 && Random.Int(2) == 0)){
				return true;
			}
		}
		return false;
	}

	private static final String INIT_VER	= "init_ver";
	public  static final String VERSION		= "version";
	private static final String SEED		= "seed";
	private static final String CUSTOM_SEED	= "custom_seed";
	private static final String DAILY	    = "daily";
	private static final String DAILY_REPLAY= "daily_replay";
	private static final String SANDBOX     = "sandbox";
	private static final String SANDBOX_WORLD = "sandbox_world";
	private static final String SANDBOX_GOD = "sandbox_god";
	private static final String SANDBOX_SIGHT = "sandbox_sight";
	private static final String SANDBOX_OFF_MODS = "sandbox_off_mods";
	private static final String SANDBOX_SALT = "sandbox_salt";
	private static final String SINGLE_MOD = "single_mod";
	private static final String CHOSEN_MODS = "chosen_mods";
	private static final String LAST_PLAYED = "last_played";
	private static final String CHALLENGES	= "challenges";
	private static final String DIFFICULTY	= "difficulty";
	private static final String RANDOMIZER	= "randomizer";
	private static final String SINS		= "sins";
	private static final String MOBS_TO_CHAMPION	= "mobs_to_champion";
	private static final String HERO		= "hero";
	private static final String DEPTH		= "depth";
	private static final String BRANCH		= "branch";
	private static final String GENERATED_LEVELS    = "generated_levels";
	private static final String GOLD		= "gold";
	private static final String ENERGY		= "energy";
	private static final String DROPPED     = "dropped%d";
	private static final String LEVEL		= "level";
	private static final String LIMDROPS    = "limited_drops";
	private static final String CHAPTERS	= "chapters";
	private static final String QUESTS		= "quests";
	private static final String BADGES		= "badges";
	
	public static void saveGame( int save ) {
		try {
			Bundle bundle = new Bundle();

			bundle.put( INIT_VER, initialVersion );
			bundle.put( VERSION, version = Game.versionCode );
			bundle.put( SEED, seed );
			bundle.put( CUSTOM_SEED, customSeedText );
			bundle.put( DAILY, daily );
			bundle.put( DAILY_REPLAY, dailyReplay );
			bundle.put( SANDBOX, sandbox );
			bundle.put( "bullet", bullet ); //rearranged
			bundle.put( "templeCompleted", templeCompleted );
			bundle.put( SANDBOX_WORLD, sandboxWorld );
			bundle.put( "boss_crawl", bossCrawl );
			bundle.put( "boss_crawl_step", BossCrawl.step );
			bundle.put( "boss_crawl_difficulty", BossCrawl.difficulty );
			TowerDefense.store( bundle ); //tower
			bundle.put( SANDBOX_GOD, sandboxGod );
			bundle.put( SANDBOX_SIGHT, sandboxSight );
			bundle.put( SANDBOX_OFF_MODS, sandboxOffMods.toArray(new String[0]) );
			bundle.put( SANDBOX_SALT, sandboxSalt );
			bundle.put( CHOSEN_MODS, chosenMods.toArray(new String[0]) );
			GameModes.store( bundle );
			bundle.put( LAST_PLAYED, lastPlayed = Game.realTime);
			bundle.put( CHALLENGES, challenges );
			bundle.put( DIFFICULTY, difficulty );
			bundle.put( RANDOMIZER, randomizer );
			bundle.put( SINS, sins );
			bundle.put( MOBS_TO_CHAMPION, mobsToChampion );
			bundle.put( HERO, hero );
			bundle.put( DEPTH, depth );
			bundle.put( BRANCH, branch );

			bundle.put( GOLD, gold );
			bundle.put( "respawnboost", respawnBoost );
			bundle.put( "vitalitypotions", vitalityPotionsUsed );
			bundle.put( "dronevison", droneVison );
			bundle.put( "additionalmobs", additionalMobs );
			bundle.put( "firedamage", fireDamage );
			if (cycle > 0) bundle.put( "cycle", cycle );
			bundle.put( ENERGY, energy );

			for (int d : droppedItems.keyArray()) {
				bundle.put(Messages.format(DROPPED, d), droppedItems.get(d));
			}

			bundle.put( "oofeditems", oofedItems );

			quickslot.storePlaceholders( bundle );

			Bundle limDrops = new Bundle();
			LimitedDrops.store( limDrops );
			bundle.put ( LIMDROPS, limDrops );
			
			int count = 0;
			int ids[] = new int[chapters.size()];
			for (Integer id : chapters) {
				ids[count++] = id;
			}
			bundle.put( CHAPTERS, ids );
			
			Bundle quests = new Bundle();
			Ghost		.Quest.storeInBundle( quests );
			Wandmaker	.Quest.storeInBundle( quests );
			Blacksmith	.Quest.storeInBundle( quests );
			Imp			.Quest.storeInBundle( quests );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.FriendlyThief.Quest.storeInBundle( quests );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.storeInBundle( quests );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BountyHunter.Quest.storeInBundle( quests );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MysteryMerchant.Stats.storeInBundle( quests ); //deranged
			bundle.put( QUESTS, quests );
			
			SpecialRoom.storeRoomsInBundle( bundle );
			SecretRoom.storeRoomsInBundle( bundle );
			com.shatteredpixel.shatteredpixeldungeon.levels.rooms.modifierunlocks.ModifierUnlockRoom.storeRoomsInBundle( bundle );
			
			Statistics.storeInBundle( bundle );
			MagicLingStats.storeInBundle( bundle );
			RBAShims.store( bundle ); //rebluearchive
			Notes.storeInBundle( bundle );
			Generator.storeInBundle( bundle );

			int[] bundleArr = new int[generatedLevels.size()];
			for (int i = 0; i < generatedLevels.size(); i++){
				bundleArr[i] = generatedLevels.get(i);
			}
			bundle.put( GENERATED_LEVELS, bundleArr);
			
			Scroll.save( bundle );
			Potion.save( bundle );
			Ring.save( bundle );

			Actor.storeNextID( bundle );
			
			Bundle badges = new Bundle();
			Badges.saveLocal( badges );
			bundle.put( BADGES, badges );
			
			FileUtils.bundleToFile( GamesInProgress.gameFile(save), bundle);
			
		} catch (IOException e) {
			GamesInProgress.setUnknown( save );
			ShatteredPixelDungeon.reportException(e);
		}
	}
	
	public static void saveLevel( int save ) throws IOException {
		Bundle bundle = new Bundle();
		bundle.put( LEVEL, level );
		
		FileUtils.bundleToFile(GamesInProgress.depthFile( save, depth, branch ), bundle);
	}
	
	public static void saveAll() throws IOException {
		if (hero != null && (hero.isAlive() || WndResurrect.instance != null)) {
			
			Actor.fixTime();
			updateLevelExplored();
			saveGame( GamesInProgress.curSlot );
			saveLevel( GamesInProgress.curSlot );

			GamesInProgress.set( GamesInProgress.curSlot );

		}
	}
	
	public static void loadGame( int save ) throws IOException {
		loadGame( save, true );
	}
	
	public static void loadGame( int save, boolean fullLoad ) throws IOException {
		
		Bundle bundle = FileUtils.bundleFromFile( GamesInProgress.gameFile( save ) );

		initialVersion = bundle.getInt( INIT_VER );
		version = bundle.getInt( VERSION );

		seed = bundle.contains( SEED ) ? bundle.getLong( SEED ) : DungeonSeed.randomSeed();
		customSeedText = bundle.getString( CUSTOM_SEED );
		daily = bundle.getBoolean( DAILY );
		dailyReplay = bundle.getBoolean( DAILY_REPLAY );
		sandbox = bundle.getBoolean( SANDBOX );
		bullet = bundle.getInt( "bullet" ); //rearranged
		templeCompleted = bundle.getBoolean( "templeCompleted" );
		sandboxWorld = bundle.contains( SANDBOX_WORLD ) ? bundle.getInt( SANDBOX_WORLD ) : -1;
		bossCrawl = bundle.getBoolean( "boss_crawl" );
		BossCrawl.step = bundle.getInt( "boss_crawl_step" );
		//runs saved before the difficulty picker went through every boss
		BossCrawl.difficulty = bundle.contains( "boss_crawl_difficulty" ) ? bundle.getInt( "boss_crawl_difficulty" ) : 4;
		TowerDefense.restore( bundle ); //tower
		sandboxGod = !bundle.contains( SANDBOX_GOD ) || bundle.getBoolean( SANDBOX_GOD );
		sandboxSight = !bundle.contains( SANDBOX_SIGHT ) || bundle.getBoolean( SANDBOX_SIGHT );
		sandboxSalt = bundle.contains( SANDBOX_SALT ) ? bundle.getInt( SANDBOX_SALT ) : 0;
		sandboxOnceWorld = -1;
		GameModes.restore( bundle );
		chosenMods.clear();
		if (bundle.contains( CHOSEN_MODS )) {
			chosenMods.addAll( java.util.Arrays.asList( bundle.getStringArray( CHOSEN_MODS ) ) );
		} else if (bundle.contains( SINGLE_MOD ) && !bundle.getString( SINGLE_MOD ).isEmpty()) {
			chosenMods.add( bundle.getString( SINGLE_MOD ) );
		}
		sandboxOffMods.clear();
		if (bundle.contains( SANDBOX_OFF_MODS )) {
			sandboxOffMods.addAll( java.util.Arrays.asList( bundle.getStringArray( SANDBOX_OFF_MODS ) ) );
		}

		Actor.clear();
		Actor.restoreNextID( bundle );

		quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;

		Dungeon.challenges = bundle.getInt( CHALLENGES );
		Dungeon.difficulty = bundle.contains( DIFFICULTY ) ? bundle.getInt( DIFFICULTY ) : 2;
		Dungeon.randomizer = bundle.contains( RANDOMIZER ) ? bundle.getLong( RANDOMIZER ) : 0L;
		Dungeon.sins = bundle.contains( SINS ) ? bundle.getInt( SINS ) : 0;
		Dungeon.mobsToChampion = bundle.getFloat( MOBS_TO_CHAMPION );
		
		Dungeon.level = null;
		Dungeon.depth = -1;
		
		Scroll.restore( bundle );
		Potion.restore( bundle );
		Ring.restore( bundle );

		quickslot.restorePlaceholders( bundle );
		
		if (fullLoad) {
			
			LimitedDrops.restore( bundle.getBundle(LIMDROPS) );

			chapters = new HashSet<>();
			int ids[] = bundle.getIntArray( CHAPTERS );
			if (ids != null) {
				for (int id : ids) {
					chapters.add( id );
				}
			}
			
			Bundle quests = bundle.getBundle( QUESTS );
			if (!quests.isNull()) {
				Ghost.Quest.restoreFromBundle( quests );
				Wandmaker.Quest.restoreFromBundle( quests );
				Blacksmith.Quest.restoreFromBundle( quests );
				Imp.Quest.restoreFromBundle( quests );
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.FriendlyThief.Quest.restoreFromBundle( quests );
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.restoreFromBundle( quests );
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BountyHunter.Quest.restoreFromBundle( quests );
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MysteryMerchant.Stats.restoreFromBundle( quests ); //deranged
			} else {
				Ghost.Quest.reset();
				Wandmaker.Quest.reset();
				Blacksmith.Quest.reset();
				Imp.Quest.reset();
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.FriendlyThief.Quest.reset();
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.reset();
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BountyHunter.Quest.reset();
			}
			
			SpecialRoom.restoreRoomsFromBundle(bundle);
			SecretRoom.restoreRoomsFromBundle(bundle);
			com.shatteredpixel.shatteredpixeldungeon.levels.rooms.modifierunlocks.ModifierUnlockRoom.restoreRoomsFromBundle(bundle);

			generatedLevels.clear();
			for (int i : bundle.getIntArray(GENERATED_LEVELS)){
				generatedLevels.add(i);
			}

			oofedItems = new ArrayList<>();
			if (bundle.contains( "oofeditems" )) {
				for (Bundlable b : bundle.getCollection( "oofeditems" )) oofedItems.add( (Item)b );
			}

			droppedItems = new SparseArray<>();
			for (int i=1; i <= 26; i++) {

				//dropped items
				ArrayList<Item> items = new ArrayList<>();
				if (bundle.contains(Messages.format( DROPPED, i )))
					for (Bundlable b : bundle.getCollection( Messages.format( DROPPED, i ) ) ) {
						items.add( (Item)b );
					}
				if (!items.isEmpty()) {
					droppedItems.put( i, items );
				}

			}
		}
		
		Bundle badges = bundle.getBundle(BADGES);
		if (!badges.isNull()) {
			Badges.loadLocal( badges );
		} else {
			Badges.reset();
		}
		
		Notes.restoreFromBundle( bundle );
		
		hero = null;
		hero = (Hero)bundle.get( HERO );
		
		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );

		gold = bundle.getInt( GOLD );
		respawnBoost = bundle.contains( "respawnboost" ) ? bundle.getFloat( "respawnboost" ) : 1f;
		vitalityPotionsUsed = bundle.contains( "vitalitypotions" ) ? bundle.getInt( "vitalitypotions" ) : 0;
		droneVison = bundle.contains( "dronevison" ) ? bundle.getBoolean( "dronevison" ) : true;
		additionalMobs = bundle.getInt( "additionalmobs" );
		fireDamage = bundle.contains( "firedamage" ) ? bundle.getFloat( "firedamage" ) : 1f;
		cycle = bundle.contains( "cycle" ) ? bundle.getInt( "cycle" ) : 0;
		energy = bundle.getInt( ENERGY );

		Statistics.restoreFromBundle( bundle );
		MagicLingStats.restoreFromBundle( bundle );
		RBAShims.restore( bundle ); //rebluearchive
		Generator.restoreFromBundle( bundle );

	}
	
	public static Level loadLevel( int save ) throws IOException {
		
		Dungeon.level = null;
		Actor.clear();

		Bundle bundle = FileUtils.bundleFromFile( GamesInProgress.depthFile( save, depth, branch ));

		Level level = (Level)bundle.get( LEVEL );

		if (level == null){
			throw new IOException();
		} else {
			return level;
		}
	}
	
	public static void deleteGame( int save, boolean deleteLevels ) {

		if (deleteLevels) {
			String folder = GamesInProgress.gameFolder(save);
			for (String file : FileUtils.filesInDir(folder)){
				if (file.contains("depth")){
					FileUtils.deleteFile(folder + "/" + file);
				}
			}
		}

		FileUtils.overwriteFile(GamesInProgress.gameFile(save), 1);
		
		GamesInProgress.delete( save );
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.depth = bundle.getInt( DEPTH );
		info.version = bundle.getInt( VERSION );
		info.challenges = bundle.getInt( CHALLENGES );
		info.difficulty = bundle.contains( DIFFICULTY ) ? bundle.getInt( DIFFICULTY ) : 2;
		info.sins = bundle.contains( SINS ) ? bundle.getInt( SINS ) : 0;
		info.seed = bundle.getLong( SEED );
		info.customSeed = bundle.getString( CUSTOM_SEED );
		info.daily = bundle.getBoolean( DAILY );
		info.dailyReplay = bundle.getBoolean( DAILY_REPLAY );
		info.sandbox = bundle.getBoolean( SANDBOX );
		info.lastPlayed = bundle.getLong( LAST_PLAYED );

		Hero.preview( info, bundle.getBundle( HERO ) );
		Statistics.preview( info, bundle );
	}
	
	//Experienced PD's New Game Plus. The hero keeps everything and walks the dungeon again from floor 1
	//with every enemy stronger, see mechanics/Cycles. Quests and one time drops come back.
	public static void goForNewCycle(){
		if (cycle >= com.shatteredpixel.shatteredpixeldungeon.mechanics.Cycles.MAX_CYCLE) return;
		Statistics.deepestFloor = 0;
		depth = 0;
		branch = 0;
		if (cycle < 2) {
			Ghost.Quest.reset();
			Wandmaker.Quest.reset();
		}
		Blacksmith.Quest.reset();
		Imp.Quest.reset();
		droppedItems = new SparseArray<>();
		for (LimitedDrops a : LimitedDrops.values()) {
			if (!a.name().equals("BBAT") && a != LimitedDrops.CHEESY_CHEEST) a.count = 0;
		}
		Notes.reset();
		cycle++;
		SpecialRoom.initForRun();
		SecretRoom.initForRun();
		com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SuspiciousKey.initForRun();
		Generator.generalReset();
		generatedLevels.clear();
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.curTransition = new LevelTransition(Dungeon.level, -1, LevelTransition.Type.REGULAR_EXIT, 1, Dungeon.branch, null);
		com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode = com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.DESCEND;
		Game.switchScene( com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.class );
	}

	//true when the Endless Cycles challenge is on
	public static boolean cyclesOn(){
		return isChallenged( Challenges.ENDLESS_CYCLES );
	}

	//Chancel PD, plays a sound quieter the further it is from the hero
	public static void playAt( Object id, int pos ) {
		if (level == null || hero == null) return;
		float volume = 1 - level.trueDistance( pos, hero.pos ) / 15f;
		if (volume > 0) com.watabou.noosa.audio.Sample.INSTANCE.play( id, volume );
	}

	public static void fail( Object cause ) {
		if (WndResurrect.instance == null) {
			updateLevelExplored();
			Statistics.gameWon = false;
			Rankings.INSTANCE.submit( false, cause );
		}
	}
	
	public static void win( Object cause ) {
		win( cause, false );
	}

	public static void win( Object cause, boolean saul ) {

		updateLevelExplored();
		Statistics.gameWon = true;

		hero.belongings.identify();

		Rankings.INSTANCE.submit( true, cause, saul );
	}

	public static void updateLevelExplored(){
		if (branch == 0 && level instanceof RegularLevel && !Dungeon.bossLevel()){
			Statistics.floorsExplored.put( depth, level.levelExplorePercent(depth));
		}
	}

	//default to recomputing based on max hero vision, in case vision just shrank/grew
	public static void observe(){
		int dist = Math.max(Dungeon.hero.viewDistance, 8);
		dist *= 1f + 0.25f*Dungeon.hero.pointsInTalent(Talent.FARSIGHT);
		dist *= com.shatteredpixel.shatteredpixeldungeon.RBAHooks.viewFactor(Dungeon.hero); //rebluearchive
		dist = com.shatteredpixel.shatteredpixeldungeon.RBAHooks.senseRange(Dungeon.hero, dist);

		if (Dungeon.hero.buff(MagicalSight.class) != null){
			dist = Math.max( dist, MagicalSight.DISTANCE );
		}

		observe( dist+1 );
	}
	
	public static void observe( int dist ) {

		if (level == null) {
			return;
		}
		
		level.updateFieldOfView(hero, level.heroFOV);

		if (seeAll()) {
			for (int i = 0; i < level.length(); i++) {
				if (level.discoverable[i]) level.heroFOV[i] = true;
			}
			dist = Math.max( level.width(), level.height() );
		}

		int x = hero.pos % level.width();
		int y = hero.pos / level.width();
	
		//left, right, top, bottom
		int l = Math.max( 0, x - dist );
		int r = Math.min( x + dist, level.width() - 1 );
		int t = Math.max( 0, y - dist );
		int b = Math.min( y + dist, level.height() - 1 );
	
		int width = r - l + 1;
		int height = b - t + 1;
		
		int pos = l + t * level.width();
	
		for (int i = t; i <= b; i++) {
			BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
			pos+=level.width();
		}

		//always visit adjacent tiles, even if they aren't seen
		for (int i : PathFinder.NEIGHBOURS9){
			level.visited[hero.pos+i] = true;
		}
	
		GameScene.updateFog(l, t, width, height);

		if (hero.buff(MindVision.class) != null || hero.buff(DivineSense.DivineSenseTracker.class) != null){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof Mimic && m.alignment == Char.Alignment.NEUTRAL && ((Mimic) m).stealthy()){
					continue;
				}
				if (Char.hasProp(m, Char.Property.OBJECT)){
					continue;
				}
				//a mod monster summoned with no room can be left at an invalid cell
				if (m.pos <= level.width() || m.pos >= level.length() - level.width() - 1){
					continue;
				}

				BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
				//updates adjacent cells too
				GameScene.updateFog(m.pos, 2);
			}
		}

		if (hero.buff(Awareness.class) != null){
			for (Heap h : level.heaps.valueList()){
				BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
				GameScene.updateFog(h.pos, 2);
			}
		}

		for (TalismanOfForesight.CharAwareness c : hero.buffs(TalismanOfForesight.CharAwareness.class)){
			Char ch = (Char) Actor.findById(c.charID);
			if (ch == null || !ch.isAlive() || Char.hasProp(ch, Char.Property.OBJECT)) continue;
			BArray.or( level.visited, level.heroFOV, ch.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, ch.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, ch.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(ch.pos, 2);
		}

		for (TalismanOfForesight.HeapAwareness h : hero.buffs(TalismanOfForesight.HeapAwareness.class)){
			if (Dungeon.depth != h.depth || Dungeon.branch != h.branch) continue;
			BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(h.pos, 2);
		}

		for (RevealedArea a : hero.buffs(RevealedArea.class)){
			if (Dungeon.depth != a.depth || Dungeon.branch != a.branch) continue;
			BArray.or( level.visited, level.heroFOV, a.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, a.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, a.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(a.pos, 2);
		}
		com.shatteredpixel.shatteredpixeldungeon.RBAHooks.markVisited(hero, level); //rebluearchive, Mind Bind and Miyu's scope

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfWarding.Ward
					|| ch instanceof WandOfRegrowth.Lotus
					|| ch instanceof SpiritHawk.HawkAlly
					|| ch.buff(PowerOfMany.PowerBuff.class) != null){
				x = ch.pos % level.width();
				y = ch.pos / level.width();

				//left, right, top, bottom
				dist = ch.viewDistance+1;
				l = Math.max( 0, x - dist );
				r = Math.min( x + dist, level.width() - 1 );
				t = Math.max( 0, y - dist );
				b = Math.min( y + dist, level.height() - 1 );

				width = r - l + 1;
				height = b - t + 1;

				pos = l + t * level.width();

				for (int i = t; i <= b; i++) {
					BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
					pos+=level.width();
				}
				GameScene.updateFog(ch.pos, dist);
			}
		}

		GameScene.afterObserve();
	}

	//we store this to avoid having to re-allocate the array with each pathfind
	private static boolean[] passable;

	private static void setupPassable(){
		if (passable == null || passable.length != Dungeon.level.length())
			passable = new boolean[Dungeon.level.length()];
		else
			BArray.setFalse(passable);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars){
		return findPassable(ch, pass, vis, chars, chars);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars, boolean considerLarge){
		setupPassable();
		if (ch.flying || ch.buff( Amok.class ) != null) {
			BArray.or( pass, Dungeon.level.avoid, passable );
		} else {
			System.arraycopy( pass, 0, passable, 0, Dungeon.level.length() );
		}

		if (considerLarge && Char.hasProp(ch, Char.Property.LARGE)){
			BArray.and( passable, Dungeon.level.openSpace, passable );
		}

		ch.modifyPassable(passable);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.trapperPassable(ch, passable); //xun, Sensitive Pedal

		if (chars) {
			for (Char c : Actor.chars()) {
				if (vis[c.pos]) {
					passable[c.pos] = false;
				}
			}
		}

		return passable;
	}

	public static PathFinder.Path findPath(Char ch, int to, boolean[] pass, boolean[] vis, boolean chars) {

		return PathFinder.find( ch.pos, to, findPassable(ch, pass, vis, chars) );

	}
	
	public static int findStep(Char ch, int to, boolean[] pass, boolean[] visible, boolean chars ) {

		if (Dungeon.level.adjacent( ch.pos, to )) {
			return Actor.findChar( to ) == null && pass[to] ? to : -1;
		}

		return PathFinder.getStep( ch.pos, to, findPassable(ch, pass, visible, chars) );

	}

	public static int flee( Char ch, int from, boolean[] pass, boolean[] visible, boolean chars ) {
		boolean[] passable = findPassable(ch, pass, visible, false, true);
		passable[ch.pos] = true;

		//chars affected by terror have a shorter lookahead and can't approach the fear source
		boolean canApproachFromPos = ch.buff(Terror.class) == null && ch.buff(Dread.class) == null;
		int step = PathFinder.getStepBack( ch.pos, from, canApproachFromPos ? 8 : 4, passable, canApproachFromPos );

		//only consider chars impassable if our retreat step runs into them
		while (step != -1 && Actor.findChar(step) != null && chars){
			passable[step] = false;
			step = PathFinder.getStepBack( ch.pos, from, canApproachFromPos ? 8 : 4, passable, canApproachFromPos );
		}
		return step;

	}

	//=== old API shims, see build/pipeline/shim-results.md
	@Deprecated //pre-0.3 mod code called the random helpers on Dungeon
	public static int Int( int max ) { return Random.Int( max ); }
	@Deprecated //pre-0.3 mod code
	public static int Int( int min, int max ) { return Random.Int( min, max ); }
	@Deprecated //pre-0.3 mod code
	public static float Float( float max ) { return Random.Float( max ); }
	@Deprecated //pre-0.3 mod code
	public static int IntRange( int min, int max ) { return Random.IntRange( min, max ); }
	@Deprecated //pre-0.3 mod code
	public static int NormalIntRange( int min, int max ) { return Random.NormalIntRange( min, max ); }
	@Deprecated //fork code: Dungeon.scaleWithDepth()
	public static int scaleWithDepth() { return depth; }

}
