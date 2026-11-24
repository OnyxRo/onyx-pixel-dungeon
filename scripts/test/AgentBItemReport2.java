import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.watabou.utils.Reflection;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.LinkedHashSet;

/**
 * Item numbers (2026-11-23). Every item in the journal catalog, made fresh at +0, with what the game's own code
 * says about it. Used by scripts/item-report.py to find items far out of line with Shattered's own.
 *
 *   java ItemReport <out.tsv>
 *
 * Columns: class catalog kind name value shopPrice tier min max acc delay reach str quantity drMin drMax
 * zapMin zapMax zap3Min zap3Max charges upgradable. Numbers the item does not have are -1. Shop price is
 * what a shop asks on floor 6 (the second shop).
 */
public class AgentBItemReport2 {
	static Object call(Object o, String name, Object... args) {
		for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
			for (Method m : c.getDeclaredMethods()) {
				if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
				Class<?>[] p = m.getParameterTypes();
				boolean ok = true;
				for (int i = 0; i < p.length; i++) {
					if (args[i] instanceof Integer && p[i] != int.class) ok = false;
					if (args[i] == null && p[i].isPrimitive()) ok = false;
				}
				if (!ok) continue;
				try { m.setAccessible(true); return m.invoke(o, args); } catch (Throwable t) { return null; }
			}
		}
		return null;
	}
	static String num(Object v) {
		if (v == null) return "-1";
		if (v instanceof Float || v instanceof Double) return String.format("%.3f", ((Number) v).doubleValue());
		return String.valueOf(v);
	}
	static String kind(Item i) {
		String[] k = {"weapon.melee.MeleeWeapon", "weapon.missiles.darts.Dart", "weapon.missiles.MissileWeapon", "weapon.SpiritBow", "weapon.Weapon", "armor.Armor", "wands.DamageWand", "wands.Wand",
				"rings.Ring", "artifacts.Artifact", "potions.exotic.ExoticPotion", "potions.Potion", "scrolls.exotic.ExoticScroll", "scrolls.Scroll", "food.Food", "bombs.Bomb", "stones.Runestone",
				"trinkets.Trinket", "spells.Spell", "potions.brews.Brew", "potions.elixirs.Elixir", "bags.Bag"};
		for (String s : k) {
			try { if (Class.forName("com.shatteredpixel.shatteredpixeldungeon.items." + s).isInstance(i)) return s.substring(s.lastIndexOf('.') + 1); } catch (Throwable ignored) {}
		}
		if (i instanceof com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed) return "Seed";
		return "Other";
	}

	static PrintWriter FAILS;
	public static void main(String[] args) throws Exception {
		FAILS = new PrintWriter(args[1], "UTF-8");
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 777L;
		Dungeon.init();
		Dungeon.depth = 6;
		int n = 0, broken = 0;
		LinkedHashSet<Class<?>> seen = new LinkedHashSet<>();
		try (PrintWriter w = new PrintWriter(args[0], "UTF-8")) {
			for (Catalog cat : Catalog.values()) {
				for (Class<?> cls : cat.items()) {
					if (!seen.add(cls)) continue;
					Item i;
					String why = null;
					try { java.lang.reflect.Constructor<?> k = cls.getDeclaredConstructor(); k.setAccessible(true); i = (Item) k.newInstance(); }
					catch (Throwable t) { i = null; Throwable r = t; while (r.getCause() != null) r = r.getCause(); StringBuilder sb = new StringBuilder(r.toString().replace('\t',' ').replace('\n',' ')); StackTraceElement[] st = r.getStackTrace(); for (int q = 0; q < Math.min(5, st.length); q++) sb.append(" at ").append(st[q]); why = sb.toString(); }
					if (i == null) { broken++; FAILS.println(cat.name() + "\t" + cls.getName() + "\t" + why); FAILS.flush(); continue; }
					String name;
					try { name = i.trueName(); } catch (Throwable t) { name = cls.getSimpleName(); }
					int price = -1;
					try { price = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper.sellPrice(i); } catch (Throwable ignored) {}
					Object acc = null, dly = null, rch = null;
					if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) {
						com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon wp = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) i;
						acc = wp.ACC; dly = wp.DLY; rch = wp.RCH;
					}
					Object tier = null;
					try { java.lang.reflect.Field f = null; for (Class<?> c = cls; c != null && f == null; c = c.getSuperclass()) { try { f = c.getDeclaredField("tier"); } catch (NoSuchFieldException e) {} }
						if (f != null) { f.setAccessible(true); tier = f.get(i); } } catch (Throwable ignored) {}
					boolean wand = i instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.DamageWand;
					w.println(String.join("\t", cls.getName(), cat.name(), kind(i), name.replace("\t", " "), num(call(i, "value")), num(price), num(tier),
							num(wand ? null : call(i, "min", 0)), num(wand ? null : call(i, "max", 0)), num(acc), num(dly), num(rch), num(call(i, "STRReq", 0)), num(i.quantity()),
							num(call(i, "DRMin", 0)), num(call(i, "DRMax", 0)),
							num(wand ? call(i, "min", 0) : null), num(wand ? call(i, "max", 0) : null), num(wand ? call(i, "min", 3) : null), num(wand ? call(i, "max", 3) : null),
							num(call(i, "initialCharges")), String.valueOf(i.isUpgradable())));
					n++;
				}
			}
		}
		System.out.println("SUMMARY items " + n + ", could not be made " + broken);
		System.exit(0);
	}
}
