import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Bundle;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Agent D balance check (2026-11-24). Fights for every hero subclass and armor ability, copied from GameFightReport's
 * manual actor loop. The hero is set to a level and floor, his kit weapon and armor go to +3, the subclass is chosen
 * the way Tengu's mask does it, and he swings at one standard Shattered monster (Brute on floor 12, Ghoul on floor 19)
 * placed on a built floor, with its health raised to 100000 so it never dies. The hero cannot die (a killing blow
 * puts him back to full and counts as a death).
 *
 *   java AgentDFightReport sub <depth> <level> <turns> <talents none|max> <out.tsv> [class filter]
 *   java AgentDFightReport abil <depth> <level> <out.tsv> [class filter]
 *
 * sub lines: class sub hitPct dmgFull dmgHalf dmgTenth dmgStd fightDmg taken heal shield deaths
 *   dmgFull/Half/Tenth is damage per turn into the monster with the hero's health held at 100%, 50%, 10%
 *   (the monster does not act), dmgStd the same at 100% with a standard weapon and armor (Sword+3 and Mail+3 on 12,
 *   Longsword+3 and Scale+3 deeper). fight* is a natural fight where the monster hits back, per turn.
 * abil lines: class ability chargeUsed dmgAll kills heroHeal heroShield allies note
 */
public class AgentDFightReport {
	static Field TIME, NOW, ENEMY, ATK, SEEN;
	static Method ACT;
	static int DEATHS;
	static boolean HOOK;
	static com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene STUB;

	static class Immortal extends Hero {
		@Override
		public void die(Object cause) { DEATHS++; HP = HT; }
	}

	public static void main(String[] args) throws Throwable {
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
		ATK = Hero.class.getDeclaredField("attackTarget"); ATK.setAccessible(true);
		SEEN = Mob.class.getDeclaredField("enemySeen"); SEEN.setAccessible(true);

		if (args[0].equals("sub")) subs(args);
		else if (args[0].equals("abil")) abils(args);
		else if (args[0].equals("abil2")) { HOOK = true; abils(args); }
		else if (args[0].equals("claims")) claims(args);
		else if (args[0].equals("skill")) AgentESkillReport.skills(args);
		else if (args[0].equals("talents")) AgentESkillReport.talents(args);
		System.out.println("done");
		System.exit(0);
	}

	static ArrayList<com.watabou.noosa.Group> GROUPS = new ArrayList<>();
	static void grp(com.watabou.noosa.Visual v) {
		com.watabou.noosa.Group g = new com.watabou.noosa.Group(); g.add(v); GROUPS.add(g);
		if (GROUPS.size() > 40) GROUPS.remove(0);
	}
	/** runs the screen's animations headless, so jumps, bolts and their callbacks finish */
	static void pump(int frames) {
		com.watabou.noosa.Game.elapsed = 0.05f;
		ArrayList<com.watabou.noosa.Group> all = new ArrayList<>(GROUPS);
		for (Field g : com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class.getDeclaredFields()) {
			if (java.lang.reflect.Modifier.isStatic(g.getModifiers()) || !com.watabou.noosa.Group.class.isAssignableFrom(g.getType())) continue;
			try { g.setAccessible(true); Object o = g.get(STUB); if (o != null) all.add((com.watabou.noosa.Group) o); } catch (Throwable ignored) {}
		}
		for (int f = 0; f < frames; f++) for (com.watabou.noosa.Group g : all) { try { g.update(); } catch (Throwable ignored) {} }
		com.watabou.noosa.Game.elapsed = 0f;
	}

	static Talent[] EXTRA; static int EXTRA_PTS;
	static Level LEVEL;
	static int HPOS;

	/** a run as this class at this floor and level, copied into a hero that cannot die, gear at +3 */
	static Hero makeHero(HeroClass cls, int depth, int lvl, boolean std) throws Exception {
		GamesInProgress.selectedClass = cls;
		Dungeon.seed = 777001L;
		Dungeon.init();
		Hero real = Dungeon.hero;
		Bundle b = new Bundle();
		real.storeInBundle(b);
		Hero h = new Immortal();
		h.restoreFromBundle(b);
		Dungeon.hero = h;
		Dungeon.depth = depth;
		Dungeon.branch = 0;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
		if (LEVEL == null || Dungeon.level == null) {
			LEVEL = Dungeon.newLevel();
		}
		Dungeon.level = LEVEL;
		h.sprite = TestBoot.sprite();
		h.sprite.ch = h;
		grp(h.sprite);
		h.lvl = lvl;
		h.attackSkill += lvl - 1;
		h.defenseSkill += lvl - 1;
		h.STR += depth >= 16 ? 6 : 4;
		if (std) {
			KindOfWeapon w = depth >= 16 ? new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword()
					: new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword();
			w.identify(); w.upgrade(3);
			h.belongings.weapon = w;
			Armor a = depth >= 16 ? new com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor()
					: new com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor();
			a.identify(); a.upgrade(3);
			h.belongings.armor = a;
		} else {
			KindOfWeapon w = h.belongings.weapon();
			if (w instanceof Item && ((Item) w).isUpgradable()) ((Item) w).upgrade(3);
			Armor a = h.belongings.armor();
			if (a != null && a.isUpgradable()) a.upgrade(3);
		}
		h.updateHT(true);
		h.HP = h.HT;
		return h;
	}

	static void chooseSub(Hero h, HeroSubClass sub) {
		if (sub == HeroSubClass.NONE) return;
		try { Field cu = Item.class.getDeclaredField("curUser"); cu.setAccessible(true); cu.set(null, h); } catch (Throwable ignored) {}
		try {
			new com.shatteredpixel.shatteredpixeldungeon.items.TengusMask().choose(sub);
		} catch (Throwable t) {
			h.subClass = sub;
			try { Talent.initSubclassTalents(h); } catch (Throwable ignored) {}
		}
		h.subClass = sub;
	}

	static void maxTalents(Hero h, int tiers) {
		for (int t = 0; t < Math.min(tiers, h.talents.size()); t++) {
			LinkedHashMap<Talent, Integer> tier = h.talents.get(t);
			for (Talent k : tier.keySet().toArray(new Talent[0])) tier.put(k, k.maxPoints());
		}
	}

	/** an open spot with 3 free cells around it in every direction */
	static int openCell(Level l) {
		int w = l.width();
		for (int r = 3; r >= 1; r--) {
			for (int i = 0; i < l.length(); i++) {
				int x = i % w, y = i / w;
				if (x < r || y < r || x >= w - r || y >= l.height() - r) continue;
				boolean ok = true;
				for (int dx = -r; dx <= r && ok; dx++) for (int dy = -r; dy <= r && ok; dy++) {
					int c = i + dx + dy * w;
					if (!l.passable[c] || l.solid[c] || l.pit[c] || l.traps.get(c) != null || l.losBlocking[c]) ok = false;
				}
				if (ok) return i;
			}
		}
		return -1;
	}

	static Mob target(int depth) {
		return depth >= 16 ? new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul()
				: new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute();
	}

	static Mob place(Mob m, int pos, boolean huge) {
		if (huge) { m.HT = m.HP = 100000; }
		m.pos = pos;
		m.sprite = GameFightReport.sprite(m);
		m.sprite.ch = m;
		grp(m.sprite);
		LEVEL.mobs.add(m);
		Actor.add(m);
		return m;
	}

	static void startWorld(Hero h) {
		Actor.clear();
		LEVEL.mobs.clear();
		Dungeon.level = LEVEL;
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = STUB;
		h.fieldOfView = new boolean[LEVEL.length()];
		java.util.Arrays.fill(h.fieldOfView, true);
		h.pos = HPOS;
		Actor.add(h);
	}

	static void resetTime() throws Exception {
		for (Actor a : Actor.all()) TIME.setFloat(a, 0);
		NOW.setFloat(null, 0);
	}

	/** hero swings at mob every turn. hold = health fraction held before each swing (0 = natural). mobActs lets it hit back.
	 *  returns dmg dealt, hp lost, hp healed, shield gained, hits, swings */
	static double[] fight(Hero h, Mob[] mobRef, int turns, float hold, boolean mobActs, int depth) throws Throwable {
		double dealt = 0, lost = 0, healed = 0, shield = 0; int swings = 0, hits = 0;
		int steps = 0;
		DEATHS = 0;
		while (steps++ < turns * 60) {
			Mob mob = mobRef[0];
			Actor next = null;
			for (Actor a : Actor.all()) if (next == null || TIME.getFloat(a) < TIME.getFloat(next)) next = a;
			if (next == null) break;
			float t = TIME.getFloat(next);
			if (t >= turns) break;
			NOW.setFloat(null, t);
			if (next instanceof Mob && !mobActs) { TIME.setFloat(next, t + 1); continue; }
			if (next == h && hold > 0) h.HP = Math.max(1, Math.round(h.HT * hold));
			int hpB = h.HP, shB = h.shielding(), mB = mob.HP, dB = DEATHS;
			if (next == h) {
				ENEMY.set(mob, h);
				SEEN.setBoolean(mob, true);
				swing(h, mob);
				swings++;
			} else {
				try { ACT.invoke(next); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
			}
			if (TIME.getFloat(next) <= t && Actor.all().contains(next)) TIME.setFloat(next, t + 1);
			int d = mob.isAlive() ? mB - mob.HP : 0;
			if (next == h && d > 0) hits++;
			if (d > 0) dealt += d;
			if (DEATHS > dB) lost += hpB;
			else if (h.HP < hpB) lost += hpB - h.HP;
			else if (hold == 0) healed += h.HP - hpB;
			int sh = h.shielding();
			if (sh > shB) shield += sh - shB; else lost += shB - sh;
			if (!mob.isAlive() || !Actor.all().contains(mob)) {
				Mob n = place(target(depth), mob.pos, true);
				TIME.setFloat(n, t + 1);
				ENEMY.set(n, h); n.aggro(h); n.state = n.HUNTING;
				mobRef[0] = n;
			}
		}
		if (System.getProperty("agentD.buffs") != null) {
			StringBuilder bs = new StringBuilder("BUFFS " + h.heroClass + " " + h.subClass + " hold " + hold + " mob " + mobRef[0].alignment + " HP " + mobRef[0].HP + ":");
			for (Buff bf : mobRef[0].buffs()) bs.append(' ').append(bf.getClass().getSimpleName());
			bs.append(" | hero:");
			for (Buff bf : h.buffs()) bs.append(' ').append(bf.getClass().getSimpleName());
			System.out.println(bs);
		}
		return new double[]{dealt / turns, lost / turns, healed / turns, shield / turns, hits, swings};
	}

	/** one hero turn: the per turn hooks of Hero.act, then Hero.onAttackComplete without the attack indicator */
	static void swing(Hero h, Mob mob) {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationBossTalents.onHeroTurn(h);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.onHeroTurn(h);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.onHeroTurn(h);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.onHeroTurn(h);
		boolean hit = h.attack(mob);
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.dispel();
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.afterAttack(h, mob, hit, true);
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedHero.attackUsesTurn(h)) h.spend(h.attackDelay());
		else h.spend(0);
		if (hit && h.subClass.is(HeroSubClass.GLADIATOR)) Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo.class).hit(mob);
		if (hit && h.heroClass.is(HeroClass.DUELIST)) Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai.ComboStrikeTracker.class).addHit(mob);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedHero.afterAttack(h, mob);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.onAttackComplete(h);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedElementalist.afterAttack(h);
	}

	static double[] oneFight(HeroClass cls, HeroSubClass sub, int depth, int lvl, boolean max, boolean std, float hold, boolean acts, int turns) throws Throwable {
		Hero h = makeHero(cls, depth, lvl, std);
		chooseSub(h, sub);
		if (max) maxTalents(h, 3);
		if (EXTRA != null) for (Talent t : EXTRA) h.talents.get(0).put(t, EXTRA_PTS);
		h.HP = h.HT;
		startWorld(h);
		Mob m = place(target(depth), HPOS + 1, true);
		ENEMY.set(m, h); m.aggro(h); m.state = m.HUNTING;
		resetTime();
		return fight(h, new Mob[]{m}, turns, hold, acts, depth);
	}

	static void setup(int depth) throws Exception {
		Dungeon.seed = 777001L; GamesInProgress.selectedClass = HeroClass.WARRIOR; Dungeon.init();
		Dungeon.depth = depth; com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
		LEVEL = Dungeon.newLevel(); Dungeon.level = LEVEL;
		HPOS = openCell(LEVEL);
	}

	static void claims(String[] a) throws Throwable {
		PrintWriter out = new PrintWriter(a[1], "UTF-8");
		setup(19);
		//Hoshino's Chase on bosses at a quarter of their health
		Class<?>[] bosses = {com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing.class, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul.class};
		for (Class<?> bc : bosses) {
			for (float frac : new float[]{0.25f, 0.30f}) {
				try {
					Hero h = makeHero(HeroClass.RBA_HOSHINO, 19, 20, false);
					ArmorAbility ab = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.hoshino.RBAChase();
					h.armorAbility = ab;
					ClassArmor ca = ClassArmor.upgrade(h, h.belongings.armor() == null ? new com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor() : h.belongings.armor());
					h.belongings.armor = ca; ca.charge = 100;
					startWorld(h);
					Mob b = place((Mob) bc.getDeclaredConstructor().newInstance(), HPOS + 2, false);
					b.HP = (int) (b.HT * frac);
					int hp0 = b.HP;
					resetTime();
					ab.activateFor(ca, h, b.pos);
					pump(80);
					out.println("chase	" + bc.getSimpleName() + "	HT " + b.HT + "	at " + hp0 + " (" + (int) (frac * 100) + "%)	alive " + b.isAlive() + "	HP " + b.HP + "	charge used " + (100 - ca.charge));
				} catch (Throwable t) { out.println("chase	" + bc.getSimpleName() + "	ERROR " + t); }
			}
		}
		out.flush();
		//Re Blue Archive Aris's Super Nova at RBA_ARIS_T2_4 +3 against full health bosses, 40 beams each (2026-12-21)
		for (Class<?> bc : bosses) {
			try {
				Hero h = makeHero(HeroClass.RBA_ARIS, 19, 20, false);
				for (int i = 0; i < 3; i++) h.upgradeTalent(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.RBA_ARIS_T2_4);
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RBASuperNova nova = h.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RBASuperNova.class);
				if (nova == null) nova = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RBASuperNova();
				startWorld(h);
				Mob b = place((Mob) bc.getDeclaredConstructor().newInstance(), HPOS + 2, false);
				{ java.lang.reflect.Field cu = com.shatteredpixel.shatteredpixeldungeon.items.Item.class.getDeclaredField("curUser"); cu.setAccessible(true); cu.set(null, h); }
				int kills = 0, max = 0, sum = 0, n = 0;
				for (int i = 0; i < 40; i++) {
					b.HP = b.HT;
					if (!b.isAlive() || !Dungeon.level.mobs.contains(b)) break;
					resetTime();
					nova.shootLaser(b.pos);
					pump(10);
					int d = b.HT - Math.max(0, b.HP);
					n++; sum += d; max = Math.max(max, d);
					if (b.HP <= 0 || !Dungeon.level.mobs.contains(b)) { kills++; break; }
				}
				out.println("nova	" + bc.getSimpleName() + "	HT " + b.HT + "	beams " + n + "	one shot kills " + kills + "	max beam " + max + "	avg beam " + (n == 0 ? 0 : sum / n) + "	talent " + h.pointsInTalent(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.RBA_ARIS_T2_4));
			} catch (Throwable t) { out.println("nova	" + bc.getSimpleName() + "	ERROR " + t); }
		}
		out.flush();
		//Yuzu's Cabinet five times in a row
		try {
			Hero h = makeHero(HeroClass.RBA_YUZU, 19, 20, false);
			ArmorAbility ab = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.RBACabinet();
			h.armorAbility = ab;
			ClassArmor ca = ClassArmor.upgrade(h, h.belongings.armor() == null ? new com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor() : h.belongings.armor());
			h.belongings.armor = ca; ca.charge = 40;
			startWorld(h);
			resetTime();
			int uses = 0;
			for (int i = 0; i < 5; i++) {
				if (ca.charge < ab.chargeUse(h)) break;
				ab.activateFor(ca, h, h.pos);
				if (h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.RBACabinet.TimeStasis.class) != null) uses++;
				for (Buff bf : h.buffs(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.RBACabinet.TimeStasis.class).toArray(new Buff[0])) bf.detach();
			}
			out.println("cabinet	start charge 40, cost " + ab.chargeUse(h) + "	stasis applied " + uses + " of 5	charge left " + ca.charge);
		} catch (Throwable t) { out.println("cabinet	ERROR " + t); }
		out.flush();
		//Transformation's Yog Ray, one target and a crowd
		for (int pts = 1; pts <= 3; pts++) {
			for (int crowd = 0; crowd < 2; crowd++) {
				try {
					Hero h = makeHero(HeroClass.WARRIOR, 19, 20, false);
					h.talents.get(0).put(Talent.YOG_RAY, pts);
					startWorld(h);
					int w = LEVEL.width();
					int[] cells = crowd == 0 ? new int[]{HPOS + 2} : new int[]{HPOS + 1, HPOS + 2, HPOS + 3, HPOS + 1 + w, HPOS + 1 - w, HPOS + 2 + w, HPOS + 2 - w};
					ArrayList<Mob> ms = new ArrayList<>();
					for (int c : cells) ms.add(place(target(19), c, true));
					resetTime();
					long tot = 0; int n = 300;
					for (int i = 0; i < n; i++) {
						for (Buff bf : h.buffs(com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationBossTalents.YogRayCooldown.class).toArray(new Buff[0])) bf.detach();
						int before = 0; for (Mob m : ms) before += m.HP;
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationBossTalents.onWandProc(h, ms.get(crowd == 0 ? 0 : 1));
						int after = 0; for (Mob m : ms) after += m.HP;
						tot += before - after;
						for (Mob m : ms) m.HP = m.HT;
					}
					Buff cd = h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationBossTalents.YogRayCooldown.class);
					out.println("yogray	points " + pts + "	" + (crowd == 0 ? "one target" : cells.length + " targets") + "	damage per proc " + String.format("%.1f", tot / (double) n) + "	cooldown " + (cd == null ? "none" : String.format("%.0f", cd.cooldown())));
				} catch (Throwable t) { out.println("yogray	ERROR " + t); }
			}
		}
		out.flush();
		//Wolfish Gaze hit chance
		setup(12);
		for (int def : new int[]{-1, 60, 200}) {
			for (int pts = 0; pts <= 2; pts++) {
				try {
					Hero h = makeHero(HeroClass.WARRIOR, 12, 12, false);
					if (pts > 0) h.talents.get(0).put(Talent.WOLFISH_GAZE, pts);
					startWorld(h);
					Mob m = place(target(12), HPOS + 1, true);
					if (def >= 0) m.defenseSkill = def;
					SEEN.setBoolean(m, true); ENEMY.set(m, h); m.state = m.HUNTING;
					int hits = 0, n = 4000;
					for (int i = 0; i < n; i++) if (Char.hit(h, m, false)) hits++;
					out.println("wolfish	points " + pts + "	Brute defense " + m.defenseSkill + "	hit " + (100 * hits / n) + "%");
				} catch (Throwable t) { out.println("wolfish	ERROR " + t); }
			}
		}
		out.flush();
		//Pump Attack, King Protect, Abacus and Bloodthirsty Berserk in a fight, Warrior on floor 12
		Object[][] tal = {{null, 0}, {Talent.PUMP_ATTACK, 2}, {Talent.KING_PROTECT, 1}, {Talent.KING_PROTECT, 2}};
		for (Object[] t : tal) {
			EXTRA = t[0] == null ? null : new Talent[]{(Talent) t[0]};
			EXTRA_PTS = (Integer) t[1];
			try {
				double[] f = oneFight(HeroClass.WARRIOR, HeroSubClass.NONE, 12, 12, false, false, 1f, false, 400);
				double[] nf = oneFight(HeroClass.WARRIOR, HeroSubClass.NONE, 12, 12, false, false, 0f, true, 400);
				out.println("talent	" + (t[0] == null ? "none" : t[0] + " " + t[1]) + String.format("	dmg %.1f	fight dmg %.1f	taken %.2f	deaths %d", f[0], nf[0], nf[1], DEATHS));
			} catch (Throwable e) { out.println("talent	" + t[0] + "	ERROR " + e); }
		}
		EXTRA = null;
		out.close();
	}

	static void subs(String[] a) throws Throwable {
		int depth = Integer.parseInt(a[1]), lvl = Integer.parseInt(a[2]), turns = Integer.parseInt(a[3]);
		boolean max = a[4].equals("max");
		String filter = a.length > 6 ? a[6] : null;
		Dungeon.seed = 777001L; GamesInProgress.selectedClass = HeroClass.WARRIOR; Dungeon.init();
		Dungeon.depth = depth; com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
		LEVEL = Dungeon.newLevel(); Dungeon.level = LEVEL;
		HPOS = openCell(LEVEL);
		PrintWriter out = new PrintWriter(a[5], "UTF-8");
		Mob probe = target(depth);
		out.println("# depth " + depth + " level " + lvl + " talents " + a[4] + " target " + probe.getClass().getSimpleName() + " def " + probe.defenseSkill + " world " + LEVEL.getClass().getSimpleName() + " pos " + HPOS);
		out.println("class\tsub\thitPct\tdmgFull\tdmgHalf\tdmgTenth\tdmgStd\tfightDmg\ttaken\theal\tshield\tdeaths\thp\tweapon");
		for (HeroClass cls : HeroClass.values()) {
			if (filter != null && !cls.name().matches(filter)) continue;
			ArrayList<HeroSubClass> list = new ArrayList<>();
			list.add(HeroSubClass.NONE);
			try { for (HeroSubClass s : cls.subClasses()) if (!list.contains(s)) list.add(s); } catch (Throwable ignored) {}
			for (HeroSubClass sub : list) {
				StringBuilder sb = new StringBuilder(cls.name() + "\t" + sub.name());
				try {
					double[] f = oneFight(cls, sub, depth, lvl, max, false, 1f, false, turns);
					double[] hf = oneFight(cls, sub, depth, lvl, max, false, 0.5f, false, turns);
					double[] tf = oneFight(cls, sub, depth, lvl, max, false, 0.1f, false, turns);
					double[] sf = oneFight(cls, sub, depth, lvl, max, true, 1f, false, turns);
					int deathsBefore;
					double[] nf = oneFight(cls, sub, depth, lvl, max, false, 0f, true, turns);
					Hero h = Dungeon.hero;
					sb.append(String.format("\t%.0f\t%.1f\t%.1f\t%.1f\t%.1f\t%.1f\t%.1f\t%.2f\t%.2f\t%d\t%d\t%s",
							f[5] == 0 ? 0 : 100 * f[4] / f[5], f[0], hf[0], tf[0], sf[0], nf[0], nf[1], nf[2], nf[3], DEATHS, h.HT,
							h.belongings.weapon() == null ? "-" : h.belongings.weapon().getClass().getSimpleName()));
				} catch (Throwable e) {
					sb.append("\tERROR\t").append(e);
					StackTraceElement[] st = e.getStackTrace();
					for (int i = 0; i < Math.min(3, st.length); i++) sb.append(" at ").append(st[i]);
				}
				out.println(sb); out.flush();
			}
		}
		out.close();
	}

	static void abils(String[] a) throws Throwable {
		int depth = Integer.parseInt(a[1]), lvl = Integer.parseInt(a[2]);
		String filter = a.length > 4 ? a[4] : null;
		Dungeon.seed = 777001L; GamesInProgress.selectedClass = HeroClass.WARRIOR; Dungeon.init();
		Dungeon.depth = depth; com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = null;
		LEVEL = Dungeon.newLevel(); Dungeon.level = LEVEL;
		HPOS = openCell(LEVEL);
		int w = LEVEL.width();
		PrintWriter out = new PrintWriter(a[3], "UTF-8");
		out.println("class\tability\tchargeUsed\tdmgAll\tkills\theroHeal\theroShield\tallies\tdmgPerCharge\tnote");
		for (HeroClass cls : HeroClass.values()) {
			if (filter != null && !cls.name().matches(filter)) continue;
			ArmorAbility[] abs;
			try { abs = cls.armorAbilities(); } catch (Throwable t) { continue; }
			for (int ai = 0; ai < abs.length; ai++) for (int tm = 0; tm < (abs[ai].useTargeting() ? 2 : 1); tm++) {
				StringBuilder sb = new StringBuilder(cls.name());
				try {
					Hero h = makeHero(cls, depth, lvl, false);
					ArmorAbility ab = cls.armorAbilities()[ai];
					sb.append('\t').append(ab.getClass().getSimpleName()).append(ab.useTargeting() ? (tm == 0 ? "@enemy" : "@empty") : "");
					h.armorAbility = ab;
					try { Talent.initArmorTalents(h); } catch (Throwable ignored) {}
					Armor base = h.belongings.armor();
					if (base == null) { base = new com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor(); base.upgrade(3); }
					ClassArmor ca = base instanceof ClassArmor ? (ClassArmor) base : ClassArmor.upgrade(h, base);
					h.belongings.armor = ca;
					ca.charge = 100;
					h.HP = h.HT * 3 / 4;
					startWorld(h);
					//targets: beside, 2 and 3 steps east, and diagonals, normal health (Ghoul or Brute)
					int[] cells = {HPOS + 1, HPOS + 2, HPOS + 3, HPOS + 1 + w, HPOS + 1 - w};
					ArrayList<Mob> ms = new ArrayList<>();
					for (int c : cells) {
						Mob m = place(target(depth), c, false);
						m.HT = m.HP = 1000;
						ENEMY.set(m, h); m.aggro(h); m.state = m.HUNTING;
						ms.add(m);
					}
					resetTime();
					int tgt = !ab.useTargeting() ? h.pos : tm == 0 ? HPOS + 2 : HPOS - 2;
					int hp0 = h.HP, sh0 = h.shielding();
					int chars0 = Actor.chars().size();
					String note = "";
					java.util.Arrays.fill(LEVEL.heroFOV, true);
					if (HOOK) AgentCAnim.prep(h.sprite);
					if (HOOK) AgentESkillReport.hooks(true);
					try { ab.activateFor(ca, h, tgt); } catch (Throwable t) { note = "activate " + t.getClass().getSimpleName() + ":" + t.getMessage(); }
					pump(80);
					if (HOOK) {
						//a second click or a menu target: answer with the target cell (two cells east for abilities with no target)
						if (!AgentESkillReport.PENDING.isEmpty()) note += "second click ";
						AgentESkillReport.answer(tgt == h.pos ? HPOS + 2 : tgt);
						AgentESkillReport.settle(h);
						AgentESkillReport.hooks(false);
					}
					float used = 100 - ca.charge;
					//10 turns for its effects, the hero waits and the monsters stand still
					int steps = 0;
					while (steps++ < 600) {
						Actor next = null;
						for (Actor x : Actor.all()) if (next == null || TIME.getFloat(x) < TIME.getFloat(next)) next = x;
						if (next == null) break;
						float t = TIME.getFloat(next);
						if (t >= 10) break;
						NOW.setFloat(null, t);
						pump(4);
						if (next == h || (next instanceof Mob && ms.contains(next))) { TIME.setFloat(next, t + 1); continue; }
						try { ACT.invoke(next); } catch (Throwable e) { note += " act " + next.getClass().getSimpleName(); TIME.setFloat(next, t + 1); }
						if (TIME.getFloat(next) <= t && Actor.all().contains(next)) TIME.setFloat(next, t + 1);
					}
					int dmg = 0, kills = 0;
					for (Mob m : ms) { if (!m.isAlive()) { kills++; dmg += 1000; } else dmg += 1000 - m.HP; }
					int allies = 0;
					for (Char c : Actor.chars()) if (c != h && c.alignment == Char.Alignment.ALLY) allies++;
					sb.append(String.format("\t%.1f\t%d\t%d\t%d\t%d\t%d\t%.2f\t%s", used, dmg, kills, Math.max(0, h.HP - hp0), Math.max(0, h.shielding() - sh0), allies,
							used <= 0 ? 0 : dmg / used, note.trim()));
				} catch (Throwable e) {
					sb.append("\tERROR\t").append(e);
					StackTraceElement[] st = e.getStackTrace();
					for (int i = 0; i < Math.min(3, st.length); i++) sb.append(" at ").append(st[i]);
				}
				out.println(sb); out.flush();
			}
		}
		out.close();
	}
}
