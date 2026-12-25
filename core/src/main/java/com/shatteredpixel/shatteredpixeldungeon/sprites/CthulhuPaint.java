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

	/** One of the eight floor tentacles while it does something. Each act bends towards its own shape from wherever it was. */
	public static class Arm {
		public enum Act { REST, REAR, WHIP, STUCK, FREE, HURT, LASH, STIFF, GRAB, THROW }

		//the whip hits the floor this long after it starts
		public static final double HIT = 0.24;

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

		public void paint( Buf b ){
			//the crack it left, under it
			if (landed >= 0){
				double since = clock - landed;
				boolean held = act == Act.WHIP || act == Act.STUCK;
				double fade = held ? 1 : 1 - ph( t, 0, 0.8 );
				if (fade > 0) cracks( b, lx, ly, fade, (int) (lx + ly * 7) );
			}
			double thick = 5 + Math.max( 0, Math.min( 1.6, (now.len - 45) / 40 ) );
			ArrayList<double[]> s = spine( bx, by, now, thick );
			if (act == Act.WHIP && t > 0.10 && t < HIT + 0.05){
				double keep = t;
				Pose was = now;
				for (int n = 3; n >= 1; n--){
					double q = ph( keep - n * 0.022, 0.10, HIT );
					Pose end = flat( 0.5 ), over = new Pose( end.len * 0.95, dir() * -.45, dir() * -.5, dir() * -.35, dir() * -.5, dir() * -1.1, dir() * -1.7 ), g = Pose.mix( over, end, q * q );
					for (int i = 0; i < 6; i++) g.a[i] = lerp( over.a[i], end.a[i], cl( q * q * (1.55 - i * 0.11) ) );
					smear( b, spine( bx, by, g, 5 ), 200 - n * 40 );
				}
				now = was;
			}
			double flash = act == Act.HURT ? (t < 0.09 ? 0.85 : t < 0.18 ? 0 : t < 0.26 ? 0.5 : 0) : 0;
			if (act == Act.STUCK) flash = 0.05 + 0.05 * Math.sin( clock * 9 );
			tube( b, s, true, flash, hole );
			double[] tip = s.get( s.size() - 1 );
			if (page) page( b, tip[0], tip[1] );
			if (landed >= 0){
				double since = clock - landed;
				if (act == Act.WHIP || act == Act.STUCK) buried( b, lx, ly );
				rocks( b, lx, ly, since, 16, (int) lx );
				puff( b, lx, ly, since, 0.55, 17, (int) ly );
				//a ring of dust runs out along the floor
				if (since < 0.3) for (double a = 0; a < 6.283; a += 0.06){
					double r = 6 + since * 90;
					b.dither( lx + Math.cos( a ) * r, ly + Math.sin( a ) * r * 0.55, DUST, 1 - since / 0.3, 230 );
				}
			}
			if (act == Act.HURT) ichor( b, bx, by, t );
			if (act == Act.FREE && landed >= 0) puff( b, lx, ly, t, 0.45, 9, 3 );
		}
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
	public static void gaze( Buf b, double[] eyes, double tx, double ty, double t, double end, int hot, int mid, int deep ){
		double grow = ease( ph( t, 0.12, 0.38 ) ), fade = 1 - ph( t, end, end + GAZE - 1 ), flick = 0.92 + 0.08 * Math.sin( t * 40 );
		for (int e = 0; e < eyes.length; e += 2){
			double ex = eyes[e], ey = eyes[e + 1], dx = tx - ex, dy = ty - ey, len = Math.hypot( dx, dy );
			if (len < 1) continue;
			dx /= len; dy /= len;
			for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
				double px = x + b.ox - ex, py = y + b.oy - ey, u = (px * dx + py * dy) / len, v = Math.abs( -px * dy + py * dx );
				if (u < 0 || u > grow) continue;
				double hw = lerp( 1.2, 13, u );
				if (v > hw) continue;
				double k = (1 - v / hw) * fade * flick;
				b.dither( x + b.ox, y + b.oy, v < hw * 0.35 ? hot : mid, 0.2 + k * 0.55, (int)(fade * 120 * thin( x + b.ox - tx, y + b.oy - ty )) );
			}
		}
		//the ring of light, whoever is caught is right in the middle of it
		if (grow > 0.8){
			double k = ph( grow, 0.8, 1 ) * fade;
			for (int j = -16; j <= 16; j++) for (int i = -19; i <= 19; i++){
				double d = Math.hypot( i / 18.0, j / 15.0 );
				if (d > 1) continue;
				if (d > 0.86){ if (((int)((Math.atan2( j, i ) + 4 + t * 2) * 5)) % 3 != 0) b.px( tx + i, ty + j, hot, (int)(k * 230) ); }
				else b.dither( tx + i, ty + j, mid, 0.3 + 0.3 * d, (int)(k * 130 * thin( i, j )) );
			}
			//rays going up round him
			for (int n = 0; n < 9; n++){
				double q = (t * 1.6 + hash( n, 3 )) % 1, a = n * 0.7;
				for (int l = 0; l < 4; l++) b.px( tx + Math.cos( a ) * 15, ty + 4 + Math.sin( a ) * 11 - q * 20 - l, hot, (int)(k * 220 * (1 - q)) );
			}
		}
		//the eyes themselves, blazing
		double glow = ph( t, 0, 0.15 ) * fade;
		for (int e = 0; e < eyes.length; e += 2){
			double ex = eyes[e], ey = eyes[e + 1];
			boolean big = eyes.length == 2;
			int R = big ? 13 : 9;
			for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
				double d = Math.hypot( i, j * (big ? 0.8 : 1.4) ) / R;
				if (d < 1) b.dither( ex + i, ey + j, d < 0.4 ? hot : d < 0.7 ? mid : deep, (1 - d) * 1.3 * glow, (int)(glow * 220) );
			}
			int ray = (int)((big ? 26 : 18) * glow * flick);
			for (int i = -ray; i <= ray; i++){
				int a = (int)(255 * glow * (1 - Math.abs( i ) / (double)(ray + 1)));
				b.px( ex + i, ey, hot, a );
				if (Math.abs( i ) < ray / 2) b.px( ex, ey + i, hot, a );
				if (Math.abs( i ) < ray / 3) b.px( ex + i, ey + (i & 1), 0xFFFFFF, a );
			}
		}
	}

	/** Light falling into the eye while the beam charges, it keeps going until the beam goes off. */
	public static void charge( Buf b, double ex, double ey, double t ){
		double up = ease( ph( t, 0, 0.8 ) );
		for (int n = 0; n < 34; n++){
			double q = (t * 1.3 + hash( n, 1 )) % 1, r = (1 - q) * (30 + hash( n, 2 ) * 22), a = hash( n, 3 ) * 6.283 + q * 2.6;
			double x = ex + Math.cos( a ) * r, y = ey + Math.sin( a ) * r * 0.85;
			int c = q > 0.7 ? 0xFFFFFF : q > 0.35 ? 0xE6B4FF : 0xA24AF0, al = (int)(up * 255 * Math.min( 1, q * 3 ));
			b.px( x, y, c, al );
			//a short tail pointing the way it came
			for (int l = 1; l < 4; l++) b.px( ex + Math.cos( a - l * 0.05 ) * (r + l * 1.6), ey + Math.sin( a - l * 0.05 ) * (r + l * 1.6) * 0.85, 0x7A30C0, al * (4 - l) / 6 );
		}
		double R = up * (7 + 1.4 * Math.sin( t * 22 ));
		int m = (int) Math.ceil( R * 2 );
		for (int j = -m; j <= m; j++) for (int i = -m; i <= m; i++){
			double d = Math.hypot( i, j );
			if (d < R * 0.5) b.px( ex + i, ey + j, 0xFFFFFF, 255 );
			else if (d < R * 0.8) b.px( ex + i, ey + j, 0xE6B4FF, 255 );
			else if (d < R) b.px( ex + i, ey + j, 0xA24AF0, 255 );
			else if (d < R * 1.9) b.dither( ex + i, ey + j, 0x7A30C0, 1.6 - d / R * 0.8, 200 );
		}
	}

	public static final double BEAM = 0.85;
	public static void beam( Buf b, double x0, double y0, double x1, double y1, double t ){
		double dx = x1 - x0, dy = y1 - y0, len = Math.max( 1, Math.hypot( dx, dy ) );
		dx /= len; dy /= len;
		int f = (int)(t * 20);
		double w = t < 0.06 ? 0.8 : t < 0.14 ? 9.5 : t < 0.5 ? 6.5 + Math.sin( t * 60 ) : 6.5 * (1 - ph( t, 0.5, 0.68 ));
		if (w > 0.2) for (int y = 0; y < b.h; y++) for (int x = 0; x < b.w; x++){
			double px = x + b.ox - x0, py = y + b.oy - y0, s = px * dx + py * dy, v = Math.abs( -px * dy + py * dx );
			if (s < 0 || s > len + 3) continue;
			double hw = w * Math.min( 1, 0.4 + s / 26 ) + (w > 2 ? 1.5 * Math.sin( s * 0.32 - t * 55 ) + 1.6 * (hash( Math.floor( s / 3 ), f ) - 0.5) : 0);
			if (v < hw * 0.42) b.px( x + b.ox, y + b.oy, 0xFFFFFF, 255 );
			else if (v < hw * 0.7) b.px( x + b.ox, y + b.oy, 0xEBC2FF, 255 );
			else if (v < hw) b.px( x + b.ox, y + b.oy, 0xB04CFF, 255 );
			else if (v < hw * 1.8) b.dither( x + b.ox, y + b.oy, 0x6A1FB0, 1.5 - v / hw * 0.8, 210 );
		}
		//where it ends it bursts, and the floor under it burns
		if (t > 0.06 && t < 0.7) for (int n = 0; n < 14; n++){
			double a = hash( n, f ) * 6.283, r = w * (1 + hash( f, n ) * 2);
			for (double l = 0; l < r; l++) b.px( x1 + Math.cos( a ) * l, y1 + Math.sin( a ) * l * 0.7, l < r * 0.5 ? 0xFFFFFF : 0xD890FF, 255 );
		}
		for (int n = 0; n < len / 4; n++){
			double st = 0.1 + hash( n, 8 ) * 0.3, tau = t - st;
			if (tau < 0) continue;
			double life = 0.25 + hash( n, 9 ) * 0.3;
			if (tau > life) continue;
			double s = hash( n, 10 ) * len, off = (hash( n, 11 ) - 0.5) * 12;
			b.px( x0 + dx * s - dy * off, y0 + dy * s + dx * off - tau * 34, tau < life * 0.4 ? 0xFFFFFF : tau < life * 0.7 ? 0xD890FF : 0x7A30C0, 255 );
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
		for (int i = 0; i < 4; i++){
			double q = ph( t, 0.2 + i * 0.16, 0.95 + i * 0.16 );
			if (q <= 0 || q >= 1) continue;
			double r = 8 + (MIND_REACH - 8) * (1 - (1 - q) * (1 - q));
			int a = (int)(255 * Math.min( 1, (1 - q) * 1.6 ));
			for (double an = 0; an < 6.2832; an += 0.6 / r){
				double rr = r * (1 + 0.06 * Math.sin( an * 9 + t * 11 + i * 2 ) + 0.03 * Math.sin( an * 23 - t * 17 ));
				double c = Math.cos( an ), s = Math.sin( an ) * 0.8;
				b.px( cx + c * rr, cy + s * rr, 0xF2DCFF, a );
				b.px( cx + c * (rr - 1), cy + s * (rr - 1), 0xC47BF5, a );
				b.px( cx + c * (rr - 2), cy + s * (rr - 2), 0x8A3FD0, a );
				for (int l = 3; l < 11; l++) b.dither( cx + c * (rr - l), cy + s * (rr - l), 0x5A2394, (11 - l) / 13.0, a );
			}
			for (int n = 0; n < 7; n++){
				double an = n * 0.8976 + i * 0.5 + t * 0.7;
				sign( b, n * 3 + i, cx + Math.cos( an ) * (r - 9), cy + Math.sin( an ) * (r - 9) * 0.8, 0xFFFFFF, a );
			}
		}
		//the thought gathers in his head first
		double g = ph( t, 0, 0.2 ) * (1 - ph( t, 0.7, 1.1 ));
		if (g > 0) for (int j = -20; j <= 20; j++) for (int i = -26; i <= 26; i++){
			double d = Math.hypot( i / 26.0, j / 20.0 );
			if (d < 1) b.dither( cx + i, cy + j, d < 0.5 ? 0xE9C8FF : 0xA24AF0, (1 - d) * g * 1.2, 170 );
		}
	}

	public static final double SPIN = 1.4;
	/** What the blast leaves over the heads it reached. */
	public static void daze( Buf b, double x, double y, double t ){
		int a = (int)(255 * Math.min( 1, t * 8 ) * (1 - ph( t, 1.0, SPIN )));
		for (double s = 0; s < 13; s += 0.12){
			double r = 0.8 + s * 0.62, an = s + t * 11;
			b.px( x + Math.cos( an ) * r, y + Math.sin( an ) * r * 0.6, s < 5 ? 0xFFFFFF : s < 9 ? 0xE0B0FF : 0xA24AF0, a );
		}
		for (int n = 0; n < 3; n++) sign( b, n * 2 + 1, x + Math.cos( t * 4 + n * 2.1 ) * 13, y - 4 - t * 7 + Math.sin( t * 4 + n * 2.1 ) * 4, 0xD9A6FF, a );
	}

	public static final double ROAR = 1.5, ROAR_REACH = 150;
	/** The purple roar, three hard walls of sound with torn edges. */
	public static void roar( Buf b, double cx, double cy, double t ){
		for (int i = 0; i < 3; i++){
			double q = ph( t, 0.12 + i * 0.28, 0.80 + i * 0.28 );
			if (q <= 0 || q >= 1) continue;
			double r = 6 + (ROAR_REACH - 6) * q, thick = 5 + 9 * q;
			int a = (int)(255 * Math.min( 1, (1 - q) * 2 ));
			for (double an = 0; an < 6.2832; an += 0.55 / r){
				//torn teeth along the front
				double saw = Math.abs( ((an * 26 / 6.2832 + i * 0.37) % 1) - 0.5 ) * 2, rr = r + saw * (3 + 7 * q);
				double c = Math.cos( an ), s = Math.sin( an ) * 0.82;
				b.px( cx + c * rr, cy + s * rr, 0xFFFFFF, a );
				b.px( cx + c * (rr - 1), cy + s * (rr - 1), 0xE3B0FF, a );
				for (int l = 2; l < thick * 0.5; l++) b.px( cx + c * (rr - l), cy + s * (rr - l), 0xA040FF, a );
				for (int l = (int)(thick * 0.5); l < thick * 1.6; l++) b.dither( cx + c * (rr - l), cy + s * (rr - l), 0x5A1E96, 1 - l / (thick * 1.6), a );
			}
		}
		//lines torn out of the air
		if (t < 1.1) for (int n = 0; n < 40; n++){
			double an = hash( n, 21 ) * 6.283, q = (t * 1.9 + hash( n, 22 )) % 1, r = 20 + q * 125, l = 5 + 14 * q;
			for (double k = 0; k < l; k++) b.px( cx + Math.cos( an ) * (r + k), cy + Math.sin( an ) * (r + k) * 0.82, k > l * 0.6 ? 0xFFFFFF : 0xB060FF, (int)(200 * (1 - q)) );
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
