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
		floor = read( new File( repo + "/scripts/cthulhu-art/floor.png" ) );
		String[] grounds = { "gothic_castle", "diedlands", "spacebase_engineeringdeck" };
		worlds = new BufferedImage[grounds.length];
		for (int w = 0; w < grounds.length; w++){
			BufferedImage from = read( new File( a + "environment/worlds/tiles_" + grounds[w] + ".png" ) );
			worlds[w] = new BufferedImage( 64, 64, BufferedImage.TYPE_INT_ARGB );
			for (int i = 0; i < 16; i++) worlds[w].createGraphics().drawImage( from, i % 4 * 16, i / 4 * 16, i % 4 * 16 + 16, i / 4 * 16 + 16, 0, 0, 16, 16, null );
		}
		font = Font.createFont( Font.TRUETYPE_FONT, new File( a + "fonts/pixel_font.ttf" ) ).deriveFont( 8f );

		final int hx = 248, hy = 424;
		double idle = CthulhuArt.IDLE1.length / 12.0;
		String[][] horde = { { "rat", "16", "15" }, { "gnoll", "12", "15" }, { "crab", "16", "16" } };

		// ---- phase 1
		scene( "idle1", idle, ( g, t ) -> { him( g, t, false, 0, 0 ); hero( g, hx, hy, 1 ); } );
		scene( "slam", 3.4, ( g, t ) -> {
			him( g, t, false, 1, 0 );
			if (t < 1.1) for (int[] c : new int[][]{ {264,392}, {248,408}, {248,424}, {232,424}, {264,424}, {248,440} }) mark( g, c[0], c[1], 0xFF3030, t );
			double step = ph( t, 0.55, 0.8 );
			hero( g, mix( hx, hx + 48, step ), hy, 1 );
			arm( g, 0, hx, hy + 2, t, 0.0, Act.REAR, 1.0, Act.WHIP, 1.5, Act.STUCK, 2.7, Act.FREE );
		} );
		scene( "strike", 3.2, ( g, t ) -> {
			him( g, t, false, 1, t > 0.7 && t < 1.1 ? 1.1 - t : 0 );
			double lunge = ph( t, 0.55, 0.65 ) - ph( t, 0.7, 0.85 );
			hero( g, hx + 18 - 8 * lunge, hy, 1 );
			arm( g, 0, hx, hy + 2, t + 1.2, 0.0, Act.REAR, 0.6, Act.WHIP, 1.0, Act.STUCK, 1.9, Act.HURT );
			if (t > 0.7) words( g, "60", 328, 262 - 14 * ph( t, 0.7, 1.7 ), 0xFF4040, 1 - ph( t, 1.4, 1.8 ) );
		} );
		scene( "summon", 2.4, ( g, t ) -> {
			him( g, t, false, 0, 0 );
			hero( g, 312, 440, 1 );
			int[][] at = { { 232, 424 }, { 392, 424 }, { 264, 456 } };
			for (int i = 0; i < 3; i++) mob( g, horde[i][0], Integer.parseInt( horde[i][1] ), Integer.parseInt( horde[i][2] ), at[i][0], at[i][1], (float) ph( t, 0.3 + i * 0.4, 0.7 + i * 0.4 ) );
		} );
		scene( "gaze", 4.0, ( g, t ) -> {
			him( g, t, false, 0, 0 );
			boolean inv = t > 0.4 && t < 3.3;
			double x = 248 + 160 * ph( t, 1.2, 2.8 ), y = 424 + 16 * Math.sin( ph( t, 1.2, 2.8 ) * 3.14 );
			double q = ph( t - 0.08, 1.2, 2.8 );
			hero( g, x, y, inv ? 0.4f : 1 );
			gaze( g, 248 + 160 * q, 424 + 16 * Math.sin( q * 3.14 ), t - 0.4, 2.9, false );
		} );

		// ---- phase 2
		scene( "roar", 2.4, ( g, t ) -> {
			ground( g, t < 0.25 ? floor : worlds[0] );
			body( g, t, false, 255, t < 1.3 ? 1.3 - t : 0 );
			hero( g, 312, 440, 1 );
			int[][] at = { { 232, 424 }, { 392, 424 }, { 264, 456 } };
			String[][] to = { { "crab", "16", "16" }, { "rat", "16", "15" }, { "gnoll", "12", "15" } };
			for (int i = 0; i < 3; i++){ String[] m = t < 0.8 ? horde[i] : to[i]; mob( g, m[0], Integer.parseInt( m[1] ), Integer.parseInt( m[2] ), at[i][0], at[i][1], 1 ); }
			for (int k = 0; k < 8; k++) arm( g, k, 0, 0, t, 0.0, Act.LASH );
			flash( g, 0x3A0E5A, 0.5 - t * 2 );
			if (t < 1.5) layer( g, ( b, q ) -> CthulhuPaint.roar( b, EX, CthulhuArt.EYES[1] + 14, q ), t );
		} );
		scene( "slam2", 3.0, ( g, t ) -> {
			him( g, t, false, 1 | 16, 0 );
			if (t < 1.1) for (int[] c : new int[][]{ {264,392}, {248,408}, {248,424}, {216,392}, {232,360}, {216,408}, {200,392} }) mark( g, c[0], c[1], 0xFF3030, t );
			double up = ph( t, 0.5, 0.8 );
			hero( g, mix( 248, 296, up ), 424, 1 );
			arm( g, 4, 216, 394, t, 0.0, Act.REAR, 1.0, Act.WHIP, 1.5, Act.STUCK, 2.4, Act.FREE );
			arm( g, 0, 248, 426, t, 0.0, Act.REAR, 1.16, Act.WHIP, 1.66, Act.STUCK, 2.4, Act.FREE );
		} );
		scene( "mind", 2.2, ( g, t ) -> {
			him( g, t, false, 255, t < 0.5 ? 0.5 - t : 0 );
			hero( g, hx + (t > 0.5 ? 3 * Math.sin( t * 6 ) : 0), hy, 1 );
			for (int k = 0; k < 8; k++) arm( g, k, 0, 0, t, 0.0, Act.STIFF );
			if (t < 1.5) layer( g, ( b, q ) -> CthulhuPaint.mind( b, EX, EY + 6, q ), t );
			if (t > 0.5 && t < 1.9) layer( g, ( b, q ) -> CthulhuPaint.daze( b, hx, hy - 12, q - 0.5 ), t );
		} );
		final int[] icon = new int[2 + 49];
		icon[0] = icon[1] = 7;
		for (int i = 0; i < 49; i++) icon[2 + i] = 0xFF7030FF;
		scene( "bar", 2.4, ( g, t ) -> {
			g.setColor( new Color( 0x17121A ) );
			g.fillRect( 0, 0, W, H );
			double q = t - 0.3;
			int bx = 76, by = 90;
			double cx = bx + 40, cy = by + 21;
			Buf back = new Buf( W, H, 0, 0 ), front = new Buf( W, H, 0, 0 );
			if (q > 0 && q < CthulhuPaint.BAR) CthulhuPaint.bar( back, front, cx, cy, by, by + 30, 5, q, icon );
			int sh = q > 0.62 && q < CthulhuPaint.BAR_BREAK ? (int)(q * 40) % 2 : 0;
			g.drawImage( pic( back ), 0, 0, null );
			g.drawImage( bar, bx + sh, by, bx + sh + 128, by + 30, 0, 16, 128, 46, null );
			g.drawImage( bar, bx + sh + 30, by + 3, bx + sh + 30 + 90, by + 12, 0, 48, 90, 57, null );
			g.drawImage( idle1, bx + sh + 3, by + 3, bx + sh + 27, by + 27, 46, 42, 134, 130, null );
			if (q < CthulhuPaint.BAR_BREAK){ g.setColor( new Color( 0x7030FF ) ); g.fillRect( (int) cx - 3 + sh, (int) cy - 3, 7, 7 ); }
			g.drawImage( pic( front ), 0, 0, null );
		} );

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
			if (t < 1.4) for (int i = 1; i <= 6; i++) mark( g, 328 - i * 16, 344 + i * 16, 0xAA44FF, t );
			hero( g, mix( 232, 296, ph( t, 0.8, 1.15 ) ), 440, 1 );
			if (t < 1.4) layer( g, ( b, q ) -> CthulhuPaint.charge( b, EX, EY, q ), t );
			else if (t < 1.4 + CthulhuPaint.BEAM) layer( g, ( b, q ) -> CthulhuPaint.beam( b, EX, EY, 232, 440, q - 1.4 ), t );
		} );
		scene( "gaze3", 4.0, ( g, t ) -> {
			him( g, t, true, 0, 0 );
			double x = 408 - 160 * ph( t, 1.2, 2.8 ), q = ph( t - 0.08, 1.2, 2.8 );
			hero( g, x, 424, t > 0.4 && t < 3.3 ? 0.4f : 1 );
			gaze( g, 408 - 160 * q, 424, t - 0.4, 2.9, true );
		} );
		scene( "slam3", 3.0, ( g, t ) -> {
			him( g, t, true, 1 | 16 | 2, 0 );
			if (t < 1.1) for (int[] c : new int[][]{ {264,392}, {280,408}, {296,424}, {216,392}, {232,360}, {376,392}, {360,424}, {344,440} }) mark( g, c[0], c[1], 0xFF3030, t );
			hero( g, mix( 296, 312, ph( t, 0.5, 0.8 ) ), mix( 424, 392 + 16, ph( t, 0.5, 0.8 ) ), 1 );
			arm( g, 4, 216, 394, t, 0.0, Act.REAR, 1.0, Act.WHIP, 1.5, Act.STUCK, 2.4, Act.FREE );
			arm( g, 0, 280, 442, t, 0.0, Act.REAR, 1.16, Act.WHIP, 1.66, Act.STUCK, 2.4, Act.FREE );
			arm( g, 1, 344, 442, t, 0.0, Act.REAR, 1.32, Act.WHIP, 1.82, Act.STUCK, 2.4, Act.FREE );
		} );

		final int[][] cells = { { 248, 424 }, { 232, 408 }, { 264, 440 }, { 280, 424 }, { 216, 440 }, { 248, 456 } };
		//war hammer, greataxe, ankh, honeypot, amulet, bomb
		final int[] pics = { 8 * 16 + 1, 8 * 16 + 3, sheetIndex( "ANKH" ), sheetIndex( "HONEYPOT" ), sheetIndex( "AMULET" ), 5 * 16 };
		scene( "loot", 3.0, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			if (t > 0.5 && t < 2.0) for (int[] c : cells) mark( g, c[0], c[1], 0xFF3030, t );
			hero( g, mix( 248, 296, ph( t, 1.1, 1.5 ) ), mix( 424, 408, ph( t, 1.1, 1.5 ) ), 1 );
			arm( g, 4, 248, 424, t, 0.0, Act.THROW );
			for (int i = 0; i < 6; i++){
				double u = ph( t, 1.7 + i * 0.04, 2.1 + i * 0.06 );
				if (u <= 0 || t > 2.6) continue;
				double x = mix( EX, cells[i][0], u ), y = mix( EY, cells[i][1], u );
				Graphics2D r = (Graphics2D) g.create();
				r.translate( x - X, y - Y );
				if (u < 1) r.rotate( t * 14 + i );
				r.drawImage( items, -8, -8, 8, 8, pics[i] % 16 * 16, pics[i] / 16 * 16, pics[i] % 16 * 16 + 16, pics[i] / 16 * 16 + 16, null );
				r.dispose();
			}
		} );
		//three roars, three worlds
		scene( "world", 4.5, ( g, t ) -> {
			int n = (int)(t / 1.5);
			double q = t - n * 1.5;
			ground( g, worlds[q < 0.25 ? (n + 2) % 3 : n] );
			body( g, t, true, 255, q < 1.2 ? 1.2 - q : 0 );
			hero( g, 312, 440, 1 );
			for (int k = 0; k < 8; k++) arm( g, k, 0, 0, q, 0.0, Act.LASH );
			flash( g, 0x3A0E5A, 0.5 - q * 2 );
			layer( g, ( b, z ) -> CthulhuPaint.roar( b, EX, CthulhuArt.EYES[1] + 14, z ), q );
		} );

		// ---- ideas for new attacks, not in the game yet
		final int wand = 13 * 16 + 1;
		final int[] slots = { 5 * 16, wand, sheetIndex( "HONEYPOT" ), sheetIndex( "ANKH" ) };
		scene( "i_steal", 6.0, ( g, t ) -> {
			him( g, t, true, 2, 0 );
			double hit = 3.9, go = ph( t, 3.1, 3.7 );
			double x = mix( 328, 376, go ), y = mix( 408, 392, go );
			hero( g, x + (t > hit - 0.1 && t < hit + 0.05 ? 6 : 0), y, 1 );
			//the quickslots
			for (int i = 0; i < 4; i++){
				int sx = 92 + i * 24, sy = H - 26;
				g.setColor( new Color( 0x2B2A25 ) ); g.fillRect( sx, sy, 24, 24 );
				g.setColor( new Color( 0x7B7D73 ) ); g.fillRect( sx + 1, sy + 1, 22, 22 );
				g.setColor( new Color( i == 1 && t > 1.0 && t < 4.7 ? 0x3A1D1D : 0x54564E ) ); g.fillRect( sx + 2, sy + 2, 20, 20 );
				if (i != 1) item( g, slots[i], sx + 12, sy + 12, 0 );
			}
			double wx = 92 + 24 + 12 + X, wy = H - 14 + Y, ux = 388, uy = 322;
			double in = ease( ph( t, 0.4, 0.8 ) ), back = ease( ph( t, 1.1, 1.6 ) ), away = ease( ph( t, hit + 0.1, hit + 0.6 ) );
			double tipx = mix( mix( 386, wx, in ), ux, back ), tipy = mix( mix( 335, wy, in ), uy, back );
			if (t > 1.7 && t < hit){ tipx += 3 * Math.sin( t * 5 ); tipy += 2 * Math.cos( t * 4 ); }
			double recoil = t > 2.2 && t < 2.5 ? 6 * (1 - ph( t, 2.2, 2.5 )) : 0;
			tipx += recoil; tipy -= recoil;
			if (t > hit){ tipx = mix( tipx, 398, away ) + 5 * Math.sin( t * 40 ) * (1 - away); tipy = mix( tipy, 366, away ); }
			if (away < 1) limb( g, 393, 372, tipx, tipy, 0.6, 5.5, t > hit && t < hit + 0.12 ? 0.8 : 0, true );
			else if (t > 5.2) limb( g, 393, 372, mix( 398, 386, ph( t, 5.2, 5.8 ) ), mix( 364, 335, ph( t, 5.2, 5.8 ) ), 0.6, 5, 0, true );
			double fall = ph( t, hit, 4.7 );
			double ix = t < 0.8 ? wx : mix( tipx, wx, fall ), iy = t < 0.8 ? wy : mix( tipy, wy, fall ) - 40 * Math.sin( fall * Math.PI );
			if (t > hit){ ix = mix( ux, wx, fall ); iy = mix( uy, wy, fall ) - 30 * Math.sin( fall * Math.PI ); }
			item( g, wand, ix - X, iy - Y, t > hit ? fall * 12.566 : 0 );
			//it fires your own wand at you
			if (t > 1.8 && t < 2.2) glow( g, ux - 6, uy - 6, 4 + 6 * ph( t, 1.8, 2.2 ), 0xFFB030 );
			double f = ph( t, 2.2, 2.5 );
			if (f > 0 && f < 1) for (int i = 0; i < 6; i++) glow( g, mix( ux, 328, Math.max( 0, f - i * 0.05 ) ), mix( uy, 408, Math.max( 0, f - i * 0.05 ) ), 7 - i, i < 2 ? 0xFFF0A0 : 0xFF6A20 );
			if (t > 2.5 && t < 3.3){
				for (int i = 0; i < 14; i++){ double q = (t * 1.6 + i * 0.37) % 1; glow( g, x - 6 + i * 5 % 13, y + 4 - q * 16, 2.6 * (1 - q), i % 3 == 0 ? 0xFFE070 : 0xFF6020 ); }
				words( g, "18", x, y - 14 - 10 * ph( t, 2.5, 3.2 ), 0xFF4040, 1 - ph( t, 2.9, 3.3 ) );
			}
		} );
		scene( "i_tiles", 5.2, ( g, t ) -> {
			ground( g, floor );
			int[][] from = { { 232, 408 }, { 408, 408 } }, to = { { 312, 424 }, { 344, 440 } };
			for (int n = 0; n < 2; n++) if (t > n * 2.3 + 0.75) hole( g, from[n][0], from[n][1], true );
			body( g, t, true, 3, 0 );
			for (int n = 0; n < 2; n++){ double q = t - n * 2.3; if (q > 0.9 && q < 2.05) mark( g, to[n][0], to[n][1], 0xFF3030, t ); }
			double s1 = ph( t, 1.5, 1.8 ), s2 = ph( t, 3.8, 4.1 );
			hero( g, mix( mix( 312, 344, s1 ), 312, s2 ), mix( mix( 424, 440, s1 ), 440, s2 ), 1 );
			for (int n = 0; n < 2; n++){
				double q = t - n * 2.3, s = n == 0 ? 1 : -1;
				double rx = T[n][0] - s * 2, ry = 335, ux = T[n][0] + s * 14, uy = 318, cx = from[n][0], cy = from[n][1];
				double in = ease( ph( q, 0.1, 0.4 ) ), up = ease( ph( q, 0.75, 1.15 ) ), fling = ph( q, 1.95, 2.1 ), rest = ease( ph( q, 2.2, 2.7 ) );
				double pry = q > 0.4 && q < 0.75 ? Math.sin( q * 60 ) * 1.5 : 0;
				double tx = mix( mix( rx, cx, in ), ux, up ) + pry, ty = mix( mix( ry, cy, in ), uy, up );
				tx = mix( mix( tx, ux + (to[n][0] - ux) * .35, fling ), rx, rest ); ty = mix( mix( ty, uy + 40, fling ), ry, rest );
				double lx = tx, ly = ty, fly = ph( q, 2.0, 2.25 );
				if (fly > 0){ lx = mix( ux, to[n][0], fly ); ly = mix( uy, to[n][1], fly ); }
				limb( g, T[n][0], T[n][1] + 1, tx, ty, 0.6, 5.5, 0, true );
				if (q > 0.4 && fly < 1) slab( g, from[n], q < 0.75 ? cx + pry : lx, q < 0.75 ? cy - 2 : ly, fly * 9 * s );
				if (fly >= 1) debris( g, to[n][0], to[n][1], q - 2.25 );
				if (q > 0.7) debris( g, cx, cy, q - 0.75 );
			}
		} );
		final BufferedImage flesh = new BufferedImage( 64, 64, BufferedImage.TYPE_INT_ARGB );
		for (int y = 0; y < 64; y++) for (int x = 0; x < 64; x++){
			double n = Math.sin( x * 6.283 / 32 + 2 * Math.sin( y * 6.283 / 64 ) ) + Math.sin( y * 6.283 / 16 + 2 * Math.sin( x * 6.283 / 32 ) );
			int c = Math.abs( n ) < 0.16 ? 0x2A1030 : n > 1.1 ? 0x6A2F4E : n > 0 ? 0x57243F : 0x481C38;
			flesh.setRGB( x, y, 0xFF000000 | c );
		}
		scene( "i_swallow", 7.0, ( g, t ) -> {
			double mx = 328, my = 352;
			if (t < 2.1 || t > 5.2){
				boolean out = t > 5.2;
				him( g, t, true, 1, out ? 6.2 - t : 0 );
				if (t < 0.9) mark( g, 248, 424, 0xAA44FF, t );
				double in = ease( ph( t, 0.7, 1.0 ) ), up = ease( ph( t, 1.1, 1.8 ) );
				double x = mix( 248, mx, up ), y = mix( 424, my, up ) - 20 * Math.sin( up * Math.PI );
				if (out){ double f = ph( t, 5.3, 5.8 ); x = mix( mx, 296, f ); y = mix( my, 440, f ) - 34 * Math.sin( f * Math.PI ); }
				if (t < 1.85 || t > 5.3) hero( g, x, y, 1 );
				double tx = out ? 261 : mix( 261, x, in ), ty = out ? 335 : mix( 335, y + 2, in );
				limb( g, 263, 372, tx, ty, 0.6, 5.5, 0, true );
				if (out){ debris( g, 296, 440, t - 5.8 ); words( g, "150", mx, 268 - 14 * ph( t, 5.3, 6.4 ), 0xFF4040, 1 - ph( t, 6.1, 6.6 ) ); }
				if (t > 1.7 && !out) iris( g, mx - X, my - Y, 230 * (1 - ph( t, 1.75, 2.1 )) );
				if (out) flash( g, 0xFFFFFF, 1 - (t - 5.2) * 4 );
				return;
			}
			//inside his head
			g.setColor( new Color( 0x0C040C ) );
			g.fillRect( 0, 0, W, H );
			double beat = Math.pow( Math.max( 0, Math.sin( t * 5 ) ), 3 ), cx = W / 2.0, cy = H / 2.0 + 4;
			java.awt.Shape room = new java.awt.geom.Ellipse2D.Double( cx - 104 - 2 * beat, cy - 84 - 2 * beat, 208 + 4 * beat, 168 + 4 * beat );
			g.setColor( new Color( 0x8A3F5C ) );
			g.fill( new java.awt.geom.Ellipse2D.Double( cx - 109 - 2 * beat, cy - 92 - 2 * beat, 218 + 4 * beat, 180 + 4 * beat ) );
			g.setColor( new Color( 0x35142C ) );
			g.fill( new java.awt.geom.Ellipse2D.Double( cx - 106 - 2 * beat, cy - 88 - 2 * beat, 212 + 4 * beat, 172 + 4 * beat ) );
			java.awt.Shape clip = g.getClip();
			g.setClip( room );
			for (int y = 0; y < H; y += 64) for (int x = 0; x < W; x += 64) g.drawImage( flesh, x, y, null );
			g.setClip( clip );
			for (int i = 0; i < 9; i++){
				double q = i * 6.283 / 9 + 0.3, r = 0.62 + 0.05 * Math.sin( t * 3 + i * 2 );
				limb( g, X + cx + Math.cos( q ) * 112, Y + cy + Math.sin( q ) * 92, X + cx + Math.cos( q + 0.18 * Math.sin( t * 2 + i ) ) * 112 * r, Y + cy + Math.sin( q + 0.18 * Math.sin( t * 2 + i ) ) * 92 * r, 0.1, 4.5, 0, false );
			}
			//the back of the eye is the thing to hit
			int hits = (t > 3.4 ? 1 : 0) + (t > 3.95 ? 1 : 0) + (t > 4.5 ? 1 : 0);
			double since = t > 4.5 ? t - 4.5 : t > 3.95 ? t - 3.95 : t - 3.4;
			double ex = cx + (hits > 0 && since < 0.2 ? 2 * Math.sin( since * 90 ) : 0), ey = cy - 10, R = 20 + beat;
			boolean white = hits > 0 && since < 0.08;
			limb( g, X + ex, Y + 18, X + ex, Y + ey - 14, 0.2, 7, 0, false );
			disc( g, ex + 2, ey + 5, R + 1, 0x1A0814 ); disc( g, ex, ey, R + 1, 0x1A0814 ); disc( g, ex, ey, R, white ? 0xFFFFFF : 0xB9A98F );
			if (!white){
				disc( g, ex - 2, ey - 2, R - 3, 0xE6DCC0 ); disc( g, ex, ey + 3, 10, 0x5A1C96 ); disc( g, ex, ey + 3, 8, 0xA050F0 );
				g.setColor( new Color( 0x12041C ) ); g.fillRect( (int) ex - 1, (int) ey - 4, 3, 14 );
				g.setColor( new Color( 0xC02838 ) );
				for (int i = 0; i < 6 + hits * 4; i++){ double q = i * 2.4; for (int k = 0; k < 5 + hits; k++) g.fillRect( (int)(ex + Math.cos( q + k * 0.05 ) * (R - 2 - k)), (int)(ey + Math.sin( q + k * 0.05 ) * (R - 2 - k)), 1, 1 ); }
			}
			g.setColor( new Color( 0x1A0814 ) ); g.fillRect( (int) cx - 21, (int) cy - 42, 42, 5 );
			g.setColor( new Color( 0xCC2222 ) ); g.fillRect( (int) cx - 20, (int) cy - 41, 40 * (3 - hits) / 3, 3 );
			double walk = ph( t, 2.5, 3.2 ), jab = hits < 3 || since < 0.2 ? Math.max( Math.max( 1 - Math.abs( t - 3.4 ) * 10, 1 - Math.abs( t - 3.95 ) * 10 ), Math.max( 0, 1 - Math.abs( t - 4.5 ) * 10 ) ) : 0;
			hero( g, X + cx - 6, Y + mix( cy + 62, cy + 24, walk ) - 6 * Math.max( 0, jab ), 1 );
			if (t < 2.5) iris( g, cx, cy, 180 * ph( t, 2.1, 2.5 ) );
			flash( g, 0xFFFFFF, (t - 4.8) * 3 );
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
		scene( "i_glass", 5.4, ( g, t ) -> {
			double[] knock = { 0.7, 1.15, 1.6 };
			int n = 0; double last = 9;
			for (double k : knock) if (t >= k){ n++; last = t - k; }
			double fell = t - 3.2;
			ground( g, floor );
			if (fell > 0) for (int[] c : weak) hole( g, c[0], c[1], weak.stream().noneMatch( o -> o[0] == c[0] && o[1] == c[1] - 16 ) );
			body( g, t, true, 0, 0 );
			if (n == 3 && fell < 0) for (int[] c : weak) mark( g, c[0], c[1], 0xFF3030, t );
			double w = ph( t, 2.1, 2.9 );
			hero( g, mix( 280, 360, w ), mix( 408, 424, w ), 1 );
			if (fell > 0) for (int[] c : weak) debris( g, c[0], c[1], fell );
			//the cracks sit on the screen, over everything
			if (n > 0 && fell < 0) for (double[] p : glass) if (p[2] < n * 32){
				g.setColor( new Color( 0, 0, 0, 120 ) ); g.fillRect( (int)(p[0] - X) + 1, (int)(p[1] - Y) + 1, 1, 1 );
				g.setColor( new Color( 0xDD, 0xF0, 0xFF, 235 ) ); g.fillRect( (int)(p[0] - X), (int)(p[1] - Y), 1, 1 );
			}
			if (last < 0.12) glow( g, kx, ky, 16 - last * 60, 0xFFFFFF );
			//a tentacle right up against the glass, from the bottom corner of the screen
			double near = ease( ph( t, 0.1, 0.45 ) ), off = ease( ph( t, 1.85, 2.4 ) );
			double pull = 0;
			for (double k : knock) if (t < k && t > k - 0.3) pull = Math.sin( ph( t, k - 0.3, k ) * Math.PI );
			if (off < 1) limb( g, 452, 500, mix( mix( 470, kx + 5, near ) + pull * 22, 480, off ), mix( mix( 470, ky + 4, near ) + pull * 12, 490, off ), 0.45, 21, 0, false );
			//and the glass comes down in pieces
			if (fell > 0 && fell < 1.3) for (int i = 0; i < 46; i++){
				double q = i * 2.399, r = 5 + 8.5 * Math.sqrt( i ), vy = 20 + i * 37 % 50;
				double x = kx + Math.cos( q ) * r + Math.cos( q ) * vy * fell * 0.5 - X, y = ky + Math.sin( q ) * r - vy * fell + 190 * fell * fell - Y, s = 3 + i % 4, spin = q + fell * (4 + i % 5);
				int[] xs = new int[3], ys = new int[3];
				for (int k = 0; k < 3; k++){ xs[k] = (int)(x + Math.cos( spin + k * 2.1 ) * s); ys[k] = (int)(y + Math.sin( spin + k * 2.1 ) * s); }
				g.setColor( new Color( 0xC8, 0xE4, 0xF4, (int)(190 * (1 - fell / 1.3)) ) ); g.fillPolygon( xs, ys, 3 );
				g.setColor( new Color( 255, 255, 255, (int)(230 * (1 - fell / 1.3)) ) ); g.drawLine( xs[0], ys[0], xs[1], ys[1] );
			}
		} );

		// ---- the end
		final int[] dead = CthulhuArt.DEATH;
		final String[] names = { "Shattered Pixel Dungeon", "Abyssalnite PD", "Cursed PD", "Devoted PD", "Deep PD", "Greedy PD", "Tower PD" };
		scene( "death", dead.length / 12.0 + 1.5, ( g, t ) -> {
			ground( g, floor );
			frame( g, death, dead[Math.min( dead.length - 1, (int)(t * 12) )], 0 );
			hero( g, hx, hy, 1 );
			for (int i = 0; i < names.length; i++){
				double u = ph( t, i * 0.4, i * 0.4 + 3 );
				if (u > 0 && u < 1) words( g, names[i], EX + (i * 37 % 90 - 45), EY - 60 * u, i == 0 ? 0xFFFFFF : 0xB98AF0, u > 0.6 ? (1 - u) / 0.4 : 1 );
			}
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
	static void slab( Graphics2D g, int[] from, double x, double y, double turn ){
		Graphics2D r = (Graphics2D) g.create();
		r.translate( x - X, y - Y );
		r.rotate( turn );
		int sx = (from[0] - 8) % 64, sy = (from[1] - 8) % 64;
		r.setColor( new Color( 0x120C0D ) ); r.fillRect( -9, -9, 18, 22 );
		r.setColor( new Color( 0x5E4B48 ) ); r.fillRect( -8, 8, 16, 4 );
		r.drawImage( floor, -8, -8, 8, 8, sx, sy, sx + 16, sy + 16, null );
		r.setColor( new Color( 255, 230, 210, 45 ) ); r.fillRect( -8, -8, 16, 16 );
		r.setColor( new Color( 0x8A7470 ) ); r.fillRect( -8, -8, 16, 1 ); r.fillRect( -8, -8, 1, 16 );
		r.dispose();
	}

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
