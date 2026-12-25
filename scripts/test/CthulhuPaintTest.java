import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint.Arm;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint.Buf;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Saves Cthulhu's drawn attacks as contact sheets, no game needed. CthulhuPaintTest <repo> <out folder> */
public class CthulhuPaintTest {
	static final int X = 178, Y = 200, W = 300, H = 270;
	static BufferedImage face, arms, face3;
	static File out;
	static final int[][] T = {{263,371},{393,371},{303,282},{353,282},{248,337},{408,337},{263,303},{393,303}};

	interface Paint { void at( Buf b, double t ); }

	static BufferedImage img( Buf b ){
		BufferedImage i = new BufferedImage( b.w, b.h, BufferedImage.TYPE_INT_ARGB );
		for (int k = 0; k < b.p.length; k++) i.setRGB( k % b.w, k / b.w, (b.p[k] << 24) | (b.p[k] >>> 8) );
		return i;
	}

	static void sheet( String name, int cols, double[] times, boolean third, int skip, Paint p ) throws Exception {
		int rows = (times.length + cols - 1) / cols;
		BufferedImage o = new BufferedImage( cols * W, rows * H, BufferedImage.TYPE_INT_RGB );
		Graphics2D g = o.createGraphics();
		for (int n = 0; n < times.length; n++){
			int x = n % cols * W, y = n / cols * H;
			g.setClip( x, y, W, H );
			for (int j = 0; j < H; j += 16) for (int i = 0; i < W; i += 16){
				g.setColor( new java.awt.Color( ((i + j) / 16 & 1) == 0 ? 0x3A2F3C : 0x342A37 ) );
				g.fillRect( x + i, y + j, 16, 16 );
			}
			BufferedImage f = third ? face3 : face;
			g.drawImage( f, x + 238 - X, y + 245 - Y, x + 238 - X + 181, y + 245 - Y + 163, 0, 0, 181, 163, null );
			for (int k = 0; k < 8; k++) if ((skip >> k & 1) == 0) g.drawImage( arms, x + T[k][0] - 20 - X, y + T[k][1] - 39 - Y, x + T[k][0] + 20 - X, y + T[k][1] + 7 - Y, k * 40, 0, k * 40 + 40, 46, null );
			Buf b = new Buf( W, H, X, Y );
			p.at( b, times[n] );
			g.drawImage( img( b ), x, y, null );
		}
		ImageIO.write( o, "png", new File( out, name + ".png" ) );
	}

	static double[] every( double from, double step, int n ){
		double[] t = new double[n];
		for (int i = 0; i < n; i++) t[i] = from + step * i;
		return t;
	}

	//runs an arm through a list of acts and paints it at a time
	static Paint arm( final int k, final double tx, final double ty, final Object... script ){
		return ( b, t ) -> {
			Arm a = new Arm( T[k][0], T[k][1] ).aim( tx, ty );
			double now = 0;
			int s = 0;
			for (; now <= t; now += 1 / 60.0){
				while (s < script.length && now >= (Double) script[s]){ a.start( (Arm.Act) script[s + 1] ); s += 2; }
				a.tick( 1 / 60.0 );
			}
			a.paint( b );
		};
	}

	public static void main( String[] args ) throws Exception {
		String d = args[0] + "/core/src/main/assets/sprites/cthulhu/";
		out = new File( args[1] );
		out.mkdirs();
		face = ImageIO.read( new File( d + "idle1.png" ) );
		face3 = ImageIO.read( new File( d + "idle3s.png" ) );
		arms = ImageIO.read( new File( d + "arms.png" ) );
		sheet( "rest", 2, new double[]{ 0, 1 }, false, 255, ( b, t ) -> { if (t > 0) for (int k = 0; k < 8; k++){ Arm a = new Arm( T[k][0], T[k][1] ); a.tick( 0.5 ); a.paint( b ); } } );
		sheet( "slam", 5, new double[]{ .1, .25, .5, 1.04, 1.1, 1.14, 1.18, 1.22, 1.27, 1.4, 1.6, 1.9, 2.05, 2.2, 2.45 }, false, 1, arm( 0, 216, 440, 0.0, Arm.Act.REAR, 1.0, Arm.Act.WHIP, 1.5, Arm.Act.STUCK, 2.0, Arm.Act.FREE ) );
		sheet( "wound", 5, new double[]{ 1.45, 1.55, 1.6, 1.7, 1.8, 1.95, 2.1, 2.3, 2.7, 3.0 }, false, 32, arm( 5, 456, 360, 0.0, Arm.Act.REAR, 0.6, Arm.Act.WHIP, 1.0, Arm.Act.STUCK, 1.5, Arm.Act.HURT ) );
		sheet( "aims", 4, every( 0, 1, 8 ), false, 0, ( b, t ) -> { int k = (int) t; double[][] g = {{232,424},{376,440},{312,216},{440,232},{200,392},{456,344},{200,280},{456,280}}; arm( k, g[k][0], g[k][1], 0.0, Arm.Act.REAR, .5, Arm.Act.WHIP, 1.0, Arm.Act.STUCK ).at( b, 1.3 ); } );
		sheet( "lash", 4, every( .1, .2, 8 ), false, 255, ( b, t ) -> { for (int k = 0; k < 8; k++) arm( k, 0, 0, 0.0, Arm.Act.LASH ).at( b, t ); CthulhuPaint.roar( b, 328, 340, t ); } );
		sheet( "mind", 4, every( .1, .18, 8 ), false, 255, ( b, t ) -> { for (int k = 0; k < 8; k++) arm( k, 0, 0, 0.0, Arm.Act.STIFF ).at( b, t ); CthulhuPaint.mind( b, 328, 310, t ); CthulhuPaint.daze( b, 264, 420, Math.max( 0, t - .4 ) ); } );
		sheet( "grab", 4, new double[]{ .1, .2, .35, .55, .7, .9, 1.08, 1.4 }, true, 2, ( b, t ) -> { Arm a = new Arm( T[5][0], T[5][1] ).aim( 330, 305 ); a.start( Arm.Act.GRAB ); boolean thrown = false; for (double n = 0; n < t; n += 1 / 60.0){ if (n > 1 && !thrown){ thrown = true; a.aim( 430, 430 ); a.start( Arm.Act.THROW ); } a.tick( 1 / 60.0 ); } a.paint( b ); } );
		sheet( "gaze", 4, new double[]{ .1, .25, .4, .8 }, false, 0, ( b, t ) -> CthulhuPaint.gaze( b, new double[]{ 316.5, 325, 340.5, 325 }, 248, 424, t, 0xFFF0B0, 0xFF6A3A, 0xC01818 ) );
		sheet( "gaze3", 4, new double[]{ .1, .25, .4, .8 }, true, 0, ( b, t ) -> CthulhuPaint.gaze( b, new double[]{ 328, 308 }, 424, 424, t, 0xFFFFFF, 0xC070FF, 0x7A20C8 ) );
		sheet( "beam", 4, new double[]{ .3, .9, 2.03, 2.1, 2.25, 2.45, 2.6, 2.75 }, true, 0, ( b, t ) -> { if (t < 2) CthulhuPaint.charge( b, 328, 308, t ); else CthulhuPaint.beam( b, 328, 308, 232, 440, t - 2 ); } );
		//the health bar at both sizes, drawn at four times
		BufferedImage bar = ImageIO.read( new File( args[0] + "/core/src/main/assets/interfaces/boss_hp.png" ) );
		int[] icon = new int[2 + 49];
		icon[0] = icon[1] = 7;
		for (int i = 0; i < 49; i++) icon[2 + i] = 0xFF7030FF;
		BufferedImage o = new BufferedImage( 6 * 320, 2 * 260, BufferedImage.TYPE_INT_RGB );
		Graphics2D g = o.createGraphics();
		double[] ts = { .25, .5, .9, 1.1, 1.25, 1.45 };
		for (int n = 0; n < 12; n++){
			boolean big = n >= 6;
			int bw = big ? 128 : 64, bh = big ? 30 : 16, bx = 14, by = 30;
			Buf back = new Buf( 160, 130, 0, 0 ), front = new Buf( 160, 130, 0, 0 );
			double cx = bx + (big ? 40 : 19), cy = by + (big ? 21 : 11);
			CthulhuPaint.bar( back, front, cx, cy, by, by + bh, big ? 5 : 3, ts[n % 6], icon );
			BufferedImage l = new BufferedImage( 160, 130, BufferedImage.TYPE_INT_ARGB );
			Graphics2D q = l.createGraphics();
			q.drawImage( img( back ), 0, 0, null );
			q.drawImage( bar, bx, by, bx + bw, by + bh, 0, big ? 16 : 0, bw, (big ? 16 : 0) + bh, null );
			if (ts[n % 6] < CthulhuPaint.BAR_BREAK){ q.setColor( java.awt.Color.ORANGE ); q.fillRect( (int) cx - 3, (int) cy - 3, 7, 7 ); }
			q.drawImage( img( front ), 0, 0, null );
			g.drawImage( l, n % 6 * 320, n / 6 * 260, 320, 260, null );
		}
		ImageIO.write( o, "png", new File( out, "bar.png" ) );
		System.out.println( "SUMMARY cthulhu paint saved to " + out );
	}
}
