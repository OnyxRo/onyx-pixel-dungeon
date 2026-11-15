/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfPrismaticLight;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EchNightmareSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.BArray;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//ech, Ech PD's abyssal nightmare. An elite wraith that climbs out of a possessed monster's body
//(the Possessed Monsters game mode, see EchPD). Renamed from AbyssalNightmare, Summoning PD's
//monster of that name is a different one.
public class EchNightmare extends Wraith {

	{
		spriteClass = EchNightmareSprite.class;

		flying = true;
		baseSpeed = 1.25f;

		properties.add(Property.INORGANIC);
		properties.add(Property.UNDEAD);
		properties.add(Property.DEMONIC);
		properties.add(Property.BOSS);
		properties.add(Property.LARGE);

		//sandbox and bestiary spawns get the stats of the floor they appear on
		adjustStats( Math.max(1, Dungeon.depth) );
	}

	private static final float SPLIT_DELAY = 1f;

	int generation = 0;
	int regenTurns = 0;

	private static final String GENERATION = "generation";
	private static final String REGEN       = "regenTurns";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( GENERATION, generation );
		bundle.put( REGEN, regenTurns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		generation = bundle.getInt( GENERATION );
		regenTurns = bundle.getInt( REGEN );
		if (generation > 0) EXP = 0;
	}

	@Override
	public int damageRoll() {
		return (int) (super.damageRoll() * Random.NormalFloat( 1.5f, 2f ));
	}

	@Override
	public int attackSkill( Char target ) {
		return 18 + level;
	}

	@Override
	public void adjustStats( int level ) {
		this.level = level;
		defenseSkill = attackSkill( null ) + 4;
		enemySeen = true;
		HP = HT = level*8;
	}

	@Override
	public float attackDelay() {
		return super.attackDelay()*1.5f;
	}

	@Override
	protected boolean act() {
		//it senses a visible hero anywhere on the floor, as in the mod, but not an invisible one
		if (alignment == Alignment.ENEMY && paralysed <= 0 && state != SLEEPING
				&& Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.hero.invisible <= 0) {
			state = HUNTING;
			target = Dungeon.hero.pos;
		}

		//four quiet turns without damage and it heals fully
		if (++regenTurns == 3) {
			HP = HT;
			if (sprite != null) CellEmitter.bottom(pos).burst(SmokeParticle.FACTORY, 20);
		}

		return super.act();
	}

	@Override
	public boolean isImmune(Class effect) {
		//every debuff in the list below, but corruption still works
		return !effect.isAssignableFrom(Corruption.class) && super.isImmune(effect);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		if (Random.Int(3) == 0 && generation == 0){
			ArrayList<Integer> candidates = new ArrayList<>();
			boolean[] solid = Dungeon.level.solid;

			int[] neighbours = {pos + 1, pos - 1, pos + Dungeon.level.width(), pos - Dungeon.level.width()};
			for (int n : neighbours) {
				if (n >= 0 && n < solid.length && !solid[n] && Actor.findChar( n ) == null) {
					candidates.add( n );
				}
			}

			if (candidates.size() > 0) {
				EchNightmare clone = split();
				clone.HP = HP;
				clone.pos = Random.element( candidates );
				clone.state = clone.HUNTING;

				Dungeon.level.occupyCell(clone);

				GameScene.add( clone, SPLIT_DELAY );
				Actor.add( new Pushing( clone, pos, clone.pos ) );
			}
		}
		return super.attackProc(enemy, damage);
	}

	private EchNightmare split() {
		EchNightmare clone = new EchNightmare();
		clone.EXP = 0;
		clone.adjustStats(level);
		clone.state = clone.HUNTING;
		clone.generation = generation+1;
		ChampionEnemy.rollForChampion(clone);
		if (buff(Corruption.class) != null) {
			Buff.affect( clone, Corruption.class);
		}
		return clone;
	}

	@Override
	protected boolean getCloser(int target) {
		if (super.getCloser(target)){
			return true;
		}
		if (target == pos || Dungeon.level.adjacent(pos, target) || Dungeon.bossLevel()) {
			return false;
		}

		int bestpos = pos;
		for (int i : PathFinder.NEIGHBOURS8){
			PathFinder.buildDistanceMap(pos+i, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
			if (PathFinder.distance[pos+i] == Integer.MAX_VALUE){
				continue;
			}
			if (Actor.findChar(pos+i) == null &&
					Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(pos+i, target)){
				bestpos = pos+i;
			}
		}
		if (bestpos == pos){
			return false;
		}

		//no way through, so it eats the walls in its way
		int w = Dungeon.level.width();
		for (int i : PathFinder.CIRCLE8){
			int c = pos+i;
			int x = c % w, y = c / w;
			//the outer edge of the map stays, or it could walk off the map
			if (x <= 0 || y <= 0 || x >= w-1 || y >= Dungeon.level.height()-1) continue;
			int t = Dungeon.level.map[c];
			if (t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.DOOR || t == Terrain.SECRET_DOOR){
				Level.set(c, Terrain.EMPTY);
				if (Dungeon.level.heroFOV[c]){
					CellEmitter.bottom(c).burst(SmokeParticle.FACTORY, 12);
				}
				GameScene.updateMap(c);
			}
		}
		Dungeon.level.cleanWalls();
		Dungeon.observe();

		bestpos = pos;
		for (int i : PathFinder.NEIGHBOURS8){
			if (Actor.findChar(pos+i) == null && Dungeon.level.openSpace[pos+i] &&
					Dungeon.level.trueDistance(bestpos, target) > Dungeon.level.trueDistance(pos+i, target)){
				bestpos = pos+i;
			}
		}
		if (bestpos != pos) {
			move(bestpos);
		}
		return true;
	}

	@Override
	public void damage(int dmg, Object src) {
		super.damage(dmg, src);
		regenTurns = -1;
	}

	public static EchNightmare spawnAt( int pos ) {
		EchNightmare w = new EchNightmare();
		w.adjustStats( Dungeon.depth );
		w.pos = pos;
		w.state = w.HUNTING;
		ChampionEnemy.rollForChampion(w);
		GameScene.add( w, 1f );

		if (w.sprite != null) {
			w.sprite.alpha( 0 );
			w.sprite.parent.add( new AlphaTweener( w.sprite, 1, 0.5f ) );
			CellEmitter.bottom(pos).burst(SmokeParticle.FACTORY, 20);
			w.sprite.emitter().burst( ShadowParticle.CURSE, 20 );
		}
		return w;
	}

	{
		immunities.add( Blizzard.class );
		immunities.add( ConfusionGas.class );
		immunities.add( CorrosiveGas.class );
		immunities.add( Electricity.class );
		immunities.add( Fire.class );
		immunities.add( Freezing.class );
		immunities.add( Inferno.class );
		immunities.add( ParalyticGas.class );
		immunities.add( Regrowth.class );
		immunities.add( SmokeScreen.class );
		immunities.add( StenchGas.class );
		immunities.add( StormCloud.class );
		immunities.add( ToxicGas.class );
		immunities.add( Web.class );

		immunities.add( Burning.class );
		immunities.add( Charm.class );
		immunities.add( Chill.class );
		immunities.add( Frost.class );
		immunities.add( Ooze.class );
		immunities.add( Paralysis.class );
		immunities.add( Poison.class );
		immunities.add( Corrosion.class );
		immunities.add( Weakness.class );
		immunities.add( MagicalSleep.class );
		immunities.add( Vertigo.class );
		immunities.add( Terror.class );
		immunities.add( Vulnerable.class );
		immunities.add( Slow.class );
		immunities.add( Blindness.class );
		immunities.add( Cripple.class );
		immunities.add( Drowsy.class );
		immunities.add( Hex.class );
		immunities.add( Sleep.class );

		immunities.add( DisintegrationTrap.class );
		immunities.add( GrimTrap.class );

		immunities.add( WandOfBlastWave.class );
		immunities.add( WandOfDisintegration.class );
		immunities.add( WandOfFireblast.class );
		immunities.add( WandOfFrost.class );
		immunities.add( WandOfLightning.class );
		immunities.add( WandOfLivingEarth.class );
		immunities.add( WandOfMagicMissile.class );
		immunities.add( WandOfPrismaticLight.class );
		immunities.add( WandOfTransfusion.class );
		immunities.add( WandOfWarding.Ward.class );

		immunities.add( Shaman.EarthenBolt.class );
		immunities.add( Warlock.DarkBolt.class );
		immunities.add( Eye.DeathGaze.class );
		immunities.add( YogFist.BrightFist.LightBeam.class );
		immunities.add( Tengu.FireAbility.FireBlob.class );

		immunities.add( Grim.class );
		immunities.add( Kinetic.class );
		immunities.add( Blazing.class );
		immunities.add( Shocking.class );
		immunities.add( Vampiric.class );
	}
}
