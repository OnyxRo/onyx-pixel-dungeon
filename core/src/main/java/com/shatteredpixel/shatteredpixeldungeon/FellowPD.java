package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.Cookware;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROBerryCake;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROBlackPudding;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROCookit;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROGlandcandy;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROGoldenPudding;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROHoneyMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROJuice;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROLarva;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROMandrake_liquor;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROMushroomSoup;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROScorpioTempura;
import com.shatteredpixel.shatteredpixeldungeon.items.recipes.ROTempura;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Fellow PD's shop stock. Every shop sells a cookware, and each shop sells the recipe books
//the mod gave it (ShopRoom.generaRecipe in the mod). The mod's first shop also offered one
//book tied to a hero class, here it is one of the three class books that are ported.
public class FellowPD {

	public static ArrayList<Item> shopItems(int depth){
		ArrayList<Item> items = new ArrayList<>();
		if (ModsUnlock.locked()) return items;

		items.add(new Cookware());
		switch (depth){
			case 6:
				items.add(new ROGoldenPudding());
				items.add(new ROBlackPudding());
				items.add(new ROLarva());
				break;
			case 16:
				items.add(new ROCookit());
				items.add(new ROMushroomSoup());
				break;
			case 20: case 21:
				items.add(new ROScorpioTempura());
				items.add(new ROBerryCake());
				break;
			case 11: default:
				switch (Random.Int(3)){
					case 0: items.add(new ROHoneyMeat()); break;
					case 1: items.add(new ROJuice()); break;
					default: items.add(new ROTempura()); break;
				}
				items.add(new ROGlandcandy());
				items.add(new ROMandrake_liquor());
				break;
		}
		return items;
	}
}
