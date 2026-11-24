import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import java.io.PrintWriter;
import java.util.LinkedHashMap;

/**
 * Agent B balance check (2026-11-23). Starts a run as every hero class and writes its starting numbers:
 * health, strength, accuracy, evasion, weapon and its damage, armor, the average hit and the chance to hit a rat,
 * turns to kill a rat (8 health), talent counts per tier, and every item in the starting kit.
 *
 *   java AgentBHeroReport out.tsv
 */
public class AgentBHeroReport {
	public static void main(String[] args) throws Exception {
		TestBoot.boot();
		PrintWriter out = new PrintWriter(args[0], "UTF-8");
		out.println("class\tHT\tSTR\tatk\tdef\tweapon\twmin\twmax\tarmor\tadr\tavgHit\thitRat\tturnsRat\tdelay\ttalents\tkit");
		for (HeroClass cls : HeroClass.values()) {
			StringBuilder sb = new StringBuilder(cls.name());
			try {
				GamesInProgress.selectedClass = cls;
				Dungeon.seed = 424242L;
				Dungeon.init();
				Hero h = Dungeon.hero;
				Rat rat = new Rat();
				KindOfWeapon w = h.belongings.weapon();
				Armor a = h.belongings.armor();
				long sum = 0; int n = 4000;
				for (int i = 0; i < n; i++) sum += h.damageRoll();
				double avg = sum / (double) n;
				int hits = 0;
				for (int i = 0; i < n; i++) if (Char.hit(h, rat, false)) hits++;
				double hitc = hits / (double) n;
				// turns to kill a rat, with its armor
				long turns = 0; int trials = 400;
				for (int t = 0; t < trials; t++) {
					int hp = 8; int k = 0;
					while (hp > 0 && k < 200) { k++; if (Char.hit(h, rat, false)) hp -= Math.max(0, h.damageRoll() - rat.drRoll()); }
					turns += k;
				}
				StringBuilder tal = new StringBuilder();
				for (LinkedHashMap<Talent, Integer> tier : h.talents) tal.append(tier.size()).append('/');
				StringBuilder kit = new StringBuilder();
				for (Item it : h.belongings) {
					if (it == w || it == a) continue;
					kit.append(it.getClass().getSimpleName());
					if (it.quantity() > 1) kit.append('x').append(it.quantity());
					if (it.level() != 0) kit.append('+').append(it.level());
					kit.append(' ');
				}
				sb.append('\t').append(h.HT).append('\t').append(h.STR).append('\t').append(h.attackSkill(rat)).append('\t').append(h.defenseSkill(rat))
					.append('\t').append(w == null ? "-" : w.getClass().getSimpleName() + (w.level() != 0 ? "+" + w.level() : ""))
					.append('\t').append(w == null ? 0 : w.min()).append('\t').append(w == null ? 0 : w.max())
					.append('\t').append(a == null ? "-" : a.getClass().getSimpleName() + (a.level() != 0 ? "+" + a.level() : ""))
					.append('\t').append(a == null ? 0 : a.DRMax())
					.append('\t').append(String.format("%.2f", avg)).append('\t').append(String.format("%.2f", hitc))
					.append('\t').append(String.format("%.2f", turns / (double) trials)).append('\t').append(String.format("%.2f", h.attackDelay()))
					.append('\t').append(tal).append('\t').append(kit.toString().trim());
			} catch (Throwable e) {
				sb.append("\tERROR\t").append(e);
				StackTraceElement[] st = e.getStackTrace();
				for (int i = 0; i < Math.min(3, st.length); i++) sb.append(" at ").append(st[i]);
			}
			out.println(sb);
			out.flush();
		}
		out.close();
		System.out.println("done");
		System.exit(0);
	}
}
