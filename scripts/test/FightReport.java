import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Reflection;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.TreeMap;

/**
 * What each monster does to a hero in a fight. For every monster and floor in a BalanceReport file, the monster is put
 * on a plain Shattered floor of that depth's region, 3 steps from a hero who stands still, and the game's own turns run for a while. Every point of
 * health the hero loses is counted, whatever caused it, so zaps, bolts, gas, poison, burning and summons are in.
 * The hero is the usual level for the floor with no armor, his health refilled before every turn. He cannot die,
 * a killing blow is counted as a kill and as the health it took.
 *
 *   java FightReport <balance.tsv> <out.tsv> [turns, default 50] [fights per monster, default 6]
 *
 * Lines are class depth fights hits avgHit maxHit perTurn. A monster that crashes is written with -1s.
 */
public class FightReport {

	static Field TIME, NOW;
	static int KILLS;
	static final boolean DEBUG = Boolean.getBoolean("fight.debug");
	//the stand-in game screen, switched on only after a floor is built (building a floor with it would draw tiles)
	static com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene STUB;
	static Method ACT;
	static final java.util.Random SPOT = new java.util.Random(4242);

	public static void main(String[] args) throws Exception {
		String in = args[0], out = args[1];
		int turns = args.length > 2 ? Integer.parseInt(args[2]) : 50;
		int fights = args.length > 3 ? Integer.parseInt(args[3]) : 6;
		TestBoot.boot();
		TestBoot.stubWindow();
		//a game screen with empty layers, so monsters that show an alert icon or a status can run headless
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene = TestBoot.blank(com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class);
		for (Field g : com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class.getDeclaredFields()) {
			if (g.getType() == com.watabou.noosa.Group.class && !java.lang.reflect.Modifier.isStatic(g.getModifiers())) {
				g.setAccessible(true);
				g.set(scene, new com.watabou.noosa.Group());
			}
		}
		STUB = scene;
		quietLayers(scene);
		TIME = Actor.class.getDeclaredField("time"); TIME.setAccessible(true);
		NOW = Actor.class.getDeclaredField("now"); NOW.setAccessible(true);
		ACT = Actor.class.getDeclaredMethod("act"); ACT.setAccessible(true);

		//each monster at each floor it was seen on
		TreeMap<Integer, LinkedHashSet<String>> todo = new TreeMap<>();
		try (BufferedReader r = new BufferedReader(new FileReader(in))) {
			String line;
			while ((line = r.readLine()) != null) {
				String[] p = line.split("\t");
				if (p[0].equals("MOB") || p[0].equals("TRAP")) todo.computeIfAbsent(Integer.parseInt(p[1]), k -> new LinkedHashSet<>()).add(p[4]);
			}
		}

		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 777777L;
		Dungeon.init();
		int done = 0, broken = 0;
		try (PrintWriter w = new PrintWriter(out, "UTF-8")) {
			for (int depth : todo.keySet()) {
				Dungeon.depth = depth;
				Dungeon.branch = 0;
				for (String cls : todo.get(depth)) {
					//a fresh arena per monster, some leave things behind that spoil the next fight
					//a plain Shattered floor of that region as the arena, so every monster fights on the same kind of ground
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
					FORCE = FEELING.get(cls);
					Level level = arena(depth);
					level.create();
					//tall grass blocks sight, a monster that loses the hero just wanders off
					for (int i = 0; i < level.length(); i++) {
						int t = level.map[i];
						if (t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.HIGH_GRASS || t == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.FURROWED_GRASS) {
							Level.set(i, com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.GRASS, level);
						}
					}
					Dungeon.level = level;
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = STUB;
					long hits = 0, total = 0; int max = 0, ok = 0, kills = 0;
					//from 3 steps away first. A monster that never hurts the hero from there (one that does not move,
					//like a rot lasher) fights again from right beside him, and the line says so
					int start = 3;
					for (int pass = 0; pass < 2; pass++) {
						hits = 0; total = 0; max = 0; ok = 0; kills = 0;
						for (int f = 0; f < fights; f++) {
							try {
								int[] res;
								try {
									res = fight(level, cls, turns, start);
								} catch (NullPointerException e) {
									//a monster that changes the map (sets off a trap, burns grass) needs tiles the test screen lacks.
									//The fight runs again with no screen, where the game skips the redraws
									if (!String.valueOf(e.getMessage()).matches("(?s).*(tiles|fog|visualGrid|occlusion|wallBlocking|terrainFeatures).*")) throw e;
									com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
									try { res = fight(level, cls, turns, start); }
									finally { com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = STUB; }
								}
								if (res == null) continue;
								hits += res[0]; total += res[1]; max = Math.max(max, res[2]); kills += res[3]; ok++;
							} catch (Throwable t) {
								//a monster that cannot fight here, left out. The first reason is printed for the log
								if (f == 0 && pass == 0) System.out.println("NOFIGHT " + cls + " " + t);
							}
						}
						if (ok == 0 || hits > 0) break;
						start = 1;
					}
					if (ok == 0) { broken++; w.println(cls + "\t" + depth + "\t0\t-1\t-1\t-1\t-1\t" + start + "\t0"); continue; }
					w.println(cls + "\t" + depth + "\t" + ok + "\t" + hits + "\t" + String.format("%.2f", hits == 0 ? 0 : total / (double) hits)
							+ "\t" + max + "\t" + String.format("%.3f", total / (double) (ok * turns)) + "\t" + start + "\t" + kills);
					done++;
				}
			}
		}
		System.out.println("SUMMARY fights measured " + done + ", could not fight " + broken);
		System.exit(0);
	}

	//monsters that only spawn on one kind of floor fight on that kind (Community PD's spawner, 2026-11-23)
	static final java.util.Map<String, Level.Feeling> FEELING = new java.util.HashMap<>();
	static {
		FEELING.put("com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DMXXX", Level.Feeling.TRAPS);
		FEELING.put("com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WaterStrider", Level.Feeling.WATER);
		FEELING.put("com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WindSpirit", Level.Feeling.CHASM);
		FEELING.put("com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AngryThorn", Level.Feeling.GRASS);
	}
	static Level.Feeling FORCE;

	static Level arena(int depth) {
		if (depth <= 5) return new com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel(){
			@Override protected boolean shouldGenerateLevelFeeling(){ return FORCE != null || super.shouldGenerateLevelFeeling(); }
			@Override protected Level.Feeling randomLevelFeeling(){ return FORCE != null ? FORCE : super.randomLevelFeeling(); } };
		if (depth <= 10) return new com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel(){
			@Override protected boolean shouldGenerateLevelFeeling(){ return FORCE != null || super.shouldGenerateLevelFeeling(); }
			@Override protected Level.Feeling randomLevelFeeling(){ return FORCE != null ? FORCE : super.randomLevelFeeling(); } };
		if (depth <= 15) return new com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel(){
			@Override protected boolean shouldGenerateLevelFeeling(){ return FORCE != null || super.shouldGenerateLevelFeeling(); }
			@Override protected Level.Feeling randomLevelFeeling(){ return FORCE != null ? FORCE : super.randomLevelFeeling(); } };
		if (depth <= 20) return new com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel(){
			@Override protected boolean shouldGenerateLevelFeeling(){ return FORCE != null || super.shouldGenerateLevelFeeling(); }
			@Override protected Level.Feeling randomLevelFeeling(){ return FORCE != null ? FORCE : super.randomLevelFeeling(); } };
		return new com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel(){
			@Override protected boolean shouldGenerateLevelFeeling(){ return FORCE != null || super.shouldGenerateLevelFeeling(); }
			@Override protected Level.Feeling randomLevelFeeling(){ return FORCE != null ? FORCE : super.randomLevelFeeling(); } };
	}

	/** hits, total damage, biggest single loss, or null when the monster could not be placed */
	static int[] fight(Level level, String clsName, int turns, int start) throws Throwable {
		Actor.clear();
		level.mobs.clear();
		level.blobs.clear();
		//a hero who cannot die, a killing blow is counted instead and his health comes back
		Hero hero = new Hero(){
			@Override
			public void die( Object cause ) {
				KILLS++;
				HP = HT;
			}
		};
		Dungeon.hero = hero;
		hero.live();
		for (Buff b : hero.buffs().toArray(new Buff[0])) b.detach();
		hero.sprite = TestBoot.sprite();
		hero.sprite.ch = hero;
		new com.watabou.noosa.Group().add(hero.sprite);
		//the usual level at this floor (3 at floor 5, 23 at floor 25), which gives the usual health (30 and 130) and dodging,
		//so damage that takes a share of his health is fair. Set through the game's own sums, a warlock's curse redoes them
		hero.lvl = Math.max(1, Dungeon.depth - 2);
		hero.attackSkill = 10 + hero.lvl - 1;
		hero.defenseSkill = 5 + hero.lvl - 1;
		hero.updateHT(true);
		hero.HP = hero.HT;
		//a different open spot of the floor each fight, the way a monster is met in a game. Rooms with traps or water
		//come up too, which some monsters need (DM-XXX sets off the traps of its room) (2026-11-23)
		hero.pos = -1;
		for (int tries = 0; tries < 200 && hero.pos < 0; tries++) {
			int c = SPOT.nextInt(level.length());
			if (!(level.passable[c] && !level.solid[c] && !level.pit[c] && level.traps.get(c) == null && Actor.findChar(c) == null)) continue;
			//on a trap floor the hero stands near a live trap, the way he is when a trap monster sets one off on him
			if (FORCE == Level.Feeling.TRAPS && tries < 190) {
				boolean near = false;
				for (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap t : level.traps.valueList()) if (t.active && level.distance(t.pos, c) <= 2) near = true;
				if (!near) continue;
			}
			hero.pos = c;
		}
		if (hero.pos < 0) hero.pos = level.entrance();
		if (hero.pos < 0 || !level.passable[hero.pos]) {
			for (int i = 0; i < level.length(); i++) if (level.passable[i]) { hero.pos = i; break; }
		}
		Actor.add(hero);

		//a free cell 3 steps away by walking, or as close to that as the floor allows, so no wall is in between
		//and in plain sight of the hero
		boolean[] sight = new boolean[level.length()];
		com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster.castShadow(hero.pos % level.width(), hero.pos / level.width(), level.width(), sight, level.losBlocking, 8);
		com.watabou.utils.PathFinder.buildDistanceMap(hero.pos, level.passable);
		int cell = -1;
		for (int want = start; want >= 1 && cell < 0; want--) {
			for (int i = 0; i < level.length(); i++) {
				if (com.watabou.utils.PathFinder.distance[i] == want && sight[i] && level.distance(i, hero.pos) == want
						&& !level.solid[i] && Actor.findChar(i) == null) { cell = i; break; }
			}
		}
		//a trap is set off under the hero, then everything it leaves behind (gas, fire, summoned monsters) runs its turns (2026-11-23)
		Class<?> tc = Class.forName(clsName);
		if (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap.class.isAssignableFrom(tc)) {
			//with the test screen first, so summoned monsters get sprites. A trap that redraws the map (fire, explosions)
			//needs tiles the test screen lacks, it runs again with no screen, where the game skips the redraws
			try {
				return trapFight(level, hero, tc, turns, STUB);
			} catch (NullPointerException e) {
				if (!String.valueOf(e.getMessage()).matches("(?s).*(tiles|fog|visualGrid|occlusion|wallBlocking|terrainFeatures).*")) throw e;
				Actor.clear();
				level.mobs.clear();
				level.blobs.clear();
				for (Buff b : hero.buffs().toArray(new Buff[0])) b.detach();
				hero.HP = hero.HT;
				Actor.add(hero);
				return trapFight(level, hero, tc, turns, null);
			}
		}
		if (cell < 0) return null;
		Mob mob = (Mob) Reflection.newInstance(Class.forName(clsName));
		if (mob == null) return null;
		mob.pos = cell;
		mob.state = mob.HUNTING;
		mob.sprite = TestBoot.sprite();
		mob.sprite.ch = mob;
		new com.watabou.noosa.Group().add(mob.sprite);
		//statues get their weapon from the room that makes them
		if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue) mob).createWeapon(false);
		//mimics are scaled to the floor when a level places them
		if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic) mob).setLevel(Dungeon.depth);
		level.mobs.add(mob);
		Actor.add(mob);
		Field enemy = Mob.class.getDeclaredField("enemy"); enemy.setAccessible(true);
		enemy.set(mob, hero);

		for (Actor a : Actor.all()) TIME.setFloat(a, 0);
		NOW.setFloat(null, 0);
		int hits = 0, total = 0, max = 0, steps = 0;
		KILLS = 0;
		while (steps++ < turns * 40) {
			Actor next = null;
			for (Actor a : Actor.all()) if (next == null || TIME.getFloat(a) < TIME.getFloat(next)) next = a;
			if (next == null) break;
			float t = TIME.getFloat(next);
			if (t >= turns) break;
			NOW.setFloat(null, t);
			if (next == hero) { TIME.setFloat(hero, t + 1); continue; }
			//full health before every turn, so each loss is measured against a fresh hero
			hero.HP = hero.HT;
			int before = hero.HP;
			int killsBefore = KILLS;
			try {
				ACT.invoke(next);
			} catch (java.lang.reflect.InvocationTargetException e) {
				throw e.getCause();
			}
			//an actor that did not spend time would loop forever, give it a turn
			if (TIME.getFloat(next) <= t && Actor.all().contains(next)) TIME.setFloat(next, t + 1);
			int lost = KILLS > killsBefore ? before : before - hero.HP;
			if (DEBUG && next == mob && steps < 12) System.out.println("DBG " + clsName + " d" + Dungeon.depth + " t" + t + " mob@" + mob.pos + " hero@" + hero.pos + " state " + mob.state.getClass().getSimpleName() + " alive " + mob.isAlive() + " lost " + lost + " dist " + level.distance(mob.pos, hero.pos));
			if (lost > 0) { hits++; total += lost; max = Math.max(max, lost); }
		}
		return new int[]{hits, total, max, KILLS};
	}

	static int[] trapFight(Level level, Hero hero, Class<?> tc, int turns, com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene) throws Throwable {
			level.traps.clear();
		com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap trap = (com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap) Reflection.newInstance(tc);
		if (trap == null) return null;
		//straight into the list, Level.setTrap redraws the map and there is no screen here
		trap.set(hero.pos);
		level.traps.put(hero.pos, trap);
		for (Actor a : Actor.all()) TIME.setFloat(a, 0);
		NOW.setFloat(null, 0);
		KILLS = 0;
		int before0 = hero.HP;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = scene;
		try {
		trap.activate();
		int total = KILLS > 0 ? before0 : Math.max(0, before0 - hero.HP);
		int hits = total > 0 ? 1 : 0, max = total;
		//10 turns after the trap, enough for gas and fire to burn out, short enough that summoned monsters do not dominate
		int tturns = Math.min(turns, 10);
		int steps = 0;
		while (steps++ < tturns * 40) {
			Actor next = null;
			for (Actor a : Actor.all()) if (next == null || TIME.getFloat(a) < TIME.getFloat(next)) next = a;
			if (next == null) break;
			float t = TIME.getFloat(next);
			if (t >= tturns) break;
			NOW.setFloat(null, t);
			if (next == hero) { TIME.setFloat(hero, t + 1); continue; }
			hero.HP = hero.HT;
			int before = hero.HP, kb = KILLS;
			try { ACT.invoke(next); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
			if (TIME.getFloat(next) <= t && Actor.all().contains(next)) TIME.setFloat(next, t + 1);
			int lost = KILLS > kb ? before : before - hero.HP;
			if (lost > 0) { hits++; total += lost; max = Math.max(max, lost); }
		}
		return new int[]{hits, total, max, KILLS};
		} finally {
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = STUB;
		}
	}

	//--- map layers that ignore redraws, so doors, fire, grass and traps work on the test screen (2026-11-23).
	//Made without their constructors (no textures headless), every redraw the game calls is a no-op
	static class QTerrain extends com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap { QTerrain(){ super(); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} @Override public void discover(int p, int o){} }
	static class QGrid extends com.shatteredpixel.shatteredpixeldungeon.tiles.GridTileMap { QGrid(){ super(); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} }
	static class QOcclusion extends com.shatteredpixel.shatteredpixeldungeon.tiles.WallOcclusionTilemap { QOcclusion(){ super(); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} }
	static class QFeatures extends com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap { QFeatures(){ super(null, null); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} @Override public void growPlant(int p){} }
	static class QRaised extends com.shatteredpixel.shatteredpixeldungeon.tiles.RaisedTerrainTilemap { QRaised(){ super(); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} }
	static class QWalls extends com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonWallsTilemap { QWalls(){ super(); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} }
	static class QBlocking extends com.shatteredpixel.shatteredpixeldungeon.tiles.WallBlockingTilemap { QBlocking(){ super(); } @Override public void updateMap(){} @Override public void updateMapCell(int c){} @Override public void updateArea(int c, int r){} @Override public void updateArea(int x, int y, int w, int h){} }
	static class QFog extends com.shatteredpixel.shatteredpixeldungeon.tiles.FogOfWar { QFog(){ super(1, 1); } @Override public void updateFog(){} @Override public void updateFog(com.watabou.utils.Rect r){} @Override public void updateFog(int c, int r){} @Override public void updateFogArea(int x, int y, int w, int h){} }

	static void quietLayers(Object scene) throws Exception {
		Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); uf.setAccessible(true);
		sun.misc.Unsafe u = (sun.misc.Unsafe) uf.get(null);
		Class<?>[] q = {QTerrain.class, QGrid.class, QOcclusion.class, QFeatures.class, QRaised.class, QWalls.class, QBlocking.class, QFog.class};
		for (Field g : com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class.getDeclaredFields()) {
			if (java.lang.reflect.Modifier.isStatic(g.getModifiers())) continue;
			//empty lists for the custom tile layers
			if (g.getType() == java.util.ArrayList.class) { g.setAccessible(true); if (g.get(scene) == null) g.set(scene, new java.util.ArrayList<>()); }
			for (Class<?> c : q) {
				if (g.getType() == c.getSuperclass()) { g.setAccessible(true); g.set(scene, u.allocateInstance(c)); }
			}
		}
	}
}
