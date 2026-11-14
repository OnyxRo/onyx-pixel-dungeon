package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;

import java.util.HashSet;

//Ringed PD, the Traveler's Elemental Transmutation talent. Each point hands out its gift once.
public class TravelerTalents {

	public static void onTalentUpgraded(Hero hero, Talent talent) {
		if (talent != Talent.ELEMENTAL_TRANSMUTATION) return;
		int points = hero.pointsInTalent(Talent.ELEMENTAL_TRANSMUTATION);
		if (points == 1) {
			give(hero, randomWand());
		} else if (points == 2) {
			give(hero, unownedWand(hero));
		} else if (points == 3) {
			give(hero, new ScrollOfMetamorphosis().identify());
			give(hero, new ScrollOfTransmutation().identify());
		}
	}

	private static Wand randomWand() {
		Wand wand = (Wand) Generator.random(Generator.Category.WAND);
		wand.level(0);
		wand.cursed = false;
		wand.identify();
		return wand;
	}

	//a wand of a kind the hero does not carry, if one turns up in a few rolls
	private static Wand unownedWand(Hero hero) {
		HashSet<Class<?>> owned = new HashSet<>();
		for (Item i : hero.belongings) if (i instanceof Wand) owned.add(i.getClass());
		Wand w = randomWand();
		for (int i = 0; i < 20 && owned.contains(w.getClass()); i++) w = randomWand();
		return w;
	}

	private static void give(Hero hero, Item item) {
		if (!item.collect()) {
			Dungeon.level.drop(item, hero.pos).sprite.drop();
		}
	}
}
