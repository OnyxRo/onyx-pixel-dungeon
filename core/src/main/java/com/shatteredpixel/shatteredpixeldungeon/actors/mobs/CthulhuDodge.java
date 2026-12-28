package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import java.util.ArrayList;
import java.util.Random;

//The look of the eye (Onyx, 2026-12-27, after the Sans fight in Undertale). No turns and no attacking. The hero runs
//freely round the room while light comes out of the eye and the walls, and it is won by being alive at the end.
//Only the rules are in here, so the test can play it (scripts/test/CthulhuDodgeTest). CthulhuDodgeView draws it and
//reads the keys. Places are pixels from the middle of the room, y goes down.
public class CthulhuDodge {

	/** The room the hero can stand in, and how fast they run, in pixels a second. */
	public static final float REACH = 84, SPEED = 115;
	/** The big eye. */
	public static final float EYE_X = 0, EYE_Y = -48;
	//how much of the hero counts, as small as the heart that shows it
	public static final float BODY = 2.5f;
	//after a hit nothing hurts for a moment
	private static final float SAFE = 0.9f;
	//where the small eyes open, in the walls
	private static final float WALL = 92;

	/** Light along a line. First a thin line shows where it will be, then it burns. */
	public static class Beam {
		public final float x, y, angle, half, warn, burn;
		public final boolean purple;
		//only while it burns
		public float spin = 0, vx = 0, vy = 0;
		/** Out of a small eye in the wall, and not out of the big one or the middle. */
		public boolean small = true;
		public float age = 0;

		Beam( double x, double y, double angle, double half, double warn, double burn, boolean purple ){
			this.x = (float) x; this.y = (float) y; this.angle = (float) angle; this.half = (float) half;
			this.warn = (float) warn; this.burn = (float) burn; this.purple = purple;
		}

		public boolean burns( float t ){ return t >= warn && t < warn + burn; }
		private float moved( float t ){ return Math.max( 0, Math.min( burn, t - warn ) ); }
		public float x( float t ){ return x + vx * moved( t ); }
		public float y( float t ){ return y + vy * moved( t ); }
		public float angle( float t ){ return angle + spin * moved( t ); }

		/** How far a place is from the middle of the light at an age, or a lot when it is behind it. */
		public float off( float px, float py, float t ){
			float a = angle( t ), dx = (float) Math.cos( a ), dy = (float) Math.sin( a );
			px -= x( t );
			py -= y( t );
			float along = px * dx + py * dy;
			return along < -half ? 999 : Math.abs( py * dx - px * dy );
		}

		public boolean hits( float px, float py, float t ){
			return burns( t ) && off( px, py, t ) < half + BODY;
		}
	}

	private static class Later {
		final float at;
		final Runnable what;
		Later( double at, Runnable what ){ this.at = (float) at; this.what = what; }
	}

	/** Where the hero is. */
	public float x = 0, y = 64;
	public final ArrayList<Beam> beams = new ArrayList<>();
	/** Counts up with every wave, the first is 1. */
	public int wave;
	private float time = 0, total = 0, waveEnds = 1.2f, safe = 0;
	private final ArrayList<Later> later = new ArrayList<>();
	private final Random random;

	private static final float[] LONG = { 4.2f, 4.8f, 5.2f, 6.4f, 4.6f, 5.6f, 7f, 6.6f, 13.5f };
	public static final int WAVES = LONG.length;
	private static final float BREATH = 0.7f;

	public CthulhuDodge( long seed, int wave ){
		random = new Random( seed );
		this.wave = wave;
		for (int i = 0; i < wave && i < WAVES; i++) total += LONG[i];
	}

	public boolean won(){ return wave >= WAVES && time >= waveEnds && beams.isEmpty(); }

	/** How much of it is left, from 1 to 0. */
	public float left(){
		float all = 0;
		for (float f : LONG) all += f;
		float gone = total - Math.max( 0, wave > 0 ? Math.min( waveEnds - time, LONG[wave - 1] ) : 0 );
		return Math.max( 0, Math.min( 1, 1 - gone / all ) );
	}

	public boolean safe(){ return safe > 0; }

	/** Whether the hero can be here. */
	public static boolean open( float x, float y ){
		if (x * x + y * y > REACH * REACH) return false;
		if (Math.abs( x - EYE_X ) < 11 && Math.abs( y - EYE_Y ) < 9) return false;
		//the room is made of cells and the corners of its wall stick out
		int cx = Math.round( x / 16 ), cy = Math.round( y / 16 );
		return cx * cx + cy * cy <= 5.4f * 5.4f;
	}

	/** One moment. Returns how much of their full health a hit takes, or 0. */
	public float update( float dt, float dirX, float dirY ){
		time += dt;
		safe -= dt;
		float len = (float) Math.sqrt( dirX * dirX + dirY * dirY );
		if (len > 1){ dirX /= len; dirY /= len; }
		float nx = x + dirX * SPEED * dt, ny = y + dirY * SPEED * dt;
		//along a wall they slide
		if (open( nx, ny )){ x = nx; y = ny; }
		else if (open( nx, y )) x = nx;
		else if (open( x, ny )) y = ny;

		if (time >= waveEnds && wave < WAVES && beams.isEmpty()){
			total += LONG[wave];
			start( wave++ );
			waveEnds = time + LONG[wave - 1] + BREATH;
		}
		for (int i = 0; i < later.size(); i++){
			Later l = later.get( i );
			if (l.at > time) continue;
			later.remove( i-- );
			l.what.run();
		}
		float hurt = 0;
		for (int i = 0; i < beams.size(); i++){
			Beam b = beams.get( i );
			b.age += dt;
			if (b.age > b.warn + b.burn + 0.15f) beams.remove( i-- );
			else if (b.hits( x, y, b.age )) hurt = Math.max( hurt, b.purple ? 0.15f : 0.11f );
		}
		if (hurt <= 0 || safe > 0) return 0;
		safe = SAFE;
		return hurt;
	}

	// ---- what it does

	private void in( double seconds, Runnable what ){
		later.add( new Later( time + seconds, what ) );
	}

	private Beam add( Beam b ){
		beams.add( b );
		return b;
	}

	private double to( double fx, double fy ){
		return Math.atan2( y - fy, x - fx );
	}

	//out of the big eye, at the hero
	private void stare( double off, double half, double warn, double burn ){
		add( new Beam( EYE_X, EYE_Y, to( EYE_X, EYE_Y ) + off, half, warn, burn, true ) ).small = false;
	}

	//out of a small eye anywhere in the wall, at the hero
	private void glance( double warn ){
		double a = random.nextDouble() * Math.PI * 2, fx = Math.cos( a ) * WALL, fy = Math.sin( a ) * WALL;
		add( new Beam( fx, fy, to( fx, fy ), 4, warn, 0.22, false ) );
	}

	//through the hero, both ways
	private void cross( boolean slanted, double warn ){
		for (int i = 0; i < 2; i++){
			double a = Math.PI / 2 * i + (slanted ? Math.PI / 4 : 0);
			//from the wall behind them
			double dx = Math.cos( a ), dy = Math.sin( a ), along = x * dx + y * dy;
			add( new Beam( x - dx * (along + WALL), y - dy * (along + WALL), a, 5, warn, 0.28, false ) );
		}
	}

	//side by side down or across the whole room
	private void bars( boolean down, double gap, double shift, double half, double warn, double burn, boolean purple ){
		for (double at = -gap * 5 + shift; at < WALL; at += gap){
			if (at < -WALL) continue;
			add( down ? new Beam( at, -WALL, Math.PI / 2, half, warn, burn, purple ) : new Beam( -WALL, at, 0, half, warn, burn, purple ) );
		}
	}

	//out of the middle of the room, turning
	private void wheel( int arms, double spin, double half, double warn, double burn ){
		double from = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < arms; i++){
			Beam b = add( new Beam( 0, 0, from + Math.PI * 2 * i / arms, half, warn, burn, true ) );
			b.spin = (float) spin;
			b.small = false;
		}
	}

	private void start( int w ){
		switch (w){
			case 0: //it finds them
				for (int i = 0; i < 7; i++) in( i * 0.52, () -> stare( 0, 5, 0.55, 0.25 ) );
				break;
			case 1:
				for (int i = 0; i < 6; i++){
					final boolean slanted = i % 2 == 1;
					in( i * 0.7, () -> cross( slanted, 0.6 ) );
				}
				break;
			case 2:
				for (int i = 0; i < 6; i++){
					final int n = i;
					in( i * 0.78, () -> bars( n / 2 % 2 == 0, 26, n % 2 * 13, 5, 0.62, 0.25, false ) );
				}
				break;
			case 3: //round it one way, then the other
				wheel( 3, 0.95, 4, 0.9, 2.1 );
				in( 3.2, () -> wheel( 3, -1.1, 4, 0.9, 2.1 ) );
				for (int i = 0; i < 5; i++) in( 1.3 + i * 1.05, () -> glance( 0.7 ) );
				break;
			case 4: //never stand still
				for (int i = 0; i < 17; i++) in( i * 0.24, () -> glance( 0.5 ) );
				break;
			case 5: //both ways at once
				for (int i = 0; i < 6; i++){
					final int n = i;
					in( i * 0.85, () -> {
						bars( true, 34, n % 2 * 17, 5, 0.7, 0.25, false );
						bars( false, 34, (n / 2 % 2) * 17, 5, 0.7, 0.25, false );
					} );
				}
				break;
			case 6: { //the walls of light leave a way that moves, and they are shot at along it
				final double mid = Math.max( -26, Math.min( 26, x ) ), drift = mid > 0 ? -1 : 1;
				for (int side = -1; side <= 1; side += 2){
					Beam b = add( new Beam( mid + side * (24 + 44), -WALL, Math.PI / 2, 44, 1.1, 5.4, true ) );
					b.vx = (float)(drift * 9);
					b.small = false;
				}
				for (int i = 0; i < 7; i++) in( 1.2 + i * 0.72, () -> {
					boolean left = random.nextBoolean();
					add( new Beam( left ? -WALL : WALL, y, left ? 0 : Math.PI, 7, 0.6, 0.25, false ) );
				} );
				break;
			}
			case 7:
				wheel( 5, random.nextBoolean() ? 0.55 : -0.55, 3.5, 1, 5 );
				for (int i = 0; i < 6; i++) in( 1.2 + i * 0.82, () -> stare( 0, 4, 0.65, 0.22 ) );
				break;
			default: //everything, and then one last long look
				wheel( 2, 0.8, 4, 0.9, 4 );
				for (int i = 0; i < 7; i++) in( 0.9 + i * 0.6, () -> glance( 0.6 ) );
				for (int i = 0; i < 5; i++){
					final int n = i;
					in( 5.2 + i * 0.75, () -> {
						bars( n % 2 == 0, 30, n / 2 % 2 * 15, 5, 0.62, 0.22, false );
						if (n % 2 == 1) stare( 0, 4, 0.62, 0.22 );
					} );
				}
				for (int i = 0; i < 6; i++) in( 9.1 + i * 0.3, () -> stare( 0, 5, 0.5, 0.2 ) );
				in( 11.2, () -> stare( 0, 24, 1, 1.2 ) );
		}
	}
}
