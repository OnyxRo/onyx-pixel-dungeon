/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
 *
 * Lustrous Pixel Dungeon
 * Copyright (C) 2018-2019 Zrp200
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashSet;

//Lustrous PD's armageddon trap. Calls seven more monsters, throws everyone onto grass,
//floods the floor with regrowth and lights it in several places away from the hero.
public class ArmageddonTrap extends Trap {

	{
		color = ORANGE;
		shape = LARGE_DOT;
		canBeHidden = false;
	}

	private static boolean fertile( Level level, int cell ) {
		if (cell < 0 || cell >= level.length()) return false;
		int t = level.map[cell];
		return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.HIGH_GRASS
				|| t == Terrain.FURROWED_GRASS || t == Terrain.GRASS || t == Terrain.EMBERS;
	}

	@Override
	public void activate() {
		Level level = Dungeon.level;

		for (int i = 0; i < 7; i++) { //seven mobs, one for each of the seven hells
			Mob mob = level.createMob();
			if (mob == null) break;
			int cell = level.randomRespawnCell( mob );
			if (cell == -1) break;
			mob.pos = cell;
			GameScene.add( mob, 2 );
		}

		HashSet<Char> chars = new HashSet<>( level.mobs );
		chars.add( Dungeon.hero );

		//place every character on a flammable tile
		for (Char ch : chars) {
			if (ch instanceof Mob && ((Mob) ch).state == ((Mob) ch).PASSIVE
					|| ch.properties().contains( Char.Property.IMMOVABLE )) {
				continue;
			}
			int tries = 0, heroTries = 0;
			int respawn;
			boolean illegal;
			do {
				illegal = false;
				respawn = level.randomRespawnCell( ch );
				if (respawn == -1) break;
				for (int dir : PathFinder.NEIGHBOURS8) {
					Char other = Actor.findChar( respawn + dir );
					if (other != null && other != ch) {
						illegal = true;
						break;
					}
					if (ch instanceof Hero && !fertile( level, respawn + dir ) && heroTries++ < 200) {
						illegal = true;
						break;
					}
				}
			} while ((illegal || !fertile( level, respawn )) && tries++ < 300);
			if (respawn != -1 && respawn != ch.pos) {
				ScrollOfTeleportation.appear( ch, respawn );
			}
		}

		//flood the floor with grass
		for (int i = 0; i < level.length(); i++) {
			GameScene.add( Blob.seed( i, 30, Regrowth.class ) );
		}
		Blob regrowth = level.blobs.get( Regrowth.class );
		if (regrowth != null) regrowth.act(); //get the grass up now

		//light it up, away from the hero
		int fire = 0, tries = 0;
		boolean[] open = BArray.not( level.solid, null );
		do {
			int seed = level.randomDestination( null );
			if (seed == -1) break;
			PathFinder.buildDistanceMap( seed, open, 2 );
			boolean nearHero = false;
			for (int i = 0; i < PathFinder.distance.length; i++) {
				if (PathFinder.distance[i] < Integer.MAX_VALUE && Actor.findChar( i ) instanceof Hero) {
					nearHero = true;
					break;
				}
			}
			if (nearHero) continue;
			GameScene.add( Blob.seed( seed, 4, Fire.class ) );
			fire++;
		} while ((fire < 3 || Random.Int( 3 ) != 0) && tries++ < 200);

		GLog.w( Messages.get( CursedWand.class, "fire" ) );
		Sample.INSTANCE.play( Assets.Sounds.BURNING );

		//acts like a warping trap for the look of it
		BArray.setFalse( level.visited );
		BArray.setFalse( level.mapped );
		GameScene.updateFog();
		Dungeon.observe();

		GameScene.flash( 0xFF4400 );
		if (Dungeon.hero.sprite != null) {
			new Flare( 8, 32 ).color( 0xFFFF66, true ).show( Dungeon.hero.sprite, 1f );
		}
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
	}
}
