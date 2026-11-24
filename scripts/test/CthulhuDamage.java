import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SeptiumPillar;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import java.util.*;

/**
 * Cthulhu's damage by phase (agent A, 2026-11-23). Follows CthulhuFightTest's script (walk in, 30 turns of phase 1,
 * the pillars broken, 40 turns of phase 2, a hit to half health, 80 turns of phase 3 with the horde cut back to 6),
 * but the hero has his normal health for floor 25, is healed before every act, and every point he loses is counted
 * by phase and by source. One turn is every actor acting once, speed is not counted.
 *
 *   java CthulhuDamage [seeds 3]
 */
public class CthulhuDamage {
	static Map<String, Integer> src = new TreeMap<>();
	static int total, max, kills, errs;

	static void act( Actor c ) throws Throwable {
		java.lang.reflect.Method m = Actor.class.getDeclaredMethod( "act" );
		m.setAccessible( true );
		try { m.invoke( c ); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
	}

	static void counted( Actor c, Hero hero ) {
		hero.HP = hero.HT;
		int before = hero.HP, kb = kills;
		try { act( c ); } catch (Throwable t) { if (errs++ < 5) System.out.println("ERR " + c.getClass().getSimpleName() + " " + t + " at " + (t.getStackTrace().length > 0 ? t.getStackTrace()[0] : null)); if (c instanceof Mob && !(c instanceof Cthulhu)) { ((Mob) c).destroy(); Dungeon.level.mobs.remove( c ); } }
		int lost = kills > kb ? before : before - hero.HP;
		if (lost > 0) { total += lost; max = Math.max( max, lost ); src.merge( c instanceof Cthulhu ? "Cthulhu" : "horde", lost, Integer::sum ); }
	}

	static void turn( Level l, Cthulhu b, Hero hero ) {
		counted( b, hero );
		for (Mob m : new ArrayList<>( l.mobs )){
			if (m == b || !m.isAlive() || !l.mobs.contains( m )) continue;
			if (m.fieldOfView == null || m.fieldOfView.length != l.length()) m.fieldOfView = new boolean[l.length()];
			if (m.sprite == null || m.sprite.parent == null){ m.sprite = GameFightReport.sprite( m ); m.sprite.ch = m; new com.watabou.noosa.Group().add( m.sprite ); }
			m.sprite.visible = false;
			counted( m, hero );
		}
		for (Buff bf : hero.buffs().toArray( new Buff[0] )) counted( bf, hero );
	}

	static void kill( Mob m, Hero hero ){
		try { m.die( hero ); } catch (Throwable t){
			m.destroy();
			Dungeon.level.mobs.remove( m );
			if (m instanceof SeptiumPillar && Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).checkPillars();
		}
	}

	static String where( Level l, Cthulhu b, Hero hero ) {
		StringBuilder sb = new StringBuilder( "WHERE hero " + hero.pos + " boss " + b.pos + " d " + l.distance( b.pos, hero.pos ) + " mobs" );
		for (Mob m : l.mobs) sb.append( ' ' ).append( m.getClass().getSimpleName() ).append( ':' ).append( l.distance( m.pos, hero.pos ) ).append( ':' ).append( m.state == null ? "-" : m.state.getClass().getSimpleName().substring( 0, 2 ) );
		return sb.toString();
	}

	static String phase( String name, int turns ) {
		String s = String.format( "%s\t%d\t%d\t%.1f\t%d\t%s", name, turns, total, total / (double) turns, max, src );
		total = 0; max = 0; src.clear();
		return s;
	}

	public static void main( String[] args ) throws Exception {
		int seeds = args.length > 0 ? Integer.parseInt( args[0] ) : 3;
		TestBoot.boot();
		TestBoot.stubWindow();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene scene = TestBoot.blank(com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class);
		for (java.lang.reflect.Field g : com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.class.getDeclaredFields()) {
			if (g.getType() == com.watabou.noosa.Group.class && !java.lang.reflect.Modifier.isStatic(g.getModifiers())) { g.setAccessible(true); g.set(scene, new com.watabou.noosa.Group()); }
		}
		FightReport.quietLayers(scene);
		GameFightReport.STUB = scene;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 1234567L;
		Dungeon.sandbox = false;
		Dungeon.init();
		for (int seed = 0; seed < seeds; seed++){
			com.watabou.utils.Random.pushGenerator( 777 + seed );
			try { run( seed ); } catch (Throwable t){ System.out.println( "CRASH seed " + seed + " " + t ); t.printStackTrace( System.out ); }
			com.watabou.utils.Random.popGenerator();
		}
		System.exit( 0 );
	}

	static void run( int seed ) throws Throwable {
		Dungeon.depth = 25;
		Dungeon.branch = 0;
		FinalLevel l = new FinalLevel();
		l.create();
		Dungeon.level = l;
		Actor.clear();
		Hero hero = new Hero(){
			@Override
			public void die( Object cause ) { kills++; HP = HT; }
		};
		Dungeon.hero = hero;
		hero.live();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.scene = GameFightReport.STUB;
		hero.sprite = TestBoot.sprite();
		new com.watabou.noosa.Group().add( hero.sprite );
		hero.sprite.ch = hero;
		hero.lvl = 23;
		hero.attackSkill = 10 + hero.lvl - 1;
		hero.defenseSkill = 5 + hero.lvl - 1;
		hero.updateHT( true );
		hero.HP = hero.HT;
		hero.pos = 41 * 27 + 20;
		Actor.add( hero );
		for (Mob m : l.mobs) Actor.add( m );
		l.buildFlagMaps();
		Dungeon.level.updateFieldOfView( hero, hero.fieldOfView = new boolean[l.length()] );
		l.progress();
		Cthulhu b = null;
		for (Mob m : l.mobs) if (m instanceof Cthulhu) b = (Cthulhu) m;
		if (b == null){ System.out.println( "NOBOSS seed " + seed ); return; }
		b.sprite = TestBoot.sprite();
		new com.watabou.noosa.Group().add( b.sprite );
		b.sprite.ch = b;
		for (Mob m : l.mobs) if (!Actor.all().contains( m )) Actor.add( m );
		total = 0; max = 0; src.clear();

		for (int i = 0; i < 30; i++) turn( l, b, hero );
		System.out.println( where( l, b, hero ) );
		System.out.println( "CTHULHU\t" + seed + "\t" + phase( "phase1", 30 ) + "\thealth " + hero.HT );
		for (int round = 0; round < 10 && !b.awake(); round++){
			int lit = 0;
			for (Mob m : new ArrayList<>( l.mobs )) if (m instanceof SeptiumPillar && m.alignment == Char.Alignment.ENEMY){ lit++; kill( m, hero ); }
			if (lit == 0) turn( l, b, hero );
		}
		total = 0; max = 0; src.clear();
		for (int i = 0; i < 40; i++) turn( l, b, hero );
		System.out.println( where( l, b, hero ) );
		System.out.println( "CTHULHU\t" + seed + "\t" + phase( "phase2", 40 ) + "\tphase " + b.phase() );
		for (int i = 0; i < 20 && b.phase() == 2; i++) b.damage( b.HP - b.HT / 2 + 20, hero );
		for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );
		total = 0; max = 0; src.clear();
		for (int i = 0; i < 80; i++){
			turn( l, b, hero );
			int horde = 0;
			for (Mob m : l.mobs) if (m != b && m.alignment == Char.Alignment.ENEMY) horde++;
			if (horde > 6) for (Mob m : new ArrayList<>( l.mobs )) if (m != b && m.alignment == Char.Alignment.ENEMY) kill( m, hero );
		}
		System.out.println( "CTHULHU\t" + seed + "\t" + phase( "phase3", 80 ) + "\tphase " + b.phase() + " HT " + b.HT );
	}
}
