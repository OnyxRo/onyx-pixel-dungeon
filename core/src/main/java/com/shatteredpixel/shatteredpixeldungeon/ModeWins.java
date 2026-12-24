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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndModes;
import com.watabou.noosa.Visual;

import java.util.Arrays;
import java.util.LinkedHashSet;

/**
 * What has been beaten in each mode, kept in the settings, so its button can turn gold. Covers every game mode,
 * the boss crawl (each difficulty and each boss) and tower defense, and which heroes did it.
 * Wins from before 2026-12-24 were never tied to a mode, so only hero wins (from the badges) and the tower
 * defense story (from its own progress) count from earlier.
 */
public class ModeWins {

	private static final String SETTING = "onyx_mode_wins";

	private static LinkedHashSet<String> won = null;

	private static LinkedHashSet<String> won(){
		if (won == null) {
			won = new LinkedHashSet<>( Arrays.asList( SPDSettings.getString( SETTING, "" ).split( "," ) ) );
			won.remove( "" );
		}
		return won;
	}

	private static void add( String... keys ){
		boolean changed = false;
		for (String key : keys) changed |= won().add( key.replace( ',', ' ' ) );
		if (changed) SPDSettings.put( SETTING, String.join( ",", won() ) );
	}

	private static boolean has( String key ){
		return won().contains( key.replace( ',', ' ' ) );
	}

	/** Called when a run is won, from Rankings.submit. */
	public static void onRunWon(){
		HeroClass cls = Dungeon.hero.heroClass;
		if (Dungeon.bossCrawl) add( "crawl_" + BossCrawl.difficulty, "crawl:" + cls.name() );
		for (String id : GameModes.active.keySet()) add( "mode_" + id, "mode_" + id + ":" + cls.name() );
	}

	/** Called when the boss crawl moves on from a boss. */
	public static void onCrawlBossBeaten( String boss ){
		add( "boss_" + boss );
	}

	/** Called when a tower defense arena is won. */
	public static void onArenaWon(){
		add( arenaKey() );
	}

	private static String arenaKey(){
		return "arena_" + TowerDefense.branch() + "_" + TowerDefense.arena + "_" + WndModes.current.name();
	}

	public static boolean crawl( int difficulty ){
		return has( "crawl_" + difficulty );
	}

	public static boolean crawl(){
		for (int i = 1; i <= 4; i++) if (crawl( i )) return true;
		return false;
	}

	public static boolean crawlBoss( String boss ){
		return has( "boss_" + boss );
	}

	public static boolean mode( String id ){
		return has( "mode_" + id );
	}

	/** Whether any of this mod's modes was beaten. */
	public static boolean mod( String mod ){
		for (GameModes.Mode m : GameModes.MODES) if (m.mod.equals( mod ) && mode( m.id )) return true;
		return false;
	}

	/** Whether the whole tower defense story was beaten. */
	public static boolean towerStory(){
		return TowerDefense.unlocked( WndModes.Modes.NORMAL ) > TowerDefense.STORY.size();
	}

	/** Whether the arena picked on the level select was beaten in the mode picked there. */
	public static boolean arena(){
		return has( arenaKey() ) || TowerDefense.branch() == 0 && TowerDefense.unlocked( WndModes.current ) > TowerDefense.arena;
	}

	/** Whether this hero beat what the hero select screen is set up for, the boss crawl, the modes that are on or a plain run. */
	public static boolean hero( HeroClass cls ){
		if (TowerDefense.active) return false;
		if (Dungeon.bossCrawl) return has( "crawl:" + cls.name() );
		if (GameModes.active.isEmpty()) {
			try {
				return Badges.isUnlocked( Badges.Badge.valueOf( "VICTORY_" + cls.name() ) );
			} catch (IllegalArgumentException e) {
				return false;
			}
		}
		for (String id : GameModes.active.keySet()) if (!has( "mode_" + id + ":" + cls.name() )) return false;
		return true;
	}

	/** Turns a button's background gold, keeping how see through it is. */
	public static void gild( Visual bg ){
		bg.rm = 0.3f;
		bg.gm = 0.6f;
		bg.bm = 0.3f;
		bg.ra = 0.45f;
		bg.ga = 0.26f;
		bg.ba = 0.04f;
	}
}
