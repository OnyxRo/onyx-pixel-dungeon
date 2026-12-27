import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuStatus;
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

	static int side( int k ){ return k % 2 == 0 ? 1 : -1; }

	public static void main( String[] args ) throws Exception {
		String d = args[0] + "/core/src/main/assets/sprites/cthulhu/";
		out = new File( args[1] );
		out.mkdirs();
		face = ImageIO.read( new File( d + "idle1.png" ) );
		face3 = ImageIO.read( new File( d + "idle3.png" ) );
		arms = ImageIO.read( new File( d + "arms.png" ) );
		sheet( "rest", 2, new double[]{ 0, 1 }, false, 255, ( b, t ) -> { if (t > 0) for (int k = 0; k < 8; k++) CthulhuPaint.stands( b, T[k][0], T[k][1], side( k ), 0, 0, 0, 0 ); } );
		sheet( "lash", 4, every( .1, .2, 8 ), false, 255, ( b, t ) -> { for (int k = 0; k < 8; k++) CthulhuPaint.wriggles( b, T[k][0], T[k][1], side( k ), 1, t + k * .13 ); CthulhuPaint.roar( b, 328, 340, t ); } );
		sheet( "struck", 5, every( .05, .1, 13 ), false, 0, ( b, t ) -> CthulhuPaint.sinks( b, null, null, 232, 424, 1, t ) );
		sheet( "drag", 4, every( .05, .25, 4 ), false, 0, ( b, t ) -> { CthulhuPaint.drags( b, 232, 424, 1, 1, 0, 1, t ); CthulhuPaint.drags( b, 420, 420, -1, 0, 1, 1, t ); } );
		sheet( "voids", 3, new double[]{ 0, .5, 1 }, false, 0, ( b, t ) -> { CthulhuPaint.voids( b, new int[][]{ {232,424}, {248,424}, {248,440}, {424,424} }, 5 ); for (int k = 0; k < CthulhuPaint.CRACKS; k++) CthulhuPaint.cracking( b, k, 296 + k * 32, 456, t ); } );
		sheet( "gaze", 4, new double[]{ .1, .25, .4, .8 }, false, 0, ( b, t ) -> CthulhuPaint.gaze( b, new double[]{ 270, 312, 300, 230 }, 248, 424, t, 1e9, 0xFFF0B0, 0xFF6A3A, 0xC01818, false ) );
		sheet( "gaze3", 4, new double[]{ .1, .25, .4, .8 }, true, 0, ( b, t ) -> CthulhuPaint.gaze( b, new double[]{ 386, 312, 386, 244 }, 424, 424, t, 1e9, 0xFFFFFF, 0xC070FF, 0x7A20C8, true ) );
		sheet( "beam", 4, new double[]{ .3, .9, 2.03, 2.1, 2.25, 2.45, 2.6, 2.63 }, true, 0, ( b, t ) -> { if (t < 2) CthulhuPaint.charge( b, 328, 308, t ); else CthulhuPaint.beam( b, 328, 308, 232, 440, t - 2, 1, 0xFFFFFF, 0xC070FF, 0x7A20C8 ); } );
		//every status effect he can fire, the tentacle that carries it and its laser
		final CthulhuStatus[] all = CthulhuStatus.values();
		sheet( "status", 6, every( 0, 1, all.length ), false, 1, ( b, t ) -> {
			int[] c = all[(int) t].color;
			CthulhuPaint.TINT = c;
			CthulhuPaint.stands( b, T[0][0], T[0][1], 1, 0, 0, 0, 0 );
			CthulhuPaint.TINT = null;
			CthulhuPaint.vortex( b, 270, 312, .6, c );
			CthulhuPaint.stream( b, 270, 312, 232, 440, .3, c );
		} );
		//round something on the interface, on its way in, holding, squeezing and burst
		sheet( "coil", 4, new double[]{ .25, .5, .75, 1, 1.25, 1.5, 1.75, 2 }, false, 255, ( b, t ) -> CthulhuPaint.coil( b, 488, 450, 300, 430, 11, 11, Math.min( 1, t ), 0, t > 1.4 ? CthulhuStatus.POISON.color : null ) );
		System.out.println( "SUMMARY cthulhu paint saved to " + out );
	}
}
