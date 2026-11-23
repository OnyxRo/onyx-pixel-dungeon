/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
 *
 * Hollow Dungeon
 * Copyright (C) 2020-2021 Pierre Schrodinger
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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//Cornifer's map. In the mod it marked every Hallownest location as mapped.
//Here it is used up on pickup and gives the hero a lasting buff that draws the layout
//of every Hollow world floor the hero is on, now and later in the run.
public class FCMap extends Item {

	{
		image = ItemSpriteSheet.MAP;
		stackable = true;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		Buff.affect( hero, Mapped.class );
		Mapped.mapFloor( Dungeon.level );
		GLog.p( Messages.get( FCMap.class, "added" ) );
		GameScene.pickUp( this, pos );
		hero.spendAndNext( pickupDelay() );
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	public static class Mapped extends Buff {

		{
			revivePersists = true;
		}

		private int lastDepth = -1;
		private int lastBranch = -1;

		@Override
		public boolean act() {
			if (Dungeon.level != null && (Dungeon.depth != lastDepth || Dungeon.branch != lastBranch)) {
				lastDepth = Dungeon.depth;
				lastBranch = Dungeon.branch;
				mapFloor( Dungeon.level );
			}
			spend( TICK );
			return true;
		}

		//marks the layout of a Hollow world floor as known, like a magic mapping without the secrets
		public static void mapFloor( Level level ) {
			if (level == null || !"hollow".equals( WorldShuffle.modKey( level ) )) return;
			for (int i = 0; i < level.length(); i++) {
				if (level.discoverable[i]) level.mapped[i] = true;
			}
			GameScene.updateFog();
		}

		private static final String DEPTH = "depth";
		private static final String BRANCH = "branch";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( DEPTH, lastDepth );
			bundle.put( BRANCH, lastBranch );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			lastDepth = bundle.getInt( DEPTH );
			lastBranch = bundle.getInt( BRANCH );
		}
	}
}
