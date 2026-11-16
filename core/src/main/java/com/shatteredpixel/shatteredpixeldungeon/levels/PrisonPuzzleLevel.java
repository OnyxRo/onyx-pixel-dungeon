package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PuzzleGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PuzzleRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FleecingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ResettingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;

import java.util.ArrayList;

//prismatic, Prismatic PD's prison puzzle floor (its floor 9). Two rooms of random pads and sheep, a scroll and a
//potion of experience at the end. reset data 0 is whether the scroll was taken.
public class PrisonPuzzleLevel extends PuzzleLevel {

	public static final int REWARD_POS = 10 + 26 * 21;

	PuzzleRoom room;
	PuzzleRoom room2;

	String stringMap = ""
			+ "WWWWWWWWWWMWWWWWWWWWW"
			+ "WWWWWWWWWSTSWWWWWWWWW"
			+ "WWWWWWWWW E WWWWWWWWW"
			+ "WWWWWWWWW   WWWWWWWWW"
			+ "WWWWWWWMW   WMWWWWWWW"
			+ "WWWWWW  WWDWW  WWWWWW"
			+ "WWWWW           WWWWW"
			+ "WWWWW           WWWWW"
			+ "WWWWWW         WWWWWW"
			+ "WWWWWW         WWWWWW"
			+ "WWWWWW         WWWWWW"
			+ "WWWWW           WWWWW"
			+ "WWWWW           WWWWW"
			+ "WWWWWW  WM MW  WWWWWW"
			+ "WWWWWWWWWMLMWWWWWWWWW"
			+ "WWWWWW  WM MW  WWWWWW"
			+ "WWWWW           WWWWW"
			+ "WWWWW      WW   WWWWW"
			+ "WWWWWW     WW  WWWWWW"
			+ "WWWWWW         WWWWWW"
			+ "WWWWWW WW      WWWWWW"
			+ "WWWWW  WW       WWWWW"
			+ "WWWWW           WWWWW"
			+ "WWWWWW  WWTWW  WWWWWW"
			+ "WWWWWWWWMWLWMWWWWWWWW"
			+ "WWWWWWWWS   SWWWWWWWW"
			+ "WWWWWWWW  p  WWWWWWWW"
			+ "WWWWWWWW     WWWWWWWW"
			+ "WWWWWWWW     WWWWWWWW"
			+ "WWWWWWWW  X  WWWWWWWW"
			+ "WWWWWWWWS   SWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWWWWW"
			;

	{
		color1 = 0x6a723d;
		color2 = 0x88924c;
		usesHardCodedPressurePads = false;
	}

	public PrisonPuzzleLevel(){
		MAP_START = HardcodedMapHelper.mapStringToMapIntArray(stringMap);
	}

	@Override
	protected int resetDataSize(){
		return 1;
	}

	@Override
	protected void setup(){
		room = PuzzleGenerator.generatePuzzleRoom(9, 7, 10, 21, 6, 6, 0, new int[0], this);
		room2 = PuzzleGenerator.generatePuzzleRoom(9, 7, 6, 21, 6, 16, 1, new int[0], this);
		stageDoors = new int[]{0, 1};
		padsPerStage = new int[]{room.getPressurePads().size(), room2.getPressurePads().size()};
		trapList = new Trap[]{new ResettingTrap().reveal(), new FleecingTrap().reveal()};
	}

	@Override
	protected void placeRooms(){
		placePads(room.getPressurePads());
		placePads(room2.getPressurePads());
	}

	@Override
	public String tilesTex(){
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	protected void createMobs(){
		addSheep(room.getSheep());
		addSheep(room2.getSheep());
	}

	@Override
	protected void createItems(){
		if (resetData(0) == 0) {
			drop(new PotionOfExperience(), REWARD_POS);
			drop(Generator.random(Generator.Category.SCROLL), REWARD_POS);
		}
	}

	@Override
	protected ArrayList<Integer> collectResetData(){
		ArrayList<Integer> data = super.collectResetData();
		if (!heapHas(REWARD_POS, Scroll.class)) data.set(0, 1);
		return data;
	}
}
