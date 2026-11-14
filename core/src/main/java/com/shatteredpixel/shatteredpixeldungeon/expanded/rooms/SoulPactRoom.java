/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * Expanded Shattered Pixel Dungeon, by ArmandosLP
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.expanded.rooms;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.expanded.actors.npc.WanderingImp;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Expanded SPD, a locked room where the Wanderer trades upgraded gear for max health (the SoulPact buff).
//It is not in the special room pool, ExpandedPD.soulPactRoom rolls it for each floor.
public class SoulPactRoom extends SpecialRoom {

	protected ArrayList<Item> itemsToSpawn;

	private static final int MAX_PACT_AMOUNT = 7;
	public static final int MIN_PACT_AMOUNT = 4;
	public static final int REGULAR_CHANCE_INCREASE = 2;
	public static final int BOSS_CHANCE_INCREASE = 4;
	public static final int CHANCE_REDUCTION = 100;

	@Override
	public int minWidth() { return 7; }

	@Override
	public int minHeight() { return 7; }

	@Override
	public int maxWidth() { return 7; }

	@Override
	public int maxHeight() { return 7; }

	@Override
	public boolean canPlaceWater(Point p) { return false; }

	@Override
	public boolean canPlaceTrap(Point p) { return false; }

	@Override
	public boolean canPlaceGrass(Point p) { return false; }

	@Override
	public void paint( Level level ) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		Carpet carpet = new Carpet();
		carpet.setRect(left+1, top+1, width()-2, height()-2);
		level.customTiles.add(carpet);

		Point c = center();
		SoulPactRoomDeco deco = new SoulPactRoomDeco();
		deco.pos(c.x - 1, c.y - 1);
		level.customTiles.add(deco);

		placeShopkeeper( level );

		placeItems( level );

		for (Door door : connected.values()) {
			door.set( Door.Type.LOCKED );
		}
	}

	public static class SoulPactRoomDeco extends CustomTilemap {

		{
			texture = Assets.Environment.SOUL_PACT_ROOM;
			tileW = tileH = 3;
		}

		final int TEX_WIDTH = 192;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(3, 3, TEX_WIDTH), 3);
			return v;
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (Dungeon.level != null){
				int cell = this.tileX+1 + (this.tileY + 1)*Dungeon.level.width();
				if (Actor.findChar(cell) instanceof WanderingImp){
					return Messages.get(this, "wanderer_desc");
				}
			}
			return Messages.get(this, "desc");
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}
	}

	protected void placeShopkeeper( Level level ) {
		Mob imp = new WanderingImp();
		imp.pos = level.pointToCell(center());
		level.mobs.add( imp );
	}

	protected void placeItems( Level level ){

		if (itemsToSpawn == null){
			itemsToSpawn = generateItems();
		}

		int[][] directions = {
				{0, 1}, {0, -1}, {1, 0}, {-1, 0},
				{-1, -1}, {1, 1}, {-1, 1}, {1, -1}
		};

		int inset = 0;
		for (Item item : itemsToSpawn.toArray(new Item[0])) {
			Point p = new Point(center());
			p.x += directions[inset][0];
			p.y += directions[inset][1];

			level.drop( item, level.pointToCell(p) ).type = Heap.Type.FOR_SOUL_SALE;
			itemsToSpawn.remove(item);
			inset++;
		}

		if (!itemsToSpawn.isEmpty()){
			ShatteredPixelDungeon.reportException(new RuntimeException("failed to place all items in a soul pact room!"));
		}
	}

	protected static ArrayList<Item> generateItems() {
		//every possible prize is made, then 4 of them are picked at random
		ArrayList<Item> possiblePrizes = new ArrayList<>();

		possiblePrizes.add(Generator.random(Generator.Category.WAND));
		possiblePrizes.add(Generator.random(Generator.Category.RING));
		possiblePrizes.add(Generator.random(Generator.Category.WEAPON));
		possiblePrizes.add(Generator.random(Generator.Category.ARMOR));
		possiblePrizes.add(Generator.random(Generator.Category.MISSILE));
		possiblePrizes.add(new ScrollOfEnchantment());
		possiblePrizes.add(new PotionOfMastery());

		ArrayList<Item> itemsToSpawn = new ArrayList<>();

		for (int i = 0; i < MIN_PACT_AMOUNT; i++){
			if (possiblePrizes.isEmpty() || itemsToSpawn.size() >= MAX_PACT_AMOUNT) break;

			Item prize = Random.element(possiblePrizes);
			possiblePrizes.remove(prize);
			itemsToSpawn.add(prize);

			if (prize.isUpgradable()){
				int level = 1 + Random.Int(2);
				//each further upgrade has a 1 in 5 chance
				while (Random.Int(5) == 0){
					level++;
				}
				prize.level(level);
			}
		}
		return itemsToSpawn;
	}

	//how much max health an item costs, from the mod's soulValue overrides
	public static int soulValue( Item item ){
		int region = (Dungeon.depth / 5) * 5;
		if (item instanceof Wand) return 20 + region;
		if (item instanceof Ring) return 15 + region;
		if (item instanceof Armor) return 10 + region + ((Armor) item).tier * 2;
		if (item instanceof MeleeWeapon) return 10 + region + ((MeleeWeapon) item).tier * 2;
		if (item instanceof MissileWeapon) return 10 + region + ((MissileWeapon) item).tier * 2;
		if (item instanceof PotionOfMastery || item instanceof ScrollOfEnchantment) return 25;
		return 10;
	}

	//sewers have a flat 1% chance, deeper floors use the chance saved up since the last pact room
	public static SoulPactRoom pactForFloor(int depth){
		if (depth <= 4){
			if (Random.Int(100) == 0) return new SoulPactRoom();
			return null;
		} else {
			int pactChance = Dungeon.LimitedDrops.EXPANDED_PACT_CHANCE.count;
			if (Random.Int(100) + 1 <= pactChance){
				addPactChance(-CHANCE_REDUCTION);
				return new SoulPactRoom();
			}
			return null;
		}
	}

	public static void addPactChance(int value){
		Dungeon.LimitedDrops.EXPANDED_PACT_CHANCE.count = Math.max(0, Dungeon.LimitedDrops.EXPANDED_PACT_CHANCE.count + value);
	}
}
