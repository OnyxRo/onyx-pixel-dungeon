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
 * Whole boss fights with helpers and phases (agent A, 2026-11-23). Builds each boss floor like BossFightReport,
 * wakes the boss, then keeps every monster on the floor (helpers, summons, later phases). The hero stands beside the
 * boss, is healed before every other actor acts and never dies, and hits once a turn for a set amount by depth:
 * an adjacent helper first (weakest first), else the boss, else (boss shielded) the nearest helper anywhere.
 * The fight ends when no boss is left or at the turn cap.
 *
 *   java WholeBossFight <out.tsv> [seeds 3] [maxTurns 300]   -Dboss.depth=N  -Dboss.match=LevelNamePart  -Dboss.place=K
 *
 * FIGHT lines: level depth mod bossClass bossName seed won turns total maxHit perTurn heroDmg sources
 */
public class AgentCWholeFight {
	static int heroDamage(int depth) { return Integer.getInteger("boss.herodmg", Math.round(depth * 1.1f) + 1); }

	static boolean isBoss(Mob m) { return m.properties().contains(Char.Property.BOSS); }

	public static void main(String[] args) throws Exception {
		String out = args[0];
		int seeds = args.length > 1 ? Integer.parseInt(args[1]) : 3;
		int maxTurns = args.length > 2 ? Integer.parseInt(args[2]) : 300;
		String match = System.getProperty("boss.match");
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
		try (PrintWriter w = new PrintWriter(out, "UTF-8")) {
			for (int[] f : floors) {
				if (System.getProperty("boss.depth") != null && f[1] != Integer.getInteger("boss.depth")) continue;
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
						if (match != null && !l.getClass().getName().contains(match)) break;
						Dungeon.level = l;
						l.create();
					} catch (Throwable t) { if (s == 0) System.out.println("NOBUILD w" + f[0] + " d" + f[1] + " " + t); continue; }
					String mod = f[0] < 0 ? "shattered" : logos[f[0]];
					mod = mod.substring(mod.lastIndexOf('/') + 1).replace(".png", "");
					if (!BossFightReport.hasBoss(l)) BossFightReport.wake(l, real);
					Mob boss = null;
					for (Mob m : l.mobs) if (isBoss(m) && (boss == null || m.HT > boss.HT)) boss = m;
					if (boss == null) for (Mob m : l.mobs) if (m.alignment == Char.Alignment.ENEMY && m.HT >= 60 && (boss == null || m.HT > boss.HT)) boss = m;
					if (boss == null) { if (s == 0) w.println("NOBOSS\t" + l.getClass().getSimpleName() + "\t" + f[1] + "\t" + mod); break; }
					String line;
					try { line = fight(l, boss, maxTurns, f[1]); }
					catch (Throwable t) { line = "ERROR " + t; if (s == 0) { System.out.println("FIGHTERR " + l.getClass().getSimpleName() + " " + t); t.printStackTrace(System.out); } }
					finally { com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null; }
					String name = boss.getClass().getSimpleName();
					try { name = boss.name(); } catch (Throwable ignored) {}
					w.println("FIGHT\t" + l.getClass().getSimpleName() + "\t" + f[1] + "\t" + mod + "\t" + boss.getClass().getSimpleName() + "\t" + name.replace("\t", " ") + "\t" + s + "\t" + line);
					w.flush();
				}
				System.out.println("floor done w" + f[0] + " d" + f[1]);
			}
		}
		System.exit(0);
	}

	//monsters a hit did nothing to (minions that cannot be hurt), left alone for 10 turns
	static Map<Mob, Float> IGNORE = new IdentityHashMap<>();

	static Mob adjacentHelper(Level level, Hero hero, Mob boss) {
		Mob best = null;
		for (Mob m : level.mobs) {
			if (m == boss || !m.isAlive() || m.alignment != Char.Alignment.ENEMY) continue;
			if (!level.adjacent(m.pos, hero.pos)) continue;
			if (m.isInvulnerable(Hero.class) || IGNORE.containsKey(m)) continue;
			if (best == null || m.HP < best.HP) best = m;
		}
		return best;
	}

	static Mob nearestHelper(Level level, Hero hero, Mob boss) {
		Mob best = null;
		for (Mob m : level.mobs) {
			if (m == boss || !m.isAlive() || m.alignment != Char.Alignment.ENEMY || m.isInvulnerable(Hero.class) || IGNORE.containsKey(m)) continue;
			if (best == null || level.distance(m.pos, hero.pos) < level.distance(best.pos, hero.pos)) best = m;
		}
		return best;
	}

	static String dbgEnemy(Actor a) { try { Object e = GameFightReport.ENEMY.get(a); return e == null ? "null" : e.getClass().getSimpleName(); } catch (Throwable t) { return "?"; } }

	static void placeHero(Level level, Hero hero, Mob boss) {
		hero.pos = -1;
		int place = Integer.getInteger("boss.place", 1);
		PathFinder.buildDistanceMap(boss.pos, level.passable);
		for (int want = place; want >= 1 && hero.pos < 0; want--)
			for (int i = 0; i < level.length(); i++)
				if (PathFinder.distance[i] == want && level.passable[i] && !level.solid[i] && !level.pit[i] && level.traps.get(i) == null && Actor.findChar(i) == null) { hero.pos = i; break; }
		if (hero.pos < 0) for (int i : PathFinder.NEIGHBOURS8) { int c = boss.pos + i; if (c >= 0 && c < level.length() && level.passable[c] && !level.solid[c]) { hero.pos = c; break; } }
	}

	//a boss that leaves the floor alive (every Tengu at half health) comes back once the level's progress() runs,
	//which in the game happens when the hero walks the maze or reaches the arena. The test calls it and puts the
	//hero back beside him, so the second half is measured too (2026-12-21). -Dagentc.follow=false turns it off.
	static String follow(Level level, Hero hero, Mob main, float t) {
		java.lang.reflect.Method p = null;
		for (Class<?> c = level.getClass(); c != null && p == null; c = c.getSuperclass())
			try { p = c.getDeclaredMethod("progress"); } catch (NoSuchMethodException ignored) {}
		if (p == null) return "noprogress";
		p.setAccessible(true);
		String err = "";
		if (com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator.instance == null) {
			try { new com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator(); }
			catch (Throwable e) {
				try {
					Field u = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); u.setAccessible(true);
					com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator.instance = (com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator)
							((sun.misc.Unsafe) u.get(null)).allocateInstance(com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator.class);
				} catch (Throwable ignored) {}
			}
		}
		for (int k = 0; k < 3 && !level.mobs.contains(main); k++) {
			//maze floors move the hero from the maze exit, so he starts there
			hero.pos = 5 + 2 * level.width();
			try { p.invoke(level); } catch (Throwable e) { err = String.valueOf(e.getCause() == null ? e : e.getCause()); }
		}
		if (!level.mobs.contains(main)) return "notback " + err;
		if (main.sprite == null) { main.sprite = GameFightReport.sprite(main); main.sprite.ch = main; new com.watabou.noosa.Group().add(main.sprite); }
		for (Mob m : level.mobs) if (m.sprite == null) { m.sprite = GameFightReport.sprite(m); m.sprite.ch = m; new com.watabou.noosa.Group().add(m.sprite); }
		if (!Actor.all().contains(main)) Actor.add(main);
		hero.fieldOfView = new boolean[level.length()];
		Arrays.fill(hero.fieldOfView, true);
		placeHero(level, hero, main);
		try { GameFightReport.TIME.setFloat(main, t); GameFightReport.ENEMY.set(main, hero); } catch (Throwable ignored) {}
		main.aggro(hero);
		main.state = main.HUNTING;
		return "back" + (err.isEmpty() ? "" : " " + err);
	}

	static String fight(Level level, Mob boss, int maxTurns, int depth) throws Throwable {
		Actor.clear();
		Dungeon.level = level;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = GameFightReport.STUB;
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
		hero.pos = -1;
		placeHero(level, hero, boss);
		if (hero.pos < 0) return "NOPLACE";
		Actor.init();
		for (Mob m : level.mobs) {
			if (m.sprite == null) { m.sprite = GameFightReport.sprite(m); m.sprite.ch = m; new com.watabou.noosa.Group().add(m.sprite); }
		}
		GameFightReport.ENEMY.set(boss, hero);
		boss.aggro(hero);
		//the game calls notice() when a boss first sees the hero, some bosses start their phases there
		try { boss.notice(); } catch (Throwable ignored) {}
		try { if (boss.HP > 1) boss.damage(1, hero); } catch (Throwable ignored) {}
		if (boss.isAlive() && boss.alignment == Char.Alignment.ENEMY) boss.state = boss.HUNTING;
		for (Actor a : Actor.all()) GameFightReport.TIME.setFloat(a, 0);
		GameFightReport.NOW.setFloat(null, 0);
		int hits = 0, total = 0, max = 0, steps = 0, heroDealt = 0, errs = 0;
		String firstErr = "";
		GameFightReport.KILLS = 0;
		Map<String, Integer> src = new HashMap<>();
		int dmg = heroDamage(depth);
		float t = 0;
		boolean won = false, gone = false;
		float goneSince = -1;
		Mob main = boss;
		int follows = 0, total1 = 0;
		boolean ritualDone = false;
		float half2 = -1;
		String followNote = "";
		String debug = System.getProperty("fight.debug");
		while (steps++ < maxTurns * 400) {
			//the fight is over when no boss is left standing
			//a boss that leaves the floor alive (Tengu between phases) is waited for, up to 30 turns
			if (!level.mobs.contains(main) && main.HP > 0 && follows < 2 && !"false".equals(System.getProperty("agentc.follow"))) {
				follows++;
				String r = follow(level, hero, main, t);
				followNote += (followNote.isEmpty() ? "" : ",") + r.replace("\t", " ").replace("\n", " ");
				if (r.startsWith("back") && half2 < 0) { half2 = t; total1 = total; }
			}
			//Abyssalnite's New Tengu cannot be hurt in his arena until the hero lays the four mystery hearts around the
			//ritual cell. -Dboss.ritual=N does that N turns into the second half
			if (half2 >= 0 && !ritualDone && Integer.getInteger("boss.ritual", -1) >= 0 && t - half2 >= Integer.getInteger("boss.ritual", -1)) {
				ritualDone = true;
				try {
					Class<?> mh = Class.forName("com.shatteredpixel.shatteredpixeldungeon.items.quest.MysteryHeart");
					int rp = mh.getField("ritualPos").getInt(null);
					for (int c : new int[]{rp - level.width(), rp + 1, rp + level.width(), rp - 1})
						level.drop((com.shatteredpixel.shatteredpixeldungeon.items.Item) mh.getConstructor().newInstance(), c);
					java.lang.reflect.Method ch = mh.getDeclaredMethod("checkHearts"); ch.setAccessible(true); ch.invoke(null);
					followNote += ",ritual@" + Math.round(t);
				} catch (Throwable e) { followNote += ",ritualfail " + (e.getCause() == null ? e : e.getCause()); }
			}
			if (main.HP <= 0 && !main.isAlive()) { won = true; break; }
			if (!main.isAlive() || !level.mobs.contains(main)) {
				Mob other = null;
				for (Mob m : level.mobs) if (m.isAlive() && isBoss(m) && m.alignment == Char.Alignment.ENEMY) { other = m; break; }
				if (other != null) { main = other; goneSince = -1; }
				else if (!main.isAlive()) { won = true; break; }
				else if (goneSince < 0) goneSince = GameFightReport.TIME.getFloat(hero);
				else if (GameFightReport.TIME.getFloat(hero) - goneSince > 30) { gone = true; break; }
			} else goneSince = -1;
			Actor next = null;
			for (Actor a : Actor.all()) if (next == null || GameFightReport.TIME.getFloat(a) < GameFightReport.TIME.getFloat(next)) next = a;
			if (next == null) break;
			t = GameFightReport.TIME.getFloat(next);
			if (t >= maxTurns) break;
			GameFightReport.NOW.setFloat(null, t);
			if (next == hero) {
				GameFightReport.TIME.setFloat(hero, t + 1);
				final float now = t;
				IGNORE.entrySet().removeIf(e -> e.getValue() < now);
				//-Dboss.focus=true hits the boss whenever he can be hurt, the way a player ignores endless spawns
				Mob target = Boolean.getBoolean("boss.focus") && !main.isInvulnerable(Hero.class) && level.mobs.contains(main) ? main : adjacentHelper(level, hero, main);
				if (target == null && !main.isInvulnerable(Hero.class)) target = main;
				if (target == null) target = nearestHelper(level, hero, main);
				if (target != null && dmg > 0) {
					int d = Math.max(1, dmg - target.drRoll());
					int before = target.HP;
					try { target.damage(d, hero); } catch (Throwable e) { if (debug != null) System.out.println("DBG herohit " + e); }
					heroDealt += Math.max(0, before - target.HP);
					if (target != main && target.HP >= before && target.isAlive()) IGNORE.put(target, t + 10);
				}
				continue;
			}
			if (next instanceof Mob && ((Mob) next).sprite == null) { Mob m = (Mob) next; m.sprite = GameFightReport.sprite(m); m.sprite.ch = m; new com.watabou.noosa.Group().add(m.sprite); }
			//a sprite left visible plays its attack and waits for an animation that never ends headless
			for (Mob m : level.mobs) if (m.sprite != null) m.sprite.visible = false;
			hero.HP = hero.HT;
			int before = hero.HP, kb = GameFightReport.KILLS;
			try {
				Object r = GameFightReport.ACT.invoke(next);
				if (AgentCFight.FIX) AgentCAnim.flush(level, hero.sprite);
				//bosses whose attack always waits for its animation (Tengu throws are "always visible") never finish it
				//headless, so the throw lands here, at the time the boss already spent on it
				if (Boolean.FALSE.equals(r) && next instanceof Mob && next.getClass().getSimpleName().matches(System.getProperty("boss.async", AgentCFight.FIX ? "NONE" : ".*Tengu.*"))) {
					float after = GameFightReport.TIME.getFloat(next);
					((Mob) next).onAttackComplete();
					if (after > t) GameFightReport.TIME.setFloat(next, after);
				}
			}
			catch (java.lang.reflect.InvocationTargetException e) {
				//screen-only code (banners, camera) breaks headless, the fight goes on after it
				if (errs++ == 0) firstErr = next.getClass().getSimpleName() + ":" + e.getCause();
				//a boss at 0 health whose death runs into screen code (Tengu's banner and arena tiles) is beaten
				if (main.HP <= 0) { won = true; break; }
				if (errs > 200) throw e.getCause();
			}
			if (GameFightReport.TIME.getFloat(next) <= t && Actor.all().contains(next)) GameFightReport.TIME.setFloat(next, t + 1);
			int lost = GameFightReport.KILLS > kb ? before : before - hero.HP;
			if (debug != null && steps < 60) System.out.println("DBG t" + t + " " + next.getClass().getSimpleName() + " boss " + main.pos + " hp " + main.HP + " hero " + hero.pos + " dist " + level.distance(main.pos, hero.pos) + " lost " + lost + " mobs " + level.mobs.size() + (next instanceof Mob ? " st " + (((Mob) next).state == null ? null : ((Mob) next).state.getClass().getSimpleName()) + " fov " + (((Mob) next).fieldOfView == null ? null : ((Mob) next).fieldOfView[hero.pos]) + " vis " + ((Mob) next).sprite.visible + " herovis " + hero.sprite.visible + " inv " + hero.invisible + " en " + dbgEnemy(next) : ""));
			if (lost > 0) { hits++; total += lost; max = Math.max(max, lost); src.merge(next.getClass().getSimpleName(), lost, Integer::sum); }
		}
		int turns = Math.max(1, Math.round(t));
		StringBuilder sb = new StringBuilder();
		src.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(4).forEach(e -> sb.append(e.getKey()).append('=').append(e.getValue()).append(' '));
		IGNORE.clear();
		return (won ? "true" : gone ? "gone" : "false") + "\t" + turns + "\t" + total + "\t" + max + "\t" + String.format("%.2f", total / (double) turns) + "\t" + heroDealt + "\t" + sb.toString().trim() + "\t" + errs + "\t" + firstErr.replace("\t", " ").replace("\n", " ")
				+ (half2 < 0 ? "\t-\t-\t-\t-" : String.format("\t%.0f\t%d\t%.0f\t%.2f", half2, total - total1, t - half2, (total - total1) / Math.max(1.0, t - half2)))
				+ "\t" + (followNote.isEmpty() ? "-" : followNote);
	}
}
