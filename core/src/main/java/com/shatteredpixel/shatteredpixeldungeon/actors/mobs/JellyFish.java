/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2019 Evan Debenham
 *
 * Powered Pixel Dungeon
 * Copyright (C) 2019-2020 Smujb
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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Powered PD. A water monster like the piranha that zaps from up to four tiles away.
//Its shock hits harder on anyone standing in water. Comes in blue, purple and green.
public class JellyFish extends Piranha {

	private static final String COLOUR = "colour";
	private static final int RANGE = 4;

	private int colour;

	{
		spriteClass = Sprite.class;
		immunities.add( Burning.class );
		immunities.add( Vertigo.class );
		properties.add( Property.ELECTRIC );
		loot = null;
		lootChance = 0;
	}

	public JellyFish(){
		super();
		colour = Random.Int( 3 );
		//the mod gave half a normal monster's health and one and a half times its damage
		HP = HT = 8 + Dungeon.depth * 4;
		defenseSkill = 5 + Dungeon.depth * 4;
	}

	@Override
	public int damageRoll() {
		return Math.round( super.damageRoll() * (0.5f + Math.max( 0, Dungeon.depth - 15 ) * 0.05f) );
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )) return super.canAttack( enemy );
		return Dungeon.level.distance( pos, enemy.pos ) <= RANGE
				&& new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT ).collisionPos == enemy.pos;
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		if (sprite != null && sprite.parent != null && !Dungeon.level.adjacent( pos, enemy.pos )) {
			sprite.parent.add( new Lightning( pos, enemy.pos, null ) );
			if (enemy.sprite != null) enemy.sprite.emitter().burst( SparkParticle.FACTORY, 4 );
		}
		//shock, stronger on someone standing in water
		if (Dungeon.level.water[enemy.pos] && !enemy.flying) {
			damage = Math.round( damage * 1.5f );
		}
		return super.attackProc( enemy, damage );
	}

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( COLOUR, colour );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		colour = bundle.getInt( COLOUR );
	}

	public static class Sprite extends MobSprite {

		//row offsets on the sheet, blue, purple, green
		private static final int[] SHIFT = { 0, 16, 32 };

		public Sprite(){
			super();
			renderShadow = false;
			perspectiveRaise = 0.2f;
			setColour( 0 );
		}

		private void setColour( int colour ){
			int shift = SHIFT[Math.max( 0, Math.min( 2, colour ) )];
			texture( Assets.Sprites.POWERED_JELLYFISH );
			TextureFilm frames = new TextureFilm( texture, 16, 16 );

			idle = new Animation( 1, true );
			idle.frames( frames, shift, shift + 1 );

			run = new Animation( 10, true );
			run.frames( frames, shift, shift + 1 );

			attack = new Animation( 14, false );
			attack.frames( frames, shift + 3, shift + 4, shift + 5, shift + 6, shift + 7 );

			zap = attack.clone();

			die = new Animation( 4, false );
			die.frames( frames, shift + 8, shift + 9, shift + 10, shift + 11 );

			play( idle );
		}

		@Override
		public void link( Char ch ){
			super.link( ch );
			renderShadow = false;
			if (ch instanceof JellyFish) setColour( ((JellyFish) ch).colour );
		}

		@Override
		public void onComplete( Animation anim ){
			super.onComplete( anim );
			if (anim == attack && ch != null) {
				GameScene.ripple( ch.pos );
			}
		}
	}
}
