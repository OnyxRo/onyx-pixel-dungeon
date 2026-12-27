package com.shatteredpixel.shatteredpixeldungeon.sprites;

import java.util.ArrayList;
import java.util.Arrays;

//Draws Cthulhu's attacks pixel by pixel while the fight runs, so a tentacle can reach for any cell of the arena.
//Nothing in here touches the graphics card, scripts/test/CthulhuPaintTest.java saves every animation as a picture.
//The tentacle's colours and shading are the ones of his resting tentacles (art-for-design/cthulhu-animations).
public class CthulhuPaint {

	private static final int OUTLINE = 0x0C1B0E, SUCKER = 0xB3CC98;
	private static final int[] SKIN = { 0x88B06A, 0x5B864A, 0x3D6136, 0x27422A };
	private static final int[] ROCK = { 0x5D5560, 0x463F49, 0x322C35, 0x221E25 };
	private static final int DUST = 0x84767A;
	private static final int[] BAYER = { 0,8,2,10, 12,4,14,6, 3,11,1,9, 15,7,13,5 };

	//a picture in memory, addressed in world pixels from its own corner
	public static class Buf {
		public final int w, h;
		public final double ox, oy;
		public final int[] p; //rgba

		public Buf( int w, int h, double ox, double oy ){
			this.w = w; this.h = h; this.ox = ox; this.oy = oy;
			p = new int[w * h];
		}

		public void clear(){
			Arrays.fill( p, 0 );
		}

		public void px( double wx, double wy, int rgb, int a ){
			int x = (int) Math.floor( wx - ox ), y = (int) Math.floor( wy - oy );
			if (x < 0 || y < 0 || x >= w || y >= h || a <= 0) return;
			int i = y * w + x, old = p[i], oa = old & 255;
			if (a >= 255 || oa == 0){
				p[i] = (rgb << 8) | Math.min( 255, a );
				return;
			}
			int na = a + oa * (255 - a) / 255;
			int r = mix( old >>> 24, rgb >> 16 & 255, a, na ), g = mix( old >> 16 & 255, rgb >> 8 & 255, a, na ), b = mix( old >> 8 & 255, rgb & 255, a, na );
			p[i] = (r << 24) | (g << 16) | (b << 8) | na;
		}

		private static int mix( int o, int n, int a, int na ){
			return Math.max( 0, Math.min( 255, (n * a + o * (na - a)) / na ) );
		}

		//alpha as a dither pattern, the way old games drew light
		public void dither( double wx, double wy, int rgb, double k, int a ){
			int x = (int) Math.floor( wx - ox ), y = (int) Math.floor( wy - oy );
			if (k * 16 > BAYER[(y & 3) * 4 + (x & 3)] + 0.5) px( wx, wy, rgb, a );
		}
	}

	static double hash( double a, double b ){
		double s = Math.sin( a * 127.1 + b * 311.7 ) * 43758.5453;
		return s - Math.floor( s );
	}
	static double cl( double v ){ return v < 0 ? 0 : v > 1 ? 1 : v; }
	static double ph( double t, double a, double b ){ return cl( (t - a) / (b - a) ); }
	static double ease( double u ){ return u * u * (3 - 2 * u); }
	static double lerp( double a, double b, double u ){ return a + (b - a) * u; }
	private static int light( int c, double k ){
		int r = (int) lerp( c >> 16 & 255, 255, k ), g = (int) lerp( c >> 8 & 255, 255, k ), b = (int) lerp( c & 255, 255, k );
		return r << 16 | g << 8 | b;
	}
	private static int dark( int c, double k ){
		return (int)((c >> 16 & 255) * k) << 16 | (int)((c >> 8 & 255) * k) << 8 | (int)((c & 255) * k);
	}

	// ---- tentacles

	/** One shape of a tentacle, the way it points along its length (0 is up, positive to the right) and how long it is. */
	public static class Pose {
		public final double[] a = new double[6];
		public double len;

		public Pose( double len, double... angles ){
			this.len = len;
			for (int i = 0; i < 6; i++) a[i] = angles[i];
		}

		static Pose mix( Pose x, Pose y, double u ){
			Pose p = new Pose( lerp( x.len, y.len, u ), x.a );
			for (int i = 0; i < 6; i++) p.a[i] = lerp( x.a[i], y.a[i], u );
			return p;
		}
	}

	//the points of a tentacle, x, y, radius and distance from its root
	static ArrayList<double[]> spine( double bx, double by, Pose p, double thick ){
		ArrayList<double[]> pts = new ArrayList<>();
		double x = bx, y = by, st = 0.5;
		for (double s = 0; s <= p.len; s += st){
			double f = s / p.len * 5;
			int i = Math.min( 4, (int) f );
			double a = lerp( p.a[i], p.a[i + 1], ease( f - i ) );
			x += Math.sin( a ) * st;
			y -= Math.cos( a ) * st;
			//thick at the root, a blunt tip
			double q = s / p.len;
			pts.add( new double[]{ x, y, thick * (1 - 0.58 * q), s } );
		}
		return pts;
	}

	/** A pose that ends exactly on a point, rising a little out of its hole and then lying along the floor. */
	static Pose reach( double bx, double by, double tx, double ty, double arch ){
		double th = Math.atan2( tx - bx, -(ty - by) ), len = Math.max( 12, Math.hypot( tx - bx, ty - by ) );
		Pose p = null;
		double turn = th;
		for (int n = 0; n < 14; n++){
			p = new Pose( len, turn * (1 - arch), turn * (1 - arch * 0.4), turn, turn, turn * (1 + arch * 0.12), turn * (1 + arch * 0.2) );
			ArrayList<double[]> s = spine( bx, by, p, 5 );
			double[] e = s.get( s.size() - 1 );
			double got = Math.atan2( e[0] - bx, -(e[1] - by) ), want = th;
			double d = want - got;
			while (d > Math.PI) d -= 2 * Math.PI;
			while (d < -Math.PI) d += 2 * Math.PI;
			turn += d * 0.8;
			len *= Math.hypot( tx - bx, ty - by ) / Math.max( 1, Math.hypot( e[0] - bx, e[1] - by ) );
			len = Math.min( len, 260 );
		}
		return p;
	}

	//hole is the edge of the pit the tentacle comes out of, x, y, half width, half height, or null
	static void tube( Buf b, ArrayList<double[]> pts, boolean shadow, double flash, double[] hole ){
		if (pts.isEmpty()) return;
		if (shadow){
			boolean[] m = new boolean[b.w * b.h];
			for (int k = 0; k < pts.size(); k += 2){
				double[] q = pts.get( k );
				int R = (int) Math.ceil( q[2] );
				for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
					if (i * i + j * j > q[2] * q[2]) continue;
					int x = (int) Math.floor( q[0] + i + 2 - b.ox ), y = (int) Math.floor( q[1] + j + 3 - b.oy );
					if (x >= 0 && y >= 0 && x < b.w && y < b.h && !m[y * b.w + x] && !under( hole, x + b.ox, y + b.oy )){
						m[y * b.w + x] = true;
						b.px( x + b.ox, y + b.oy, 0, 115 );
					}
				}
			}
		}
		int out = light( OUTLINE, flash );
		for (double[] q : pts){
			double r = q[2] + 1;
			int R = (int) Math.ceil( r );
			for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
				if (i * i + j * j <= r * r && !under( hole, q[0] + i, q[1] + j )) b.px( q[0] + i, q[1] + j, out, 255 );
			}
		}
		for (int k = 0; k < pts.size(); k++){
			double[] q = pts.get( k ), a = pts.get( Math.max( 0, k - 1 ) ), c = pts.get( Math.min( pts.size() - 1, k + 1 ) );
			double dx = c[0] - a[0], dy = c[1] - a[1], l = Math.hypot( dx, dy );
			if (l == 0) l = 1;
			double nx = -dy / l, ny = dx / l, r = q[2];
			int R = (int) Math.ceil( r );
			//it comes up out of the dark
			double deep = hole == null ? 1 : lerp( 0.25, 1, cl( q[3] / 9 ) );
			for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
				if (i * i + j * j > r * r || under( hole, q[0] + i, q[1] + j )) continue;
				double u = Math.max( -1, Math.min( 1, (i * nx + j * ny) / r ) ), nz = Math.sqrt( 1 - u * u );
				double v = nx * u * -0.6 + ny * u * -0.65 + nz * 0.45;
				int tn = v > .62 ? 0 : v > .3 ? 1 : v > .02 ? 2 : 3;
				b.px( q[0] + i, q[1] + j, light( dark( SKIN[tn], deep ), flash ), 255 );
			}
		}
		//the suckers last, a row down one side like his resting tentacles have
		for (int k = 6; k < pts.size() - 4; k += 8){
			double[] q = pts.get( k ), a = pts.get( k - 1 ), c = pts.get( k + 1 );
			double dx = c[0] - a[0], dy = c[1] - a[1], l = Math.max( 0.01, Math.hypot( dx, dy ) ), r = q[2];
			double sx = q[0] - dy / l * r * 0.62, sy = q[1] + dx / l * r * 0.62;
			if (under( hole, sx + 1, sy + 1 )) continue;
			double deep = hole == null ? 1 : lerp( 0.25, 1, cl( q[3] / 9 ) );
			int s = light( dark( SUCKER, deep ), flash );
			b.px( sx, sy, s, 255 );
			if (r > 2.4) b.px( sx + 1, sy, s, 255 );
			if (r > 3.4){ b.px( sx, sy + 1, s, 255 ); b.px( sx + 1, sy + 1, light( dark( SKIN[3], deep ), flash ), 255 ); }
		}
	}

	private static boolean under( double[] h, double x, double y ){
		if (h == null) return false;
		double nx = (x - h[0]) / h[2];
		if (Math.abs( nx ) > 1) return Math.abs( nx ) < 1.5 && y > h[1] + 1;
		return y > h[1] + h[3] * Math.sqrt( 1 - nx * nx );
	}

	//a grey streak where the tentacle just was
	private static void smear( Buf b, ArrayList<double[]> pts, int a ){
		for (int k = pts.size() / 3; k < pts.size(); k++){
			double[] q = pts.get( k );
			double r = q[2] * 0.8;
			int R = (int) Math.ceil( r );
			for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++)
				if (i * i + j * j <= r * r) b.dither( q[0] + i, q[1] + j, SKIN[0], 0.45, a );
		}
	}


	// ---- the tentacle the way arms.png draws it, five flat colours, one outline, the light on the left

	private static final int STEP = 10; //pictures a second, he moves in steps like every other sprite

	//a curve through points, as x, y and distance from its root
	static ArrayList<double[]> curve( double bx, double by, double[][] p, double part ){
		ArrayList<double[]> out = new ArrayList<>();
		double s = 0, ox = 0, oy = 0;
		for (int i = 0; i + 1 < p.length; i++){
			double[] a = p[Math.max( 0, i - 1 )], c = p[i], d = p[i + 1], e = p[Math.min( p.length - 1, i + 2 )];
			int n = (int) Math.max( 4, Math.hypot( d[0] - c[0], d[1] - c[1] ) * 5 );
			for (int k = 0; k < n; k++){
				double u = k / (double) n, u2 = u * u, u3 = u2 * u;
				double x = 0.5 * (2 * c[0] + (d[0] - a[0]) * u + (2 * a[0] - 5 * c[0] + 4 * d[0] - e[0]) * u2 + (3 * c[0] - a[0] - 3 * d[0] + e[0]) * u3);
				double y = 0.5 * (2 * c[1] + (d[1] - a[1]) * u + (2 * a[1] - 5 * c[1] + 4 * d[1] - e[1]) * u2 + (3 * c[1] - a[1] - 3 * d[1] + e[1]) * u3);
				if (!out.isEmpty()) s += Math.hypot( x - ox, y - oy );
				out.add( new double[]{ bx + x, by + y, 0, s } );
				ox = x; oy = y;
			}
		}
		if (part < 1) while (out.size() > 8 && out.get( out.size() - 1 )[3] > s * part) out.remove( out.size() - 1 );
		return out;
	}

	/** A tentacle filled with something, from the root up to part of its length, or from the tip down when below 0. */
	public static int[] TINT = null;
	public static double FILL = 0, THICK = 0;
	public static int[] UNDER = null;
	public static int EDGE = -1;
	public static final int[] POISON = { 0xC79BFF, 0x9A5BE8, 0x6A32B0, 0x44207A, 0xE8D4FF, 0x1C0A36 };
	public static final int[] FIRE = { 0xFFC060, 0xF5812A, 0xC04A14, 0x7E280C, 0xFFE9B0, 0x300C04 };
	public static final int[] FROST = { 0xC8F0FF, 0x86C8F0, 0x4A8CC8, 0x2C5A92, 0xFFFFFF, 0x0C1C34 };

	public static final int[] PARALYSIS = { 0xFFF6A0, 0xF0D040, 0xB89018, 0x705408, 0xFFFFFF, 0x2A1E02 };
	public static final int[] BLEEDING = { 0xFF9A8A, 0xE04038, 0xA01C20, 0x5E0C14, 0xFFD8D0, 0x240408 };
	public static final int[] OOZE = { 0xE4FF70, 0xA8E020, 0x6A9A10, 0x3C5C08, 0xFBFFD0, 0x141E02 };
	public static final int[] BLINDNESS = { 0x8A86A0, 0x5A5670, 0x3A3650, 0x221F34, 0xC8C4E0, 0x08070E };
	public static final int[] CHARM = { 0xFFC0E8, 0xF078C0, 0xB04088, 0x682050, 0xFFFFFF, 0x28081E };

	public static final int[] WEAKNESS = { 0xC8BE96, 0x968A60, 0x645A3C, 0x3C3420, 0xF0E8C8, 0x181408 };
	public static final int[] VULNERABLE = { 0xFFC8A0, 0xE8885A, 0xA8502E, 0x662C16, 0xFFEEDC, 0x281008 };
	public static final int[] HEX = { 0xE090FF, 0xB040D8, 0x742094, 0x44105A, 0xFFD8FF, 0x1C0428 };
	public static final int[] CRIPPLE = { 0xE8D8C8, 0xB8A090, 0x7C6658, 0x4A3A30, 0xFFFFFF, 0x1C1410 };
	public static final int[] SLOW = { 0xA8F0E0, 0x58C0B0, 0x2C8478, 0x184E48, 0xE8FFFA, 0x061C1A };
	public static final int[] VERTIGO = { 0xFFF0A8, 0xA0E070, 0x50A090, 0x34507C, 0xFFFFFF, 0x0C1826 };
	public static final int[] CORROSION = { 0xFFE07A, 0xD8A028, 0x966210, 0x583608, 0xFFF6C8, 0x201202 };
	public static final int[] ROOTS = { 0xC8E08A, 0x86A848, 0x6A5A2C, 0x3E3218, 0xF0FFC8, 0x161004 };

	/** side is the side its suckers are on, 1 right, -1 left. in is the hole its tip has gone down, or null. */
	static void tentacle( Buf b, ArrayList<double[]> pts, int side, double flash, double[] hole, double[] in, double root ){
		int n = pts.size(), w = b.w, h = b.h;
		if (n < 4) return;
		double len = pts.get( n - 1 )[3];
		double[] top = new double[w * h], near = new double[w * h];
		int[] at = new int[w * h];
		Arrays.fill( top, -1 );
		Arrays.fill( near, 1e9 );
		double[] rad = new double[n];
		for (int k = 0; k < n; k++){
			double s = pts.get( k )[3], left = len - s;
			rad[k] = s < 13 ? lerp( 3.8, 2.9, s / 13 ) : len > 44 ? 2.9 : Math.max( 2.6, 2.9 - (s - 13) * 0.02 );
			rad[k] += THICK * (1 - 0.6 * s / len);
			if (in == null && left < 2.6) rad[k] = Math.min( rad[k], 1.1 + left * 0.58 );
		}
		//what lies on top where it crosses itself, then the nearest point of that stretch
		for (int pass = 0; pass < 2; pass++) for (int k = 0; k < n; k++){
			double[] q = pts.get( k );
			for (int y = (int) Math.floor( q[1] - 6 ); y <= q[1] + 6; y++) for (int x = (int) Math.floor( q[0] - 6 ); x <= q[0] + 6; x++){
				int X = (int)(x - b.ox), Y = (int)(y - b.oy);
				if (X < 0 || Y < 0 || X >= w || Y >= h) continue;
				double d = Math.hypot( x + 0.5 - q[0], y + 0.5 - q[1] );
				if (d > rad[k] || (q[3] < root && under( hole, x, y )) || (in != null && len - q[3] < 16 && under( in, x, y ))) continue;
				int i = Y * w + X;
				if (pass == 0) top[i] = Math.max( top[i], q[3] );
				else if (top[i] - q[3] < 8 && d < near[i]){ near[i] = d; at[i] = k; }
			}
		}
		int[] tone = new int[w * h];
		for (int i = 0; i < tone.length; i++){
			if (top[i] < 0) continue;
			int k = at[i];
			double[] q = pts.get( k ), a = pts.get( Math.max( 0, k - 4 ) ), c = pts.get( Math.min( n - 1, k + 4 ) );
			double dx = c[0] - a[0], dy = c[1] - a[1], l = Math.max( 0.01, Math.hypot( dx, dy ) );
			double u = ((i % w + b.ox + 0.5 - q[0]) * -dy / l + (i / w + b.oy + 0.5 - q[1]) * dx / l) / rad[k];
			double v = -(-dy / l * u * 0.8 + dx / l * u * 0.62);
			tone[i] = v > 0.72 ? 1 : v > 0.4 ? 2 : v > 0.1 ? 3 : 4;
		}
		//no pixel stands alone
		for (int pass = 0; pass < 2; pass++){
			int[] old = tone.clone();
			for (int y = 1; y < h - 1; y++) for (int x = 1; x < w - 1; x++){
				int i = y * w + x, t = old[i];
				if (t == 0 || old[i - 1] == t || old[i + 1] == t || old[i - w] == t || old[i + w] == t) continue;
				tone[i] = old[i - w] != 0 ? old[i - w] : old[i + w] != 0 ? old[i + w] : t;
			}
		}
		//the suckers are counted from the tip, so they never slide along it
		for (double back = 3; back < len - 9; back += back == 3 ? 3.5 : 4){
			if (in != null && back < 9) continue;
			int k = n - 1;
			while (k > 0 && len - pts.get( k )[3] < back) k--;
			double[] q = pts.get( k ), a = pts.get( Math.max( 0, k - 4 ) ), c = pts.get( Math.min( n - 1, k + 4 ) );
			double dx = c[0] - a[0], dy = c[1] - a[1], l = Math.max( 0.01, Math.hypot( dx, dy ) );
			int x = (int) Math.floor( q[0] - dy / l * side * 1.5 - b.ox ), y = (int) Math.floor( q[1] + dx / l * side * 1.5 - b.oy );
			int[][] spots = back == 3 ? new int[][]{ {0,0,5} } : new int[][]{ {0,0,5}, {1,0,5}, {1,1,5}, {0,1,3} };
			for (int[] o : spots){
				int X = x + o[0], Y = y + o[1], i = Y * w + X;
				if (X >= 0 && Y >= 0 && X < w && Y < h && tone[i] > 0 && Math.abs( top[i] - q[3] ) < 9) tone[i] = o[2];
			}
		}
		//its shadow on the floor, the outline, then itself
		for (int i = 0; i < tone.length; i++) if (tone[i] > 0){
			int x = i % w + 2, y = i / w + 3;
			if (x < w && y < h && tone[y * w + x] == 0 && b.p[y * w + x] == 0 && !under( hole, x + b.ox, y + b.oy - 3 )) b.p[y * w + x] = 115;
		}
		int out = EDGE >= 0 ? EDGE : light( OUTLINE, flash );
		for (int i = 0; i < tone.length; i++) if (tone[i] > 0){
			int x = i % w, y = i / w;
			for (int d = 0; d < 4; d++){
				int X = x + (d == 0 ? 1 : d == 1 ? -1 : 0), Y = y + (d == 2 ? 1 : d == 3 ? -1 : 0);
				if (X < 0 || Y < 0 || X >= w || Y >= h) continue;
				int j = Y * w + X;
				double wx = X + b.ox, wy = Y + b.oy;
				boolean gone = (top[i] < root && under( hole, wx, wy )) || (in != null && len - top[i] < 16 && under( in, wx, wy ));
				if ((tone[j] == 0 && !gone) || (tone[j] > 0 && top[i] - top[j] > 14)) b.p[j] = out << 8 | 255;
				if (tone[j] > 0 && top[i] - top[j] > 14) tone[j] = -1;
			}
		}
		for (int i = 0; i < tone.length; i++) if (tone[i] > 0){
			boolean full = TINT != null && (FILL >= 0 ? top[i] <= FILL * len : top[i] >= (1 + FILL) * len);
			int c = full ? TINT[tone[i] - 1 == 4 ? 4 : tone[i] - 1] : UNDER != null ? UNDER[tone[i] - 1] : tone[i] == 5 ? SUCKER : SKIN[tone[i] - 1];
			double wy = i / w + b.oy, deep = 0;
			if (hole != null && (root > 900 || top[i] < Math.min( root, 16 ))) deep = cl( (wy - hole[1] + 3) / 6 );
			if (in != null && len - top[i] < 16) deep = Math.max( deep, cl( (wy - in[1] + 5) / 7 ) );
			b.p[i] = light( dark( c, 1 - 0.92 * Math.floor( deep * 6 ) / 6 ), flash ) << 8 | 255;
		}
	}

	// ---- the void under the floor

	/** How many different ways the floor can crack. */
	public static final int CRACKS = 30;

	private static void crack( Buf b, int n, double x, double y, double dx, double dy, int len ){
		//jagged runs of pixels, each one touching the last
		int X = (int) Math.floor( x ), Y = (int) Math.floor( y );
		double ex = 0, ey = 0;
		for (int k = 0; k < len; k++){
			b.px( X, Y, 0, 255 );
			if (k < 3) b.px( X, Y + 1, 0, 255 );
			double bend = (hash( n * 3 + k / 3, len ) - 0.5) * 1.5;
			double sx = dx - dy * bend, sy = dy + dx * bend, m = Math.max( 0.01, Math.max( Math.abs( sx ), Math.abs( sy ) ) );
			ex += sx / m; ey += sy / m;
			int mx = (int) Math.round( ex ), my = (int) Math.round( ey );
			ex -= mx; ey -= my;
			X += mx; Y += my;
		}
	}

	//a long crack looks sloppy, so it keeps two thirds of what shows. inside is how much of it is hidden in the hole
	private static int trim( int len, int inside ){
		int shows = len - inside;
		return shows > 4 ? inside + Math.max( 3, shows * 2 / 3 ) : len;
	}

	/** One of the thirty holes a single broken cell can leave, x and y are the middle of the cell. */
	public static void hole( Buf b, int kind, double x, double y ){
		int s = kind * 7 + 3;
		for (int j = -4; j <= 4; j++){
			double half = 7.6 * Math.sqrt( 1 - j * j / (17.0 + hash( s, 9 ) * 7) );
			int l = (int) Math.round( half + hash( s, j ) * 2.6 - 1.3 ), r = (int) Math.round( half + hash( j, s ) * 2.6 - 1.3 );
			for (int i = -l; i <= r; i++) b.px( x + i, y + j, 0, 255 );
		}
		int n = 4 + (int)(hash( s, 41 ) * 2.99);
		double turn = hash( s, 42 ) * 6.283;
		for (int k = 0; k < n; k++){
			double a = turn + (k + hash( s, k + 50 ) * 0.5) * 6.283 / n, c = Math.cos( a ), d = Math.sin( a );
			int len = (int)((5 + hash( s, k + 60 ) * 9) * (0.6 + 0.4 * Math.abs( c )));
			crack( b, s + k * 11, x + c * 6.5, y + d * 2.6, c, d * 0.75, trim( len, 2 ) );
		}
	}

	/** Broken cells next to each other become one hole. The middle is nothing but black, only the outer edge is torn. */
	public static void voids( Buf b, int[][] cells, int seed ){
		java.util.HashSet<Long> set = new java.util.HashSet<>();
		for (int[] c : cells) set.add( key( Math.floorDiv( c[0], 16 ), Math.floorDiv( c[1], 16 ) ) );
		for (int[] c : cells){
			int cx = Math.floorDiv( c[0], 16 ), cy = Math.floorDiv( c[1], 16 ), s = (int)(hash( cx * 5 + seed, cy * 3 ) * CRACKS) * 7 + 3;
			boolean l = set.contains( key( cx - 1, cy ) ), r = set.contains( key( cx + 1, cy ) ), u = set.contains( key( cx, cy - 1 ) ), d = set.contains( key( cx, cy + 1 ) );
			if (!l && !r && !u && !d){
				hole( b, (s - 3) / 7, cx * 16 + 8, cy * 16 + 8 );
				continue;
			}
			for (int j = 0; j < 16; j++) for (int i = 0; i < 16; i++){
				//the edge wanders by a pixel or two, in runs, and corners are knocked off
				double li = l ? -9 : Math.floor( hash( s, j / 3 ) * 4 ), ri = r ? 99 : 15 - Math.floor( hash( s + 1, j / 3 ) * 4 );
				double ui = u ? -9 : Math.floor( hash( s + 2, i / 3 ) * 4 ), di = d ? 99 : 15 - Math.floor( hash( s + 3, i / 3 ) * 4 );
				if (i < li || i > ri || j < ui || j > di) continue;
				int fromL = l ? 99 : i, fromR = r ? 99 : 15 - i, fromU = u ? 99 : j, fromD = d ? 99 : 15 - j;
				if (Math.min( fromL, fromR ) + Math.min( fromU, fromD ) < 6) continue;
				b.px( cx * 16 + i, cy * 16 + j, 0, 255 );
			}
			boolean[] open = { !l, !r, !u, !d };
			double[][] way = { {-1,0}, {1,0}, {0,-1}, {0,1} };
			for (int e = 0; e < 4; e++) if (open[e]) for (int k = 0; k < (hash( s, e + 20 ) < 0.18 ? 0 : hash( s, e + 20 ) > 0.8 ? 2 : 1); k++){
				double along = k == 0 ? -4 + hash( s, e + 30 ) * 8 : along0( s, e ), lean = (hash( s + k, e + 80 ) - 0.5) * 1.2;
				double dx = way[e][0], dy = way[e][1];
				crack( b, s + e * 13 + k * 5, cx * 16 + 8 + dx * 4 - dy * along, cy * 16 + 8 + dy * 4 + dx * along, dx - dy * lean, dy + dx * lean, trim( 8 + (int)(hash( s + k, e + 90 ) * 8), 4 ) );
			}
		}
	}
	private static double along0( int s, int e ){ return hash( s, e + 30 ) > 0.5 ? -5 : 5; }
	// ---- tentacles that come up through the floor, and the eight round him when they do something

	private static final double[][] STAND = { {-1.5,16}, {-0.5,6}, {0.5,-1}, {2.5,-8}, {4.5,-14}, {5.5,-19}, {5,-24}, {4,-28}, {3,-32}, {2.5,-35} };

	private static double slide( double down ){
		if (down <= 0) return 0;
		for (int i = 1; i < STAND.length; i++) if (STAND[i][1] + down < 0){
			double u = (-down - STAND[i - 1][1]) / (STAND[i][1] - STAND[i - 1][1]);
			return Math.round( lerp( STAND[i - 1][0], STAND[i][0], u ) );
		}
		return 2;
	}

	private static double[][] stand( int side, double down, double leanx, double leany ){
		double[][] p = new double[STAND.length][];
		double slide = slide( down );
		for (int i = 0; i < p.length; i++){
			double k = i / (p.length - 1.0);
			p[i] = new double[]{ (STAND[i][0] - slide) * side + leanx * k * k, STAND[i][1] + down + leany * k * k };
		}
		return p;
	}

	/** A tentacle standing in a hole. down pushes it into the hole, lean moves its tip. */
	public static void stands( Buf b, double x, double y, int side, double down, double leanx, double leany, double flash ){
		if (down > 37) return;
		tentacle( b, curve( x, y + 1, stand( side, down, leanx, leany ), 1 ), side, flash, new double[]{ x, y, 8, 3 }, null, 999 );
	}

	/** Where the tip of one is. */
	public static double[] tip( double x, double y, int side, double down, double leanx, double leany ){
		return new double[]{ x + (2.5 - slide( down )) * side + leanx, y - 33 + down + leany };
	}

	/** The floor gives way under a cell before anything comes out of it, t runs from 0 to 1. */
	public static void cracking( Buf b, int kind, double x, double y, double t ){
		int f = (int)(t * 4), s = kind * 7 + 3;
		if (f < 1) return;
		int n = 4 + (int)(hash( s, 41 ) * 2.99);
		double turn = hash( s, 42 ) * 6.283;
		for (int k = 0; k < n; k++){
			double a = turn + (k + hash( s, k + 50 ) * 0.5) * 6.283 / n;
			crack( b, s + k * 11, x, y, Math.cos( a ), Math.sin( a ) * 0.75, 3 + f * 2 );
		}
	}

	/** It bursts out of the floor at t 0. stay is how long it stands there, 1e9 for good. The hole it made is drawn apart. */
	public static void burst( Buf b, double x, double y, int side, double t, double stay ){
		if (t < 0) return;
		int f = (int)(t * STEP + 0.001);
		double up = f < 1 ? 20 : f < 2 ? -9 : f < 3 ? -4 : 0, end = t - stay;
		if (f >= 4) up = (int)(t / 1.5) % 2 == 0 ? 0 : -1;
		if (end >= 0) up = end < 0.1 ? 5 : end < 0.2 ? 14 : end < 0.3 ? 26 : 99;
		rubble( b, x, y, t, (int) x );
		stands( b, x, y, side, up, 0, 0, 0 );
	}

	/** Light gathering on the tip of a tentacle, in steps. */
	public static void gather( Buf b, double x, double y, double t, int hot, int mid, int deep ){
		orb( b, x, y, Math.min( 5, 2 + Math.floor( t * 8 ) * 0.5 ) + (int)(t * 8) % 2 * 0.7, 6, t, hot, mid, deep );
	}

	private static void orb( Buf b, double x, double y, double r, double reach, double t, int hot, int mid, int deep ){
		double ring = r + 2 + reach * (1 - ((int)(t * 12) % 6) / 6.0);
		int R = (int) Math.ceil( Math.max( r, ring ) + 2 );
		x = Math.floor( x ); y = Math.floor( y );
		for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
			double d = Math.hypot( i, j );
			if (d < r * 0.5) b.px( x + i, y + j, hot, 255 );
			else if (d < r * 0.8) b.px( x + i, y + j, mid, 255 );
			else if (d < r + 0.4) b.px( x + i, y + j, deep, 255 );
			else if (reach > 0 && d >= ring - 0.7 && d < ring + 1) b.px( x + i, y + j, deep, 255 );
		}
	}

	/** A stream of goo, straight and thick, with drops hanging off it. */
	public static void goo( Buf b, double x0, double y0, double x1, double y1, double t, int[] c ){
		int f = (int)(t * 12);
		if (f < 0 || f > 9) return;
		double dx = x1 - x0, dy = y1 - y0, len = Math.max( 1, Math.hypot( dx, dy ) ), head = len * Math.min( 1, (f + 1) / 3.0 ), tail = f < 7 ? 0 : len * (f - 6) / 4.0;
		dx /= len; dy /= len;
		boolean[] in = new boolean[b.w * b.h];
		for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			double px = x + b.ox + 0.5 - x0, py = y + b.oy + 0.5 - y0, s = px * dx + py * dy, v = Math.abs( -px * dy + py * dx );
			double hw = 3.6 + 1.5 * Math.sin( s * 0.28 - f * 1.9 );
			double past = Math.max( tail - s, s - head );
			if (past > 0) v = Math.hypot( v, past * 1.2 );
			in[y * b.w + x] = v < hw;
		}
		for (int n = 0; n < len / 18; n++){
			double s = 12 + n * 18, hang = 3 + ((f + n * 2) % 5) * 1.6;
			if (s > head - 4 || s < tail + 4) continue;
			for (double k = 0; k < hang + 3; k += 0.5) disc( b, in, x0 + dx * s, y0 + dy * s + k, k > hang ? 2.1 : 1.4 );
		}
		fill( b, in, c );
	}

	/** Where it hits, a puddle that spreads, and stays for as long as it is asked for. */
	public static void puddle( Buf b, double x, double y, double t, int[] c ){
		int f = (int)(t * 12);
		if (f < 0) return;
		double k = f < 1 ? 0.5 : f < 2 ? 1.25 : f < 3 ? 1.1 : 1;
		boolean[] in = new boolean[b.w * b.h];
		double[][] lobes = { {0,0,7}, {-8,1,4.4}, {8,-1,4.6}, {-3,-3.5,4}, {4,4,4.2}, {-6,4.5,3}, {10,3,2.6} };
		for (double[] l : lobes) for (int j = -9; j <= 9; j++) for (int i = -9; i <= 9; i++)
			if (Math.hypot( i, j * 1.6 ) < l[2] * k) mark( b, in, x + l[0] * k + i, y + l[1] * k * 0.8 + j );
		fill( b, in, c );
	}

	private static void mark( Buf b, boolean[] in, double x, double y ){
		int X = (int) Math.floor( x - b.ox ), Y = (int) Math.floor( y - b.oy );
		if (X >= 0 && Y >= 0 && X < b.w && Y < b.h) in[Y * b.w + X] = true;
	}
	private static void disc( Buf b, boolean[] in, double x, double y, double r ){
		for (int j = -3; j <= 3; j++) for (int i = -3; i <= 3; i++) if (i * i + j * j <= r * r) mark( b, in, x + i, y + j );
	}

	//one shape in flat colours, outlined, lit from the top left like everything else
	private static void fill( Buf b, boolean[] in, int[] c ){
		int w = b.w, h = b.h;
		for (int y = 1; y < h - 1; y++) for (int x = 1; x < w - 1; x++){
			int i = y * w + x;
			double wx = x + b.ox, wy = y + b.oy;
			if (!in[i]){
				if (in[i - 1] || in[i + 1] || in[i - w] || in[i + w]) b.px( wx, wy, c[5], 255 );
				continue;
			}
			boolean lit = !in[i - w] || !in[i - 1], low = !in[i + w] || !in[i + 1];
			boolean lit2 = y > 1 && (!in[i - 2 * w] || !in[i - 2]);
			b.px( wx, wy, low ? c[2] : lit ? c[1] : lit2 ? c[0] : c[1], 255 );
		}
	}

	/** One tentacle slides through the floor. lean goes from 0, standing, to 1, all the way back while it moves. */
	public static void drags( Buf b, double x, double y, int side, double dx, double dy, double lean, double t ){
		int f = (int)(t * STEP);
		double l = Math.round( lean * 3 ) / 3.0;
		stands( b, x, y, side, l > 0.9 ? f % 2 : 0, l * (-dx * 12 - (dx == 0 ? side * 3 : 0)), l * (dy > 0 ? -3 : dy < 0 ? 5 : 4), 0 );
	}

	/** The trench it leaves, open as far as it has come. from is the first cell, far the distance in pixels. */
	public static void trench( Buf b, int[][] cells, int seed, double dx, double dy, double far, boolean done ){
		Buf all = new Buf( b.w, b.h, b.ox, b.oy );
		voids( all, cells, seed );
		for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			int i = y * b.w + x;
			if (all.p[i] == 0) continue;
			double wx = x + b.ox + 0.5 - cells[0][0], wy = y + b.oy + 0.5 - cells[0][1], along = wx * dx + wy * dy, off = Math.abs( wx * dy + wy * dx );
			if (done || along < far + 8 * Math.sqrt( Math.max( 0, 1 - off * off / 90 ) )) b.p[i] = all.p[i];
		}
	}

	private static long key( int x, int y ){ return (long) x << 32 | (y & 0xffffffffL); }

	/** One of the eight floor tentacles while it does something. Each act bends towards its own shape from wherever it was. */
	public static class Arm {
		public enum Act { REST, REAR, WHIP, STUCK, FREE, HURT, LASH, STIFF, GRAB, THROW }

		//the whip hits the floor this long after it starts
		public static final double HIT = 0.60;

		public final double bx, by, side;
		private final double[] hole;
		public double tx, ty;
		public Act act = Act.REST;
		public double t = 0, clock = 0;
		private Pose from, now;
		private double landed = -1, lx, ly;
		private boolean page;

		public Arm( double hx, double hy ){
			bx = hx;
			by = hy + 1;
			side = hx < 328 ? 1 : -1; //leans towards the body
			hole = new double[]{ hx, hy, 8, 3 };
			now = from = rest();
		}

		public Arm aim( double x, double y ){
			tx = x;
			ty = y;
			return this;
		}

		public void start( Act a ){
			act = a;
			t = 0;
			from = now;
			if (a == Act.WHIP) landed = -1;
			if (a == Act.GRAB) page = false;
		}

		private Pose rest(){
			return new Pose( 40, side * .55, side * .5, side * .22, side * -.12, side * -.2, side * .1 );
		}

		public double tipX(){ ArrayList<double[]> s = spine( bx, by, now, 5 ); return s.get( s.size() - 1 )[0]; }
		public double tipY(){ ArrayList<double[]> s = spine( bx, by, now, 5 ); return s.get( s.size() - 1 )[1]; }

		private double dir(){
			double d = tx - bx;
			return Math.abs( d ) < 6 ? -side : Math.signum( d );
		}

		private Pose flat( double arch ){
			return reach( bx, by, tx, ty, arch );
		}

		private Pose wave( Pose p, double amp, double speed, double phase ){
			Pose q = new Pose( p.len, p.a );
			for (int i = 1; i < 6; i++) q.a[i] += amp * (0.3 + i * 0.16) * Math.sin( clock * speed - i * 1.25 + phase );
			return q;
		}

		public void tick( double dt ){
			t += dt;
			clock += dt;
			double d = dir(), ph = bx * 0.37 + by * 0.11;
			Pose go;
			double u;
			switch (act){
				case REAR: {
					//it rears up and back, the tip hooked at where it will land, and shivers
					go = new Pose( 72, d * -.12, d * -.5, d * -.62, d * -.1, d * .9, d * 1.9 );
					double shiver = t > 0.4 ? 0.05 : 0;
					go = wave( go, 0.05, 3, ph );
					go.a[4] += shiver * Math.sin( clock * 38 );
					go.a[5] += shiver * 2 * Math.sin( clock * 38 );
					u = ease( ph( t, 0, 0.45 ) );
					break;
				}
				case WHIP: {
					Pose end = flat( 0.5 ), over = new Pose( end.len * 0.95, d * -.45, d * -.5, d * -.35, d * -.5, d * -1.1, d * -1.7 );
					if (t < 0.10){
						go = over;
						u = ease( t / 0.10 );
					} else {
						double q = ph( t, 0.10, HIT );
						go = Pose.mix( over, end, q * q );
						//the root goes first and the tip follows, that is what makes it a whip
						for (int i = 0; i < 6; i++) go.a[i] = lerp( over.a[i], end.a[i], cl( q * q * (1.55 - i * 0.11) ) );
						u = 1;
					}
					if (t >= HIT && landed < 0){ landed = clock; lx = tx; ly = ty; }
					if (t >= HIT) go = wave( end, 0.22 * Math.exp( -(t - HIT) * 9 ), 40, 0 );
					break;
				}
				case STUCK: {
					//the tip is caught in the floor, the rest heaves to get it out
					double heave = Math.max( 0, Math.sin( clock * 5.2 + ph ) );
					go = flat( 0.5 + 0.55 * heave );
					go = pin( wave( go, 0.10 + 0.05 * heave, 7, ph ) );
					u = ease( ph( t, 0, 0.15 ) );
					break;
				}
				case FREE:
					go = rest();
					u = ease( ph( t, 0, 0.55 ) );
					if (t < 0.55) go = wave( go, 0.5 * (1 - u), 16, ph );
					break;
				case HURT: {
					//struck, it thrashes, shrinks down its hole and grows back
					Pose pain = wave( new Pose( 58, d * -.2, d * -.1, 0, d * .2, d * .1, 0 ), 1.5 * (1 - ph( t, 0.35, 0.7 )), 30, ph );
					if (t < 0.5){ go = pain; u = ease( ph( t, 0, 0.12 ) ); }
					else {
						Pose in = new Pose( 5, 0, 0, 0, 0, 0, 0 );
						double q = ease( ph( t, 0.5, 0.85 ) ), r = ease( ph( t, 1.1, 1.7 ) );
						go = r > 0 ? Pose.mix( in, rest(), r ) : Pose.mix( pain, in, q );
						u = 1;
					}
					break;
				}
				case LASH: {
					//all of them flung out from the pit while he roars
					double out = -side;
					go = new Pose( 66, out * .1, out * .3, out * .55, out * .6, out * .5, out * .2 );
					go = wave( go, 0.55, 21, ph );
					u = ease( ph( t, 0, 0.18 ) );
					if (t > 1.25){ go = Pose.mix( go, rest(), ease( ph( t, 1.25, 1.7 ) ) ); }
					break;
				}
				case STIFF: {
					//straight up and humming while the mind blast goes out
					go = new Pose( 52, 0, 0, 0, 0, 0, 0 );
					for (int i = 1; i < 6; i++) go.a[i] = 0.10 * Math.sin( clock * 55 + i * 2.1 + ph );
					u = ease( ph( t, 0, 0.22 ) );
					if (t > 0.95) go = Pose.mix( go, rest(), ease( ph( t, 0.95, 1.4 ) ) );
					break;
				}
				case GRAB: {
					//over the shoulder, into the split head, a rummage, and out with a page
					Pose in = reach( bx, by, tx, ty + 4, 0.75 ), up = new Pose( 78, d * -.3, d * -.25, 0, d * .35, d * .5, d * .2 );
					double dig = ph( t, 0.3, 0.6 );
					if (t < 0.62){
						go = in;
						if (dig > 0) go = wave( in, 0.07, 34, 0 );
						u = ease( ph( t, 0, 0.3 ) );
					} else {
						page = true;
						go = Pose.mix( in, up, ease( ph( t, 0.62, 0.85 ) ) );
						go = wave( go, 0.05, 6, 0 );
						u = 1;
					}
					break;
				}
				case THROW: {
					Pose up = flat( 0.25 );
					up.len = Math.min( up.len, 74 );
					double q = ph( t, 0, 0.16 );
					if (t < 0.16){ go = up; u = q * q; }
					else { page = false; go = Pose.mix( up, rest(), ease( ph( t, 0.25, 0.7 ) ) ); u = 1; }
					break;
				}
				default:
					go = rest();
					u = ease( ph( t, 0, 0.3 ) );
			}
			now = u >= 1 ? go : Pose.mix( from, go, u );
		}

		//keeps the caught tip where it is however much the rest moves
		private Pose pin( Pose p ){
			ArrayList<double[]> s = spine( bx, by, p, 5 );
			double[] e = s.get( s.size() - 1 );
			double d = Math.atan2( tx - bx, -(ty - by) ) - Math.atan2( e[0] - bx, -(e[1] - by) );
			while (d > Math.PI) d -= 2 * Math.PI;
			while (d < -Math.PI) d += 2 * Math.PI;
			for (int i = 0; i < 6; i++) p.a[i] += d;
			p.len *= Math.hypot( tx - bx, ty - by ) / Math.max( 1, Math.hypot( e[0] - bx, e[1] - by ) );
			return p;
		}

		/** True once it is back at rest and the sprite can draw the resting picture again. */
		public boolean done(){
			switch (act){
				case REST: return t > 0.3;
				case FREE: return t > 0.6;
				case HURT: return t > 1.75;
				case LASH: return t > 1.75;
				case STIFF: return t > 1.45;
				case THROW: return t > 0.75;
				default: return false;
			}
		}

		//the way it stands in arms.png
		private double[][] still( double down ){
			double[][] p = { {0,3}, {0,-5}, {2.5,-8}, {4,-11}, {5.5,-15}, {6,-19}, {5,-24}, {4,-28}, {3,-32}, {2.5,-35} };
			for (double[] q : p){ q[0] *= side; q[1] += down; }
			return p;
		}

		private boolean slams(){
			return act == Act.REST || act == Act.REAR || act == Act.WHIP || act == Act.STUCK || act == Act.FREE;
		}

		private ArrayList<double[]> picture(){
			return curve( bx, by, still( 0 ), 1 );
		}

		private boolean down(){
			return false;
		}

		private Pose shown;
		private int beat = -1;

		public void paint( Buf b ){
			double flash = act == Act.HURT ? (t < 0.1 ? 0.35 : t < 0.2 ? 0 : t < 0.3 ? 0.2 : 0) : 0;
			ArrayList<double[]> s;
			if (slams()) s = picture();
			else {
				//everything else he does with them moves in steps too
				int q = (int)(clock * STEP);
				if (shown == null || q != beat){ shown = now; beat = q; }
				s = spine( bx, by, shown, 5 );
			}
			if (landed < 0 && down()){ landed = clock; lx = tx; ly = ty; }
			tentacle( b, s, side > 0 ? 1 : -1, flash, hole, null, 24 );
			double[] tip = s.get( s.size() - 1 );
			if (page) page( b, tip[0], tip[1] );
			if (landed >= 0) rubble( b, lx, ly, clock - landed, (int) lx );
			if (act == Act.HURT) ichor( b, bx, by, Math.floor( t * 12 ) / 12 );
		}
	}

	//a few chips of floor hop out of the hole and are gone
	public static void rubble( Buf b, double x0, double y0, double t, int seed ){
		//nothing flies about, the hole and its cracks are enough
	}

	private static void cracks( Buf b, double x, double y, double fade, int seed ){
		for (int n = 0; n < 9; n++){
			double a = n * 0.7 + hash( n, seed ) * 0.5, X = x, Y = y;
			int len = 7 + (int)(hash( seed, n ) * 9);
			for (int k = 0; k < len; k++){
				if (hash( Math.floor( X ), Math.floor( Y ) ) < fade){
					b.px( X, Y, 0x000000, 255 );
					if (k < len / 2) b.px( X, Y + 1, ROCK[2], 255 );
				}
				X += Math.cos( a ) * 1.3 + (hash( k, seed + n ) - 0.5) * 1.3;
				Y += Math.sin( a ) * 0.8 + (hash( seed + n, k ) - 0.5) * 0.9;
			}
		}
	}

	//broken floor heaped over the caught tip
	private static void buried( Buf b, double x, double y ){
		for (int n = 0; n < 11; n++){
			double a = n * 0.571 + 0.2, r = 5 + hash( n, 4 ) * 2.5;
			double X = x + Math.cos( a ) * r, Y = y + Math.sin( a ) * r * 0.6 + 1;
			int s = hash( n, 9 ) > 0.5 ? 3 : 2;
			for (int j = 0; j < s; j++) for (int i = 0; i < s; i++) b.px( X + i, Y + j, ROCK[Math.min( 3, j + (i == s - 1 ? 1 : 0) )], 255 );
		}
	}

	private static void rocks( Buf b, double x0, double y0, double t, int n, int seed ){
		double g = 260;
		for (int k = 0; k < n; k++){
			double tau = t - hash( k, seed + 3 ) * 0.05;
			if (tau < 0) continue;
			double a = hash( k, seed ) * 6.283, v = 46 * (0.4 + hash( seed, k )), vz = 50 + hash( k + 9, seed ) * 70, tl = 2 * vz / g;
			if (tau > tl + 0.4) continue;
			double tt = Math.min( tau, tl ), x = x0 + Math.cos( a ) * v * tt, y = y0 + Math.sin( a ) * v * tt * 0.6, z = Math.max( 0, vz * tt - g * tt * tt / 2 );
			if (z > 1) b.px( x, y, 0, 100 );
			y -= z;
			b.px( x, y, ROCK[1], 255 ); b.px( x + 1, y, ROCK[2], 255 ); b.px( x, y + 1, ROCK[3], 255 ); b.px( x + 1, y + 1, ROCK[3], 255 );
			if (hash( k, seed + 1 ) > 0.6){ b.px( x, y - 1, ROCK[0], 255 ); b.px( x + 1, y - 1, ROCK[1], 255 ); b.px( x + 2, y, ROCK[2], 255 ); }
		}
	}

	private static void puff( Buf b, double x0, double y0, double t, double dur, double size, int seed ){
		if (t < 0 || t > dur) return;
		double u = t / dur, rad = 3 + size * (1 - (1 - u) * (1 - u)), cy = y0 - u * 5, dens = 0.6 * (1 - u);
		int R = (int) Math.ceil( rad );
		for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
			double d = Math.hypot( i, j * 1.5 );
			if (d > rad || d < rad * 0.35 * u) continue;
			double X = Math.floor( x0 + i ), Y = Math.floor( cy + j );
			if (hash( X * 3 + seed, Y * 5 ) < dens) b.px( X, Y, hash( X, Y + seed ) > 0.5 ? DUST : 0x64585E, 190 );
		}
	}

	private static void ichor( Buf b, double x0, double y0, double t ){
		for (int k = 0; k < 22; k++){
			double a = hash( k, 5 ) * 6.283, v = 20 + hash( k, 6 ) * 50, vz = 60 + hash( k, 7 ) * 90, tl = 2 * vz / 260;
			if (t > tl + 0.35) continue;
			double tt = Math.min( t, tl ), x = x0 + Math.cos( a ) * v * tt, y = y0 - 14 * (1 - tt / tl) + Math.sin( a ) * v * tt * 0.6 - Math.max( 0, vz * tt - 130 * tt * tt );
			int c = k % 3 == 0 ? 0xC8FF7A : 0x7BD63A;
			b.px( x, y, c, 255 );
			b.px( x, y + 1, 0x3F8A1E, 255 );
			if (k % 2 == 0) b.px( x + 1, y, c, 255 );
		}
	}

	private static void page( Buf b, double x, double y ){
		for (int j = 0; j < 13; j++) for (int i = 0; i < 11; i++){
			boolean edge = i == 0 || j == 0 || i == 10 || j == 12;
			boolean ink = j % 2 == 0 && i > 1 && i < 3 + hash( j, 2 ) * 7;
			b.px( x - 5 + i, y - 9 + j, edge ? 0x2FAF55 : ink ? 0x9CFFB8 : 0x0A2214, 255 );
		}
	}

	// ---- light, sound and thought

	/** The light of his eyes on somebody who hides. eyes are x, y pairs. */
	public static final double GAZE = 1.3;
	public static void gaze( Buf b, double[] eyes, double tx, double ty, double t, int hot, int mid, int deep ){
		gaze( b, eyes, tx, ty, t, 1.0, hot, mid, deep );
	}

	//the light is thin over whoever stands in it, or a see-through hero could not be made out
	private static double thin( double dx, double dy ){
		return lerp( 0.12, 1, ph( Math.hypot( dx / 10, dy / 13 ), 0.75, 1.15 ) );
	}

	/** The same light, held until it is let go at a time of its own. It fades over the 0.3 seconds after. */
	public static void gaze( Buf b, double[] eyes, double tx, double ty, double t, double end, int hot, int mid, int deep, boolean turns ){
		int f = (int)(t * 12), beat = turns ? 0 : (int)(t * 4) % 2;
		double grow = Math.min( 1, f / 4.0 );
		boolean going = t >= end;
		if (t > end + 0.2) return;
		tx = Math.floor( tx ); ty = Math.floor( ty );
		double rx = 15 + beat, ry = 12 + beat;
		//the cones are one flat shape, a pale middle and a coloured edge, and they stop at the ring
		for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			double wx = x + b.ox, wy = y + b.oy, o = Math.hypot( (wx - tx) / rx, (wy - ty) / ry );
			if (o < 1) continue;
			int best = 0;
			for (int e = 0; e < eyes.length; e += 2){
				double dx = tx - eyes[e], dy = ty - eyes[e + 1], len = Math.hypot( dx, dy );
				if (len < 1) continue;
				dx /= len; dy /= len;
				double px = wx + 0.5 - eyes[e], py = wy + 0.5 - eyes[e + 1], s = (px * dx + py * dy) / len, v = Math.abs( -px * dy + py * dx );
				if (s < 0 || s > grow) continue;
				double hw = 1.5 + 9.5 * s;
				if (v < hw * 0.5) best = 2;
				else if (v < hw && best < 1) best = 1;
			}
			if (best > 0) b.px( wx, wy, best == 2 ? hot : mid, going ? 45 : best == 2 ? 105 : 80 );
		}
		if (grow >= 1) for (int j = -20; j <= 20; j++) for (int i = -22; i <= 22; i++){
			double o = Math.hypot( i / rx, j / ry ), in = Math.hypot( i / (rx - 2), j / (ry - 2) ), out = Math.hypot( i / (rx + 1.3), j / (ry + 1.3) );
			if (turns){ if (o < 1) b.px( tx + i, ty + j, mid, 45 ); }
			else if (o >= 1 && out < 1) b.px( tx + i, ty + j, deep, 255 );
			else if (o < 1 && in >= 1) b.px( tx + i, ty + j, going ? mid : hot, 255 );
			else if (in < 1) b.px( tx + i, ty + j, mid, 45 );
		}
		if (turns && grow >= 1) dashes( b, tx, ty, rx + 1, ry + 1, f, hot, mid, deep );
		for (int e = 0; e < eyes.length; e += 2) orb( b, eyes[e], eyes[e + 1], (going ? 3 : 4.5) + beat * 0.8, -99, 0, hot, mid, deep );
	}

	/** Light falling into the eye while the beam charges, it keeps going until the beam goes off. */
	public static void charge( Buf b, double ex, double ey, double t ){
		orb( b, ex, ey, Math.min( 8, 2 + Math.floor( t * 10 ) * 0.8 ) + (int)(t * 10) % 2, 12, t, 0xFFFFFF, 0xE6B4FF, 0xA24AF0 );
	}

	public static final double BEAM = 0.85;
	public static void beam( Buf b, double x0, double y0, double x1, double y1, double t ){
		beam( b, x0, y0, x1, y1, t, 1, 0xEBC2FF, 0xB04CFF, 0x6A1FB0 );
	}
	public static void beam( Buf b, double x0, double y0, double x1, double y1, double t, double wide, int c1, int c2, int c3 ){
		double dx = x1 - x0, dy = y1 - y0, len = Math.max( 1, Math.hypot( dx, dy ) );
		dx /= len; dy /= len;
		int f = (int)(t * 14);
		double w = f < 1 ? 3 : f < 2 ? 10 : f < 7 ? 7 + f % 2 * 0.8 : f < 8 ? 5 : f < 9 ? 2.5 : 0;
		if (w <= 0) return;
		w = Math.max( 1.8, w * wide );
		for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			double px = x + b.ox + 0.5 - x0, py = y + b.oy + 0.5 - y0, s = px * dx + py * dy, v = Math.abs( -px * dy + py * dx );
			double hw = w * Math.min( 1, 0.6 + Math.max( 0, s ) / 40 ) + (w > 2.5 ? 1.6 * Math.sin( s * 0.34 - f * 2.1 ) : 0);
			if (s < 0) v = Math.hypot( v, s );
			else if (s > len) v = Math.hypot( v, s - len );
			//it bursts where it ends, a ball with eight soft points that flicker
			double ex = px - dx * len, ey = (py - dy * len) * 1.3, d = Math.hypot( ex, ey ), ball = w * 1.5 * (1 + 0.28 * Math.cos( Math.atan2( ey, ex ) * 8 + f % 2 * Math.PI ));
			double k = Math.min( v / hw, d / ball );
			if (k < 0.45) b.px( x + b.ox, y + b.oy, 0xFFFFFF, 255 );
			else if (k < 0.72) b.px( x + b.ox, y + b.oy, c1, 255 );
			else if (k < 1) b.px( x + b.ox, y + b.oy, c2, 255 );
			else if (k < 1.28) b.px( x + b.ox, y + b.oy, c3, 255 );
		}
	}

	//signs that mean nothing to anyone who is still sane, 5 by 5
	private static final int[][] SIGNS = {
			{4,10,21,10,4}, {31,17,21,17,31}, {17,10,4,10,4}, {14,17,21,17,14}, {4,14,4,21,14}, {17,14,10,14,17}, {21,21,31,4,4}, {4,4,10,17,31}
	};
	private static void sign( Buf b, int n, double x, double y, int c, int a ){
		int[] s = SIGNS[n % SIGNS.length];
		for (int j = 0; j < 5; j++) for (int i = 0; i < 5; i++) if ((s[j] >> i & 1) == 1) b.px( x - 2 + i, y - 2 + j, c, a );
	}

	public static final double MIND = 1.5, MIND_REACH = 145;
	/** The mind blast, wobbling rings of thought with signs riding on them. */
	public static void mind( Buf b, double cx, double cy, double t ){
		t = Math.floor( t * 14 ) / 14;
		double g = t < 0.9 ? 1 : 0;
		if (g > 0) for (int j = -20; j <= 20; j++) for (int i = -26; i <= 26; i++){
			double d = Math.hypot( i / 24.0, j / 18.0 ) / (0.7 + 0.15 * ((int)(t * 7) % 2));
			if (d < 0.6) b.px( cx + i, cy + j, 0xE9C8FF, 150 );
			else if (d < 1) b.px( cx + i, cy + j, 0xA24AF0, 110 );
		}
		for (int i = 0; i < 4; i++){
			double q = ph( t, 0.2 + i * 0.16, 0.95 + i * 0.16 );
			if (q <= 0 || q >= 1) continue;
			double r = 8 + (MIND_REACH - 8) * (1 - (1 - q) * (1 - q));
			ring( b, cx, cy, 0.8, r, r * 0.07, 9, t * 6 + i * 2, false, q > 0.85 ? 3 : 6, 0xF2DCFF, 0xC47BF5, 0x6A2CAA, q > 0.85 ? 150 : 255 );
		}
	}

	public static void gaze( Buf b, double[] from, double tx, double ty, double t, double end, int hot, int mid, int deep ){
		gaze( b, from, tx, ty, t, end, hot, mid, deep, false );
	}

	//six thick pieces of a ring, each one is a single flat shape with an outline and round ends
	private static void dashes( Buf b, double cx, double cy, double rx, double ry, int f, int hot, int mid, int deep ){
		boolean[] in = new boolean[b.w * b.h];
		for (int n = 0; n < 6; n++) for (double a = 0; a <= 0.62; a += 0.02){
			double q = n * 1.0472 + f * 0.12 + a;
			int X = (int) Math.round( cx + Math.cos( q ) * rx ), Y = (int) Math.round( cy + Math.sin( q ) * ry );
			for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) mark( b, in, X + i, Y + j );
		}
		//a notch or a bump of one pixel is evened out
		for (int pass = 0; pass < 3; pass++){
			boolean[] was = in.clone();
			for (int i = b.w + 1; i < in.length - b.w - 1; i++){
				int c = (was[i - 1] ? 1 : 0) + (was[i + 1] ? 1 : 0) + (was[i - b.w] ? 1 : 0) + (was[i + b.w] ? 1 : 0);
				in[i] = was[i] ? c > 1 : c > 2;
			}
		}
		for (int i = b.w; i < in.length - b.w; i++) if (in[i]){
			for (int d : new int[]{ -1, 1, -b.w, b.w }) if (!in[i + d]) b.p[i + d] = deep << 8 | 255;
			b.p[i] = mid << 8 | 255;
		}
	}

	private static void star( Buf b, double x, double y ){
		int X = (int) Math.floor( x ), Y = (int) Math.floor( y );
		for (int j = -6; j <= 6; j++) for (int i = -6; i <= 6; i++){
			int d = Math.abs( i ) + Math.abs( j );
			if (d <= 2 || (d <= 6 && (i == 0 || j == 0)) || (Math.abs( i ) < 2 && Math.abs( j ) < 2)) b.px( X + i, Y + j, d < 4 ? 0xFFFFFF : 0xF0C8FF, 255 );
		}
	}

	/** One of the eight while he roars, it grows and wriggles. big runs from 0 to 1. */
	public static void wriggles( Buf b, double x, double y, int side, double big, double t ){
		int f = (int)(t * 8);
		double g = 1 + 0.65 * Math.round( big * 3 ) / 3.0, amp = 4 + 4 * big;
		double[][] p = new double[11][];
		for (int i = 0; i < p.length; i++){
			double u = i / 10.0, h = 12 - (12 + 35 * g) * u;
			p[i] = new double[]{ side * (3 * Math.min( 1, u * 3 ) + amp * Math.sin( u * 6.5 - f * 1.25 ) * Math.min( 1, u * 1.6 )), h };
		}
		THICK = 0.7 * big;
		tentacle( b, curve( x, y + 1, p, 1 ), side, 0, new double[]{ x, y, 8, 3 }, null, 999 );
		THICK = 0;
	}

	// ---- the laser of a status effect, straight, with streaks running through it and bits of it all round

	private static double[] flow( double x0, double y0, double x1, double y1 ){
		double dx = x1 - x0, dy = y1 - y0, l = Math.max( 1, Math.hypot( dx, dy ) );
		return new double[]{ dx / l, dy / l, l };
	}

	public static void stream( Buf b, double x0, double y0, double x1, double y1, double t, int[] c ){
		int f = (int)(t * 14);
		double w = f < 1 ? 1 : f < 2 ? 3 : f < 9 ? 2.5 : f < 10 ? 1.8 : f < 11 ? 1 : 0;
		if (f < 0 || w <= 0) return;
		double[] d = flow( x0, y0, x1, y1 );
		//bits of it streaming along both sides
		if (f > 0) for (int n = 0; n < d[2] / 9; n++){
			double s = (n * 9 + f * 7) % d[2], o = (n % 2 == 0 ? 1 : -1) * (w + 3 + n * 5 % 5 + (f + n) % 2);
			bit( b, x0 + d[0] * s - d[1] * o, y0 + d[1] * s + d[0] * o, n % 3, c );
		}
		for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			double px = x + b.ox + 0.5 - x0, py = y + b.oy + 0.5 - y0, s = px * d[0] + py * d[1], v = -px * d[1] + py * d[0];
			double cap = s < 0 ? -s : s > d[2] ? s - d[2] : 0;
			v = Math.hypot( v, cap ) * (v < 0 ? -1 : 1);
			if (Math.abs( v ) > w + 1) continue;
			int k;
			if (Math.abs( v ) > w) k = 5;
			else {
				int lane = (int) Math.floor( Math.min( 1.99, v / w + 1 ) * 2.5 );
				double q = ((s - f * 8 + lane * 17 + v * 1.5) % 34 + 34) % 34;
				k = lane == 2 ? (q < 22 ? 4 : 0) : q < 15 ? 0 : q < 26 ? 1 : 2;
			}
			b.px( x + b.ox, y + b.oy, c[k], 255 );
		}
	}

	private static void bit( Buf b, double x, double y, int kind, int[] c ){
		int X = (int) Math.floor( x ), Y = (int) Math.floor( y );
		if (kind == 0){
			for (int k = -2; k <= 2; k++){ b.px( X + k, Y, k == 0 ? c[4] : c[0], 255 ); b.px( X, Y + k, k == 0 ? c[4] : c[0], 255 ); }
		} else for (int j = 0; j < 4 - kind; j++) for (int i = 0; i < 4 - kind; i++) b.px( X + i, Y + j, i + j < 2 ? c[0] : c[1], 255 );
	}

	/** It winds up as a whirl that spins on the tip and tightens. */
	public static void vortex( Buf b, double x, double y, double t, int[] c ){
		int f = (int)(t * 12);
		double r = 12 - (f % 6) * 0.7;
		x = Math.floor( x ); y = Math.floor( y );
		for (int arm = 0; arm < 3; arm++) for (double q = 1; q > 0.25; q -= 0.03){
			double a = arm * 2.094 + f * 0.7 + (1 - q) * 3.4, X = x + Math.cos( a ) * r * q, Y = y + Math.sin( a ) * r * q;
			int k = q > 0.75 ? 1 : 0;
			b.px( X, Y, c[k], 255 ); b.px( X + 1, Y, c[k], 255 ); b.px( X, Y + 1, c[k], 255 ); b.px( X + 1, Y + 1, c[k], 255 );
		}
	}

	// ---- over the interface, one that comes in from the right edge of the screen and winds round something

	/**
	 * It reaches from x0, y0 to cx, cy and loops round it, rx and ry are how wide the loop is. part is how much of it is
	 * there yet, from 0 to 1, thick makes it heavier.
	 */
	public static void coil( Buf b, double x0, double y0, double cx, double cy, double rx, double ry, double part, double thick, int[] dye ){
		ArrayList<double[]> p = new ArrayList<>();
		double sx = cx + Math.cos( 1.05 ) * rx - x0, sy = cy + Math.sin( 1.05 ) * ry - y0;
		int n = Math.max( 1, (int)(Math.abs( sx ) / 45) );
		//it hangs a little on the way in
		for (int i = 0; i <= n; i++){
			double u = i / (double)(n + 1);
			p.add( new double[]{ sx * u, sy * u + Math.sin( u * 3.1416 ) * Math.min( 9, Math.abs( sx ) * 0.08 ) } );
		}
		for (double a = 1.05; a < 1.05 + 7.2; a += 0.45){
			double k = 1 - 0.12 * (a - 1.05) / 7.2;
			p.add( new double[]{ cx + Math.cos( a ) * rx * k - x0, cy + Math.sin( a ) * ry * k - y0 } );
		}
		TINT = dye;
		FILL = 1;
		THICK = thick;
		if (part > 0) tentacle( b, curve( x0, y0, p.toArray( new double[0][] ), part ), 1, 0, null, null, 0 );
		THICK = 0;
		TINT = null;
	}

	// ---- how one goes down when it has been hit

	private static final int[] VOID = { 0x3A3048, 0x282034, 0x1A1424, 0x0E0A14, 0x584A6C, 0x000000 };

	/** The void climbs up it and takes it, t starts at the blow. skin is the colour it had, climb what eats it, or null. */
	public static void sinks( Buf b, int[] skin, int[] climb, double x, double y, int side, double t ){
		int f = (int)(t * 10);
		if (f > 12) return;
		TINT = climb == null ? VOID : climb; UNDER = skin; FILL = Math.min( 1, f / 6.0 );
		stands( b, x, y, side, f < 7 ? 0 : (f - 6) * 6, 0, 0, f == 0 ? 0.35 : 0 );
		TINT = null; UNDER = null;
	}

	private static void ring( Buf b, double cx, double cy, double flat, double r, double wave, int teeth, double turn, boolean sharp, double thick, int c1, int c2, int c3, int a ){
		for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			double px = x + b.ox + 0.5 - cx, py = (y + b.oy + 0.5 - cy) / flat, d = Math.hypot( px, py );
			if (d < r - wave - thick - 2 || d > r + wave * 2 + 2) continue;
			double an = Math.atan2( py, px ), k = sharp ? Math.abs( (((an + Math.PI) * teeth / 6.28319 + turn) % 1) - 0.5 ) * 2 : Math.sin( an * teeth + turn );
			double in = r + wave * k - d;
			if (in < 0 || in > thick) continue;
			b.px( x + b.ox, y + b.oy, in < 1.5 ? c1 : in < thick * 0.55 ? c2 : c3, a );
		}
	}

	public static final double SPIN = 1.4;
	/** What the blast leaves over the heads it reached. */
	public static void daze( Buf b, double x, double y, double t ){
		//three little stars going round his head
		int f = (int)(t * 10);
		if (t > SPIN - 0.1) return;
		int[] star = { 4, 14, 31, 14, 10 };
		for (int n = 0; n < 3; n++){
			double an = f * 0.7 + n * 2.094;
			int X = (int) Math.round( x + Math.cos( an ) * 11 ), Y = (int) Math.round( y - 2 + Math.sin( an ) * 4 );
			for (int j = 0; j < 5; j++) for (int i = 0; i < 5; i++) if ((star[j] >> i & 1) == 1) b.px( X - 2 + i, Y - 2 + j, j < 2 ? 0xFFFFFF : 0xE0B0FF, 255 );
		}
	}

	public static final double ROAR = 1.5, ROAR_REACH = 150;
	/** The purple roar, three hard walls of sound with torn edges. */
	public static void roar( Buf b, double cx, double cy, double t ){
		t = Math.floor( t * 14 ) / 14;
		for (int i = 0; i < 3; i++){
			double q = ph( t, 0.12 + i * 0.28, 0.80 + i * 0.28 );
			if (q <= 0 || q >= 1) continue;
			double r = 8 + (ROAR_REACH - 8) * (1 - (1 - q) * (1 - q));
			int a = q > 0.85 ? 130 : 255;
			//smooth round waves of magic, a thick one and its echo, with stars riding on it
			ring( b, cx, cy, 0.82, r, 0, 1, 0, false, q > 0.85 ? 3 : 7, 0xFFFFFF, 0xDDA8FF, 0x9A4CF0, a );
			if (r > 24) ring( b, cx, cy, 0.82, r - 12, 0, 1, 0, false, 2, 0xB070F5, 0x7A35D0, 0x7A35D0, a );
			if (q < 0.85) for (int n = 0; n < 8; n++) star( b, cx + Math.cos( n * 0.785 + i * 0.4 + t * 1.6 ) * (r - 3), cy + Math.sin( n * 0.785 + i * 0.4 + t * 1.6 ) * (r - 3) * 0.82 );
		}
	}

	// ---- the tentacle that comes for his health bar

	public static final double BAR_BREAK = 1.05, BAR = 1.75;

	/**
	 * A tentacle drops in from above the screen, winds round the health bar over one of its icons, squeezes until the
	 * icon bursts, and slides away. back goes behind the bar and front over it.
	 * cx is the icon, top and bottom the bar's edges. icon holds the icon's own pixels (w, h, then rgba), they fly apart.
	 */
	public static void bar( Buf back, Buf front, double cx, double cy, double top, double bottom, double thick, double t, int[] icon ){
		double grow = ease( ph( t, 0, 0.62 ) ), leave = ease( ph( t, 1.15, BAR ) );
		double squeeze = ease( ph( t, 0.62, BAR_BREAK ) ) * (1 - ph( t, BAR_BREAK, BAR_BREAK + 0.12 ));
		double shake = t > 0.62 && t < BAR_BREAK ? Math.sin( t * 90 ) * 0.7 * squeeze : 0;
		double mid = (top + bottom) / 2, H = (bottom - top) / 2 + thick * (1.1 - 0.7 * squeeze), turns = 2.5, pitch = thick * 2.3 * (1 - 0.18 * squeeze);
		ArrayList<double[]> all = new ArrayList<>(); //x, y, depth
		double sx = cx - pitch * turns / 2 + shake;
		//down from above with a lazy bend
		for (double y = top - 46; y < mid - H; y += 0.4){
			double k = (mid - H - y) / 46;
			all.add( new double[]{ sx - Math.sin( k * 3.1 + t * 3 ) * thick * 1.5 * k - k * 6, y, 1 } );
		}
		//round the bar, over the top, down the front, up behind
		for (double p = 0; p < turns * 2 * Math.PI; p += 0.4 / H){
			all.add( new double[]{ sx + pitch * p / (2 * Math.PI), mid - H * Math.cos( p ), Math.sin( p ) } );
		}
		//the tip lies over the icon and presses on it
		double[] e = all.get( all.size() - 1 );
		for (double k = 0; k < 1; k += 0.05) all.add( new double[]{ lerp( e[0], cx, k ), lerp( e[1], cy, k ), 1 } );

		int show = (int)(all.size() * grow * (1 - leave));
		ArrayList<double[]> run = new ArrayList<>();
		boolean front0 = true;
		for (int i = 0; i < show; i++){
			double[] q = all.get( i );
			boolean fr = q[2] >= 0;
			if (fr != front0 && !run.isEmpty()){
				double[] last = run.get( run.size() - 1 );
				tube( front0 ? front : back, run, false, 0, null );
				run = new ArrayList<>();
				run.add( last );
			}
			front0 = fr;
			double left = (show - i) / (double) Math.max( 1, all.size() );
			double r = thick * Math.min( 1, 0.42 + left * 1.5 ) * (1 + 0.12 * squeeze * Math.sin( i * 0.12 - t * 25 ));
			run.add( new double[]{ q[0], q[1], r, i * 0.4 } );
		}
		tube( front0 ? front : back, run, false, 0, null );

		//the icon gives, its own pixels fly off
		double s = t - BAR_BREAK;
		if (s >= 0 && s < 0.65 && icon != null){
			if (s < 0.09) for (int n = 0; n < 12; n++) for (double l = 2; l < thick * 4; l++)
				front.px( cx + Math.cos( n * 0.5236 ) * l, cy + Math.sin( n * 0.5236 ) * l, l < thick * 2 ? 0xFFFFFF : 0xC8FF7A, 255 );
			int w = icon[0], h = icon[1];
			for (int j = 0; j < h; j++) for (int i = 0; i < w; i++){
				int c = icon[2 + j * w + i];
				if ((c & 255) < 40) continue;
				double vx = (i - w / 2.0) * 7 + (hash( i, j ) - 0.5) * 60, vy = (j - h / 2.0) * 7 - 40 * hash( j, i );
				front.px( cx - w / 2.0 + i + vx * s, cy - h / 2.0 + j + vy * s + 190 * s * s, c >>> 8, (int)((c & 255) * (1 - s / 0.65)) );
			}
		}
	}
}
