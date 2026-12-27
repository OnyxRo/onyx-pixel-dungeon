package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuDodge;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Signal;

import java.util.HashSet;

//The look of the eye on the screen (CthulhuDodge). The hero's own sprite runs where the keys, the stick or a held finger or
//mouse say, with a small heart where they can be hit. The turn is the eye's the whole time, so nothing else moves.
//While a game window is open it waits.
public class CthulhuDodgeView extends CthulhuFx {

	private static final int BOX = 100;

	private final CthulhuEye eye;
	private final CthulhuDodge game;
	//the middle of the room, in the world
	private final float mx, my;
	private final HashSet<GameAction> held = new HashSet<>();
	private PointerArea touch;
	private PointF finger;
	private boolean done = false, running = false;
	private int burning = 0, warned = 0;

	/** The screenshot tour steers with this, x and y from -1 to 1. */
	public static float[] steer = null;

	private final Signal.Listener<KeyEvent> keys = new Signal.Listener<KeyEvent>() {
		@Override
		public boolean onSignal( KeyEvent e ) {
			GameAction a = KeyBindings.getActionForKey( e );
			//the game menu and the zoom still work, nothing else does
			if (a == SPDAction.BACK || a == SPDAction.ZOOM_IN || a == SPDAction.ZOOM_OUT) return false;
			if (e.pressed) held.add( a );
			else held.remove( a );
			return true;
		}
	};

	public CthulhuDodgeView( CthulhuEye eye, CthulhuDodge game, float mx, float my ){
		super( mx - BOX, my - BOX, mx + BOX, my + BOX, 1e9 );
		this.eye = eye;
		this.game = game;
		this.mx = mx;
		this.my = my;
		KeyEvent.addKeyListener( keys );
		touch = new PointerArea( 0, 0, 1, 1 ){
			@Override
			protected void onPointerDown( PointerEvent e ) { finger = e.current; }
			@Override
			protected void onPointerUp( PointerEvent e ) { finger = null; }
			@Override
			protected void onDrag( PointerEvent e ) { finger = e.current; }
		};
		GameScene.overUi( touch );
		touch.width = touch.camera.width;
		touch.height = touch.camera.height;
	}

	@Override
	protected long step(){ return (long)(time * 30); }

	private static boolean held( HashSet<GameAction> h, GameAction... any ){
		for (GameAction a : any) if (h.contains( a )) return true;
		return false;
	}

	private float[] direction(){
		if (steer != null) return steer;
		float dx = 0, dy = 0;
		if (held( held, SPDAction.W, SPDAction.NW, SPDAction.SW )) dx--;
		if (held( held, SPDAction.E, SPDAction.NE, SPDAction.SE )) dx++;
		if (held( held, SPDAction.N, SPDAction.NW, SPDAction.NE )) dy--;
		if (held( held, SPDAction.S, SPDAction.SW, SPDAction.SE )) dy++;
		PointF stick = ControllerHandler.leftStickPosition;
		if (dx == 0 && dy == 0 && Math.hypot( stick.x, stick.y ) > 0.25){
			dx = stick.x;
			dy = stick.y;
		}
		if (dx == 0 && dy == 0 && finger != null){
			PointF p = Camera.main.screenToCamera( (int) finger.x, (int) finger.y );
			dx = p.x - mx - game.x;
			dy = p.y - my - game.y;
			//slower once it is nearly there, so it does not shake
			float far = (float) Math.hypot( dx, dy );
			if (far < 3){
				dx /= 3;
				dy /= 3;
			}
		}
		return new float[]{ dx, dy };
	}

	@Override
	protected boolean tick( float dt ){
		Hero hero = Dungeon.hero;
		if (done || hero == null || hero.sprite == null) return false;
		if (GameScene.showingWindow()){
			held.clear();
			finger = null;
			touch.active = false;
			return true;
		}
		touch.active = true;
		GameScene.hideButtons( true );
		boolean wide = Camera.main.width >= BOX * 2 - 10 && Camera.main.height >= BOX * 2 - 10;
		if (wide) Camera.main.panTo( new PointF( mx, my ), 4f );
		else if (Camera.main.followTarget() != hero.sprite) Camera.main.panFollow( hero.sprite, 8f );

		float[] d = direction();
		int before = game.wave;
		//a slow moment on the computer is not a jump into the light
		float hurt = game.update( Math.min( dt, 0.05f ), d[0], d[1] );
		if (game.wave != before) eye.waveStarts( game.wave );
		eye.HP = Math.max( 1, Math.round( eye.HT * game.left() ) );
		sounds();
		stand( hero );
		boolean runs = d[0] != 0 || d[1] != 0;
		if (runs != running){
			running = runs;
			hero.sprite.play( runs ? hero.sprite.run : hero.sprite.idle );
		}
		if (d[0] != 0) hero.sprite.flipHorizontal = d[0] < 0;
		if (hurt > 0) eye.burn( hurt );
		if (!hero.isAlive() || game.won()){
			finish( hero );
			return false;
		}
		return true;
	}

	private void sounds(){
		int b = 0, w = 0;
		boolean big = false;
		for (CthulhuDodge.Beam m : game.beams){
			if (m.age < m.warn) w++;
			else if (m.burns( m.age )){
				b++;
				if (m.half > 20) big = true;
			}
		}
		if (b > burning){
			Sample.INSTANCE.play( Assets.Sounds.RAY, 0.6f, big ? 0.6f : 1.3f );
			if (big) Camera.main.shake( 2, 0.5f );
		}
		if (w > warned) Sample.INSTANCE.play( Assets.Sounds.MISS, 0.35f, 1.8f );
		burning = b;
		warned = w;
	}

	//the heart is on their chest
	private void stand( Hero hero ){
		CharSprite s = hero.sprite;
		s.x = Math.round( mx + game.x - s.width() / 2 );
		s.y = Math.round( my + game.y + 6 - s.height() );
	}

	private void finish( Hero hero ){
		if (done) return;
		done = true;
		letGo();
		hero.sprite.idle();
		Camera.main.panFollow( hero.sprite, 5f );
		eye.lookedAway( Math.round( game.x / 16 ), Math.round( game.y / 16 ) );
	}

	private void letGo(){
		if (touch != null) GameScene.hideButtons( false );
		KeyEvent.removeKeyListener( keys );
		if (touch != null){
			touch.killAndErase();
			touch.destroy();
			touch = null;
		}
	}

	@Override
	public void destroy(){
		letGo();
		super.destroy();
	}

	// ---- the picture

	private static final int[] RED = { 0xFFF0D8, 0xFF5A30, 0xB01818 }, PURPLE = { 0xFFFFFF, 0xC070FF, 0x7A20C8 };

	@Override
	protected void paint( CthulhuPaint.Buf b, float t ){
		for (CthulhuDodge.Beam m : game.beams.toArray( new CthulhuDodge.Beam[0] )) if (m.age < m.warn) light( b, m );
		for (CthulhuDodge.Beam m : game.beams.toArray( new CthulhuDodge.Beam[0] )) if (m.age >= m.warn) light( b, m );
		for (CthulhuDodge.Beam m : game.beams.toArray( new CthulhuDodge.Beam[0] )) if (m.small) lid( b, m );
		if (!game.safe() || (int)(t * 12) % 2 == 0) heart( b, mx + Math.round( game.x ), my + Math.round( game.y ) );
	}

	private void light( CthulhuPaint.Buf b, CthulhuDodge.Beam m ){
		int[] c = m.purple ? PURPLE : RED;
		float age = m.age;
		boolean warn = age < m.warn, over = age >= m.warn + m.burn;
		float a = m.angle( age ), dx = (float) Math.cos( a ), dy = (float) Math.sin( a ), ox = m.x( age ), oy = m.y( age );
		int dash = (int)(age * 24);
		for (int j = 0; j < b.h; j++) for (int i = 0; i < b.w; i++){
			float px = i - BOX + 0.5f, py = j - BOX + 0.5f;
			if (px * px + py * py > 94 * 94) continue;
			float s = (px - ox) * dx + (py - oy) * dy;
			if (s < 0) continue;
			float v = Math.abs( (py - oy) * dx - (px - ox) * dy );
			if (v > m.half + 1) continue;
			double wx = i + b.ox, wy = j + b.oy;
			if (warn){
				//where it will be, both edges and a moving line of dashes down the middle
				if (v < 0.6f && ((int) s - dash & 7) < 5) b.px( wx, wy, c[1], 255 );
				else if (v > m.half - 0.5f && v <= m.half + 0.5f && ((int) s & 3) == 0) b.px( wx, wy, c[2], 255 );
				else if (m.half > 12) b.dither( wx, wy, c[2], 0.2 * age / m.warn, 255 );
			} else {
				float w = over ? m.half * 0.35f : m.half;
				//a wide one keeps its edge as thin as the others
				float in = w - v;
				if (in < 0) continue;
				if (over) b.px( wx, wy, c[2], 255 );
				else if (m.half > 30){
					//a whole wall of it is dark with a bright edge, or nothing else could be seen
					b.px( wx, wy, in < 2 ? c[0] : in < 4 ? c[1] : c[2], 255 );
					if (in >= 4) b.dither( wx, wy, c[1], Math.max( 0, 0.55 - in / 70 ) * (0.8 + 0.2 * Math.sin( s * 0.12 - age * 14 )), 255 );
				}
				else if (in < 1.2f) b.px( wx, wy, c[2], 255 );
				else if (in < (m.half > 12 ? 4 : m.half * 0.55f)) b.px( wx, wy, c[1], 255 );
				else b.px( wx, wy, c[0], 255 );
			}
		}
	}

	//a small eye that opens in the wall and looks along its light
	private void lid( CthulhuPaint.Buf b, CthulhuDodge.Beam m ){
		float x = m.x( m.age ), y = m.y( m.age ), r = (float) Math.hypot( x, y );
		if (r > 88){ x *= 88 / r; y *= 88 / r; }
		int open = (int) Math.min( 4, m.age * 24 );
		if (m.age > m.warn + m.burn) open = 1;
		float a = m.angle( m.age );
		int lx = (int) Math.round( Math.cos( a ) * 2 ), ly = (int) Math.round( Math.sin( a ) );
		int cx = Math.round( mx + x ), cy = Math.round( my + y );
		for (int j = -5; j <= 5; j++) for (int i = -7; i <= 7; i++){
			double in = i * i / 36.0 + j * j / ((open + 0.4) * (open + 0.4)), out = i * i / 49.0 + j * j / ((open + 1.4) * (open + 1.4));
			if (in <= 1){
				int ix = i - lx, iy = j - ly;
				b.px( cx + i, cy + j, ix == 0 && Math.abs( iy ) < 3 ? 0x120818 : ix * ix + iy * iy <= 7 ? (m.purple ? 0xA040E8 : 0xD83020) : 0xF0E0D0, 255 );
			} else if (out <= 1) b.px( cx + i, cy + j, 0x120818, 255 );
		}
	}

	private static final String[] HEART = { ".oo.oo.", "o##o##o", "o#####o", "o#####o", ".o###o.", "..o#o..", "...o..." };

	private static void heart( CthulhuPaint.Buf b, float x, float y ){
		for (int j = 0; j < 7; j++) for (int i = 0; i < 7; i++){
			char c = HEART[j].charAt( i );
			if (c != '.') b.px( x + i - 3, y + j - 3, c == '#' ? 0xFF2040 : 0x200810, 255 );
		}
	}
}
