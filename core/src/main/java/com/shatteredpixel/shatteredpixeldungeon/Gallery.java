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

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Perks;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndPerks;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCompendium;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndModInfo;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSandbox;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAddToPlaylist;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNowPlaying;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndPlaylist;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndPlaylists;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSongs;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSandboxFloor;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSandboxItems;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSandboxMobs;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;

import java.util.ArrayList;

/**
 * A self-running screenshot tour, for checking every world without clicking through the game.
 *
 * Start the game with -Donyx.gallery=<folder>. It begins a sandbox run on its own, visits
 * every ported world in turn, saves a picture of each into the folder, then spawns and pictures
 * every ported monster, then pictures the sandbox windows and quits. Does nothing at all when the property is not set.
 */
public class Gallery {

	private static final String DIR = System.getProperty("onyx.gallery");

	//a shuffled floor from each region, in region order
	private static final int[] DEPTHS = { 2, 7, 12, 17, 22 };

	//floor and branch pairs for -Donyx.gallery.only=branches
	private static final int[][] BRANCH_FLOORS = { {14, 2}, {15, 2}, {16, 2}, {17, 2}, {18, 2}, {8, 2}, {9, 2} };
	private static int branchStep = 0;
	private static boolean finalBuffed, stayDone = false;

	private static boolean started = false;
	//-Donyx.gallery.only=mobs skips the worlds and goes straight to the monsters
	//-Donyx.gallery.only=ui visits one world, then pictures the windows and tries Ctrl+N
	//-Donyx.gallery.only=arena -Donyx.gallery.mobs=Kobold,Spitter puts those monsters on one floor
	//together, pictures them once and quits (scripts/arena.sh). Without .mobs it uses every ported monster
	//-Donyx.gallery.fromworld=N pictures worlds N onward and then quits
	private static final String FROM_WORLD = System.getProperty("onyx.gallery.fromworld");
	private static int world = FROM_WORLD != null ? Integer.parseInt(FROM_WORLD)
			: System.getProperty("onyx.gallery.only") == null ? WorldShuffle.HALLS + 1
			: "ui".equals(System.getProperty("onyx.gallery.only")) ? WorldShuffle.worldCount() - 1 : Integer.MAX_VALUE;
	//-Donyx.gallery.toworld=N stops after world N. -Donyx.gallery.wait=S waits S seconds before the first world,
	//since pictures taken in the first minute after the window opens can come out empty
	private static final int TO_WORLD = Integer.getInteger("onyx.gallery.toworld", Integer.MAX_VALUE);
	private static float startWait = Float.parseFloat(System.getProperty("onyx.gallery.wait", "0"));
	private static final boolean ARENA = "arena".equals(System.getProperty("onyx.gallery.only"));
	private static final java.util.List<String> ARENA_NAMES = System.getProperty("onyx.gallery.mobs") == null
			? new ArrayList<String>() : java.util.Arrays.asList(System.getProperty("onyx.gallery.mobs").split(","));
	private static float time = 0;
	private static boolean shot = false;

	private static final ArrayList<Class<?>> MOBS = new ArrayList<>();
	private static int mob = 0;
	private static boolean arenaSpawned = false;
	private static Mob mobSpawned = null;

	private static final int[] BOSS_DEPTHS = { 5, 10, 15, 20, 25 };
	private static int boss = 0;

	//the first world that has a mod boss floor to go with it
	private static int bossWorld(){
		for (int w = 0; w < WorldShuffle.worldCount(); w++) {
			if (WorldShuffle.modBossLevel(w, BOSS_DEPTHS[0]) != null) return w;
		}
		return -1;
	}

	private static int uiStep = 0;
	private static Window uiWindow = null;

	//only runs once the launcher has confirmed the tour has a save folder of its own.
	//On 2026-10-13 a tour started from a jar used the player's real folder and wiped save slot 1
	public static boolean active(){
		return DIR != null && "true".equals(System.getProperty("onyx.gallery.isolated"));
	}

	/** Called when the title screen opens. Starts the tour's sandbox run. */
	public static void onTitle(){
		if (!active() || started) return;
		//-Donyx.gallery.only=title stays on the title screen, for Onyx to click around in
		if ("title".equals(System.getProperty("onyx.gallery.only"))) return;
		started = true;

		SPDSettings.intro(false);
		Dungeon.deleteGame(1, true);

		//no sound in the automatic tours (only this run, the saved setting is not touched). The final arena mode
		//is for playing, so it keeps the player's own setting
		if (!"final".equals(System.getProperty("onyx.gallery.only"))) {
			com.watabou.noosa.audio.Music.INSTANCE.enable( false );
			com.watabou.noosa.audio.Sample.INSTANCE.enable( false );
		}

		//every monster ported from another mod
		for (Bestiary category : Bestiary.values()) {
			for (Class<?> cls : category.entities()) {
				if (ARENA && !ARENA_NAMES.isEmpty()) {
					if (ARENA_NAMES.contains(cls.getSimpleName()) && !MOBS.contains(cls)) MOBS.add(cls);
				} else if (Bestiary.isPorted(cls) && WndSandboxMobs.safeToSpawn(cls)) MOBS.add(cls);
			}
		}

		//-Donyx.gallery.only=menus pictures every menu screen and window and checks nothing is cut off
		if (GalleryMenus.on()) {
			GalleryMenus.start();
			return;
		}

		//-Donyx.gallery.only=laser goes through the title screen's Laser fight button. The first hero stands still and
		//dies, the second gets through it and comes back to the title
		if ("laser".equals(System.getProperty("onyx.gallery.only"))) {
			LaserPractice.start();
			return;
		}

		//-Donyx.gallery.only=heroselect opens the hero select screen and picks every hero class in turn
		if ("heroselect".equals(System.getProperty("onyx.gallery.only"))) {
			Dungeon.sandbox = true;
			Game.switchScene( com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene.class );
			return;
		}

		//the full run bot plays a normal run, not a sandbox one
		Dungeon.sandbox = !"fullrun".equals(System.getProperty("onyx.gallery.only"));
		//-Donyx.gallery.class=ZEALOT plays the tour as another hero class
		GamesInProgress.selectedClass = System.getProperty("onyx.gallery.class") != null
				? HeroClass.valueOf(System.getProperty("onyx.gallery.class")) : HeroClass.WARRIOR;
		GamesInProgress.curSlot = 1;
		Dungeon.hero = null;
		Dungeon.daily = Dungeon.dailyReplay = false;
		Dungeon.initSeed();
		if (System.getProperty("onyx.gallery.seed") != null) {
			Dungeon.seed = Long.parseLong( System.getProperty("onyx.gallery.seed") );
		}
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	/** Called once per frame while in the dungeon. */
	public static void onGameFrame(){
		if (!active() || !started) return;

		time += Game.elapsed;

		if ("laser".equals(System.getProperty("onyx.gallery.only"))) {
			laser();
			return;
		}

		//-Donyx.gallery.only=fullrun -Donyx.gallery.seed=12345 plays a normal run with an unkillable hero. It goes down
		//to floor 26 one floor at a time, killing everything on each floor the way a win would, picks up the Amulet,
		//then climbs back to floor 1. [FULL] lines show where it got stuck, exceptions show in the log.
		if ("fullrun".equals(System.getProperty("onyx.gallery.only"))) {
			fullRun();
			return;
		}

		//-Donyx.gallery.only=allbosses visits every boss floor of every world and every special floor, lets the fight
		//run for a few seconds with an unkillable hero, pictures it, and prints [ALLB] lines so the log shows which
		//floor an exception came from. Needs the real window, the headless boss test cannot see sprite or effect crashes.
		if ("allbosses".equals(System.getProperty("onyx.gallery.only"))) {
			allBosses();
			return;
		}

		//-Donyx.gallery.only=diamond walks the Diamond Knight fight (Magic Ling) through its phases by hand and
		//pictures each one, [DIAM] lines give the boss's HP, phase, sprite and alpha
		if ("diamond".equals(System.getProperty("onyx.gallery.only"))) {
			diamond();
			return;
		}

		//-Donyx.gallery.only=dragon walks the Dragon fight (Dragonic) through its phases by hand and pictures each one,
		//[DRAG] lines give the state, the dragon's HP and cell and how many dragon sprites are on screen
		if ("dragon".equals(System.getProperty("onyx.gallery.only"))) {
			dragon();
			return;
		}

		//-Donyx.gallery.only=cthulhu pictures everything Cthulhu does, one after the other,
		//each of the nine file attacks and the death with its credits, pictures each one, [CTHU] lines give his HP and phase
		if ("cthulhu".equals(System.getProperty("onyx.gallery.only"))) {
			cthulhu();
			return;
		}

		//-Donyx.gallery.only=final opens Abyssalnite's final arena (Cthulhu) once and leaves the window open to play
		if ("final".equals(System.getProperty("onyx.gallery.only"))) {
			if (Game.scene() instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.CthulhuEndScene && Boolean.getBoolean( "onyx.gallery.soak" )) {
				if (soakEnd == 0) soakEnd = time + 2f;
				if (time < soakEnd) return;
				capture( "ending" );
				System.out.println( "[SOAK] ending shown after " + soakTurns + " turns, hero at " + Dungeon.hero.pos + " exit " + Dungeon.level.exit + " locked " + Dungeon.level.locked + " eye " + (Dungeon.hero.belongings.getItem( com.shatteredpixel.shatteredpixeldungeon.items.quest.EyeOfYendor.class ) != null) );
				soakEnd = Float.MAX_VALUE;
				soakGone = 0;
				((com.shatteredpixel.shatteredpixeldungeon.scenes.CthulhuEndScene) Game.scene()).stay();
				return;
			}
			if (!stayDone && time > 1.5f && Dungeon.hero != null && Dungeon.hero.ready) {
				stayDone = true;
				com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.travel(
						com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel::new );
			}
			//Onyx plays it visible, with 200 strength, 2000 health and a +30 spirit bow, and every monster he calls.
			//-Donyx.gallery.alone=true leaves the monsters out, so the boss alone can be watched
			if (stayDone && Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel
					&& Dungeon.hero != null && Dungeon.hero.isAlive()) {
				com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel l = (com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel) Dungeon.level;
				if (!finalBuffed && Dungeon.hero.ready) {
					finalBuffed = true;
					com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.noMonsters = Boolean.getBoolean( "onyx.gallery.alone" );
					Dungeon.hero.STR = 200;
					Dungeon.hero.HT = Dungeon.hero.HP = 2000;
					com.shatteredpixel.shatteredpixeldungeon.items.Item bow =
							new com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow().upgrade( 30 );
					bow.identify();
					if (!bow.collect()) Dungeon.level.drop( bow, Dungeon.hero.pos );
					//walk in and seal the arena. -Donyx.gallery.phase=1 leaves him asleep, 3 splits his head at once
					if (l.pro() == com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel.State.Default) l.progress();
					com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear( Dungeon.hero, 41 * 27 + 20 );
					if (Integer.getInteger( "onyx.gallery.phase", 2 ) > 1 && cthuBoss() != null) {
						l.cthulhuWakes();
						cthuBoss().wake();
						if (Integer.getInteger( "onyx.gallery.phase", 2 ) > 2) {
							cthuBoss().testReady();
							cthuBoss().damage( cthuBoss().HP - cthuBoss().HT / 2 + 1, Dungeon.hero );
						}
					}
					Dungeon.observe();
				}
				//Played by hand it hurts, or there would be nothing to dodge. A level up would work the health out again
				if (finalBuffed) {
					Dungeon.sandboxGod = Boolean.getBoolean( "onyx.gallery.soak" ) && !Boolean.getBoolean( "onyx.gallery.mortal" );
					if (Dungeon.hero.HT < 2000) {
						Dungeon.hero.HP = Math.min( 2000, Dungeon.hero.HP + 2000 - Dungeon.hero.HT );
						Dungeon.hero.HT = 2000;
					}
				}
				//-Donyx.gallery.phase=4 goes straight into the eye room
				if (finalBuffed && !finalSwallowed && Integer.getInteger( "onyx.gallery.phase", 2 ) == 4 && cthuBoss() != null && Dungeon.hero.ready) {
					finalSwallowed = true;
					cthuBoss().die( Dungeon.hero );
					Dungeon.hero.rest( false );
				}
				//-Donyx.gallery.soak=true plays it by itself with its monsters, turn after turn, until he is dead
				if (finalBuffed && Boolean.getBoolean( "onyx.gallery.soak" )) {
					cthuSoak( l );
					return;
				}
				//alone, anything else that turns up is removed
				if (finalBuffed && Boolean.getBoolean( "onyx.gallery.alone" )) for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : new ArrayList<>( l.mobs )) {
					if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm || m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye || m.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) continue;
					m.destroy();
					if (m.sprite != null) m.sprite.killAndErase();
				}
			}
			return;
		}

		if (world < WorldShuffle.worldCount()) {
			if (startWait > 0) { startWait -= Game.elapsed; time = 0; return; }
			if (world > TO_WORLD) { Gdx.app.exit(); return; }
			//the first floor of the run is only a starting point, go straight to the first world
			boolean here = WorldShuffle.worldOf(Dungeon.level) == world;
			if (here && !shot && time > 1.5f) {
				Camera.main.zoom( 2 );
			}
			if (here && !shot && time > 1.8f) {
				capture( String.format("world_%02d_%s", world, Dungeon.level.getClass().getSimpleName()) );
				shot = true;
			}
			if (!here || (shot && time > 2.0f)) {
				if (here) world++;
				if (world < WorldShuffle.worldCount()) jump();
				else if (FROM_WORLD != null) Gdx.app.exit();
				else time = 0;
			}
			return;
		}

		//-Donyx.gallery.only=bosses skips the monsters too
		if ("bosses".equals(System.getProperty("onyx.gallery.only"))) mob = MOBS.size();
		if ("ui".equals(System.getProperty("onyx.gallery.only"))) { mob = MOBS.size(); boss = BOSS_DEPTHS.length; }

		//-Donyx.gallery.only=branches pictures Matt Edition's branch floors (Ice Caves 14 to 18, Thieves Guild 8 and 9)
		if ("branches".equals(System.getProperty("onyx.gallery.only"))) {
			mob = MOBS.size();
			boss = BOSS_DEPTHS.length;
			if (branchStep >= BRANCH_FLOORS.length) {
				Gdx.app.exit();
				return;
			}
			int d = BRANCH_FLOORS[branchStep][0], b = BRANCH_FLOORS[branchStep][1];
			if (Dungeon.depth != d || Dungeon.branch != b) {
				if (time < 0.8f) return;
				InterlevelScene.curTransition = new LevelTransition(
						Dungeon.level, Dungeon.hero.pos, LevelTransition.Type.BRANCH_EXIT, d, b, null );
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
				time = 0;
				Game.switchScene( InterlevelScene.class );
				return;
			}
			if (Dungeon.hero.ready && time < 2.0f) Dungeon.hero.rest( false );
			if (time > 2.4f) {
				capture( String.format( "branch_%02d_%d_%s", d, b, Dungeon.level.getClass().getSimpleName() ) );
				branchStep++;
				time = 0;
			}
			return;
		}

		//the arena puts every chosen monster beside the hero at once, lets them act, takes one picture and quits
		if (ARENA) {
			if (!arenaSpawned) {
				if (time < 0.3f) return;
				for (Class<?> cls : MOBS) WndSandboxMobs.spawnNear( cls, 3 );
				System.out.println("[GALLERY] arena has " + Dungeon.level.mobs.size() + " monsters");
				arenaSpawned = true;
				Camera.main.zoom( 3 );
				time = 0;
				return;
			}
			if (Dungeon.hero.ready && time < 3.5f) Dungeon.hero.rest( false );
			if (time > 4f) {
				capture( "arena" );
				Gdx.app.exit();
			}
			return;
		}

		//then spawn each ported monster beside the hero, let it act for a moment, picture it and kill it
		if (mob < MOBS.size()) {
			if (mobSpawned == null) {
				if (time < 0.3f) return;
				int before = Dungeon.level.mobs.size();
				WndSandboxMobs.spawn( MOBS.get(mob) );
				for (Mob m : Dungeon.level.mobs) {
					if (m.getClass() == MOBS.get(mob) && Dungeon.level.adjacent(m.pos, Dungeon.hero.pos)) mobSpawned = m;
				}
				if (mobSpawned == null) {
					System.out.println("[GALLERY] could not spawn " + MOBS.get(mob).getSimpleName() + " (" + before + " mobs on floor)");
					mob++;
				}
				time = 0;
				return;
			}
			//the hero has to spend turns for anything else to act
			if (Dungeon.hero.ready && time < 1.6f) Dungeon.hero.rest( false );
			if (time > 1.8f) {
				capture( String.format("mob_%02d_%s", mob, MOBS.get(mob).getSimpleName()) );
				if (mobSpawned.isAlive()) mobSpawned.die( null );
				mobSpawned = null;
				mob++;
				time = 0;
			}
			return;
		}

		//then each boss floor of a mod whose bosses are ported
		if (boss < BOSS_DEPTHS.length) {
			boolean here = Dungeon.depth == BOSS_DEPTHS[boss] && !WorldShuffle.canForce(Dungeon.depth)
					&& Dungeon.level.getClass() == WorldShuffle.modBossLevel(bossWorld(), BOSS_DEPTHS[boss]).getClass();
			if (!here) {
				Dungeon.sandboxWorld = bossWorld();
				InterlevelScene.mode = InterlevelScene.Mode.SANDBOX;
				InterlevelScene.returnDepth = BOSS_DEPTHS[boss];
				time = 0;
				Game.switchScene( InterlevelScene.class );
				return;
			}
			if (Dungeon.hero.ready && time < 2.2f) Dungeon.hero.rest( false );
			if (time > 2.5f) {
				capture( String.format("boss_%02d_%s", BOSS_DEPTHS[boss], Dungeon.level.getClass().getSimpleName()) );
				boss++;
				time = 0;
			}
			return;
		}

		//after the bosses, picture each sandbox window
		if (time < 0.6f) return;
		//Cursed PD's mana bar only shows once some mana is spent, so spend some for the pictures
		if (uiStep == 0 && uiWindow == null && Dungeon.hero.MAX_MP > 4) Dungeon.hero.MP = 4;
		if (uiWindow != null) {
			capture( "window_" + uiStep + "_" + uiWindow.getClass().getSimpleName() );
			uiWindow.hide();
			uiWindow = null;
			uiStep++;
			time = 0;
			return;
		}
		switch (uiStep) {
			case 0: uiWindow = new WndSandbox(); break;
			case 1: uiWindow = new WndSandboxFloor(); break;
			case 2: uiWindow = new WndSandboxItems(); break;
			case 3: uiWindow = new WndSandboxMobs(); break;
			case 4: uiWindow = new WndCompendium(); break;
			case 5: uiWindow = new WndSongs(); break;
			case 6: uiWindow = new WndModInfo( WorldShuffle.create( WorldShuffle.worldCount() - 1 ) ); break;
			case 7: uiWindow = new WndHero(); break;
			case 8:
				//a few perks so the list has something in it
				Dungeon.hero.perks.clear();
				Dungeon.hero.perks.add( Perks.Perk.IRON_WILL );
				Dungeon.hero.perks.add( Perks.Perk.HOLD_FAST );
				Dungeon.hero.perks.add( Perks.Perk.FRIENDLY_BEES );
				uiWindow = new WndPerks( Dungeon.hero.perks, false );
				break;
			case 9: uiWindow = new WndSettings(); break;
			case 10:
				SandboxHotkeys.randomLevel();
				uiStep++;
				time = 0;
				return;
			case 11:
				if (time < 4f) return;
				capture( "hotkey_random_" + Dungeon.level.getClass().getSimpleName() );
				uiStep++;
				return;
			case 12:
				//a sample playlist, in the gallery's own settings
				SongPlayer.createPlaylist( "Upbeat" );
				if (SongPlayer.playlist( "Upbeat" ).isEmpty()) {
					int n = 0;
					for (SongPlayer.Song s : SongPlayer.modSongs()) {
						if (n++ >= 4) break;
						SongPlayer.togglePlaylist( "Upbeat", s.path );
					}
				}
				uiWindow = new WndPlaylists();
				break;
			case 13: uiWindow = new WndPlaylist( "Upbeat" ); break;
			case 14:
				WndSongs.addingTo = "Upbeat";
				uiWindow = new WndSongs();
				WndSongs.addingTo = null;
				break;
			case 15:
				//a song picked by hand, so the name shows at the top left, then its mid game window
				SongPlayer.play( SongPlayer.modSongs().get( 40 ).path );
				uiWindow = new WndNowPlaying( SongPlayer.nowPlaying() );
				break;
			case 16: uiWindow = new WndAddToPlaylist( WndSongs.byPath().get( SongPlayer.nowPlaying() ) ); break;
			case 17: uiWindow = new WndSongs(); break;
			case 18: uiWindow = new com.shatteredpixel.shatteredpixeldungeon.windows.WndModeGrid(); break; //title screen Game Modes grid
			case 19: uiWindow = new com.shatteredpixel.shatteredpixeldungeon.windows.WndModList(); break;
			case 20: uiWindow = new com.shatteredpixel.shatteredpixeldungeon.windows.WndOriginalMods(); break;
			default:
				Gdx.app.exit();
				return;
		}
		GameScene.show( uiWindow );
		time = 0;
	}

	//one entry per floor to visit. kind 0 is a boss floor (world, depth, variant), kind 1 a special floor, kind 2 a plain depth
	private static final ArrayList<int[]> TARGETS = new ArrayList<>();
	private static int target = -1;
	private static int targetStage = 0;
	private static int killRound = 0;
	private static boolean earlyShot = false;
	private static int targetOffset = 0;
	private static boolean exitTried = false;
	private static com.shatteredpixel.shatteredpixeldungeon.levels.Level levelBefore = null;

	private static int fullDepth = -1;
	private static int fullBranch = -1;
	private static float fullTime = 0;
	private static int fullKills = 0;
	private static boolean fullClimbing = false;
	private static boolean fullSentExit = false;
	private static int fullStuckCount = 0;

	private static boolean subclassSet = false;

	private static void fullRun(){
		if (Dungeon.hero == null) return;
		//-Donyx.gallery.subclass=CONSTRUCTOR gives the hero a subclass from the start
		if (!subclassSet && System.getProperty("onyx.gallery.subclass") != null) {
			subclassSet = true;
			Dungeon.hero.subClass = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.valueOf(System.getProperty("onyx.gallery.subclass"));
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.initSubclassTalents(Dungeon.hero);
		}
		Dungeon.hero.HT = Math.max( Dungeon.hero.HT, 9999 );
		Dungeon.hero.HP = Dungeon.hero.HT;

		//a new floor arrived
		if (Dungeon.depth != fullDepth || Dungeon.branch != fullBranch) {
			fullDepth = Dungeon.depth;
			fullBranch = Dungeon.branch;
			fullTime = 0;
			fullKills = 0;
			fullSentExit = false;
			fullStuckCount = 0;
			System.out.println( "[FULL] arrived floor " + Dungeon.depth + " branch " + Dungeon.branch + " "
					+ Dungeon.level.getClass().getSimpleName() + (fullClimbing ? " (climbing)" : "") );
			return;
		}
		fullTime += Game.elapsed;
		if (!Dungeon.hero.ready) return;
		if (fullTime < 0.7f) return;

		//the first time on the way up, pick up the Amulet on floor 26
		if (!fullClimbing && Dungeon.depth == 26 && fullKills >= 3) {
			try {
				com.shatteredpixel.shatteredpixeldungeon.items.Amulet amulet = new com.shatteredpixel.shatteredpixeldungeon.items.Amulet();
				//the real pickup opens the Amulet scene, which this bot cannot click. This is what choosing to stay does.
				amulet.collect( Dungeon.hero.belongings.backpack );
				Statistics.amuletObtained = true;
				System.out.println( "[FULL] picked up the Amulet, amuletObtained " + Statistics.amuletObtained );
			} catch (Throwable e) {
				System.out.println( "[FULL] FAIL picking up the Amulet " + e );
				e.printStackTrace( System.out );
			}
			fullClimbing = true;
			fullDepth = -1; //so the next frame treats it as a fresh floor for the climb
			return;
		}

		//kill everything in rounds, later fight phases and summoned monsters die too
		if (fullKills < 3 && fullTime > 0.7f + fullKills * 1.4f) {
			fullKills++;
			for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : new ArrayList<>( Dungeon.level.mobs )) {
				if (m.isAlive() && m.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY) {
					try {
						m.die( Dungeon.hero );
					} catch (Throwable e) {
						System.out.println( "[FULL] FAIL killing " + m.getClass().getSimpleName() + " on floor " + Dungeon.depth + " " + e );
						e.printStackTrace( System.out );
					}
				}
			}
			return;
		}
		if (fullKills < 3) return;

		if (Dungeon.level.locked) {
			if (fullTime > 8f) {
				System.out.println( "[FULL] STUCK floor " + Dungeon.depth + " is still sealed after the kills, unsealing it" );
				try { Dungeon.level.unseal(); } catch (Throwable e) { System.out.println( "[FULL] unseal threw " + e ); }
			}
			return;
		}

		if (!fullSentExit) {
			LevelTransition pick = null;
			LevelTransition.Type want = fullClimbing ? LevelTransition.Type.REGULAR_ENTRANCE : LevelTransition.Type.REGULAR_EXIT;
			for (LevelTransition t : Dungeon.level.transitions) {
				if (t.type != want) continue;
				if (pick == null) pick = t;
				boolean main = t.destBranch == 0 && t.destDepth == (fullClimbing ? Dungeon.depth - 1 : Dungeon.depth + 1);
				if (main) { pick = t; break; }
			}
			if (pick == null && !fullClimbing) {
				System.out.println( "[FULL] STUCK floor " + Dungeon.depth + " has no way down" );
				Gdx.app.exit();
				return;
			}
			if (pick == null) {
				System.out.println( "[FULL] no way up from floor " + Dungeon.depth + " branch " + Dungeon.branch );
				Gdx.app.exit();
				return;
			}
			if (fullClimbing && Dungeon.depth == 1 && Dungeon.branch == 0) {
				System.out.println( "[FULL] climbed all the way to floor 1, run complete" );
				Gdx.app.exit();
				return;
			}
			//on the way up, the floor below the amulet floor asks if you want to ascend. Choosing yes starts the ascension challenge.
			if (fullClimbing && Dungeon.hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge.class ) == null
					&& Dungeon.depth <= 25 && Dungeon.depth >= 24) {
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero,
						com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge.class );
				System.out.println( "[FULL] chose to ascend on floor " + Dungeon.depth );
			}
			fullSentExit = true;
			fullTime = 0;
			try {
				boolean went = Dungeon.level.activateTransition( Dungeon.hero, pick );
				System.out.println( "[FULL] leaving floor " + Dungeon.depth + " went " + went );
			} catch (Throwable e) {
				System.out.println( "[FULL] FAIL leaving floor " + Dungeon.depth + " " + e );
				e.printStackTrace( System.out );
				Gdx.app.exit();
			}
			return;
		}

		//sent the exit but the floor did not change
		if (fullTime > 20f) {
			System.out.println( "[FULL] STUCK on floor " + Dungeon.depth + ", the exit did not move us in 20 seconds" );
			Gdx.app.exit();
		}
	}

	private static void allBosses(){
		if (TARGETS.isEmpty()) {
			int[] depths = { 5, 10, 15, 20, 25 };
			for (int w = 0; w < WorldShuffle.worldCount(); w++) {
				for (int d : depths) {
					int n = WorldShuffle.modBossVariants( w, d ).length;
					for (int v = 0; v < n; v++) TARGETS.add( new int[]{ 0, w, d, v } );
				}
			}
			for (int i = 0; i < com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.LIST.size(); i++) TARGETS.add( new int[]{ 1, i, 0, 0 } );
			for (int d : new int[]{ 5, 10, 15, 20, 25, 26 }) TARGETS.add( new int[]{ 2, 0, d, 0 } );
			//-Donyx.gallery.label=Town keeps only the special floors whose label contains that text
			String label = System.getProperty( "onyx.gallery.label" );
			if (label != null) {
				ArrayList<int[]> keep = new ArrayList<>();
				for (int[] t : TARGETS) {
					if (t[0] == 1 && com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.LIST.get( t[1] ).label.contains( label )) keep.add( t );
				}
				TARGETS.clear();
				TARGETS.addAll( keep );
			}
			int from = Integer.getInteger( "onyx.gallery.from", 0 ), count = Integer.getInteger( "onyx.gallery.count", Integer.MAX_VALUE );
			ArrayList<int[]> part = new ArrayList<>( TARGETS.subList( Math.min( from, TARGETS.size() ), (int)Math.min( (long)TARGETS.size(), (long)from + count ) ) );
			TARGETS.clear();
			TARGETS.addAll( part );
			targetOffset = from;
			System.out.println( "[ALLB] " + TARGETS.size() + " floors to visit, starting at " + from );
		}
		//an unkillable hero, so the fight can run
		if (Dungeon.hero != null) {
			Dungeon.hero.HT = Math.max( Dungeon.hero.HT, 9999 );
			Dungeon.hero.HP = Dungeon.hero.HT;
		}
		if (target >= TARGETS.size()) {
			System.out.println( "[ALLB] all done" );
			Gdx.app.exit();
			return;
		}
		if (target < 0) {
			if (time < 1.5f || Dungeon.hero == null || !Dungeon.hero.ready) return;
			target = 0;
			targetStage = 0;
		}
		int[] t = TARGETS.get( target );
		if (targetStage == 0) {
			String name;
			if (t[0] == 0) {
				name = "boss world " + t[1] + " depth " + t[2] + " variant " + t[3];
				WorldShuffle.forcedVariant = t[3];
				Dungeon.sandboxWorld = t[1];
				Dungeon.sandboxSpecial = null;
				InterlevelScene.mode = InterlevelScene.Mode.SANDBOX;
				InterlevelScene.returnDepth = t[2];
			} else if (t[0] == 1) {
				name = "special " + com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.LIST.get( t[1] ).label;
				WorldShuffle.forcedVariant = -1;
				Dungeon.sandboxSpecial = com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.LIST.get( t[1] ).make;
				InterlevelScene.mode = InterlevelScene.Mode.SANDBOX;
				InterlevelScene.returnDepth = 12;
			} else {
				name = "plain depth " + t[2];
				WorldShuffle.forcedVariant = -1;
				Dungeon.sandboxWorld = -1;
				Dungeon.sandboxSpecial = null;
				InterlevelScene.mode = InterlevelScene.Mode.SANDBOX;
				InterlevelScene.returnDepth = t[2];
			}
			System.out.println( "[ALLB] start " + (target + targetOffset) + " " + name );
			levelBefore = Dungeon.level;
			com.shatteredpixel.shatteredpixeldungeon.levels.Level.beforeTransition();
			time = 0;
			targetStage = 1;
			Game.switchScene( InterlevelScene.class );
			return;
		}
		if (Dungeon.level == levelBefore || Dungeon.hero == null) return;
		if (targetStage == 1) {
			System.out.println( "[ALLB] arrived " + target + " " + Dungeon.level.getClass().getSimpleName() + " on floor " + Dungeon.depth );
			targetStage = 2;
			time = 0;
		}
		if (Dungeon.hero.ready && time < 5f) Dungeon.hero.rest( false );
		//a picture of the floor itself, before the kills and the exit
		if (time > 2.5f && !earlyShot) {
			earlyShot = true;
			capture( String.format( "early_%03d_%s", target + targetOffset, Dungeon.level.getClass().getSimpleName() ) );
		}
		//after the fight has run, kill every monster the way a win would, three rounds so later phases are killed too,
		//then try to leave by the exit
		if (time > 5f && killRound < 3 && time > 5f + killRound * 1.5f) {
			killRound++;
			System.out.println( "[ALLB] killing round " + killRound );
			for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : new ArrayList<>( Dungeon.level.mobs )) {
				if (m.isAlive()) { try { if (killRound < 3 && m.properties().contains( com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS )) m.damage( Math.max( 1, m.HT * 4 / 10 ), Dungeon.hero ); else m.die( Dungeon.hero ); } catch (Throwable e) { System.out.println( "[ALLB] FAIL killing " + m.getClass().getSimpleName() + " on " + Dungeon.level.getClass().getSimpleName() + " " + e ); e.printStackTrace( System.out ); } }
			}
		}
		if (time > 10f && !exitTried) {
			exitTried = true;
			try {
				LevelTransition ex = Dungeon.level.getTransition( LevelTransition.Type.REGULAR_EXIT );
				if (ex != null) {
					boolean went = Dungeon.level.activateTransition( Dungeon.hero, ex );
					System.out.println( "[ALLB] used the exit, went " + went );
				}
			} catch (Throwable e) {
				System.out.println( "[ALLB] exit lookup failed " + e );
			}
		}
		if (time > 14f) {
			capture( String.format( "allb_%03d_%s", target, Dungeon.level.getClass().getSimpleName() ) );
			killRound = 0;
			exitTried = false;
			earlyShot = false;
			System.out.println( "[ALLB] ok " + target );
			target++;
			targetStage = 0;
			time = 0;
		}
	}

	private static int diamondStep = 0;

	private static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DiamondKnight diamondBoss(){
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DiamondKnight) {
				return (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DiamondKnight) m;
			}
		}
		return null;
	}

	private static boolean diamondInScene( com.watabou.noosa.Gizmo g ){
		while (g.parent != null) g = g.parent;
		return g == Game.scene();
	}

	private static void diamondLog( String what ){
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DiamondKnight b = diamondBoss();
		com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel l = (com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel) Dungeon.level;
		System.out.println( "[DIAM] " + what + " state " + l.pro + (b == null ? " no boss" : " HP " + b.HP + "/" + b.HT + " phase " + b.phase + " pos " + b.pos
				+ " sprite " + (b.sprite == null ? "null" : b.sprite.getClass().getSimpleName() + " alpha " + b.sprite.alpha() + " visible " + b.sprite.visible
				+ " parent " + (b.sprite.parent != null) + " xy " + b.sprite.x + "," + b.sprite.y
				+ " frame " + b.sprite.frame().left + "," + b.sprite.frame().top + "," + b.sprite.frame().right + "," + b.sprite.frame().bottom + " cls2 " + b.sprite.getClass().getName() + " ox " + b.sprite.origin.x + " wh " + b.sprite.width + "x" + b.sprite.height + " scale " + b.sprite.scale
				+ " mul " + b.sprite.rm + "," + b.sprite.gm + "," + b.sprite.bm + "," + b.sprite.am + " add " + b.sprite.ra + "," + b.sprite.ga + "," + b.sprite.ba + "," + b.sprite.aa
				+ " tex " + (b.sprite.texture == null ? "null" : b.sprite.texture.width + "x" + b.sprite.texture.height)
				+ " tier " + Dungeon.hero.tier() + " cls " + Dungeon.hero.heroClass
				+ " inScene " + diamondInScene( b.sprite )) ) );
	}

	private static boolean finalSwallowed = false;
	private static int cthuStep = 0;
	private static float cthuFileAt = 0;
	private static com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob cthuWnd;

	private static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu cthuBoss(){
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs)
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu) return (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu) m;
		return null;
	}

	private static void cthuShot( String name ){
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu b = cthuBoss();
		System.out.println( "[CTHU] " + name + (b == null ? " no boss" : " HP " + b.HP + "/" + b.HT + " phase " + b.phase() + " awake " + b.awake() + " " + b.debug()
				+ " sprite " + (b.sprite == null ? "null" : b.sprite.x + "," + b.sprite.y + " " + b.sprite.width() + "x" + b.sprite.height()))
				+ " hero " + Dungeon.hero.pos + " buffs " + Dungeon.hero.buffs() );
		capture( name );
	}

	//each thing he does, and how long after it starts to take a picture. The hero is put back in the same place before each
	private static final Object[][] CTHU = Boolean.getBoolean( "onyx.gallery.looks" ) ? looks() : new Object[][]{
			{ "burst", .1f, .5f }, { "land", .06f, .15f, .3f, .8f }, { "root", .2f }, { "strike", .06f, .3f, .7f, 1.2f }, { "drag", .4f }, { "land", .15f, .3f, .5f, .9f },
			{ "burst3", .5f }, { "land", .15f, .5f, 1.1f }, { "gaze", .3f, .7f }, { "follow", .1f, .5f, 2.5f }, { "unhide", .15f, .6f }, { "wake", .3f, .6f, .9f },
			{ "beams", .3f, .8f }, { "land", .1f, .25f, .5f }, { "steal", .1f, .25f, .4f, .55f, .7f, 1f }, { "use", .4f }, { "used", .1f, .3f }, { "strike", .3f },
			{ "sick", .3f }, { "cleanse", .15f, .3f, .5f, .7f, .9f, 1.1f, 1.4f }, { "status", .4f, .8f }, { "land", .1f, .3f, .6f }, { "split", 2f, 4.5f },
			{ "blast", .3f, .9f }, { "land", .1f, .3f, .6f }, { "all", .4f, .9f }, { "land", .1f, .3f, .6f }, { "all", .4f }, { "land", .15f, .5f }, { "gaze", .3f, .7f }, { "follow", .5f }, { "unhide", .6f }, { "colours", .3f, .6f }, { "world", .6f }, { "info", .5f }, { "die", 1f, 1.8f, 2.6f, 6f } };
	//-Donyx.gallery.looks=true pictures the arena in every ground his roar can give it
	private static Object[][] looks(){
		Object[][] all = new Object[com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel.GROUNDS.length][];
		for (int i = 0; i < all.length; i++) all[i] = new Object[]{ "ground " + i, .25f };
		return all;
	}
	private static int cthuShotAt = 0, cthuUi;

	private static void cthuDo( String what, com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel l, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu b ){
		if (what.startsWith( "ground " )){
			l.loadWorld( "environment/worlds/tiles_" + com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel.GROUNDS[Integer.parseInt( what.substring( 7 ) )] + ".png", com.shatteredpixel.shatteredpixeldungeon.Assets.Environment.WATER_HALLS );
			b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.BURST, Dungeon.hero.pos );
			return;
		}
		switch (what){
			case "burst": case "burst3": b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.BURST, Dungeon.hero.pos ); break;
			case "drag": b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.DRAG, Dungeon.hero.pos ); break;
			case "beams": b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.BEAMS, Dungeon.hero.pos ); break;
			case "blast": b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.BLAST, Dungeon.hero.pos ); break;
			case "status": b.testLoad( b.loaded() ); b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.STATUS, Dungeon.hero.pos ); break;
			case "land":
				//out from under it, so it finds nobody
				cthuPlace( 41 * 28 + 25 );
				b.testAct();
				break;
			case "strike":
				for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : new ArrayList<>( l.mobs ))
					if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuRoot)) m.damage( 10, Dungeon.hero );
				break;
			case "root":
				for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : new ArrayList<>( l.mobs ))
					if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuRoot) m.damage( 10, Dungeon.hero );
				break;
			case "steal":
				com.shatteredpixel.shatteredpixeldungeon.items.Item wand = new com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast();
				wand.collect();
				Dungeon.quickslot.setSlot( 1, wand );
				System.out.println( "[CTHU] took the wand " + b.thief().take( Dungeon.hero, wand, 41 * 26 + 25 ) );
				break;
			case "colours": {
				int n = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuStatus.values().length;
				b.testLoad( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuStatus.values()[com.watabou.utils.Random.Int( n )] );
				b.testAim( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.STATUS, Dungeon.hero.pos );
				break;
			}
			case "use": case "used": b.thief().busy(); b.thief().act( Dungeon.hero ); break;
			case "gaze":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.class, 20f );
				b.testAct();
				System.out.println( "[CTHU] invisible in his light " + Dungeon.hero.invisible + " lit " + b.lights( Dungeon.hero ) );
				break;
			case "follow":
				cthuPlace( 41 * 25 + 27 );
				break;
			case "unhide":
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.detach( Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.class );
				System.out.println( "[CTHU] lit once seen " + b.lights( Dungeon.hero ) );
				break;
			case "wake": l.cthulhuWakes(); b.wake(); break;
			case "sick":
				//on his bar in time for the cleanse
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( b, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness.class, 50f );
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( b, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable.class, 50f );
				com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.refreshBoss();
				break;
			case "cleanse": b.testCleanse(); break;
			case "split": b.testReady(); b.damage( b.HP - b.HT / 2 + 1, Dungeon.hero ); break;
			case "world": b.roar(); break;
			case "all": b.testAll(); break;
			case "info":
				cthuWnd = new com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob( b );
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show( cthuWnd );
				break;
			case "die": if (cthuWnd != null) cthuWnd.hide(); b.die( Dungeon.hero ); break;
		}
	}

	private static int soakTurns = 0, soakStrikes = 0;
	private static float soakLog = 0, soakLast = 0;

	//steps about near the pit, strikes every standing tentacle, hides now and then, and wears him down a little each turn
	private static int laserRun = 0, laserShots = 0;
	private static float laserNext = 0;
	private static void laser(){
		if (time < laserNext) return;
		laserNext = time + 0.4f;
		if (Game.scene() instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.CthulhuEndScene) {
			if (laserRun == 2) return;
			laserRun = 2;
			capture( "ending" );
			System.out.println( "[LASER] ending shown" );
			((com.shatteredpixel.shatteredpixeldungeon.scenes.CthulhuEndScene) Game.scene()).end();
			return;
		}
		if (Dungeon.hero == null || Dungeon.level == null) return;
		if (!Dungeon.hero.isAlive()) {
			if (laserRun != 0) { capture( "died" ); LaserPractice.start(); laserNext = time + 3f; return; }
			laserRun = 1;
			laserNext = time + 5f;
			System.out.println( "[LASER] died, slot " + GamesInProgress.curSlot + ", free slot " + GamesInProgress.firstEmpty() );
			return;
		}
		if (laserRun == 1 && Dungeon.hero.HP > 0 && laserShots >= 0) { laserShots = -1; System.out.println( "[LASER] second try" ); }
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs.toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0] )) {
			if (!(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye)) continue;
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye eye = (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye) m;
			if (eye.choosing()) { System.out.println( "[LASER] got through it" ); eye.say( 0 ); return; }
			com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuDodgeView.steer = laserRun == 0 ? new float[]{ 0, 0 }
					: new float[]{ com.watabou.utils.Random.Int( 3 ) - 1, com.watabou.utils.Random.Int( 3 ) - 1 };
			if (laserRun == 0 && laserShots++ % 8 == 1) {
				capture( "laser_" + laserShots );
				System.out.println( "[LASER] fighting " + eye.fighting() + ", health " + Dungeon.hero.HP + " of " + Dungeon.hero.HT );
			}
			if (laserRun == 1) Dungeon.hero.HP = Dungeon.hero.HT;
		}
	}

	private static void cthuSoak( com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel l ){
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu b = cthuBoss();
		//-Donyx.gallery.mortal=true stands still in the eye room and dies there
		if (!Boolean.getBoolean( "onyx.gallery.mortal" ) || !com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel.inHead( Dungeon.hero.pos )) Dungeon.hero.HP = Dungeon.hero.HT;
		//inside his head, -Donyx.gallery.spare=true lets the eye live
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : l.mobs.toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0] )) {
			if (!(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye)) continue;
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye eye = (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye) m;
			if (eye.talking()) {
				if (soakTalk == 0) soakTalk = time + 1.5f;
				if (time < soakTalk) return;
				capture( "talk_" + soakPage );
				System.out.println( "[SOAK] the eye talks, page " + soakPage );
				soakTalk = time + 1f;
				eye.say( !eye.choosing() ? soakPage++ % 2 : Boolean.getBoolean( "onyx.gallery.spare" ) ? 0 : 1 );
				return;
			}
			if (eye.fighting()) {
				//runs about, and never dies of it
				if (time > soakDodge) {
					soakDodge = time + 0.4f;
					com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuDodgeView.steer = new float[]{ com.watabou.utils.Random.Int( 3 ) - 1, com.watabou.utils.Random.Int( 3 ) - 1 };
					if (Boolean.getBoolean( "onyx.gallery.mortal" )) {
						com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuDodgeView.steer = new float[]{ 0, 0 };
						System.out.println( "[SOAK] stands still with " + Dungeon.hero.HP + " health" );
					}
					if (++soakEye % 5 == 1) capture( String.format( "eye_%03d", soakEye ) );
				}
				return;
			}
		}
		if (time > soakLog) {
			soakLog = time + 5;
			System.out.println( "[SOAK] turns " + soakTurns + " strikes " + soakStrikes + " mobs " + l.mobs.size() + (b == null ? " dead" : " HP " + b.HP + " phase " + b.phase() + " wounds " + b.wounds() + " " + b.debug()) );
			StringBuilder on = new StringBuilder();
			for (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff f : Dungeon.hero.buffs()) on.append( f.getClass().getSimpleName() ).append( ' ' ).append( f.cooldown() ).append( ", " );
			System.out.println( "[SOAK]   hero paralysed " + Dungeon.hero.paralysed + " next turn in " + Dungeon.hero.cooldown() + " buffs " + on );
			capture( "soak_" + (int) time );
		}
		if (b == null || !b.isAlive()) {
			//the ending takes over the screen a moment later
			if (soakGone == 0) soakGone = time + 5f;
			if (time < soakGone) return;
			capture( "after" );
			System.out.println( "[SOAK] he died after " + soakTurns + " turns, longest wait for a turn " + soakLast + " s, exit " + l.exit + " locked " + l.locked );
			Gdx.app.exit();
			return;
		}
		if (!Dungeon.hero.ready) { soakWait += Game.elapsed; soakLast = Math.max( soakLast, soakWait ); return; }
		soakWait = 0;
		soakTurns++;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : l.mobs.toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0] )) {
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuRoot)) {
				//lets him use what he took for a while first
				if (((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm) m).held() != null && soakTurns % 7 != 0) { if (soakTurns % 3 == 0) capture( "held_" + soakTurns ); continue; }
				m.damage( 12, Dungeon.hero ); soakStrikes++; break;
			}
		}
		if (soakTurns % 9 == 0) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.class, 20f );
		if (soakTurns % 12 == 0) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( b, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness.class, 50f );
		b.damage( Integer.getInteger( "onyx.gallery.wear", 8 ), Dungeon.hero );
		int to = -1;
		if (soakTurns % 2 == 0) for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = Dungeon.hero.pos + n;
			if (l.passable[c] && com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c ) == null && l.distance( c, 41 * 21 + 20 ) <= 9 && com.watabou.utils.Random.Int( 3 ) == 0) to = c;
		}
		if (to < 0 || !Dungeon.hero.handle( to )) Dungeon.hero.rest( false );
		else Dungeon.hero.next();
	}
	private static float soakEnd = 0, soakGone = 0;
	private static float soakWait = 0, soakTalk = 0;
	private static float soakDodge = 0;
	private static int soakPage = 0, soakEye = 0;

	private static void cthuPlace( int cell ){
		Dungeon.hero.pos = cell;
		Dungeon.hero.sprite.interruptMotion();
		Dungeon.hero.sprite.place( cell );
		Dungeon.observe();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
	}

	//no turns pass, each thing is started by hand and pictured
	private static void cthulhu(){
		if (Dungeon.hero != null) Dungeon.hero.HP = Dungeon.hero.HT;
		if (cthuStep == 0) {
			if (time < 1.5f || Dungeon.hero == null || !Dungeon.hero.ready) return;
			cthuStep = 1;
			//-Donyx.gallery.ui=0 pictures it with the small interface
			cthuUi = SPDSettings.interfaceSize();
			if (System.getProperty( "onyx.gallery.ui" ) != null) SPDSettings.interfaceSize( Integer.getInteger( "onyx.gallery.ui", cthuUi ) );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu.noMonsters = true;
			com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.travel(
					com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel::new );
			time = 0;
			return;
		}
		if (!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel)) { time = 0; return; }
		com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel l = (com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel) Dungeon.level;
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu b = cthuBoss();
		try {
			if (cthuStep == 1) {
				if (time < 1.5f) return;
				cthuStep = 2;
				l.progress();
				com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar.assignBoss( cthuBoss() );
				cthuPlace( 41 * 27 + 16 );
				cthuFileAt = time + 0.8f;
				return;
			}
			if (time < cthuFileAt) return;
			int n = cthuStep - 2;
			if (n >= CTHU.length) {
				LevelTransition ex = l.getTransition( LevelTransition.Type.REGULAR_EXIT );
				System.out.println( "[CTHU] exit " + l.exit + " locked " + l.locked + " to depth " + (ex == null ? "none" : ex.destDepth) );
				System.out.println( "[CTHU] all done" );
				if (System.getProperty( "onyx.gallery.ui" ) != null) SPDSettings.interfaceSize( cthuUi );
				Gdx.app.exit();
				return;
			}
			if (cthuShotAt == 0) {
				if (n == 0) cthuShot( "cthu_00_asleep" );
				if (b == null) { System.out.println( "[CTHU] FAIL no boss" ); Gdx.app.exit(); return; }
				if (!"slam".equals( CTHU[n][0] )) cthuPlace( 41 * 27 + 16 );
				cthuDo( (String) CTHU[n][0], l, b );
				cthuFileAt = time + (Float) CTHU[n][1];
				cthuShotAt = 1;
				return;
			}
			cthuShot( String.format( "cthu_%02d_%s_%d", n + 1, CTHU[n][0], cthuShotAt ) );
			cthuShotAt++;
			if (cthuShotAt < CTHU[n].length) cthuFileAt = time + (Float) CTHU[n][cthuShotAt] - (Float) CTHU[n][cthuShotAt - 1];
			else {
				cthuShotAt = 0;
				cthuStep++;
				cthuFileAt = time + 0.9f;
			}
		} catch (Throwable e) {
			System.out.println( "[CTHU] FAIL at step " + cthuStep + " " + e );
			e.printStackTrace( System.out );
			cthuShotAt = 0;
			cthuStep++;
		}
	}

	private static void diamond(){
		if (Dungeon.hero != null) Dungeon.hero.HP = Dungeon.hero.HT;
		if (diamondStep == 0) {
			if (time < 1.5f || Dungeon.hero == null || !Dungeon.hero.ready) return;
			diamondStep = 1;
			com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.travel(
					com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel::new );
			time = 0;
			return;
		}
		if (!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel)) { time = 0; return; }
		com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel l = (com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel) Dungeon.level;
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DiamondKnight b = diamondBoss();
		//turns only pass while the hero acts
		if (diamondStep >= 2 && Dungeon.hero.ready) Dungeon.hero.rest( false );
		try {
			if (diamondStep == 1 && time > 2f) {
				diamondStep = 2;
				l.progress();
				diamondLog( "fight started" );
			} else if (diamondStep == 2 && time > 4f) {
				diamondStep = 3;
				diamondLog( "before maze" );
				capture( "diam_1_start" );
				if (b != null) b.damage( b.HP - 355, Dungeon.hero );
			} else if (diamondStep == 3 && time > 6f) {
				diamondStep = 4;
				diamondLog( "maze opened" );
				capture( "diam_2_maze" );
				com.shatteredpixel.shatteredpixeldungeon.MagicLingStats.TPDoorDieds = true;
				com.shatteredpixel.shatteredpixeldungeon.MagicLingStats.KillMazeMimic = 5;
				l.occupyCell( Dungeon.hero );
			} else if (diamondStep == 4 && time > 8f) {
				diamondStep = 5;
				diamondLog( "after maze" );
				capture( "diam_3_aftermaze" );
				if (b != null) b.damage( b.HP - 238, Dungeon.hero );
			} else if (diamondStep == 5 && time > 10f) {
				diamondStep = 6;
				diamondLog( "at 240" );
				capture( "diam_4_240" );
				if (b != null) b.damage( b.HP - 195, Dungeon.hero );
			} else if (diamondStep == 6 && time > 13f) {
				diamondStep = 7;
				diamondLog( "copy phase" );
				capture( "diam_5_copy" );
			} else if (diamondStep == 7 && time > 14f) {
				System.out.println( "[DIAM] done" );
				Gdx.app.exit();
			}
		} catch (Throwable e) {
			System.out.println( "[DIAM] FAIL at step " + diamondStep + " " + e );
			e.printStackTrace( System.out );
			diamondStep++;
		}
	}

	private static int dragonStep = 0;

	private static int dragonSprites( com.watabou.noosa.Group g ){
		int n = 0;
		java.util.List<com.watabou.noosa.Gizmo> members;
		try {
			java.lang.reflect.Field f = com.watabou.noosa.Group.class.getDeclaredField( "members" );
			f.setAccessible( true );
			members = new java.util.ArrayList<>( (java.util.List<com.watabou.noosa.Gizmo>) f.get( g ) );
		} catch (Exception e) {
			return -1;
		}
		for (com.watabou.noosa.Gizmo m : members) {
			if (m instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.DragonSprite && m.alive && m.visible) n++;
			else if (m instanceof com.watabou.noosa.Group) n += dragonSprites( (com.watabou.noosa.Group) m );
		}
		return n;
	}

	private static void dragonLog( String what ){
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Dragon d = com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel.dragon;
		System.out.println( "[DRAG] " + what + " state " + com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel.state
				+ (d == null ? " no dragon" : " HP " + d.HP + "/" + d.HT + " pos " + d.pos + " inLevel " + Dungeon.level.mobs.contains( d ))
				+ " hero " + Dungeon.hero.pos + " sprites " + dragonSprites( Game.scene() ) + " exit " + Dungeon.level.exit() + " sealed " + Dungeon.level.locked );
	}

	private static void dragonMove( int cell ){
		Dungeon.hero.pos = cell;
		Dungeon.hero.sprite.place( cell );
		Dungeon.level.occupyCell( Dungeon.hero );
		Dungeon.observe();
	}

	private static void dragonHurt( int toHP ){
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Dragon d = com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel.dragon;
		if (d != null && d.HP > toHP) d.damage( d.HP - toHP, Dungeon.hero );
	}

	private static void dragon(){
		if (Dungeon.hero != null) Dungeon.hero.HP = Dungeon.hero.HT;
		if (dragonStep == 0) {
			if (time < 1.5f || Dungeon.hero == null || !Dungeon.hero.ready) return;
			dragonStep = 1;
			com.shatteredpixel.shatteredpixeldungeon.levels.SpecialFloors.travel(
					com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel::new );
			time = 0;
			return;
		}
		if (dragonStep == 10 && !(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel) && time > 3f) {
			System.out.println( "[DRAG] went down the exit to depth " + Dungeon.depth + ", " + Dungeon.level.getClass().getSimpleName() );
			capture( "drag_9_below" );
			Gdx.app.exit();
			return;
		}
		if (!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel)) { if (dragonStep != 10) time = 0; return; }
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Dragon d = com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel.dragon;
		int w = Dungeon.level.width();
		//turns only pass while the hero acts
		if (dragonStep >= 2 && Dungeon.hero.ready) Dungeon.hero.rest( false );
		try {
			if (dragonStep == 1 && time > 2f) {
				dragonStep = 2;
				capture( "drag_0_arrive" );
				dragonMove( 20 * w + 10 );
				dragonLog( "walked into the hall" );
			} else if (dragonStep == 2 && time > 5f) {
				dragonStep = 3;
				dragonLog( "fire rings" );
				capture( "drag_1_rings" );
				//the rings have to finish before the dragon can pass three quarters, as in play
				java.lang.reflect.Field f = d.getClass().getDeclaredField( "fireComplete" );
				f.setAccessible( true );
				f.setBoolean( d, true );
				dragonHurt( 3 * (d.HT / 4) + 1 );
				dragonHurt( 3 * (d.HT / 4) - 2 );
				dragonLog( "jumped" );
			} else if (dragonStep == 3 && time > 7f) {
				dragonStep = 4;
				dragonLog( "fire wave" );
				capture( "drag_2_jump" );
			} else if (dragonStep == 4 && time > 10f) {
				dragonStep = 5;
				dragonLog( "fire wave later" );
				capture( "drag_3_wave" );
				if ("half".equals( System.getProperty( "onyx.gallery.dragon" ) )) {
					//the other way out of stage two, beating the dragon to half before reaching the trap
					dragonHurt( d.HT / 2 - 1 );
					dragonLog( "hurt to half" );
				} else {
					dragonMove( 24 * w + 19 );
					dragonLog( "stepped on the trap" );
				}
			} else if (dragonStep == 5 && time > 13f) {
				dragonStep = 6;
				dragonLog( "maze" );
				capture( "drag_4_maze" );
				if (com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel.state == com.shatteredpixel.shatteredpixeldungeon.levels.DragonBossLevel.State.MAZE) {
					dragonMove( 3 * w + 21 );
					dragonLog( "left the maze" );
				}
			} else if (dragonStep == 6 && time > 16f) {
				dragonStep = 7;
				dragonLog( "arena" );
				capture( "drag_5_arena" );
				dragonHurt( 0 );
				dragonLog( "dragon beaten" );
			} else if (dragonStep == 7 && time > 19f) {
				dragonStep = 8;
				dragonLog( "end" );
				capture( "drag_6_end" );
				//stand next to the way down so the picture shows it
				int exit = Dungeon.level.exit();
				dragonMove( exit - w );
				System.out.println( "[DRAG] exit cell " + exit + " terrain " + Dungeon.level.map[exit] + " transition " + Dungeon.level.getTransition( exit )
						+ " passable " + Dungeon.level.passable[exit] + " mapped " + Dungeon.level.mapped[exit] + " visited " + Dungeon.level.visited[exit] );
			} else if (dragonStep == 8 && time > 21f) {
				dragonStep = 9;
				capture( "drag_7_exit" );
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.resetMap();
			} else if (dragonStep == 9 && time > 21.6f) {
				dragonStep = 10;
				capture( "drag_8_exit_redrawn" );
				int ex = Dungeon.level.exit();
				System.out.println( "[DRAG] hero " + Dungeon.hero.pos + " fov " + Dungeon.level.heroFOV[ex] + " visited " + Dungeon.level.visited[ex]
						+ " losBlocking " + Dungeon.level.losBlocking[ex] + " below " + Dungeon.level.map[ex + w] + " depth " + Dungeon.depth );
				Dungeon.hero.handle( ex );
			} else if (dragonStep == 10 && time > 24f) {
				System.out.println( "[DRAG] after walking onto the exit, depth " + Dungeon.depth + " level " + Dungeon.level.getClass().getSimpleName() + " scene " + Game.scene().getClass().getSimpleName() );
				System.out.println( "[DRAG] done" );
				Gdx.app.exit();
			}
		} catch (Throwable e) {
			System.out.println( "[DRAG] FAIL at step " + dragonStep + " " + e );
			e.printStackTrace( System.out );
			dragonStep++;
		}
	}

	private static void jump(){
		int region = WorldShuffle.regionOf(world);
		Dungeon.sandboxWorld = world;
		InterlevelScene.mode = InterlevelScene.Mode.SANDBOX;
		InterlevelScene.returnDepth = DEPTHS[region == WorldShuffle.ANY_REGION ? 0 : region];
		time = 0;
		shot = false;
		Game.switchScene( InterlevelScene.class );
	}

	private static int heroStep = -1;
	private static float heroTime = 0;

	/** Called once per frame on the hero select screen. Picks each hero class a few frames apart, [HERO] lines show the last one picked. */
	public static void onHeroSelect( com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene scene ){
		if (!active() || !"heroselect".equals(System.getProperty("onyx.gallery.only"))) return;
		heroTime += Game.elapsed;
		if (heroTime < 0.4f) return;
		heroTime = 0;
		HeroClass[] all = HeroClass.values();
		if (heroStep >= 0 && heroStep < all.length) {
			System.out.println("[HERO] drawn " + all[heroStep].name());
			if (heroStep == 0 || all[heroStep].name().startsWith("RBA_ARIS") || all[heroStep] == HeroClass.RAT_KING) {
				capture("hero_" + all[heroStep].name());
			}
		}
		heroStep++;
		if (heroStep >= all.length) {
			System.out.println("[HERO] done");
			Gdx.app.exit();
			return;
		}
		System.out.println("[HERO] picking " + all[heroStep].name());
		scene.gallerySelect(all[heroStep]);
		System.out.println("[HERO] picked " + all[heroStep].name());
	}

	static void capture( String name ){
		Pixmap pixmap = Pixmap.createFromFrameBuffer( 0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight() );
		PixmapIO.writePNG( Gdx.files.absolute( DIR + "/" + name + ".png" ), pixmap, 6, true );
		pixmap.dispose();
	}

}
