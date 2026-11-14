/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArchitectMapping;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hacked;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Overclock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.PortableTerminal;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HologramDagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedList;

//ringed, Ringed PD's Hacker. The starting kit and every talent hook the mod put in Shattered's own
//classes, so each hook there is one line. Hacks, heat and the terminal are in PortableTerminal and Hacked.
public class HackerHero {

	public static boolean isHacker( Hero hero ){
		return hero != null && hero.heroClass == HeroClass.HACKER;
	}

	public static void init( Hero hero ){
		(hero.belongings.weapon = new HologramDagger()).identify();
		hero.belongings.weapon.activate(hero);
		PortableTerminal terminal = new PortableTerminal();
		terminal.identify().collect();
		(hero.belongings.ring = new RingOfEvasion()).identify().level(1);
		hero.belongings.ring.activate(hero);
		Dungeon.quickslot.setSlot(0, terminal);
		new ScrollOfIdentify().identify();
		new PotionOfExperience().identify();
		new ScrollOfTransmutation().identify();
		new ScrollOfUpgrade().identify();
	}

	//start of the hero's attack proc. Co-op hacks, overclock heat, Armor Pierce, and Zero Day for other heroes
	public static int attackProc( Hero hero, Char enemy, int dmg ){
		if (enemy.alignment != Char.Alignment.ENEMY || !enemy.isAlive()) return dmg;
		KindOfWeapon atkWep = hero.belongings.attackingWeapon();
		boolean melee = atkWep == null || atkWep instanceof MeleeWeapon;
		if (isHacker(hero)){
			//the Trojan Master deals no physical damage, it all turns into co-op hack stacks, even when overheated
			boolean trojanMaster = hero.subClass == HeroSubClass.TROJAN_MASTER;
			int layers = PortableTerminal.coopHackLayers(hero) + (trojanMaster ? dmg : 0);
			PortableTerminal.hackTarget(hero, enemy, layers, PortableTerminal.COOP_HACK_HEAT, trojanMaster);
			if (trojanMaster) dmg = 0;

			if (hero.buff(Overclock.class) != null){
				PortableTerminal terminal = hero.belongings.getItem(PortableTerminal.class);
				if (terminal != null) terminal.addHeat(hero.pointsInTalent(Talent.OVERCLOCKING) >= 2 ? 15f : 20f, false);
			}

			if (!trojanMaster && melee && hero.hasTalent(Talent.ARMOR_PIERCE) && enemy.buff(Hacked.class) != null){
				dmg += hero.pointsInTalent(Talent.ARMOR_PIERCE) == 1 ? Random.Int(2) : 1;
			}
		} else if (hero.hasTalent(Talent.ZERO_DAY) && melee){
			int layers = 0;
			switch (hero.pointsInTalent(Talent.ZERO_DAY)){
				case 1: if (Random.Int(2) == 0) layers = 1; break;
				case 2: layers = 1; break;
				case 3: layers = 2; break;
			}
			if (layers > 0) PortableTerminal.hackTarget(hero, enemy, layers);
		}
		return dmg;
	}

	//Botnet, an ally's physical hit can start a co-op hack. Other heroes with the talent get 0 to n bonus damage
	public static int allyHit( Char attacker, Char enemy, int effectiveDamage ){
		Hero hero = Dungeon.hero;
		if (hero == null || attacker == hero || effectiveDamage < 0) return effectiveDamage;
		if (attacker.alignment != Char.Alignment.ALLY || enemy.alignment != Char.Alignment.ENEMY) return effectiveDamage;
		if (!hero.hasTalent(Talent.BOTNET)) return effectiveDamage;
		if (isHacker(hero)){
			if (Random.Int(10) < hero.pointsInTalent(Talent.BOTNET)){
				PortableTerminal.hackTarget(hero, enemy, PortableTerminal.coopHackLayers(hero));
			}
		} else {
			effectiveDamage += Random.IntRange(0, hero.pointsInTalent(Talent.BOTNET));
		}
		return effectiveDamage;
	}

	//Overclock, twice the accuracy and three times the attack speed
	public static float accuracy( Char attacker ){
		return Overclock.grantsAccuracy(attacker) ? Overclock.ACC_MULTIPLIER : 1f;
	}

	public static float attackDelay( Hero hero, float delay ){
		return Overclock.grantsSpeed(hero) ? delay / Overclock.DELAY_DIVISOR : delay;
	}

	//Reverse Proxy, less damage from hacked enemies
	public static int reverseProxy( Hero hero, Char enemy, int damage ){
		if (damage > 0 && enemy != null && hero.hasTalent(Talent.REVERSE_PROXY) && enemy.buff(Hacked.class) != null){
			damage -= hero.pointsInTalent(Talent.REVERSE_PROXY) == 1 ? Random.Int(2) : 1;
			if (damage < 0) damage = 0;
		}
		return damage;
	}

	//Liquid Cooling, a drunk potion cools the terminal. Liquid flame does not count
	public static void onPotionDrunk( Hero hero, Potion potion ){
		if (hero == null || !hero.hasTalent(Talent.LIQUID_COOLING) || potion instanceof PotionOfLiquidFlame) return;
		PortableTerminal terminal = hero.belongings.getItem(PortableTerminal.class);
		if (terminal != null) terminal.liquidCool(0.10f * hero.pointsInTalent(Talent.LIQUID_COOLING));
	}

	//frozen carpaccio cools the terminal a little
	public static void onFrozenFood( Hero hero ){
		PortableTerminal terminal = hero.belongings.getItem(PortableTerminal.class);
		if (terminal != null) terminal.extraCool(PortableTerminal.FROZEN_FOOD_TARGET, PortableTerminal.FROZEN_FOOD_RATE);
	}

	//Holo Rations, eating takes one turn
	public static boolean quickMeal( Hero hero ){
		return hero != null && hero.hasTalent(Talent.HOLO_RATIONS);
	}

	//a mob died. Device Discovery and Holo Rations
	public static void onMobDied( Mob mob, Object cause ){
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null) return;
		if (hero.hasTalent(Talent.DEVICE_DISCOVERY)
				&& (cause == hero || cause instanceof Weapon || cause instanceof Weapon.Enchantment || cause instanceof Hacked)
				&& Random.Float() < 0.15f * hero.pointsInTalent(Talent.DEVICE_DISCOVERY)){
			ArrayList<Mob> candidates = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs){
				if (m != mob && m.isAlive() && m.alignment == Char.Alignment.ENEMY) candidates.add(m);
			}
			if (!candidates.isEmpty()){
				Mob found = Random.element(candidates);
				Buff.append(hero, TalismanOfForesight.CharAwareness.class, 10f).charID = found.id();
				GLog.i(Messages.get(Talent.class, "device_discovery.proc"));
			}
		}
		Hacked hacked = mob.buff(Hacked.class);
		if (isHacker(hero) && hacked != null && hero.hasTalent(Talent.HOLO_RATIONS)){
			int satiety = (int)Math.floor(hacked.layers * 0.10f * hero.pointsInTalent(Talent.HOLO_RATIONS));
			if (satiety > 0 && hero.buff(Hunger.class) != null) hero.buff(Hunger.class).satisfy(satiety);
		}
	}

	//an enemy turned ally loses its hacks and heals by as many stacks
	public static void onTurnedAlly( Char target ){
		Hacked hacked = target.buff(Hacked.class);
		if (hacked != null){
			int layers = hacked.layers;
			hacked.detach();
			target.HP = Math.min(target.HT, target.HP + layers);
		}
	}

	//picking the Architect starts the ring mapping
	public static void onSubclassChosen( Hero hero, HeroSubClass way ){
		if (way == HeroSubClass.ARCHITECT) Buff.affect(hero, ArchitectMapping.class);
	}

	//Memory Recycling. The mod refunded energy when alchemy broke down a ring of +4 or more. That recipe
	//is not here, so transmuting such a ring gives the energy back instead
	public static void onTransmuted( Item item ){
		Hero hero = Dungeon.hero;
		if (hero == null || hero.subClass != HeroSubClass.ARCHITECT || !hero.hasTalent(Talent.MEMORY_RECYCLING)) return;
		if (!(item instanceof Ring) || item.level() < 4) return;
		int energy = hero.pointsInTalent(Talent.MEMORY_RECYCLING);
		Dungeon.energy += energy;
		GLog.p(Messages.get(Talent.class, "memory_recycling.refund", energy));
	}

	//Breadth-First Search. Returns the cells a search looks at, or null for the normal square
	public static ArrayList<Integer> searchCells( Hero hero, boolean foresight ){
		if (!isHacker(hero) || !hero.hasTalent(Talent.BFS_SEARCH) || foresight || hero.fieldOfView == null) return null;
		int steps = hero.pointsInTalent(Talent.BFS_SEARCH) == 1 ? 9 : 16;
		int bw = Dungeon.level.width();
		int rot = Random.Int(8);
		int[] bdx = {0, 1, 1, 1, 0, -1, -1, -1};
		int[] bdy = {-1, -1, 0, 1, 1, 1, 0, -1};
		boolean[] seen = new boolean[Dungeon.level.length()];
		LinkedList<Integer> queue = new LinkedList<>();
		queue.add(hero.pos);
		seen[hero.pos] = true;
		ArrayList<Integer> cells = new ArrayList<>();
		while (!queue.isEmpty() && cells.size() < steps){
			int cell = queue.poll();
			if (cell != hero.pos && searchable(cell)) cells.add(cell);
			for (int i = 0; i < 8; i++){
				int idx = (rot + i) % 8;
				int n = cell + bdx[idx] + bdy[idx] * bw;
				if (!Dungeon.level.insideMap(n) || seen[n]) continue;
				seen[n] = true;
				if (!hero.fieldOfView[n]) continue;
				if (Dungeon.level.passable[n]){
					queue.add(n);
				} else if (searchable(n) && cells.size() < steps){
					cells.add(n);
				}
			}
		}
		return cells;
	}

	private static boolean searchable( int cell ){
		switch (Dungeon.level.map[cell]){
			case Terrain.EMPTY: case Terrain.EMPTY_SP: case Terrain.EMPTY_DECO: case Terrain.CUSTOM_DECO_EMPTY:
			case Terrain.SECRET_TRAP: case Terrain.SECRET_DOOR:
				return true;
			default:
				return false;
		}
	}
}
