import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuDodge;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Plays the fight in the eye room (CthulhuDodge) without a screen. A player that sees everything that is on the screen and
 * plans a second ahead has to get through it, one who only notices light a quarter of a second after it shows should be hurt
 * but live now and then, and one who stands still or runs in a circle has to die. Hits are shares of full health.
 */
public class CthulhuDodgeTest {

	//a decision for every 8 pixels run. A faster hero who holds a key for a tenth of a second jumps past the gaps in the bars
	static final float DT = 1 / 60f, THINK = 8.2f / CthulhuDodge.SPEED;
	static final int GRID = 4, SIDE = 45, STEPS = Math.round( 1.1f / THINK );
	static final float[][] DIRS = { { 0, 0 }, { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 }, { .7071f, .7071f }, { -.7071f, .7071f }, { .7071f, -.7071f }, { -.7071f, -.7071f } };

	static int cell( float x, float y ){
		return (Math.round( y / GRID ) + SIDE / 2) * SIDE + Math.round( x / GRID ) + SIDE / 2;
	}

	//the first step of a way through the next second that is hit least, then the one that ends nearest the middle
	static float[] plan( CthulhuDodge g, float blind ){
		ArrayList<CthulhuDodge.Beam> see = new ArrayList<>();
		for (CthulhuDodge.Beam b : g.beams) if (b.age >= blind) see.add( b );
		float[][] pos = new float[SIDE * SIDE][];
		int s = cell( g.x, g.y );
		//x, y, hits, first step
		pos[s] = new float[]{ g.x, g.y, 0, -1 };
		for (int k = 1; k <= STEPS; k++){
			float[][] next = new float[SIDE * SIDE][];
			for (float[] p : pos){
				if (p == null) continue;
				for (int d = 0; d < DIRS.length; d++){
					float x = p[0], y = p[1], hit = p[2];
					for (int half = 1; half <= 2; half++){
						float nx = x + DIRS[d][0] * CthulhuDodge.SPEED * THINK / 2, ny = y + DIRS[d][1] * CthulhuDodge.SPEED * THINK / 2;
						if (CthulhuDodge.open( nx, ny )){ x = nx; y = ny; }
						float t = (k - 1) * THINK + half * THINK / 2;
						for (CthulhuDodge.Beam b : see){
							//a little room to spare
							if (b.age + t > b.warn - 0.07f && b.age + t < b.warn + b.burn + 0.03f && b.off( x, y, b.age + t ) < b.half + CthulhuDodge.BODY + 1.5f) hit++;
						}
					}
					int c = cell( x, y );
					if (next[c] == null || next[c][2] > hit) next[c] = new float[]{ x, y, hit, k == 1 ? d : p[3] };
				}
			}
			pos = next;
		}
		float[] best = null;
		float score = 1e9f;
		for (float[] p : pos){
			if (p == null) continue;
			float v = p[2] * 1000 + (float) Math.hypot( p[0], p[1] - 14 );
			if (v < score){ score = v; best = p; }
		}
		return best == null || best[3] < 0 ? DIRS[0] : DIRS[(int) best[3]];
	}

	//what: 0 plans and sees everything, 1 plans but sees late, 2 stands still, 3 runs in a circle
	static float[] play( long seed, int what ){
		CthulhuDodge g = new CthulhuDodge( seed, 0 );
		float t = 0, lost = 0, think = 0, last = 1;
		float[] d = DIRS[0], byWave = new float[CthulhuDodge.WAVES + 1];
		while (!g.won()){
			if (what < 2 && (think -= DT) <= 0){
				d = plan( g, what == 0 ? 0 : 0.25f );
				think = THINK;
			} else if (what == 3) d = new float[]{ (float) Math.cos( t * 2 ), (float) Math.sin( t * 2 ) };
			float h = g.update( DT, d[0], d[1] );
			lost += h;
			if (h > 0 && Boolean.getBoolean( "dodge.log" )){
				System.out.printf( "HIT %d at %.2f wave %d hero %.0f %.0f", what, t, g.wave, g.x, g.y );
				for (CthulhuDodge.Beam b : g.beams) System.out.printf( " | %.0f,%.0f a%.2f w%.0f age %.2f/%.2f off %.1f", b.x, b.y, b.angle( b.age ), b.half, b.age, b.warn, b.off( g.x, g.y, b.age ) );
				System.out.println();
			}
			byWave[g.wave] += h;
			if (!CthulhuDodge.open( g.x, g.y )) throw new RuntimeException( "outside the room at " + g.x + " " + g.y );
			if (g.left() > last + 0.001f) throw new RuntimeException( "the bar went up, " + last + " to " + g.left() + " in wave " + g.wave );
			last = g.left();
			if ((t += DT) > 150) throw new RuntimeException( "it never ends, wave " + g.wave );
		}
		if (last > 0.02f) throw new RuntimeException( "over with " + last + " left on the bar" );
		float[] r = new float[byWave.length + 2];
		r[0] = lost;
		r[1] = t;
		System.arraycopy( byWave, 0, r, 2, byWave.length );
		return r;
	}

	public static void main( String[] args ){
		int seeds = args.length > 0 ? Integer.parseInt( args[0] ) : 12, bad = 0;
		String[] who = { "sees all", "sees late", "stands", "circles" };
		for (int w = 0; w < who.length; w++){
			final int what = w;
			float[][] all = java.util.stream.IntStream.range( 0, seeds ).parallel().mapToObj( i -> play( 100 + i, what ) ).toArray( float[][]::new );
			float sum = 0, most = 0, secs = 0;
			int lived = 0;
			float[] waves = new float[all[0].length - 2];
			for (float[] r : all){
				sum += r[0];
				most = Math.max( most, r[0] );
				secs += r[1];
				if (r[0] < 1) lived++;
				for (int i = 0; i < waves.length; i++) waves[i] += Math.round( r[i + 2] / seeds * 1000 ) / 1000f;
			}
			System.out.printf( "%-10s lost %.2f of their health, most %.2f, lived %d of %d, %.0f s, by wave %s%n", who[w], sum / seeds, most, lived, seeds, secs / seeds, Arrays.toString( waves ) );
			if (w == 0 && most > 0.35f){ bad++; System.out.println( "FAIL: it can't be dodged" ); }
			if (w == 1 && lived == 0){ bad++; System.out.println( "FAIL: nobody could live through it" ); }
			if (w >= 2 && lived > 0){ bad++; System.out.println( "FAIL: they lived without dodging" ); }
		}
		System.out.println( "SUMMARY cthulhu dodge failures: " + bad );
		System.exit( bad == 0 ? 0 : 1 );
	}
}
