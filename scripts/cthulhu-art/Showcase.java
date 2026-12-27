import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArt;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint.Arm;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint.Arm.Act;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint.Buf;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** Draws every animation of the Cthulhu fight as a run of pictures, no game needed. showcase.py makes the page from them.
 *  Showcase <repo> <out folder>. His face, tentacles, light, beam and rings come from the game's own drawing code, the
 *  thrown loot and the changing ground are put together here from the game's art. */
public class Showcase {
	static final int X = 188, Y = 232, W = 280, H = 232, FPS = 20;
	static final int[][] T = CthulhuArt.TENTACLES;
	static BufferedImage idle1, idle3, eye, death, arms, pit, floor, hero, items, bar, wound;
	static BufferedImage[] worlds;
	static final double EX = CthulhuArt.EYE_X, EY = CthulhuArt.EYE_Y;
	static Font font;

	interface Paint { void at( Buf b, double t ); }
	interface Scene { void draw( Graphics2D g, double t ); }

	static BufferedImage read( File f ) throws Exception {
		BufferedImage i = ImageIO.read( f ), o = new BufferedImage( i.getWidth(), i.getHeight(), BufferedImage.TYPE_INT_ARGB );
		o.createGraphics().drawImage( i, 0, 0, null );
		return o;
	}

	static void layer( Graphics2D g, Paint p, double t ){
		Buf b = new Buf( W, H, X, Y );
		p.at( b, t );
		BufferedImage i = new BufferedImage( W, H, BufferedImage.TYPE_INT_ARGB );
		for (int k = 0; k < b.p.length; k++) i.setRGB( k % W, k / W, (b.p[k] << 24) | (b.p[k] >>> 8) );
		g.drawImage( i, 0, 0, null );
	}

	static void ground( Graphics2D g, BufferedImage f ){
		for (int y = -Y % 64; y < H; y += 64) for (int x = -X % 64; x < W; x += 64) g.drawImage( f, x, y, null );
		g.drawImage( pit, CthulhuArt.PIT_X - X, CthulhuArt.PIT_Y - Y, null );
	}

	static void frame( Graphics2D g, BufferedImage s, int n, double shake ){
		int cols = s.getWidth() / 181, sx = n % cols * 181, sy = n / cols * 163, dx = 238 - X + (shake > 0 ? ((int)(shake * 24) % 2 == 0 ? 1 : -1) : 0), dy = 245 - Y;
		g.drawImage( s, dx, dy, dx + 181, dy + 163, sx, sy, sx + 181, sy + 163, null );
	}

	static int idleRow( double t ){ return CthulhuArt.IDLE1[(int)(t * 12) % CthulhuArt.IDLE1.length]; }

	/** The arena, his resting tentacles and him. skip has a bit for each tentacle drawn some other way. */
	static void him( Graphics2D g, double t, boolean third, int skip, double shake ){
		ground( g, floor );
		body( g, t, third, skip, shake );
	}

	static void body( Graphics2D g, double t, boolean third, int skip, double shake ){
		int f = idleRow( t );
		rest( g, f >= 2 ? 1 : 0, skip );
		frame( g, third ? idle3 : idle1, f, shake );
	}

	static void rest( Graphics2D g, int row, int skip ){
		for (int k = 0; k < 8; k++) if ((skip >> k & 1) == 0){
			int x = T[k][0] - 20 - X, y = T[k][1] - 39 - Y;
			g.drawImage( arms, x, y, x + 40, y + 46, k * 40, row * 46, k * 40 + 40, row * 46 + 46, null );
		}
	}

	static void hero( Graphics2D g, double x, double y, float alpha ){
		g.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, alpha ) );
		int dx = (int) x - 6 - X, dy = (int) y - 11 - Y;
		g.drawImage( hero, dx, dy, dx + 12, dy + 15, 0, 0, 12, 15, null );
		g.setComposite( AlphaComposite.SrcOver );
	}

	static void mob( Graphics2D g, String name, int fw, int fh, double x, double y, float alpha ){
		try {
			BufferedImage m = MOBS.get( name );
			if (m == null) MOBS.put( name, m = read( new File( repo + "/core/src/main/assets/sprites/" + name + ".png" ) ) );
			g.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, Math.max( 0, Math.min( 1, alpha ) ) ) );
			int dx = (int) x - fw / 2 - X, dy = (int) y + 5 - fh - Y;
			g.drawImage( m, dx, dy, dx + fw, dy + fh, 0, 0, fw, fh, null );
			g.setComposite( AlphaComposite.SrcOver );
		} catch (Exception e){ throw new RuntimeException( e ); }
	}
	static final Map<String, BufferedImage> MOBS = new LinkedHashMap<>();
	static String repo;

	//the target on a marked cell
	static void mark( Graphics2D g, int cx, int cy, int color, double t ){
		int a = (int)(150 + 90 * Math.sin( t * 8 ));
		g.setColor( new Color( color >> 16 & 255, color >> 8 & 255, color & 255, a ) );
		int x = cx - 7 - X, y = cy - 7 - Y;
		for (int i = 0; i < 4; i++){
			g.fillRect( x + i, y, 1, 1 ); g.fillRect( x + 13 - i, y, 1, 1 ); g.fillRect( x + i, y + 13, 1, 1 ); g.fillRect( x + 13 - i, y + 13, 1, 1 );
			g.fillRect( x, y + i, 1, 1 ); g.fillRect( x, y + 13 - i, 1, 1 ); g.fillRect( x + 13, y + i, 1, 1 ); g.fillRect( x + 13, y + 13 - i, 1, 1 );
		}
		g.fillRect( x + 6, y + 6, 2, 2 );
	}

	static void words( Graphics2D g, String s, double cx, double cy, int color, double alpha ){
		g.setFont( font );
		int w = g.getFontMetrics().stringWidth( s ), x = (int) Math.max( 2, Math.min( W - w - 2, cx - X - w / 2.0 ) ), y = (int) cy - Y;
		int a = (int)(255 * Math.max( 0, Math.min( 1, alpha ) ));
		g.setColor( new Color( 0, 0, 0, a ) );
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) g.drawString( s, x + i, y + j );
		g.setColor( new Color( color >> 16 & 255, color >> 8 & 255, color & 255, a ) );
		g.drawString( s, x, y );
	}

	static void flash( Graphics2D g, int color, double k ){
		if (k <= 0) return;
		g.setColor( new Color( color >> 16 & 255, color >> 8 & 255, color & 255, (int)(200 * Math.min( 1, k )) ) );
		g.fillRect( 0, 0, W, H );
	}

	/** The hole of one burst, cracking for a while before t 0 and open after it. */
	static void bed( Graphics2D g, int[] c, int kind, double t, double before ){
		if (t >= 0) layer( g, ( b, q ) -> CthulhuPaint.hole( b, kind % 30, c[0], c[1] ), t );
		else if (t > -before) layer( g, ( b, q ) -> CthulhuPaint.cracking( b, kind % 30, c[0], c[1], 1 + t / before ), t );
	}
	//a walk of a quarter second, in four steps
	static double step( double t, double at ){ return Math.floor( ph( t, at, at + 0.25 ) * 4 ) / 4; }
	static double shook( double t, double... at ){
		for (double a : at) if (t >= a && t < a + 0.25) return a + 0.25 - t;
		return 0;
	}
	static double[] tipOf( int k, double down ){ return CthulhuPaint.tip( T[k][0], T[k][1], k % 2 == 0 ? 1 : -1, down, 0, 0 ); }
	static void core( Graphics2D g, int k, double t, double down, double lx, double ly ){
		layer( g, ( b, q ) -> CthulhuPaint.stands( b, T[k][0], T[k][1], k % 2 == 0 ? 1 : -1, down, lx, ly, 0 ), t );
	}
	static BufferedImage buffs;
	static void buff( Graphics2D g, int n, double x, double y, int w, int h ){
		int dx = (int) x - w / 2 - X, dy = (int) y - h / 2 - Y;
		g.drawImage( buffs, dx, dy, dx + w, dy + h, n % 16 * 16, n / 16 * 16, n % 16 * 16 + 16, n / 16 * 16 + 16, null );
	}
	/** One shot from the tip of a tentacle, it gathers for a second and goes off at t 1. */
	static void shot( Graphics2D g, int k, double tx, double ty, double t, boolean red ){
		if (t < 0 || t > 2) return;
		double[] p = tipOf( k, 0 );
		int c1 = red ? 0xFFC8A0 : 0xEBC2FF, c2 = red ? 0xFF3A20 : 0xB04CFF, c3 = red ? 0xA00C0C : 0x6A1FB0;
		if (t < 1){
			int n = (int)(Math.hypot( tx - p[0], ty - p[1] ) / 16);
			java.util.HashSet<String> seen = new java.util.HashSet<>();
			for (int i = 1; i <= n + 1; i++){
				int cx = (int)(mix( p[0], tx, Math.min( 1, i / (double) n ) )) / 16 * 16 + 8, cy = (int)(mix( p[1], ty, Math.min( 1, i / (double) n ) )) / 16 * 16 + 8;
				if (seen.add( cx + "," + cy )) mark( g, cx, cy, c2, t );
			}
			layer( g, ( b, q ) -> CthulhuPaint.gather( b, p[0], p[1], t, 0xFFFFFF, c1, c2 ), t );
		} else layer( g, ( b, q ) -> CthulhuPaint.beam( b, p[0], p[1], tx, ty, t - 1, 0.6, c1, c2, c3 ), t );
	}

	static final double HOLD = 1.6;
	//what stands at rest rises a pixel in the second half of the wait
	static boolean high( double t, double from ){ return t >= from + 0.8 || t < 0; }
	static void him2( Graphics2D g, boolean up, boolean third, int skip, double shake ){
		rest( g, up ? 1 : 0, skip );
		frame( g, third ? idle3 : idle1, up ? 2 : 0, shake );
	}
	static void dyed( Graphics2D g, int k, int[] c, double t, double down, double lx, double ly ){
		CthulhuPaint.TINT = c;
		CthulhuPaint.FILL = 1;
		core( g, k, t, down, lx, ly );
		CthulhuPaint.TINT = null;
	}
	static void aim( Graphics2D g, int k, double tx, double ty, int color, double t ){
		double[] p = tipOf( k, 0 );
		int n = (int)(Math.hypot( tx - p[0], ty - p[1] ) / 16);
		java.util.HashSet<String> seen = new java.util.HashSet<>();
		for (int i = 1; i <= n + 1; i++){
			int cx = (int) mix( p[0], tx, Math.min( 1, i / (double) n ) ) / 16 * 16 + 8, cy = (int) mix( p[1], ty, Math.min( 1, i / (double) n ) ) / 16 * 16 + 8;
			if (seen.add( cx + "," + cy )) mark( g, cx, cy, color, t );
		}
	}
	static void charge( Graphics2D g, int k, int[] c, double t ){
		double[] p = tipOf( k, 0 );
		layer( g, ( b, q ) -> CthulhuPaint.gather( b, p[0], p[1], q, c[4], c[0], c[1] ), t );
	}
	static void whirl( Graphics2D g, int k, int[] c, double t ){
		double[] p = tipOf( k, 0 );
		layer( g, ( b, q ) -> CthulhuPaint.vortex( b, p[0], p[1], q, c ), t );
	}
	static void pour( Graphics2D g, int k, double tx, double ty, double t, int[] c ){
		double[] p = tipOf( k, 0 );
		layer( g, ( b, q ) -> CthulhuPaint.stream( b, p[0], p[1], tx, ty, t, c ), t );
	}
	static void roused( Graphics2D g, double t ){
		double big = ph( t, 0, 0.3 ) * (1 - ph( t, 1.1, 1.4 ));
		for (int k : new int[]{ 2, 3, 6, 7, 4, 5, 0, 1 }){ final int n = k; layer( g, ( b, q ) -> CthulhuPaint.wriggles( b, T[n][0], T[n][1], n % 2 == 0 ? 1 : -1, big, t + n * 0.13 ), t ); }
	}
	static void ray( Graphics2D g, int k, double tx, double ty, double t, int c1, int c2, int c3 ){
		double[] p = tipOf( k, 0 );
		layer( g, ( b, q ) -> CthulhuPaint.beam( b, p[0], p[1], tx, ty, t, 0.6, c1, c2, c3 ), t );
	}
	/** One that has burst up at 0, leans back in two steps, slides along and stands up again. go is when it sets off. */
	static void plough( Graphics2D g, int[] c, double end, int dx, int dy, int side, double t, double since, double go ){
		double far = Math.max( 0, Math.min( end, (since - go) * 76 ) ), stop = go + end / 76.0;
		double lean = since < go - 0.2 ? 0 : since < go - 0.1 ? 0.34 : since < go ? 0.67 : since < stop ? 1 : since < stop + 0.1 ? 0.67 : since < stop + 0.2 ? 0.34 : 0;
		if (since < go - 0.2 && go > 0.6) layer( g, ( b, q ) -> CthulhuPaint.burst( b, c[0], c[1], side, since, 1e9 ), t );
		else layer( g, ( b, q ) -> CthulhuPaint.drags( b, c[0] + dx * far, c[1] + dy * far, side, dx, dy, lean, since ), t );
	}

	/** The arena with cells broken into the void. */
	static void broken( Graphics2D g, double t, boolean third, int skip, double shake, int[][] cells ){
		ground( g, floor );
		if (cells != null) layer( g, ( b, q ) -> CthulhuPaint.voids( b, cells, 5 ), t );
		body( g, t, third, skip, shake );
	}

	/** A plain piece of floor with something painted on it. */
	static void sheet( String name, int w, int h, java.util.function.Consumer<Buf> p ) throws Exception {
		BufferedImage o = new BufferedImage( w, h, BufferedImage.TYPE_INT_RGB );
		Graphics2D g = o.createGraphics();
		for (int y = 0; y < h; y += 64) for (int x = 0; x < w; x += 64) g.drawImage( floor, x, y, null );
		Buf b = new Buf( w, h, 0, 0 );
		p.accept( b );
		BufferedImage i = new BufferedImage( w, h, BufferedImage.TYPE_INT_ARGB );
		for (int k = 0; k < b.p.length; k++) i.setRGB( k % w, k / w, (b.p[k] << 24) | (b.p[k] >>> 8) );
		g.drawImage( i, 0, 0, null );
		new File( out, name ).mkdirs();
		ImageIO.write( o, "png", new File( out, name + "/000.png" ) );
	}

	static int[][] block( int x, int y, int w, int h ){
		int[][] c = new int[w * h][];
		for (int i = 0; i < c.length; i++) c[i] = new int[]{ (x + i % w) * 16 + 8, (y + i / w) * 16 + 8 };
		return c;
	}

	/** A tentacle run through a list of times and acts. */
	static void arm( Graphics2D g, int k, double tx, double ty, double t, Object... script ){
		layer( g, ( b, q ) -> {
			Arm a = new Arm( T[k][0], T[k][1] ).aim( tx, ty );
			int s = 0;
			for (double now = 0; now <= t; now += 1 / 60.0){
				while (s < script.length && now >= (Double) script[s]){ a.start( (Act) script[s + 1] ); s += 2; }
				a.tick( 1 / 60.0 );
			}
			a.paint( b );
		}, t );
	}

	static void gaze( Graphics2D g, double tx, double ty, double t, double end, boolean third ){
		if (t < 0 || t > end + 0.3) return;
		layer( g, ( b, q ) -> {
			if (third) CthulhuPaint.gaze( b, new double[]{ EX, EY }, tx, ty, t, end, 0xFFFFFF, 0xC070FF, 0x7A20C8 );
			else CthulhuPaint.gaze( b, new double[]{ CthulhuArt.EYES[0], CthulhuArt.EYES[1], CthulhuArt.EYES[2], CthulhuArt.EYES[3] }, tx, ty, t, end, 0xFFF0B0, 0xFF6A3A, 0xC01818 );
		}, t );
	}

	static double ph( double t, double a, double b ){ return Math.max( 0, Math.min( 1, (t - a) / (b - a) ) ); }
	static double mix( double a, double b, double u ){ return a + (b - a) * u; }

	static void scene( String name, double seconds, Scene s ) throws Exception {
		if (only != null && !name.matches( only )) return;
		File d = new File( out, name );
		d.mkdirs();
		int n = (int) Math.round( seconds * FPS );
		for (int i = 0; i < n; i++){
			BufferedImage o = new BufferedImage( W, H, BufferedImage.TYPE_INT_RGB );
			Graphics2D g = o.createGraphics();
			s.draw( g, i / (double) FPS );
			ImageIO.write( o, "png", new File( d, String.format( "%03d.png", i ) ) );
		}
		System.out.println( name + " " + n );
	}
	static File out;
	static String only;

	public static void main( String[] v ) throws Exception {
		repo = v[0];
		out = new File( v[1] );
		only = v.length > 2 ? v[2] : null;
		String a = repo + "/core/src/main/assets/", d = a + "sprites/cthulhu/";
		idle1 = read( new File( d + "idle1.png" ) ); idle3 = read( new File( d + "idle3.png" ) ); eye = read( new File( d + "eye.png" ) );
		death = read( new File( d + "death.png" ) ); arms = read( new File( d + "arms.png" ) );
		pit = read( new File( d + "pit.png" ) ); hero = read( new File( a + "sprites/warrior.png" ) ); wound = read( new File( d + "wound.png" ) );
		items = read( new File( a + "sprites/items.png" ) ); bar = read( new File( a + "interfaces/boss_hp.png" ) );
		buffs = read( new File( a + "interfaces/large_buffs.png" ) );
		floor = read( new File( repo + "/scripts/cthulhu-art/floor.png" ) );
		String[] grounds = { "gothic_castle", "diedlands", "spacebase_engineeringdeck" };
		worlds = new BufferedImage[grounds.length];
		for (int w = 0; w < grounds.length; w++){
			BufferedImage from = read( new File( a + "environment/worlds/tiles_" + grounds[w] + ".png" ) );
			worlds[w] = new BufferedImage( 64, 64, BufferedImage.TYPE_INT_ARGB );
			for (int i = 0; i < 16; i++) worlds[w].createGraphics().drawImage( from, i % 4 * 16, i / 4 * 16, i % 4 * 16 + 16, i / 4 * 16 + 16, 0, 0, 16, 16, null );
		}
		font = Font.createFont( Font.TRUETYPE_FONT, new File( a + "fonts/pixel_font.ttf" ) ).deriveFont( 8f );

		sheet( "cracks30", 264, 200, b -> { for (int n = 0; n < 30; n++) CthulhuPaint.hole( b, n, 22 + n % 6 * 44, 20 + n / 6 * 40 ); } );
		sheet( "voidsizes", 272, 208, b -> {
			CthulhuPaint.voids( b, block( 1, 2, 1, 1 ), 1 );
			CthulhuPaint.voids( b, block( 4, 2, 2, 1 ), 2 );
			CthulhuPaint.voids( b, block( 8, 1, 1, 3 ), 3 );
			CthulhuPaint.voids( b, block( 12, 1, 3, 3 ), 4 );
			CthulhuPaint.voids( b, block( 1, 7, 2, 2 ), 5 );
			CthulhuPaint.voids( b, new int[][]{ {104,120}, {88,136}, {104,136}, {120,136}, {104,152} }, 6 );
			CthulhuPaint.voids( b, block( 10, 6, 5, 4 ), 7 );
		} );

		final int hx = 248, hy = 424, wand8 = 13 * 16 + 1;
		double idle = CthulhuArt.IDLE1.length / 12.0;
		String[][] horde = { { "rat", "16", "15" }, { "gnoll", "12", "15" }, { "crab", "16", "16" } };

		// ---- phase 1
		scene( "idle1", idle, ( g, t ) -> { him( g, t, false, 0, 0 ); hero( g, hx, hy, 1 ); } );
		// the floor bursts open, three times after him, and two of them stay
		final int[][] chase = { {248,424}, {296,424}, {344,440} };
		final double[] when = { 1.0, 2.2, 3.4 }, stay = { 1e9, 0.8, 1e9 };
		scene( "burst", 5.6, ( g, t ) -> {
			ground( g, floor );
			for (int i = 0; i < 3; i++) bed( g, chase[i], i * 7 + 2, t - when[i], 0.7 );
			body( g, t, false, 0, shook( t, when ) );
			double x = 248 + 48 * step( t, 0.6 ) + 48 * step( t, 1.8 ) + 48 * step( t, 3.0 );
			for (int i = 0; i < 3; i++) if (t > when[i] - 0.7 && t < when[i]) mark( g, chase[i][0], chase[i][1], 0xFF3030, t );
			if (t < 3) hero( g, x, 424 + 16 * step( t, 1.8 ), 1 );
			for (int i = 0; i < 3; i++){ final int n = i; layer( g, ( b, q ) -> CthulhuPaint.burst( b, chase[n][0], chase[n][1], n == 1 ? -1 : 1, q - when[n], stay[n] ), t ); }
			if (t >= 3) hero( g, x, 440, 1 );
		} );
		scene( "strike", 3.4, ( g, t ) -> {
			ground( g, floor );
			bed( g, new int[]{ 280, 424 }, 2, 1, 1 );
			body( g, t, false, 0, t > 0.9 && t < 1.3 ? 1.3 - t : 0 );
			double lunge = t > 0.8 && t < 0.95 ? 8 : 0, h = t - 0.9;
			if (h < 0) layer( g, ( b, q ) -> CthulhuPaint.stands( b, 280, 424, 1, 0, 0, 0, 0 ), t );
			else layer( g, ( b, q ) -> CthulhuPaint.sinks( b, null, null, 280, 424, 1, h ), t );
			hero( g, 304 - lunge, 424, 1 );
			if (h > 0) words( g, "60", 328, 262 - 14 * ph( h, 0, 1 ), 0xFF4040, 1 - ph( h, 0.8, 1.2 ) );
		} );
		scene( "summon", 2.4, ( g, t ) -> {
			him( g, t, false, 0, 0 );
			hero( g, 312, 440, 1 );
			int[][] at = { { 232, 424 }, { 392, 424 }, { 264, 456 } };
			for (int i = 0; i < 3; i++) mob( g, horde[i][0], Integer.parseInt( horde[i][1] ), Integer.parseInt( horde[i][2] ), at[i][0], at[i][1], (float) ph( t, 0.3 + i * 0.4, 0.7 + i * 0.4 ) );
		} );
		// red, only his tentacles know where the hero is. Purple, everybody does
		final int[][] stroll = { { 232, 456, 24, 0 }, { 376, 408, 0, 32 }, { 424, 456, -24, 0 } };
		scene( "gaze", 5.0, ( g, t ) -> {
			double go = step( t, 1.4 ) + step( t, 1.9 ) + step( t, 2.8 ) + step( t, 3.3 ), x = 264 + 24 * go, y = 440;
			ground( g, floor );
			bed( g, new int[]{ 312, 440 }, 4, t - 2.7, 0.7 );
			body( g, t, false, 0, shook( t, 2.7 ) );
			for (int i = 0; i < 3; i++){ double u = 0.5 - 0.5 * Math.cos( t * 6.2832 / 5 * (i == 1 ? 2 : 1) ); u = Math.floor( u * 8 ) / 8; mob( g, horde[i][0], Integer.parseInt( horde[i][1] ), Integer.parseInt( horde[i][2] ), stroll[i][0] + stroll[i][2] * u, stroll[i][3] * u + stroll[i][1], 1 ); }
			if (t > 2.0 && t < 2.7) mark( g, 312, 440, 0xFF3030, t );
			hero( g, x, y, t > 0.4 && t < 4.5 ? 0.45f : 1 );
			layer( g, ( b, z ) -> CthulhuPaint.burst( b, 312, 440, 1, z - 2.7, 0.8 ), t );
			double[] p = tipOf( 0, 0 ), o = tipOf( 4, 0 );
			double z0 = t - 0.4;
			if (z0 > 0 && z0 < 4.3) layer( g, ( b, z ) -> CthulhuPaint.gaze( b, new double[]{ p[0], p[1], o[0], o[1] }, (int) x, (int) y - 4, z0, 4.0, 0xFFF0B0, 0xFF6A3A, 0xC01818, false ), t );
		} );
		scene( "gaze3", 5.0, ( g, t ) -> {
			double x = 392 - 24 * (step( t, 1.0 ) + step( t, 1.5 ) + step( t, 3.0 ) + step( t, 3.5 )), y = 440;
			boolean seen = t > 1.9;
			him( g, t, true, 0, 0 );
			double run = Math.floor( ph( t, 2.4, 4.4 ) * 16 ) / 16;
			int[][] near = { { 280, 448 }, { 296, 416 }, { 322, 456 } };
			for (int i = 0; i < 3; i++){
				double u = Math.floor( (0.5 - 0.5 * Math.cos( Math.min( t, 1.9 ) * 2.5 )) * 8 ) / 8, mx = mix( stroll[i][0] + stroll[i][2] * u, near[i][0], run ), my = mix( stroll[i][1] + stroll[i][3] * u, near[i][1], run );
				mob( g, horde[i][0], Integer.parseInt( horde[i][1] ), Integer.parseInt( horde[i][2] ), mx, my, 1 );
				if (seen && t < 3.0) words( g, "!", mx, my - 14 - (t < 2.1 ? 3 : 0), 0xFF4040, 1 );
			}
			hero( g, x, y, t > 0.4 && !seen ? 0.45f : 1 );
			double[] p = tipOf( 1, 0 ), o = tipOf( 5, 0 );
			double z0 = t - 0.9;
			if (z0 > 0) layer( g, ( b, z ) -> CthulhuPaint.gaze( b, new double[]{ p[0], p[1], o[0], o[1] }, (int) x, (int) y - 4, z0, 9, 0xFFFFFF, 0xC070FF, 0x7A20C8, true ), t );
		} );
		// the one that was hit, eaten from below by the void
		final int[][] dye = { null, CthulhuPaint.POISON, CthulhuPaint.FIRE, CthulhuPaint.FROST, CthulhuPaint.PARALYSIS, CthulhuPaint.BLEEDING, CthulhuPaint.OOZE, CthulhuPaint.BLINDNESS, CthulhuPaint.CHARM };
		scene( "sinks", 3.2, ( g, t ) -> {
			for (int y = 0; y < H; y += 64) for (int x = 0; x < W; x += 64) g.drawImage( floor, x, y, null );
			for (int i = 0; i < 9; i++){
				final int n = i, cx = i < 5 ? 216 + i * 56 : 244 + (i - 5) * 56, cy = i < 5 ? 318 : 430;
				layer( g, ( b, z ) -> CthulhuPaint.hole( b, n * 3 + 1, cx, cy ), t );
				if (t < 0.9){ CthulhuPaint.TINT = dye[i]; CthulhuPaint.FILL = 1; layer( g, ( b, z ) -> CthulhuPaint.stands( b, cx, cy, 1, 0, 0, 0, 0 ), t ); CthulhuPaint.TINT = null; }
				else layer( g, ( b, z ) -> CthulhuPaint.sinks( b, dye[n], null, cx, cy, 1, z - 0.9 ), t );
			}
		} );
		final int[][] eat = { null, { 0x141414, 0x0C0C0C, 0x060606, 0x000000, 0x2A2A2A, 0 }, { 0xB060F0, 0x7A35D0, 0x4E1E96, 0x2C0E5C, 0xE8C8FF, 0x14052E }, { 0xE04030, 0xA01C18, 0x640E10, 0x38060A, 0xFFB090, 0x1C0204 }, { 0xB8B4B0, 0x8C888A, 0x625F64, 0x3E3C42, 0xE4E0DC, 0x1C1A20 } };
		scene( "climbs", 3.2, ( g, t ) -> {
			for (int y = 0; y < H; y += 64) for (int x = 0; x < W; x += 64) g.drawImage( floor, x, y, null );
			for (int i = 0; i < 5; i++){
				final int n = i, cx = 216 + i * 56, cy = 364;
				layer( g, ( b, z ) -> CthulhuPaint.hole( b, n * 3 + 1, cx, cy ), t );
				if (t < 0.9) layer( g, ( b, z ) -> CthulhuPaint.stands( b, cx, cy, 1, 0, 0, 0, 0 ), t );
				else layer( g, ( b, z ) -> CthulhuPaint.sinks( b, null, eat[n], cx, cy, 1, z - 0.9 ), t );
				words( g, "" + (i + 1), cx, cy + 22, 0xEFE8DF, 1 );
			}
		} );
		// red beams from the tips, one after another and then all at once
		scene( "tbeam", 6.2, ( g, t ) -> {
			him( g, t, false, 0, 0 );
			double x = 248 + 48 * step( t, 0.9 ) + 48 * step( t, 1.7 ) + 32 * step( t, 2.5 );
			hero( g, x, 440 - 16 * step( t, 4.4 ), 1 );
			shot( g, 0, 248, 440, t - 0.2, true );
			shot( g, 4, 296, 440, t - 1.0, true );
			shot( g, 1, 344, 440, t - 1.8, true );
			shot( g, 0, 328, 456, t - 3.6, true );
			shot( g, 1, 376, 440, t - 3.6, true );
			shot( g, 5, 344, 440, t - 3.6, true );
			shot( g, 4, 280, 440, t - 3.6, true );
		} );

		// ---- phase 2
		scene( "roar", 2.4, ( g, t ) -> {
			ground( g, t < 0.25 ? floor : worlds[0] );
			roused( g, t );
			body( g, t, false, 255, t < 0.4 ? 0.4 - t : 0 );
			hero( g, 312, 440, 1 );
			int[][] at = { { 232, 424 }, { 392, 424 }, { 264, 456 } };
			String[][] to = { { "crab", "16", "16" }, { "rat", "16", "15" }, { "gnoll", "12", "15" } };
			for (int i = 0; i < 3; i++){ String[] m = t < 0.8 ? horde[i] : to[i]; mob( g, m[0], Integer.parseInt( m[1] ), Integer.parseInt( m[2] ), at[i][0], at[i][1], 1 ); }
			flash( g, 0x3A0E5A, 0.5 - t * 2 );
			if (t < 1.5) layer( g, ( b, q ) -> CthulhuPaint.roar( b, EX, CthulhuArt.EYES[1] + 14, q ), t );
		} );
		// phase 2, one of them bursts and ploughs on through the floor
		final int[][][] rows = { new int[7][], new int[5][] };
		for (int i = 0; i < 7; i++) rows[0][i] = new int[]{ 216 + i * 16, 424 };
		for (int i = 0; i < 5; i++) rows[1][i] = new int[]{ 344, 392 + i * 16 };
		scene( "burst2", 6.0, ( g, t ) -> {
			ground( g, floor );
			double[] at = { 1.0, 3.2 };
			for (int r = 0; r < 2; r++){
				if (t < at[r]){ if (t > at[r] - 0.7) bed( g, rows[r][0], 11 + r, t - at[r], 0.7 ); continue; }
				final int n = r;
				final double end = (rows[r].length - 1) * 16, far = Math.max( 0, Math.min( end, (t - at[r] - 0.7) * 76 ) );
				layer( g, ( b, q ) -> { CthulhuPaint.hole( b, 11 + n, rows[n][0][0], rows[n][0][1] ); if (far > 0) CthulhuPaint.trench( b, rows[n], 3, n == 0 ? 1 : 0, n, far, far >= end ); }, t );
			}
			body( g, t, false, 0, shook( t, 1, 3.2 ) );
			for (int r = 0; r < 2; r++) if (t > at[r] - 0.8 && t < at[r] + 0.6) for (int[] c : rows[r]) mark( g, c[0], c[1], 0xFF3030, t );
			double hy2 = 424 + 32 * step( t, 0.5 ), hx2 = 264 + 80 * ph( t, 2.0, 2.8 ) - 48 * step( t, 3.3 );
			hero( g, hx2, hy2, 1 );
			for (int r = 0; r < 2; r++) if (t >= at[r]) plough( g, rows[r][0], (rows[r].length - 1) * 16, r == 0 ? 1 : 0, r, r == 0 ? 1 : -1, t, t - at[r], 0.7 );
		} );
		// the old patterns, a whole line or field of them at once
		final int[][][] fields = new int[3][][];
		java.util.ArrayList<int[]> li = new java.util.ArrayList<>();
		for (int i = 0; i < 5; i++) li.add( new int[]{ 216 + i * 16, 392 + i * 16 } );
		for (int i = 0; i < 5; i++) li.add( new int[]{ 440 - i * 16, 392 + i * 16 } );
		fields[0] = li.toArray( new int[0][] ); li.clear();
		for (int i = -2; i <= 2; i++){ li.add( new int[]{ 328 + i * 16, 424 + i * 16 } ); if (i != 0) li.add( new int[]{ 328 + i * 16, 424 - i * 16 } ); }
		li.sort( ( a1, a2 ) -> a1[1] - a2[1] );
		fields[1] = li.toArray( new int[0][] ); li.clear();
		for (int r = 0; r < 3; r++) for (int i = 0; i < 6 - r % 2; i++) li.add( new int[]{ 248 + r % 2 * 16 + i * 32, 408 + r * 16 } );
		fields[2] = li.toArray( new int[0][] );
		final int[][] walk = { { 248, 424, 280, 424 }, { 328, 424, 328, 456 }, { 312, 424, 312, 408 } };
		final int[] rest2 = { 4, 8, 16 };
		for (int m = 0; m < 3; m++){
			final int[][] f = fields[m];
			final int[] w = walk[m];
			final int stays = rest2[m], kind = m;
			scene( "field" + (m + 1), 3.8, ( g, t ) -> {
				ground( g, floor );
				for (int i = 0; i < f.length; i++) bed( g, f[i], i * 7 + kind, t - 1.1 - (kind == 0 ? i % 5 * 0.1 : 0), 0.7 );
				body( g, t, false, 0, shook( t, 1.1 ) );
				if (t > 0.2) for (int i = 0; i < f.length; i++) if (t < 1.1 + (kind == 0 ? i % 5 * 0.1 : 0)) mark( g, f[i][0], f[i][1], 0xFF3030, t );
				double u = step( t, 0.6 );
				boolean drawn = false;
				for (int i = 0; i < f.length; i++){
					final int[] c = f[i];
					final double go = 1.1 + (kind == 0 ? i % 5 * 0.1 : 0), s2 = i == stays ? 1e9 : 1.0;
					if (!drawn && kind > 0 && c[1] > w[3]){ hero( g, mix( w[0], w[2], u ), mix( w[1], w[3], u ), 1 ); drawn = true; }
					layer( g, ( b, q ) -> CthulhuPaint.burst( b, c[0], c[1], c[0] < 328 ? 1 : -1, q - go, s2 ), t );
				}
				if (!drawn) hero( g, mix( w[0], w[2], u ), mix( w[1], w[3], u ), 1 );
			} );
		}
		// every colour one of them can take
		final int[][] pal = { null, CthulhuPaint.POISON, CthulhuPaint.FIRE, CthulhuPaint.FROST, CthulhuPaint.PARALYSIS, CthulhuPaint.BLEEDING, CthulhuPaint.OOZE, CthulhuPaint.BLINDNESS, CthulhuPaint.CHARM };
		final String[] called = { "Normal", "Poison", "Burning", "Frost", "Paralysis", "Bleeding", "Ooze", "Blindness", "Charm" };
		final int[] icons = { -1, 3, 2, 15, 4, 26, 8, 16, 21 };
		scene( "colors", 3.0, ( g, t ) -> {
			for (int y = 0; y < H; y += 64) for (int x = 0; x < W; x += 64) g.drawImage( floor, x, y, null );
			for (int i = 0; i < 9; i++){
				final int n = i, cx = i < 5 ? 216 + i * 56 : 244 + (i - 5) * 56, cy = i < 5 ? 318 : 430;
				layer( g, ( b, q ) -> CthulhuPaint.hole( b, n * 3 + 1, cx, cy ), t );
				CthulhuPaint.TINT = pal[i]; CthulhuPaint.FILL = 1;
				layer( g, ( b, q ) -> CthulhuPaint.stands( b, cx, cy, 1, t < 1.5 ? 0 : -1, 0, 0, 0 ), t );
				CthulhuPaint.TINT = null;
				if (icons[i] >= 0) buff( g, icons[i], cx + 3, cy - 49, 16, 16 );
				words( g, called[i], cx, cy + 18, 0xEFE8DF, 1 );
			}
		} );
		final int[] icon = new int[2 + 49];
		icon[0] = icon[1] = 7;
		for (int i = 0; i < 49; i++) icon[2 + i] = 0xFF7030FF;
		// two tentacles pinch a status effect off him
		scene( "crush", 4.0, ( g, t ) -> {
			double pinch = t < 0.9 ? 0 : t < 1.0 ? 0.4 : t < 1.1 ? 0.8 : t < 2.5 ? 1 : t < 2.6 ? 0.6 : t < 2.7 ? 0.25 : 0;
			ground( g, floor );
			int f = idleRow( t );
			rest( g, f >= 2 ? 1 : 0, pinch > 0 ? 12 : 0 );
			frame( g, idle1, f, t > 1.2 && t < 1.9 ? 0.1 : 0 );
			hero( g, hx, hy, 1 );
			for (int i = 0; i < 2; i++){ double q = t - i * 0.5; if (q > 0 && q < 0.6 && t < 1.2) words( g, "8", 344 + i * 8, 290 - 14 * q, 0xC79BFF, 1 - ph( q, 0.4, 0.6 ) ); }
			int squash = t < 1.1 ? 16 : t < 1.3 ? 14 : t < 1.5 ? 11 : t < 1.7 ? 8 : t < 1.9 ? 5 : 0;
			int in = t < 1.1 ? 0 : 16 - squash;
			if (squash > 0) buff( g, 3, 328, 250, squash, 16 + in / 3 );
			if (pinch > 0) for (int i = 0; i < 2; i++){
				double reach = 11 + (t < 2.3 ? in / 2.0 : 0);
				CthulhuPaint.TINT = CthulhuPaint.POISON;
				CthulhuPaint.FILL = 1;
				if (t < 1.2 || t > 2.5) CthulhuPaint.TINT = null;
				core( g, 2 + i, t, 0, (i == 0 ? 1 : -1) * reach * pinch, 3 * pinch );
				CthulhuPaint.TINT = null;
			}
			if (t >= 1.9 && t < 2.2) layer( g, ( b, q ) -> CthulhuPaint.puddle( b, 328, 250, q - 1.9, CthulhuPaint.POISON ), t );
		} );
		// colour first, the laser some turns later. One scene for every turn
		final int[][] hue = { CthulhuPaint.POISON, CthulhuPaint.FIRE, CthulhuPaint.FROST };
		final int[] who = { 0, 4, 1 }, icon3 = { 3, 2, 15 };
		final int[][] goal = { { 248, 440 }, { 248, 440 }, { 280, 440 } };
		final int[] herox = { 248, 248, 248, 248, 280, 312 };
		for (int m = 0; m < 6; m++){
			final int n = m;
			scene( "spit" + (m + 1), 1.2 + HOLD, ( g, t ) -> {
				boolean up = high( t, 1.2 );
				ground( g, floor );
				int skip = 0;
				boolean[] on = new boolean[3], lock = new boolean[3], fire = new boolean[3];
				for (int i = 0; i < 3; i++){
					on[i] = n > i && n < i + 3 || n == i && t >= 0.3 || n == i + 3 && t < 1.0;
					lock[i] = n == i + 2 && t >= 0.4;
					fire[i] = n == i + 3 && t >= 0.3;
					if (on[i]) skip |= 1 << who[i];
				}
				him2( g, up, false, skip, 0 );
				double x = n == 0 ? herox[0] : mix( herox[n - 1], herox[n], step( t, 0.0 ) );
				for (int i = 0; i < 3; i++) if (lock[i] || n == i + 3 && t < 0.3) aim( g, who[i], goal[i][0], goal[i][1], hue[i][1], t );
				hero( g, x, 440, 1 );
				for (int i = 0; i < 3; i++) if (on[i]) dyed( g, who[i], hue[i], t, up ? -1 : 0, 0, 0 );
				for (int i = 0; i < 3; i++){
					if (lock[i] || n == i + 3 && t < 0.3) whirl( g, who[i], hue[i], t );
					if (fire[i]) pour( g, who[i], goal[i][0], goal[i][1], t - 0.3, hue[i] );
				}
				if (n == 3 && t > 0.5 || n == 4){ buff( g, 3, x, 440 - 23, 16, 16 ); double w = n == 3 ? t - 0.5 : 9; if (w < 0.8) words( g, "5", x + 16, 430 - 10 * w, 0xFF4040, 1 ); }
			} );
		}
		// all eight at once, turn by turn
		final int[][] at8 = { { 328, 440 }, { 328, 456 }, { 344, 456 }, { 328, 456 }, { 328, 456 } };
		final int[][] cut = { {296,440}, {312,440}, {328,440}, {344,440} };
		for (int m = 0; m < 5; m++){
			final int n = m;
			final double A = 1.3;
			scene( "combo" + (m + 1), A + HOLD, ( g, t ) -> {
				boolean up = high( t, A );
				double bob = up ? -1 : 0;
				ground( g, floor );
				if (n == 0) bed( g, cut[0], 9, t < 0.3 ? -9 : Math.min( -0.05, t - 1 ), 0.75 );
				if (n == 1 && t < 0.3) bed( g, cut[0], 9, -0.05, 0.7 );
				if (n == 1 && t >= 0.3 || n == 2) layer( g, ( b, q ) -> CthulhuPaint.hole( b, 9, cut[0][0], cut[0][1] ), t );
				final double far = n < 2 ? 0 : n > 2 ? 48 : Math.max( 0, Math.min( 48, (t - 0.5) * 76 ) );
				if (far > 0) layer( g, ( b, q ) -> CthulhuPaint.trench( b, cut, 3, 1, 0, far, far >= 48 ), t );
				him2( g, up, false, 255, n == 1 && t >= 0.3 && t < 0.55 ? 0.55 - t : 0 );
				int[] from = at8[Math.max( 0, n - 1 )], to = at8[n];
				double go = step( t, 0 ), hx8 = mix( from[0], to[0], go ), hy8 = mix( from[1], to[1], go );
				boolean go3 = t >= 0.3;
				// lines on the floor
				if (n == 0 && go3 || n == 1 && !go3) for (int c = 0; c < 2; c++) aim( g, c, 328, 440, 0xFF3A20, t );
				if (n == 0 && go3 || n == 1 && !go3) mark( g, 296, 440, 0xFF3030, t );
				if (n == 1 && t > 0.9 || n == 2 && !go3) aim( g, 4, 328, 456, CthulhuPaint.POISON[1], t );
				if (n == 1 && t > 0.9 || n == 2 && t < 0.5) for (int c = 1; c < 4; c++) mark( g, cut[c][0], 440, 0xFF3030, t );
				if (n == 2 && t > 1.0 || n == 3 && !go3){ for (int c = 0; c < 2; c++) aim( g, c, 344, 456, 0xFF3A20, t ); aim( g, 5, 360, 456, CthulhuPaint.FROST[1], t ); }
				// him, unless one of theirs stands in front
				hero( g, hx8 + (n == 3 && t > 0.4 && t < 0.55 ? 5 : 0), hy8, 1 );
				// 0 and 1, red beams, every other turn
				for (int c = 0; c < 2; c++){
					core( g, c, t, bob, 0, 0 );
					if (n == 0 && go3 || n == 2 && t > 1.0 || (n == 1 || n == 3) && !go3) charge( g, c, new int[]{ 0xFFC8A0, 0xFF3A20, 0xA00C0C, 0, 0xFFFFFF, 0 }, t );
					if ((n == 1 || n == 3) && go3) ray( g, c, n == 1 ? 328 : 344, n == 1 ? 440 : 456, t - 0.3, 0xFFC8A0, 0xFF3A20, 0xA00C0C );
				}
				// 2 and 3, squeezing a status off him, then loading a new one
				double lean = n == 0 ? (t < 0.3 ? 0 : t < 0.4 ? 0.4 : t < 0.5 ? 0.8 : 1) : n == 1 ? 1 : n == 2 ? (t < 0.7 ? 1 : t < 0.8 ? 0.6 : t < 0.9 ? 0.25 : 0) : 0;
				int sq = n == 0 ? 16 : n == 1 ? (t < 0.3 ? 16 : t < 0.5 ? 13 : t < 0.7 ? 10 : 8) : n == 2 ? (t < 0.3 ? 8 : 0) : 0, in = lean > 0 ? 16 - sq : 0;
				if (sq > 0) buff( g, 3, 328, 250, sq, 16 + in / 3 );
				for (int c = 2; c < 4; c++){
					int[] h = n == 1 && go3 || n == 2 && t < 0.7 ? CthulhuPaint.POISON : n == 3 && go3 || n == 4 ? CthulhuPaint.FIRE : null;
					dyed( g, c, h, t, lean > 0 ? 0 : bob, (c == 2 ? 1 : -1) * (11 + in / 2.0) * lean, 3 * lean );
				}
				if (n == 2 && t >= 0.3 && t < 0.6) layer( g, ( b, q ) -> CthulhuPaint.puddle( b, 328, 250, q - 0.3, CthulhuPaint.POISON ), t );
				// 4 poison, then paralysis
				dyed( g, 4, n == 0 && go3 || n == 1 || n == 2 && t < 1.0 ? CthulhuPaint.POISON : n == 3 && go3 || n == 4 ? CthulhuPaint.PARALYSIS : null, t, bob, 0, 0 );
				if (n == 1 && t > 0.9 || n == 2 && !go3) whirl( g, 4, CthulhuPaint.POISON, t );
				if (n == 2 && go3) pour( g, 4, 328, 456, t - 0.3, CthulhuPaint.POISON );
				// 5 frost, a turn later
				dyed( g, 5, n == 0 && go3 || n == 1 || n == 2 || n == 3 && t < 1.0 ? CthulhuPaint.FROST : null, t, bob, 0, 0 );
				if (n == 2 && t > 1.0 || n == 3 && !go3) whirl( g, 5, CthulhuPaint.FROST, t );
				if (n == 3 && go3) pour( g, 5, 360, 456, t - 0.3, CthulhuPaint.FROST );
				// 6 goes under and comes up beside the hero, and is back at the end
				double d6 = n == 0 ? (t < 0.3 ? bob : t < 0.4 ? 10 : t < 0.5 ? 22 : 99) : n == 4 ? (t < 1.7 ? 99 : t < 1.8 ? 22 : t < 1.9 ? 10 : bob) : 99;
				core( g, 6, t, d6, 0, 0 );
				// 7 has the hero's wand
				core( g, 7, t, n == 3 && t > 0.3 && t < 0.4 ? 5 : bob, 0, 0 );
				double[] w = tipOf( 7, n == 3 && t > 0.3 && t < 0.4 ? 5 : bob );
				item( g, wand8, w[0] - X, w[1] - 6 - Y, 0 );
				if (n == 1 && t > 0.9 || n == 2 || n == 3 && !go3) layer( g, ( b, q ) -> CthulhuPaint.gather( b, w[0] - 6, w[1] - 12, q, 0xFFF0A0, 0xFFB030, 0xFF6A20 ), t );
				if (n == 3 && go3 && t < 1.2) layer( g, ( b, q ) -> CthulhuPaint.beam( b, w[0] - 6, w[1] - 12, 328, 452, t - 0.3, 0.45, 0xFFF0A0, 0xFF8A20, 0xB02A08 ), t );
				if (n == 3 && t > 0.4 && t < 1.2) words( g, "18", 310, 446 - 10 * (t - 0.4), 0xFF4040, 1 );
				// the one that came up
				if (n == 1 && go3) layer( g, ( b, q ) -> CthulhuPaint.burst( b, 296, 440, 1, Math.min( q - 0.3, 1.2 ), 1e9 ), t );
				if (n == 2) plough( g, cut[0], 48, 1, 0, 1, t, t, 0.5 );
				if (n == 3) layer( g, ( b, q ) -> CthulhuPaint.stands( b, 344, 440, 1, bob, 0, 0, 0 ), t );
				if (n == 4) layer( g, ( b, q ) -> { if (t < 0.4) CthulhuPaint.stands( b, 344, 440, 1, 0, 0, 0, 0 ); else CthulhuPaint.sinks( b, null, null, 344, 440, 1, t - 0.4 ); }, t );
				if (n == 4 && t > 0.4 && t < 1.3) words( g, "60", 328, 262 - 14 * (t - 0.4), 0xFF4040, 1 );
			} );
		}

		// ---- phase 3
		int[] eyes = CthulhuArt.EYE;
		scene( "eye", eyes.length / 30.0 + 1.6, ( g, t ) -> {
			ground( g, floor );
			rest( g, 0, 0 );
			double e = eyes.length / 30.0;
			if (t < e) frame( g, eye, eyes[(int)(t * 30)], t < 2 ? 2 - t : 0 );
			else frame( g, idle3, idleRow( t - e ), 0 );
			hero( g, hx, hy, 1 );
		} );
		scene( "idle3", idle, ( g, t ) -> { him( g, t, true, 0, 0 ); hero( g, hx, hy, 1 ); } );
		scene( "beam", 2.6, ( g, t ) -> {
			him( g, t, true, 0, 0 );
			if (t < 1.4) for (int i = 1; i <= 6; i++) for (int e = -1; e <= 1; e++) mark( g, 328 - i * 16 + e * 16, 344 + i * 16, 0xAA44FF, t );
			hero( g, mix( 232, 328, ph( t, 0.7, 1.2 ) ), 440, 1 );
			if (t < 1.4) layer( g, ( b, q ) -> CthulhuPaint.charge( b, EX, EY, q ), t );
			else if (t < 1.4 + CthulhuPaint.BEAM) layer( g, ( b, q ) -> CthulhuPaint.beam( b, EX, EY, 232, 440, q - 1.4, 2.1, 0xEBC2FF, 0xB04CFF, 0x6A1FB0 ), t );
		} );
		//three roars, three worlds
		scene( "world", 4.5, ( g, t ) -> {
			int n = (int)(t / 1.5);
			double q = t - n * 1.5;
			ground( g, worlds[q < 0.25 ? (n + 2) % 3 : n] );
			roused( g, q );
			body( g, t, true, 255, q < 0.4 ? 0.4 - q : 0 );
			hero( g, 312, 440, 1 );
			flash( g, 0x3A0E5A, 0.5 - q * 2 );
			layer( g, ( b, z ) -> CthulhuPaint.roar( b, EX, CthulhuArt.EYES[1] + 14, z ), q );
		} );

		// ---- ideas for new attacks, not in the game yet
		final int wand = 13 * 16 + 1;
		final int[] slots = { 5 * 16, wand, sheetIndex( "HONEYPOT" ), sheetIndex( "ANKH" ) };
		scene( "i_steal", 6.6, ( g, t ) -> {
			final double hit = 4.6;
			double x = 312 + 32 * step( t, 3.6 ) + 24 * step( t, 3.9 ), y = 408 - 8 * step( t, 3.9 ) - 8 * step( t, 4.1 );
			ground( g, floor );
			bed( g, new int[]{ 328, 424 }, 8, t - 0.8, 0.6 );
			body( g, t, true, t > 1.8 ? 2 : 0, 0 );
			if (t > 0.3 && t < 0.8) mark( g, 328, 424, 0xFF3030, t );
			//out of the floor beside him, over his shoulder, and down again with the item
			double rise = t < 0.8 ? 99 : t < 0.9 ? 18 : t < 1.5 ? 6 : t < 1.6 ? 12 : t < 1.7 ? 22 : 99, lx = t < 0.9 ? 0 : t < 1.0 ? -8 : t < 1.2 ? -16 : t < 1.3 ? -9 : 0, ly = t > 0.9 && t < 1.3 ? 8 : 0;
			hero( g, x + (t > hit - 0.1 && t < hit + 0.05 ? 6 : 0), y, 1 );
			boolean has = t > 1.1 && t < 1.7;
			double[] grab = CthulhuPaint.tip( 328, 424, -1, rise, lx, ly );
			if (has) item( g, wand, grab[0] - X, grab[1] - 5 - Y, 0 );
			layer( g, ( b, q ) -> { if (t > 0.8) CthulhuPaint.rubble( b, 328, 424, q - 0.8, 7 ); CthulhuPaint.stands( b, 328, 424, -1, rise, lx, ly, 0 ); }, t );
			//one of the eight ducks, and comes back up holding it
			double duck = t < 1.9 ? 12 : t < 2.0 ? 26 : t < 2.1 ? 99 : t < 2.3 ? 99 : t < 2.4 ? 20 : t < 2.5 ? 6 : t < 3.0 ? 0 : t < 3.1 ? 5 : t < hit ? 0 : t < hit + 0.4 ? 0 : t < hit + 0.5 ? 10 : t < hit + 0.6 ? 24 : t < 5.8 ? 99 : t < 5.9 ? 24 : t < 6.0 ? 10 : 0;
			double w = t > hit && t < hit + 0.4 ? ((int)(t * 10) % 2 == 0 ? 6 : -6) : 0;
			double[] p = CthulhuPaint.tip( T[1][0], T[1][1], -1, duck, 0, 0 );
			if (t > 2.3 && t < hit) item( g, wand, p[0] - X, p[1] - 6 - Y, 0 );
			if (t > 1.8) layer( g, ( b, q ) -> CthulhuPaint.stands( b, T[1][0], T[1][1], -1, duck, w, 0, t > hit && t < hit + 0.1 ? 0.35 : 0 ), t );
			//and uses it, a wand fires at him
			if (t > 2.5 && t < 3.0) layer( g, ( b, q ) -> CthulhuPaint.gather( b, p[0] - 6, p[1] - 12, t - 2.5, 0xFFF0A0, 0xFFB030, 0xFF6A20 ), t );
			if (t > 3.0 && t < 3.8) layer( g, ( b, q ) -> CthulhuPaint.beam( b, p[0] - 6, p[1] - 12, 312, 404, t - 3.0, 0.45, 0xFFF0A0, 0xFF8A20, 0xB02A08 ), t );
			if (t > 3.15 && t < 3.9) words( g, "18", x, y - 14 - 10 * ph( t, 3.15, 3.9 ), 0xFF4040, 1 - ph( t, 3.5, 3.9 ) );
			//the quickslots
			for (int i = 0; i < 4; i++){
				int sx = 92 + i * 24, sy = H - 25;
				boolean empty = i == 1 && t > 1.1 && t < 5.3;
				g.setColor( new Color( 0x2B2A25 ) ); g.fillRect( sx, sy, 24, 24 );
				g.setColor( new Color( 0x7B7D73 ) ); g.fillRect( sx + 1, sy + 1, 22, 22 );
				g.setColor( new Color( empty ? 0x3A1D1D : 0x54564E ) ); g.fillRect( sx + 2, sy + 2, 20, 20 );
				if (!empty) item( g, slots[i], sx + 12, sy + 12, 0 );
			}
			if (t >= hit && t < 5.3){ double u = Math.floor( ph( t, hit, 5.3 ) * 8 ) / 8; item( g, wand, mix( p[0], 128 + X, u ) - X, mix( 338, H - 14 + Y, u ) - 26 * Math.sin( u * 3.1416 ) - Y, 0 ); }
		} );
		//three knocks on the glass of the screen
		final double kx = 280, ky = 400;
		final java.util.List<double[]> glass = new java.util.ArrayList<>();
		java.util.Random dice = new java.util.Random( 5 );
		for (int n = 0; n < 11; n++){
			double q = n * 6.283 / 11 + dice.nextDouble() * 0.3, x = kx, y = ky, len = 30 + dice.nextDouble() * 65;
			for (double k = 0; k < len; k += 0.7){
				if ((int)(k / 0.7) % 14 == 13) q += (dice.nextDouble() - 0.5) * 0.9;
				x += Math.cos( q ) * 0.7; y += Math.sin( q ) * 0.7;
				glass.add( new double[]{ x, y, k } );
			}
		}
		for (int ring = 1; ring <= 3; ring++) for (int n = 0; n < 11; n++){
			if (dice.nextDouble() < 0.6) continue;
			double q0 = n * 6.283 / 11, r0 = ring * 14 + dice.nextDouble() * 14, r1 = ring * 14 + dice.nextDouble() * 14;
			for (double u = 0; u < 1; u += 0.03){ double q = q0 + u * 6.283 / 11, r = mix( r0, r1, u ); glass.add( new double[]{ kx + Math.cos( q ) * r, ky + Math.sin( q ) * r, r } ); }
		}
		final java.util.TreeMap<Integer, Integer> under = new java.util.TreeMap<>();
		for (double[] p : glass) under.merge( (int)(p[0] / 16) + 1000 * (int)(p[1] / 16), 1, Integer::sum );
		final java.util.List<int[]> weak = new java.util.ArrayList<>();
		for (Map.Entry<Integer, Integer> e : under.entrySet()){
			int cx = e.getKey() % 1000 * 16 + 8, cy = e.getKey() / 1000 * 16 + 8;
			if (e.getValue() >= 18 && cy > 376 && cx < 344) weak.add( new int[]{ cx, cy } );
		}

		// ---- the end
		final int[] dead = CthulhuArt.DEATH;
		scene( "death", dead.length / 12.0 + 1.5, ( g, t ) -> {
			ground( g, floor );
frame( g, death, dead[Math.min( dead.length - 1, (int)(t * 12) )], 0 );
			for (int k = 0; k < 8; k++){ double go = t - 0.8 - (k * 3 % 8) * 0.25; core( g, k, t, go < 0 ? 0 : Math.floor( go * 10 ) * 5, 0, 0 ); }
			hero( g, hx, hy, 1 );
		} );
	}

	// ---- helpers for the ideas

	static double ease( double u ){ return u * u * (3 - 2 * u); }

	static java.lang.reflect.Method REACH, SPINE, TUBE;

	/** A tentacle from a root to a point, drawn by the game's own tentacle code. */
	static void limb( Graphics2D g, double bx, double by, double tx, double ty, double arch, double thick, double flash, boolean hole ){
		try {
			if (REACH == null) for (java.lang.reflect.Method m : CthulhuPaint.class.getDeclaredMethods()){
				m.setAccessible( true );
				if (m.getName().equals( "reach" )) REACH = m;
				if (m.getName().equals( "spine" )) SPINE = m;
				if (m.getName().equals( "tube" )) TUBE = m;
			}
			Buf b = new Buf( W, H, X, Y );
			Object p = REACH.invoke( null, bx, by, tx, ty, arch );
			TUBE.invoke( null, b, SPINE.invoke( null, bx, by, p, thick ), true, flash, hole ? new double[]{ bx, by - 1, 8, 3 } : null );
			g.drawImage( pic( b ), 0, 0, null );
		} catch (ReflectiveOperationException e){ throw new RuntimeException( e ); }
	}

	static void item( Graphics2D g, int n, double x, double y, double turn ){
		Graphics2D r = (Graphics2D) g.create();
		r.translate( (int) x, (int) y );
		r.rotate( turn );
		r.drawImage( items, -8, -8, 8, 8, n % 16 * 16, n / 16 * 16, n % 16 * 16 + 16, n / 16 * 16 + 16, null );
		r.dispose();
	}

	static void disc( Graphics2D g, double x, double y, double r, int c ){
		g.setColor( new Color( c ) );
		for (int j = (int) -r; j <= r; j++){ int w = (int) Math.sqrt( r * r - j * j ); g.fillRect( (int) x - w, (int) y + j, w * 2 + 1, 1 ); }
	}

	static void glow( Graphics2D g, double x, double y, double r, int c ){
		if (r > 0.5) disc( g, x - X, y - Y, r, c );
	}

	//a cell with its floor torn out
	static void hole( Graphics2D g, int cx, int cy, boolean lip ){
		int x = cx - 8 - X, y = cy - 8 - Y;
		g.setColor( new Color( 0x050305 ) ); g.fillRect( x, y, 16, 16 );
		if (!lip) return;
		for (int i = 0; i < 16; i++){
			int h = 3 + (i * 7 + cx) % 3;
			g.setColor( new Color( 0x4A3A38 ) ); g.fillRect( x + i, y, 1, 1 );
			g.setColor( new Color( 0x2A1F20 ) ); g.fillRect( x + i, y + 1, 1, h );
		}
	}

	//the piece of floor that came out of it
	static void debris( Graphics2D g, double x, double y, double t ){
		if (t < 0 || t > 0.6) return;
		for (int i = 0; i < 12; i++){
			double q = i * 2.399, v = 25 + i * 17 % 30, px = x + Math.cos( q ) * v * t, py = y + Math.sin( q ) * v * t * 0.6 - (60 + i * 13 % 40) * t + 200 * t * t;
			g.setColor( new Color( i % 3 == 0 ? 0x9A8580 : i % 3 == 1 ? 0x6B5652 : 0x3E3030 ) );
			g.fillRect( (int)(px - X), (int)(py - Y), 2 + i % 2, 2 );
		}
	}

	//everything black but a circle
	static void iris( Graphics2D g, double x, double y, double r ){
		java.awt.geom.Area a = new java.awt.geom.Area( new java.awt.Rectangle( 0, 0, W, H ) );
		a.subtract( new java.awt.geom.Area( new java.awt.geom.Ellipse2D.Double( x - r, y - r, r * 2, r * 2 ) ) );
		g.setColor( Color.BLACK );
		g.fill( a );
	}

	static BufferedImage pic( Buf b ){
		BufferedImage i = new BufferedImage( b.w, b.h, BufferedImage.TYPE_INT_ARGB );
		for (int k = 0; k < b.p.length; k++) i.setRGB( k % b.w, k / b.w, (b.p[k] << 24) | (b.p[k] >>> 8) );
		return i;
	}

	//MISC_CONSUMABLE + n, the start of that row is read from the game's own list
	static int sheetIndex( String name ) throws Exception {
		String s = new String( java.nio.file.Files.readAllBytes( new File( repo + "/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java" ).toPath() ), "UTF-8" );
		java.util.regex.Matcher m = java.util.regex.Pattern.compile( "MISC_CONSUMABLE\\s*=\\s*xy\\((\\d+),\\s*(\\d+)\\)" ).matcher( s );
		java.util.regex.Matcher n = java.util.regex.Pattern.compile( " " + name + "\\s*=\\s*MISC_CONSUMABLE\\s*\\+\\s*(\\d+)" ).matcher( s );
		if (!m.find() || !n.find()) return 0;
		return (Integer.parseInt( m.group( 2 ) ) - 1) * 16 + Integer.parseInt( m.group( 1 ) ) - 1 + Integer.parseInt( n.group( 1 ) );
	}
}
