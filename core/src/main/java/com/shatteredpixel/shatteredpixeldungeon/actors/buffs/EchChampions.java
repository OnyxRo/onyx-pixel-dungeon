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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//ech, the six champion kinds Ech PD added. They only appear with the Champion Horde game mode (EchPD).
public class EchChampions {

	@SuppressWarnings("unchecked")
	public static final Class<? extends ChampionEnemy>[] ALL = new Class[]{
			Cursed.class, Splintering.class, Stone.class, Flowing.class, Voodoo.class, Explosive.class};

	//melee hits set off a random cursed wand effect
	public static class Cursed extends ChampionEnemy {
		{
			color = 0x181212;
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (enemy == null || target.sprite == null) return;
			Ballistica bolt = new Ballistica(target.pos, enemy.pos, Ballistica.MAGIC_BOLT);
			CursedWand.randomValidCommonEffect(null, target, bolt, false).effect(null, target, bolt, false);
		}
	}

	//every hit splits off a copy that takes half of the remaining health
	public static class Splintering extends ChampionEnemy {
		{
			color = 0xbfba72;
		}

		@Override
		public float damageTakenFactor() {
			if (target.HP >= 2 && target.isAlive() && target instanceof Mob && Dungeon.level != null) {
				ArrayList<Integer> candidates = new ArrayList<>();
				boolean[] solid = Dungeon.level.solid;
				int w = Dungeon.level.width();
				int[] neighbours = {target.pos + 1, target.pos - 1, target.pos + w, target.pos - w};
				for (int n : neighbours) {
					if (n >= 0 && n < solid.length && !solid[n] && Actor.findChar( n ) == null) {
						candidates.add( n );
					}
				}
				if (candidates.size() > 0) {
					Mob clone = (Mob) Reflection.newInstance(target.getClass());
					if (clone != null) {
						clone.HP = target.HP / 2;
						clone.pos = Random.element( candidates );
						clone.state = clone.HUNTING;
						Dungeon.level.occupyCell(clone);
						GameScene.add( clone, 1f );
						Actor.add( new Pushing( clone, target.pos, clone.pos ) );
						target.HP -= clone.HP;
					}
				}
			}
			return 1f;
		}
	}

	//takes less damage the more hurt it is, down to a tenth
	public static class Stone extends ChampionEnemy {
		{
			color = 0x727272;
		}

		@Override
		public float damageTakenFactor() {
			return Math.max(0.1f, (target.HP * 1f / target.HT));
		}
	}

	//moves through water without spending any time, see EchPD.speedFactor
	public static class Flowing extends ChampionEnemy {
		{
			color = 0xb7f5ff;
		}
	}

	//takes 25% more damage, and turns into a tougher monster of the same floor when it dies
	public static class Voodoo extends ChampionEnemy {
		{
			color = 0x3d0082;
		}

		@Override
		public float damageTakenFactor() {
			return 1.25f;
		}

		@Override
		public void detach() {
			if (!target.isAlive() && Dungeon.level != null && Dungeon.depth > 0) {
				ArrayList<Class<? extends Mob>> rotation = WorldShuffle.mobRotation(Dungeon.level, Dungeon.depth);
				if (!rotation.isEmpty()) {
					Mob clone = Reflection.newInstance(rotation.remove(0));
					if (clone != null) {
						ChampionEnemy.rollForChampion(clone);
						clone.HP = clone.HT = Math.round(clone.HT * 2.5f);
						clone.pos = target.pos;
						clone.state = clone.HUNTING;
						Dungeon.level.occupyCell(clone);
						GameScene.add( clone );
					}
				}
			}
			super.detach();
		}
	}

	//blows up on death, a bomb blast on each of the four sides
	public static class Explosive extends ChampionEnemy {
		{
			color = 0xff4400;
		}

		@Override
		public void detach() {
			if (!target.isAlive() && Dungeon.level != null) {
				for (int i : PathFinder.NEIGHBOURS4){
					int c = target.pos + i;
					if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]){
						new Bomb().explode(c);
					}
				}
			}
			super.detach();
		}
	}
}
