import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.watabou.utils.PathFinder;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Floor pressure (agent A, 2026-11-23). Builds real seeded floors the way GameFightReport does and plays each twice.
 *
 * Arrivals: every monster stays, the floor's respawner runs, the hero stands at the entrance and is healed before
 * every actor acts, and kills the nearest enemy every 10 turns (a hero clearing the floor). Every monster that
 * appears on the floor is counted, with the actor whose turn brought it.
 *
 * Hazards: every monster taken off, no respawner, the hero walks the floor one cell a turn (unvisited cells first,
 * traps stepped around) and every point of health he loses is counted by its source.
 *
 *   java FloorPressure <out.tsv> [seeds 6] [turns 300] [maxDepth 24]
 *
 * FLOOR lines: seed depth mod world feeling startMobs arrivals kills arrivalSources mobDamage otherDamage hazardDamage hazardSources errors
 */
public class FloorPressure {
	static Hero newHero(Level level, int depth) {
		Hero hero = new Hero(){
			@Override
			public void die( Object cause ) { GameFightReport.KILLS++; HP = HT; }
		};
		Dungeon.hero = hero;
		hero.live();
		for (Buff b : hero.buffs().toArray(new Buff[0])) b.detach();
		hero.sprite = TestBoot.sprite();
		hero.sprite.ch = hero;
		new com.watabou.noosa.Group().add(hero.sprite);
		hero.lvl = Math.max(1, depth - 2);
		hero.attackSkill = 10 + hero.lvl - 1;
		hero.defenseSkill = 5 + hero.lvl - 1;
		hero.updateHT(true);
		hero.HP = hero.HT;
		hero.fieldOfView = new boolean[level.length()];
		Arrays.fill(hero.fieldOfView, true);
		return hero;
	}

	static int startCell(Level l) {
		int c = l.entrance();
		if (c >= 0 && l.passable[c]) return c;
		for (int i = 0; i < l.length(); i++) if (l.passable[i] && !l.solid[i] && l.traps.get(i) == null) return i;
		return -1;
	}

	static void sprites(Level l) {
		for (Mob m : l.mobs) {
			if (m.sprite == null) { m.sprite = GameFightReport.sprite(m); m.sprite.ch = m; new com.watabou.noosa.Group().add(m.sprite); }
			m.sprite.visible = false;
		}
	}

	static String label(Actor a) {
		String n = a.getClass().getSimpleName();
		if (n.isEmpty()) n = a.getClass().getName().substring(a.getClass().getName().lastIndexOf('.') + 1);
		return n;
	}

	public static void main(String[] args) throws Exception {
		String out = args[0];
		int seeds = args.length > 1 ? Integer.parseInt(args[1]) : 6;
		int turns = args.length > 2 ? Integer.parseInt(args[2]) : 300;
		int maxDepth = args.length > 3 ? Integer.parseInt(args[3]) : 24;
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
		HeroClass[] classes = {HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC};
		try (PrintWriter w = new PrintWriter(out, "UTF-8")) {
			for (int s = 0; s < seeds; s++) {
				GamesInProgress.selectedClass = classes[s % classes.length];
				Dungeon.seed = 5000011L * (s + 1);
				Dungeon.init();
				Hero real = Dungeon.hero;
				for (int d = 2; d <= maxDepth; d++) {
					if (d % 5 == 0) continue;
					Dungeon.hero = real;
					Dungeon.depth = d;
					Dungeon.branch = 0;
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
					Level l;
					try { l = Dungeon.newLevel(); } catch (Throwable t) { System.out.println("NOBUILD s" + s + " d" + d + " " + t); continue; }
					Dungeon.level = l;
					String mod = WorldShuffle.modKey(l);
					if (mod == null) mod = "shattered";
					String world = l.getClass().getSimpleName();
					try { world = WorldShuffle.worldName(l).replace("\t", " "); } catch (Throwable ignored) {}
					com.watabou.utils.Bundle snap = new com.watabou.utils.Bundle();
					snap.put("level", l);
					String snapText = snap.toString();
					String a, b;
					try { a = arrivals(BossFightReport.read(snapText), d, turns); } catch (Throwable t) { a = "ERR\tERR\tERR\t" + t.toString().replace("\t", " ") + "\t0\t0"; }
					finally { com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null; }
					try { b = hazards(BossFightReport.read(snapText), d, turns, s); } catch (Throwable t) { b = "ERR\t" + t.toString().replace("\t", " ") + "\t0"; }
					finally { com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null; }
					w.println("FLOOR\t" + s + "\t" + d + "\t" + mod + "\t" + world + "\t" + l.feeling + "\t" + a + "\t" + b);
					w.flush();
				}
				System.out.println("seed done " + s);
			}
		}
		System.exit(0);
	}

	//startMobs arrivals kills sources mobDamage otherDamage
	static String arrivals(Level l, int depth, int turns) throws Throwable {
		Actor.clear();
		Dungeon.level = l;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = GameFightReport.STUB;
		Hero hero = newHero(l, depth);
		hero.pos = startCell(l);
		Actor.init();
		l.addRespawner();
		sprites(l);
		Set<Mob> known = Collections.newSetFromMap(new IdentityHashMap<>());
		int start = 0;
		for (Mob m : l.mobs) { known.add(m); if (m.alignment == Char.Alignment.ENEMY) start++; }
		for (Actor a : Actor.all()) GameFightReport.TIME.setFloat(a, GameFightReport.TIME.getFloat(a) - (float) GameFightReport.NOW.getFloat(null));
		GameFightReport.NOW.setFloat(null, 0);
		int arrivals = 0, kills = 0, mobDmg = 0, otherDmg = 0, steps = 0, errs = 0;
		Map<String, Integer> src = new TreeMap<>();
		while (steps++ < turns * 300) {
			Actor next = null;
			for (Actor x : Actor.all()) if (next == null || GameFightReport.TIME.getFloat(x) < GameFightReport.TIME.getFloat(next)) next = x;
			if (next == null) break;
			float t = GameFightReport.TIME.getFloat(next);
			if (t >= turns) break;
			GameFightReport.NOW.setFloat(null, t);
			if (next == hero) {
				GameFightReport.TIME.setFloat(hero, t + 1);
				if (Math.round(t) % 10 == 9) {
					Mob near = null;
					for (Mob m : l.mobs) if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && (near == null || l.distance(m.pos, hero.pos) < l.distance(near.pos, hero.pos))) near = m;
					if (near != null) { try { near.die(hero); } catch (Throwable e) { errs++; } kills++; }
				}
				continue;
			}
			for (Mob m : l.mobs) if (m.sprite != null) m.sprite.visible = false;
			if (next instanceof Mob && ((Mob) next).sprite == null) sprites(l);
			hero.HP = hero.HT;
			int before = hero.HP, kb = GameFightReport.KILLS;
			try { GameFightReport.ACT.invoke(next); }
			catch (java.lang.reflect.InvocationTargetException e) { if (errs++ > 200) throw e.getCause(); }
			if (GameFightReport.TIME.getFloat(next) <= t && Actor.all().contains(next)) GameFightReport.TIME.setFloat(next, t + 1);
			int lost = GameFightReport.KILLS > kb ? before : before - hero.HP;
			if (lost > 0) { if (next instanceof Mob) mobDmg += lost; else otherDmg += lost; }
			for (Mob m : l.mobs.toArray(new Mob[0])) {
				if (known.add(m) && m.alignment == Char.Alignment.ENEMY) { arrivals++; src.merge(label(next), 1, Integer::sum); }
			}
		}
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, Integer> e : src.entrySet()) sb.append(e.getKey()).append('=').append(e.getValue()).append(' ');
		return start + "\t" + arrivals + "\t" + kills + "\t" + sb.toString().trim() + "\t" + mobDmg + "\t" + otherDmg;
	}

	//hazardDamage sources errors
	static String hazards(Level l, int depth, int turns, int seed) throws Throwable {
		Actor.clear();
		Dungeon.level = l;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = GameFightReport.STUB;
		for (Mob m : l.mobs.toArray(new Mob[0])) l.mobs.remove(m);
		Hero hero = newHero(l, depth);
		hero.pos = startCell(l);
		Actor.init();
		for (Actor a : Actor.all()) GameFightReport.TIME.setFloat(a, 0);
		GameFightReport.NOW.setFloat(null, 0);
		Random rnd = new Random(seed * 31L + depth);
		boolean[] visited = new boolean[l.length()];
		int total = 0, steps = 0, errs = 0;
		Map<String, Integer> src = new TreeMap<>();
		while (steps++ < turns * 300) {
			Actor next = null;
			for (Actor x : Actor.all()) if (next == null || GameFightReport.TIME.getFloat(x) < GameFightReport.TIME.getFloat(next)) next = x;
			if (next == null) break;
			float t = GameFightReport.TIME.getFloat(next);
			if (t >= turns) break;
			GameFightReport.NOW.setFloat(null, t);
			hero.HP = hero.HT;
			int before = hero.HP, kb = GameFightReport.KILLS;
			String who;
			if (next == hero) {
				GameFightReport.TIME.setFloat(hero, t + 1);
				who = "terrain";
				//one step, an unvisited open neighbour first
				ArrayList<Integer> fresh = new ArrayList<>(), any = new ArrayList<>();
				for (int o : PathFinder.NEIGHBOURS8) {
					int c = hero.pos + o;
					if (c < 0 || c >= l.length() || !l.passable[c] || l.solid[c] || l.pit[c] || l.traps.get(c) != null || Actor.findChar(c) != null) continue;
					any.add(c); if (!visited[c]) fresh.add(c);
				}
				ArrayList<Integer> pick = fresh.isEmpty() ? any : fresh;
				if (!pick.isEmpty()) {
					int c = pick.get(rnd.nextInt(pick.size()));
					hero.pos = c; visited[c] = true;
					try { l.occupyCell(hero); } catch (Throwable e) { errs++; }
				}
			} else {
				who = label(next);
				try { GameFightReport.ACT.invoke(next); }
				catch (java.lang.reflect.InvocationTargetException e) { if (errs++ > 200) throw e.getCause(); }
				if (GameFightReport.TIME.getFloat(next) <= t && Actor.all().contains(next)) GameFightReport.TIME.setFloat(next, t + 1);
			}
			int lost = GameFightReport.KILLS > kb ? before : before - hero.HP;
			if (lost > 0) { total += lost; src.merge(who, lost, Integer::sum); }
			//monsters a hazard brings (a level spawning them) are noted but taken off again
			for (Mob m : l.mobs.toArray(new Mob[0])) { src.merge("spawned:" + m.getClass().getSimpleName(), 1, Integer::sum); l.mobs.remove(m); Actor.remove(m); }
		}
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, Integer> e : src.entrySet()) sb.append(e.getKey()).append('=').append(e.getValue()).append(' ');
		return total + "\t" + sb.toString().trim() + "\t" + errs;
	}
}
