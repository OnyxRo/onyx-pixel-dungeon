package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredBrute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PuzzleGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PuzzleRoom;
import com.watabou.utils.Random;

import java.util.ArrayList;

//prismatic, Prismatic PD's city puzzle floor (its floor 21). A maze of fleecing traps with sheep to clear a path,
//a flooded room of monsters guarding a pile of stones, and an optional pad room in front of an artifact.
//The mod gave the pad room stage 1 but only counted stage 0, so its door never opened. Here the room is stage 0.
//reset data 0 is the artifact taken, 1 the stones taken.
public class CityPuzzleLevel extends PuzzleLevel {

	private static final int WIDTH = 53;
	public static final int ARTIFACT_POS = 47 + 27 * WIDTH;
	public static final int STONES_POS = 5 + 35 * WIDTH;

	PuzzleRoom hardcodedRoom;
	PuzzleRoom optionalRoom1;

	String stringMap = ""
			+ "WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWE      d   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWa          f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWWWWWWWWWW"
			+ "WWWWWWWWWWW   f  af   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f  af a f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW  af   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWWWWWWWWWW"
			+ "WWWWWWWWWWW   f  afa  f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWv af   f   f  afa  f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffXfffffffffffffffWWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f  afa  f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f  af   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   faaaf   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f  hfh  fa  f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f  hfh  f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWW     WWW"
			+ "WWWWWWWWWWW   f   f   f   f   f  af   f   WWW     WWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWW  p  WWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWW     WWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWW     WWW"
			+ "WWWWWWWWWWW   f   f   f   f   f  vf   f   WWWWWDWWWWW"
			+ "WWWWWWWWWWWfffffffffffffffffffffffffffffffWWWWW WWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f h f   f   WWWWWLWWWWW"
			+ "WSwwwwwwwSW   f   f   f   f   f   f   f   WS       SW"
			+ "WwwwwwwwwwW   f   f   f   f   f   f a f   W         W"
			+ "WwwwwpwwwwWfffffffffffffffffffffffffffffffW         W"
			+ "WwwwwwwwwwW   f   f   f   f   f   f a f   W         W"
			+ "WwwwwwwwwwW   f   f   f   f   f   f   f   W         W"
			+ "WwwwwwwwwwW   f   f   f   f   f   f a f   W         W"
			+ "WwwwwwwwwwWfffffffffffffffffffffffffffffffW         W"
			+ "WwwwwwwwwwW   f   f   f   f   f   f   f   W         W"
			+ "WS       SW   f   f   f   f   f   f a f   WS       SW"
			+ "WWWWWDWWWWW   f   f   f   f   f   f   f   WWWWWDWWWWW"
			+ "WWWWW WWWWWfffffffffffffffffffffffffffffffWWWWW WWWWW"
			+ "WWWWW WWWWW   f   f   f  hf   f   f   f   WWWWW WWWWW"
			+ "WWWWW     D   f   f   f   f   f   f   f   D     WWWWW"
			+ "WWWWWWWWWWW   f   f   f   f   f   f   f   WWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW"
			;

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
		viewDistance = 24;
		usesHardCodedPressurePads = false;
	}

	public CityPuzzleLevel(){
		MAP_START = HardcodedMapHelper.mapStringToMapIntArray(stringMap);
	}

	@Override
	protected int mapWidth(){
		return WIDTH;
	}

	@Override
	protected int resetDataSize(){
		return 2;
	}

	@Override
	protected void setup(){
		hardcodedRoom = HardcodedMapHelper.mapStringToPuzzleRoom(stringMap, 0);
		optionalRoom1 = PuzzleGenerator.generatePuzzleRoom(7, 7, 14, WIDTH, 44, 34, 0, new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, this);
		padsPerStage = new int[]{optionalRoom1.getPressurePads().size()};
		stageDoors = new int[]{0};
	}

	@Override
	protected void placeRooms(){
		placeTraps(hardcodedRoom.getTraps());
		placePads(optionalRoom1.getPressurePads());
	}

	@Override
	protected void createMobs(){
		addSheep(hardcodedRoom.getSheep());
		addSheep(optionalRoom1.getSheep());
		//the mod also had jellyfish here, which it never finished
		Mob[] floodedRoomMobs = {new Piranha(), new Piranha(), new ArmoredBrute(), new ArmoredBrute(), new Shaman.BlueShaman(), new Shaman.RedShaman()};
		for (Mob b : floodedRoomMobs) {
			int pos;
			do {
				pos = Random.Int(1, 9) + Random.Int(34, 40) * WIDTH;
			} while (findMob(pos) != null || pos == STONES_POS || !passable[pos]);
			b.pos = pos;
			mobs.add(b);
		}
	}

	@Override
	protected void createItems(){
		if (resetData(0) == 0) {
			drop(new PotionOfExperience(), ARTIFACT_POS);
			drop(Generator.random(Generator.Category.ARTIFACT), ARTIFACT_POS);
		}
		if (resetData(1) == 0) {
			drop(new StoneOfBlink(), STONES_POS);
			drop(new StoneOfBlast(), STONES_POS);
			drop(new StoneOfFlock(), STONES_POS);
			drop(new StoneOfAugmentation(), STONES_POS);
			drop(new StoneOfShock(), STONES_POS);
			drop(new ScrollOfEnchantment(), STONES_POS);
		}
	}

	@Override
	protected ArrayList<Integer> collectResetData(){
		ArrayList<Integer> data = super.collectResetData();
		if (!heapHas(ARTIFACT_POS, Artifact.class)) data.set(0, 1);
		if (!heapHas(STONES_POS, ScrollOfEnchantment.class)) data.set(1, 1);
		return data;
	}

	@Override
	public String tilesTex(){
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_CITY;
	}
}
