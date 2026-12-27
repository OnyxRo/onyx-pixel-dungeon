package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

import java.nio.ByteOrder;

//A tentacle that came up through the floor and stayed. All its pictures are painted once by CthulhuPaint into one sheet,
//and from there it is a monster sprite like any other
public class CthulhuArmSprite extends MobSprite {

	//one picture, and where the middle of the hole is in it
	private static final int W = 56, H = 64, HX = 28, HY = 50;
	//the pictures of one side, burst 4, idle 2, leaving 3, nothing 1, struck 13, leaning 4 for each of 4 ways
	private static final int BURST = 0, IDLE = 4, LEAVE = 6, EMPTY = 9, SINK = 10, LEAN = 23, SIDE = 39, COLS = 13;
	private static final int[][] WAYS = { {1,0}, {-1,0}, {0,1}, {0,-1} };

	private static SmartTexture sheet;

	/** Painted when the arena opens (FinalLevel.addVisuals), on the drawing thread. */
	public static synchronized SmartTexture sheet(){
		if (sheet != null && sheet.bitmap != null) return sheet;
		Pixmap all = new Pixmap( COLS * W, 6 * H, Pixmap.Format.RGBA8888 );
		java.nio.IntBuffer to = all.getPixels().duplicate().order( ByteOrder.BIG_ENDIAN ).asIntBuffer();
		for (int s = 0; s < 2; s++) for (int n = 0; n < SIDE; n++){
			CthulhuPaint.Buf b = new CthulhuPaint.Buf( W, H, -HX, -HY );
			paint( b, n, s == 0 ? 1 : -1 );
			int at = s * SIDE + n, x = at % COLS * W, y = at / COLS * H;
			for (int j = 0; j < H; j++){
				to.position( (y + j) * COLS * W + x );
				to.put( b.p, j * W, W );
			}
		}
		return sheet = new SmartTexture( all );
	}

	private static void paint( CthulhuPaint.Buf b, int n, int side ){
		if (n < IDLE) CthulhuPaint.stands( b, 0, 0, side, new int[]{ 20, -9, -4, 0 }[n], 0, 0, 0 );
		else if (n < LEAVE) CthulhuPaint.stands( b, 0, 0, side, IDLE - n, 0, 0, 0 );
		else if (n < EMPTY) CthulhuPaint.stands( b, 0, 0, side, new int[]{ 5, 14, 26 }[n - LEAVE], 0, 0, 0 );
		else if (n == EMPTY) return;
		else if (n < LEAN) CthulhuPaint.sinks( b, null, null, 0, 0, side, (n - SINK) * 0.1 + 0.05 );
		else {
			int[] way = WAYS[(n - LEAN) / 4];
			int f = (n - LEAN) % 4;
			CthulhuPaint.drags( b, 0, 0, side, way[0], way[1], f == 0 ? 0.34 : f == 1 ? 0.67 : 1, f == 3 ? 0.15 : 0.05 );
		}
	}

	private static TextureFilm film(){
		return new TextureFilm( sheet(), W, H );
	}

	private static Animation clip( int fps, boolean looped, int side, int... n ){
		Object[] f = new Object[n.length];
		for (int i = 0; i < n.length; i++) f[i] = n[i] + (side > 0 ? 0 : SIDE);
		return new Animation( fps, looped ).frames( film(), f );
	}

	/** Which way one leans that comes up in a cell, towards him. */
	public static int side( int cell ){ return cell % Dungeon.level.width() < 20 ? 1 : -1; }

	static Animation burst( int side ){ return clip( 15, false, side, BURST, BURST + 1, BURST + 2, BURST + 3 ); }
	static Animation pop( int side ){ return clip( 15, false, side, BURST, BURST + 1, BURST + 2, BURST + 3, IDLE, IDLE, IDLE, IDLE, LEAVE, LEAVE + 1, LEAVE + 2, EMPTY ); }
	static Animation lean( int side, int dx, int dy ){
		int w = 0;
		for (int i = 0; i < 4; i++) if (WAYS[i][0] == dx && WAYS[i][1] == dy) w = LEAN + i * 4;
		return clip( 15, true, side, w + 2, w + 3 );
	}

	/** Puts a picture from the sheet over a cell, with its hole in the middle of it. */
	static void place( Image im, int cell ){
		int w = Dungeon.level.width();
		im.x = cell % w * 16 + 8 - HX;
		im.y = cell / w * 16 + 8 - HY;
	}

	private int side = 1;
	private Animation burst, leave;

	public CthulhuArmSprite() {
		super();
		texture( sheet() );
		perspectiveRaise = 0;
		renderShadow = false;
		face( 1 );
	}

	private void face( int s ){
		side = s;
		idle = clip( 1, true, s, IDLE, IDLE + 1 );
		idle.delay = 0.75f;
		run = idle.clone();
		attack = burst( s );
		operate = zap = attack.clone();
		burst = burst( s );
		leave = clip( 15, false, s, LEAVE, LEAVE + 1, LEAVE + 2, EMPTY );
		die = clip( 20, false, s, SINK, SINK + 1, SINK + 2, SINK + 3, SINK + 4, SINK + 5, SINK + 6, SINK + 7, SINK + 8, SINK + 9, SINK + 10, SINK + 11, SINK + 12, EMPTY );
		play( idle );
	}

	@Override
	public void link( Char ch ) {
		face( side( ch.pos ) );
		super.link( ch );
		renderShadow = false; //linking turns it on, the picture has its own
	}

	@Override
	protected void setupMonsterUnknown() {
		//everybody knows whose it is
	}

	@Override
	public PointF worldToCamera( int cell ) {
		int w = Dungeon.level.width();
		return new PointF( cell % w * 16 + 8 - HX, cell / w * 16 + 8 - HY );
	}

	//he is tapped by his cell, the picture is far bigger than that
	@Override
	public boolean overlapsPoint( float px, float py ) {
		return px >= x + HX - 8 && px < x + HX + 8 && py >= y + HY - 8 && py < y + HY + 8;
	}

	/** It has just come up. */
	public void burst(){
		play( burst );
	}

	/** It goes back down on its own. */
	public void leave(){
		dropItem();
		play( leave );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == burst) idle();
		else if (anim == leave || anim == die) killAndErase();
		else super.onComplete( anim );
	}

	//what it took from the hero hangs from the tip
	private ItemSprite item;

	private void dropItem(){
		if (item != null) item.killAndErase();
		item = null;
	}

	@Override
	public void update() {
		super.update();
		Item i = ch instanceof CthulhuArm && ch.isAlive() ? ((CthulhuArm) ch).held() : null;
		if (i != null && item == null && parent != null){
			item = new ItemSprite( i );
			parent.add( item );
		} else if (i == null) dropItem();
		if (item != null){
			item.visible = visible;
			item.x = x + HX + 2.5f * side - item.width() / 2;
			item.y = y + HY - 33 - 6 - item.height() / 2;
		}
	}

	@Override
	public void die() {
		dropItem();
		super.die();
	}

	@Override
	public void kill() {
		dropItem();
		super.kill();
	}

	@Override
	public void turnTo( int from, int to ) {
		//never flipped
	}
}
