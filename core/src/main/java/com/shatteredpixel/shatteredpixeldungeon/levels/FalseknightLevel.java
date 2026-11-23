/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * Hollow Dungeon
 * Copyright (C) 2020-2021 Pavel Provotorov
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FalseKnight1;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Vengefly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WanderingHusk;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/**
 * hollow, Hollow Dungeon's False Knight arena, a floor 5 boss variant after a Hollow world.
 * The mod also kept a Shade with the hero's lost Geo here (bossShadeGeo), that death mechanic is left out.
 */
public class FalseknightLevel extends Level {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	public enum State {
		START,
		FIGHT,
		BREAK,
		WON
	}

	private State state = State.START;
	public State state(){
		return state;
	}

	private static final String STATE = "state";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put( STATE, state );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		state = bundle.getEnum( STATE, State.class );
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_hollowsewers.png";
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

	@Override
	protected boolean build() {
		setSize(20, 20);
		state = State.START;
		map = MAP_PASS.clone();

		buildFlagMaps();
		cleanWalls();

		entrance = 42;
		exit = 357;
		return true;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell(ch);
		if (ch == Dungeon.hero && state == State.START
				&& cellToPoint(ch.pos).y + cellToPoint(ch.pos).x > 23) {
			progress();
		}
	}

	public void progress(){
		if (state == State.START) {
			//the fight begins, the doors lock and the False Knight lands in the middle of the room
			seal();
			for (int cell : DOORS) {
				set(cell, Terrain.LOCKED_DOOR);
				GameScene.updateMap(cell);
			}
			FalseKnight1 fk1 = new FalseKnight1();
			fk1.state = fk1.HUNTING;
			fk1.pos = 189;
			GameScene.add(fk1);
			fk1.notice();
			for (Mob mob : mobs.toArray( new Mob[0] )) {
				if (mob instanceof WanderingHusk || mob instanceof Vengefly) {
					mob.damage(mob.HP, this);
				}
			}
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					playBossMusic();
				}
			});
			state = State.FIGHT;
		} else if (state == State.FIGHT) {
			set(314, Terrain.SECRET_DOOR);
			state = State.BREAK;
		} else {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Music.INSTANCE.end();
				}
			});
			state = State.WON;
		}
	}

	private static final int[] DOORS = { 50, 182, 256, 332 };

	@Override
	public void unseal() {
		super.unseal();
		for (int cell : DOORS) {
			set(cell, Terrain.DOOR);
			GameScene.updateMap(cell);
		}
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		WanderingHusk husk1 = new WanderingHusk();
		husk1.pos = 12 * 20 + 7;
		mobs.add(husk1);
		WanderingHusk husk2 = new WanderingHusk();
		husk2.pos = 7 * 20 + 12;
		mobs.add(husk2);
		Vengefly fly1 = new Vengefly();
		fly1.pos = 6 * 20 + 8;
		mobs.add(fly1);
		Vengefly fly2 = new Vengefly();
		fly2.pos = 14 * 20 + 11;
		mobs.add(fly2);
	}

	public Actor respawner() {
		return null;
	}

	@Override
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance - width();
	}

	private static final int W = Terrain.WALL;
	private static final int D = Terrain.DOOR;
	private static final int e = Terrain.EMPTY;
	private static final int Q = Terrain.EXIT;
	private static final int E = Terrain.ENTRANCE;

	private static final int[] MAP_PASS =
	{       W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
			W, e, e, e, W, W, e, e, e, e, e, W, W, W, W, W, W, W, W, W,
			W, e, E, e, e, e, e, W, W, W, D, W, W, W, W, W, W, W, W, W,
			W, e, e, e, W, W, W, W, W, e, e, W, W, W, W, W, W, W, W, W,
			W, e, W, W, W, W, W, e, e, e, e, e, e, W, W, W, W, W, W, W,
			W, e, W, W, W, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W,
			W, e, W, W, W, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W,
			W, e, W, W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
			W, e, W, W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
			W, e, D, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W,
			W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W,
			W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
			W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, D, e, W, W,
			W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, W, W, e, W, W,
			W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, W, W, e, W, W,
			W, W, W, W, W, W, W, e, e, e, e, e, e, W, W, W, W, e, W, W,
			W, W, W, W, W, W, W, W, W, e, e, W, D, W, e, W, e, e, e, W,
			W, W, W, W, W, W, W, W, W, W, W, W, e, e, e, W, e, Q, e, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, e, e, e, e, e, W,
			W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W
	};
}
