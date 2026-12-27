package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.nio.ByteOrder;

//A picture CthulhuPaint draws again every few frames, shown at its own place in the arena.
//The texture is only made once it is drawn, on the drawing thread, so it can be added from anywhere.
public abstract class CthulhuFx extends Image {

	protected static final float FPS = 20;
	private static final int[][] T = CthulhuArt.TENTACLES;

	protected CthulhuPaint.Buf buf;
	protected float time = 0, life;
	private long step = -1;
	private Pixmap pixmap;
	private SmartTexture tex;
	private volatile boolean over = false;

	/** Covers a box of the world, from its top left corner. */
	public CthulhuFx( double x0, double y0, double x1, double y1, double life ){
		super();
		box( x0, y0, x1, y1 );
		this.life = (float) life;
	}

	protected final void box( double x0, double y0, double x1, double y1 ){
		x0 = Math.floor( x0 );
		y0 = Math.floor( y0 );
		buf = new CthulhuPaint.Buf( (int) Math.ceil( x1 - x0 ), (int) Math.ceil( y1 - y0 ), x0, y0 );
		x = (float) x0;
		y = (float) y0;
		step = -1;
	}

	/** Paints it again at this update, without waiting for its next step. */
	protected final void redraw(){
		step = -1;
	}

	protected abstract void paint( CthulhuPaint.Buf b, float t );

	/** Runs every frame before painting, false ends it early. */
	protected boolean tick( float dt ){ return true; }

	/** It is only painted again when this changes. */
	protected long step(){ return (long)(time * FPS); }

	/** Ends it at its next update. */
	public void stop(){
		over = true;
	}

	@Override
	public void update(){
		super.update();
		time += Game.elapsed;
		if (over || !tick( Game.elapsed ) || time >= life){
			free();
			killAndErase();
			return;
		}
		long s = step();
		if (s == step && tex != null) return;
		step = s;
		buf.clear();
		paint( buf, time );
		show();
	}

	private void show(){
		if (pixmap != null && (pixmap.getWidth() != buf.w || pixmap.getHeight() != buf.h)) free();
		boolean made = pixmap == null;
		if (made) pixmap = new Pixmap( buf.w, buf.h, Pixmap.Format.RGBA8888 );
		pixmap.getPixels().duplicate().order( ByteOrder.BIG_ENDIAN ).asIntBuffer().put( buf.p );
		if (made){
			tex = new SmartTexture( pixmap );
			texture( tex );
		} else {
			tex.bitmap( pixmap );
		}
	}

	private void free(){
		if (tex != null) tex.delete(); //gives the pixmap back too
		tex = null;
		texture = null;
		pixmap = null;
	}

	@Override
	public void draw(){
		if (texture != null) super.draw();
	}

	@Override
	public void destroy(){
		super.destroy();
		free();
	}

	// ---- waiting

	/** Calls back after a moment. His attacks hold the turn about as long as any monster's does, never for the whole picture. */
	public static class Wait extends Gizmo {
		private float left;
		private Callback then;

		public Wait( float seconds, Callback then ){
			left = seconds;
			this.then = then;
		}

		@Override
		public void update(){
			left -= Game.elapsed;
			if (left > 0 || then == null) return;
			Callback c = then;
			then = null;
			killAndErase();
			c.call();
		}
	}

	// ---- the ones that need nothing but a place

	public static CthulhuFx roar(){
		final double cx = CthulhuArt.EYE_X, cy = CthulhuArt.EYES[1] + 14, r = CthulhuPaint.ROAR_REACH + 12;
		return new CthulhuFx( cx - r, cy - r * 0.84, cx + r, cy + r * 0.84, CthulhuPaint.ROAR ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.roar( b, cx, cy, t ); }
		};
	}

	/** The tip of one of the eight while it stands at rest. */
	public static PointF tip( int k ){
		double[] p = CthulhuPaint.tip( T[k][0], T[k][1], k % 2 == 0 ? 1 : -1, 0, 0, 0 );
		return new PointF( (float) p[0], (float) p[1] );
	}

	/** c1, c2, c3 run from the pale middle to the edge. */
	public static CthulhuFx beam( final double fx, final double fy, final double tx, final double ty, final double wide, final int c1, final int c2, final int c3 ){
		double m = 20 + 26 * wide;
		return new CthulhuFx( Math.min( fx, tx ) - m, Math.min( fy, ty ) - m, Math.max( fx, tx ) + m, Math.max( fy, ty ) + m, 0.65 ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.beam( b, fx, fy, tx, ty, t, wide, c1, c2, c3 ); }
		};
	}

	/** The laser of a status effect. */
	public static CthulhuFx stream( final double fx, final double fy, final double tx, final double ty, final int[] c ){
		return new CthulhuFx( Math.min( fx, tx ) - 16, Math.min( fy, ty ) - 16, Math.max( fx, tx ) + 16, Math.max( fy, ty ) + 16, 0.8 ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.stream( b, fx, fy, tx, ty, t, c ); }
		};
	}

	/** His light on somebody who hides, out of the tips of the two of the eight nearest to them. It follows them for as long as it is held. */
	public static abstract class Gaze extends CthulhuFx {
		public final boolean purple;
		private final double[] from;
		private double tx, ty, end = 1e9;
		//the box it covers now, it only changes when the light leaves it
		private double x0, y0, x1, y1;

		public Gaze( double tx, double ty, boolean purple ){
			super( tx, ty, tx + 1, ty + 1, 1e9 );
			this.purple = purple;
			this.tx = tx;
			this.ty = ty;
			int a = -1, b = -1;
			for (int k = 0; k < T.length; k++){
				if (a < 0 || far( k ) < far( a )){ b = a; a = k; }
				else if (b < 0 || far( k ) < far( b )) b = k;
			}
			PointF p = tip( a ), q = tip( b );
			from = new double[]{ p.x, p.y, q.x, q.y };
			cover();
		}

		private double far( int k ){ return Math.hypot( T[k][0] - tx, T[k][1] - ty ); }

		/** Where the light should be now, or null to let go. */
		protected abstract PointF target();

		public boolean held(){
			return alive && end > 1e8;
		}

		private void cover(){
			double l = Math.min( Math.min( from[0], from[2] ), tx ) - 40, t = Math.min( Math.min( from[1], from[3] ), ty ) - 34,
					r = Math.max( Math.max( from[0], from[2] ), tx ) + 40, b = Math.max( Math.max( from[1], from[3] ), ty ) + 34;
			if (x1 > x0 && l >= x0 && t >= y0 && r <= x1 && b <= y1 && (x1 - x0) * (y1 - y0) < 2 * (r - l + 48) * (b - t + 48)) return;
			x0 = Math.floor( l / 48 ) * 48;
			y0 = Math.floor( t / 48 ) * 48;
			x1 = Math.ceil( r / 48 ) * 48;
			y1 = Math.ceil( b / 48 ) * 48;
			box( x0, y0, x1, y1 );
		}

		@Override
		protected boolean tick( float dt ){
			if (held()){
				PointF p = target();
				if (p == null){
					end = time;
				} else if (p.x != tx || p.y != ty){
					//always right on them, redrawn every frame while they move so they never leave the middle
					tx = p.x;
					ty = p.y;
					cover();
					redraw();
				}
			}
			return time < end + 0.25;
		}

		@Override
		protected void paint( CthulhuPaint.Buf b, float t ){
			if (purple) CthulhuPaint.gaze( b, from, tx, ty, t, end, 0xFFFFFF, 0xC070FF, 0x7A20C8, true );
			else CthulhuPaint.gaze( b, from, tx, ty, t, end, 0xFFF0B0, 0xFF6A3A, 0xC01818, false );
		}
	}

	// ---- the eight round him, while they do something

	/** One of the eight, away from its resting picture. It ends by itself once there is nothing left for it to do. */
	public static class Ring extends CthulhuFx {
		public static final int NONE = 0, RED = 1, WHIRL = 2;
		private static final float ROAR = 1.4f;
		private final int k;
		//the colour of the status effect it carries, or null
		public int[] dye;
		public int glow = NONE;
		//half of the time it stands a pixel higher, like the others
		public boolean up;
		private float glowAt = 0, roarAt = -9, sinkAt = -1;
		private int glowed = NONE;

		public Ring( int k ){
			super( T[k][0] - 34, T[k][1] - 78, T[k][0] + 34, T[k][1] + 18, 1e9 );
			this.k = k;
		}

		public void lash(){ roarAt = time; }

		/** He is dead, it goes down its hole after a while. */
		public void sink( float after ){ sinkAt = time + after; }

		@Override
		protected boolean tick( float dt ){
			if (glow != glowed){ glowed = glow; glowAt = time; }
			return dye != null || glow != NONE || time - roarAt < ROAR || (sinkAt >= 0 && time - sinkAt < 0.9f);
		}

		@Override
		protected void paint( CthulhuPaint.Buf b, float t ){
			int x = T[k][0], y = T[k][1], side = k % 2 == 0 ? 1 : -1;
			float r = t - roarAt;
			int down = sinkAt >= 0 && t > sinkAt ? (int)((t - sinkAt) * 10) * 5 : up ? -1 : 0;
			CthulhuPaint.TINT = dye;
			CthulhuPaint.FILL = 1;
			if (r < ROAR) CthulhuPaint.wriggles( b, x, y, side, CthulhuPaint.ph( r, 0, 0.3 ) * (1 - CthulhuPaint.ph( r, 1.1, 1.4 )), r + k * 0.13 );
			else CthulhuPaint.stands( b, x, y, side, down, 0, 0, 0 );
			CthulhuPaint.TINT = null;
			PointF p = tip( k );
			if (glow == RED) CthulhuPaint.gather( b, p.x, p.y, t - glowAt, 0xFFFFFF, 0xFFC8A0, 0xFF3A20 );
			else if (glow == WHIRL && dye != null) CthulhuPaint.vortex( b, p.x, p.y, t - glowAt, dye );
		}
	}

	// ---- the ones that come up through the floor. Their pictures are in CthulhuArmSprite

	/** One that bursts up and goes straight down again. */
	public static MovieClip pop( int cell ){
		MovieClip m = new MovieClip( CthulhuArmSprite.sheet() );
		int side = CthulhuArmSprite.side( cell );
		CthulhuArmSprite.place( m, cell );
		m.listener = new MovieClip.Listener() {
			@Override
			public void onComplete( MovieClip.Animation anim ) { m.killAndErase(); }
		};
		m.play( CthulhuArmSprite.pop( side ) );
		return m;
	}

	/** One that bursts up at the first cell and ploughs through the others. each runs as it gets to a cell, done at the end. */
	public static class Plough extends MovieClip {
		public interface Each { void at( int i ); }
		//the burst, then this long for every cell
		private static final float RISE = 0.22f, CELL = 0.07f;
		private final int[] cells;
		private final Each each;
		private Callback done;
		private final int side, dx, dy;
		private int next = 0;
		private float time = 0;
		private boolean leans = false;

		public Plough( int[] cells, Each each, Callback done ){
			super( CthulhuArmSprite.sheet() );
			this.cells = cells;
			this.each = each;
			this.done = done;
			int w = com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.width(), d = cells[1] - cells[0];
			dx = d == 1 ? 1 : d == -1 ? -1 : 0;
			dy = d == w ? 1 : d == -w ? -1 : 0;
			side = CthulhuArmSprite.side( cells[cells.length - 1] );
			CthulhuArmSprite.place( this, cells[0] );
			play( CthulhuArmSprite.burst( side ) );
		}

		@Override
		public void update(){
			super.update();
			if (done == null) return;
			time += Math.min( Game.elapsed, 0.1f );
			float far = Math.max( 0, (time - RISE) / CELL );
			if (far > 0 && !leans){
				leans = true;
				play( CthulhuArmSprite.lean( side, dx, dy ) );
			}
			far = Math.min( far, cells.length - 1 );
			CthulhuArmSprite.place( this, cells[0] );
			x += Math.round( far * 16 ) * dx;
			y += Math.round( far * 16 ) * dy;
			while (next < cells.length && next <= far) each.at( next++ );
			if (next < cells.length) return;
			Callback c = done;
			done = null;
			killAndErase();
			c.call();
		}
	}

	/** Every hole in the arena, one solid black shape over the void, and the cracks where something is about to come up. */
	public static class Voids extends CthulhuFx {
		private final FinalLevel level;
		private long now = 0;
		private float since = 0;

		public Voids( FinalLevel level ){
			super( 0, 0, 41 * 16, 41 * 16, 1e9 );
			this.level = level;
		}

		@Override
		protected long step(){
			long h = 7;
			int[] a = level.holes(), c = level.cracking();
			for (int i : a) h = h * 31 + i;
			h = h * 31 + 5;
			for (int i : c) h = h * 31 + i;
			if (h != now){
				now = h;
				since = time;
			}
			return h * 8 + (c.length == 0 ? 0 : Math.min( 4, (int)((time - since) * 10) ));
		}

		@Override
		protected void paint( CthulhuPaint.Buf b, float t ){
			int[] a = level.holes();
			int[][] at = new int[a.length][];
			for (int i = 0; i < a.length; i++) at[i] = new int[]{ a[i] % 41 * 16 + 8, a[i] / 41 * 16 + 8 };
			CthulhuPaint.voids( b, at, 5 );
			for (int c : level.cracking())
				CthulhuPaint.cracking( b, c * 7 % CthulhuPaint.CRACKS, c % 41 * 16 + 8, c / 41 * 16 + 8, Math.min( 1, (time - since) * 2.5 ) );
		}
	}

	// ---- over the interface

	/**
	 * A tentacle comes in from the right edge of the screen, over the buttons, and winds round something there. It pulls it
	 * out of the screen, or squeezes it until it bursts and leaves in its colour. Everything is in interface pixels.
	 */
	public static class Grab extends CthulhuFx {
		private static final float REACH = 0.35f, HOLD = 0.45f, SQUEEZE = 0.4f, PULL = 0.4f;
		private final double x0, y0, cx, cy, rx, ry, thick;
		private final Image taken;
		private final int[] dye;
		private Callback onBreak;

		/** Pulls the picture away with it. */
		public Grab( double edge, double cx, double cy, double r, Image taken ){
			this( edge, cx, cy, r, 1.2, taken, null, null );
		}

		/** Crushes what is there, onBreak runs when it bursts. */
		public Grab( double edge, double cx, double cy, double r, int[] dye, Callback onBreak ){
			this( edge, cx, cy, r, 0, null, dye, onBreak );
		}

		private Grab( double edge, double cx, double cy, double r, double thick, Image taken, int[] dye, Callback onBreak ){
			super( cx - r - 16, cy - r - 16, edge + 2, cy + r + 34, HOLD + PULL + (dye != null ? SQUEEZE : 0) );
			x0 = edge + 10;
			y0 = cy + r + 6;
			this.cx = cx; this.cy = cy; this.thick = thick;
			rx = ry = r;
			this.taken = taken;
			this.dye = dye;
			this.onBreak = onBreak;
		}

		/** Whatever it holds trembles now. */
		public boolean squeezing(){
			return alive && dye != null && time > HOLD && time < HOLD + SQUEEZE;
		}

		//how far it has pulled, from 0 to 1
		private double pulled( float t ){
			double u = CthulhuPaint.ph( t, dye != null ? HOLD + SQUEEZE : HOLD, life );
			return u * u;
		}

		@Override
		protected boolean tick( float dt ){
			if (onBreak != null && time >= HOLD + SQUEEZE) burst();
			return true;
		}

		private void burst(){
			Callback c = onBreak;
			onBreak = null;
			if (c != null) c.call();
		}

		@Override
		protected void paint( CthulhuPaint.Buf b, float t ){
			boolean broken = dye != null && t >= HOLD + SQUEEZE;
			double go = pulled( t ) * (x0 - cx + rx + 12), tight = dye == null ? 1 : 1 - 0.45 * CthulhuPaint.ph( t, HOLD, HOLD + SQUEEZE );
			if (broken && t < HOLD + SQUEEZE + 0.25f) CthulhuPaint.puddle( b, cx, cy, t - HOLD - SQUEEZE, dye );
			CthulhuPaint.coil( b, x0, y0, cx + go, cy, rx * tight, ry * tight, CthulhuPaint.ph( t, 0, REACH ), thick, broken ? dye : null );
		}

		@Override
		public void draw(){
			if (taken != null){
				taken.camera = camera;
				taken.x = (float)(cx - taken.width() / 2 + Math.round( pulled( time ) * (x0 - cx + rx + 12) ));
				taken.y = (float)(cy - taken.height() / 2);
				taken.update();
				taken.draw();
			}
			super.draw();
		}

		@Override
		public void destroy(){
			super.destroy();
			if (taken != null) taken.destroy();
			//the screen went away with it still there, what it was crushing still goes
			burst();
		}
	}
}
