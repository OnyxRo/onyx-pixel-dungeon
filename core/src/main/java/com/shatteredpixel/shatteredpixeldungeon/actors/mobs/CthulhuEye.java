package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuEyeSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//The back of Cthulhu's third eye, met inside his head after he swallows the hero (Cthulhu.die). It talks first, a few pages
//with two answers each, and then asks. Let it live and it gives up the Eye of Yendor. Say no and it fights, and killing it is
//the secret ending
public class CthulhuEye extends Mob {

	{
		spriteClass = CthulhuEyeSprite.class;

		HP = HT = 500;
		defenseSkill = 20;
		EXP = 0;
		maxLvl = -999;
		viewDistance = 16;
		state = PASSIVE;
		//while it talks it goes before anybody else
		actPriority = VFX_PRIO;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.DEMONIC);
		properties.add(Property.BOSS);
	}

	public static final int PAGES = 3;
	private static final int TALK = 0, FIGHT = 1, SPARED = 2;

	private int stage = TALK;
	private int page = 0;
	//what the hero said last, the eye answers it at the top of the next page
	private int said = -1;
	private int beamCD = 1, ringCD = 4;
	private int[] beam = new int[0], ring = new int[0];
	//thirds of its health already lost
	private int lost = 0;

	public boolean talking(){ return stage == TALK && isAlive(); }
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
		final boolean last = page >= PAGES;
		String text = said < 0 ? "" : Messages.get( this, "answer_" + page + (said == 0 ? "a" : "b") ) + "\n\n";
		String key = last ? "choice" : "talk_" + (page + 1);
		wnd = new WndOptions( new CthulhuEyeSprite(), Messages.titleCase( name() ), text + Messages.get( this, key ),
				Messages.get( this, last ? "spare" : key + "_a" ), Messages.get( this, last ? "refuse" : key + "_b" ) ){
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
		if (stage != TALK) return;
		if (page < PAGES){
			said = index;
			page++;
			return;
		}
		if (index == 0){
			stage = SPARED;
		} else {
			stage = FIGHT;
			actPriority = MOB_PRIO;
			state = HUNTING;
			BossHealthBar.assignBoss( this );
			yell( Messages.get( this, "fight" ) );
		}
		next();
	}

	// ---- the fight

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) fieldOfView = new boolean[Dungeon.level.length()];
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		if (stage == TALK){
			//the turn waits for the answer
			if (onScreen()) return false;
			spend( TICK );
			return true;
		}
		if (stage == SPARED){
			Cthulhu b = boss();
			spend( TICK );
			return b == null || b.wakeUp( true );
		}

		spend( TICK );
		if (paralysed > 0) return true;
		Char h = Dungeon.hero;
		if (h == null || !h.isAlive()) return true;
		enemy = h;
		enemySeen = true;
		if (beam.length > 0 || ring.length > 0){
			resolve();
			return true;
		}
		beamCD--;
		ringCD--;
		if (ringCD <= 0){
			markRing();
			ringCD = 6;
		} else if (beamCD <= 0){
			markBeams( h.pos );
			beamCD = 2;
		}
		return true;
	}

	private void mark( int c, int color ){
		if (!onScreen()) return;
		TargetedCell t = new TargetedCell();
		t.reset( c, Actor.now() + 1 );
		t.hardlight( color );
		sprite.parent.add( t );
	}

	//one line through the hero, and one more beside them for each third of its health that is gone
	private void markBeams( int at ){
		ArrayList<Integer> to = new ArrayList<>(), all = new ArrayList<>();
		to.add( at );
		ArrayList<Integer> beside = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[at + n] && at + n != pos) beside.add( at + n );
		for (int i = 0; i < lost && !beside.isEmpty(); i++){
			Integer c = Random.element( beside );
			beside.remove( c );
			to.add( c );
		}
		beam = new int[to.size()];
		for (int i = 0; i < beam.length; i++) beam[i] = to.get( i );
		for (int t : beam) for (int c : line( t )) if (!all.contains( c )) all.add( c );
		for (int c : all) mark( c, 0xAA44FF );
		if (onScreen()) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
	}

	private java.util.List<Integer> line( int to ){
		Ballistica b = new Ballistica( pos, to, Ballistica.STOP_SOLID );
		return b.subPath( 1, b.dist );
	}

	//every other ring of floor round it, so there is always a safe one a step away
	private void markRing(){
		int odd = Random.Int( 2 );
		ArrayList<Integer> list = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (c == pos || !Dungeon.level.passable[c] || Dungeon.level.distance( c, pos ) > 12 || !FinalLevel.inHead( c )) continue;
			if (Dungeon.level.distance( c, pos ) % 2 == odd) list.add( c );
		}
		ring = new int[list.size()];
		for (int i = 0; i < ring.length; i++){
			ring[i] = list.get( i );
			mark( ring[i], 0xFF3030 );
		}
		GLog.w( Messages.get( this, "ring" ) );
	}

	private void resolve(){
		ArrayList<Integer> cells = new ArrayList<>();
		boolean beams = beam.length > 0;
		for (int t : beam){
			java.util.List<Integer> l = line( t );
			for (int c : l) if (!cells.contains( c )) cells.add( c );
			if (onScreen() && !l.isEmpty()) sprite.parent.add( new Beam.DeathRay( sprite.center(), com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld( l.get( l.size() - 1 ) ) ) );
		}
		for (int c : ring) cells.add( c );
		beam = new int[0];
		ring = new int[0];
		if (onScreen()){
			Sample.INSTANCE.play( beams ? Assets.Sounds.RAY : Assets.Sounds.BLAST );
			Camera.main.shake( 2, 0.4f );
		}
		for (int c : cells){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this || ch.alignment == alignment) continue;
			ch.damage( beams ? Random.NormalIntRange( 22, 34 ) : Random.NormalIntRange( 16, 24 ), this );
			if (ch == Dungeon.hero && !ch.isAlive()){
				Dungeon.fail( this );
				GLog.n( Messages.get( this, "kill" ) );
			}
		}
	}

	//each third of its health it loses, two of its bad dreams come
	@Override
	public void damage( int dmg, Object src ) {
		if (stage != FIGHT) return;
		super.damage( dmg, src );
		int now = Math.min( 2, (HT - HP) * 3 / HT );
		while (isAlive() && lost < now){
			lost++;
			yell( Messages.get( this, "hurt_" + lost ) );
			if (!Cthulhu.noMonsters) for (int i = 0; i < 2; i++) dream();
		}
	}

	private void dream(){
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (FinalLevel.inHead( c ) && Dungeon.level.passable[c] && Actor.findChar( c ) == null && Dungeon.level.distance( c, Dungeon.hero.pos ) >= 2) spots.add( c );
		}
		if (spots.isEmpty()) return;
		Mob m = FinalLevel.arenaMob();
		m.pos = Random.element( spots );
		m.state = m.HUNTING;
		GameScene.add( m );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return stage != FIGHT || super.isInvulnerable( effect );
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
		bundle.put( "eye_state", new int[]{ stage, page, said, beamCD, ringCD, lost } );
		bundle.put( "eye_beam", beam );
		bundle.put( "eye_ring", ring );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		int[] s = bundle.getIntArray( "eye_state" );
		stage = s[0]; page = s[1]; said = s[2]; beamCD = s[3]; ringCD = s[4]; lost = s[5];
		beam = bundle.getIntArray( "eye_beam" );
		ring = bundle.getIntArray( "eye_ring" );
		if (stage == FIGHT){
			actPriority = MOB_PRIO;
			BossHealthBar.assignBoss( this );
		}
	}
}
