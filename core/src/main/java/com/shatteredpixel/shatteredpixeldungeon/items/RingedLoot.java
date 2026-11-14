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
//so a ring roll turns into one of them 5 times in 18 (Nahida came in batch 2), the share they would have as more
//deck rings of equal weight. The Shard of Hunger joins the trinket deck.
public class RingedLoot {

	private static final Class<?>[] RINGS = {
			RingOfHeal.class, RingOfTakeout.class, RingOfTimetraveler.class, RingOfDiscount.class,
			com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfNahida.class };

	public static void apply(){
		CommunityLoot.add(Category.TRINKET, new Class<?>[]{ ShardOfHunger.class }, new float[]{ 1 });
		//batch 2, the Nanbei green beans are a tier 3 thrown weapon, a third as common as the others, as in the mod
		CommunityLoot.add(Category.MIS_T3, new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.NanBeiLvDou.class }, new float[]{ 1 });
	}

	//called from Generator before a category is rolled
	public static Item ringFor(Category cat){
		if (cat != Category.RING || ModsUnlock.locked()) return null;
		if (Random.Int(13 + RINGS.length) >= RINGS.length) return null;
		Ring ring = (Ring) Reflection.newInstance((Class<? extends Ring>) RINGS[Random.Int(RINGS.length)]);
		return ring == null ? null : ring.random();
	}
}
