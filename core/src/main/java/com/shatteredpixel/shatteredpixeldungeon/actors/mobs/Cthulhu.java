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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Disabled;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Electrified;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Faint;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostElement;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KetchupFlood;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedDown;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulParalysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SpikyRoots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Tied;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CthulhuLight;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EyeOfYendor;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CthulhuEndScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArmSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArt;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuFx;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;

//Abyssalnite's final boss. Abyssalnite left him as a rat with 999999 health, the fight here is Onyx's.
//Everything he does is marked a turn before it lands, and there is a rest between volleys (Onyx, 2026-12-27).
//Phase 1, he dreams in the pit and nothing can hurt him there. Tentacles burst up through the floor under the hero, and one
//that finds nobody stays up (CthulhuArm). One hit on it reaches him through the dream. Three of those wake him, and with
//each one more tentacles come up at once. Nothing else happens yet.
//Phase 2, he wakes and calls monsters from the earlier parts of the dungeon (CthulhuHorde.earlier), and keeps calling. The
//tentacles still come up, and the ones round him fire red beams. Three attacks, one after the other.
//Phase 3, at half health a third eye tears open in his forehead and everything comes at the same time. Up to three different
//attacks land together, with the purple beam of the eye and stolen status effects among them, and there is always one step
//that gets away from all of it. Now and then he puts out the purple pulse. Every monster he can see turns into a random one
//from any mod, never a boss, more come, and the ground turns into another world's.
//A standing tentacle takes double damage for him all through the fight. The eight round him can't be hurt (CthulhuRoot).
//Nobody hides from him. His red light shows an invisible hero to him and his tentacles only (Seen), and the purple light of
//the third eye shows them to everybody (Revealed). In phase 3 a tentacle now and then crushes one of the status effects on
//his health bar, and that one is what he fires next (CthulhuStatus), and another takes things out of the hero's quickslots
//and uses them on them (CthulhuThief).
//Wherever something comes up through the floor it leaves the void (FinalLevel.breakFloor), and new ground is whole again.
//The blow that should kill him makes him swallow the hero instead. Inside his head the eye talks, then it looks at them, and
//that has to be survived in real time (CthulhuEye, CthulhuDodge). Then the hero lets it live or kills it, which are two
//endings, and the way to the Yendor hall opens.
public class Cthulhu extends Mob {

	{
		spriteClass = CthulhuSprite.class;

		HP = HT = MAX_HP;
		defenseSkill = 30;
		EXP = 0;
		maxLvl = -999;
		//he watches the whole arena
		viewDistance = 24;

		flying = true;
		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.DEMONIC);
		properties.add(Property.BOSS);
		properties.add(Property.LARGE);
	}

	private static final int MAX_HP = 1600;
	//hits on standing tentacles that wake him, and what each takes from him while he dreams
	private static final int WOUNDS = 3, WOUND = 60;

	private boolean awake = false;
	private int phase = 1;
	//turns left in a phase change, he cannot be hurt and does nothing
	private int busy = 0;
	private int wounds = 0;

	//what is marked and lands on his next turn
	public static final int NOTHING = 0, BURST = 1, DRAG = 2, BEAMS = 3, BLAST = 4, STATUS = 5;
	/** One marked attack. */
	public static class Mark {
		public final int what;
		//BURST the cells they come up in, DRAG the cells it goes through in order, BEAMS which of the eight and its cell in
		//pairs, BLAST the cell, STATUS the cell
		public final int[] at;
		Mark( int what, int[] at ){ this.what = what; this.at = at; }
	}
	private static final Mark[] NONE = {};
	//all of these land together. Read by the drawing thread, so it is always a whole new list
	private volatile Mark[] marks = NONE;
	//the attack before, never the same twice in a row while there is another
	private int last = NOTHING;
	//turns of attacks left in this volley, and turns until the next one
	private int volley = 0, restCD = 1;
	//floor that should be void but somebody stood on it
	private ArrayList<Integer> cracked = new ArrayList<>();

	//the status effect one of the eight carries, which one, and turns until he can fire it
	private CthulhuStatus loaded = null;
	private int loadedArm = -1, loadedFor = 0;

	private static final int ROAR_EVERY = 10, SHIFT_EVERY = 16, THIEF_EVERY = 16, CLEANSE_EVERY = 10, STATUS_EVERY = 8;
	private int cleanseCD = 4, statusCD = 3, spawnCD = 3, roarCD = SHIFT_EVERY, thiefCD = 4;
	private final CthulhuThief thief = new CthulhuThief( this );

	//what the killing blow starts. He takes the hero in, the hero is inside, and then it is over one way or the other
	private static final int OUT = 0, TAKING = 1, INSIDE = 2, SPARED = 3, SLAIN = 4;
	private int swallow = OUT;
	//the final test arena (Gallery "final") can play the boss alone, nothing is called or spawned
	public static boolean noMonsters = false;

	//read by his sprite and the arena, which show what is coming
	public Mark[] marks(){ return marks; }
	/** The first of what is marked. */
	public int marked(){ Mark[] m = marks; return m.length == 0 ? NOTHING : m[0].what; }
	public int[] aimed(){ Mark[] m = marks; return m.length == 0 ? new int[0] : m[0].at; }
	/** Where this attack is aimed, or null when it is not marked. */
	public int[] aimed( int what ){
		for (Mark m : marks) if (m.what == what) return m.at;
		return null;
	}
	public CthulhuStatus loaded(){ return loaded; }
	public int loadedArm(){ return loadedArm; }
	/** Whether this one of the eight is about to fire a red beam. */
	public boolean beaming( int k ){
		int[] a = aimed( BEAMS );
		if (a != null) for (int i = 0; i + 1 < a.length; i += 2) if (a[i] == k) return true;
		return false;
	}

	public int wounds(){
		return wounds;
	}

	public int phase(){
		return phase;
	}

	//for the screenshot tour's log
	public String debug(){
		return "marked " + marked() + " of " + marks.length + " busy " + busy + " paralysed " + paralysed + " time " + cooldown() + " now " + Actor.now() + " ready " + (Dungeon.hero != null && Dungeon.hero.ready) + " waiting on " + (Actor.current() == null ? "none" : Actor.current().getClass().getSimpleName());
	}

	//the screenshot tour and the tests start what he does by hand
	public void testAct(){ busy = 0; act(); }
	public void testCleanse(){ cleanse(); }
	public void testReady(){ busy = 0; }
	public boolean testAim( int what, int cell ){ volley = 0; marks = NONE; return add( what, cell, false ) && show(); }
	public void testAll(){ volley = 1; loadedFor = 0; aimNext(); }
	public void testLoad( CthulhuStatus s ){ load( s ); loadedFor = 0; }

	public CthulhuThief thief(){
		return thief;
	}

	/** From the killing blow on he only waits for what happens in his head. */
	public boolean swallowing(){
		return swallow != OUT;
	}

	public boolean awake(){
		return awake;
	}

	private void calm( int rest ){
		marks = NONE;
		volley = 0;
		restCD = rest;
	}

	public void wake(){
		if (awake) return;
		awake = true;
		state = HUNTING;
		phase = 2;
		busy = 2;
		calm( 1 );
		BossHealthBar.assignBoss( this );
		yell( Messages.get( this, "notice" ) );
		Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true );
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
		howl();
	}

	//he wakes, and a crowd from higher up comes to it
	private void howl(){
		if (sprite instanceof CthulhuSprite && onScreen()){
			((CthulhuSprite) sprite).roar( false );
			Camera.main.shake( 3, 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		}
		yell( Messages.get( this, "howl" ) );
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).nextWorld();
		roarCD = SHIFT_EVERY;
		if (Dungeon.hero != null) for (int i = 0; i < 8; i++) callHorde( Dungeon.hero.pos, 3, 8 );
	}

	//before the third eye opens the ground only turns, so his holes never eat the whole arena
	private void shift(){
		if (onScreen()){
			Camera.main.shake( 2, 0.8f );
			Sample.INSTANCE.play( Assets.Sounds.ROCKS );
		}
		GLog.w( Messages.get( this, "shift" ) );
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).nextWorld();
	}

	//The purple pulse. Every monster he can see turns into a random one from any mod, never a boss, and more come
	public void roar(){
		if (sprite instanceof CthulhuSprite && onScreen()){
			((CthulhuSprite) sprite).roar( true );
			Camera.main.shake( 3, 1.5f );
			GameScene.flash( 0x3A0E5A );
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		}
		yell( Messages.get( this, "roar" ) );
		//every roar turns the ground under the fight into another world's
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).nextWorld();
		int changed = 0;
		for (Mob m : CthulhuHorde.onScreen( this )){
			if (CthulhuHorde.transform( m )) changed++;
		}
		Char h = Dungeon.hero;
		for (int i = 0; i < 4 && h != null; i++) callHorde( h.pos, 3, 8 );
		if (changed > 0) GLog.w( Messages.get( this, "roar_change", changed ) );
	}

	boolean onScreen(){
		return sprite != null && sprite.parent != null;
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		if (swallow != OUT){
			spend( TICK );
			if (swallow == TAKING) swallowHero();
			else if (swallow == SPARED || swallow == SLAIN) return wakeUp( swallow == SPARED );
			return true;
		}
		//asleep he only stirs once the arena is sealed
		if (!awake && !Dungeon.level.locked){
			spend( TICK );
			return true;
		}
		//whatever else holds him, he looks
		gaze();
		letGo();
		roots();
		crumble();
		if (paralysed > 0){
			spend( TICK );
			return true;
		}
		if (busy > 0){
			busy--;
			spend( TICK );
			return true;
		}

		cleanseCD--; thiefCD--; loadedFor--; statusCD--; restCD--;
		if (awake){ roarCD--; spawnCD--; }

		//the usual monster rules, so allies can be picked, but hiding from him does not work
		if (awake) enemy = chooseEnemy();
		if (enemy == null || !awake) enemy = Dungeon.hero;
		enemySeen = seen( enemy );

		//more of the horde all the time, whatever else he does
		if (awake && spawnCD <= 0 && Dungeon.hero != null){
			callHorde( Dungeon.hero.pos, 3, 8 );
			spawnCD = phase == 2 ? 2 : 4;
		}

		//what is marked lands where it was marked, and the next of the volley takes aim
		if (marks.length > 0){
			spend( TICK );
			return land();
		}
		if (thief.aiming()){
			spend( TICK );
			return thief.act( enemy );
		}

		if (awake){
			//the pulse now and then
			if (roarCD <= 0){
				if (phase >= 3) roar();
				else shift();
				roarCD = phase >= 3 ? ROAR_EVERY : SHIFT_EVERY;
				spend( TICK );
				return true;
			}
			if (phase >= 3 && cleanseCD <= 0 && firstDebuff() != null){
				cleanse();
				cleanseCD = CLEANSE_EVERY;
				spend( TICK );
				return true;
			}
			if (enemySeen){
				if (thief.busy()){
					spend( TICK );
					return thief.act( enemy );
				}
				if (phase >= 3 && thiefCD <= 0 && enemy == Dungeon.hero && thief.start( Dungeon.hero )){
					thiefCD = THIEF_EVERY;
					spend( TICK );
					return true;
				}
			}
			//in the end he does not wait for somebody to give him one
			if (phase >= 3 && loaded == null && statusCD <= 0) load( CthulhuStatus.random() );
		}

		if (enemySeen && restCD <= 0){
			volley = volleys();
			aimNext();
		}
		spend( TICK );
		return true;
	}

	// ---- his attacks

	private static final int REST = 2;

	/** How many turns in a row he attacks before he rests. */
	public int volleys(){ return phase == 2 ? 3 : phase >= 3 || wounds > 0 ? 2 : 1; }
	/** How many different attacks land on the same turn. */
	public int together(){ return phase >= 3 ? 3 : 1; }

	private void aimNext(){
		if (volley <= 0) return;
		volley--;
		ArrayList<Integer> can = new ArrayList<>();
		can.add( BURST );
		if (awake || wounds > 0) can.add( DRAG );
		if (phase >= 2) can.add( BEAMS );
		if (phase >= 3) can.add( BLAST );
		if (loaded != null && loadedFor <= 0) can.add( STATUS );
		//asleep it is mostly the plain one
		if (!awake && Random.Int( 3 ) > 0) can.remove( (Integer) DRAG );
		marks = NONE;
		int first = last;
		for (int n = together(); n > 0 && !can.isEmpty(); n--){
			ArrayList<Integer> pick = new ArrayList<>( can );
			if (pick.size() > 1) pick.remove( (Integer) first );
			int what = Random.element( pick );
			can.remove( (Integer) what );
			add( what, enemy.pos, true );
			first = NOTHING;
		}
		if (marks.length == 0) add( BURST, enemy.pos, false );
		if (!show()){
			volley = 0;
			restCD = REST;
		}
	}

	//One more attack for the next turn. When it has to be fair it is aimed again until one step gets away from everything
	//that is marked, and left out when there is no such way to aim it
	private boolean add( int what, int cell, boolean fair ){
		LinkedHashSet<Integer> before = struck();
		for (int tries = 0; tries < 8; tries++){
			int[] at = aim( what, cell );
			if (at == null || at.length == 0) return false;
			Mark m = new Mark( what, at );
			if (fair){
				LinkedHashSet<Integer> all = new LinkedHashSet<>( before );
				all.addAll( struck( m ) );
				if (!escapes( cell, all )) continue;
			}
			Mark[] more = java.util.Arrays.copyOf( marks, marks.length + 1 );
			more[marks.length] = m;
			marks = more;
			return true;
		}
		return false;
	}

	/** Whether one step from a cell, or none, gets away from all of these. */
	public static boolean escapes( int cell, java.util.Set<Integer> hit ){
		if (!hit.contains( cell )) return true;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (!hit.contains( c ) && floor( c ) && !Dungeon.level.pit[c] && Actor.findChar( c ) == null) return true;
		}
		return false;
	}

	private int[] aim( int what, int cell ){
		switch (what){
			case BURST:  return aimBurst( cell, awake ? phase + 1 : 1 + wounds );
			case DRAG:   return aimDrag( cell );
			case BEAMS:  return aimBeams( cell, phase >= 3 ? 4 : 3 );
			case STATUS: return loaded == null ? null : new int[]{ cell };
			case BLAST:  return new int[]{ cell };
		}
		return null;
	}

	//marks the floor and says what is coming
	private boolean show(){
		Mark[] all = marks;
		if (all.length == 0) return false;
		last = all[0].what;
		LinkedHashSet<Integer> shown = new LinkedHashSet<>();
		boolean ground = false, light = false;
		for (Mark m : all){
			int color = m.what == BLAST ? 0xAA44FF : m.what == STATUS ? loaded.color[1] : -1;
			for (int c : struck( m )) if (shown.add( c )) target( c, color );
			if (m.what == BURST || m.what == DRAG) ground = true;
			else light = true;
		}
		int what = all[0].what;
		GLog.w( Messages.get( this, all.length > 1 ? "all" : what == BURST ? (all[0].at.length > 1 ? "bursts" : "burst") : what == DRAG ? "drag" : what == BEAMS ? "beams" : what == BLAST ? "charge" : "status" ) );
		if (onScreen()){
			if (ground) Sample.INSTANCE.play( Assets.Sounds.MISS, 1f, 0.5f );
			if (light) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		}
		return true;
	}

	private static boolean floor( int c ){
		return Dungeon.level.insideMap( c ) && Dungeon.level.passable[c] && !Dungeon.level.solid[c];
	}

	//the first tentacle takes aim at the cell itself, the others at cells round it, so a step aside has to be the right one
	private int[] aimBurst( int cell, int count ){
		ArrayList<Integer> round = new ArrayList<>(), at = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (Dungeon.level.distance( c, cell ) == 2 && firm( c )) round.add( c );
		}
		if (firm( cell )) at.add( cell );
		while (at.size() < count && !round.isEmpty()) at.add( round.remove( Random.Int( round.size() ) ) );
		return array( at );
	}

	//floor something can come up through
	private static boolean firm( int c ){
		return floor( c ) && !Dungeon.level.pit[c] && !(Actor.findChar( c ) instanceof CthulhuArm);
	}

	//One long furrow, straight through where they stand. It comes up two or three cells before them and stops past them
	private int[] aimDrag( int cell ){
		int w = Dungeon.level.width(), best = -1;
		int[] go = null;
		for (int d : new int[]{ 1, -1, w, -w }) for (int before = 2; before <= 3; before++){
			ArrayList<Integer> row = new ArrayList<>();
			for (int i = -before; i <= 3; i++){
				int c = cell + d * i;
				if (firm( c )) row.add( c );
				else if (i < 0) row.clear();
				else break;
			}
			if (row.size() < 4 || !row.contains( cell )) continue;
			int good = row.size() * 10 + Random.Int( 15 );
			if (good > best){
				best = good;
				go = array( row );
			}
		}
		return go;
	}

	//The tentacles round him, the nearest ones first. The first fires at the cell, the others beside it
	private int[] aimBeams( int cell, int count ){
		ArrayList<Integer> beside = new ArrayList<>(), arms = nearest( cell );
		for (int n : PathFinder.NEIGHBOURS8) if (floor( cell + n )) beside.add( cell + n );
		ArrayList<Integer> at = new ArrayList<>();
		for (int i = 0; i < count; i++){
			if (i > 0 && beside.isEmpty()) break;
			at.add( arms.get( i ) );
			at.add( i == 0 ? cell : beside.remove( Random.Int( beside.size() ) ) );
		}
		return array( at );
	}

	//the eight by how far they are from a cell, without the one that carries a status effect
	private ArrayList<Integer> nearest( final int cell ){
		ArrayList<Integer> arms = new ArrayList<>();
		for (int k = 0; k < CthulhuArt.TENTACLES.length; k++) if (k != loadedArm) arms.add( k );
		final PointF p = middle( cell );
		java.util.Collections.sort( arms, new java.util.Comparator<Integer>() {
			@Override
			public int compare( Integer a, Integer b ) { return Float.compare( far( a ), far( b ) ); }
			private float far( int k ){ return PointF.distance( p, new PointF( CthulhuArt.TENTACLES[k][0], CthulhuArt.TENTACLES[k][1] ) ); }
		} );
		return arms;
	}

	private static int[] array( ArrayList<Integer> l ){
		int[] a = new int[l.size()];
		for (int i = 0; i < a.length; i++) a[i] = l.get( i );
		return a;
	}

	private static PointF middle( int cell ){
		int w = Dungeon.level.width();
		return new PointF( cell % w * 16 + 8, cell / w * 16 + 8 );
	}

	//every cell whose middle is this close to the line, as it is seen on the screen
	private static void line( LinkedHashSet<Integer> cells, PointF from, int to, float wide ){
		PointF b = middle( to );
		float dx = b.x - from.x, dy = b.y - from.y, len = Math.max( 1, dx * dx + dy * dy );
		for (int c = 0; c < Dungeon.level.length(); c++){
			PointF p = middle( c );
			float t = Math.max( 0, Math.min( 1, ((p.x - from.x) * dx + (p.y - from.y) * dy) / len ) );
			if (Math.hypot( from.x + dx * t - p.x, from.y + dy * t - p.y ) <= wide && (c == to || floor( c ))) cells.add( c );
		}
	}

	/** Every cell that is hit on his next turn. */
	public LinkedHashSet<Integer> struck(){
		LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		for (Mark m : marks) cells.addAll( struck( m ) );
		return cells;
	}

	private LinkedHashSet<Integer> struck( Mark m ){
		LinkedHashSet<Integer> cells = new LinkedHashSet<>();
		int[] at = m.at;
		switch (m.what){
			case BURST:
				for (int c : at){
					cells.add( c );
					for (int n : PathFinder.NEIGHBOURS4) if (floor( c + n )) cells.add( c + n );
				}
				break;
			case DRAG:   for (int c : at) cells.add( c ); break;
			case BEAMS:  for (int i = 0; i + 1 < at.length; i += 2) line( cells, CthulhuFx.tip( at[i] ), at[i + 1], 9 ); break;
			//as wide as it looks, a step to the side is enough
			case BLAST:  line( cells, CthulhuSprite.eye(), at[0], 15 ); break;
			case STATUS: line( cells, CthulhuFx.tip( loadedArm ), at[0], 9 ); break;
		}
		return cells;
	}

	//Everything is hit at once, the pictures run on by themselves and his turn is over a moment later, like any monster's.
	//The tentacle that ploughs through the floor goes last, it takes the longest
	private static final int[] ORDER = { BLAST, BEAMS, STATUS, BURST, DRAG };

	private boolean land(){
		HashSet<Char> once = new HashSet<>();
		ArrayList<LinkedHashSet<Integer>> cells = new ArrayList<>();
		for (int what : ORDER) cells.add( aimed( what ) == null ? null : struck( new Mark( what, aimed( what ) ) ) );
		int[][] at = new int[ORDER.length][];
		for (int i = 0; i < ORDER.length; i++) at[i] = aimed( ORDER[i] );
		marks = NONE;
		boolean shown = onScreen();
		int[] row = null;
		for (int i = 0; i < ORDER.length; i++){
			if (at[i] == null) continue;
			if (ORDER[i] == DRAG) row = at[i];
			else land( ORDER[i], at[i], cells.get( i ), once, shown );
		}
		return row != null ? drag( row, once ) : landed( shown );
	}

	private void land( int what, int[] at, LinkedHashSet<Integer> cells, HashSet<Char> once, boolean shown ){
		switch (what){
			case BURST:
				for (int c : cells) hit( c, 24, 36, at[0], once );
				comeUp( at );
				if (shown){
					Camera.main.shake( 3, 0.3f );
					Sample.INSTANCE.play( Assets.Sounds.BLAST );
				}
				break;
			case BEAMS:
				for (int c : cells) hit( c, 22, 32, -1, once );
				if (shown) for (int i = 0; i + 1 < at.length; i += 2) ray( CthulhuFx.tip( at[i] ), at[i + 1], 0.35, 0xFFF0D8, 0xFF5A30, 0xB01818 );
				break;
			case BLAST:
				for (int c : cells) hit( c, 36, 54, -1, once );
				if (shown){
					ray( CthulhuSprite.eye(), at[0], 1, 0xFFFFFF, 0xC070FF, 0x7A20C8 );
					Camera.main.shake( 3, 0.4f );
				}
				break;
			case STATUS:
				CthulhuStatus status = loaded;
				int arm = loadedArm;
				if (status == null) break;
				loaded = null;
				loadedArm = -1;
				statusCD = STATUS_EVERY;
				for (int c : cells){
					Char ch = Actor.findChar( c );
					if (ch == null || ch.alignment == alignment) continue;
					hurt( ch, Random.NormalIntRange( 8, 12 ) );
					if (ch.isAlive()) status.apply( ch, this );
				}
				if (shown){
					PointF from = CthulhuFx.tip( arm ), to = middle( at[0] );
					GameScene.effectOverFog( CthulhuFx.stream( from.x, from.y, to.x, to.y, status.color ) );
					Sample.INSTANCE.play( Assets.Sounds.ZAP );
				}
				break;
		}
	}

	private void ray( PointF from, int to, double wide, int c1, int c2, int c3 ){
		PointF p = middle( to );
		GameScene.effectOverFog( CthulhuFx.beam( from.x, from.y, p.x, p.y, wide, c1, c2, c3 ) );
		Sample.INSTANCE.play( Assets.Sounds.RAY );
	}

	//what the turn of a monster's attack takes
	private static final float HOLD = 0.25f;

	private boolean landed( boolean shown ){
		aimAgain();
		if (!shown) return true;
		sprite.parent.add( new CthulhuFx.Wait( HOLD, new Callback() {
			@Override
			public void call() { next(); }
		} ) );
		return false;
	}

	private void aimAgain(){
		if (volley > 0 && isAlive() && swallow == OUT && enemy != null && enemy.isAlive() && seen( enemy )) aimNext();
		else {
			volley = 0;
			restCD = REST;
		}
	}

	//He does not care what of his own he hits. from is where they are thrown away from, or -1. Whoever stands in more than one
	//of them takes the first in full and half of every other
	private void hit( int c, int min, int max, int from, HashSet<Char> once ){
		Char ch = Actor.findChar( c );
		if (ch == null || ch == this || ch instanceof CthulhuArm) return;
		if (ch.alignment == alignment){
			hurt( ch, Random.NormalIntRange( 60, 90 ) );
			return;
		}
		int dmg = Random.NormalIntRange( min, max );
		hurt( ch, once.add( ch ) ? dmg : dmg / 2 );
		if (from >= 0) knockBack( ch, from, 2 );
	}

	//Tentacles come up in these cells. The nearest one the hero can get at stays, the others go straight down again, and every
	//one of them leaves the void behind
	private void comeUp( int[] at ){
		int stay = -1;
		for (int c : at) if (canStand( c ) && (stay < 0 || Dungeon.level.distance( c, Dungeon.hero.pos ) < Dungeon.level.distance( stay, Dungeon.hero.pos ))) stay = c;
		ArrayList<Integer> gone = new ArrayList<>();
		for (int c : at){
			if (c == stay) continue;
			gone.add( c );
			if (onScreen()) GameScene.effect( CthulhuFx.pop( c ) );
		}
		if (stay >= 0) stand( stay );
		breakUp( gone );
	}

	private static boolean canStand( int c ){
		return firm( c ) && Actor.findChar( c ) == null && FinalLevel.reaches( Dungeon.hero.pos, c );
	}

	private void stand( int cell ){
		ArrayList<CthulhuArm> up = arms();
		CthulhuArm oldest = null;
		int n = 0;
		for (CthulhuArm a : up){
			if (a.isHolding()) continue;
			n++;
			if (oldest == null || a.age() > oldest.age()) oldest = a;
		}
		if (n > phase) oldest.retreat();
		CthulhuArm a = new CthulhuArm();
		put( a, cell );
		if (!awake && wounds == 0) GLog.p( Messages.get( this, "stays" ) );
	}

	private void put( CthulhuArm a, int cell ){
		a.pos = cell;
		GameScene.add( a );
		if (onScreen() && a.sprite instanceof CthulhuArmSprite) ((CthulhuArmSprite) a.sprite).burst();
	}

	//the ones standing in the arena, without the eight
	private static ArrayList<CthulhuArm> arms(){
		ArrayList<CthulhuArm> list = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m instanceof CthulhuArm && !(m instanceof CthulhuRoot) && m.isAlive()) list.add( (CthulhuArm) m );
		}
		return list;
	}

	private boolean drag( final int[] row, final HashSet<Char> once ){
		final HashSet<Char> hit = new HashSet<>();
		final CthulhuFx.Plough.Each each = new CthulhuFx.Plough.Each() {
			@Override
			public void at( int i ) {
				Char ch = Actor.findChar( row[i] );
				if (ch != null && hit.add( ch )){
					//out of its way, to one side
					int d = row[1] - row[0], w = Dungeon.level.width(), side = Math.abs( d ) == 1 ? w : 1;
					hit( row[i], 24, 36, row[i] + (Random.Int( 2 ) == 0 ? side : -side), once );
				}
				if (i < row.length - 1) breakUp( new ArrayList<>( java.util.Collections.singletonList( row[i] ) ) );
				if (onScreen()) Camera.main.shake( 2, 0.1f );
			}
		};
		final int end = row[row.length - 1];
		if (!onScreen()){
			for (int i = 0; i < row.length; i++) each.at( i );
			comeUp( new int[]{ end } );
			aimAgain();
			return true;
		}
		Sample.INSTANCE.play( Assets.Sounds.BLAST );
		GameScene.effect( new CthulhuFx.Plough( row, each, new Callback() {
			@Override
			public void call() {
				comeUp( new int[]{ end } );
				aimAgain();
				next();
			}
		} ) );
		return false;
	}

	private void breakUp( ArrayList<Integer> cells ){
		for (int c : FinalLevel.breakFloor( cells )) if (!cracked.contains( c )) cracked.add( c );
	}

	//whoever stood on it has moved
	private void crumble(){
		if (cracked.isEmpty()) return;
		ArrayList<Integer> now = cracked;
		cracked = new ArrayList<>();
		breakUp( now );
	}

	/** A new world came with a whole floor. */
	public void mended(){
		cracked.clear();
	}

	//The eight round him are there to be hit. Also gives back what a tentacle from an older save holds
	private void roots(){
		if (thief.held() != null){
			boolean kept = false;
			for (CthulhuArm a : arms()) if (a.isHolding()) kept = true;
			if (!kept) thief.giveBack( "steal_bored" );
		}
		HashSet<Integer> there = new HashSet<>();
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof CthulhuRoot) there.add( m.pos );
		for (int k = 0; k < CthulhuArt.TENTACLES.length; k++){
			if (there.contains( hole( k ) ) || Actor.findChar( hole( k ) ) != null) continue;
			CthulhuRoot r = new CthulhuRoot();
			r.pos = hole( k );
			GameScene.add( r );
		}
	}

	private static int hole( int arm ){
		int[] t = CthulhuArt.TENTACLES[arm];
		return (t[1] / 16) * Dungeon.level.width() + t[0] / 16;
	}

	/** A cell a few steps from the hero where a tentacle can hold something of theirs, or -1. */
	int gripSpot( int hero ){
		ArrayList<Integer> can = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance( c, hero );
			if (d >= 3 && d <= 6 && Dungeon.level.distance( c, pos ) > 3 && canStand( c )) can.add( c );
		}
		return can.isEmpty() ? -1 : Random.element( can );
	}

	void grip( int cell ){
		put( new CthulhuArm().holding(), cell );
	}

	//one of the eight takes the colour of a status effect, and it can be fired two turns later
	private void load( CthulhuStatus s ){
		int[] busyArms = aimed( BEAMS ) != null ? aimed( BEAMS ) : new int[0];
		loadedArm = -1;
		for (int k : nearest( Dungeon.hero.pos )){
			boolean free = true;
			for (int i = 0; i < busyArms.length; i += 2) if (busyArms[i] == k) free = false;
			if (free){ loadedArm = k; break; }
		}
		loaded = s;
		loadedFor = 2;
	}

	// ---- his light

	//It stays on anybody invisible for as long as they are (Onyx, 2026-12-25). They keep the look and the bonuses of being
	//invisible. His sprite draws the light, this says it came on
	public static final int RED = 1, PURPLE = 2;
	private boolean heroLit = false;

	private void gaze(){
		Hero h = Dungeon.hero;
		boolean lit = lights( h );
		if (lit){
			if (phase >= 3){
				Buff.detach( h, CthulhuLight.Seen.class );
				Buff.affect( h, CthulhuLight.Revealed.class );
				//everybody knows where they are
				for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
					if (m.alignment == alignment && m != this && m.state != m.PASSIVE && m.state != m.HUNTING) m.beckon( h.pos );
				}
			} else {
				Buff.affect( h, CthulhuLight.Seen.class );
			}
		}
		if (lit && !heroLit){
			if (onScreen()) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
			h.interrupt();
			GLog.n( Messages.get( this, phase >= 3 ? "gaze_eye" : "gaze" ) );
		}
		heroLit = lit;
	}

	/** Whether his light is on this one now, also read by his sprite every frame. */
	public boolean lights( Char ch ){
		return swallow == OUT && ch != null && ch.invisible > 0 && ch.alignment != alignment && isAlive() && (awake || Dungeon.level.locked) && seen( ch );
	}

	/** RED, PURPLE or 0, which of his lights is on this one. */
	public static int lightOn( Char ch ){
		if (ch == null || ch.invisible <= 0 || !(Dungeon.level instanceof FinalLevel)) return 0;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m instanceof Cthulhu && ((Cthulhu) m).lights( ch )) return ((Cthulhu) m).phase >= 3 ? PURPLE : RED;
		}
		return 0;
	}

	/** Whether being invisible hides this one from monsters. In the purple light it does not. */
	public static boolean hidden( Char ch ){
		return ch.invisible > 0 && lightOn( ch ) != PURPLE;
	}

	//Nothing holds the hero in place in this fight (Onyx, 2026-12-25). His horde comes from every mod, and between them its
	//monsters could keep the hero paralysed for good, so whatever holds the hero breaks on his next turn
	private static final java.util.List<Class<? extends Buff>> HOLDS = java.util.Arrays.asList(
			Paralysis.class, Frost.class, Roots.class, MagicalSleep.class, SpikyRoots.class, SoulParalysis.class, Tied.class,
			Faint.class, LockedDown.class, KetchupFlood.class, Electrified.class, Disabled.class, FrostElement.class );

	private void letGo(){
		Hero h = Dungeon.hero;
		if (h == null || !h.isAlive() || (h.paralysed <= 0 && !h.rooted)) return;
		for (Class<? extends Buff> c : HOLDS) for (Buff b : h.buffs( c )) b.detach();
	}

	private void target( int c, int color ){
		if (!onScreen()) return;
		TargetedCell t = new TargetedCell();
		t.reset( c, Actor.now() + 1 );
		if (color != -1) t.hardlight( color );
		sprite.parent.add( t );
	}

	//being invisible is no help against him
	private boolean seen( Char ch ){
		return ch != null && ch.isAlive() && fieldOfView != null && fieldOfView[ch.pos];
	}

	private void hurt( Char ch, int dmg ){
		if (ch == null || ch == this || !ch.isAlive()) return;
		ch.damage( dmg, this );
		if (ch == Dungeon.hero && !ch.isAlive()){
			Dungeon.fail( this );
			GLog.n( Messages.get( this, "kill" ) );
		}
	}

	//sends a char flying away from a point, or a random way when it stands on it
	//returns true when the char was thrown
	private boolean knockBack( Char ch, int from, int power ){
		if (ch == null || !ch.isAlive() || ch.properties().contains( Property.IMMOVABLE )) return false;
		int dir;
		if (ch.pos == from){
			dir = PathFinder.NEIGHBOURS8[Random.Int( 8 )];
		} else {
			int w = Dungeon.level.width();
			int dx = Integer.signum( ch.pos % w - from % w ), dy = Integer.signum( ch.pos / w - from / w );
			dir = dx + dy * w;
		}
		Ballistica trajectory = new Ballistica( ch.pos, ch.pos + dir, Ballistica.MAGIC_BOLT );
		if (trajectory.dist <= 0) return false;
		WandOfBlastWave.throwChar( ch, trajectory, power, true, false );
		return true;
	}

	//used by the thief
	public void markCell( int c, int color ){
		target( c, color );
	}

	//what he threw has landed, his turn can end
	public void resume(){
		next();
	}

	public void hurtBy( Char ch, int dmg ){
		hurt( ch, dmg );
	}

	//calls one of the horde near a cell, from higher up until the third eye opens and from any mod after that, or the given monster, up to the horde's limit
	public boolean callHorde( int near, int min, int max ){
		return callHorde( near, min, max, null );
	}

	public boolean callHorde( int near, int min, int max, Mob m ){
		if (noMonsters || CthulhuHorde.count( this ) >= (phase >= 3 ? 14 : 18)) return false;
		int cell = CthulhuHorde.spot( near, min, max );
		if (cell < 0) return false;
		if (m == null) m = phase >= 3 ? CthulhuHorde.random() : CthulhuHorde.earlier();
		if (m == null) return false;
		m.pos = cell;
		m.state = m.HUNTING;
		GameScene.add( m );
		Dungeon.level.occupyCell( m );
		if (onScreen()) climbOut( m );
		return true;
	}

	/** A standing tentacle was struck. Asleep, enough of these wake him. Awake, it hurts him twice as much. */
	public void armStruck( CthulhuArm arm, int dmg, Object src ){
		if (arm.isHolding()) thief.giveBack( "steal_back" );
		breakUp( new ArrayList<>( java.util.Collections.singletonList( arm.pos ) ) );
		if (onScreen()){
			if (sprite instanceof CthulhuSprite) ((CthulhuSprite) sprite).wound();
			Camera.main.shake( 3, 0.5f );
			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
		}
		if (awake){
			damage( Math.max( 20, dmg * 2 ), src );
			return;
		}
		wounds++;
		HP -= WOUND;
		if (onScreen()) sprite.showStatus( CharSprite.NEGATIVE, Integer.toString( WOUND ) );
		if (wounds >= WOUNDS){
			if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).cthulhuWakes();
			wake();
			return;
		}
		BossHealthBar.assignBoss( this );
		GLog.p( Messages.get( this, "wound" + wounds ) );
		yell( Messages.get( this, "stir" ) );
		if (marks.length == 0) restCD = 1;
	}

	/** A standing tentacle went back down by itself. */
	public void armGone( CthulhuArm arm ){
		if (arm.isHolding()) thief.giveBack( "steal_bored" );
		breakUp( new ArrayList<>( java.util.Collections.singletonList( arm.pos ) ) );
	}

	//a monster claws its way up through the floor
	private static void climbOut( Mob m ){
		if (m.sprite == null || m.sprite.parent == null) return;
		m.sprite.alpha( 0 );
		m.sprite.parent.add( new AlphaTweener( m.sprite, 1, 0.6f ) );
		CellEmitter.get( m.pos ).burst( Speck.factory( Speck.ROCK ), 5 );
	}

	//the first debuff in the order the boss bar shows them
	private Buff firstDebuff(){
		for (Buff b : buffs()){
			if (b.type == Buff.buffType.NEGATIVE && b.icon() != BuffIndicator.NONE) return b;
		}
		return null;
	}

	//A tentacle comes in over his health bar and crushes the first status effect on it, and that is what he fires next
	private void cleanse(){
		final Buff b = firstDebuff();
		if (b == null) return;
		CthulhuStatus s = CthulhuStatus.of( b );
		load( s != null ? s : CthulhuStatus.random() );
		GLog.w( Messages.get( this, "cleanse", b.name() ) );
		BossHealthBar.cleanse( b, loaded.color, new Callback() {
			@Override
			public void call() {
				if (b.target != null) b.detach();
			}
		});
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return !awake || busy > 0 || swallow != OUT || super.isInvulnerable( effect );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!awake || busy > 0 || swallow != OUT) return;
		int before = HP;
		super.damage( dmg, src );

		LockedFloor lock = Dungeon.hero.buff( LockedFloor.class );
		if (lock != null) lock.addTime( before - HP );

		if (swallow == OUT && phase <= 2 && HP <= HT / 2){
			HP = Math.max( HP, HT / 2 );
			phase = 3;
			busy = 4;
			calm( 1 );
			//the first pulse comes as soon as it is open
			roarCD = 1;
			yell( Messages.get( this, "split" ) );
			if (sprite instanceof CthulhuSprite && onScreen()){
				((CthulhuSprite) sprite).phase( 3 );
				((CthulhuSprite) sprite).openEye();
				Camera.main.shake( 2, 3f );
				Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
			}
		}
	}

	@Override
	public void die( Object cause ) {
		//the blow that should end it. He is still here, and the hero goes down his throat on his next turn
		if (swallow == OUT && Dungeon.level instanceof FinalLevel && Dungeon.hero != null && Dungeon.hero.isAlive()){
			HP = 1;
			phase = 3;
			swallow = TAKING;
			busy = 0;
			calm( 0 );
			loaded = null;
			loadedArm = -1;
			thief.giveBack( "steal_bored" );
			GLog.n( Messages.get( this, "swallow" ) );
			if (onScreen()) Camera.main.shake( 3, 1f );
			return;
		}
		if (swallow == TAKING || swallow == INSIDE){
			HP = 1;
			return;
		}
		super.die( cause );
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof CthulhuArm) ((CthulhuArm) m).leave();
		if (swallow != SPARED) GameScene.bossSlain();
		yell( Messages.get( this, swallow == SPARED ? "spared" : "defeated" ) );
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).cthulhuDefeated();
	}

	// ---- inside his head

	private void swallowHero(){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		swallow = INSIDE;
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).openHead( this );
	}

	/** Straight into his head, for the title screen's Laser fight button (LaserPractice). */
	public void swallowNow(){
		awake = true;
		swallowHero();
	}

	//The eye is dead. The rest waits for a turn of its own, so whatever killed it can finish first
	void eyeSlain(){
		swallow = SLAIN;
		Actor.add( new Actor() {
			{
				actPriority = VFX_PRIO;
			}
			@Override
			protected boolean act() {
				Actor.remove( this );
				return !isAlive() || swallow != SLAIN || wakeUp( false );
			}
			private boolean isAlive(){ return Cthulhu.this.isAlive(); }
		} );
	}

	/** The hero comes out of his head and the fight is over. False when the ending took over the screen. */
	boolean wakeUp( boolean spare ){
		swallow = spare ? SPARED : SLAIN;
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).closeHead();
		die( Dungeon.hero );
		if (spare){
			EyeOfYendor eye = new EyeOfYendor();
			if (!eye.collect()) Dungeon.level.drop( eye, Dungeon.hero.pos );
			GLog.p( Messages.get( this, "gift" ) );
		}
		//a boss crawl goes on to its next boss, the endings are for a run that ends here
		if (Dungeon.bossCrawl || !(com.watabou.noosa.Game.scene() instanceof GameScene)) return true;
		CthulhuEndScene.show( spare );
		return false;
	}

	@Override
	public void notice() {
		//only his own pain wakes him
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String AWAKE = "awake";
	private static final String PHASE = "phase";
	private static final String BUSY = "busy";
	private static final String WOUNDED = "wounds";
	private static final String MARKED = "marked";
	private static final String AIMED = "aimed";
	private static final String ALSO = "also";
	private static final String CRACKED = "cracked";
	private static final String TIMES = "times";
	private static final String LOADED = "loaded";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( AWAKE, awake );
		bundle.put( PHASE, phase );
		bundle.put( BUSY, busy );
		bundle.put( WOUNDED, wounds );
		Mark[] all = marks;
		bundle.put( MARKED, marked() );
		bundle.put( AIMED, aimed() );
		bundle.put( ALSO, Math.max( 0, all.length - 1 ) );
		for (int i = 1; i < all.length; i++){
			bundle.put( MARKED + i, all[i].what );
			bundle.put( AIMED + i, all[i].at );
		}
		bundle.put( CRACKED, array( cracked ) );
		bundle.put( TIMES, new int[]{ last, volley, restCD, cleanseCD, statusCD, spawnCD, roarCD, loadedArm, loadedFor } );
		if (loaded != null) bundle.put( LOADED, loaded );
		bundle.put( "thief_cd", thiefCD );
		bundle.put( "swallow", swallow );
		thief.store( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//saves from before the fight was finished had none of this, and 999999 health
		if (!bundle.contains( PHASE )){
			HP = HT = MAX_HP;
			return;
		}
		awake = bundle.getBoolean( AWAKE );
		phase = bundle.getInt( PHASE );
		busy = bundle.getInt( BUSY );
		wounds = bundle.getInt( WOUNDED );
		//saves from before 2026-12-27 had slams and thrown loot in here, whatever was coming then is off
		int[] t = bundle.contains( TIMES ) ? bundle.getIntArray( TIMES ) : null;
		if (t != null && t.length >= 9){
			last = t[0]; volley = t[1]; restCD = t[2]; cleanseCD = t[3]; statusCD = t[4]; spawnCD = t[5]; roarCD = t[6]; loadedFor = t[8];
			if (bundle.contains( LOADED ) && t[7] >= 0 && t[7] < CthulhuArt.TENTACLES.length){
				loaded = bundle.getEnum( LOADED, CthulhuStatus.class );
				loadedArm = t[7];
			}
			ArrayList<Mark> all = new ArrayList<>();
			int more = bundle.contains( ALSO ) ? bundle.getInt( ALSO ) : 0;
			for (int i = 0; i <= more; i++){
				int what = bundle.getInt( i == 0 ? MARKED : MARKED + i );
				int[] a = bundle.getIntArray( i == 0 ? AIMED : AIMED + i );
				if (what != NOTHING && a != null && a.length > 0 && (what != STATUS || loaded != null)) all.add( new Mark( what, a ) );
			}
			marks = all.toArray( NONE );
			int[] c = bundle.getIntArray( CRACKED );
			if (c != null) for (int i : c) cracked.add( i );
		}
		if (bundle.contains( "thief_cd" )) thiefCD = bundle.getInt( "thief_cd" );
		if (bundle.contains( "swallow" )) swallow = bundle.getInt( "swallow" );
		thief.restore( bundle );
		//saves from before the roar had an awake first phase, he goes straight to the second now
		if (awake && phase < 2) phase = 2;
		if (awake || wounds > 0) BossHealthBar.assignBoss( this );
	}
}
