package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfDiscount;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHeal;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTakeout;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTimetraveler;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfHunger;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

//Ringed PD's loot. Its four rings cannot join the ring deck (every gem label is taken),
//so a ring roll turns into one of them 4 times in 17, the share they would have as four more
//deck rings of equal weight. The Shard of Hunger joins the trinket deck.
public class RingedLoot {

	private static final Class<?>[] RINGS = {
			RingOfHeal.class, RingOfTakeout.class, RingOfTimetraveler.class, RingOfDiscount.class };

	public static void apply(){
		CommunityLoot.add(Category.TRINKET, new Class<?>[]{ ShardOfHunger.class }, new float[]{ 1 });
	}

	//called from Generator before a category is rolled
	public static Item ringFor(Category cat){
		if (cat != Category.RING || ModsUnlock.locked()) return null;
		if (Random.Int(17) >= RINGS.length) return null;
		Ring ring = (Ring) Reflection.newInstance((Class<? extends Ring>) RINGS[Random.Int(RINGS.length)]);
		return ring == null ? null : ring.random();
	}
}
