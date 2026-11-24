import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.LinkedHashSet;

/**
 * Agent B balance check (2026-11-23). Same setup as ItemReport, but for every catalog item that cannot be made
 * it writes the catalog, the class, why (abstract, not public, no plain constructor, or the exception and where it was thrown).
 *
 *   java AgentBItemFails out.tsv
 */
public class AgentBItemFails {
	public static void main(String[] args) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 777L;
		Dungeon.init();
		Dungeon.depth = 6;
		int broken = 0;
		LinkedHashSet<Class<?>> seen = new LinkedHashSet<>();
		try (PrintWriter w = new PrintWriter(args[0], "UTF-8")) {
			for (Catalog cat : Catalog.values()) {
				for (Class<?> cls : cat.items()) {
					if (!seen.add(cls)) continue;
					String why = null;
					try {
						if (Modifier.isAbstract(cls.getModifiers())) why = "abstract";
						else if (cls.isMemberClass() && !Modifier.isStatic(cls.getModifiers())) why = "inner class, not static";
						else {
							Constructor<?> k = cls.getDeclaredConstructor();
							if (!Modifier.isPublic(k.getModifiers()) || !Modifier.isPublic(cls.getModifiers())) why = "not public";
							k.setAccessible(true);
							Object o = k.newInstance();
							if (why == null && o == null) why = "null";
						}
					} catch (NoSuchMethodException e) {
						why = "no plain constructor";
					} catch (Throwable t) {
						Throwable r = t;
						while (r.getCause() != null) r = r.getCause();
						StringBuilder sb = new StringBuilder(r.toString().replace('\t', ' ').replace('\n', ' '));
						StackTraceElement[] st = r.getStackTrace();
						for (int i = 0; i < Math.min(4, st.length); i++) sb.append(" at ").append(st[i]);
						why = sb.toString();
					}
					if (why != null) {
						broken++;
						w.println(cat.name() + "\t" + cls.getName() + "\t" + why);
					}
				}
			}
		}
		System.out.println("SUMMARY " + broken + " could not be made");
		System.exit(0);
	}
}
