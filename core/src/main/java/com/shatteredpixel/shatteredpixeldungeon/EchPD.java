/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EchChampions;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EchPossessed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EchNightmare;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

//Ech PD (TrashboxBobylev, key ech). The mod is a harder Shattered 0.9.3 with most of its changes
//made right inside Shattered's classes. The parts that stand on their own are kept here as
//game modes that are off unless picked. Its abyssal nightmare is EchNightmare.
public class EchPD {

	public static final String MOD = "Ech Pixel Dungeon";

	//champions spawn far more often, stack on top of each other from floor 7, are tougher,
	//and six more kinds join Shattered's six
	public static final String CHAMPIONS = "ech_champions";
	//one monster in 60 is possessed, burns out, and an abyssal nightmare climbs out of it
	public static final String POSSESSED = "ech_possessed";
	//the mod's harsher rules, see the mode text
	public static final String HARD = "ech_hard";

	public static void register(){
		GameModes.register(CHAMPIONS, MOD, 1, null);
		GameModes.register(POSSESSED, MOD, 1, null);
		GameModes.register(HARD, MOD, 1, null);
	}

	private static boolean on( String id ){
		return GameModes.on(id) && !ModsUnlock.locked();
	}

	//called at the top of ChampionEnemy.rollForChampion. True means the Ech roll replaced Shattered's.
	public static boolean rollForChampion( Mob m ){
		boolean boss = m.properties().contains(Char.Property.BOSS) || m.properties().contains(Char.Property.MINIBOSS);

		if (on(HARD) && !boss && !(m instanceof EchNightmare)) {
			m.HP = m.HT = m.HT * 2;
		}

		if (on(POSSESSED) && !boss && !(m instanceof EchNightmare) && Random.Int(60) == 0) {
			Buff.affect(m, EchPossessed.class);
			Buff.affect(m, Adrenaline.class, Adrenaline.DURATION * 30);
			m.EXP = 0;
		}

		if (!on(CHAMPIONS)) return false;

		//one monster in 4 is a champion, one in 3 below floor 10, one in 2 below 15, all below 20
		int every = 4;
		if (Dungeon.depth > 10) every--;
		if (Dungeon.depth > 15) every--;
		if (Dungeon.depth > 20) every--;
		if (Random.Int(every) != 0) return true;

		//from floor 7 each champion has an even chance of stacking one more kind, and so on
		int stacks = 0;
		do {
			Buff.affect(m, randomChampion());
			stacks++;
		} while (Dungeon.depth > 6 && stacks < 6 && Random.Int(2) == 0);

		if (!boss) m.HP = m.HT = Math.round(m.HT * (1.5f + Dungeon.depth / 15));
		m.EXP = Math.round(m.EXP * 1.4f);
		if (m.state != m.PASSIVE) m.state = m.WANDERING;
		return true;
	}

	private static Class<? extends ChampionEnemy> randomChampion(){
		switch (Random.Int(12)){
			case 0: default: return ChampionEnemy.Blazing.class;
			case 1:  return ChampionEnemy.Projecting.class;
			case 2:  return ChampionEnemy.AntiMagic.class;
			case 3:  return ChampionEnemy.Giant.class;
			case 4:  return ChampionEnemy.Blessed.class;
			case 5:  return ChampionEnemy.Growing.class;
			case 6:  return EchChampions.Cursed.class;
			case 7:  return EchChampions.Splintering.class;
			case 8:  return EchChampions.Stone.class;
			case 9:  return EchChampions.Flowing.class;
			case 10: return EchChampions.Voodoo.class;
			case 11: return EchChampions.Explosive.class;
		}
	}

	//Char.speed, a flowing champion crosses water without spending time
	public static float speedFactor( Char ch ){
		if (Dungeon.level != null && ch.pos >= 0 && ch.pos < Dungeon.level.length()
				&& Dungeon.level.water[ch.pos] && ch.buff(EchChampions.Flowing.class) != null){
			return 10f;
		}
		return 1f;
	}

	//Mob.die
	public static void onMobDie( Mob m ){
		EchPossessed.onDeath(m);
	}

	//Hero.damage, the hero takes 85% more damage, and 38.75% more from debuffs and other lingering harm
	public static int heroDamage( Hero hero, int dmg, Object src ){
		if (!on(HARD) || dmg <= 0) return dmg;
		return Math.round(dmg * (src instanceof Buff ? 1.3875f : 1.85f));
	}

	//Char.attack, monsters hit harder by up to half the experience they give
	public static float attackDamage( Char attacker, Char enemy, float dmg ){
		if (!on(HARD) || !(attacker instanceof Mob) || enemy != Dungeon.hero) return dmg;
		int exp = Math.max(0, ((Mob) attacker).EXP);
		return dmg + Random.Int(exp / 2 + 1);
	}

	//Mob.damage, a surprise attack deals double damage
	public static int mobDamage( Mob m, int dmg, Object src ){
		if (on(HARD) && src instanceof Char && m.surprisedBy((Char) src, false)) return dmg * 2;
		return dmg;
	}

	//Mob.rollToDropLoot, one kill in four drops a random item
	public static void extraLoot( Mob m ){
		if (!on(HARD) || Dungeon.level == null || Random.Float() >= 0.25f) return;
		Item loot = Generator.random();
		if (loot != null) Dungeon.level.drop(loot, m.pos).sprite.drop();
	}
}
