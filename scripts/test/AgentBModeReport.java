import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Playstyles;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Agent B balance check (2026-11-23). Builds whole runs with each dungeon layout mode (none, Half PD, Shorter PD,
 * Even Shorter PD), following GameModes.nextDepth, and counts per run the floors, the upgrade scrolls, magic upgrade
 * scrolls, strength potions, healing potions, styli and food lying on the floors, and the experience the floors' monsters give.
 *
 *   java AgentBModeReport seeds
 */
public class AgentBModeReport {
	static final String[] KEYS = {"ScrollOfUpgrade", "ScrollOfMagicUpgrade", "PotionOfStrength", "PotionOfHealing", "Stylus", "Food", "MysteryMeat", "Pasty", "ScrollOfEnchantment"};

	public static void main(String[] args) throws Exception {
		int seeds = Integer.parseInt(args[0]);
		TestBoot.boot();
		String[][] layouts = {{}, {GameModes.HALF}, {GameModes.SHORTER}, {GameModes.EVEN_SHORTER}};
		for (String[] modes : layouts) {
			Map<String, Double> sum = new LinkedHashMap<>();
			sum.put("floors", 0d); sum.put("exp", 0d); sum.put("failed", 0d);
			for (String k : KEYS) sum.put(k, 0d);
			for (int s = 0; s < seeds; s++) {
				GameModes.active.clear();
				for (String m : modes) GameModes.set(m, 1);
				Playstyles.refresh();
				GamesInProgress.selectedClass = HeroClass.WARRIOR;
				Dungeon.seed = 7000003L * (s + 1);
				com.shatteredpixel.shatteredpixeldungeon.SPDSettings.challenges(0);
				Dungeon.init();
				for (int d = 1; d <= 26; d = GameModes.nextDepth(d)) {
					Dungeon.depth = d;
					Dungeon.branch = 0;
					Level l;
					try { l = Dungeon.newLevel(); } catch (Throwable t) { sum.merge("failed", 1d, Double::sum); continue; }
					sum.merge("floors", 1d, Double::sum);
					for (Mob m : l.mobs) sum.merge("exp", (double) m.EXP, Double::sum);
					for (Heap h : l.heaps.valueList()) for (Item i : h.items) {
						String n = i.getClass().getSimpleName();
						if (sum.containsKey(n) && !n.equals("floors")) sum.merge(n, (double) i.quantity(), Double::sum);
					}
				}
			}
			StringBuilder sb = new StringBuilder("MODE " + (modes.length == 0 ? "normal" : modes[0]));
			for (Map.Entry<String, Double> e : sum.entrySet()) sb.append(String.format(" %s=%.2f", e.getKey(), e.getValue() / seeds));
			System.out.println(sb);
		}
		System.exit(0);
	}
}
