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
 * All five floors are done, 5, 10, 15, 20 and 25.
 *
 * Floor 20 has two arenas, because the mod wrote the Dwarf King fight twice and kept both. They share
 * the group FLOOR_20, so picking one in the Game modes window switches the other off and the window
 * stays a plain list of checkboxes.
 */
package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardDKLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardDM300Level;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardGooLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HardTenguLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.NewHDKLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.YogRealLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

public class GreedyHardBosses {

	public static final String MOD = "Greedy Pixel Dungeon";

	//the mod wrote the floor 20 fight twice and shipped both, so only one of them can be picked
	public static final String FLOOR_20 = "greedy_floor_20";

	//floor 5, Goo floods the arena and gets much faster and stronger once it is standing in open water
	public static final String HARD_GOO = "greedy_hard_goo";

	//floor 10, Tengu's blows stack up on one target, his towers cross the arena with beams, and
	//below 80 health the whole floor sweeps with death rays
	public static final String HARD_TENGU = "greedy_hard_tengu";

	//floor 15, DM-300 fights through eight phases, each one putting a fresh ring of spell turrets
	//around the arena, and between phases it goes into a rage where it shrugs off blows and shells you
	public static final String HARD_DM300 = "greedy_hard_dm300";

	//floor 20, the Dwarf King holds a throne room of summoning pedestals, turns his own court into
	//bombs and into fresh bodies, and spends his whole second phase untouchable behind a shield
	public static final String HARD_DK = "greedy_hard_dk";

	//floor 20 again, the other Dwarf King the mod wrote. A long hall with four phases, each one
	//hiding him behind something different, and a court he keeps feeding back to himself
	public static final String NEW_HARD_DK = "greedy_new_hard_dk";

	//floor 25, the eye of Yog holds a four armed hall, cannot be touched while a fist of its own is
	//still standing, sweeps the whole floor with rolling beams and tears the statues down for bodies
	public static final String HARD_YOG = "greedy_hard_yog";

	public static void register(){
		GameModes.register(HARD_GOO, MOD, 1, null);
		GameModes.register(HARD_TENGU, MOD, 1, null);
		GameModes.register(HARD_DM300, MOD, 1, null);
		GameModes.register(HARD_DK, MOD, 1, FLOOR_20);
		GameModes.register(NEW_HARD_DK, MOD, 1, FLOOR_20);
		//floor 25 holds one fight, so it needs no group
		GameModes.register(HARD_YOG, MOD, 1, null);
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

	public static boolean hardDk(){
		return GameModes.on(HARD_DK);
	}

	public static boolean newHardDk(){
		return GameModes.on(NEW_HARD_DK);
	}

	public static boolean hardYog(){
		return GameModes.on(HARD_YOG);
	}

	/** Whether this floor is one of Greedy's hard arenas instead of its usual boss floor. */
	public static boolean builds( int depth ){
		//a locked copy of the game has no mod content at all, and the mode cannot be picked either
		if (ModsUnlock.locked()) return false;
		if (depth == 5) return hardGoo();
		if (depth == 10) return hardTengu();
		if (depth == 15) return hardDm300();
		if (depth == 20) return hardDk() || newHardDk();
		//floor 25 is the floor whose boss opens the mods in a copy from GitHub. The gate above
		//already keeps this out of a locked copy, so that unlock always happens on Shattered's Yog
		if (depth == 25) return hardYog();
		return false;
	}

	public static Level level( int depth ){
		if (depth == 5) return new HardGooLevel();
		if (depth == 10) return new HardTenguLevel();
		if (depth == 15) return new HardDM300Level();
		//floor 20 holds whichever of the two kings is switched on, never both
		if (depth == 20) return newHardDk() ? new NewHDKLevel() : new HardDKLevel();
		if (depth == 25) return new YogRealLevel();
		return null;
	}

	/** Whether a built floor is one of Greedy's hard arenas, for the mod logo at the top left. */
	public static boolean isArena( Level level ){
		return level instanceof HardGooLevel
				|| level instanceof HardTenguLevel
				|| level instanceof HardDM300Level
				|| level instanceof HardDKLevel
				|| level instanceof NewHDKLevel
				|| level instanceof YogRealLevel;
	}
}
