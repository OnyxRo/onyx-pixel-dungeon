package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

//Ringed PD, the base for its rings. They sit outside the ring deck (every gem label is taken),
//so they are always known and keep one fixed picture. It also carries the mod's ring efficiency,
//a 0 to 100% factor some rings lose when they trigger and win back over time.
public abstract class RingedRing extends Ring {

	protected float efficiency = 1f;

	//the fixed picture, read in reset() because reset() runs in the parent constructor
	protected abstract int ringImage();

	@Override
	public void reset() {
		super.reset();
		image = ringImage();
	}

	@Override
	public boolean isKnown() {
		return true;
	}

	@Override
	public void setKnown() {
		if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Catalog.setSeen(getClass());
			Statistics.itemTypesDiscovered.add(getClass());
		}
	}

	public float efficiency() {
		return efficiency;
	}

	public void efficiency(float value) {
		efficiency = Math.max(0f, Math.min(1f, value));
	}

	public void refresh() {
		efficiency(1f);
	}

	public void efficiency_multy(float value) {
		efficiency(efficiency() * value);
	}

	//only rings whose efficiency moves show it
	protected boolean showsEfficiency() {
		return false;
	}

	@Override
	public String status() {
		if (showsEfficiency() && isIdentified() && efficiency() < 0.99f) {
			return (int) (efficiency() * 100) + "%";
		}
		return super.status();
	}

	@Override
	public String info() {
		String info = super.info();
		if (showsEfficiency() && isIdentified()) {
			info += "\n\n" + Messages.get(RingedRing.class, "efficiency", (int) (efficiency() * 100));
		}
		return info;
	}

	//called by the ring's buff each turn, returns the time until the next call
	protected float tick(Char target) {
		return Actor.TICK;
	}

	public static float getAverageEfficiency(Char target, Class<? extends RingBuff> buffClass) {
		float weightedTotal = 0;
		float totalWeight = 0;
		for (RingBuff buff : target.buffs(buffClass)) {
			if (!(buff instanceof RingedBuff)) continue;
			float weight = Math.max(1, buff.buffedLvl());
			weightedTotal += ((RingedBuff) buff).getRing().efficiency() * weight;
			totalWeight += weight;
		}
		return totalWeight > 0 ? weightedTotal / totalWeight : 1f;
	}

	public static int countEquippedRingsOfType(Hero hero, Class<? extends Ring> type) {
		int count = 0;
		for (RingedBuff b : hero.buffs(RingedBuff.class)) {
			if (b.getRing().getClass() == type) count++;
		}
		return count;
	}

	public static void refreshAllEquippedOfType(Hero hero, Class<? extends Ring> type) {
		for (RingedBuff b : hero.buffs(RingedBuff.class)) {
			if (b.getRing().getClass() == type) b.getRing().refresh();
		}
	}

	private static final String EFFICIENCY = "efficiency";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(EFFICIENCY, efficiency);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		efficiency = bundle.contains(EFFICIENCY) ? bundle.getFloat(EFFICIENCY) : 1f;
	}

	public class RingedBuff extends RingBuff {

		@Override
		public boolean act() {
			spend(RingedRing.this.tick(target));
			return true;
		}

		public RingedRing getRing() {
			return RingedRing.this;
		}
	}
}
