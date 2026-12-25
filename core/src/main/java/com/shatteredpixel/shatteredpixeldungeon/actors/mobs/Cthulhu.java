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
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArt;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuFx;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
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

//Abyssalnite's final boss. Abyssalnite left him as a rat with 999999 health, the fight here is Onyx's.
//Phase 1, he dreams in the pit and nothing can hurt him there. His floor tentacles slam down on whoever is near. A slam
//that hits nobody leaves the tentacle caught in the floor (CthulhuArm), and one hit on it reaches him through the dream.
//Three of those wake him, and with each one more tentacles come down at once. A slam crushes his own monsters too.
//Phase 2, he wakes with the purple roar. Every monster he can see turns into a random monster from anywhere in the game
//(CthulhuHorde), he roars again every few turns and keeps calling more, and he has the slams and the mind blast.
//Phase 3, at half health his head splits open and he pulls the game's own files out of it to use on the hero
//(CthulhuFiles), along with the eye beam from inside the split.
//A caught tentacle takes double damage for him all through the fight. Nobody hides from him, his eyes light up whoever is
//invisible and it ends there. Now and then a tentacle crushes one of the status effects on his health bar.
//Beating him opens the way to the Yendor hall.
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

	private static final int MAX_HP = 1200;
	//hits on caught tentacles that wake him, and what each takes from him while he dreams
	private static final int WOUNDS = 3, WOUND = 60;
	//how far a tentacle reaches from its hole, in cells
	private static final int REACH = 10;

	private boolean awake = false;
	private int phase = 1;
	//turns left in a phase change, he cannot be hurt and does nothing
	private int busy = 0;

	private int mindCD = 4, beamCD = 2, cleanseCD = 4, slamCD = 1;
	private int wounds = 0;
	//for each of the eight floor tentacles, the cell it is reared up over and the cell it is caught in, or -1
	private int[] rear = none(), stuck = none();
	private int beamTarget = -1;
	//while he dreams he calls a monster every few turns, up to a limit
	private static final int SPAWN_EVERY = 4, SPAWN_MAX = 10;
	//awake in phase 2 the horde from the whole game keeps coming, far more of them
	private static final int HORDE_EVERY = 2, HORDE_MAX = 18, ROAR_EVERY = 12;
	private int spawnCD = 3, roarCD = ROAR_EVERY, fileCD = 2, fileWait = 0;
	private final CthulhuFiles files = new CthulhuFiles( this );
	//the final test arena (Gallery "final") can play the boss alone, nothing is called or spawned
	public static boolean noMonsters = false;

	private static int[] none(){
		int[] a = new int[CthulhuArt.TENTACLES.length];
		java.util.Arrays.fill( a, -1 );
		return a;
	}

	//read by his sprite, which shows what each tentacle and his eye are doing
	public int rearing( int arm ){ return rear[arm]; }
	public int stuck( int arm ){ return stuck[arm]; }
	public boolean charging(){ return beamTarget >= 0; }

	public int wounds(){
		return wounds;
	}

	public int phase(){
		return phase;
	}

	//for the screenshot tour's log
	public String debug(){
		return "busy " + busy + " paralysed " + paralysed + " time " + cooldown() + " now " + Actor.now() + " ready " + (Dungeon.hero != null && Dungeon.hero.ready) + " waiting on " + (Actor.current() == null ? "none" : Actor.current().getClass().getSimpleName());
	}

	//the screenshot tour starts what he does by hand
	public void testAct(){ busy = 0; act(); }
	public void testCleanse(){ cleanse(); }
	public void testReady(){ busy = 0; }

	public CthulhuFiles files(){
		return files;
	}

	public boolean awake(){
		return awake;
	}

	public void wake(){
		if (awake) return;
		awake = true;
		state = HUNTING;
		phase = 2;
		busy = 2;
		slamCD = 3;
		BossHealthBar.assignBoss( this );
		yell( Messages.get( this, "notice" ) );
		Music.INSTANCE.play( Assets.Music.HALLS_BOSS, true );
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
		roar( true );
	}

	//The purple roar. Every monster he can see turns into a random one from anywhere in the game, and more come.
	//The first roar, when he wakes, calls a whole crowd
	public void roar( boolean first ){
		if (sprite instanceof CthulhuSprite && onScreen()){
			((CthulhuSprite) sprite).roar();
			Camera.main.shake( 3, 1.5f );
			GameScene.flash( 0x3A0E5A );
			Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
		}
		yell( Messages.get( this, first ? "roar_first" : "roar" ) );
		int changed = 0;
		for (Mob m : CthulhuHorde.onScreen( this )){
			if (CthulhuHorde.transform( m )) changed++;
		}
		Char h = Dungeon.hero;
		int extra = first ? 8 : 3;
		for (int i = 0; i < extra && h != null; i++) callHorde( h.pos, 3, 8 );
		if (changed > 0) GLog.w( Messages.get( this, "roar_change", changed ) );
	}

	private boolean onScreen(){
		return sprite != null && sprite.parent != null;
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//asleep he only stirs once the arena is sealed
		if (!awake && !Dungeon.level.locked){
			spend( TICK );
			return true;
		}
		//whatever else holds him, he looks
		gaze();
		letGo();
		if (paralysed > 0){
			spend( TICK );
			return true;
		}
		if (busy > 0){
			busy--;
			spend( TICK );
			return true;
		}

		mindCD--; beamCD--; cleanseCD--; slamCD--; fileCD--;

		//attacks already marked land where they were marked
		for (int c : rear) if (c >= 0) return resolveSlams();
		if (beamTarget >= 0){
			fireBeam();
			spend( TICK );
			return true;
		}
		if (files.pending()){
			spend( TICK );
			if (fileWait > 0){
				fileWait--;
				return true;
			}
			return files.resolve();
		}

		//he dreams, and what he dreams comes at the hero
		if (!awake){
			spawnCD--;
			if (spawnCD <= 0 && summon()) spawnCD = SPAWN_EVERY;
			Char h = Dungeon.hero;
			if (seen( h ) && slamCD <= 0){
				enemy = h;
				if (rearUp( h.pos, 1 + wounds )) slamCD = 4;
			}
			spend( TICK );
			return true;
		}

		//phase 2, the horde from the whole game keeps coming and he roars again now and then
		if (phase == 2){
			spawnCD--;
			roarCD--;
			if (roarCD <= 0){
				roar( false );
				roarCD = ROAR_EVERY;
				spend( TICK );
				return true;
			}
			if (spawnCD <= 0 && Dungeon.hero != null){
				callHorde( Dungeon.hero.pos, 3, 8 );
				spawnCD = HORDE_EVERY;
			}
		}

		if (cleanseCD <= 0 && firstDebuff() != null){
			cleanse();
			cleanseCD = 10;
			spend( TICK );
			return true;
		}

		//the usual monster rules, so allies can be picked, but hiding from him does not work
		enemy = chooseEnemy();
		if (enemy == null && seen( Dungeon.hero )) enemy = Dungeon.hero;
		enemySeen = seen( enemy );
		if (!enemySeen){
			spend( TICK );
			return true;
		}

		if (phase >= 3 && fileCD <= 0){
			fileCD = 3;
			spend( TICK );
			return files.start( enemy );
		} else if (phase >= 3 && beamCD <= 0){
			chargeBeam( enemy.pos );
			beamCD = 6;
		} else if (mindCD <= 0){
			mindBlast();
			mindCD = phase >= 3 ? 9 : 11;
		} else if (slamCD <= 0 && rearUp( enemy.pos, phase )){
			slamCD = 5;
		}

		spend( TICK );
		return true;
	}

	//The light of his eyes. It stays on anybody invisible for as long as they are (Onyx, 2026-12-25). They keep the look and
	//the bonuses of being invisible, but he and every monster of his see them. His sprite draws the light, this says it came on
	private boolean heroLit = false;

	private void gaze(){
		boolean lit = lights( Dungeon.hero );
		if (lit && !heroLit){
			if (onScreen()) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
			Dungeon.hero.interrupt();
			GLog.n( Messages.get( this, phase >= 3 ? "gaze_eye" : "gaze" ) );
		}
		heroLit = lit;
	}

	/** Whether his light is on this one now, also read by his sprite every frame. */
	public boolean lights( Char ch ){
		return ch != null && ch.invisible > 0 && ch.alignment != alignment && isAlive() && (awake || Dungeon.level.locked) && seen( ch );
	}

	/** Whether being invisible hides this one from monsters. In his light it does not. */
	public static boolean hidden( Char ch ){
		if (ch.invisible <= 0) return false;
		if (!(Dungeon.level instanceof FinalLevel)) return true;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m instanceof Cthulhu && ((Cthulhu) m).lights( ch )) return false;
		}
		return true;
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
		WandOfBlastWave.throwChar( ch, trajectory, power );
		return true;
	}

	//used by the file attacks of phase 3 (CthulhuFiles)
	public void markCell( int c, int color ){
		target( c, color );
	}

	public void markCell( int c, int color, int turns ){
		if (!onScreen()) return;
		TargetedCell t = new TargetedCell();
		t.reset( c, Actor.now() + turns );
		if (color != -1) t.hardlight( color );
		sprite.parent.add( t );
	}

	//a file attack in flight has landed, his turn can end
	public void resume(){
		next();
	}

	public void hurtBy( Char ch, int dmg ){
		hurt( ch, dmg );
	}

	public void throwFrom( Char ch, int from, int power ){
		knockBack( ch, from, power );
	}

	//the banner waits one more turn before it lands
	public void delayFiles( int turns ){
		fileWait = turns;
	}

	//he reels and does nothing for a few turns, and can be hurt all the while
	public void stagger( int turns ){
		busy = 0;
		Buff.prolong( this, Paralysis.class, turns );
		if (sprite != null && onScreen()) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "reel" ) );
	}

	//calls one monster of the whole game's horde near a cell, or the given monster, up to the horde's limit
	public boolean callHorde( int near, int min, int max ){
		return callHorde( near, min, max, null );
	}

	public boolean callHorde( int near, int min, int max, Mob m ){
		if (noMonsters || CthulhuHorde.count( this ) >= HORDE_MAX) return false;
		int cell = CthulhuHorde.spot( near, min, max );
		if (cell < 0) return false;
		if (m == null) m = CthulhuHorde.random();
		if (m == null) return false;
		m.pos = cell;
		m.state = m.HUNTING;
		GameScene.add( m );
		Dungeon.level.occupyCell( m );
		if (onScreen()) ScrollOfTeleportation.appear( m, m.pos );
		return true;
	}

	/** A caught tentacle was struck. Asleep, enough of these wake him. Awake, it hurts him twice as much. */
	public void armStruck( int arm, int dmg, Object src ){
		if (arm < 0 || arm >= stuck.length) return;
		stuck[arm] = -1;
		if (onScreen()){
			if (sprite instanceof CthulhuSprite) ((CthulhuSprite) sprite).wound( arm );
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
		GLog.p( Messages.get( this, "wound" + wounds ) );
		yell( Messages.get( this, "stir" ) );
		summon();
		summon();
		spawnCD = SPAWN_EVERY;
		slamCD = 2;
	}

	/** A caught tentacle worked itself free. */
	public void armFree( int arm ){
		if (arm >= 0 && arm < stuck.length) stuck[arm] = -1;
	}

	//Calls one of the arena's monsters (FinalLevel.arenaMob) up out of the dark, a few cells from the hero and hunting them,
	//the way the Dwarf King and Yog call theirs. False when the arena is full or no cell is free
	private boolean summon(){
		if (noMonsters) return false;
		Char h = Dungeon.hero;
		if (h == null || !h.isAlive()) return false;
		int count = 0;
		for (Mob m : Dungeon.level.mobs){
			if (m != this && m.alignment == Alignment.ENEMY && !(m instanceof CthulhuArm)) count++;
		}
		if (count >= SPAWN_MAX) return false;
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance( c, h.pos );
			if (d >= 3 && d <= 7 && Dungeon.level.passable[c] && !Dungeon.level.solid[c]
					&& !Dungeon.level.avoid[c] && !Dungeon.level.pit[c] && Actor.findChar( c ) == null) spots.add( c );
		}
		if (spots.isEmpty()) return false;
		Mob m = FinalLevel.arenaMob();
		m.pos = Random.element( spots );
		m.state = m.HUNTING;
		GameScene.add( m );
		if (onScreen()) ScrollOfTeleportation.appear( m, m.pos );
		return true;
	}

	//The slam. A floor tentacle rears up over a line of cells, and next turn comes down along it
	private static int hole( int arm ){
		int[] t = CthulhuArt.TENTACLES[arm];
		return (t[1] / 16) * Dungeon.level.width() + t[0] / 16;
	}

	//the cells a tentacle falls across, from its hole to its tip, and the cells beside the tip
	private static ArrayList<Integer> slamCells( int arm, int tip ){
		ArrayList<Integer> cells = new ArrayList<>();
		int w = Dungeon.level.width();
		float x = CthulhuArt.TENTACLES[arm][0], y = CthulhuArt.TENTACLES[arm][1], tx = (tip % w) * 16 + 8, ty = (tip / w) * 16 + 8;
		int steps = Math.max( 1, (int)(PointF.distance( new PointF( x, y ), new PointF( tx, ty ) ) / 4) );
		for (int i = 0; i <= steps; i++){
			int c = (int)(y + (ty - y) * i / steps) / 16 * w + (int)(x + (tx - x) * i / steps) / 16;
			if (!cells.contains( c )) cells.add( c );
		}
		if (!cells.contains( tip )) cells.add( tip );
		for (int n : PathFinder.NEIGHBOURS4) if (!cells.contains( tip + n )) cells.add( tip + n );
		for (int i = cells.size() - 1; i >= 0; i--){
			int c = cells.get( i );
			if (!Dungeon.level.insideMap( c ) || Dungeon.level.solid[c] || !Dungeon.level.passable[c]) cells.remove( i );
		}
		return cells;
	}

	//the nearest tentacle that is free and can reach a cell, or -1
	private int armFor( int cell ){
		int best = -1;
		float near = REACH * 16;
		int w = Dungeon.level.width();
		for (int k = 0; k < rear.length; k++){
			if (rear[k] >= 0 || stuck[k] >= 0) continue;
			float d = PointF.distance( new PointF( CthulhuArt.TENTACLES[k][0], CthulhuArt.TENTACLES[k][1] ), new PointF( (cell % w) * 16 + 8, (cell / w) * 16 + 8 ) );
			if (d <= near){
				near = d;
				best = k;
			}
		}
		return best;
	}

	//The first tentacle takes aim at the cell itself, the others at cells round it, so a step aside has to be the right one
	public boolean rearUp( int cell, int count ){
		ArrayList<Integer> round = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (c != cell && Dungeon.level.distance( c, cell ) == 2 && Dungeon.level.passable[c] && !Dungeon.level.solid[c]) round.add( c );
		}
		boolean any = false;
		for (int i = 0; i < count; i++){
			int to = cell;
			if (i > 0){
				if (round.isEmpty()) break;
				to = Random.element( round );
				round.remove( (Integer) to );
			}
			int k = armFor( to );
			if (k < 0) continue;
			rear[k] = to;
			any = true;
			for (int c : slamCells( k, to )) target( c, -1 );
		}
		if (any){
			GLog.w( Messages.get( this, count > 1 ? "slams" : "slam" ) );
			if (onScreen()) Sample.INSTANCE.play( Assets.Sounds.MISS, 1f, 0.5f );
		}
		return any;
	}

	private boolean resolveSlams(){
		spend( TICK );
		final ArrayList<int[]> down = new ArrayList<>();
		for (int k = 0; k < rear.length; k++) if (rear[k] >= 0) down.add( new int[]{ k, rear[k] } );
		if (!(sprite instanceof CthulhuSprite) || !onScreen()){
			rear = none();
			for (int[] d : down) slamHits( d[0], d[1] );
			return true;
		}
		//one after the other, his turn is over when the last has landed
		final int[] left = { down.size() };
		for (int i = 0; i < down.size(); i++){
			final int k = down.get( i )[0], tip = down.get( i )[1];
			((CthulhuSprite) sprite).slam( k, tip, i * 0.16f, new Callback() {
				@Override
				public void call() {
					rear[k] = -1;
					slamHits( k, tip );
					if (--left[0] == 0) next();
				}
			});
		}
		return false;
	}

	private void slamHits( int k, int tip ){
		ArrayList<Integer> cells = slamCells( k, tip );
		boolean softened = false;
		for (int c : cells){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this || ch instanceof CthulhuArm) continue;
			if (ch.alignment == alignment){
				//he does not care what he falls on
				hurt( ch, Random.NormalIntRange( 60, 90 ) );
			} else {
				softened = true;
				hurt( ch, Random.NormalIntRange( 20, 30 ) );
				knockBack( ch, hole( k ), 2 );
			}
		}
		if (onScreen()){
			Camera.main.shake( 3, 0.3f );
			Sample.INSTANCE.play( Assets.Sounds.BLAST );
		}
		//it hit bare floor, and the tip is caught there
		if (softened || !isAlive()) return;
		int at = -1;
		if (cells.contains( tip ) && Actor.findChar( tip ) == null) at = tip;
		else for (int c : cells){
			if (Actor.findChar( c ) == null && !Dungeon.level.pit[c] && (at < 0 || Dungeon.level.distance( c, tip ) < Dungeon.level.distance( at, tip ))) at = c;
		}
		if (at < 0) return;
		CthulhuArm arm = new CthulhuArm( k );
		arm.pos = at;
		stuck[k] = at;
		GameScene.add( arm );
		if (!awake && wounds == 0) GLog.p( Messages.get( this, "caught" ) );
	}

	//Rings of thought from his head throw the minds of everything he can see into chaos
	public void mindBlast(){
		if (sprite instanceof CthulhuSprite && onScreen()){
			((CthulhuSprite) sprite).mindBlast();
			GameScene.flash( 0x1E0B30 );
			Camera.main.shake( 1, 0.6f );
			Sample.INSTANCE.play( Assets.Sounds.CHARMS );
		}
		ArrayList<Char> minds = new ArrayList<>();
		for (Char ch : Actor.chars()){
			if (ch != this && ch.alignment != alignment && seen( ch )) minds.add( ch );
		}
		for (Char ch : minds){
			hurt( ch, Random.NormalIntRange( 6, 12 ) );
			if (!ch.isAlive()) continue;
			if (onScreen()){
				PointF p = DungeonTilemap.tileCenterToWorld( ch.pos );
				GameScene.effectOverFog( CthulhuFx.daze( p.x, p.y - 12 ) );
			}
			Buff.prolong( ch, Vertigo.class, 5f );
		}
		if (minds.contains( Dungeon.hero )) GLog.w( Messages.get( this, "mind" ) );
	}

	//The third eye charges on a cell, next turn it fires a beam along that line. It goes through the statues round the pit
	public void chargeBeam( int target ){
		beamTarget = target;
		Ballistica b = new Ballistica( pos, target, Ballistica.STOP_TARGET );
		for (int c : b.subPath( 1, b.dist )) target( c, 0xAA44FF );
		if (onScreen()) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
		GLog.w( Messages.get( this, "charge" ) );
	}

	public void fireBeam(){
		Ballistica b = new Ballistica( pos, beamTarget, Ballistica.STOP_TARGET );
		beamTarget = -1;
		ArrayList<Char> hit = new ArrayList<>();
		for (int c : b.subPath( 1, b.dist )){
			Char ch = Actor.findChar( c );
			if (ch != null && ch != this) hit.add( ch );
		}
		for (Char ch : hit) hurt( ch, Random.NormalIntRange( 25, 40 ) );
		if (onScreen()){
			if (sprite instanceof CthulhuSprite) ((CthulhuSprite) sprite).fireBeam( b.collisionPos );
			Camera.main.shake( 2, 0.4f );
			Sample.INSTANCE.play( Assets.Sounds.RAY );
		}
	}

	//the first debuff in the order the boss bar shows them
	private Buff firstDebuff(){
		for (Buff b : buffs()){
			if (b.type == Buff.buffType.NEGATIVE && b.icon() != BuffIndicator.NONE) return b;
		}
		return null;
	}

	//A tentacle comes down over his health bar and crushes the first status effect on it
	private void cleanse(){
		final Buff b = firstDebuff();
		GLog.w( Messages.get( this, "cleanse", b.name() ) );
		BossHealthBar.cleanse( b, new Callback() {
			@Override
			public void call() {
				if (b.target != null) b.detach();
			}
		});
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return !awake || busy > 0 || super.isInvulnerable( effect );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!awake || busy > 0) return;
		int before = HP;
		super.damage( dmg, src );

		LockedFloor lock = Dungeon.hero.buff( LockedFloor.class );
		if (lock != null) lock.addTime( before - HP );

		if (phase <= 2 && HP <= HT / 2){
			HP = Math.max( HP, HT / 2 );
			phase = 3;
			busy = 4;
			fileCD = 1;
			rear = none();
			yell( Messages.get( this, "split" ) );
			if (sprite instanceof CthulhuSprite && onScreen()){
				((CthulhuSprite) sprite).phase( 3 );
				((CthulhuSprite) sprite).splitHead();
				Camera.main.shake( 2, 3f );
				Sample.INSTANCE.play( Assets.Sounds.CHALLENGE );
			}
		}
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof CthulhuArm) ((CthulhuArm) m).leave();
		CthulhuFiles.credits( this );
		GameScene.bossSlain();
		yell( Messages.get( this, "defeated" ) );
		if (Dungeon.level instanceof FinalLevel) ((FinalLevel) Dungeon.level).cthulhuDefeated();
	}

	@Override
	public void notice() {
		//only his own pain wakes him
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String SPAWN = "spawn";
	private static final String AWAKE = "awake";
	private static final String PHASE = "phase";
	private static final String BUSY = "busy";
	private static final String COOLDOWNS = "cooldowns";
	private static final String REAR = "rear";
	private static final String STUCK = "stuck";
	private static final String WOUNDED = "wounds";
	private static final String BEAM = "beam_target";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( AWAKE, awake );
		bundle.put( PHASE, phase );
		bundle.put( BUSY, busy );
		bundle.put( COOLDOWNS, new int[]{ 0, 0, mindCD, beamCD, cleanseCD, slamCD } );
		bundle.put( REAR, rear );
		bundle.put( STUCK, stuck );
		bundle.put( WOUNDED, wounds );
		bundle.put( BEAM, beamTarget );
		bundle.put( SPAWN, spawnCD );
		bundle.put( "horde_cds", new int[]{ roarCD, fileCD, fileWait } );
		files.store( bundle );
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
		int[] cd = bundle.getIntArray( COOLDOWNS );
		if (cd != null && cd.length >= 5){
			mindCD = cd[2]; beamCD = cd[3]; cleanseCD = cd[4];
			if (cd.length >= 6) slamCD = cd[5];
		}
		rear = arms( bundle, REAR );
		stuck = arms( bundle, STUCK );
		wounds = bundle.getInt( WOUNDED );
		beamTarget = bundle.getInt( BEAM );
		if (bundle.contains( SPAWN )) spawnCD = bundle.getInt( SPAWN );
		int[] h = bundle.contains( "horde_cds" ) ? bundle.getIntArray( "horde_cds" ) : null;
		if (h != null && h.length >= 3){ roarCD = h[0]; fileCD = h[1]; fileWait = h[2]; }
		files.restore( bundle );
		//saves from before the roar had an awake first phase, he goes straight to the second now
		if (awake && phase < 2) phase = 2;
		if (awake || wounds > 0) BossHealthBar.assignBoss( this );
	}

	//saves from before the tentacles could be caught have none of this
	private static int[] arms( Bundle bundle, String key ){
		int[] a = bundle.contains( key ) ? bundle.getIntArray( key ) : null;
		return a != null && a.length == CthulhuArt.TENTACLES.length ? a : none();
	}
}
