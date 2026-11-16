import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ThiefPD;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

//thief, checks Thief PD's Thieves Only game mode headlessly. Registration and text, every floor's
//rotation is eight thieves of the right strength with the mode on, untouched with it off, and every
//thief can be made, named and given a sprite.
public class ThiefModeTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "gamemodes." );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4242L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );

		check( GameModes.get( ThiefPD.THIEVES ) != null, "Thieves Only is not registered" );
		check( hasText( Messages.get( GameModes.class, ThiefPD.THIEVES ) ) && hasText( Messages.get( GameModes.class, ThiefPD.THIEVES + "_desc" ) ), "Thieves Only has no text" );

		try {
			GameModes.active.remove( ThiefPD.THIEVES );
			ArrayList<Class<? extends Mob>> off = WorldShuffle.mobRotation( Dungeon.level, 6 );
			boolean allThieves = true;
			for (Class<? extends Mob> c : off) if (!Thief.class.isAssignableFrom( c )) allThieves = false;
			check( !allThieves, "floor 6 was all thieves with the mode off" );

			GameModes.active.put( ThiefPD.THIEVES, 1 );
			int made = 0;
			for (int depth = 1; depth <= 26; depth++) {
				ArrayList<Class<? extends Mob>> rot = WorldShuffle.mobRotation( Dungeon.level, depth );
				check( rot.size() >= 8, "floor " + depth + " rotation has " + rot.size() + " monsters" );
				String tier = "_" + Math.min( 5, (depth - 1) / 5 + 1 );
				for (Class<? extends Mob> c : rot) {
					check( Thief.class.isAssignableFrom( c ), "floor " + depth + " spawns " + c.getSimpleName() + ", not a thief" );
					boolean rare = (depth % 5 == 4) && c.getSimpleName().equals( "Thief_" + ((depth + 1) / 5 + 1) );
					check( c.getSimpleName().endsWith( tier ) || rare, "floor " + depth + " spawns " + c.getSimpleName() + ", wrong strength" );
					Mob m = Reflection.newInstance( c );
					check( m != null && hasText( m.name() ) && !m.name().contains( "_" ), c.getSimpleName() + " has no name" );
					check( m != null && m.spriteClass != null && Reflection.newInstance( m.spriteClass ) != null, c.getSimpleName() + " has no sprite" );
					made++;
				}
			}
			System.out.println( "thieves made " + made );
		} catch (Throwable t) { failures++; System.out.println( "FAIL: Thieves Only crashed: " + t ); t.printStackTrace( System.out ); }
		GameModes.active.remove( ThiefPD.THIEVES );

		System.out.println( "SUMMARY thief failures: " + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
