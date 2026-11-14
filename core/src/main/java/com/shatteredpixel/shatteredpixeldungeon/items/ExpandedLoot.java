package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.expanded.items.artifacts.Spectronomicon;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.trinkets.WoodenSpoon;
import com.shatteredpixel.shatteredpixeldungeon.expanded.items.weapon.melee.Claymore;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;

//Expanded SPD's claymore, Spectronomicon and wooden spoon in the loot decks.
//The mod put the claymore among tier 5 weapons with the same weight as the others. Its monkey
//fist was unfinished (no text, a testing strength value, in no deck) and is left out. The spoon's
//foods are not in a deck, they replace normal food while the hero carries the spoon (ExpandedPD.foodVariant).
//Called from Generator after the other mods' loot. Locked copies never roll these (Generator checks).
public class ExpandedLoot {

	public static void apply(){
		CommunityLoot.add(Category.WEP_T5, new Class<?>[]{ Claymore.class }, new float[]{ 1 });
		CommunityLoot.add(Category.ARTIFACT, new Class<?>[]{ Spectronomicon.class }, new float[]{ 1 });
		CommunityLoot.add(Category.TRINKET, new Class<?>[]{ WoodenSpoon.class }, new float[]{ 1 });
	}
}
