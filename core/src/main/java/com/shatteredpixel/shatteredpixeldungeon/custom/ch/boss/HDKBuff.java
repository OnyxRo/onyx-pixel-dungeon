/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. The three buffs the mod's second hard Dwarf
 * King fight uses. A barrier nothing can dispel, the summoning that lands a servant on a pedestal
 * a few turns later, and the mark that makes him swallow everything except a melee blow.
 *
 * Changes from the mod. The summoning drew its particles without checking there were any, which
 * crashes a headless run, and it read neighbour cells without a bounds check. The summon landing on
 * top of somebody credited the kill to the summon's Class, so the rankings screen named a class
 * instead of the king. It names the king now.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class HDKBuff {

	//the king's first phase shield. It counts as neutral so nothing that strips good effects
	//can take it off, the statues around the room are the only way through it
	public static class NeutralBarrier extends Barrier {
		{
			type = buffType.NEUTRAL;
		}

		@Override
		public boolean act() {
			incShield();
			return super.act();
		}
	}

	public static class HDKSummoning extends Buff {

		public int delay;
		public int pos;
		public Class<? extends Mob> summon;

		private Emitter particles;

		public int getPos() {
			return pos;
		}

		private boolean isWarlock(){
			return summon != null && (summon.equals(HDKSummon.CurseWarlock.class)
					|| summon.equals(HDKSummon.DPSWarlock.class)
					|| summon.equals(HDKSummon.HealingWarlock.class));
		}

		private boolean isMonk(){
			return summon != null && (summon.equals(HDKSummon.EvasiveMonk.class)
					|| summon.equals(HDKSummon.SpeedyMonk.class)
					|| summon.equals(HDKSummon.TankMonk.class));
		}

		@Override
		public boolean act() {
			delay--;

			if (delay <= 0){

				if (isWarlock()){
					if (particles != null) particles.burst(ShadowParticle.CURSE, 10);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				} else if (isMonk()){
					if (particles != null) particles.burst(ElmoParticle.FACTORY, 10);
					Sample.INSTANCE.play(Assets.Sounds.BURNING);
				} else if (summon != null && summon.equals(HDKSummon.HDKGhoul.class)){
					if (particles != null) particles.burst(Speck.factory(Speck.BONE), 10);
					Sample.INSTANCE.play(Assets.Sounds.BONES);
				}
				particles = null;

				if (Actor.findChar(pos) != null){
					ArrayList<Integer> candidates = new ArrayList<>();
					for (int i : PathFinder.NEIGHBOURS8){
						int cell = pos + i;
						if (cell >= 0 && cell < Dungeon.level.length()
								&& Dungeon.level.passable[cell] && Actor.findChar(cell) == null){
							candidates.add(cell);
						}
					}
					if (!candidates.isEmpty()){
						pos = Random.element(candidates);
					}
				}

				if (Actor.findChar(pos) == null) {
					Mob m = Reflection.newInstance(summon);
					if (m != null) {
						m.pos = pos;
						GameScene.add(m);
						m.state = m.HUNTING;
					}
				} else {
					//a servant arriving on top of somebody crushes them, and that is the king's doing
					Char ch = Actor.findChar(pos);
					if (ch == Dungeon.hero){
						ch.damage(Dungeon.hero.HP / 2 + Random.NormalIntRange(10, 25), target);
						if (!ch.isAlive()) {
							Dungeon.fail(target);
						}
					} else if (!(ch instanceof NewHardDK)){
						ch.die(target);
					}
				}

				detach();
			}

			spend(TICK);
			return true;
		}

		@Override
		public void fx(boolean on) {
			if (on && particles == null) {
				particles = CellEmitter.get(pos);
				if (particles == null) return;

				if (isWarlock()){
					particles.pour(ShadowParticle.UP, 0.1f);
				} else if (isMonk()){
					particles.pour(ElmoParticle.FACTORY, 0.1f);
				} else {
					particles.pour(Speck.factory(Speck.RATTLE), 0.1f);
				}

			} else if (!on && particles != null) {
				particles.on = false;
			}
		}

		private static final String DELAY = "delay";
		private static final String POS = "pos";
		private static final String SUMMON = "summon";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DELAY, delay);
			bundle.put(POS, pos);
			bundle.put(SUMMON, summon);
		}

		@SuppressWarnings("unchecked")
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			delay = bundle.getInt(DELAY);
			pos = bundle.getInt(POS);
			summon = (Class<? extends Mob>) bundle.getClass(SUMMON);
		}
	}

	public static class MustPhysicalAtk extends Buff {
		{
			type = buffType.NEUTRAL;
			announced = true;
		}

		@Override
		public boolean act() {
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(Image icon) {
			super.tintIcon(icon);
			icon.hardlight(0f, 0.8f, 0f);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc");
		}

		@Override
		public String toString() {
			return Messages.get(this, "name");
		}
	}

}
