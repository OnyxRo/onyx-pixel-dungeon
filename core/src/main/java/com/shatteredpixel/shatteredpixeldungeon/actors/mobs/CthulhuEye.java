package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuDodgeView;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuEyeSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//The back of Cthulhu's third eye, met inside his head after he swallows the hero (Cthulhu.die). It talks first, a few pages
//with two answers each. Then it looks at the hero, and that is a fight like nothing else in the game (Onyx, 2026-12-27). It
//runs in real time, nothing can hurt the eye, and the hero only has to dodge its light until it is spent (CthulhuDodge).
//Whoever is still standing decides. Let it live and it gives up the Eye of Yendor, or end it, which is the secret ending
public class CthulhuEye extends Mob {

	{
		spriteClass = CthulhuEyeSprite.class;

		HP = HT = 500;
		defenseSkill = 20;
		EXP = 0;
		maxLvl = -999;
		viewDistance = 16;
		state = PASSIVE;
		//it goes before anybody else in here
		actPriority = VFX_PRIO;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.DEMONIC);
		properties.add(Property.BOSS);
	}

	public static final int PAGES = 3;
	private static final int TALK = 0, FIGHT = 1, SPARED = 2, CHOICE = 3, SLAIN = 4;

	private int stage = TALK;
	private int page = 0;
	//what the hero said last, the eye answers it at the top of the next page
	private int said = -1;
	private CthulhuDodge game;
	private CthulhuDodgeView view;

	public boolean talking(){ return (stage == TALK || stage == CHOICE) && isAlive(); }
	/** It has looked and the hero is still there, only the last answer is left. */
	public boolean choosing(){ return stage == CHOICE; }
	public boolean fighting(){ return stage == FIGHT; }

	private Cthulhu boss(){
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof Cthulhu) return (Cthulhu) m;
		return null;
	}

	private boolean onScreen(){
		return sprite != null && sprite.parent != null;
	}

	// ---- the talk

	private WndOptions wnd;

	/** Called by its sprite every frame, so the talk comes back after the game window is resized or a save is loaded. */
	public void showTalk(){
		if (!talking() || Actor.current() != this || (wnd != null && wnd.parent != null)) return;
		String text = stage == CHOICE || said < 0 ? "" : Messages.get( this, "answer_" + page + (said == 0 ? "a" : "b") ) + "\n\n";
		String key = stage == CHOICE ? "choice" : page >= PAGES ? "look" : "talk_" + (page + 1);
		wnd = new WndOptions( new CthulhuEyeSprite(), Messages.titleCase( name() ), text + Messages.get( this, key ),
				Messages.get( this, key + "_a" ), Messages.get( this, key + "_b" ) ){
			@Override
			protected void onSelect( int index ) {
				say( index );
			}
			@Override
			public void onBackPressed() {
				//it wants an answer
			}
		};
		GameScene.show( wnd );
	}

	/** The hero's answer, 0 is the first button. */
	public void say( int index ){
		if (wnd != null && wnd.parent != null) wnd.hide();
		wnd = null;
		if (stage == CHOICE){
			stage = index == 0 ? SPARED : SLAIN;
			next();
			return;
		}
		if (stage != TALK) return;
		if (page < PAGES){
			said = index;
			page++;
			return;
		}
		look();
	}

	/** The talk is over and it looks at the hero. */
	public void look(){
		stage = FIGHT;
		//they came here half dead, and one touch would end it
		if (Dungeon.hero != null) Dungeon.hero.HP = Math.max( Dungeon.hero.HP, Dungeon.hero.HT );
		BossHealthBar.assignBoss( this );
	}

	// ---- the fight

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//the turn waits for the answer, and for the end of the fight
		if (stage == TALK || stage == CHOICE || stage == FIGHT){
			if (onScreen()) return false;
			//without a screen there is nothing to dodge
			if (stage == FIGHT) stage = CHOICE;
			spend( TICK );
			return true;
		}
		spend( TICK );
		if (stage == SPARED){
			Cthulhu b = boss();
			return b == null || b.wakeUp( true );
		}
		if (isAlive()) die( Dungeon.hero );
		return true;
	}

	/** Called by its sprite every frame, so the fight goes on where it was after the game window is resized. */
	public void showFight(){
		if (stage != FIGHT || !isAlive() || Actor.current() != this || Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		if (view != null && view.alive && view.parent != null) return;
		if (game == null){
			game = new CthulhuDodge( Random.Long(), 0 );
			//said here, where there is a screen to read it on
			yell( Messages.get( this, "fight" ) );
			GLog.w( Messages.get( this, "hint" ) );
		}
		PointF mid = FinalLevel.headMiddle();
		view = new CthulhuDodgeView( this, game, mid.x, mid.y );
		GameScene.effectOverFog( view );
	}

	/** Halfway, and before the last of it, it has something to say. */
	public void waveStarts( int wave ){
		if (wave == 5) yell( Messages.get( this, "hurt_1" ) );
		if (wave == CthulhuDodge.WAVES) yell( Messages.get( this, "hurt_2" ) );
	}

	/** The light touched the hero and takes this share of their full health. */
	public void burn( float share ){
		Hero h = Dungeon.hero;
		if (h == null || !h.isAlive()) return;
		h.damage( Math.max( 1, Math.round( h.HT * share ) ), this );
		if (onScreen()){
			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
			Camera.main.shake( 2, 0.2f );
		}
		if (!h.isAlive()){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "kill" ) );
		}
	}

	/** It is over and the hero stands this many cells from the middle of the room. */
	public void lookedAway( int dx, int dy ){
		Hero h = Dungeon.hero;
		int to = FinalLevel.headCell( dx, dy );
		if (FinalLevel.inHead( to ) && Dungeon.level.passable[to] && Actor.findChar( to ) == null) h.pos = to;
		if (h.sprite != null) h.sprite.place( h.pos );
		Dungeon.observe();
		GameScene.updateFog();
		game = null;
		view = null;
		if (!h.isAlive()){
			spend( TICK );
			next();
			return;
		}
		HP = 1;
		stage = CHOICE;
	}

	//Nothing hurts it. All there is to do is not to be where it looks
	@Override
	public void damage( int dmg, Object src ) {}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		final Cthulhu b = boss();
		if (b != null) b.eyeSlain();
	}

	@Override
	public void notice() {}

	@Override
	public void beckon( int cell ) {}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "eye_state", new int[]{ stage, page, said } );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		int[] s = bundle.getIntArray( "eye_state" );
		stage = s[0]; page = s[1]; said = s[2];
		//a fight that was left starts again, and so does one from before it was all dodging
		if (stage == FIGHT) BossHealthBar.assignBoss( this );
	}
}
