/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwarmIntelTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Surprise;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

public abstract class Mob extends Char {

	//Magic Ling PD, marks natural animals
	public boolean isAnimal = false;

	{
		actPriority = MOB_PRIO;
		
		alignment = Alignment.ENEMY;
	}

	public AiState SLEEPING     = new Sleeping();
	public AiState HUNTING		= new Hunting();
	public AiState INVESTIGATING= new Investigating();
	public AiState WANDERING	= new Wandering();
	public AiState FLEEING		= new Fleeing();
	public AiState PASSIVE		= new Passive();
	public AiState state = SLEEPING;
	
	public Class<? extends CharSprite> spriteClass;
	
	protected int target = -1;
	
	public int defenseSkill = 0;
	//SPS compat fields
	protected boolean skilluse = false;
	protected Object lootOther = null;
	protected float lootChanceOther = 0;
	
	public int EXP = 1;
	//Experienced PD cycles, see mechanics/Cycles. A monster is scaled once.
	public boolean cycleScaled = false;
	public int maxLvl = Hero.MAX_LEVEL-1;
	
	public Char enemy;
	//rearranged, Re-ARranged PD's buildings ask a monster who it is after
	public Char targetingChar() {
		return enemy;
	}
	protected int enemyID = -1; //used for save/restore
	public boolean enemySeen; //public for Summoning PD
	//summoning, Summoning PD links clones and horde members to their leader
	public int hordeHead = -1;
	public boolean hordeSpawned = false;

	//summoning, Summoning PD tags spells cast by monsters with this
	public static class MagicalAttack {
		public Mob caster;
		public int damage;

		public MagicalAttack(Mob attacker, int damage){
			caster = attacker;
			this.damage = damage;
		}
	}

	//Tower PD shims. Marks a monster that attacks from range, and which targets it would rather skip
	//(the preference is kept for the ported monsters and does not change target choice here).
	public boolean ranged = false;
	//Tower PD, an arena mob that stays on its guard cell, read by the arena's wave code
	public boolean mapGuard = false;
	public enum TargetingPreference { NONE, NOT_AMULET, NOT_WALLS, NOT_HERO, ONLY_AMULET }
	public TargetingPreference targetingPreference = TargetingPreference.NONE;
	protected boolean alerted = false;

	protected static final float TIME_TO_WAKE_UP = 1f;

	protected boolean firstAdded = true;
	//from Transformation PD, called after an AllyBuff converts this mob to an ally
	public void onAllyConversion(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff source) {
	}

	//from Transformation PD, marks a ranged attack that uses the physical pipeline
	private boolean pendingPhysicalRanged = false;

	protected void beginPhysicalRangedAttack() {
		pendingPhysicalRanged = true;
	}

	protected void completePhysicalAttack(Char target, boolean hit) {
		boolean ranged = pendingPhysicalRanged;
		pendingPhysicalRanged = false;
		if (hit && ranged && this instanceof RangedAttack) {
			((RangedAttack) this).onRangedAttackHit(target);
		}
	}

	protected boolean doPhysicalRangedAttack(Char enemy) {
		return doPhysicalRangedAttack(enemy, false);
	}

	protected boolean doPhysicalRangedAttack(Char enemy, boolean zapAnimation) {
		beginPhysicalRangedAttack();
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			if (zapAnimation) sprite.zap(enemy.pos); else sprite.attack(enemy.pos);
			return false;
		} else {
			boolean hit = attack( enemy );
			completePhysicalAttack(enemy, hit);
			Invisibility.dispel(this);
			spend( attackDelay() );
			return true;
		}
	}

	protected void onAdd(){
		if (firstAdded) {
			//modify health for ascension challenge if applicable, only on first add
			float percent = HP / (float) HT;
			HT = Math.round(HT * AscensionChallenge.statModifier(this));
			HP = Math.round(HT * percent);
			com.shatteredpixel.shatteredpixeldungeon.TooCruel.mobFirstAdded(this); //toocruel
			com.shatteredpixel.shatteredpixeldungeon.PoweredPD.mobFirstAdded(this); //powered, difficulty
			firstAdded = false;
		}
	}

	private static final String STATE	= "state";
	private static final String SEEN	= "seen";
	private static final String TARGET	= "target";
	private static final String MAX_LVL	= "max_lvl";

	private static final String ENEMY_ID	= "enemy_id";

	private static final String SWARM_TIME = "swarm_time";

	//for stealth gameplay
	private static final String USING_STEALTH = "using_stealth";
	private static final String INVEST_TURNS = "invest_turns";
	private static final String WANDER_POSITIONS = "wander_positions";
	private static final String WANDER_POS_IDX = "wander_pos_idx";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );
		if (cycleScaled) bundle.put( "cyclescaled", true );

		if (state == SLEEPING) {
			bundle.put( STATE, Sleeping.TAG );
		} else if (state == WANDERING) {
			bundle.put( STATE, Wandering.TAG );
		} else if (state == INVESTIGATING) {
			bundle.put( STATE, Investigating.TAG );
		} else if (state == HUNTING) {
			bundle.put( STATE, Hunting.TAG );
		} else if (state == FLEEING) {
			bundle.put( STATE, Fleeing.TAG );
		} else if (state == PASSIVE) {
			bundle.put( STATE, Passive.TAG );
		}
		bundle.put( SEEN, enemySeen );
		bundle.put( TARGET, target );
		bundle.put( MAX_LVL, maxLvl );

		if (enemy != null) {
			bundle.put(ENEMY_ID, enemy.id() );
		}

		bundle.put(SWARM_TIME, timeSeenAt);

		bundle.put( USING_STEALTH, usingStealthGamePlay );
		if (usingStealthGamePlay){
			bundle.put(INVEST_TURNS, investigatingTurns);
			if (wanderPositions != null) {
				bundle.put(WANDER_POSITIONS, wanderPositions);
				bundle.put(WANDER_POS_IDX, wanderPosIdx);
			}
		}
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );
		cycleScaled = bundle.getBoolean( "cyclescaled" );

		if (bundle.getBoolean(USING_STEALTH)) {
			activateSteathGameplayBehaviour();

			investigatingTurns = bundle.getInt(INVEST_TURNS);
			if (bundle.contains(WANDER_POSITIONS)) {
				wanderPositions = bundle.getIntArray(WANDER_POSITIONS);
				wanderPosIdx = bundle.getInt(WANDER_POS_IDX);
			}
		}

		String state = bundle.getString( STATE );
		if (state.equals( Sleeping.TAG )) {
			this.state = SLEEPING;
		} else if (state.equals( Wandering.TAG )) {
			this.state = WANDERING;
		} else if (state.equals( Investigating.TAG )) {
			this.state = INVESTIGATING;
		} else if (state.equals( Hunting.TAG )) {
			this.state = HUNTING;
		} else if (state.equals( Fleeing.TAG )) {
			this.state = FLEEING;
		} else if (state.equals( Passive.TAG )) {
			this.state = PASSIVE;
		}

		enemySeen = bundle.getBoolean( SEEN );

		target = bundle.getInt( TARGET );

		maxLvl = bundle.getInt(MAX_LVL);

		if (bundle.contains(ENEMY_ID)) {
			enemyID = bundle.getInt(ENEMY_ID);
		}

		timeSeenAt = bundle.getFloat( SWARM_TIME );

		//no need to actually save this, must be false
		firstAdded = false;
	}

	//mobs need to remember their targets after every actor is added
	public void restoreEnemy(){
		if (enemyID != -1 && enemy == null) enemy = (Char)Actor.findById(enemyID);
	}
	
	public CharSprite sprite() {
		return Reflection.newInstance(spriteClass);
	}
	
	@Override
	protected boolean act() {

		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.riverErosion(this); //xun
		com.shatteredpixel.shatteredpixeldungeon.items.rings.specialrings.WeddingRing.allyActs(this); //ringed, wedding ring
		super.act();

		com.shatteredpixel.shatteredpixeldungeon.mechanics.Cycles.scale( this );
		boolean justAlerted = alerted;
		alerted = false;
		
		if (justAlerted){
			sprite.showAlert();
		} else {
			sprite.hideAlert();
			sprite.hideLost();
			sprite.hideInvestigate();
		}
		
		if (paralysed > 0) {
			enemySeen = false;
			processSwarmIntel(false);
			spend( TICK );
			return true;
		}

		//Transformation PD, the DM400's Routine scares what it sees
		if (Dungeon.hero != null && alignment != Char.Alignment.ALLY && fieldOfView[Dungeon.hero.pos]
				&& Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Routine.OverLoad.class) != null
				&& buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Routine.TerrorCd.class) == null
				&& Dungeon.hero.hasTalent(Talent.TERROR_MACH) && state != SLEEPING){
			Buff.affect(this, Terror.class, 2*Dungeon.hero.pointsInTalent(Talent.TERROR_MACH)).object = Dungeon.hero.id();
			Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.dm400.Routine.TerrorCd.class);
		}

		if (buff(Terror.class) != null || buff(Dread.class) != null ){
			state = FLEEING;
		}
		
		enemy = chooseEnemy();
		
		boolean enemyInFOV = enemy != null && enemy.isAlive() && fieldOfView[enemy.pos] && !Cthulhu.hidden( enemy );

		//prevents action, but still updates enemy seen status
		if (buff(Feint.AfterImage.FeintConfusion.class) != null){
			enemySeen = enemyInFOV;
			spend( TICK );
			return true;
		}

		com.shatteredpixel.shatteredpixeldungeon.TooCruel.mobBeforeAct(this, enemyInFOV); //toocruel
		AiState curState = state;
		boolean result = state.act( enemyInFOV, justAlerted );

		//if we just swapped into hunting, this gets processed again
		processSwarmIntel(enemyInFOV && state == curState);

		//for updating hero FOV
		if (buff(PowerOfMany.PowerBuff.class) != null){
			Dungeon.level.updateFieldOfView( this, fieldOfView );
			GameScene.updateFog(pos, viewDistance+(int)Math.ceil(speed()));
		}

		return result;
	}

	private float timeSeenAt = Float.MAX_VALUE;

	protected void processSwarmIntel( boolean enemyInFOV ){
		if (alignment == Alignment.ENEMY && state == HUNTING
				&& Dungeon.isChallenged(Challenges.SWARM_INTELLIGENCE)
				&& enemyInFOV && enemy != null && enemy.alignment == Alignment.ALLY) {

			if (timeSeenAt >= now()){
				timeSeenAt = now()-1; //starts at 2
			}

			int range = swarmAlertRange();
			for (Mob mob : Dungeon.level.mobs) {
				if (mob.alignment == Alignment.ENEMY
						&& mob.paralysed <= 0
						&& Dungeon.level.distance(pos, mob.pos) <= range
						&& mob.state != mob.HUNTING) {
					if (!com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.noMoreMob(mob)) mob.beckon(	enemy.pos); //transformation, No More Mob
				}
			}
			Buff.affect( Dungeon.hero, SwarmIntelTracker.class );
		} else {
			timeSeenAt = Float.MAX_VALUE;
		}
	}

	public int swarmAlertRange(){
		int range = 2*(int)Math.max(now() - timeSeenAt, 0);
		return (int)GameMath.gate(0, range, 12);
	}

	@Override
	public void fixTime(float decrement) {
		if (swarmAlertRange() > 0){
			timeSeenAt -= decrement;
		}
		super.fixTime(decrement);
	}

	//FIXME this is sort of a band-aid correction for allies needing more intelligent behaviour
	protected boolean intelligentAlly = false;
	
	//Pixel Dungeon Reforged Randomizer, does nothing unless a creature overrides it
	protected void extraAttackTargets( java.util.HashSet<Char> enemies ) {}

	//summoning, small helpers Summoning PD's monsters and minions call
	public int defenseSkillDesc(){
		return defenseSkill;
	}

	public boolean canSee(int pos){
		return fieldOfView != null && pos >= 0 && pos < fieldOfView.length && fieldOfView[pos];
	}

	public boolean canBeIgnored(Char ch){
		return false;
	}

	public boolean following(Char follow) {
		if (alignment == follow.alignment) {
			return Actor.findChar(this.target) == follow;
		}
		return false;
	}

	protected Char chooseClosest(java.util.HashSet<Char> enemies){
		PathFinder.buildDistanceMap(pos, Dungeon.findPassable(this, Dungeon.level.passable, fieldOfView, true));
		Char closest = null;
		for (Char curr : enemies){
			if (closest == null || (PathFinder.distance[curr.pos] < PathFinder.distance[closest.pos])){
				closest = curr;
			} else if (curr == Dungeon.hero && PathFinder.distance[curr.pos] == PathFinder.distance[closest.pos]){
				closest = curr;
			}
		}
		return closest;
	}

	protected Char chooseEnemy() {

		//Tower PD, allies go for whatever the hero's Target spell marked
		if (alignment == Alignment.ALLY && state != PASSIVE && state != SLEEPING && fieldOfView != null) {
			for (Char ch : Actor.chars()) {
				if (ch != this && ch.alignment != Alignment.ALLY && fieldOfView[ch.pos]
						&& ch.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PriorityTarget.class ) != null) {
					state = HUNTING;
					return ch;
				}
			}
		}

		Dread dread = buff( Dread.class );
		if (dread != null) {
			Char source = (Char)Actor.findById( dread.object );
			if (source != null) {
				return source;
			}
		}

		Terror terror = buff( Terror.class );
		if (terror != null) {
			Char source = (Char)Actor.findById( terror.object );
			if (source != null) {
				return source;
			}
		}
		
		//if we are an alert enemy, auto-hunt a target that is affected by aggression, even another enemy
		if ((alignment == Alignment.ENEMY || buff(Amok.class) != null ) && state != PASSIVE && state != SLEEPING) {
			if (enemy != null && enemy.buff(StoneOfAggression.Aggression.class) != null){
				state = HUNTING;
				return enemy;
			}
			for (Char ch : Actor.chars()) {
				if (ch != this && fieldOfView[ch.pos] &&
						ch.buff(StoneOfAggression.Aggression.class) != null) {
					state = HUNTING;
					return ch;
				}
			}
		}

		//find a new enemy if..
		boolean newEnemy = false;
		//we have no enemy, or the current one is dead/missing
		if ( enemy == null || !enemy.isAlive() || !Actor.chars().contains(enemy) || state == WANDERING) {
			newEnemy = true;
		//We are amoked and current enemy is the hero
		} else if (buff( Amok.class ) != null && enemy == Dungeon.hero) {
			newEnemy = true;
		//We are charmed and current enemy is what charmed us
		} else if (buff(Charm.class) != null && buff(Charm.class).object == enemy.id()) {
			newEnemy = true;
		}

		//additionally, if we are an ally, find a new enemy if...
		if (!newEnemy && alignment == Alignment.ALLY){
			//current enemy is also an ally
			if (enemy.alignment == Alignment.ALLY){
				newEnemy = true;
			//current enemy is invulnerable
			} else if (enemy.isInvulnerable(getClass())){
				newEnemy = true;
			}
		}
		if (!newEnemy && com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.barricadeInSight(this, enemy)) newEnemy = true; //xun, Aggressive Roadblock

		if ( newEnemy ) {

			HashSet<Char> enemies = new HashSet<>();

			//if we are amoked...
			if ( buff(Amok.class) != null) {
				//try to find an enemy mob to attack first.
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ENEMY && mob != this
							&& fieldOfView[mob.pos] && !Cthulhu.hidden( mob )) {
						enemies.add(mob);
					}
				
				if (enemies.isEmpty()) {
					//try to find ally mobs to attack second.
					for (Mob mob : Dungeon.level.mobs)
						if (mob.alignment == Alignment.ALLY && mob != this
								&& fieldOfView[mob.pos] && !Cthulhu.hidden( mob )) {
							enemies.add(mob);
						}
					
					if (enemies.isEmpty()) {
						//try to find the hero third
						if (fieldOfView[Dungeon.hero.pos] && !Cthulhu.hidden( Dungeon.hero )) {
							enemies.add(Dungeon.hero);
						}
					}
				}
				
			//if we are an ally...
			} else if ( alignment == Alignment.ALLY ) {
				//look for hostile mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ENEMY && fieldOfView[mob.pos]
							&& !Cthulhu.hidden( mob ) && !mob.isInvulnerable(getClass()))
						//do not target passive mobs
						//intelligent allies also don't target mobs which are wandering or asleep
						if (mob.state != mob.PASSIVE &&
								(!intelligentAlly || (mob.state != mob.SLEEPING && mob.state != mob.WANDERING))) {
							enemies.add(mob);
						}
				
			//if we are an enemy...
			} else if (alignment == Alignment.ENEMY) {
				//look for ally mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ALLY && fieldOfView[mob.pos] && !Cthulhu.hidden( mob ))
						enemies.add(mob);

				//and look for the hero
				if (fieldOfView[Dungeon.hero.pos] && !Cthulhu.hidden( Dungeon.hero )) {
					enemies.add(Dungeon.hero);
				}
				
			}

			//Pixel Dungeon Reforged Randomizer, some creatures go after more than the usual targets
			extraAttackTargets( enemies );

			//do not target anything that's charming us
			Charm charm = buff( Charm.class );
			if (charm != null){
				Char source = (Char)Actor.findById( charm.object );
				if (source != null && enemies.contains(source) && enemies.size() > 1){
					enemies.remove(source);
				}
			}

			//neutral characters in particular do not choose enemies.
			if (enemies.isEmpty()){
				return null;
			} else {
				//go after the closest potential enemy, preferring enemies that can be reached/attacked, and the hero if two are equidistant
				PathFinder.buildDistanceMap(pos, Dungeon.findPassable(this, Dungeon.level.passable, fieldOfView, true));
				Char closest = null;
				int closestDist = Integer.MAX_VALUE;

				for (Char curr : enemies){
					int currDist = Integer.MAX_VALUE;
					//we aren't trying to move into the target, just toward them
					for (int i : PathFinder.NEIGHBOURS8){
						if (PathFinder.distance[curr.pos+i] < currDist){
							currDist = PathFinder.distance[curr.pos+i];
						}
					}
					if (closest == null){
						closest = curr;
						closestDist = currDist;
					} else if (canAttack(closest) && !canAttack(curr)){
						continue;
					} else if ((canAttack(curr) && !canAttack(closest))
							|| (currDist < closestDist)){
						closest = curr;
					} else if ( curr == Dungeon.hero &&
							(currDist == closestDist) || (canAttack(curr) && canAttack(closest))){
						closest = curr;
					}
				}
				//if we were going to target the hero, but an afterimage exists, target that instead
				if (closest == Dungeon.hero){
					for (Char ch : enemies){
						if (ch instanceof Feint.AfterImage){
							closest = ch;
							break;
						}
					}
				}
				closest = com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.preferBarricade(this, closest, enemies); //xun

				return closest;
			}

		} else
			return enemy;
	}
	
	@Override
	public boolean add( Buff buff ) {
		if (super.add( buff )) {
			if (buff instanceof Amok || buff instanceof AllyBuff) {
				state = HUNTING;
			} else if (buff instanceof Terror || buff instanceof Dread) {
				state = FLEEING;
			} else if (buff instanceof Sleep) {
				state = SLEEPING;
				postpone(Sleep.SWS);
			}
			return true;
		}
		return false;
	}
	
	@Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			if (state == FLEEING && ((buff instanceof Terror && buff(Dread.class) == null)
					|| (buff instanceof Dread && buff(Terror.class) == null))) {
				if (enemySeen) {
					sprite.showStatus(CharSprite.WARNING, Messages.get(this, "rage"));
					state = HUNTING;
				} else {
					state = WANDERING;
				}
			}
			return true;
		}
		return false;
	}
	
	protected boolean canAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )){
			return true;
		}
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.phaseclawReach(this, enemy)) return true; //transformation, Phaseclaw
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			if (buff.canAttackWithExtraReach( enemy )){
				return true;
			}
		}
		return false;
	}

	private boolean cellIsPathable( int cell ){
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruel.molesPathable(this, cell)) return true; //toocruel, Moles
		if (!Dungeon.level.passable[cell]){
			if (flying || buff(Amok.class) != null){
				if (!Dungeon.level.avoid[cell]){
					return false;
				}
			} else {
				return false;
			}
		}
		if (Char.hasProp(this, Char.Property.LARGE) && !Dungeon.level.openSpace[cell]){
			return false;
		}
		if (Actor.findChar(cell) != null){
			return false;
		}

		return true;
	}

	protected boolean getCloser( int target ) {
		
		if (rooted || target == pos || !Dungeon.level.insideMap(target)) {
			return false;
		}

		int step = -1;

		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			if (cellIsPathable(target)) {
				step = target;
			}

		} else {

			boolean newPath = false;
			float longFactor = state == WANDERING ? 2f : 1.33f;
			//scrap the current path if it's empty, no longer connects to the current location
			//or if it's quite inefficient and checking again may result in a much better path
			//mobs are much more tolerant of inefficient paths if wandering
			if (path == null || path.isEmpty()
					|| !Dungeon.level.adjacent(pos, path.getFirst())
					|| path.size() > longFactor*Dungeon.level.distance(pos, target))
				newPath = true;
			else if (path.getLast() != target) {
				//if the new target is adjacent to the end of the path, adjust for that
				//rather than scrapping the whole path.
				if (Dungeon.level.adjacent(target, path.getLast())) {
					int last = path.removeLast();

					if (path.isEmpty()) {

						//shorten for a closer one
						if (Dungeon.level.adjacent(target, pos)) {
							path.add(target);
						//extend the path for a further target
						} else {
							path.add(last);
							path.add(target);
						}

					} else {
						//if the new target is simply 1 earlier in the path shorten the path
						if (path.getLast() == target) {

						//if the new target is closer/same, need to modify end of path
						} else if (Dungeon.level.adjacent(target, path.getLast())) {
							path.add(target);

						//if the new target is further away, need to extend the path
						} else {
							path.add(last);
							path.add(target);
						}
					}

				} else {
					newPath = true;
				}

			}

			//checks if the next cell along the current path can be stepped into
			if (!newPath) {
				int nextCell = path.removeFirst();
				if (!cellIsPathable(nextCell)) {

					newPath = true;
					//If the next cell on the path can't be moved into, see if there is another cell that could replace it
					if (!path.isEmpty()) {
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.adjacent(pos, nextCell + i) && Dungeon.level.adjacent(nextCell + i, path.getFirst())) {
								if (cellIsPathable(nextCell+i)){
									path.addFirst(nextCell+i);
									newPath = false;
									break;
								}
							}
						}
					}
				} else {
					path.addFirst(nextCell);
				}
			}

			//generate a new path
			if (newPath) {
				//If we aren't hunting, always take a full path
				PathFinder.Path full = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, true);
				if (state != HUNTING && state != INVESTIGATING){
					path = full;
				} else {
					//otherwise, check if other characters are forcing us to take a very slow route
					// and don't try to go around them yet in response, basically assume their blockage is temporary
					PathFinder.Path ignoreChars = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, false);
					if (ignoreChars != null && (full == null || full.size() > 2*ignoreChars.size())){
						//check if first cell of shorter path is valid. If it is, use new shorter path. Otherwise do nothing and wait.
						path = ignoreChars;
						if (!cellIsPathable(ignoreChars.getFirst())) {
							return false;
						}
					} else {
						path = full;
					}
				}
			}

			if (path != null) {
				step = path.removeFirst();
			} else {
				return false;
			}
		}
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}
	
	protected boolean getFurther( int target ) {
		if (rooted || target == pos) {
			return false;
		}
		
		int step = Dungeon.flee( this, target, Dungeon.level.passable, fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	CharSprite movementShadow;
	AlphaTweener shadowFade;

	@Override
	public void move(int step, boolean travelling) {
		int from = pos;
		super.move(step, travelling);
		if (usingStealthGamePlay
				&& travelling
				&& sprite != null
				&& !sprite.visible
				&& Dungeon.level.distance(pos, Dungeon.hero.pos) <= 6){
			if (!Dungeon.level.visited[pos] && !Dungeon.level.mapped[pos]){
				//also reveal this cell in the fog of war if it's within a 6 tile path
				PathFinder.buildDistanceMap(Dungeon.hero.pos, Dungeon.level.passable, 6);
				if (PathFinder.distance[pos] != Integer.MAX_VALUE) {
					Dungeon.level.visited[pos] = true;
					GameScene.updateFog(pos, 1);
				}
			}
			//if we don't have a shadow, or it was removed from the scene (e.g. from scene reset)
			if (movementShadow == null || movementShadow.parent == null){
				movementShadow = sprite();
				sprite.parent.add(movementShadow);
			}
			movementShadow.point(DungeonTilemap.raisedTileCenterToWorld(from));
			movementShadow.x -= movementShadow.width()/2f;
			movementShadow.y -= movementShadow.height()/2f;
			movementShadow.move(from, pos);
			movementShadow.alpha(sprite.alpha());
			if (shadowFade == null){
				shadowFade = new AlphaTweener( movementShadow, 0, 1 ) {
					@Override
					protected void updateValues(float progress) {
						if (sprite.visible){
							elapsed = progress = 1;
						}
						progress = (float)Math.pow(progress, 2); //alpha fades slowly then quickly
						super.updateValues(progress);
					}

					@Override
					protected void onComplete() {
						shadowFade = null;
					}
				};
				sprite.parent.add(shadowFade);
			} else {
				shadowFade.elapsed = 0;
			}
		}
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class) != null
				|| Dungeon.hero.buff(Swiftthistle.TimeBubble.class) != null)
			sprite.add( CharSprite.State.PARALYSED );
	}
	
	public float attackDelay() {
		float delay = 1f;
		if ( buff(Adrenaline.class) != null) delay /= 1.5f;
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.class ) != null) delay /= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.multiplier(this);
		delay *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.weakenedDelay(this); //xun, Bluring Body
		delay = com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero.attackDelay(this, delay); //pushpull, the water gun's stun
		return delay;
	}
	
	//Lovecraft PD, how much seeing this monster attack costs the hero in mental health
	public int horrorlvl = 0;

	protected boolean doAttack( Char enemy ) {

		//rearranged, the Medic's stim pack speeds up an ally's swing
		if (sprite != null) sprite.attackAcceleration( buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.StimPack.class) != null ? 1.5f : 1f );

		if (horrorlvl > 0 && enemy instanceof Hero && Random.Int( 3 ) == 0) {
			((Hero) enemy).reduceMentalHealth( horrorlvl );
		}
		
		if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
			sprite.attack( enemy.pos );
			return false;
			
		} else {
			attack( enemy );
			Invisibility.dispel(this);
			spend( attackDelay() );
			return true;
		}
	}
	
	@Override
	public void onAttackComplete() {
		boolean hit = attack( enemy );
		completePhysicalAttack( enemy, hit );
		Invisibility.dispel(this);
		spend( attackDelay() );
		super.onAttackComplete();
	}
	
	//SPS compat. Monsters from SPecial Surprise PD scale their stats with adj(type), a share of the depth.
	public int adj( int type ){
		if (type == 0) return Dungeon.depth;
		if (type == 1) return Dungeon.depth / 2;
		if (type == 2) return Dungeon.depth / 4;
		if (type == 3) return Dungeon.depth * 2;
		return 1;
	}
	//Balance 2026-12-21. A hit of about `times` Shattered's usual monster hit on this floor (2.3 at floor 1, 7 at floor 10,
	//23 at floor 20, 45 at floor 26), so a ported monster that spawns on many floors keeps the same share of danger on each.
	public static int curveDamage( float times ){
		float mean = times * 2.33f * (float)Math.pow( 1.12, Dungeon.scalingDepth() );
		return Math.max( 1, Random.NormalIntRange( Math.round( mean * 0.5f ), Math.round( mean * 1.5f ) ) );
	}
	//SPS compat. A second loot roll some SPS monsters override, unused unless a port calls it.
	public com.shatteredpixel.shatteredpixeldungeon.items.Item SupercreateLoot() { return null; }

	@Override
	public int defenseSkill( Char enemy ) {
		//Matt Edition, bulky cannot dodge
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bulky.class) != null) return 0;
		if (buff(GuidingLight.Illuminated.class) != null && Dungeon.hero.heroClass.is(HeroClass.CLERIC)){
			//if the attacker is the cleric, they must be using a weapon they have the str for
			if (enemy instanceof Hero){
				Hero h = (Hero) enemy;
				if (!(h.belongings.attackingWeapon() instanceof Weapon)
						|| ((Weapon) h.belongings.attackingWeapon()).STRReq() <= h.STR()){
					return 0;
				}
			} else {
				return 0;
			}
		}

		if ( !surprisedBy(enemy)
				&& paralysed == 0
				&& !(alignment == Alignment.ALLY && enemy == Dungeon.hero)) {
			int defense = this.defenseSkill;
			if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ketchup.class ) != null) defense *= 0.8f;
			return defense;
		} else {
			return 0;
		}
	}
	
	@Override
	public int defenseProc( Char enemy, int damage ) {
		
		if (enemy instanceof Hero
				&& ((Hero) enemy).belongings.attackingWeapon() instanceof MissileWeapon){
			Statistics.thrownAttacks++;
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.pulseEnergy(enemy); //xun, Pulse Energy
			Badges.validateHuntressUnlock();
		}
		
		if (surprisedBy(enemy)) {
			Statistics.sneakAttacks++;
			Badges.validateRogueUnlock();
			//TODO this is somewhat messy, it would be nicer to not have to manually handle delays here
			// playing the strong hit sound might work best as another property of weapon?
			if (Dungeon.hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow
				|| Dungeon.hero.belongings.attackingWeapon() instanceof Dart){
				Sample.INSTANCE.playDelayed(Assets.Sounds.HIT_STRONG, 0.125f);
			} else {
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			}
			if (enemy.buff(Preparation.class) != null) {
				Wound.hit(this);
			} else {
				Surprise.hit(this);
			}
			if (enemy instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.chaserSurprise((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) enemy, this); //rearranged
		}

		//if attacked by something else than current target, and that thing is closer, switch targets
		//or if attacked by target, simply update target position
		if (state != FLEEING && !com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.pacified(this)) { //xun, peaceful
			if (state != HUNTING) {
				aggro(enemy);
				target = enemy.pos;
			} else {
				recentlyAttackedBy.add(enemy);
			}
		}

		if (buff(SoulMark.class) != null) {
			int restoration = Math.min(damage, HP+shielding());
			
			//physical damage that doesn't come from the hero is less effective
			if (enemy != Dungeon.hero){
				restoration = Math.round(restoration * 0.4f*Dungeon.hero.pointsInTalent(Talent.SOUL_SIPHON)/3f);
			}
			if (restoration > 0) {
				Buff.affect(Dungeon.hero, Hunger.class).affectHunger(restoration*Dungeon.hero.pointsInTalent(Talent.SOUL_EATER)/3f);

				if (Dungeon.hero.HP < Dungeon.hero.HT) {
					int heal = (int)Math.ceil(restoration * 0.4f);
					Dungeon.hero.HP = Math.min(Dungeon.hero.HT, Dungeon.hero.HP + heal);
					Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
		}

		//rearranged, the book of transfusion's vampiric mark
		if (buff(com.shatteredpixel.shatteredpixeldungeon.items.spellbook.BookOfTransfusion.VampiricMark.class) != null) {
			com.shatteredpixel.shatteredpixeldungeon.items.spellbook.BookOfTransfusion.VampiricMark.proc(enemy, Math.min(damage, HP+shielding()));
		}
		return super.defenseProc(enemy, damage);
	}

	//Transformation PD hooks
	protected boolean soulMarkBlocksRangedAttack( Char enemy ) {
		return false;
	}

	protected int phaseClawReachBonus() {
		return 0;
	}

	/** Removes a mob without applying normal death rewards or kill-side effects. */
	public void destroyWithoutRewards() {
		super.destroy();
		if (Dungeon.level != null) {
			Dungeon.level.mobs.remove(this);
		}
		if (sprite != null) {
			sprite.killAndErase();
		}
	}

	@Override
	public float speed() {
		float speed = super.speed();
		if (Dungeon.hero != null && alignment == Char.Alignment.ALLY && Dungeon.hero.hasTalent(Talent.EFFICIENT_ORDER)){
			speed *= 1.15f+0.15f*Dungeon.hero.pointsInTalent(Talent.EFFICIENT_ORDER); //Transformation PD, the DM400
		}
		speed *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.mobSpeed(this);
		if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.FORGET_PATH)) speed *= 1.25f; //deranged
		return speed * AscensionChallenge.enemySpeedModifier(this);
	}

	public final boolean surprisedBy( Char enemy ){
		return surprisedBy( enemy, true);
	}

	public boolean surprisedBy( Char enemy, boolean attacking ){
		return enemy == Dungeon.hero
				&& (enemy.invisible > 0 || !enemySeen || (fieldOfView != null && fieldOfView.length == Dungeon.level.length() && !fieldOfView[enemy.pos]))
				&& (!attacking || enemy.canSurpriseAttack());
	}

	//whether the hero should interact with the mob (true) or attack it (false)
	public boolean heroShouldInteract(){
		return alignment != Alignment.ENEMY && buff(Amok.class) == null;
	}

	public void aggro( Char ch ) {
		enemy = ch;
		if (state != PASSIVE){
			state = HUNTING;
		}
	}

	public void clearEnemy(){
		enemy = null;
		enemySeen = false;
		if (state == HUNTING) state = WANDERING;
	}
	
	public boolean isTargeting( Char ch){
		return enemy == ch;
	}

	@Override
	public void damage( int dmg, Object src ) {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.onMobDamaged(this, dmg); //scorched, Eater of Conflict
		dmg = com.shatteredpixel.shatteredpixeldungeon.EchPD.mobDamage(this, dmg, src); //ech, Ech Rules surprise attacks

		if (!isInvulnerable(src.getClass())) {
			if (state == SLEEPING && !com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.pacified(this)) { //xun, peaceful
				dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.wokenByDamage(this, dmg, src); //xun
				state = WANDERING;
			}
			if (!(src instanceof Corruption) && state != FLEEING) {
				if (state != HUNTING) {
					if (!com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.pacified(this)) alerted = true; //xun, peaceful
					//assume the hero is hitting us in these common cases
					if (src instanceof Wand || src instanceof ClericSpell || src instanceof ArmorAbility) {
						aggro(Dungeon.hero);
						target = Dungeon.hero.pos;
					}
				} else {
					if (src instanceof Wand || src instanceof ClericSpell || src instanceof ArmorAbility) {
						recentlyAttackedBy.add(Dungeon.hero);
					}
				}
			}
		}
		
		super.damage( dmg, src );
	}
	
	
	@Override
	public void destroy() {
		
		super.destroy();
		
		Dungeon.level.mobs.remove( this );

		if (Dungeon.hero.buff(MindVision.class) != null){
			Dungeon.observe();
			GameScene.updateFog(pos, 2);
		}

		if (Dungeon.hero.isAlive()) {
			
			if (alignment == Alignment.ENEMY) {
				Statistics.enemiesSlain++;
				Badges.validateMonstersSlain();
				Statistics.qualifiedForNoKilling = false;
				Bestiary.setSeen(getClass());
				Bestiary.countEncounter(getClass());

				AscensionChallenge.processEnemyKill(this);
				
				int exp = Dungeon.hero.lvl <= maxLvl + com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.fastBreak() + com.shatteredpixel.shatteredpixeldungeon.items.trinkets.StoneofIntelligence.LootandExpinc() ? com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.bonusExp(EXP) : 0; //xun, stone of intelligence

				//during ascent, under-levelled enemies grant 10 xp each until level 30
				// after this enemy kills which reduce the amulet curse still grant 10 effective xp
				// for the purposes of on-exp effects, see AscensionChallenge.processEnemyKill
				if (Dungeon.hero.buff(AscensionChallenge.class) != null &&
						exp == 0 && maxLvl > 0 && EXP > 0 && Dungeon.hero.lvl < Hero.MAX_LEVEL){
					exp = Math.round(10 * spawningWeight());
				}
				exp = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.killExp(this, exp); //rebluearchive
				exp = com.shatteredpixel.shatteredpixeldungeon.ButteredArena.killExp(this, exp); //buttered
				exp = com.shatteredpixel.shatteredpixeldungeon.TormentPD.killExp(exp, EXP, maxLvl); //torment, experience belt
				exp = com.shatteredpixel.shatteredpixeldungeon.actors.hero.SerenityCleric.killExp(exp); //serenity, Divine Touch

				if (exp > 0) {
					Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
				}
				exp = com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.expMulti(this, exp); //bluearchive
				Dungeon.hero.earnExp(exp, getClass());
				com.shatteredpixel.shatteredpixeldungeon.MusicImplant.onMobKilled(this); //musicimplant, horror relief
				com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.shareExp(exp);
				com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.kill(Dungeon.hero, this);
				if (Dungeon.hero.perks.contains(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Perks.Perk.ADDITIONAL_MONEY)){
					//Experienced PD's Bounty Hunter perk, 20% of a normal gold drop on top of the loot
					com.shatteredpixel.shatteredpixeldungeon.items.Gold bounty = (com.shatteredpixel.shatteredpixeldungeon.items.Gold) new com.shatteredpixel.shatteredpixeldungeon.items.Gold().random();
					bounty.quantity(Math.max(1, Math.round(bounty.quantity() * 0.2f)));
					Dungeon.level.drop(bounty, pos).sprite.drop();
				}
				//in the vault level we manually progress ring IDing. 5 enemies defeated to an ID
				if (exp == 0 && Dungeon.level instanceof VaultLevel){
					Item ring = Dungeon.hero.belongings.ring();
					if (ring != null){
						ring.onHeroGainExp(0.2f, Dungeon.hero);
					}
					Item misc = Dungeon.hero.belongings.misc();
					if (misc instanceof Ring){
						misc.onHeroGainExp(0.2f, Dungeon.hero);
					}
				}

				if (Dungeon.hero.subClass.is(HeroSubClass.MONK)){
					Buff.affect(Dungeon.hero, MonkEnergy.class).gainEnergy(this);
				}
				if (Dungeon.hero.subClass == HeroSubClass.SOULHANDLER){ //xun
					Buff.affect(Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulHandle.class).gainEnergy(this);
				}
			}
		}
	}
	
	@Override
	public void die( Object cause ) {

		if (com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon.resolveSoulBoundDeath(this, cause) == com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon.SoulBoundDeathResult.INTERCEPTED_DEATH) return; //transformation, the Necronomicon

		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.RemixedSkills.onMobDie(this, cause)) return; //reremixed, Plunder raises the dead
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.onMobDie(this); //scorched, Carnage and End of Conflict

		com.shatteredpixel.shatteredpixeldungeon.SmashedSouls.onMobDie(this); //smashed, the soul stone drop
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.HackerHero.onMobDied(this, cause); //ringed, Device Discovery and Holo Rations
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AliceThresholdBuff.onMobDied(this); //ringed, the Threshold Line challenge

		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedChar.onMobDeath(this, cause); //rearranged
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ElementalTalents.onMobDeath(this, cause); //elemental, Possessive Poison
		com.shatteredpixel.shatteredpixeldungeon.EchPD.onMobDie(this); //ech, Possessed Monsters

		//lustrous, a kill with a necromantic weapon leaves a wraith behind
		boolean lustrousWraith = !(this instanceof Wraith)
				&& buff(com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Necromantic.Proc.class) != null;
		if (alignment == Alignment.ENEMY) Badges.validateGunKill(cause);

		//Dragonic PD, a Devorandum eats a little of what it kills
		if (cause == Dungeon.hero && Dungeon.hero.subClass == com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.DEVORANDUM
				&& alignment == Alignment.ENEMY && Random.Int(100) < 40 && Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class) != null){
			Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class).satisfy(Math.min(HT / 10, HT / 2) * 0.5f);
			Dungeon.hero.sprite.emitter().burst( com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.HEALING), 1 );
		}
		//Dragonic PD, the Ring of Life gives back some health when the hero kills something
		if (cause == Dungeon.hero && alignment == Alignment.ENEMY && Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfLife.Life.class) != null
				&& Random.Int(10) < 7){
			Dungeon.hero.HP = com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfLife.lifeStealVal(HT);
			Dungeon.hero.sprite.emitter().burst( com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.HEALING), 1 );
		}

		//Transformation PD talent catalog, undead and demons may refuse to die
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.preventsDeath(this, cause)) return;
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onMobDie(this, cause);
		com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SacrificialDagger.onMobDie(this, cause); //regrown

		//Transformation PD, the Friar's rewards and kill talents
		if (cause == Dungeon.hero && alignment == Alignment.ENEMY){
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.onFriarKill(Dungeon.hero, this);
		}

		if (cause == Chasm.class){
			//50% chance to round up, 50% to round down
			if (EXP % 2 == 1) EXP += Random.Int(2);
			EXP /= 2;
		}

		//summoning, the Conjurer gains mana when her minions or spells kill, the Soul Reaver gains more
		if (Dungeon.hero != null && Dungeon.hero.maxMana > 0 && alignment == Alignment.ENEMY
				&& (cause instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.minions.Minion
					|| cause instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GoatClone
					|| cause instanceof com.shatteredpixel.shatteredpixeldungeon.items.magic.ConjurerSpell)){
			int gain = (int) Math.floor(EXP * (Dungeon.hero.subClass == com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.SOUL_REAVER ? 2.25f : 1.5f));
			if (cause instanceof com.shatteredpixel.shatteredpixeldungeon.items.magic.ConjurerSpell) gain /= 2;
			Dungeon.hero.mana = Math.min(Dungeon.hero.mana + gain, Dungeon.hero.maxMana);
		}

		if (alignment == Alignment.ENEMY){
			if (buff(Trap.HazardAssistTracker.class) != null){
				Statistics.hazardAssistedKills++;
				Badges.validateHazardAssists();
			}

			if (!com.shatteredpixel.shatteredpixeldungeon.LoreGoo.noItems()) rollToDropLoot(); //lore

			if (cause == Dungeon.hero || cause instanceof Weapon || cause instanceof Weapon.Enchantment){
				if (Dungeon.hero.hasTalent(Talent.LETHAL_MOMENTUM)
						&& Random.Float() < 0.34f + 0.33f* Dungeon.hero.pointsInTalent(Talent.LETHAL_MOMENTUM)){
					Buff.affect(Dungeon.hero, Talent.LethalMomentumTracker.class, 0f);
				}
				if (!Dungeon.hero.heroClass.is(HeroClass.DUELIST)
						&& Dungeon.hero.hasTalent(Talent.LETHAL_HASTE)
						&& Dungeon.hero.buff(Talent.LethalHasteCooldown.class) == null){
					Buff.affect(Dungeon.hero, Talent.LethalHasteCooldown.class, 100f);
					Buff.affect(Dungeon.hero, GreaterHaste.class).set(2 + 2*Dungeon.hero.pointsInTalent(Talent.LETHAL_HASTE));
				}
			}

			//Pixel Dungeon Reforged, the Adaptive challenge swaps all of the hero's gear every time an enemy dies
			if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.ADAPTIVE) && Dungeon.hero.isAlive()) {
				Dungeon.hero.belongings.TriggerAdaptive();
			}

		}

		if (Dungeon.hero.isAlive() && !Dungeon.level.heroFOV[pos]) {
			GLog.i( Messages.get(this, "died") );
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.onMobDie(this, cause); //rebluearchive

		boolean soulMarked = buff(SoulMark.class) != null;

		com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.onMobDie(this, cause); //bluearchive
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.beforeMobDies(this); //xun, Corpse Decay and Soul Caging
		com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.ChallengedCurse.deathProcs(this, cause); //toocruelold, No Rest's Destabilizing and Zealot
		super.die( cause );

		if (!(this instanceof Wraith)
				&& soulMarked
				&& Random.Float() < (0.4f*Dungeon.hero.pointsInTalent(Talent.NECROMANCERS_MINIONS)/3f)){
			Wraith w = Wraith.spawnAt(pos, Wraith.class);
			if (w != null) {
				Buff.affect(w, Corruption.class);
				if (Dungeon.level.heroFOV[pos]) {
					CellEmitter.get(pos).burst(ShadowParticle.CURSE, 6);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				}
			}
		}
		//lustrous, the necromantic curse
		if (lustrousWraith) {
			Wraith w = Wraith.spawnAt(pos);
			if (w != null) Sample.INSTANCE.play(Assets.Sounds.CURSED);
		}
		com.shatteredpixel.shatteredpixeldungeon.RearrangedChallenges.onMobDied(this); //rearranged, Cursed Dungeon
		com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.onMobDied(this); //xun, cursed coin and the barricade curse
		com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.mobDied(this); //toocruelold, Mirror of Rage
	}

	//from Transformation PD, the mod's own subclasses call this with their own base chance
	protected float adjustedLootChance( float baseChance ){
		float lootChance = baseChance;

		float dropBonus = RingOfWealth.dropChanceMultiplier( Dungeon.hero );

		dropBonus += ShardOfOblivion.lootChanceMultiplier()-1f;

		return lootChance * dropBonus;
	}

	public float lootChance(){
		float lootChance = this.lootChance;

		float dropBonus = RingOfWealth.dropChanceMultiplier( Dungeon.hero );

		Talent.BountyHunterTracker bhTracker = Dungeon.hero.buff(Talent.BountyHunterTracker.class);
		if (bhTracker != null){
			Preparation prep = Dungeon.hero.buff(Preparation.class);
			if (prep != null){
				// 2/4/8/16% per prep level, multiplied by talent points
				float bhBonus = 0.02f * (float)Math.pow(2, prep.attackLevel()-1);
				bhBonus *= Dungeon.hero.pointsInTalent(Talent.BOUNTY_HUNTER);
				dropBonus += bhBonus;
			}
		}

		dropBonus += ShardOfOblivion.lootChanceMultiplier()-1f;
		dropBonus += com.shatteredpixel.shatteredpixeldungeon.items.spells.RNGManipulator.LuckBoost.luckBoost() / 10000f; //Community PD, luck manipulator

		dropBonus += com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.lootMulti()-1f; //rebluearchive, Yuzu's shop
		dropBonus = com.shatteredpixel.shatteredpixeldungeon.Playstyles.lootChance(dropBonus); //radar, luck

		//rearranged, the pink gem trinket
		return com.shatteredpixel.shatteredpixeldungeon.DeisticPD.lootChance(com.shatteredpixel.shatteredpixeldungeon.EspdModes.lootChance(lootChance * dropBonus * com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PinkGem.dropChanceMultiplier())); //espd more loot, deistic red wraith
	}
	
	public void rollToDropLoot(){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.liquidCollecting(this); //xun
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.questLoot(this); //bluearchive
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.onMobLoot(this); //scorched, Butchery
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.SerenityCleric.onMobLoot(this); //serenity, the Cleric's blessings
		com.shatteredpixel.shatteredpixeldungeon.EchPD.extraLoot(this); //ech, Ech Rules
		//Cursed PD's lucky badge, extra loot from every kill while its buff lasts
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LuckyBadgeBuff luckyBuff = Dungeon.hero == null ? null : Dungeon.hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LuckyBadgeBuff.class );
		if (luckyBuff != null) {
			for (int i = 0; i < luckyBuff.lootPerMob(); i++) {
				Item lucky = com.shatteredpixel.shatteredpixeldungeon.items.powers.LuckyBadge.tryForBonusDrop( Dungeon.hero );
				if (lucky != null) Dungeon.level.drop( lucky, Dungeon.hero.pos ).sprite.drop();
			}
		}
		//Experienced PD, the Fate Lock's grinding mode drops extra loot, and arena monsters drop gold
		if (Dungeon.hero != null && Dungeon.hero.grinding) {
			if (Random.Float() < 0.33f) {
				Dungeon.level.drop(Generator.random(), pos).sprite.drop();
				if (Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless.class) != null) {
					Dungeon.level.drop(Generator.random(), pos).sprite.drop();
				}
			}
			if (Dungeon.hero.heroClass.is(HeroClass.MAGE) && Random.Float() < 0.33f) {
				Dungeon.level.drop(Generator.random(Generator.Category.SCROLL), pos).sprite.drop();
			}
			if (Dungeon.hero.heroClass.is(HeroClass.ROGUE) && Random.Float() < 0.10f) {
				Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb(), pos).sprite.drop();
			}
			if (Dungeon.hero.heroClass.is(HeroClass.HUNTRESS) && Random.Float() < 0.08f) {
				int quantity = Random.IntRange(1, 3);
				Dungeon.hero.sprite.showStatus( 0x44CCFF, "%+d", quantity );
				Dungeon.energy += quantity;
			}
		}
		if (buff(com.shatteredpixel.shatteredpixeldungeon.levels.ArenaLevel.ArenaBuff.class) != null) {
			Item gold = new com.shatteredpixel.shatteredpixeldungeon.items.Gold().random();
			gold.quantity(Math.round(gold.quantity()*0.65f));
			gold.doPickUp(Dungeon.hero);
		}

		if (Dungeon.hero.lvl > maxLvl + 2 + com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.fastBreak()
				+ com.shatteredpixel.shatteredpixeldungeon.items.spells.RNGManipulator.LuckBoost.luckBoost() / 2000
				+ com.shatteredpixel.shatteredpixeldungeon.items.trinkets.StoneofIntelligence.LootandExpinc()) return; //Community PD, luck manipulator, xun stone of intelligence

		MasterThievesArmband.StolenTracker stolen = buff(MasterThievesArmband.StolenTracker.class);
		if (stolen == null || !stolen.itemWasStolen()) {
			if (Random.Float() < lootChance()) {
				for (Item loot : createLootDrops()) {
					if (loot != null && !com.shatteredpixel.shatteredpixeldungeon.SinEffects.shouldDesireDestroy(loot)) {
						Dungeon.level.drop(loot, com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero.lootCell(this)).sprite.drop(); //pushpull, Moisture Bomb
					}
				}
			}
		}
		
		//ring of wealth logic
		if (Ring.getBuffedBonus(Dungeon.hero, RingOfWealth.Wealth.class) > 0) {
			int rolls = 1;
			if (properties.contains(Property.BOSS)) rolls = 15;
			else if (properties.contains(Property.MINIBOSS)) rolls = 5;
			ArrayList<Item> bonus = RingOfWealth.tryForBonusDrop(Dungeon.hero, rolls);
			if (bonus != null && !bonus.isEmpty()) {
				for (Item b : bonus) Dungeon.level.drop(b, pos).sprite.drop();
				RingOfWealth.showFlareForBonusDrop(sprite);
			}
		}
		
		//lucky enchant logic
		if (buff(Lucky.LuckProc.class) != null){
			Dungeon.level.drop(buff(Lucky.LuckProc.class).genLoot(), pos).sprite.drop();
			Lucky.showFlare(sprite);
		}

		//rearranged, the pink gem trinket
		com.shatteredpixel.shatteredpixeldungeon.items.trinkets.PinkGem.drop(this);

		//Fellow PD, some of its monsters drop a food item as well as their usual loot
		if (food != null && !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()
				&& Random.Float() < foodChance()) {
			Item fellowFood = createFood();
			if (fellowFood != null) Dungeon.level.drop(fellowFood, pos).sprite.drop();
		}

		//soul eater talent
		if (buff(SoulMark.class) != null &&
				Random.Int(10) < Dungeon.hero.pointsInTalent(Talent.SOUL_EATER)){
			Talent.onFoodEaten(Dungeon.hero, 0, null);
		}

	}
	
	//Fellow PD's food drops. Its Chief gets the full chance, every other hero a twentieth of it.
	protected Object food = null;
	protected float foodChance = 0;

	public float foodChance(){
		return foodChance * com.shatteredpixel.shatteredpixeldungeon.FellowPD.foodChanceFactor();
	}

	public Item createFood(){
		if (food instanceof Generator.Category) {
			return Generator.random( (Generator.Category)food );
		} else if (food instanceof Item) {
			return (Item)food;
		} else {
			return null;
		}
	}

	protected Object loot = null;
	//Sandbox PD, the gold digger trap takes a monster's gold
	public Object sandboxPDLoot() { return loot; }
	public void sandboxPDClearLoot() { loot = null; }
	//from Transformation PD, a mob that drops more than one item overrides this
	protected ArrayList<Item> createLootDrops() {
		ArrayList<Item> drops = new ArrayList<>(1);
		Item item = createLoot();
		if (item != null) drops.add(item);
		return drops;
	}

	public boolean isVisibleEnemyForHero() {
		return true;
	}

	public float lootChance = 0;
	
	@SuppressWarnings("unchecked")
	public Item createLoot() {
		Item item;
		if (loot instanceof Generator.Category) {

			item = Generator.randomUsingDefaults( (Generator.Category)loot );

		} else if (loot instanceof Class<?>) {

			if (ExoticPotion.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticPotion.regToExo.get(loot));
				}
			} else if (ExoticScroll.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticScroll.regToExo.get(loot));
				}
			}

			loot = com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.foodVariant((Class<?>)loot); //expanded, wooden spoon foods
			item = Generator.random( (Class<? extends Item>)loot );

		} else {

			item = (Item)loot;

		}
		return com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.replaceDrop(item); //xun, magical gem and solidified metal
	}

	//how many mobs this one should count as when determining spawning totals
	public float spawningWeight(){
		return 1;
	}
	
	public boolean reset() {
		return false;
	}
	
	public void beckon( int cell ) {
		
		notice();
		
		if (state != HUNTING && state != FLEEING) {
			state = WANDERING;
		}
		target = cell;
	}
	
	//Pixel Dungeon Reforged, in the Monster Unknown challenge the hero cannot tell what a hostile monster is
	//while it is out on the floor. Entries in the journal still show the real thing.
	public boolean monsterUnknown() {
		return Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.MONSTER_UNKNOWN)
				&& Dungeon.level != null && Dungeon.level.mobs.contains(this)
				&& alignment == Alignment.ENEMY
				&& !properties().contains(Char.Property.BOSS) && !properties().contains(Char.Property.MINIBOSS);
	}

	@Override
	public String name() {
		if (monsterUnknown()) {
			return Messages.get(Mob.class, "name_unknown");
		}
		return super.name();
	}

	public String description() {
		if (monsterUnknown()) {
			return Messages.get(Mob.class, "desc_unknown");
		}
		return Messages.get(this, "desc");
	}

	public String info(){
		String desc = description();
		desc += com.shatteredpixel.shatteredpixeldungeon.MusicImplant.biologist(this); //musicimplant

		for (Buff b : buffs(ChampionEnemy.class)){
			desc += "\n\n_" + Messages.titleCase(b.name()) + "_\n" + b.desc();
		}
		desc += com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.mobDesc(this); //rebluearchive

		return desc;
	}
	
	public void notice() {
		sprite.showAlert();
	}
	
	public void yell( String str ) {
		GLog.newLine();
		GLog.n( "%s: \"%s\" ", Messages.titleCase(name()), str );
	}

	//from Shittened PD
	public void talk( String str ) {
		GLog.newLine();
		GLog.i( "%s: \"%s\" ", Messages.titleCase(name()), str );
	}

	//some mobs have an associated landmark entry, which is added when the hero sees them
	//mobs may also remove this landmark in some cases, such as when a quest is complete or they die
	public Notes.Landmark landmark(){
		return null;
	}

	public interface AiState {
		boolean act( boolean enemyInFOV, boolean justAlerted );
	}

	protected class Sleeping implements AiState {

		public static final String TAG	= "SLEEPING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			//debuffs cause mobs to wake as well
			for (Buff b : buffs()){
				if (b.type == Buff.buffType.NEGATIVE){
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}
			}

			//can be awoken by the least stealthy hostile present, not necessarily just our target
			if (enemyInFOV || (enemy != null && Cthulhu.hidden( enemy ))) {

				float highestChance = Float.POSITIVE_INFINITY;
				Char closestHostile = null;

				for (Char ch : Actor.chars()){
					if (fieldOfView[ch.pos] && !Cthulhu.hidden( ch ) && ch.alignment != alignment && ch.alignment != Alignment.NEUTRAL){
						float bestChance = detectionChance(ch);
						//bluearchive, Izuna's quiet move works like silent steps
						if (ch instanceof Hero && Dungeon.hero.hasTalent(Talent.BA_QUIET_MOVE) && distance(ch) >= 4 - Dungeon.hero.pointsInTalent(Talent.BA_QUIET_MOVE)) bestChance = Float.POSITIVE_INFINITY;
						//silent steps rogue talent, which also applies to rogue's shadow clone
						if ((ch instanceof Hero || ch instanceof ShadowClone.ShadowAlly)
								&& Dungeon.hero.hasTalent(Talent.SILENT_STEPS)){
							if (distance(ch) >= 4 - Dungeon.hero.pointsInTalent(Talent.SILENT_STEPS)) {
								bestChance = Float.POSITIVE_INFINITY;
							}
						}
						if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.silentSteps(Mob.this, ch)) bestChance = Float.POSITIVE_INFINITY; //rebluearchive
						//flying characters are naturally stealthy
						if (ch.flying && distance(ch) >= 2){
							bestChance = Float.POSITIVE_INFINITY;
						}
						if (bestChance < highestChance){
							highestChance = bestChance;
							closestHostile = ch;
						}
					}
				}

				if (closestHostile != null && Random.Float() < detectionChance(closestHostile)) {
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}

			}

			enemySeen = false;
			spend( TICK );

			return true;
		}

		//chance is 1 in (distance + stealth)
		protected float detectionChance( Char enemy ){
			return 1 / (distance( enemy ) + enemy.stealth());
		}

		protected void awaken( boolean enemyInFOV ){
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onMobAwaken(Mob.this);
			if (enemyInFOV) {
				enemySeen = true;
				notice();
				state = HUNTING;
				target = enemy.pos;
			} else {
				notice();
				state = WANDERING;
				target = Dungeon.level.randomDestination( Mob.this );
			}

			spend(TIME_TO_WAKE_UP * com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.wakeUpFactor()); //xun, Sleeping In
		}
	}

	protected class Wandering implements AiState {

		public static final String TAG	= "WANDERING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && (justAlerted || Random.Float() < detectionChance(enemy))) {

				return noticeEnemy();

			} else {

				return continueWandering();

			}
		}

		//chance is 1 in (distance/2 + stealth)
		protected float detectionChance( Char enemy ){
			return 1 / (distance( enemy ) / 2f + enemy.stealth());
		}

		protected boolean noticeEnemy(){
			enemySeen = true;
			
			notice();
			alerted = true;
			state = HUNTING;
			target = enemy.pos;
			
			return true;
		}
		
		protected boolean continueWandering(){
			enemySeen = false;
			
			int oldPos = pos;
			if (target != -1 && getCloser( target )) {
				spend( 1 / speed() );
				return moveSprite( oldPos, pos );
			} else {
				target = randomDestination();
				spend( TICK );
			}
			
			return true;
		}

		protected int randomDestination(){
			return Dungeon.level.randomDestination( Mob.this );
		}
		
	}

	//we keep a list of characters we were recently hit by, so we can switch targets if needed
	protected ArrayList<Char> recentlyAttackedBy = new ArrayList<>();

	protected class Hunting implements AiState {

		public static final String TAG	= "HUNTING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )
					&& (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence.class) == null || Dungeon.level.adjacent(pos, enemy.pos))) { //deistic, silenced monsters only fight up close

				recentlyAttackedBy.clear();
				target = enemy.pos;
				return doAttack( enemy );

			} else {

				//if we cannot attack our target, but were hit by something else that
				// is visible and attackable or closer, swap targets
				if (handleRecentAttackers()){
					return act( true, justAlerted );
				}

				if (enemyInFOV) {
					target = enemy.pos;
				} else if (enemy == null) {
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
					spend( TICK );
					return true;
				}
				
				int oldPos = pos;
				if (target != -1 && getCloser( target )) {
					
					spend( 1 / speed() );
					return moveSprite( oldPos,  pos );

				} else {

					return handleUnreachableTarget(enemyInFOV, justAlerted);
				}
			}
		}

		protected boolean handleRecentAttackers(){
			boolean swapped = false;
			if (!recentlyAttackedBy.isEmpty()){
				for (Char ch : recentlyAttackedBy){
					if (ch != null && ch.isActive() && Actor.chars().contains(ch) && alignment != ch.alignment && fieldOfView[ch.pos] && !Cthulhu.hidden( ch ) && !isCharmedBy(ch)) {
						if (canAttack(ch) || enemy == null || Dungeon.level.distance(pos, ch.pos) < Dungeon.level.distance(pos, enemy.pos)) {
							enemy = ch;
							target = ch.pos;
							swapped = true;
						}
					}
				}
				recentlyAttackedBy.clear();
			}
			return swapped;
		}

		//prevents rare infinite loop cases
		protected boolean recursing = false;

		//Try to switch targets to another enemy that is closer or reachable
		//unless we have already done that and still can't move toward them, then move on.
		protected boolean handleUnreachableTarget(boolean enemyInFOV, boolean justAlerted){
			if (!recursing) {
				Char oldEnemy = enemy;
				enemy = null;
				enemy = chooseEnemy();
				if (enemy != null && enemy != oldEnemy) {
					recursing = true;
					boolean result = act(enemyInFOV, justAlerted);
					recursing = false;
					return result;
				}
			}

			spend( TICK );
			if (!enemyInFOV) {
				sprite.showLost();
				state = WANDERING;
				target = ((Mob.Wandering)WANDERING).randomDestination();
				//ech, Dominance (Trickery), losing sight of the Adventurer makes it flee or fall asleep
				switch (com.shatteredpixel.shatteredpixeldungeon.actors.hero.EchAdventurer.trickery(Mob.this)){ case 2: state = SLEEPING; target = -1; enemy = null; break; case 1: state = FLEEING; target = Dungeon.level.randomDestination(Mob.this); enemy = Dungeon.hero; break; }
			}
			return true;
		}
	}

	//essentially a more aggressive version of wandering, where target pos is updated like hunting.
	//not currently used directly by mobs outside of the vault, which also add more behaviour here
	protected class Investigating extends Wandering {

		public static final String TAG	= "INVESTIGATING";

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV){
				target = enemy.pos;
			} else {
				//we lose our target BEFORE reaching their last known position
				if (Dungeon.level.distance(pos, target) <= 1){
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
					spend( TICK );
					return true;
				}
			}
			return super.act(enemyInFOV, justAlerted);
		}

		//same detection chance as wandering

	}

	protected class Fleeing implements AiState {

		public static final String TAG	= "FLEEING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			//triggers escape logic when 0-dist rolls a 6 or greater.
			if (enemy == null || !enemyInFOV && 1 + Random.Int(Dungeon.level.distance(pos, target)) >= 6){
				escaped();
				if (state != FLEEING){
					spend( TICK );
					return true;
				}
			
			//if enemy isn't in FOV, keep running from their previous position.
			} else if (enemyInFOV) {
				target = enemy.pos;
			}

			int oldPos = pos;
			if (target != -1 && getFurther( target )) {

				spend( 1 / speed() );
				return moveSprite( oldPos, pos );

			} else {

				spend( TICK );
				nowhereToRun();

				return true;
			}
		}

		protected void escaped(){
			//does nothing by default, some enemies have special logic for this
		}

		//enemies will turn and fight if they have nowhere to run and aren't affect by terror
		protected void nowhereToRun() {
			if (buff( Terror.class ) == null && buff( Dread.class ) == null) {
				if (enemySeen) {
					sprite.showStatus(CharSprite.WARNING, Messages.get(Mob.class, "rage"));
					state = HUNTING;
				} else {
					state = WANDERING;
				}
			}
		}
	}

	protected class Passive implements AiState {

		public static final String TAG	= "PASSIVE";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			spend( TICK );
			return true;
		}
	}


	// *** Alternative investigating, wandering, and sleeping behaviour for stealth gameplay ***
	// Currently exclusively used in the dwarven vault

	//swaps AI logic for stealth gameplay.
	// This is persisted over save/load, mobs with custom AI logic may need to override this
	public void activateSteathGameplayBehaviour(){
		if (!usingStealthGamePlay) {
			usingStealthGamePlay = true;
			AiState oldInvestigate = INVESTIGATING;
			INVESTIGATING = new StealthGameplayInvestigating();
			if (state == oldInvestigate) {
				state = INVESTIGATING;
			}

			AiState oldWander = WANDERING;
			WANDERING = new StealthGameplayWandering();
			if (state == oldWander) {
				state = WANDERING;
			}

			AiState oldSleep = SLEEPING;
			SLEEPING = new StealthGameplaySleeping();
			if (state == oldSleep){
				state = SLEEPING;
			}
		}
	}

	private boolean usingStealthGamePlay;

	//detection chance is lower on the first turn of investigating
	private int investigatingTurns;

	protected class StealthGameplayInvestigating extends Investigating {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (enemyInFOV){
				investigatingTurns++;
			} else {
				investigatingTurns = 0;
			}
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		//chance is 1 in (distance/2 + stealth) at base (classic wandering), but reduced if enemy was only just seen
		protected float detectionChance( Char enemy ){
			float chance = 1 / (distance( enemy ) / 2f + enemy.stealth());
			if (investigatingTurns == 1 && chance <= 1){
				chance -= 0.33f;
			}
			return chance;
		}
	}

	public void setupStealthGameplayWanderPositions(int[] wanderPositions, int startingIdx){
		this.wanderPositions = wanderPositions;
		wanderPosIdx = startingIdx;
	}

	//in stealth gameplay mobs wander to more consistent pre-determined locations
	private int wanderPosIdx = 0;
	private int[] wanderPositions;

	protected class StealthGameplayWandering extends Wandering {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			return super.act(enemyInFOV, justAlerted);
		}

		@Override
		protected float detectionChance( Char enemy ){
			//defaults to 1 in (distance + stealth) (classic sleeping detection)
			if (!Dungeon.level.adjacent(pos, previousPos)){
				return 1 / (distance( enemy ) + enemy.stealth());
			}

			float movementDir = PointF.angle(Dungeon.level.cellToPoint(previousPos), Dungeon.level.cellToPoint(pos))/PointF.G2R;;
			float enemyDir = PointF.angle(Dungeon.level.cellToPoint(pos), Dungeon.level.cellToPoint(enemy.pos))/PointF.G2R;
			//classic wandering detection if enemy is touching a 75 degree cone of vision and within 6 tiles
			if (Math.abs(enemyDir - movementDir) <= 37.5f && Dungeon.level.distance(pos, enemy.pos) <= 6){
				return 1 / (distance( enemy ) / 2f + enemy.stealth());
			//classic sleeping (i.e. default) detection if enemy is touching a 150 degree vision cone
			} else if (Math.abs(enemyDir - movementDir) <= 75f){
				return 1 / (distance( enemy ) + enemy.stealth());
			//otherwise uses very low chance detection (1/8 at 2 tiles, 0% at 3+)
			} else {
				float chance = 1 / (float)Math.pow((distance( enemy ) + enemy.stealth()), 3);
				if (chance < 0.1f){
					return 0;
				} else {
					return chance;
				}
			}
		}

		@Override
		protected boolean noticeEnemy() {
			super.noticeEnemy();
			alerted = false;
			state = INVESTIGATING;
			investigatingTurns = 0;
			sprite.showInvestigate();
			spend(TICK);
			//hero must know if they are detected
			if (!Dungeon.level.heroFOV[pos]){
				Buff.affect(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 1f).charID = id();
			}
			return true;
		}

		@Override
		protected int randomDestination() {
			//stay still by default if given no other wandering behaviour
			if (wanderPositions == null){
				wanderPositions = new int[1];
				wanderPositions[0] = pos;
			}

			int wanderPos = wanderPositions[wanderPosIdx];
			if (wanderPos == pos) {
				if (wanderPositions.length > 1) {
					wanderPosIdx++;
					if (wanderPosIdx == wanderPositions.length) {
						wanderPosIdx = 0;
					}
					wanderPos = wanderPositions[wanderPosIdx];
				} else {
					//reset this, representing the mob looking around in place
					previousPos = pos;
					sprite.idle();
				}
			}
			return wanderPos;
		}
	}

	protected class StealthGameplaySleeping extends Sleeping {

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			//stay still by default if given no other wandering behaviour
			if (wanderPositions == null){
				wanderPositions = new int[1];
				wanderPositions[0] = pos;
			}
			return super.act(enemyInFOV, justAlerted);
		}

		protected void awaken(boolean enemyInFOV) {
			super.awaken(enemyInFOV);
			if (state == HUNTING){
				alerted = false;
				state = INVESTIGATING;
				investigatingTurns = 0;
				sprite.showInvestigate();
				//hero must know if they are detected
				if (!Dungeon.level.heroFOV[pos]){
					Buff.affect(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 1f).charID = id();
				}
			}
		}

		//chance is 1 in (distance + stealth)^2
		//set to 0 if below 10% (usually happens at 4+ distance)
		@Override
		protected float detectionChance( Char enemy ){
			float chance = 1 / (float)Math.pow((distance( enemy ) + enemy.stealth()), 2);
			if (chance < 0.1f){
				return 0;
			} else {
				return chance;
			}
		}
	}
	
	private static ArrayList<Mob> heldAllies = new ArrayList<>();

	//Cursed PD scales a monster's stats by this, there is nothing to scale by here
	public float multiplier(){
		return 1f;
	}

	//shims for Cursed PD, which spawns mobs straight from its items
	public static <T extends Mob> T spawnAt( Class<T> type, int pos ){
		if (pos < 0 || !Dungeon.level.passable[pos] || Actor.findChar( pos ) != null) return null;
		T m = Reflection.newInstance( type );
		if (m == null) return null;
		m.pos = pos;
		GameScene.add( m );
		return m;
	}

	//up to four of the mob on the open cells around pos
	public static void spawnAround4( Class<? extends Mob> type, int pos ){
		int made = 0;
		for (int n : PathFinder.NEIGHBOURS8) {
			if (made >= 4) break;
			if (spawnAt( type, pos + n ) != null) made++;
		}
	}

	public void followHero(){
		alignment = Alignment.ALLY;
		state = WANDERING;
	}

	public static void holdAllies( Level level ){
		holdAllies(level, Dungeon.hero.pos);
	}

	public static void holdAllies( Level level, int holdFromPos ){
		heldAllies.clear();
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			//preserve directable allies or empowered intelligent allies no matter where they are
			if (mob instanceof DirectableAlly
				|| (mob.intelligentAlly && PowerOfMany.getPoweredAlly() == mob)) {
				if (mob instanceof DirectableAlly) {
					((DirectableAlly) mob).clearDefensingPos();
				}
				level.mobs.remove( mob );
				heldAllies.add(mob);
				
			//preserve other intelligent allies if they are near the hero
			} else if (mob.alignment == Alignment.ALLY
					&& mob.intelligentAlly
					&& Dungeon.level.distance(holdFromPos, mob.pos) <= 5){
				level.mobs.remove( mob );
				heldAllies.add(mob);
			}
		}
	}

	public static void restoreAllies( Level level, int pos ){
		restoreAllies(level, pos, -1);
	}

	public static void restoreAllies( Level level, int pos, int gravitatePos ){
		if (!heldAllies.isEmpty()){
			
			ArrayList<Integer> candidatePositions = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				if (!Dungeon.level.solid[i+pos] && !Dungeon.level.avoid[i+pos] && level.findMob(i+pos) == null){
					candidatePositions.add(i+pos);
				}
			}

			//gravitate pos sets a preferred location for allies to be closer to
			if (gravitatePos == -1) {
				Collections.shuffle(candidatePositions);
			} else {
				Collections.sort(candidatePositions, new Comparator<Integer>() {
					@Override
					public int compare(Integer t1, Integer t2) {
						return Dungeon.level.distance(gravitatePos, t1) -
								Dungeon.level.distance(gravitatePos, t2);
					}
				});
			}

			//can only have one empowered ally at once, prioritize incoming ally
			if (Stasis.getStasisAlly() != null){
				for (Mob mob : level.mobs.toArray( new Mob[0] )) {
					if (mob.buff(PowerOfMany.PowerBuff.class) != null){
						mob.buff(PowerOfMany.PowerBuff.class).detach();
					}
				}
			}
			
			for (Mob ally : heldAllies) {

				//can only have one empowered ally at once, prioritize incoming ally
				if (ally.buff(PowerOfMany.PowerBuff.class) != null){
					for (Mob mob : level.mobs.toArray( new Mob[0] )) {
						if (mob.buff(PowerOfMany.PowerBuff.class) != null){
							mob.buff(PowerOfMany.PowerBuff.class).detach();
						}
					}
				}

				level.mobs.add(ally);
				ally.state = ally.WANDERING;
				
				if (!candidatePositions.isEmpty()){
					ally.pos = candidatePositions.remove(0);
				} else {
					ally.pos = pos;
				}
				if (ally.sprite != null) ally.sprite.place(ally.pos);

				if (ally.fieldOfView == null || ally.fieldOfView.length != level.length()){
					ally.fieldOfView = new boolean[level.length()];
				}
				Dungeon.level.updateFieldOfView( ally, ally.fieldOfView );
				
			}
		}
		heldAllies.clear();
	}
	
	public static void clearHeldAllies(){
		heldAllies.clear();
	}
	//magicling, marks monsters its spawn tools leave out
	public interface NoMobSpawn {}
}
