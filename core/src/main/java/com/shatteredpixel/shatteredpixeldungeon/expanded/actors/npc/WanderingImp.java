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

package com.shatteredpixel.shatteredpixeldungeon.expanded.actors.npc;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.expanded.sprites.WanderingImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

//Expanded SPD, the Wanderer who trades items for soul in a soul pact room. Leaves once the next floor is made.
public class WanderingImp extends NPC {

	{
		spriteClass = WanderingImpSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	private boolean seenBefore = false;

	private static final String SEEN_BEFORE = "SEEN_BEFORE";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		seenBefore = bundle.getBoolean( SEEN_BEFORE );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put( SEEN_BEFORE, seenBefore );
	}

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.WANDERING_IMP;
	}

	@Override
	public void destroy() {
		super.destroy();
		if (Dungeon.level == null) return;
		for (Heap heap: Dungeon.level.heaps.valueList()) {
			if (heap.type == Heap.Type.FOR_SOUL_SALE) {
				if (heap.size() == 1) {
					heap.destroy();
				} else {
					heap.items.remove(heap.size()-1);
					heap.type = Heap.Type.HEAP;
				}
			}
		}
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero != null && Dungeon.levelHasBeenGenerated(Dungeon.depth + 1, Dungeon.branch)) {
			destroy();
			if (sprite != null) sprite.die();
			return true;
		}
		if (!seenBefore && Dungeon.level.heroFOV[pos] && Dungeon.hero != null) {
			yell(Messages.get(this, "yell", Messages.titleCase(Dungeon.hero.name())));
			seenBefore = true;
			if (sprite != null) sprite.turnTo( pos, Dungeon.hero.pos );
		}
		return super.act();
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//immune
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero) return true;
		final String text = Messages.get(this, "interact");
		Game.runOnRenderThread(() -> GameScene.show( new WndQuest( WanderingImp.this, text )));
		return true;
	}
}
