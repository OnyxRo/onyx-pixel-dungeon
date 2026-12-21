import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Agent E balance check (2026-12-21). The hero skills AgentDFightReport's melee fights could not use. Same setups as
 * its sub mode (floor 12, level 12, no talents, Brute; floor 19, level 20, tiers 1 to 3 maxed, Ghoul; kit at +3,
 * monster at 100000 health standing still, hero health held full). Each hero turn the skill under test is tried
 * first: an item action from the starting kit (wand zap, bow shot, throw, gun, weapon ability and so on), a Combo
 * finisher, a Monk ability or a Cleric spell. Targeting prompts are caught by GameScene.testCellHook and answered with
 * the monster's cell, and sprite animations and missiles are flushed (AgentCAnim) so callbacks land. If the skill
 * spent no time the hero swings in melee instead. Variants ending in +act also press whatever the action button
 * (ActionIndicator) offers first, which is how Sniper's shots, Assassin's blink strike and similar work.
 * Thrown items that land on the floor go back in the pack for free (picking them up would cost turns in a run).
 *
 *   java AgentDFightReport skill <depth> <level> <turns> <none|max> <out.tsv> [class regex]
 *   java AgentDFightReport talents <out.tsv>
 *
 * skill lines: class sub variant dmgPerTurn uses meleeSwings converted allies note
 */
public class AgentESkillReport {

	static final List<CellSelector.Listener> PENDING = new ArrayList<>();

	static void hooks(boolean on) {
		GameScene.testCellHook = on ? PENDING::add : null;
		GameScene.testItemHook = on ? s -> { } : null;
	}

	static void answer(int cell) {
		for (int i = 0; i < 4 && !PENDING.isEmpty(); i++) {
			CellSelector.Listener l = PENDING.remove(0);
			try { l.onSelect(cell); } catch (Throwable t) { NOTE.add("select " + t.getClass().getSimpleName()); }
		}
		PENDING.clear();
	}

	static void settle(Hero h) {
		AgentCAnim.flush(AgentDFightReport.LEVEL, h.sprite);
		AgentDFightReport.pump(6);
		AgentCAnim.flush(AgentDFightReport.LEVEL, h.sprite);
	}

	static java.util.LinkedHashSet<String> NOTE = new java.util.LinkedHashSet<>();

	static boolean skipItem(Item i) {
		String n = i.getClass().getName();
		return n.contains(".potions.") || n.contains(".scrolls.") || n.contains(".food.") || n.contains(".bags.") || n.contains(".keys.")
				|| n.contains(".stones.") || n.contains(".plants.") || n.contains(".journal.") || n.endsWith(".Gold") || n.endsWith(".Dewdrop")
				|| n.endsWith(".Waterskin") || n.endsWith(".Ankh") || n.contains(".bombs.");
	}

	static final java.util.Set<String> SKIP_ACT = new java.util.HashSet<>(java.util.Arrays.asList(
			"DROP", "EQUIP", "UNEQUIP", "EAT", "DRINK", "READ", "INFO", "IMBUE", "AFFIX", "LIGHT", "TAKEOFF", "WEAR", "DETACH", "UNLOAD", "PAINT", "BREW"));

	/** every variant worth fighting for this hero */
	static ArrayList<String> variants(Hero h) {
		ArrayList<String> v = new ArrayList<>();
		v.add("melee");
		v.add("melee+act");
		for (Item i : h.belongings) {
			if (skipItem(i)) continue;
			ArrayList<String> acts;
			try { acts = i.actions(h); } catch (Throwable t) { continue; }
			for (String a : acts) {
				if (SKIP_ACT.contains(a)) continue;
				if (a.equals("THROW") && !(i instanceof MissileWeapon)) continue;
				String k = "item:" + i.getClass().getSimpleName() + ":" + a;
				if (!v.contains(k)) { v.add(k); v.add(k + "+act"); }
				if (a.equals("ABILITY") && !v.contains(k + "@2")) v.add(k + "@2");
			}
		}
		if (h.subClass.is(HeroSubClass.GLADIATOR)) for (Combo.ComboMove m : Combo.ComboMove.values()) if (m != Combo.ComboMove.PARRY) v.add("combo:" + m.name());
		if (h.subClass.is(HeroSubClass.MONK)) for (int i = 0; i < MonkEnergy.MonkAbility.abilities.length; i++) v.add("monk:" + i + ":" + MonkEnergy.MonkAbility.abilities[i].getClass().getSimpleName());
		HolyTome tome = h.belongings.getItem(HolyTome.class);
		if (tome != null) {
			for (ClericSpell s : ClericSpell.getAllSpells()) {
				try { if (tome.canCast(h, s)) v.add("spell:" + s.getClass().getSimpleName()); } catch (Throwable ignored) {}
			}
		}
		return v;
	}

	static Item findItem(Hero h, String cls) {
		for (Item i : h.belongings) if (i.getClass().getSimpleName().equals(cls)) return i;
		return null;
	}

	/** tries the variant's skill once; the caller checks whether time passed */
	/** the cell distance the variant fights at: melee skills beside the monster, ranged ones three cells off */
	static int dist(Hero h, String var) {
		if (var.contains("@")) return Integer.parseInt(var.substring(var.indexOf('@') + 1, var.indexOf('@') + 2));
		if (var.startsWith("spell:")) return 1;
		if (var.startsWith("item:")) {
			Item i = findItem(h, var.split(":")[1]);
			return i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon ? 1 : 3;
		}
		return 1;
	}

	/** tries the variant's skill once, true when it was ready to use (the caller checks whether time passed) */
	static boolean trySkill(Hero h, Mob m, String var) throws Throwable {
		if (var.contains("+act") && ActionIndicator.action != null) {
			float t0 = AgentDFightReport.TIME.getFloat(h);
			int hp0 = m.HP;
			try { ActionIndicator.action.doAction(); } catch (Throwable t) { NOTE.add("act " + t.getClass().getSimpleName()); }
			answer(m.pos); settle(h);
			if (AgentDFightReport.TIME.getFloat(h) > t0 || m.HP < hp0) { ACTS++; if (AgentDFightReport.TIME.getFloat(h) > t0) return true; }
		}
		String base = var.replace("+act", "");
		if (base.contains("@")) base = base.substring(0, base.indexOf('@'));
		if (base.startsWith("item:")) {
			String[] p = base.split(":");
			Item i = findItem(h, p[1]);
			if (i == null) { NOTE.add("item gone"); return false; }
			i.execute(h, p[2]);
			if (PENDING.isEmpty() && h.curAction == null && AgentDFightReport.TIME.getFloat(h) <= AgentDFightReport.NOW.getFloat(null)) { settle(h); return false; }
		} else if (base.startsWith("combo:")) {
			Combo c = h.buff(Combo.class);
			Combo.ComboMove mv = Combo.ComboMove.valueOf(base.substring(6));
			if (c == null || c.getComboCount() < mv.comboReq) return false;
			c.useMove(mv);
		} else if (base.startsWith("monk:")) {
			MonkEnergy me = h.buff(MonkEnergy.class);
			MonkEnergy.MonkAbility ab = MonkEnergy.MonkAbility.abilities[Integer.parseInt(base.split(":")[1])];
			if (me == null || me.energy < ab.energyCost()) return false;
			ab.doAbility(h, m.pos);
		} else if (base.startsWith("spell:")) {
			HolyTome tome = h.belongings.getItem(HolyTome.class);
			boolean cast = false;
			for (ClericSpell s : ClericSpell.getAllSpells()) {
				if (!s.getClass().getSimpleName().equals(base.substring(6))) continue;
				if (tome == null || !tome.canCast(h, s)) return false;
				s.onCast(tome, h); cast = true;
			}
			if (!cast) return false;
		} else return false;
		answer(m.pos);
		settle(h);
		return true;
	}

	static int USES, MELEE, CONVERTED, ACTS, DIST;

	static double fight(HeroClass cls, HeroSubClass sub, int depth, int lvl, boolean max, int turns, String var) throws Throwable {
		Hero h = AgentDFightReport.makeHero(cls, depth, lvl, false);
		AgentDFightReport.chooseSub(h, sub);
		if (max) AgentDFightReport.maxTalents(h, 3);
		h.HP = h.HT;
		//the rest of the kit's weapons and wands at +3 too, like the equipped weapon
		for (Item i : h.belongings) {
			if (i == h.belongings.weapon() || i == h.belongings.armor() || !i.isUpgradable()) continue;
			if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon || i instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) { i.identify(); i.upgrade(3); }
		}
		AgentDFightReport.startWorld(h);
		DIST = dist(h, var);
		java.util.Arrays.fill(AgentDFightReport.LEVEL.heroFOV, true);
		AgentCAnim.prep(h.sprite);
		//the Monk gains energy from kills and this monster never dies, so he starts with one full bar
		if (var.startsWith("monk:")) { MonkEnergy me = Buff.affect(h, MonkEnergy.class); me.energy = me.energyCap(); }
		//melee skills beside the monster, ranged ones three cells east so they are not point blank (the melee fallback, swing(), hits from anywhere)
		Mob mob = AgentDFightReport.place(AgentDFightReport.target(depth), AgentDFightReport.HPOS + DIST, true);
		AgentDFightReport.ENEMY.set(mob, h); mob.aggro(h); mob.state = mob.HUNTING;
		AgentDFightReport.resetTime();
		ActionIndicator.action = null;
		USES = 0; MELEE = 0; CONVERTED = 0; ACTS = 0;
		double dealt = 0;
		int steps = 0;
		hooks(true);
		try {
			while (steps++ < turns * 80) {
				Actor next = null;
				for (Actor a : Actor.all()) if (next == null || AgentDFightReport.TIME.getFloat(a) < AgentDFightReport.TIME.getFloat(next)) next = a;
				if (next == null) break;
				float t = AgentDFightReport.TIME.getFloat(next);
				if (t >= turns) break;
				AgentDFightReport.NOW.setFloat(null, t);
				if (next == mob) { AgentDFightReport.TIME.setFloat(next, t + 1); continue; }
				int mB = mob.HP;
				if (next == h) {
					//lunges, leaps and knockbacks move them; put both back so every turn starts the same
					if (h.pos != AgentDFightReport.HPOS && Actor.findChar(AgentDFightReport.HPOS) == null) h.pos = AgentDFightReport.HPOS;
					int home = AgentDFightReport.HPOS + DIST;
					if (mob.pos != home && Actor.findChar(home) == null) mob.pos = home;
					h.HP = h.HT;
					h.ready = true;
					AgentDFightReport.ENEMY.set(mob, h);
					AgentDFightReport.SEEN.setBoolean(mob, true);
					boolean tried = false;
					if (!var.equals("melee")) {
						try { tried = trySkill(h, mob, var); } catch (Throwable e) { NOTE.add("skill " + e.getClass().getSimpleName() + ":" + e.getMessage()); PENDING.clear(); }
						if (AgentDFightReport.TIME.getFloat(h) <= t && h.curAction != null) {
							try { AgentDFightReport.ACT.invoke(h); } catch (Throwable e) { NOTE.add("heroact " + e.getClass().getSimpleName()); }
							answer(mob.pos); settle(h);
						}
						h.curAction = null;
					}
					if (tried) USES++;
					if (AgentDFightReport.TIME.getFloat(h) <= t) {
						AgentDFightReport.swing(h, mob);
						settle(h);
						MELEE++;
					}
				} else {
					try { AgentDFightReport.ACT.invoke(next); } catch (java.lang.reflect.InvocationTargetException e) { NOTE.add("act " + next.getClass().getSimpleName() + " " + e.getCause()); AgentDFightReport.TIME.setFloat(next, t + 1); }
					settle(h);
				}
				if (AgentDFightReport.TIME.getFloat(next) <= t && Actor.all().contains(next)) AgentDFightReport.TIME.setFloat(next, t + 1);
				if (mob.isAlive() && mB > mob.HP) dealt += mB - mob.HP;
				//thrown things go back in the pack
				for (Heap hp : AgentDFightReport.LEVEL.heaps.valueList().toArray(new Heap[0])) {
					for (Item it : hp.items.toArray(new Item[0])) if (!skipItem(it)) it.collect(h.belongings.backpack);
					hp.destroy();
				}
				if (!mob.isAlive() || !Actor.all().contains(mob) || mob.alignment != Char.Alignment.ENEMY) {
					if (mob.isAlive() && mob.alignment != Char.Alignment.ENEMY) { CONVERTED++; AgentDFightReport.LEVEL.mobs.remove(mob); Actor.remove(mob); }
					else if (mob.isAlive() == false && mB > 0) dealt += mB;
					Mob n = AgentDFightReport.place(AgentDFightReport.target(depth), freeNear(AgentDFightReport.HPOS + DIST), true);
					AgentDFightReport.TIME.setFloat(n, t + 1);
					AgentDFightReport.ENEMY.set(n, h); n.aggro(h); n.state = n.HUNTING;
					mob = n;
				}
			}
		} finally { hooks(false); }
		return dealt / turns;
	}

	static int freeNear(int c) {
		int w = AgentDFightReport.LEVEL.width();
		for (int d : new int[]{0, 1, -1, w, -w, 2, -2, 1 + w, 1 - w, 2 * w, -2 * w})
			if (Actor.findChar(c + d) == null && AgentDFightReport.LEVEL.passable[c + d]) return c + d;
		return c;
	}

	static int allies() {
		int n = 0;
		for (Char c : Actor.chars()) if (!(c instanceof Hero) && c.alignment == Char.Alignment.ALLY) n++;
		return n;
	}

	static void skills(String[] a) throws Throwable {
		int depth = Integer.parseInt(a[1]), lvl = Integer.parseInt(a[2]), turns = Integer.parseInt(a[3]);
		boolean max = a[4].equals("max");
		String filter = a.length > 6 ? a[6] : null;
		AgentDFightReport.setup(depth);
		if (com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera == null) com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera = new com.watabou.noosa.Camera(0, 0, 320, 240, 1f);
		PrintWriter out = new PrintWriter(a[5], "UTF-8");
		out.println("# depth " + depth + " level " + lvl + " talents " + a[4] + " target " + AgentDFightReport.target(depth).getClass().getSimpleName() + " turns " + turns);
		out.println("class\tsub\tvariant\tdmgPerTurn\tuses\tmelee\tactButton\tconverted\tallies\tnote");
		for (HeroClass cls : HeroClass.values()) {
			if (filter != null && !cls.name().matches(filter)) continue;
			ArrayList<HeroSubClass> subs = new ArrayList<>();
			subs.add(HeroSubClass.NONE);
			try { for (HeroSubClass s : cls.subClasses()) if (!subs.contains(s)) subs.add(s); } catch (Throwable ignored) {}
			for (HeroSubClass sub : subs) {
				ArrayList<String> vars;
				try {
					Hero h = AgentDFightReport.makeHero(cls, depth, lvl, false);
					AgentDFightReport.chooseSub(h, sub);
					if (max) AgentDFightReport.maxTalents(h, 3);
					vars = variants(h);
				} catch (Throwable e) { out.println(cls + "\t" + sub + "\t-\tERROR " + e); continue; }
				for (String var : vars) {
					NOTE.clear();
					StringBuilder sb = new StringBuilder(cls.name() + "\t" + sub.name() + "\t" + var);
					try {
						double d = fight(cls, sub, depth, lvl, max, turns, var);
						sb.append(String.format("\t%.1f\t%d\t%d\t%d\t%d\t%d", d, USES, MELEE, ACTS, CONVERTED, allies()));
					} catch (Throwable e) {
						sb.append("\tERROR\t").append(e);
						StackTraceElement[] st = e.getStackTrace();
						for (int i = 0; i < Math.min(3, st.length); i++) sb.append(" at ").append(st[i]);
					}
					String n = String.join("; ", NOTE);
					sb.append('\t').append(n.length() > 200 ? n.substring(0, 200) : n);
					out.println(sb); out.flush();
				}
			}
		}
		out.close();
	}

	/** runs everything but the hero and monsters for this many turns (buffs like Healing) */
	static void tick(Hero h, float turns) throws Throwable {
		float end = AgentDFightReport.NOW.getFloat(null) + turns;
		for (int i = 0; i < 2000; i++) {
			Actor next = null;
			for (Actor x : Actor.all()) if (next == null || AgentDFightReport.TIME.getFloat(x) < AgentDFightReport.TIME.getFloat(next)) next = x;
			if (next == null) break;
			float t = AgentDFightReport.TIME.getFloat(next);
			if (t >= end) break;
			AgentDFightReport.NOW.setFloat(null, t);
			if (next == h || next instanceof Mob) { AgentDFightReport.TIME.setFloat(next, t + 1); continue; }
			try { AgentDFightReport.ACT.invoke(next); } catch (Throwable e) { AgentDFightReport.TIME.setFloat(next, t + 1); }
			if (AgentDFightReport.TIME.getFloat(next) <= t && Actor.all().contains(next)) AgentDFightReport.TIME.setFloat(next, t + 1);
		}
	}

	static Hero fresh(HeroClass cls, HeroSubClass sub, int depth, int lvl, Talent t, int pts) throws Throwable {
		Hero h = AgentDFightReport.makeHero(cls, depth, lvl, false);
		AgentDFightReport.chooseSub(h, sub);
		if (t != null && pts > 0) h.talents.get(0).put(t, pts);
		h.HP = h.HT;
		AgentDFightReport.startWorld(h);
		AgentDFightReport.resetTime();
		return h;
	}

	static void talents(String[] a) throws Throwable {
		PrintWriter out = new PrintWriter(a[1], "UTF-8");
		AgentDFightReport.setup(12);
		//Invincible Meal: invulnerable turns per meal, and how many meals give it
		for (int p = 0; p <= 3; p++) {
			try {
				Hero h = fresh(HeroClass.WARRIOR, HeroSubClass.NONE, 12, 12, Talent.INVINCIBLE_MEAL, p);
				float first = 0; int given = 0;
				for (int i = 0; i < 105; i++) {
					com.shatteredpixel.shatteredpixeldungeon.items.food.Food f = new com.shatteredpixel.shatteredpixeldungeon.items.food.Food();
					f.collect(h.belongings.backpack);
					f.execute(h, "EAT");
					Buff inv = h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class);
					if (inv != null) { if (i == 0) first = inv.cooldown(); given++; inv.detach(); }
				}
				out.println("invincible meal\tpoints " + p + "\tturns per meal " + first + "\tmeals that gave it " + given + " of 105");
			} catch (Throwable e) { out.println("invincible meal\tERROR " + e); }
		}
		out.flush();
		//Hero Name: healing on a level up from 10% health
		for (int p = 0; p <= 3; p++) {
			try {
				Hero h = fresh(HeroClass.WARRIOR, HeroSubClass.NONE, 12, 12, Talent.HERO_NAME, p);
				h.HP = h.HT / 10; int hp0 = h.HP, l0 = h.lvl;
				h.earnExp(h.maxExp() - h.exp, Hero.class);
				tick(h, 5);
				out.println("hero name\tpoints " + p + "\tlevel " + l0 + " to " + h.lvl + "\thealed " + (h.HP - hp0) + " of " + h.HT);
			} catch (Throwable e) { out.println("hero name\tERROR " + e); }
		}
		out.flush();
		//Sea of People: speed with 0, 1, 3, 5 enemies in view
		for (int p = 0; p <= 2; p++) {
			for (int n : new int[]{0, 1, 3, 5}) {
				try {
					Hero h = fresh(HeroClass.ROGUE, HeroSubClass.NONE, 12, 12, Talent.SEAOFPEOPLE, p);
					int w = AgentDFightReport.LEVEL.width();
					int[] cells = {AgentDFightReport.HPOS + 1, AgentDFightReport.HPOS + 2, AgentDFightReport.HPOS - 1, AgentDFightReport.HPOS + w, AgentDFightReport.HPOS - w};
					for (int i = 0; i < n; i++) AgentDFightReport.place(AgentDFightReport.target(12), cells[i], false);
					java.util.Arrays.fill(AgentDFightReport.LEVEL.heroFOV, true);
					out.println("sea of people\tpoints " + p + "\tenemies " + n + "\tspeed " + String.format("%.2f", h.speed()));
				} catch (Throwable e) { out.println("sea of people\tERROR " + e); }
			}
		}
		out.flush();
		//Kill Spree: healing and artifact recharge from one kill of a floor 19 Ghoul
		AgentDFightReport.setup(19);
		for (int p = 0; p <= 2; p++) {
			try {
				Hero h = fresh(HeroClass.ROGUE, HeroSubClass.NONE, 19, 20, Talent.KILL_SPREE, p);
				h.HP = h.HT / 4; int hp0 = h.HP;
				Mob m = AgentDFightReport.place(AgentDFightReport.target(19), AgentDFightReport.HPOS + 1, false);
				AgentCAnim.prep(m.sprite);
				int mht = m.HT;
				m.damage(m.HP + 50, h);
				if (m.isAlive()) m.die(h);
				Buff ar = h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge.class);
				String arS = ar == null ? "none" : String.format("%.0f", ar.cooldown());
				tick(h, 20);
				out.println("kill spree\tpoints " + p + "\tkilled HT " + mht + "\thealed " + (h.HP - hp0) + " of " + h.HT + " over 20 turns\tartifact recharge " + arS);
			} catch (Throwable e) { out.println("kill spree\tERROR " + e); }
		}
		out.flush();
		//Pact of Knot: a summon dies in place of the hero
		try {
			Hero h = fresh(HeroClass.HERETIC, HeroSubClass.NONE, 19, 20, Talent.PACT_OF_KNOT, 3);
			Mob s1 = AgentDFightReport.place(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HereticSummon.BloodSummon(), AgentDFightReport.HPOS + 1, false);
			Mob s2 = AgentDFightReport.place(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HereticSummon.FireSummon(), AgentDFightReport.HPOS - 1, false);
			s1.alignment = s2.alignment = Char.Alignment.ALLY;
			boolean a1 = com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.preventsDeath(h);
			int hp1 = h.HP;
			boolean a2 = com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.preventsDeath(h);
			tick(h, 101);
			boolean a3 = com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.preventsDeath(h);
			out.println("pact of knot\tpoints 3\tfirst death prevented " + a1 + " (HP " + hp1 + ", summons alive " + (s1.isAlive() ? 1 : 0) + (s2.isAlive() ? "+1" : "") + ")\tat once again " + a2 + "\tafter 101 turns " + a3);
		} catch (Throwable e) { out.println("pact of knot\tERROR " + e); }
		out.flush();
		//Lullaby: share of spawned monsters asleep, Wraith Incubus
		for (int p = 0; p <= 3; p++) {
			try {
				Hero h = fresh(HeroClass.WRAITH, HeroSubClass.INCUBUS, 19, 20, Talent.LULLABY, p);
				int asleep = 0, spawned = 0;
				for (int i = 0; i < 200; i++) {
					java.util.HashSet<Mob> before = new java.util.HashSet<>(AgentDFightReport.LEVEL.mobs);
					AgentDFightReport.LEVEL.spawnMob(0);
					for (Mob m : AgentDFightReport.LEVEL.mobs.toArray(new Mob[0])) {
						if (before.contains(m)) continue;
						spawned++;
						if (m.state == m.SLEEPING) asleep++;
						AgentDFightReport.LEVEL.mobs.remove(m); Actor.remove(m);
					}
				}
				out.println("lullaby\tpoints " + p + "\tspawned " + spawned + "\tasleep " + asleep);
			} catch (Throwable e) { out.println("lullaby\tERROR " + e); }
		}
		out.flush();
		//Incubus against sleeping and awake targets, Warrior for comparison
		for (Object[] c : new Object[][]{{HeroClass.WRAITH, HeroSubClass.INCUBUS}, {HeroClass.WARRIOR, HeroSubClass.NONE}}) {
			try {
				double[] r = new double[2];
				for (int sl = 0; sl < 2; sl++) {
					Hero h = fresh((HeroClass) c[0], (HeroSubClass) c[1], 19, 20, null, 0);
					AgentDFightReport.maxTalents(h, 3);
					Mob m = AgentDFightReport.place(AgentDFightReport.target(19), AgentDFightReport.HPOS + 1, true);
					long tot = 0;
					for (int i = 0; i < 400; i++) {
						m.state = sl == 1 ? m.SLEEPING : m.HUNTING;
						AgentDFightReport.SEEN.setBoolean(m, sl == 0);
						int b = m.HP;
						h.attack(m);
						tot += b - m.HP;
						m.HP = m.HT;
					}
					r[sl] = tot / 400.0;
				}
				out.println("sleeper damage\t" + c[0] + " " + c[1] + String.format("\tawake %.1f a swing\tasleep %.1f a swing", r[0], r[1]));
			} catch (Throwable e) { out.println("sleeper damage\tERROR " + e); }
		}
		out.flush();
		//Bloodthirsty Berserk while raging: rage started from the action button with full power, hero held at half health
		AgentDFightReport.setup(12);
		for (int p = 0; p <= 3; p += 3) {
			try {
				Hero h = fresh(HeroClass.WARRIOR, HeroSubClass.BERSERKER, 12, 12, Talent.BLOODTHIRSTY_BERSERK, p);
				Mob m = AgentDFightReport.place(AgentDFightReport.target(12), AgentDFightReport.HPOS + 1, true);
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk bz = Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk.class);
				java.lang.reflect.Field pw = bz.getClass().getDeclaredField("power"); pw.setAccessible(true); pw.setFloat(bz, 1f);
				bz.doAction();
				long healed = 0, dealt = 0; int swings = 0;
				for (int i = 0; i < 20 && bz.raging(); i++) {
					h.HP = h.HT / 2; int b = m.HP;
					h.attack(m);
					healed += h.HP - h.HT / 2; dealt += b - m.HP; swings++;
				}
				out.println("bloodthirsty berserk\tpoints " + p + "\traging " + swings + " swings\tdealt " + dealt + "\thealed " + healed);
			} catch (Throwable e) { out.println("bloodthirsty berserk\tERROR " + e); }
		}
		out.flush();
		//fights: Bloodthirsty Berserk on a Berserker, Abacus on a Warrior, Troll Skin (Troll against Warrior), natural fight
		AgentDFightReport.setup(12);
		Object[][] f = {{HeroClass.WARRIOR, HeroSubClass.BERSERKER, null, 0}, {HeroClass.WARRIOR, HeroSubClass.BERSERKER, Talent.BLOODTHIRSTY_BERSERK, 3},
				{HeroClass.WARRIOR, HeroSubClass.NONE, Talent.ABACUS, 3}, {HeroClass.WARRIOR, HeroSubClass.NONE, null, 0}, {HeroClass.TROLL, HeroSubClass.NONE, null, 0}};
		for (int depth : new int[]{12, 19}) {
			if (depth == 19) AgentDFightReport.setup(19);
			for (Object[] x : f) {
				AgentDFightReport.EXTRA = x[2] == null ? null : new Talent[]{(Talent) x[2]};
				AgentDFightReport.EXTRA_PTS = (Integer) x[3];
				try {
					double[] r = AgentDFightReport.oneFight((HeroClass) x[0], (HeroSubClass) x[1], depth, depth == 19 ? 20 : 12, false, false, 0f, true, 400);
					out.println("fight " + depth + "\t" + x[0] + " " + x[1] + " " + (x[2] == null ? "-" : x[2] + " " + x[3])
							+ String.format("\tdmg %.1f\ttaken %.2f\theal %.2f\tshield %.2f\tdeaths %d", r[0], r[1], r[2], r[3], AgentDFightReport.DEATHS));
				} catch (Throwable e) { out.println("fight\t" + x[0] + "\tERROR " + e); }
				out.flush();
			}
		}
		AgentDFightReport.EXTRA = null;
		out.close();
	}
}
