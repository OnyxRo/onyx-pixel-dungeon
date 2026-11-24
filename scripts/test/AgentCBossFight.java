import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Boss fights (2026-11-23). Builds every boss floor there is, Shattered's five and every variant each mod gives at
 * depths 5 to 25, and fights each boss standing on it the way GameFightReport fights other monsters (other monsters
 * taken off, hero beside it, swings once, the game plays its turns). Helpers and later phases are not in these numbers.
 *
 *   java BossFightReport <out.tsv> [seeds 6] [turns 30]
 *
 * BOSS lines: level depth normalRun boss bossName fights hits avgHit maxHit perTurn kills health mod
 * A floor with no boss standing once it is built (the boss arrives later in the fight) gives a NOBOSS line.
 */
public class AgentCBossFight {
	static Level read(String snapText) throws Exception {
		return (Level) com.watabou.utils.Bundle.read(new java.io.ByteArrayInputStream(snapText.getBytes("UTF-8"))).get("level");
	}

	static boolean hasBoss(Level l) {
		for (Mob m : l.mobs) if (m.properties().contains(Char.Property.BOSS)) return true;
		return false;
	}
	static void wake(Level l, Hero hero) {
		Dungeon.hero = hero;
		hero.fieldOfView = new boolean[l.length()];
		java.util.Arrays.fill(hero.fieldOfView, true);
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; new com.watabou.noosa.Group().add(hero.sprite); }
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = GameFightReport.STUB;
		try {
			int start = l.entrance() >= 0 ? l.entrance() : 0;
			hero.pos = start;
			com.watabou.utils.PathFinder.buildDistanceMap(start, l.passable);
			Integer[] cells = new Integer[l.length()];
			for (int i = 0; i < cells.length; i++) cells[i] = i;
			java.util.Arrays.sort(cells, (x, y) -> Integer.compare(com.watabou.utils.PathFinder.distance[x], com.watabou.utils.PathFinder.distance[y]));
			int err = 0;
			for (int c : cells) {
				if (!l.passable[c] && l.map[c] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR) continue;
				hero.pos = c;
				try { l.occupyCell(hero); } catch (Throwable e) { if (err++ == 0) System.out.println("WAKEERR " + l.getClass().getSimpleName() + " " + e); }
				if (hasBoss(l)) return;
			}
			try { l.seal(); } catch (Throwable ignored) {}
		} catch (Throwable t) {
			System.out.println("NOWAKE " + l.getClass().getSimpleName() + " " + t);
		} finally {
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
		}
	}

	public static void main(String[] args) throws Exception {
		String out = args[0];
		int seeds = args.length > 1 ? Integer.parseInt(args[1]) : 6;
		int turns = args.length > 2 ? Integer.parseInt(args[2]) : 30;
		TestBoot.boot();
		TestBoot.stubWindow();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene = TestBoot.blank(com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class);
		for (Field g : com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class.getDeclaredFields()) {
			if (g.getType() == com.watabou.noosa.Group.class && !java.lang.reflect.Modifier.isStatic(g.getModifiers())) { g.setAccessible(true); g.set(scene, new com.watabou.noosa.Group()); }
		}
		FightReport.quietLayers(scene);
		GameFightReport.STUB = scene;
		GameFightReport.TIME = Actor.class.getDeclaredField("time"); GameFightReport.TIME.setAccessible(true);
		GameFightReport.NOW = Actor.class.getDeclaredField("now"); GameFightReport.NOW.setAccessible(true);
		GameFightReport.ACT = Actor.class.getDeclaredMethod("act"); GameFightReport.ACT.setAccessible(true);
		GameFightReport.ENEMY = Mob.class.getDeclaredField("enemy"); GameFightReport.ENEMY.setAccessible(true);

		Field lf = WorldShuffle.class.getDeclaredField("LOGOS"); lf.setAccessible(true);
		String[] logos = (String[]) lf.get(null);
		Set<String> normal = WorldShuffle.runBossFloors();
		//each entry is world (-1 for Shattered), depth, variant
		ArrayList<int[]> floors = new ArrayList<>();
		for (int d = 5; d <= 25; d += 5) floors.add(new int[]{-1, d, -1});
		Set<String> done = new HashSet<>();
		for (int w = WorldShuffle.HALLS + 1; w < logos.length; w++) {
			if (logos[w] == null) continue;
			for (int d = 5; d <= 25; d += 5) {
				Level[] v = WorldShuffle.modBossVariants(w, d);
				for (int i = 0; i < v.length; i++) if (done.add(v[i].getClass().getName())) floors.add(new int[]{w, d, i});
			}
		}
		HeroClass[] classes = {HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC};
		Map<String, long[]> res = new LinkedHashMap<>();
		Map<String, String> info = new HashMap<>();
		int built = 0, fails = 0;
		try (PrintWriter w = new PrintWriter(out, "UTF-8")) {
			for (int[] f : floors) {
				if (System.getProperty("boss.depth") != null && f[1] != Integer.getInteger("boss.depth")) continue;
				String levelName = null;
				for (int s = 0; s < seeds; s++) {
					GamesInProgress.selectedClass = classes[s % classes.length];
					Dungeon.seed = 7000003L * (s + 1);
					Dungeon.init();
					Hero real = Dungeon.hero;
					Dungeon.depth = f[1]; Dungeon.branch = 0;
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
					Level l;
					try {
						if (f[0] < 0) l = f[1] == 5 ? new SewerBossLevel() : f[1] == 10 ? new PrisonBossLevel() : f[1] == 15 ? new CavesBossLevel() : f[1] == 20 ? new CityBossLevel() : new HallsBossLevel();
						else { WorldShuffle.forcedVariant = f[2]; try { l = WorldShuffle.modBossLevel(f[0], f[1]); } finally { WorldShuffle.forcedVariant = -1; } }
						if (l == null) break;
						Dungeon.level = l;
						l.create();
					} catch (Throwable t) { if (s == 0) System.out.println("NOBUILD w" + f[0] + " d" + f[1] + " v" + f[2] + " " + t); fails++; continue; }
					built++;
					levelName = l.getClass().getName();
					String mod = f[0] < 0 ? "shattered" : logos[f[0]];
					boolean isNormal = f[0] < 0 || normal.contains(levelName);
					ArrayList<String> bosses = new ArrayList<>();
					for (Mob m : l.mobs) {
						if ((m.properties().contains(Char.Property.BOSS) || m.properties().contains(Char.Property.MINIBOSS)) && !bosses.contains(m.getClass().getName())) bosses.add(m.getClass().getName());
					}
					//most bosses arrive when the hero walks into the arena, so he is sealed in and then steps onto every
					//open cell, nearest the entrance first, until a boss stands on the floor
					if (!BossFightReport.hasBoss(l)) { BossFightReport.wake(l, real); for (Mob m : l.mobs) if ((m.properties().contains(Char.Property.BOSS) || m.properties().contains(Char.Property.MINIBOSS)) && !bosses.contains(m.getClass().getName())) bosses.add(m.getClass().getName()); }
					//a boss its mod did not mark as one, the toughest enemy on the floor stands in
					if (bosses.isEmpty()) { Mob top = null; for (Mob m : l.mobs) if (m.alignment == Char.Alignment.ENEMY && (top == null || m.HT > top.HT)) top = m; if (top != null && top.HT >= 60) bosses.add(top.getClass().getName()); }
					if (bosses.isEmpty()) {
						if (s == 0) {
							StringBuilder sb = new StringBuilder();
							for (Mob m : l.mobs) sb.append(m.getClass().getSimpleName()).append(' ');
							w.println("NOBOSS\t" + levelName + "\t" + f[1] + "\t" + isNormal + "\t" + mod + "\t" + sb.toString().trim());
						}
						break;
					}
					Dungeon.level = l;
					com.watabou.utils.Bundle snap = new com.watabou.utils.Bundle();
					snap.put("level", l);
					String snapText = snap.toString();
					for (String cls : bosses) {
						if (System.getProperty("agentc.only") != null && !java.util.Arrays.stream(System.getProperty("agentc.only").split(",")).anyMatch(x -> cls.endsWith("." + x))) continue;
						String key = levelName + "@" + cls;
						long[] r = res.computeIfAbsent(key, x -> new long[6]);
						String name = cls;
						for (Mob m : l.mobs) if (m.getClass().getName().equals(cls)) { try { name = m.name(); } catch (Throwable ignored) {} }
						info.put(key, levelName + "\t" + f[1] + "\t" + isNormal + "\t" + cls + "\t" + name.replace("\t", " ") + "\t" + mod);
						int[] got = null;
						for (int pass = 0; pass < 2 && (got == null || got[1] == 0); pass++) {
							Level lv;
							try { lv = read(snapText); } catch (Throwable t) { if (r[0] == 0) System.out.println("NOLOAD " + key + " " + t); break; }
							Dungeon.hero = real;
							try { got = AgentCFight.fight(lv, cls, pass == 0 ? 1 : 4, turns); }
							catch (Throwable t) { if (r[0] == 0) System.out.println("NOFIGHT " + key + " " + t); got = null; break; }
							finally { com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null; }
						}
						if (got == null) continue;
						r[0]++; r[1] += got[0]; r[2] += got[1]; r[3] = Math.max(r[3], got[2]); r[4] += got[3]; r[5] = got[4];
					}
				}
				System.out.println("floor done " + (levelName == null ? "w" + f[0] + " d" + f[1] : levelName.substring(levelName.lastIndexOf('.') + 1)));
			}
			for (Map.Entry<String, long[]> e : res.entrySet()) {
				long[] r = e.getValue();
				String[] in = info.get(e.getKey()).split("\t");
				w.println("BOSS\t" + in[0] + "\t" + in[1] + "\t" + in[2] + "\t" + in[3] + "\t" + in[4] + "\t" + r[0] + "\t" + r[1] + "\t" + String.format("%.2f", r[1] == 0 ? 0 : r[2] / (double) r[1])
						+ "\t" + r[3] + "\t" + String.format("%.3f", r[0] == 0 ? 0 : r[2] / (double) (r[0] * turns)) + "\t" + r[4] + "\t" + r[5] + "\t" + in[5]);
			}
		}
		System.out.println("SUMMARY boss floors " + floors.size() + ", builds " + built + ", failed builds " + fails + ", bosses " + res.size());
		System.exit(0);
	}
}
