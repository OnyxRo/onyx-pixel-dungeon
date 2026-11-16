package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AnyPushablePuzzleSheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HorizontalPuzzleSheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VerticalPuzzleSheep;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.puzzles.PressurePad;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FleecingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ResettingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

//prismatic, Prismatic PD's hand made puzzle floor. The hero and the puzzle sheep stand on pressure pads, and when
//every pad of one stage is held down at once that stage's locked doors open. A resetting trap rebuilds the floor.
//
//Changes from the mod. The pads live in this level (the mod added a field and a terrain id to Level, and a
//per turn hook to GameScene), and are rechecked whenever anything steps somewhere. The mod's terrain id 40 is
//SP_RUNE here, so the pad uses 43. The data kept across a reset (rewards taken, statues killed) is worked out
//from the floor when the trap goes off, instead of hooks in Heap and Dungeon. A reset only rebuilds the floor
//in the sandbox, where these floors live, in a normal run it sends the hero back to the entrance.
public class PuzzleLevel extends Level implements com.shatteredpixel.shatteredpixeldungeon.levels.worlds.ModWorld {

	protected boolean usesHardCodedPressurePads = true;

	protected int[] pressurePadStages = {0, 1, 1, 2, 2, 2, 2, 3, 3, 4, 4};
	protected int[] pressurePadColours = {0, 0, 0, 0, 0, 0, 0, 1, 1, 2, 2};
	protected int[] stageDoors = {0, 1, 3, 4, 2};
	protected int[] padsPerStage = {1, 2, 4, 2, 2};
	protected Trap[] trapList = {new ResettingTrap().reveal(), new ResettingTrap().reveal(), new ResettingTrap().reveal(), new FleecingTrap().reveal()};
	protected int trapCounter = 0;

	public SparseArray<PressurePad> pressurePads = new SparseArray<>();
	protected ArrayList<Integer> stageDoorsPos = new ArrayList<>();
	public ArrayList<Integer> interResetData = new ArrayList<>();
	//the fleecing trap takes the hero's armor the first time, and sends them back to the entrance after that
	public boolean armorTaken = false;

	//what a resetting trap hands to the floor it rebuilds
	private static ArrayList<Integer> pendingResetData = null;

	{
		viewDistance = 12;
	}

	protected int mapWidth(){
		return 21;
	}

	protected int resetDataSize(){
		return 0;
	}

	public int resetData( int i ){
		return i < interResetData.size() ? interResetData.get(i) : 0;
	}

	@Override
	protected boolean build(){
		interResetData = new ArrayList<>();
		if (pendingResetData != null) interResetData.addAll(pendingResetData);
		pendingResetData = null;
		while (interResetData.size() < resetDataSize()) interResetData.add(0);

		setSize(mapWidth(), MAP_START.length / mapWidth());

		map = MAP_START.clone();

		buildFlagMaps();
		cleanWalls();
		setup();

		ArrayList<PressurePad> hardCoded = new ArrayList<>();
		if (usesHardCodedPressurePads) {
			for (int i = 0; i < pressurePadStages.length; i++) {
				hardCoded.add(new PressurePad().setColour(pressurePadColours[i]).setStage(pressurePadStages[i]));
			}
		}

		for (int f = 0; f < MAP_START.length; f++) {
			if (MAP_START[f] == X) transitions.add(new LevelTransition(this, f, LevelTransition.Type.REGULAR_EXIT));
			if (MAP_START[f] == E) transitions.add(new LevelTransition(this, f, LevelTransition.Type.REGULAR_ENTRANCE));
			if (MAP_START[f] == P && usesHardCodedPressurePads) setPressurePad(hardCoded.get(pressurePads.size), f);
			if (MAP_START[f] == L) stageDoorsPos.add(f);
			if (MAP_START[f] == T && trapCounter < trapList.length) {
				setTrap(trapList[trapCounter], f);
				trapCounter++;
			}
		}

		placeRooms();
		buildFlagMaps();
		return true;
	}

	//the generated rooms' pads, traps and wells
	protected void placeRooms(){
	}

	protected void setup(){
	}

	protected void placeTraps( ArrayList<Trap> list ){
		for (Trap t : list) {
			map[t.pos] = Terrain.TRAP;
			setTrap(t, t.pos);
		}
	}

	protected void placePads( ArrayList<PressurePad> list ){
		for (PressurePad p : list) setPressurePad(p, p.pos);
	}

	public PressurePad setPressurePad( PressurePad pad, int pos ){
		pressurePads.remove(pos);
		pad.set(pos);
		pressurePads.put(pos, pad);
		map[pos] = Terrain.PRESSUREPAD;
		return pad;
	}

	/** The pad's picture in terrain_features.png, or -1. Row 14 holds the four colours, then the four pressed ones. */
	public int padVisual( int pos ){
		PressurePad pad = pressurePads.get(pos);
		if (pad == null) return -1;
		return 224 + pad.colour + (pad.pressed ? 4 : 0);
	}

	@Override
	public void occupyCell( Char ch ){
		super.occupyCell(ch);
		updatePads();
	}

	/** Presses the pads that a sheep or the hero stand on, and opens each stage whose pads are all down at once. */
	public void updatePads(){
		ArrayList<Integer> occupied = new ArrayList<>();
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob instanceof Sheep && mob.isAlive()) occupied.add(mob.pos);
		}
		if (Dungeon.hero != null && Dungeon.level == this) occupied.add(Dungeon.hero.pos);

		int[] presses = new int[padsPerStage.length];
		for (PressurePad p : pressurePads.valueList()) {
			if (p.finished) continue;
			boolean now = occupied.contains(p.pos);
			if (now != p.pressed) {
				p.pressed = now;
				GameScene.updateMap(p.pos);
			}
			if (p.pressed && p.stage >= 0 && p.stage < presses.length) presses[p.stage]++;
		}

		for (int x = 0; x < padsPerStage.length; x++) {
			if (presses[x] == 0 || presses[x] < padsPerStage[x]) continue;
			for (PressurePad p : pressurePads.valueList()) {
				if (p.stage == x) {
					p.setColour(PressurePad.COMPLETE);
					p.finished = true;
					p.pressed = true;
					GameScene.updateMap(p.pos);
				}
			}
			for (int i = 0; i < stageDoorsPos.size() && i < stageDoors.length; i++) {
				if (stageDoors[i] == x && map[stageDoorsPos.get(i)] == Terrain.LOCKED_DOOR) {
					Level.set(stageDoorsPos.get(i), Terrain.DOOR, this);
					GameScene.updateMap(stageDoorsPos.get(i));
				}
			}
		}
	}

	public boolean stageDone( int stage ){
		boolean any = false;
		for (PressurePad p : pressurePads.valueList()) {
			if (p.stage == stage) {
				if (!p.finished) return false;
				any = true;
			}
		}
		return any;
	}

	/** What the rebuilt floor should remember. Subclasses fill in rewards taken and statues killed. */
	protected ArrayList<Integer> collectResetData(){
		return new ArrayList<>(interResetData);
	}

	protected boolean heapHas( int pos, Class<? extends Item> cl ){
		Heap h = heaps.get(pos);
		if (h == null) return false;
		for (Item i : h.items) if (cl.isInstance(i)) return true;
		return false;
	}

	/** The resetting trap. Rebuilds this floor in a sandbox run, otherwise sends the hero back to the entrance. */
	public void resetFloor(){
		if (Dungeon.sandbox || Dungeon.bossCrawl) {
			pendingResetData = collectResetData();
			final int depth = Dungeon.depth;
			final Class<? extends PuzzleLevel> cl = getClass();
			SpecialFloors.travel(() -> {
				Dungeon.depth = depth;
				return Reflection.newInstance(cl);
			});
		} else if (Dungeon.hero != null) {
			ScrollOfTeleportation.appear(Dungeon.hero, entrance());
			Dungeon.observe();
		}
	}

	/** For the headless test, builds the next copy of this floor with what a reset would carry. */
	public static void prepareReset( PuzzleLevel level ){
		pendingResetData = level.collectResetData();
	}

	@Override
	public Actor addRespawner(){
		return null;
	}

	@Override
	public Mob createMob(){
		return null;
	}

	@Override
	protected void createMobs(){
		int[] sheepPositions = {10 + 11 * width, 4 + 15 * width, 10 + 15 * width, 16 + 15 * width, 7 + 19 * width, 13 + 19 * width, 10 + 19 * width};
		Sheep[] puzzleSheep = {new HorizontalPuzzleSheep(), new HorizontalPuzzleSheep(), new HorizontalPuzzleSheep(), new HorizontalPuzzleSheep(), new AnyPushablePuzzleSheep(), new AnyPushablePuzzleSheep(), new VerticalPuzzleSheep()};

		for (int i = 0; i < puzzleSheep.length; i++) {
			puzzleSheep[i].pos = sheepPositions[i];
			mobs.add(puzzleSheep[i]);
		}
	}

	protected void addSheep( ArrayList<Sheep> list ){
		for (Sheep s : list) {
			if (map[s.pos] == Terrain.HIGH_GRASS) {
				map[s.pos] = Terrain.GRASS;
				losBlocking[s.pos] = false;
			}
			mobs.add(s);
		}
	}

	@Override
	protected void createItems(){
	}

	@Override
	public String tileName( int tile ){
		if (tile == Terrain.PRESSUREPAD) return Messages.get(PuzzleLevel.class, "pad_name");
		return super.tileName(tile);
	}

	@Override
	public String tileDesc( int tile ){
		if (tile == Terrain.PRESSUREPAD) return Messages.get(PuzzleLevel.class, "pad_desc");
		return super.tileDesc(tile);
	}

	private static final String PADS = "puzzle_pads";
	private static final String DOORS = "puzzle_doors";
	private static final String STAGE_DOORS = "puzzle_stage_doors";
	private static final String PER_STAGE = "puzzle_per_stage";
	private static final String RESET_DATA = "puzzle_reset_data";
	private static final String ARMOR_TAKEN = "puzzle_armor_taken";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(PADS, pressurePads.valueList());
		bundle.put(DOORS, toArray(stageDoorsPos));
		bundle.put(STAGE_DOORS, stageDoors);
		bundle.put(PER_STAGE, padsPerStage);
		bundle.put(RESET_DATA, toArray(interResetData));
		bundle.put(ARMOR_TAKEN, armorTaken);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		pressurePads = new SparseArray<>();
		for (Bundlable b : bundle.getCollection(PADS)) {
			PressurePad p = (PressurePad) b;
			pressurePads.put(p.pos, p);
		}
		stageDoorsPos = toList(bundle.getIntArray(DOORS));
		stageDoors = bundle.getIntArray(STAGE_DOORS);
		padsPerStage = bundle.getIntArray(PER_STAGE);
		interResetData = toList(bundle.getIntArray(RESET_DATA));
		armorTaken = bundle.getBoolean(ARMOR_TAKEN);
	}

	private static int[] toArray( ArrayList<Integer> list ){
		int[] a = new int[list.size()];
		for (int i = 0; i < a.length; i++) a[i] = list.get(i);
		return a;
	}

	private static ArrayList<Integer> toList( int[] a ){
		ArrayList<Integer> list = new ArrayList<>();
		if (a != null) for (int i : a) list.add(i);
		return list;
	}

	protected static final int W = Terrain.WALL;
	protected static final int D = Terrain.DOOR;
	protected static final int L = Terrain.LOCKED_DOOR;
	protected static final int e = Terrain.EMPTY;
	protected static final int p = Terrain.PEDESTAL;

	protected static final int P = Terrain.PRESSUREPAD;

	protected static final int E = Terrain.ENTRANCE;
	protected static final int X = Terrain.EXIT;

	protected static final int M = Terrain.WALL_DECO;
	protected static final int S = Terrain.STATUE;
	protected static final int T = Terrain.TRAP;

	protected int[] MAP_START = {
			W, W, W, W, W, W, W, W, W, W, M, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, S, e, S, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, e, E, e, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, e, e, e, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, e, e, e, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, M, D, M, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, e, e, T, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, e, P, e, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, e, e, e, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, M, L, M, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, e, e, e, e, e, e, e, e, T, W, W, W, W, W, W,
			W, W, W, W, W, W, e, e, P, e, e, e, P, e, e, W, W, W, W, W, W,
			W, W, W, W, W, W, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W,
			W, W, W, M, W, W, W, W, W, M, L, M, W, W, W, W, W, M, W, W, W,
			W, W, e, e, e, e, W, e, e, e, e, e, e, T, W, e, e, e, e, W, W,
			W, W, e, P, e, e, L, e, e, P, e, P, e, e, L, e, e, P, e, W, W,
			W, W, e, e, e, e, W, e, e, e, e, e, e, e, W, e, e, e, e, W, W,
			W, W, W, W, W, W, W, W, D, W, e, W, D, W, W, W, W, W, W, W, W,
			W, W, W, W, W, e, e, e, e, W, e, W, e, e, e, e, W, W, W, W, W,
			W, W, W, W, W, e, P, e, e, W, e, W, e, e, P, e, W, W, W, W, W,
			W, W, W, W, W, e, e, P, e, W, T, W, e, P, e, e, W, W, W, W, W,
			W, W, W, W, W, e, e, e, e, W, e, W, e, e, e, e, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, L, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, S, e, e, e, S, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, e, e, e, e, e, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, e, e, X, e, e, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, e, e, e, e, e, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, S, e, e, e, S, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W};
}
