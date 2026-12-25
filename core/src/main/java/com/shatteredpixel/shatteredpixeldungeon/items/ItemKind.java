package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;

//What sort of thing an item is, whichever mod it came from. Cthulhu uses it to decide what he does with an item he takes
//(CthulhuThief). ItemKindReport in scripts/test lists every item in the game by kind
public enum ItemKind {

	THROWABLE, EXPLOSIVE, WAND, ARTIFACT, POTION, SCROLL, FOOD, WEAPON, GUN, ARMOR, JEWELRY, MISC,
	/** Bags, keys and the amulets, nobody takes these. */
	KEEP;

	public static ItemKind of( Item item ){
		return of( item.getClass() );
	}

	public static ItemKind of( Class<?> c ){
		String pack = c.getName().toLowerCase( java.util.Locale.ROOT ), name = pack.substring( pack.lastIndexOf( '.' ) + 1 );
		if (is( c, Bag.class ) || is( c, Key.class ) || is( c, Amulet.class ) || is( c, FakeAmulet.class ) || is( c, BrokenAmulet.class ) || is( c, Gold.class )) return KEEP;
		//explosives first, some mods made them weapons or plain items
		if (is( c, Bomb.class ) || pack.contains( ".bombs." ) || has( name, "bomb", "grenade", "dynamite", "tnt", "explosive", "claymore" )) return EXPLOSIVE;
		if (is( c, Wand.class )) return WAND;
		if (name.endsWith( "erstaff" )) return WEAPON; //quarterstaff
		if (pack.contains( ".guns." ) || pack.contains( ".gun." ) || pack.contains( ".gunweapon." ) || superNamed( c, "gun", "pistol", "glock" )) return GUN;
		if (is( c, MissileWeapon.class ) || is( c, Runestone.class ) || is( c, Plant.Seed.class ) || pack.contains( ".thrown." ) || superNamed( c, "throwingset" )
				|| (!name.equals( "sparrow" ) && superNamed( c, "arrow", "bullet", "boomer", "dart" ))) return THROWABLE;
		if (superNamed( c, "staff" ) || is( c, Spell.class ) || superNamed( c, "herospell", "spellbook", "conjurerspell" ) || pack.contains( ".powers." ) || pack.contains( ".magic." )) return WAND;
		if (is( c, Artifact.class )) return ARTIFACT;
		if (is( c, Potion.class ) || is( c, Waterskin.class ) || is( c, DewVial.class ) || pack.contains( ".potions." ) || pack.contains( ".pills." ) || pack.contains( ".alcohol." )) return POTION;
		if (is( c, Scroll.class ) || pack.contains( ".scrolls." ) || pack.contains( ".books." ) || pack.contains( ".ancientrunes." ) || pack.contains( ".inscriptions." )) return SCROLL;
		if (is( c, Food.class ) || pack.contains( ".food." )) return FOOD;
		if (is( c, Ring.class ) || is( c, Trinket.class ) || is( c, KindofMisc.class )) return JEWELRY;
		if (is( c, Armor.class ) || pack.contains( ".helmets." ) || has( name, "shield", "ironhorus" )) return ARMOR;
		if (is( c, KindOfWeapon.class )) return WEAPON;
		return MISC;
	}

	private static boolean is( Class<?> c, Class<?> of ){
		return of.isAssignableFrom( c );
	}

	private static boolean has( String s, String... words ){
		for (String w : words) if (s.contains( w )) return true;
		return false;
	}

	//any class it extends, itself included, is named this, or ends with it
	private static boolean superNamed( Class<?> c, String... names ){
		for (; c != null && c != Item.class; c = c.getSuperclass()){
			String s = c.getSimpleName().toLowerCase( java.util.Locale.ROOT );
			for (String n : names) if (s.endsWith( n )) return true;
		}
		return false;
	}
}
