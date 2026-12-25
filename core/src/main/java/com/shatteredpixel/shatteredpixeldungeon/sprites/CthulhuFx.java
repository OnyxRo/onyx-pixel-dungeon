package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.nio.ByteOrder;

//A picture CthulhuPaint draws again every few frames, shown at its own place in the arena.
//The texture is only made once it is drawn, on the drawing thread, so it can be added from anywhere.
public abstract class CthulhuFx extends Image {

	protected static final float FPS = 20;

	protected CthulhuPaint.Buf buf;
	protected float time = 0, life;
	private int step = -1;
	private Pixmap pixmap;
	private SmartTexture tex;
	private Callback onEnd;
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

	protected abstract void paint( CthulhuPaint.Buf b, float t );

	/** Runs every frame before painting, false ends it early. */
	protected boolean tick( float dt ){ return true; }

	public CthulhuFx onEnd( Callback c ){
		onEnd = c;
		return this;
	}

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
			Callback c = onEnd;
			onEnd = null;
			if (c != null && !over) c.call();
			return;
		}
		int s = (int)(time * FPS);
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

	// ---- the ones that need nothing but a place

	public static CthulhuFx mind(){
		final double cx = CthulhuArt.EYE_X, cy = CthulhuArt.EYE_Y + 6, r = CthulhuPaint.MIND_REACH * 1.12;
		return new CthulhuFx( cx - r, cy - r * 0.82, cx + r, cy + r * 0.82, CthulhuPaint.MIND ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.mind( b, cx, cy, t ); }
		};
	}

	public static CthulhuFx roar(){
		final double cx = CthulhuArt.EYE_X, cy = CthulhuArt.EYES[1] + 14, r = CthulhuPaint.ROAR_REACH + 12;
		return new CthulhuFx( cx - r, cy - r * 0.84, cx + r, cy + r * 0.84, CthulhuPaint.ROAR ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.roar( b, cx, cy, t ); }
		};
	}

	//the target is tx, ty, inside these classes x and y are the picture's own place
	public static CthulhuFx daze( final double tx, final double ty ){
		return new CthulhuFx( tx - 18, ty - 22, tx + 18, ty + 12, CthulhuPaint.SPIN ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.daze( b, tx, ty, t ); }
		};
	}

	public static CthulhuFx beam( final double tx, final double ty ){
		final double ex = CthulhuArt.EYE_X, ey = CthulhuArt.EYE_Y;
		return new CthulhuFx( Math.min( ex, tx ) - 34, Math.min( ey, ty ) - 34, Math.max( ex, tx ) + 34, Math.max( ey, ty ) + 34, CthulhuPaint.BEAM ){
			@Override
			protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.beam( b, ex, ey, tx, ty, t ); }
		};
	}

	/** The light of his eyes, or of the eye in his split head. It follows somebody for as long as it is held on them. */
	public static abstract class Gaze extends CthulhuFx {
		public final boolean centre;
		private final double[] eyes;
		private final double ex, ey;
		private double tx, ty, end = 1e9;
		//the box it covers now, it only changes when the light leaves it
		private double x0, y0, x1, y1;

		public Gaze( double tx, double ty, boolean centre ){
			super( tx, ty, tx + 1, ty + 1, 1e9 );
			this.centre = centre;
			this.tx = tx;
			this.ty = ty;
			eyes = centre ? new double[]{ CthulhuArt.EYE_X, CthulhuArt.EYE_Y }
					: new double[]{ CthulhuArt.EYES[0], CthulhuArt.EYES[1], CthulhuArt.EYES[2], CthulhuArt.EYES[3] };
			ex = CthulhuArt.EYE_X;
			ey = centre ? CthulhuArt.EYE_Y : CthulhuArt.EYES[1];
			cover();
		}

		/** Where the light should be now, or null to let go. */
		protected abstract PointF target();

		public boolean held(){
			return alive && end > 1e8;
		}

		private void cover(){
			double l = Math.min( ex, tx ) - 40, t = Math.min( ey, ty ) - 34, r = Math.max( ex, tx ) + 40, b = Math.max( ey, ty ) + 34;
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
				} else {
					//a step behind, like something heavy turning
					double k = 1 - Math.exp( -dt * 14 );
					tx += (p.x - tx) * k;
					ty += (p.y - ty) * k;
					cover();
				}
			}
			return time < end + CthulhuPaint.GAZE - 1;
		}

		@Override
		protected void paint( CthulhuPaint.Buf b, float t ){
			if (centre) CthulhuPaint.gaze( b, eyes, tx, ty, t, end, 0xFFFFFF, 0xC070FF, 0x7A20C8 );
			else CthulhuPaint.gaze( b, eyes, tx, ty, t, end, 0xFFF0B0, 0xFF6A3A, 0xC01818 );
		}
	}

	/** The tentacle round his health bar. This one is the part in front, it carries the part behind with it. */
	public static class Bar extends CthulhuFx {
		public final CthulhuFx behind;
		private final double cx, cy, top, bottom, thick;
		private final int[] icon;
		private Callback onBreak;

		public Bar( double left, double cx, double cy, double top, double bottom, double thick, int[] icon, Callback onBreak ){
			super( left - 24, top - 24, cx + 60, bottom + 60, CthulhuPaint.BAR );
			this.cx = cx; this.cy = cy; this.top = top; this.bottom = bottom; this.thick = thick;
			this.icon = icon;
			this.onBreak = onBreak;
			behind = new CthulhuFx( left - 24, top - 24, cx + 60, bottom + 60, CthulhuPaint.BAR ){
				@Override
				protected void paint( CthulhuPaint.Buf b, float t ){
					CthulhuPaint.bar( b, new CthulhuPaint.Buf( 1, 1, 0, 0 ), Bar.this.cx, Bar.this.cy, Bar.this.top, Bar.this.bottom, Bar.this.thick, t, null );
				}
			};
		}

		/** How hard it squeezes right now, the bar trembles with it. */
		public boolean squeezing(){
			return time > 0.62f && time < CthulhuPaint.BAR_BREAK;
		}

		@Override
		protected boolean tick( float dt ){
			if (onBreak != null && time >= CthulhuPaint.BAR_BREAK){
				Callback c = onBreak;
				onBreak = null;
				c.call();
			}
			return true;
		}

		@Override
		protected void paint( CthulhuPaint.Buf b, float t ){
			CthulhuPaint.bar( new CthulhuPaint.Buf( 1, 1, 0, 0 ), b, cx, cy, top, bottom, thick, t, icon );
		}

		@Override
		public void destroy(){
			super.destroy();
			//the bar went away with the tentacle still on it, the status effect still goes
			if (onBreak != null){
				Callback c = onBreak;
				onBreak = null;
				c.call();
			}
		}
	}

	/** One of the eight floor tentacles, away from its resting picture. */
	public static class Arm extends CthulhuFx {
		public final CthulhuPaint.Arm arm;
		private float wait = 0;
		private CthulhuPaint.Arm.Act then;
		private Callback onHit;
		private float throwAt = -1;
		private double throwX, throwY;

		public Arm( int k ){
			super( CthulhuArt.TENTACLES[k][0] - 95, CthulhuArt.TENTACLES[k][1] - 95, CthulhuArt.TENTACLES[k][0] + 95, CthulhuArt.TENTACLES[k][1] + 24, 1e9 );
			arm = new CthulhuPaint.Arm( CthulhuArt.TENTACLES[k][0], CthulhuArt.TENTACLES[k][1] );
		}

		private void cover( double tx, double ty ){
			box( Math.min( arm.bx - 95, tx - 45 ), Math.min( arm.by - 95, ty - 45 ), Math.max( arm.bx + 95, tx + 45 ), Math.max( arm.by + 24, ty + 40 ) );
		}

		public synchronized void act( CthulhuPaint.Arm.Act a ){
			arm.start( a );
		}

		public synchronized void aim( double tx, double ty ){
			arm.aim( tx, ty );
			cover( tx, ty );
		}

		public synchronized void whip( float delay, Callback onHit ){
			wait = delay;
			then = CthulhuPaint.Arm.Act.WHIP;
			this.onHit = onHit;
		}

		public synchronized void grab( double x, double y ){
			aim( CthulhuArt.EYE_X, CthulhuArt.EYE_Y );
			arm.start( CthulhuPaint.Arm.Act.GRAB );
			throwAt = 1.0f;
			throwX = x;
			throwY = y;
		}

		@Override
		protected synchronized boolean tick( float dt ){
			//a slow frame must not skip over a whole whip
			for (float left = Math.min( dt, 0.25f ); left > 0; left -= 0.02f) arm.tick( Math.min( left, 0.02f ) );
			if (then != null && (wait -= dt) <= 0){
				arm.start( then );
				then = null;
			}
			if (onHit != null && then == null && arm.act == CthulhuPaint.Arm.Act.WHIP && arm.t >= CthulhuPaint.Arm.HIT){
				Callback c = onHit;
				onHit = null;
				c.call();
			}
			if (throwAt > 0 && arm.act == CthulhuPaint.Arm.Act.GRAB && arm.t >= throwAt){
				throwAt = -1;
				aim( throwX, throwY );
				arm.start( CthulhuPaint.Arm.Act.THROW );
			}
			return !arm.done();
		}

		/** Its slam has landed or is about to, nothing else may take it over. */
		public boolean whipping(){
			return then != null || onHit != null;
		}

		@Override
		protected synchronized void paint( CthulhuPaint.Buf b, float t ){
			arm.paint( b );
		}
	}
}
