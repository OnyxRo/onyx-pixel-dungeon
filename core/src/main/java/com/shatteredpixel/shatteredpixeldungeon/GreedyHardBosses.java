/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. Its hard boss arenas, hand made floors where a much
 * nastier version of one of Shattered's bosses waits. The mod sold a tome of bosses in its shop with a
 * checkbox per boss floor. Here each arena is a game mode instead, picked on the hero select screen
 * before a run starts, so a run either has the hard fight on that floor or it does not.
 *
 * A hard arena replaces its boss floor whatever world the run is in, so it is not hung off a Greedy
 * world the way other mods' boss floors are (see WorldShuffle.modBossVariants). Greedy has no world
 * of its own here. WorldShuffle.modLogo and modNameOf name the mod from the level instead.
 *
 * Floors 5, 10 and 15 are done. Batches still to come add one line each to register(), and a branch to
 * level():
 *   floor 20, DwarfKingHard and HardDKLevel (the mod also has NewHardDK with NewHDKLevel)
 *   floor 25, YogReal and YogRealLevel
 */
package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardDM300Level;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardGooLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardTenguLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

public class GreedyHardBosses {

	public static final String MOD = "Greedy Pixel Dungeon";

	//floor 5, Goo floods the arena and gets much faster and stronger once it is standing in open water
	public static final String HARD_GOO = "greedy_hard_goo";

	//floor 10, Tengu's blows stack up on one target, his towers cross the arena with beams, and
	//below 80 health the whole floor sweeps with death rays
	public static final String HARD_TENGU = "greedy_hard_tengu";

	//floor 15, DM-300 fights through eight phases, each one putting a fresh ring of spell turrets
	//around the arena, and between phases it goes into a rage where it shrugs off blows and shells you
	public static final String HARD_DM300 = "greedy_hard_dm300";

	public static void register(){
		GameModes.register(HARD_GOO, MOD, 1, null);
		GameModes.register(HARD_TENGU, MOD, 1, null);
		GameModes.register(HARD_DM300, MOD, 1, null);
		//batches 4 to 6 add their floor here, one line each
	}

	public static boolean hardGoo(){
		return GameModes.on(HARD_GOO);
	}

	public static boolean hardTengu(){
		return GameModes.on(HARD_TENGU);
	}

	public static boolean hardDm300(){
		return GameModes.on(HARD_DM300);
	}

	/** Whether this floor is one of Greedy's hard arenas instead of its usual boss floor. */
	public static boolean builds( int depth ){
		//a locked copy of the game has no mod content at all, and the mode cannot be picked either
		if (ModsUnlock.locked()) return false;
		if (depth == 5) return hardGoo();
		if (depth == 10) return hardTengu();
		if (depth == 15) return hardDm300();
		return false;
	}

	public static Level level( int depth ){
		if (depth == 5) return new HardGooLevel();
		if (depth == 10) return new HardTenguLevel();
		if (depth == 15) return new HardDM300Level();
		return null;
	}

	/** Whether a built floor is one of Greedy's hard arenas, for the mod logo at the top left. */
	public static boolean isArena( Level level ){
		return level instanceof HardGooLevel
				|| level instanceof HardTenguLevel
				|| level instanceof HardDM300Level;
	}
}
