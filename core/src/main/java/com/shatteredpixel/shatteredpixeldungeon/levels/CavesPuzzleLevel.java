package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RingStatue;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PuzzleGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PuzzleRoom;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//prismatic, Prismatic PD's caves puzzle floor (its floor 15). A big room of random pads opens the way on, two side
//rooms open optional prizes, and two ring statues guard the top corners.
//reset data 0 is the wand taken, 1 and 2 the statues killed, 3 the scroll of enchantment taken, 4 the well used.
public class CavesPuzzleLevel extends PuzzleLevel {

	private static final int WIDTH = 49;
	public static final int WAND_POS = 25 + 45 * WIDTH;
	public static final int SCROLL_POS = 4 + 34 * WIDTH;
	public static final int WELL_POS = 44 + 34 * WIDTH;

	private static final Class<?>[] WATERS = {WaterOfAwareness.class, WaterOfHealth.class};

	PuzzleRoom hardcodedRoom;
	PuzzleRoom room;
	PuzzleRoom optionalRoom1;
	PuzzleRoom optionalRoom2;

	private int firstStatue = -1;
	private int secondStatue = -1;

	String stringMap = ""
			+ "WWWMWMWMWWWWWWWWWWWWWWWWWMWWWWWWWWWWWWWWMWWMMMWMW"
			+ "WS       SWWWWWWWWWWWWWW E WWWWWMWWWWWWS       SW"
			+ "W         WWWWWWWWf MWWW   WWW f  WWWWW         W"
			+ "W         WWWWWM  f   dMWDWM   f   WWWW         W"
			+ "W         WWWWW   f            f    WWW         W"
			+ "W    p    WWWWM   f            f a  WWW    p    W"
			+ "W         WWWW    f            f  a MWW         W"
			+ "W         WWWW    f   a a a a  f     WW         W"
			+ "W         WWWWfffffffffffffffffffffffWW         W"
			+ "WS       SWWWWf   f   f   f  af   f  WWS       SW"
			+ "WWWWWDWWWWWWWWf   f   f   f   f a f  WWWWWWDWWWWW"
			+ "WWWWW WWWWWWWWf   f   f   f   f  af  WWWWWW WWWWW"
			+ "WWWWW WWWWWWWWfffffffffffffffffffffffWWWWWW WWWWW"
			+ "WWWWW WWWWWWWWf   f   f   f  af   f  WWWWWW WwWWW"
			+ "WWWWW WWWWWWWWf   f   f a f   f   f  WWWWWw WWWWW"
			+ "WWWWW             f   f  af  af   f         WWWWW"
			+ "WWWWWWWWWWWWWWfffffffffffffffffffffffffWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWf   f  af   f   f   f  WWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWW a f   f   f   f   f WWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWW a f   fa  f   f   f WWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWfffffffffffffffffffWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWW f   fa  WWWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWW     fWWWWWWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWWDWWWfWWWWMWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWW  WMWWd        MWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWW                 WWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWM                   WWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWW                     WWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWM                      MWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWW                        WWWWWWWWWWWWW"
			+ "WWWWWWWWWWWW                        WWWWWWWWWWWWW"
			+ "WWWWWWWWWWWW                        WWWWWWWWWWWWW"
			+ "WWWWWWWWWWWW                        WWWWWWWWWWWWW"
			+ "WWW   WWWWWM                        WWWWWWW   WWW"
			+ "WWW p WW                                 WW p WWW"
			+ "WWW   WW WW                         WWWW WW   WWW"
			+ "WMMWLWMWLWW                         WWWWLMWWLMWWW"
			+ "WS       SWW                       WWWWS       SW"
			+ "W         WWW                      WWWW         W"
			+ "W         WWW                     WWWWW         W"
			+ "W         WWW                    WWWWWW         W"
			+ "W    p    WWWW                 WWWWWWWW    p    W"
			+ "W         WWWWW             WWWWWWWWWWW         W"
			+ "W         WWWWWWWWWWWWWWMLMWWWWWWWWWWWW         W"
			+ "W         WWWWWWWWWWWWWW   WWWWWWWWWWWW         W"
			+ "WS       SWWWWWWWWWWWWWW p WWWWWWWWWWWWS       SW"
			+ "WWWWWWWWWWWWWWWWWWWWWWWW   WWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWWWWWWWW X WWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWWWWWWWW   WWWWWWWWWWWWWWWWWWWWWW"
			+ "WWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWWW"
			;

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
		usesHardCodedPressurePads = false;
	}

	public CavesPuzzleLevel(){
		MAP_START = HardcodedMapHelper.mapStringToMapIntArray(stringMap);
	}

	@Override
	protected int mapWidth(){
		return WIDTH;
	}

	@Override
	protected int resetDataSize(){
		return 5;
	}

	@Override
	protected void setup(){
		hardcodedRoom = HardcodedMapHelper.mapStringToPuzzleRoom(stringMap, 0);
		room = PuzzleGenerator.generatePuzzleRoom(21, 15, 15, WIDTH, 14, 26, 1, new int[0], this);
		optionalRoom1 = PuzzleGenerator.generatePuzzleRoom(7, 7, 14, WIDTH, 2, 38, 2, new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, this);
		optionalRoom2 = PuzzleGenerator.generatePuzzleRoom(7, 7, 14, WIDTH, 40, 38, 3, new int[]{2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2}, this);
		stageDoors = new int[]{2, 1, 1, 3, 1};
		padsPerStage = new int[]{hardcodedRoom.getPressurePads().size(), room.getPressurePads().size(), optionalRoom1.getPressurePads().size(), optionalRoom2.getPressurePads().size()};
	}

	@Override
	protected void placeRooms(){
		placeTraps(hardcodedRoom.getTraps());
		placePads(room.getPressurePads());
		placePads(hardcodedRoom.getPressurePads());
		placePads(optionalRoom1.getPressurePads());
		placePads(optionalRoom2.getPressurePads());
		if (resetData(4) == 0) {
			map[WELL_POS] = Terrain.WELL;
			WellWater.seed(WELL_POS, 1, (Class<? extends WellWater>) Random.element(WATERS), this);
		}
	}

	@Override
	protected void createMobs(){
		addSheep(hardcodedRoom.getSheep());
		addSheep(room.getSheep());
		addSheep(optionalRoom1.getSheep());
		addSheep(optionalRoom2.getSheep());
		//batch 1's ring statue, here where the mod put it
		if (resetData(1) == 0) {
			RingStatue s = new RingStatue();
			s.pos = 43 + 5 * WIDTH;
			mobs.add(s);
			firstStatue = s.id();
		}
		if (resetData(2) == 0) {
			RingStatue s = new RingStatue();
			s.pos = 5 + 5 * WIDTH;
			mobs.add(s);
			secondStatue = s.id();
		}
	}

	@Override
	protected void createItems(){
		if (resetData(0) == 0) {
			Item wand = Generator.random(Generator.Category.WAND);
			wand.upgrade();
			wand.cursed = wand.cursedKnown = true;
			drop(new PotionOfExperience(), WAND_POS);
			drop(wand, WAND_POS);
		}
		if (resetData(3) == 0) {
			drop(new ScrollOfEnchantment(), SCROLL_POS);
		}
	}

	private boolean statueAlive( int id ){
		if (id == -1) return false;
		Actor a = Actor.findById(id);
		return a instanceof Char && ((Char) a).isAlive();
	}

	@Override
	protected ArrayList<Integer> collectResetData(){
		ArrayList<Integer> data = super.collectResetData();
		if (!heapHas(WAND_POS, Wand.class)) data.set(0, 1);
		if (!statueAlive(firstStatue)) data.set(1, 1);
		if (!statueAlive(secondStatue)) data.set(2, 1);
		if (!heapHas(SCROLL_POS, ScrollOfEnchantment.class)) data.set(3, 1);
		if (map[WELL_POS] != Terrain.WELL) data.set(4, 1);
		return data;
	}

	@Override
	public String tilesTex(){
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex(){
		return Assets.Environment.WATER_CAVES;
	}

	private static final String STATUES = "puzzle_statues";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(STATUES, new int[]{firstStatue, secondStatue});
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		int[] s = bundle.getIntArray(STATUES);
		if (s != null && s.length == 2) {
			firstStatue = s[0];
			secondStatue = s[1];
		}
	}
}
