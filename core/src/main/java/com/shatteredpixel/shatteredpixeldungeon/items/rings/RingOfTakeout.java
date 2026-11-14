package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Ringed PD, now and then the wearer gets a free meal, and normal food fills more.
//Each free meal lowers the ring's efficiency, eating normal food wins it back.
public class RingOfTakeout extends RingedRing {

	{
		icon = ItemSpriteSheet.Icons.RING_WEALTH;
		buffClass = Takeout.class;
	}

	@Override
	protected int ringImage() {
		return ItemSpriteSheet.RING_GLASS;
	}

	@Override
	protected boolean showsEfficiency() {
		return true;
	}

	@Override
	public String statsInfo() {
		if (isIdentified()) {
			float p = (float) (1 - Math.pow(0.995, soloBuffedBonus())) * efficiency();
			float interval = expectedTriggerInterval(p);
			String info = interval > 99999f ? Messages.get(this, "stats", "-")
					: Messages.get(this, "stats", Messages.decimalFormat("#.##", interval));
			if (isEquipped(Dungeon.hero) && countEquippedRingsOfType(Dungeon.hero, getClass()) > 1) {
				info += "\n\n" + Messages.get(this, "combined_stats");
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats",
					Messages.decimalFormat("#.##", expectedTriggerInterval((float) (1 - Math.pow(0.995, 2)))));
		}
	}

	//turns between free meals, with the cooldown that builds after each one
	private static float expectedTriggerInterval(float p) {
		if (p <= 0) return Float.MAX_VALUE;
		float[] S = new float[21];
		S[0] = 1f / p;
		for (int i = 1; i <= 20; i++) {
			float triggerProb = p * (1f - i * 0.05f);
			S[i] = 1f + (1f - triggerProb) * S[i - 1];
		}
		return S[20];
	}

	@Override
	protected RingBuff buff() {
		return new Takeout();
	}

	public static float takeoutChance(Char target) {
		int maxLvl = 0;
		float eff = 1f;
		boolean any = false;
		for (Takeout buff : target.buffs(Takeout.class)) {
			int lvl = buff.buffedLvl();
			if (!any || lvl > maxLvl) {
				maxLvl = lvl;
				eff = buff.getRing().efficiency();
				any = true;
			}
		}
		if (!any) return 0;
		return (float) (1 - Math.pow(0.995, maxLvl)) * eff;
	}

	//called when the hero eats normal food, returns the new food value
	public static float onEat(Hero hero, float foodVal) {
		if (hero.buff(Takeout.class) == null) return foodVal;
		float chance = takeoutChance(hero);
		if (chance < 0) {
			Buff.affect(hero, Paralysis.class, -chance * foodVal + 1);
			GLog.n(Messages.get(RingOfTakeout.class, "paralysis"));
			return foodVal;
		}
		foodVal *= 1 + chance / 2f;
		for (Takeout buff : hero.buffs(Takeout.class)) {
			((RingOfTakeout) buff.getRing()).charge(foodVal);
		}
		return foodVal;
	}

	public void charge(float x) {
		efficiency(efficiency + x / 3000f + (1f - efficiency) / 5f);
	}

	@Override
	protected float tick(Char target) {
		if (!(buff instanceof Takeout) || !(target instanceof Hero)) return Actor.TICK;
		Hero hero = (Hero) target;
		Takeout t = (Takeout) buff;
		float chance = (float) (1 - Math.pow(0.995, soloBuffedBonus()));
		if (chance > 0 && Random.Float() < chance * efficiency() * (1f - t.cooldown)
				&& Dungeon.level != null && !Dungeon.level.locked) {
			efficiency(efficiency() * 0.95f);
			t.cooldown = 1f;
			int satiety = soloBuffedBonus();
			if (Dungeon.isChallenged(Challenges.NO_FOOD)) satiety /= 3;
			Buff.affect(hero, Hunger.class).satisfy(10 + satiety);
			Talent.onFoodEaten(hero, satiety, null);
		} else {
			t.cooldown = Math.max(0f, t.cooldown - 0.05f);
		}
		return Actor.TICK;
	}

	public class Takeout extends RingedBuff {
		private float cooldown = 0f;
		private static final String COOLDOWN = "cooldown";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(COOLDOWN, cooldown);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			cooldown = bundle.getFloat(COOLDOWN);
		}
	}
}
