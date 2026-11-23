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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.FCMap;
import com.shatteredpixel.shatteredpixeldungeon.items.Geo;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CorniferSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

//Hollow Dungeon's mapmaker. He sits by the entrance of Forgotten Crossroads floors
//and sells his map for 100 Geo. The map draws the layout of every Hollow floor after it.
public class Cornifer extends NPC {

	public static final int PRICE = 100;

	{
		spriteClass = CorniferSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	private boolean talked = false;

	private static final String TALKED    = "talked";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TALKED, talked );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		talked = bundle.getBoolean( TALKED );
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	//puts Cornifer on a free cell beside the level's entrance, used by the Crossroads floors
	public static void place( Level level ) {
		int entrance = level.entrance();
		if (entrance < 0) return;
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = entrance + n;
			if (cell < 0 || cell >= level.length()) continue;
			if (level.passable[cell] && !level.solid[cell] && level.findMob( cell ) == null
					&& level.heaps.get( cell ) == null && level.traps.get( cell ) == null) {
				Cornifer c = new Cornifer();
				c.pos = cell;
				level.mobs.add( c );
				return;
			}
		}
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero) {
			return true;
		}

		final boolean bought = Dungeon.hero.buff( FCMap.Mapped.class ) != null;
		final boolean first = !talked;
		talked = true;

		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				if (bought) {
					GameScene.show( new WndQuest( Cornifer.this, Messages.get( Cornifer.class, "bought" ) ) );
				} else if (first) {
					GameScene.show( new WndQuest( Cornifer.this, Messages.get( Cornifer.class, "intro_1" ) ) {
						@Override
						public void hide() {
							super.hide();
							GameScene.show( new WndMapTrade( Cornifer.this, Messages.get( Cornifer.class, "deal" ) ) );
						}
					} );
				} else {
					GameScene.show( new WndMapTrade( Cornifer.this, Messages.get( Cornifer.class, "changed" ) ) );
				}
			}
		} );
		return true;
	}

	//the mod's WndQuestTrade, cut down to the one trade it was used for
	public static class WndMapTrade extends Window {

		private static final float GAP = 2;
		private static final int BTN_HEIGHT = 16;
		private static final int WIDTH_MIN = 120;
		private static final int WIDTH_MAX = 220;

		public WndMapTrade( final Cornifer cornifer, String text ) {
			super();

			FCMap map = new FCMap();
			IconTitle title = new IconTitle( new ItemSprite( map ), Messages.titleCase( cornifer.name() ) );
			RenderedTextBlock info = PixelScene.renderTextBlock( text + "\n\n"
					+ Messages.get( Cornifer.class, "carried", Geo.carried( Dungeon.hero ) ), 6 );

			int width = WIDTH_MIN;
			info.maxWidth( width );
			while (PixelScene.landscape() && info.height() > 100 && width < WIDTH_MAX) {
				width += 20;
				info.maxWidth( width );
			}
			title.setRect( 0, 0, width, 0 );
			add( title );
			info.setPos( title.left(), title.bottom() + GAP );
			add( info );

			RedButton btnBuy = new RedButton( Messages.get( Cornifer.class, "buy", PRICE ) ) {
				@Override
				protected void onClick() {
					hide();
					if (Geo.spend( Dungeon.hero, PRICE )) {
						new FCMap().doPickUp( Dungeon.hero, Dungeon.hero.pos );
					}
				}
			};
			btnBuy.setRect( 0, info.bottom() + GAP * 2, width, BTN_HEIGHT );
			btnBuy.enable( Geo.carried( Dungeon.hero ) >= PRICE );
			add( btnBuy );

			resize( width, (int) btnBuy.bottom() );
		}
	}
}
