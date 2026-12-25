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
 *  file attacks are put together here from the game's art the way CthulhuFiles does it. */
public class Showcase {
	static final int X = 188, Y = 232, W = 280, H = 232, FPS = 20;
	static final int[][] T = CthulhuArt.TENTACLES;
	static BufferedImage idle1, idle3, eye, split, death, arms, pit, floor, other, hero, banners, items, bar, wound;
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

	static void grab( Graphics2D g, int k, double tx, double ty, double t ){
		layer( g, ( b, q ) -> {
			Arm a = new Arm( T[k][0], T[k][1] ).aim( EX, EY );
			a.start( Act.GRAB );
			boolean thrown = false;
			for (double n = 0; n < t; n += 1 / 60.0){
				if (n > 1 && !thrown){ thrown = true; a.aim( tx, ty ); a.start( Act.THROW ); }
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

	//where a file attack starts, the path floats up from his head and a tentacle goes in for it
	static void file( Graphics2D g, double t, String path, double tx, double ty ){
		grab( g, tx < EX ? 4 : 5, tx, ty, t );
		words( g, path, EX, EY - 24 - 14 * ph( t, 0, 1.2 ), 0x44FF77, 1 - ph( t, 1.0, 1.4 ) );
	}

	public static void main( String[] v ) throws Exception {
		repo = v[0];
		out = new File( v[1] );
		only = v.length > 2 ? v[2] : null;
		String a = repo + "/core/src/main/assets/", d = a + "sprites/cthulhu/";
		idle1 = read( new File( d + "idle1.png" ) ); idle3 = read( new File( d + "idle3s.png" ) ); eye = read( new File( d + "eye.png" ) );
		split = read( new File( d + "split.png" ) ); death = read( new File( d + "death.png" ) ); arms = read( new File( d + "arms.png" ) );
		pit = read( new File( d + "pit.png" ) ); hero = read( new File( a + "sprites/warrior.png" ) ); wound = read( new File( d + "wound.png" ) );
		banners = read( new File( a + "interfaces/banners.png" ) ); items = read( new File( a + "sprites/items.png" ) ); bar = read( new File( a + "interfaces/boss_hp.png" ) );
		floor = read( new File( repo + "/scripts/cthulhu-art/floor.png" ) );
		BufferedImage caves = read( new File( a + "environment/tiles_caves.png" ) );
		other = new BufferedImage( 64, 64, BufferedImage.TYPE_INT_ARGB );
		for (int i = 0; i < 16; i++) other.createGraphics().drawImage( caves, i % 4 * 16, i / 4 * 16, i % 4 * 16 + 16, i / 4 * 16 + 16, 0, 0, 16, 16, null );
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
			him( g, t, false, 255, t < 1.3 ? 1.3 - t : 0 );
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
		scene( "split", eyes.length / 30.0 + 20 / 12.0 + 1.4, ( g, t ) -> {
			ground( g, floor );
			rest( g, 0, 0 );
			double e = eyes.length / 30.0, s = 20 / 12.0, sh = t < 3 ? 3 - t : 0;
			if (t < e) frame( g, eye, eyes[(int)(t * 30)], sh );
			else if (t < e + s) frame( g, split, Math.min( 19, (int)((t - e) * 12) ), sh );
			else frame( g, idle3, idleRow( t - e - s ), 0 );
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

		// ---- the files
		final int[][] cells = { { 248, 424 }, { 232, 408 }, { 264, 440 }, { 280, 424 }, { 216, 440 }, { 248, 456 } };
		//war hammer, greataxe, ankh, honeypot, amulet, bomb
		final int[] pics = { 8 * 16 + 1, 8 * 16 + 3, sheetIndex( "ANKH" ), sheetIndex( "HONEYPOT" ), sheetIndex( "AMULET" ), 5 * 16 };
		scene( "f_items", 3.0, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			if (t > 0.5 && t < 2.0) for (int[] c : cells) mark( g, c[0], c[1], 0xFF3030, t );
			hero( g, mix( 248, 296, ph( t, 1.1, 1.5 ) ), mix( 424, 408, ph( t, 1.1, 1.5 ) ), 1 );
			file( g, t, "assets/sprites/items.png", 248, 424 );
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
		final String[] lines = { line( "rat" ), line( "crab" ), line( "gnoll" ) };
		scene( "f_strings", 3.0, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			hero( g, hx, hy, 1 );
			file( g, t, "messages/actors/actors.properties", hx, hy );
			for (int i = 0; i < 3; i++){
				double u = ph( t, 1.1 + i * 0.35, 1.65 + i * 0.35 );
				if (u > 0 && u < 1) words( g, lines[i], mix( EX, hx, u ), mix( EY, hy, u ), 0x44FF77, 1 );
			}
		} );
		scene( "f_banner", 3.4, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			if (t > 0.4 && t < 2.2) for (int i = 0; i < 9; i++) mark( g, 232 + i % 3 * 16, 408 + i / 3 * 16, 0xFFCC44, t );
			hero( g, mix( 248, 312, ph( t, 1.0, 1.7 ) ), 424, 1 );
			file( g, t, "assets/interfaces/banners.png", hx, hy );
			if (t > 1.7){
				double p = ph( t, 1.7, 2.2 ), al = 1 - ph( t, 2.3, 2.9 );
				g.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, (float) al ) );
				int w = 58, h = 42, x = 248 - 29 - X, y = (int)(424 - 21 - Y - 140 * (1 - p * p));
				g.drawImage( banners, x, y, x + w, y + h, 0, 0, 139, 100, null );
				g.setComposite( AlphaComposite.SrcOver );
			}
		} );
		scene( "f_crash", 3.0, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			int[][] plus = { { 248, 424 }, { 232, 424 }, { 264, 424 }, { 248, 408 }, { 248, 440 } };
			if (t > 0.4 && t < 1.7) for (int[] c : plus) mark( g, c[0], c[1], 0xB0B0D8, t );
			hero( g, hx, hy, 1 );
			file( g, t, "crashes/crashes.jsonl", hx, hy );
			if (t > 1.7){
				flash( g, 0x404050, 1 - ph( t, 1.7, 2.1 ) );
				words( g, "java.lang.NullPointerException", hx, hy - 14 - 12 * ph( t, 1.7, 2.7 ), 0xFF5555, 1 - ph( t, 2.5, 2.9 ) );
			}
		} );
		scene( "f_seed", 3.0, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			boolean after = t > 1.4;
			hero( g, after ? 392 : hx, after ? 440 : hy, 1 );
			mob( g, after ? "crab" : "rat", 16, after ? 16 : 15, 296, 440, 1 );
			mob( g, after ? "gnoll" : "crab", after ? 12 : 16, after ? 15 : 16, 216, 456, 1 );
			file( g, t, "Dungeon.seed", hx, hy );
			if (after) flash( g, 0x103020, 1.2 - (t - 1.4) * 3 );
		} );
		scene( "f_hero", 3.2, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			hero( g, hx, hy, 1 );
			file( g, t, "actors/hero/Hero.java", hx, hy );
			String[] code = { "hero.defense = 0;", "hero.STR -= 3;", "hero.luck = -1;" };
			for (int i = 0; i < 3; i++){ double s = 1.1 + i * 0.6; if (t > s && t < s + 0.6) words( g, code[i], hx, hy - 12 - 10 * ph( t, s, s + 0.6 ), 0x44FF77, 1 - ph( t, s + 0.45, s + 0.6 ) ); }
		} );
		scene( "f_bestiary", 3.0, ( g, t ) -> {
			him( g, t, true, 16, 0 );
			hero( g, 296, 440, 1 );
			int[][] at = { { 248, 424 }, { 344, 440 }, { 264, 456 } };
			for (int i = 0; i < 3; i++) mob( g, horde[i][0], Integer.parseInt( horde[i][1] ), Integer.parseInt( horde[i][2] ), at[i][0], at[i][1], (float) ph( t, 1.2 + i * 0.2, 1.6 + i * 0.2 ) );
			file( g, t, "actors/mobs/ModRoster.java", hx, hy );
		} );
		scene( "f_world", 3.2, ( g, t ) -> {
			ground( g, t > 1.2 ? other : floor );
			body( g, t, true, 16, 0 );
			hero( g, 296, 440, 1 );
			if (t > 1.4) mob( g, "crab", 16, 16, 248, 440, (float) ph( t, 1.4, 1.8 ) );
			if (t > 1.6) mob( g, "gnoll", 12, 15, 360, 440, (float) ph( t, 1.6, 2.0 ) );
			file( g, t, "levels/WorldShuffle.java", hx, hy );
			if (t > 1.2) flash( g, 0x202040, 1.2 - (t - 1.2) * 3 );
		} );
		scene( "f_save", 3.4, ( g, t ) -> {
			him( g, t, true, 16, t > 1.3 && t < 1.9 ? 1.9 - t : 0 );
			hero( g, hx, hy, 1 );
			file( g, t, "saves/game1.dat", hx, hy );
			if (t > 1.3) words( g, "Permission denied", EX, EY - 28 - 8 * ph( t, 1.3, 2.4 ), 0xFF5555, 1 - ph( t, 2.9, 3.3 ) );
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
				if (u > 0 && u < 1) words( g, names[i], EX + (i * 37 % 90 - 45), EY - 60 * u, i == 0 ? 0xFFFFFF : 0x44FF77, u > 0.6 ? (1 - u) / 0.4 : 1 );
			}
		} );
	}

	static BufferedImage pic( Buf b ){
		BufferedImage i = new BufferedImage( b.w, b.h, BufferedImage.TYPE_INT_ARGB );
		for (int k = 0; k < b.p.length; k++) i.setRGB( k % b.w, k / b.w, (b.p[k] << 24) | (b.p[k] >>> 8) );
		return i;
	}

	//the first sentence of a monster's description, cut the way the game cuts it
	static String line( String mob ) throws Exception {
		for (String s : java.nio.file.Files.readAllLines( new File( repo + "/core/src/main/assets/messages/actors/actors.properties" ).toPath() )) if (s.startsWith( "actors.mobs." + mob + ".desc=" )){
			s = s.substring( s.indexOf( '=' ) + 1 );
			int dot = s.indexOf( '.' );
			if (dot > 0) s = s.substring( 0, dot + 1 );
			return "\"" + (s.length() > 46 ? s.substring( 0, 44 ) + "..." : s) + "\"";
		}
		return "";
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
