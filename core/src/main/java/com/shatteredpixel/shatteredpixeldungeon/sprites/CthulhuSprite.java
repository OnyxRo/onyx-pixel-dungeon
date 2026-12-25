/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2021 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint.Arm.Act;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

//Cthulhu. His face and body are pictures from the animation page in art-for-design/cthulhu-animations, one sheet each for
//his face, the third eye tearing open, the head splitting and his death, fixed over the pit whatever cell he is linked to.
//Everything he does in the fight is drawn live over that (CthulhuPaint, CthulhuFx). His eight floor tentacles rest as
//pictures (arms.png), and one that has something to do becomes a drawn one until it is done.
public class CthulhuSprite extends CharSprite {

	public static final String DIR = "sprites/cthulhu/";

	private static final int ARM_W = 40, ARM_H = 46;

	//the frames of split.png, the crack opening
	private static final int[] SPLIT = {0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19};

	private Animation idle1, idle3, eye, split;
	private int phase = 1;

	private final Image[] resting = new Image[8];
	private final CthulhuFx.Arm[] live = new CthulhuFx.Arm[8];
	private CthulhuFx charge;
	private float tremble = 0;
	private float baseX;

	public CthulhuSprite() {
		super();
		perspectiveRaise = 0;

		idle1 = sheet( "idle1", CthulhuArt.IDLE1, true );
		idle3 = sheet( "idle3s", CthulhuArt.IDLE3, true );
		eye = sheet( "eye", CthulhuArt.EYE, false );
		//faster than the page
		eye.delay = 1f / 30f;
		split = sheet( "split", SPLIT, false );
		die = sheet( "death", CthulhuArt.DEATH, false );
		for (int k = 0; k < 8; k++) resting[k] = new Image( DIR + "arms.png", k * ARM_W, 0, ARM_W, ARM_H );

		idle = idle1;
		run = idle1;
		//never played, but CharSprite treats finishing these as an attack or an action, so they must not be the looping idle
		attack = idle1.clone(); attack.looped = false;
		operate = attack.clone();
		zap = attack.clone();
		play( idle );
	}

	private static class Sheet extends Animation {
		final SmartTexture tex;
		Sheet( SmartTexture tex, boolean looped ){
			super( 12, looped );
			this.tex = tex;
		}
	}

	private static Sheet sheet( String name, int[] seq, boolean looped ){
		SmartTexture tx = TextureCache.get( DIR + name + ".png" );
		TextureFilm film = new TextureFilm( tx, CthulhuArt.BOSS_W, CthulhuArt.BOSS_H );
		Sheet a = new Sheet( tx, looped );
		a.frames = new RectF[seq.length];
		for (int i = 0; i < seq.length; i++) a.frames[i] = film.get( seq[i] );
		return a;
	}

	@Override
	public synchronized void play( Animation anim, boolean force ) {
		if (anim instanceof Sheet){
			Sheet s = (Sheet) anim;
			if (texture != s.tex) texture( s.tex );
			PointF base = worldToCamera( ch != null ? ch.pos : 21 * 41 + 20 );
			x = baseX = base.x;
			y = base.y;
			if (anim == die) for (CthulhuFx.Arm a : live) if (a != null) a.stop();
		}
		super.play( anim, force );
	}

	//the head alone, for the monster info window and the boss bar
	private boolean portrait = false;
	public void portrait(){
		portrait = true;
		play( idle1 );
		paused = true;
		frame( ((Sheet) idle1).tex.uvRect( 46, 42, 134, 130 ) );
		scale.set( 0.5f );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof Cthulhu) phase( ((Cthulhu) ch).phase() );
	}

	//the picture is fixed over the pit, whatever cell he is linked to
	@Override
	public PointF worldToCamera( int cell ) {
		int w = Dungeon.level.width();
		return new PointF( CthulhuArt.BOSS_X + (cell % w - 20) * 16, CthulhuArt.BOSS_Y + (cell / w - 21) * 16 );
	}

	@Override
	public void turnTo( int from, int to ) {
		//never flipped
	}

	@Override
	public void draw() {
		//the resting tentacles stand behind his body. The death sheet has its own
		if (!portrait && curAnim != die){
			int row = curAnim == idle && CthulhuArt.IDLE1[curFrame % CthulhuArt.IDLE1.length] >= 2 ? 1 : 0;
			for (int k = 0; k < 8; k++){
				if (live[k] != null) continue;
				Image im = resting[k];
				im.frame( k * ARM_W, row * ARM_H, ARM_W, ARM_H );
				im.x = baseX - CthulhuArt.BOSS_X + CthulhuArt.TENTACLES[k][0] - ARM_W / 2f;
				im.y = y - CthulhuArt.BOSS_Y + CthulhuArt.TENTACLES[k][1] - ARM_H + 7;
				im.camera = camera();
				im.rm = rm; im.gm = gm; im.bm = bm; im.am = am;
				im.ra = ra; im.ga = ga; im.ba = ba; im.aa = aa;
				im.update();
				im.draw();
			}
		}
		super.draw();
	}

	@Override
	public void update() {
		super.update();
		//he is far bigger than his cell, so he stays drawn when that one cell is out of sight
		visible = true;
		if (portrait) return;
		if (tremble > 0){
			tremble -= Game.elapsed;
			x = tremble > 0 ? baseX + ((int)(tremble * 24) % 2 == 0 ? 1 : -1) : baseX;
		}
		if (ch instanceof Cthulhu && parent != null && curAnim != die && ch.isAlive()) sync( (Cthulhu) ch );
		unstick();
	}

	//What his tentacles and his eye should be doing comes from him, so a fight that is loaded again looks as it was left
	private void sync( Cthulhu boss ){
		for (int k = 0; k < 8; k++){
			CthulhuFx.Arm a = live[k];
			if (a != null && !a.alive) a = live[k] = null;
			if (a != null && a.whipping()) continue;
			int rear = boss.rearing( k ), stuck = boss.stuck( k );
			Act now = a == null ? Act.REST : a.arm.act;
			if (stuck >= 0){
				if (now != Act.STUCK){
					a = arm( k );
					a.aim( cx( stuck ), cy( stuck ) );
					a.act( Act.STUCK );
				}
			} else if (rear >= 0){
				if (now != Act.REAR){
					a = arm( k );
					a.aim( cx( rear ), cy( rear ) );
					a.act( Act.REAR );
				}
			} else if (now == Act.STUCK || now == Act.REAR || (now == Act.WHIP && a.arm.t > 0.5)){
				a.act( Act.FREE );
			}
		}
		gaze();
		if (boss.charging() && (charge == null || !charge.alive)){
			charge = new CthulhuFx( CthulhuArt.EYE_X - 60, CthulhuArt.EYE_Y - 52, CthulhuArt.EYE_X + 60, CthulhuArt.EYE_Y + 52, 1e9 ){
				@Override
				protected boolean tick( float dt ){
					return ch() == null || (ch().isAlive() && ((Cthulhu) ch()).charging());
				}
				private Char ch(){ return CthulhuSprite.this.ch; }
				@Override
				protected void paint( CthulhuPaint.Buf b, float t ){ CthulhuPaint.charge( b, CthulhuArt.EYE_X, CthulhuArt.EYE_Y, t ); }
			};
			GameScene.effectOverFog( charge );
		}
	}

	private static float cx( int cell ){ return (cell % Dungeon.level.width()) * 16 + 8; }
	private static float cy( int cell ){ return (cell / Dungeon.level.width()) * 16 + 10; }

	private CthulhuFx.Arm arm( int k ){
		if (live[k] == null || !live[k].alive){
			live[k] = new CthulhuFx.Arm( k );
			GameScene.effect( live[k] );
		}
		return live[k];
	}

	//The arena holds monsters from every mod at once. If one of them holds the turn for 3 seconds (an attack or a
	//move animation that never ends, seen with Abyssalnite's Wind Swarm on 2026-11-23), the fight would freeze, so
	//its animation is ended and the turn moves on. The hero is never touched, waiting on the player is normal
	private Actor stuckOn;
	private float stuckFor;

	private void unstick(){
		Actor cur = Actor.current();
		if (cur == null || cur instanceof Hero || cur != stuckOn){
			stuckOn = cur;
			stuckFor = 0;
			return;
		}
		stuckFor += Game.elapsed;
		if (stuckFor < 3f) return;
		stuckFor = 0;
		CharSprite s = cur instanceof Char ? ((Char) cur).sprite : null;
		if (s != null && s.isMoving){
			synchronized (s){
				s.isMoving = false;
				s.notifyAll();
			}
		} else {
			if (s != null) s.idle();
			//its turn has to cost it something, or it would only do the same again
			if (cur instanceof Char) Actor.delayChar( (Char) cur, 1f );
			cur.next();
		}
	}

	public void phase( int p ){
		phase = p;
		boolean wasIdle = curAnim == idle;
		idle = p >= 3 ? idle3 : idle1;
		if (wasIdle) play( idle );
	}

	//the third eye tears open, then the whole head splits down the middle
	public void splitHead(){
		play( eye, true );
		tremble = 3f;
		animCallback = new Callback() {
			@Override
			public void call() {
				play( split, true );
				animCallback = new Callback() {
					@Override
					public void call() {
						idle();
					}
				};
			}
		};
	}

	// ---- what he does

	/** A reared tentacle comes down where it was aimed. onHit runs when it lands. */
	public void slam( int k, int cell, float delay, Callback onHit ){
		CthulhuFx.Arm a = arm( k );
		a.aim( cx( cell ), cy( cell ) );
		a.whip( delay, onHit );
	}

	/** A caught tentacle is struck, it thrashes and goes down its hole for a moment. */
	public void wound( int k ){
		arm( k ).act( Act.HURT );
		tremble = 0.4f;
	}

	private void all( Act act ){
		for (int k = 0; k < 8; k++){
			CthulhuFx.Arm a = live[k];
			if (a != null && a.alive && (a.whipping() || a.arm.act == Act.STUCK || a.arm.act == Act.REAR || a.arm.act == Act.HURT)) continue;
			arm( k ).act( act );
		}
	}

	public void roar(){
		all( Act.LASH );
		tremble = 1.3f;
		GameScene.effectOverFog( CthulhuFx.roar() );
	}

	public void mindBlast(){
		all( Act.STIFF );
		tremble = 0.5f;
		GameScene.effectOverFog( CthulhuFx.mind() );
	}

	/** One tentacle goes into his split head, comes out with a file and flings it. */
	public void reach( int cell ){
		int k = cell % Dungeon.level.width() < 20 ? 4 : 5;
		for (int i = 0; i < 2; i++, k = 9 - k){
			CthulhuFx.Arm a = live[k];
			if (a != null && a.alive && a.arm.act != Act.LASH && a.arm.act != Act.STIFF && a.arm.act != Act.FREE) continue;
			arm( k ).grab( cx( cell ), cy( cell ) );
			return;
		}
	}

	public void fireBeam( int cell ){
		GameScene.effectOverFog( CthulhuFx.beam( cx( cell ), cy( cell ) ) );
	}

	//The light stays on the hero for as long as they are invisible, and follows them. It starts over from the eye in his
	//split head when that opens
	private CthulhuFx.Gaze gaze;

	private PointF litHero(){
		Hero h = Dungeon.hero;
		if (h == null || h.sprite == null || !ch.isAlive() || curAnim == die || !((Cthulhu) ch).lights( h )) return null;
		return new PointF( h.sprite.x + h.sprite.width() / 2, h.sprite.y + h.sprite.height() - 2 );
	}

	private void gaze(){
		if (gaze != null && gaze.held()) return;
		PointF p = litHero();
		if (p == null) return;
		final boolean centre = phase >= 3;
		gaze = new CthulhuFx.Gaze( p.x, p.y, centre ){
			@Override
			protected PointF target(){ return centre == (phase >= 3) ? litHero() : null; }
		};
		GameScene.effectOverFog( gaze );
	}

	//where the beam leaves his third eye
	public static PointF eye(){
		return new PointF( CthulhuArt.EYE_X, CthulhuArt.EYE_Y );
	}

	//his remains, the last picture of his death
	public static Image remains(){
		Image im = new Image( DIR + "death.png" );
		im.frame( new TextureFilm( im.texture, CthulhuArt.BOSS_W, CthulhuArt.BOSS_H ).get( CthulhuArt.DEATH[CthulhuArt.DEATH.length - 1] ) );
		im.x = CthulhuArt.BOSS_X;
		im.y = CthulhuArt.BOSS_Y;
		return im;
	}
}
