import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.watabou.utils.PathFinder;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Fights on the game's own floors (2026-11-23). Builds every floor of N seeded runs the way a normal game does
 * (the same seeds as BalanceReport), and for each monster standing there, until it has enough fights at that depth,
 * rebuilds that very floor, takes every other monster off it, and puts the hero right beside the monster. The hero
 * hits it once first, so it is angry (some monsters only fight back once hurt, mimics and statues wake up), then
 * the game's own turns run. If the monster never hurt the hero from beside it, the fight is run again with the hero
 * 4 steps away in plain sight, for monsters that keep their distance. Water, traps, rooms and the world's terrain are
 * the real ones, so piranhas have water and DM-XXX has its traps.
 *
 * The hero is the usual level for the floor (depth minus 2), no armor, stands still, cannot die (a killing blow counts
 * as a kill and as the health it took) and is healed before every turn, so each loss is measured on a fresh hero.
 * Every point of health he loses counts, bites, bolts, poison, fire, traps, summons.
 *
 *   java GameFightReport <seeds> <out.tsv> [fights per monster and floor, default 4] [turns, default 30] [last floor, default 26]
 *
 * Lines are class depth fights hits avgHit maxHit perTurn where(near/far/none) kills health world mod.
 * A monster that could not be fought at a depth is written with fights 0.
 */
public class GameFightReport {
	static Field TIME, NOW, ENEMY;
	static Method ACT;
	static int KILLS;
	static final String DEBUG = System.getProperty("fight.debug");
	static com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene STUB;

	public static void main(String[] args) throws Exception {
		int seeds = Integer.parseInt(args[0]);
		String out = args[1];
		int want = args.length > 2 ? Integer.parseInt(args[2]) : 4;
		int turns = args.length > 3 ? Integer.parseInt(args[3]) : 30;
		int maxDepth = args.length > 4 ? Integer.parseInt(args[4]) : 26;
		TestBoot.boot();
		TestBoot.stubWindow();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene = TestBoot.blank(com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class);
		for (Field g : com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class.getDeclaredFields()) {
			if (g.getType() == com.watabou.noosa.Group.class && !java.lang.reflect.Modifier.isStatic(g.getModifiers())) {
				g.setAccessible(true);
				g.set(scene, new com.watabou.noosa.Group());
			}
		}
		FightReport.quietLayers(scene);
		STUB = scene;
		TIME = Actor.class.getDeclaredField("time"); TIME.setAccessible(true);
		NOW = Actor.class.getDeclaredField("now"); NOW.setAccessible(true);
		ACT = Actor.class.getDeclaredMethod("act"); ACT.setAccessible(true);
		ENEMY = Mob.class.getDeclaredField("enemy"); ENEMY.setAccessible(true);

		HeroClass[] classes = {HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC};
		//class@depth -> fights, hits, total, max, kills, near fights, far fights, health sum
		Map<String, long[]> res = new HashMap<>();
		Map<String, String> where = new HashMap<>();
		java.util.Set<String> broken = new java.util.HashSet<>();
		int floors = 0, fights = 0, fails = 0;
		for (int s = 0; s < seeds; s++) {
			GamesInProgress.selectedClass = classes[s % classes.length];
			Dungeon.seed = 5000011L * (s + 1);
			Dungeon.init();
			Hero real = Dungeon.hero;
			for (int d = 1; d <= maxDepth; d++) {
				Dungeon.hero = real;
				Dungeon.depth = d;
				Dungeon.branch = 0;
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
				Level l;
				try { l = Dungeon.newLevel(); } catch (Throwable t) { fails++; continue; }
				floors++;
				//saved the way the game saves a floor, every fight loads its own fresh copy of this very floor
				Dungeon.level = l;
				com.watabou.utils.Bundle snap = new com.watabou.utils.Bundle();
				snap.put("level", l);
				String snapText = snap.toString();
				String world = l.getClass().getSimpleName().replace("Level", "");
				String mod = WorldShuffle.modKey(l);
				if (mod == null) mod = "shattered";
				//which monsters of this floor still need fights, by their place in the floor's list
				Map<String, Integer> seen = new HashMap<>();
				ArrayList<int[]> todo = new ArrayList<>();
				ArrayList<String> todoCls = new ArrayList<>();
				Mob[] ms = l.mobs.toArray(new Mob[0]);
				for (int i = 0; i < ms.length; i++) {
					String key = ms[i].getClass().getName() + "@" + d;
					int n = seen.merge(key, 1, Integer::sum);
					long[] r = res.get(key);
					//one fight per floor for each kind, several kinds of floor give the spread
					if (n == 1 && (r == null || r[0] < want) && !broken.contains(key)) { todo.add(new int[]{i}); todoCls.add(ms[i].getClass().getName()); }
				}
				for (int k = 0; k < todo.size(); k++) {
					String cls = todoCls.get(k), key = cls + "@" + d;
					long[] r = res.computeIfAbsent(key, x -> new long[8]);
					where.putIfAbsent(key, world + "\t" + mod);
					int[] got = null;
					for (int pass = 0; pass < 2 && (got == null || got[1] == 0); pass++) {
						Dungeon.hero = real;
						com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
						Level lv;
						//the floor as the game built it, fresh for every fight (the first fight uses the one already built)
						if (k == 0 && pass == 0) lv = l;
						else { try { lv = (Level) com.watabou.utils.Bundle.read(new java.io.ByteArrayInputStream(snapText.getBytes("UTF-8"))).get("level"); } catch (Throwable t) { if (broken.add(key)) System.out.println("NOLOAD " + cls + " d" + d + " " + t); break; } }
						try {
							got = fight(lv, cls, pass == 0 ? 1 : 4, turns);
						} catch (Throwable t) {
							if (r[0] == 0 && broken.add(key)) System.out.println("NOFIGHT " + cls + " d" + d + " " + t);
							got = null;
							break;
						} finally {
							com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
						}
						if (got != null) { if (got[1] > 0 || pass == 1) { if (pass == 0) r[5]++; else r[6]++; } }
					}
					if (got == null) continue;
					r[0]++; r[1] += got[0]; r[2] += got[1]; r[3] = Math.max(r[3], got[2]); r[4] += got[3]; r[7] += got[4];
					fights++;
				}
			}
			if (s % 10 == 9) System.out.println("seeds done " + (s + 1) + ", fights " + fights);
		}
		try (PrintWriter w = new PrintWriter(out, "UTF-8")) {
			for (Map.Entry<String, long[]> e : res.entrySet()) {
				String[] kd = e.getKey().split("@");
				long[] r = e.getValue();
				String mode = r[0] == 0 ? "none" : r[6] > r[5] ? "far" : "near";
				w.println(kd[0] + "\t" + kd[1] + "\t" + r[0] + "\t" + r[1] + "\t" + String.format("%.2f", r[1] == 0 ? 0 : r[2] / (double) r[1])
						+ "\t" + r[3] + "\t" + String.format("%.3f", r[0] == 0 ? 0 : r[2] / (double) (r[0] * turns)) + "\t" + mode + "\t" + r[4]
						+ "\t" + (r[0] == 0 ? 0 : r[7] / r[0]) + "\t" + where.get(e.getKey()));
			}
		}
		System.out.println("SUMMARY floors " + floors + ", fights " + fights + ", kinds that could not fight " + broken.size() + ", floors that failed " + fails);
		System.exit(0);
	}

	//monsters that cast their sprite to its own class (Eye, Necromancer, Goo) get an empty one of that class, made
	//without its constructor (no textures here), with the stand-in sprite's parts copied in where they match
	static sun.misc.Unsafe UNSAFE;
	static com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite sprite(Mob mob) {
		com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite plain = TestBoot.sprite();
		try {
			Field sc = Mob.class.getDeclaredField("spriteClass"); sc.setAccessible(true);
			Class<?> c = (Class<?>) sc.get(mob);
			if (c == null || c == plain.getClass() || !com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.class.isAssignableFrom(c)) return plain;
			if (UNSAFE == null) { Field uf = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); uf.setAccessible(true); UNSAFE = (sun.misc.Unsafe) uf.get(null); }
			Object o = UNSAFE.allocateInstance(c);
			for (Class<?> k = plain.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
				if (!k.isAssignableFrom(c)) continue;
				for (Field f : k.getDeclaredFields()) {
					if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
					f.setAccessible(true); f.set(o, f.get(plain));
				}
			}
			//its own effects (Goo's spray, glows) as plain emitters that do nothing on screen
			for (Class<?> k = c; k != null && k != plain.getClass(); k = k.getSuperclass()) {
				for (Field f : k.getDeclaredFields()) {
					if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
					f.setAccessible(true);
					if (f.get(o) == null && f.getType() == com.watabou.noosa.particles.Emitter.class) f.set(o, new com.watabou.noosa.particles.Emitter());
					if (f.get(o) == null && f.getType() == java.util.ArrayList.class) f.set(o, new java.util.ArrayList<>());
				}
			}
			return (com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite) o;
		} catch (Throwable t) {
			return plain;
		}
	}

	/** hits, total damage, biggest single loss, kills, the monster's health, or null when it could not be set up */
	static int[] fight(Level level, String clsName, int dist, int turns) throws Throwable {
		Mob mob = null;
		for (Mob m : level.mobs) if (m.getClass().getName().equals(clsName)) { mob = m; break; }
		if (mob == null) return null;
		Actor.clear();
		level.mobs.clear();
		Dungeon.level = level;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = STUB;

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
		hero.lvl = Math.max(1, Dungeon.depth - 2);
		hero.attackSkill = 10 + hero.lvl - 1;
		hero.defenseSkill = 5 + hero.lvl - 1;
		hero.updateHT(true);
		hero.HP = hero.HT;

		//the hero right beside the monster, or 4 steps away by walking and in plain sight
		//bosses look at what the hero can see, he sees the whole floor
		hero.fieldOfView = new boolean[level.length()];
		java.util.Arrays.fill(hero.fieldOfView, true);
		hero.pos = -1;
		PathFinder.buildDistanceMap(mob.pos, level.passable);
		boolean[] sight = new boolean[level.length()];
		com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster.castShadow(mob.pos % level.width(), mob.pos / level.width(), level.width(), sight, level.losBlocking, 8);
		for (int want = dist; want >= 1 && hero.pos < 0; want--) {
			for (int i = 0; i < level.length(); i++) {
				if (PathFinder.distance[i] == want && sight[i] && level.passable[i] && !level.solid[i] && !level.pit[i]
						&& level.traps.get(i) == null && (dist == 1 || level.distance(i, mob.pos) == want)) { hero.pos = i; break; }
			}
		}
		//a monster in a spot the hero cannot walk to (deep water, a wall) is still met from the nearest open cell
		if (hero.pos < 0) {
			for (int i : PathFinder.NEIGHBOURS8) {
				int c = mob.pos + i;
				if (c >= 0 && c < level.length() && level.passable[c] && !level.solid[c]) { hero.pos = c; break; }
			}
		}
		if (hero.pos < 0) return null;
		Actor.add(hero);

		mob.sprite = sprite(mob);
		mob.sprite.ch = mob;
		new com.watabou.noosa.Group().add(mob.sprite);
		level.mobs.add(mob);
		Actor.add(mob);
		int health = mob.HT;
		//angry and hurt, the way a fight starts when the hero swings first
		ENEMY.set(mob, hero);
		mob.aggro(hero);
		try { if (mob.HP > 1) mob.damage(1, hero); } catch (Throwable ignored) {}
		if (mob.isAlive() && mob.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) mob.state = mob.HUNTING;
		ENEMY.set(mob, hero);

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
			hero.HP = hero.HT;
			int before = hero.HP, kb = KILLS;
			try {
				ACT.invoke(next);
			} catch (java.lang.reflect.InvocationTargetException e) {
				throw e.getCause();
			}
			if (TIME.getFloat(next) <= t && Actor.all().contains(next)) TIME.setFloat(next, t + 1);
			int lost = KILLS > kb ? before : before - hero.HP;
			if (DEBUG != null && clsName.endsWith(DEBUG) && steps < 12) System.out.println("DBG t" + t + " " + next.getClass().getSimpleName() + " state " + (mob.state == null ? null : mob.state.getClass().getSimpleName()) + " mob " + mob.pos + " hero " + hero.pos + " dist " + level.distance(mob.pos, hero.pos) + " lost " + lost + " alive " + mob.isAlive() + " align " + mob.alignment);
			if (lost > 0) { hits++; total += lost; max = Math.max(max, lost); }
		}
		return new int[]{hits, total, max, KILLS, health};
	}
}
