/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. The arena the hard DM-300 waits in, a hand made
 * caves floor with a pillared middle. Stepping off the entrance seals the floor and drops the boss
 * in near the exit. The key it leaves opens the way out.
 *
 * The mod's levels carry no music of their own, so this one would have been silent. It plays the
 * caves boss track while sealed and the ordinary caves tracks either side of the fight.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HardDM300Level extends Level {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;

		viewDistance = Math.max(viewDistance, 12);
	}

	private int status = 0;
	private static final int START = 0;
	private static final int FIGHTING = 1;
	private static final int WON = 2;
	private static final int ERROR = 9999999;

	private void progress(){
		if(status == START){
			status = FIGHTING;
		}else if(status == FIGHTING){
			status = WON;
		}else{
			status = ERROR;
		}
	}

	public int getStatus(){return status;}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "level_status", status );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		status = bundle.getInt("level_status");
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	//the mod's levels have no music of their own, so the floor would have been silent
	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get(CavesLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(CavesLevel.class, "high_grass_name");
			case Terrain.WATER:
				return Messages.get(CavesLevel.class, "water_name");
			case Terrain.STATUE:
				//the city statues are used
				return Messages.get(CityLevel.class, "statue_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return super.tileDesc( tile ) + "\n\n" + Messages.get(CavesBossLevel.class, "water_desc");
			case Terrain.ENTRANCE:
				return Messages.get(CavesLevel.class, "entrance_desc");
			case Terrain.EXIT:
				//the city exit is used
				return Messages.get(CityLevel.class, "exit_desc");
			case Terrain.HIGH_GRASS:
				return Messages.get(CavesLevel.class, "high_grass_desc");
			case Terrain.WALL_DECO:
				return Messages.get(CavesLevel.class, "wall_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(CavesLevel.class, "bookshelf_desc");
			case Terrain.STATUE:
				return Messages.get(CityLevel.class, "statue_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	private static final int WIDTH = 21;
	private static final int HEIGHT = 23;

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);
		map = MAP.clone();

		buildFlagMaps();
		cleanWalls();

		for(int i=4*WIDTH;i<length-4*WIDTH;++i){
			if(!solid[i]) {
				if (Random.Int(100) < 15) {
					map[i] = Terrain.INACTIVE_TRAP;
					Trap t = new ToxicTrap().reveal();
					t.active = false;
					setTrap(t, i);
				}
			}
		}

		int entranceCell = 10 + 19*WIDTH;
		int exitCell = 10 + 3*WIDTH;
		this.entrance = entranceCell;
		this.exit = exitCell;

		LevelTransition entrance = new LevelTransition(this, entranceCell, LevelTransition.Type.REGULAR_ENTRANCE);
		transitions.add(entrance);

		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		transitions.add(exit);

		map[exitCell] = Terrain.LOCKED_EXIT;

		return true;
	}

	@Override
	public void seal(){
		super.seal();

		set(entrance(), Terrain.WALL );

		Heap heap = Dungeon.level.heaps.get( entrance() );
		if (heap != null) {
			int n;
			do {
				n = entrance() + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			} while (!Dungeon.level.passable[n]);
			Dungeon.level.drop( heap.pickUp(), n ).sprite.drop( entrance() );
		}

		Char ch = Actor.findChar( entrance() );
		if (ch != null) {
			int n;
			do {
				n = entrance() + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			} while (!Dungeon.level.passable[n]);
			ch.pos = n;
			if (ch.sprite != null) ch.sprite.place(n);
		}

		GameScene.updateMap( entrance() );
		Dungeon.observe();
	}

	@Override
	public void unseal(){
		super.unseal();

		if (status == FIGHTING) progress();

		set( entrance(), Terrain.ENTRANCE );
		//the mod opened the exit with a skeleton key the boss dropped. In this base the boss unseals
		//the floor itself when it dies, so the exit has to be opened here
		if (map[exit()] == Terrain.LOCKED_EXIT) set( exit(), Terrain.UNLOCKED_EXIT );

		GameScene.updateMap();

		Dungeon.observe();
	}

	@Override
	public boolean setCellToWater(boolean includeTraps, int cell) {
		return super.setCellToWater(false, cell);
	}

	@Override
	protected void createMobs() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
		ArrayList<Item> bonesItems = Bones.get();
		if (bonesItems != null) {
			int pos;
			do {
				pos = randomRespawnCell(null);
			} while (pos == entrance());
			for (Item i : bonesItems) {
				drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		}
		Random.popGenerator();
	}

	private static final int W = Terrain.WALL;
	private static final int e = Terrain.EMPTY;

	private static final int E = Terrain.ENTRANCE;
	private static final int X = Terrain.EXIT;

	private static final int[] MAP = {
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, X, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W,
			W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
			W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, W, W, W, e, e, e, W, W, W, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W,
			W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
			W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, E, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
	};

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals(this, visuals);
		return visuals;
	}

	@Override
	public void occupyCell( Char ch ) {

		super.occupyCell( ch );

		if (status == START && ch == Dungeon.hero) {

			progress();
			seal();

			DM300Hard boss = new DM300Hard();
			boss.state = boss.WANDERING;
			boss.pos = exit() + WIDTH*2;
			GameScene.add( boss );

			Dungeon.observe();

			Camera.main.shake( 3, 0.7f );
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		}
	}

	@Override
	public int randomRespawnCell(Char ch) {
		//nothing should land outside the arena, so everything comes in beside the entrance
		int cell;
		do {
			cell = entrance() + PathFinder.NEIGHBOURS8[Random.Int(8)];
		} while (!passable[cell]);
		return cell;
	}


}
