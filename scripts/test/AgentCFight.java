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

/** Agent C copy of GameFightReport.fight with animated attacks finished (AgentCAnim), -Dagentc.fix=false turns it off */
public class AgentCFight {
	static boolean FIX = !"false".equals(System.getProperty("agentc.fix"));
	static int[] fight(Level level, String clsName, int dist, int turns) throws Throwable {
		Mob mob = null;
		for (Mob m : level.mobs) if (m.getClass().getName().equals(clsName)) { mob = m; break; }
		if (mob == null) return null;
		Actor.clear();
		level.mobs.clear();
		Dungeon.level = level;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = GameFightReport.STUB;

		Hero hero = new Hero(){
			@Override
			public void die( Object cause ) {
				GameFightReport.KILLS++;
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

		mob.sprite = GameFightReport.sprite(mob);
		mob.sprite.ch = mob;
		new com.watabou.noosa.Group().add(mob.sprite);
		level.mobs.add(mob);
		Actor.add(mob);
		AgentCAnim.prep(mob.sprite);
		int health = mob.HT;
		//angry and hurt, the way a fight starts when the hero swings first
		GameFightReport.ENEMY.set(mob, hero);
		mob.aggro(hero);
		try { if (mob.HP > 1) mob.damage(1, hero); } catch (Throwable ignored) {}
		if (mob.isAlive() && mob.alignment == com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY) mob.state = mob.HUNTING;
		GameFightReport.ENEMY.set(mob, hero);

		for (Actor a : Actor.all()) GameFightReport.TIME.setFloat(a, 0);
		GameFightReport.NOW.setFloat(null, 0);
		int hits = 0, total = 0, max = 0, steps = 0;
		GameFightReport.KILLS = 0;
		while (steps++ < turns * 40) {
			Actor next = null;
			for (Actor a : Actor.all()) if (next == null || GameFightReport.TIME.getFloat(a) < GameFightReport.TIME.getFloat(next)) next = a;
			if (next == null) break;
			float t = GameFightReport.TIME.getFloat(next);
			if (t >= turns) break;
			GameFightReport.NOW.setFloat(null, t);
			if (next == hero) { GameFightReport.TIME.setFloat(hero, t + 1); continue; }
			hero.HP = hero.HT;
			int before = hero.HP, kb = GameFightReport.KILLS;
			try {
				GameFightReport.ACT.invoke(next);
				if (FIX) AgentCAnim.flush(level, hero.sprite);
			} catch (java.lang.reflect.InvocationTargetException e) {
				throw e.getCause();
			}
			if (GameFightReport.TIME.getFloat(next) <= t && Actor.all().contains(next)) GameFightReport.TIME.setFloat(next, t + 1);
			int lost = GameFightReport.KILLS > kb ? before : before - hero.HP;
			if (GameFightReport.DEBUG != null && clsName.endsWith(GameFightReport.DEBUG) && steps < 12) System.out.println("DBG t" + t + " " + next.getClass().getSimpleName() + " state " + (mob.state == null ? null : mob.state.getClass().getSimpleName()) + " mob " + mob.pos + " hero " + hero.pos + " dist " + level.distance(mob.pos, hero.pos) + " lost " + lost + " alive " + mob.isAlive() + " align " + mob.alignment);
			if (lost > 0) { hits++; total += lost; max = Math.max(max, lost); }
		}
		return new int[]{hits, total, max, GameFightReport.KILLS, health};
	}
}
