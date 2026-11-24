import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Group;
import com.watabou.noosa.MovieClip;
import com.watabou.utils.RectF;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Agent C, 2026-11-24. Makes animated boss attacks finish headlessly. The stub sprites GameFightReport builds skip
 * their constructors, so attack, zap and other animations are null and never end, and a boss whose attack waits for
 * the animation (Tengu versions, DM-720, Yog-Zot) never lands a hit. prep() gives every null Animation field a one
 * frame animation and a zero size texture, flush() then ends any one shot animation that was started (which runs
 * the sprite's onComplete and its callbacks, as the game would a moment later) and updates each sprite's group with
 * a long frame time, so missiles, beams and tweeners reach their target and fire their callbacks too.
 */
public class AgentCAnim {
	static final Set<Object> PREPPED = Collections.newSetFromMap(new IdentityHashMap<>());
	static Field CUR, FIN;
	static int FIRED;
	static sun.misc.Unsafe U;
	static sun.misc.Unsafe unsafe() throws Exception { if (U == null) { Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true); U = (sun.misc.Unsafe) f.get(null); } return U; }

	static void prep(CharSprite s) {
		if (s == null || !PREPPED.add(s)) return;
		try {
			if (s.texture == null) s.texture = (com.watabou.gltextures.SmartTexture) unsafe().allocateInstance(com.watabou.gltextures.SmartTexture.class);
			for (Class<?> k = s.getClass(); k != null && k != MovieClip.class; k = k.getSuperclass()) {
				for (Field f : k.getDeclaredFields()) {
					if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != MovieClip.Animation.class) continue;
					f.setAccessible(true);
					if (f.get(s) == null) {
						boolean loop = f.getName().equals("idle") || f.getName().equals("run");
						f.set(s, new MovieClip.Animation(10, loop).frames(new RectF(0, 0, 1, 1)));
					}
				}
			}
		} catch (Throwable t) { System.out.println("AGENTC prep " + s.getClass().getSimpleName() + " " + t); }
	}

	static void prepAll(Level level) {
		for (Mob m : level.mobs.toArray(new Mob[0])) if (m.sprite != null) prep(m.sprite);
	}

	/** ends started one shot animations and flies pending missiles, a few rounds since callbacks start new ones */
	static void flush(Level level, CharSprite heroSprite) {
		try {
			if (CUR == null) {
				CUR = MovieClip.class.getDeclaredField("curAnim"); CUR.setAccessible(true);
				FIN = MovieClip.class.getDeclaredField("finished"); FIN.setAccessible(true);
			}
			for (int round = 0; round < 4; round++) {
				boolean any = false;
				Set<Group> groups = Collections.newSetFromMap(new IdentityHashMap<>());
				ArrayList<CharSprite> sprites = new ArrayList<>();
				for (Mob m : level.mobs.toArray(new Mob[0])) if (m.sprite != null) sprites.add(m.sprite);
				if (heroSprite != null) sprites.add(heroSprite);
				for (CharSprite s : sprites) {
					prep(s);
					MovieClip.Animation a = (MovieClip.Animation) CUR.get(s);
					if (a != null && !a.looped && !FIN.getBoolean(s) && a != s.die) {
						FIN.setBoolean(s, true);
						any = true; FIRED++;
						try { s.onComplete(a); } catch (Throwable t) { System.out.println("AGENTC complete " + s.getClass().getSimpleName() + " " + t); }
					}
					if (s.parent != null) groups.add(s.parent);
				}
				float was = com.watabou.noosa.Game.elapsed;
				com.watabou.noosa.Game.elapsed = 3f;
				for (Group g : groups) {
					int before = g.length;
					try { g.update(); } catch (Throwable t) { if (FIRED < 50) System.out.println("AGENTC update " + t); }
					if (g.length != before) any = true;
				}
				com.watabou.noosa.Game.elapsed = was;
				if (!any && round >= 1) break;
			}
		} catch (Throwable t) { System.out.println("AGENTC flush " + t); }
	}
}
