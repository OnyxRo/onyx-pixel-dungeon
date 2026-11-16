/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseSubclass;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

import java.util.ArrayList;

public class TengusMask extends Item {
	
	private static final String AC_WEAR	= "WEAR";
	
	{
		stackable = false;
		image = ItemSpriteSheet.MASK;

		defaultAction = AC_WEAR;

		unique = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_WEAR );
		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_WEAR )) {
			
			curUser = hero;

			//Transformation PD, the Freeman takes no subclass from the mask, it gives him a scroll of metamorphosis
			if (hero.heroClass == com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.FREEMAN){
				detach( hero.belongings.backpack );
				Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis(), hero.pos).sprite.drop();
				hero.subClass = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.FREEMAN;
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.initSubclassTalents(hero);
				hero.spend( com.shatteredpixel.shatteredpixeldungeon.actors.Actor.TICK );
				hero.busy();
				hero.sprite.operate( hero.pos );
				GLog.p( Messages.get(this, "used") );
				return;
			}

			GameScene.show( new WndChooseSubclass( this, hero ) );
			
		}
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		Badges.validateMastery();
		return super.doPickUp( hero, pos );
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	public void choose( HeroSubClass way ) {
		
		detach( curUser.belongings.backpack );
		Catalog.countUse( getClass() );
		
		curUser.spend( Actor.TICK );
		curUser.busy();
		
		curUser.subClass = way;
		com.shatteredpixel.shatteredpixeldungeon.TooCruel.subclassPicked(curUser); //toocruel, Multiclassing
		Talent.initSubclassTalents(curUser);
		com.shatteredpixel.shatteredpixeldungeon.items.artifacts.GnosisEye.giveTraveler(curUser, way); //ringed

		//summoning, each Conjurer subclass from Summoning PD brings five spells
		com.shatteredpixel.shatteredpixeldungeon.items.magic.ConjurerSpell.giveSubclassSpells(curUser);

		com.shatteredpixel.shatteredpixeldungeon.actors.hero.HackerHero.onSubclassChosen(curUser, way); //ringed, the Architect
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.AddedDM.onSubClassChosen(curUser, way); //added, the Tracer gets his teleport
		if (way == HeroSubClass.ASSASSIN && curUser.invisible > 0){
			Buff.affect(curUser, Preparation.class);
		}
		com.shatteredpixel.shatteredpixeldungeon.RBAHooks.onSubclassChosen(curUser, way); //rebluearchive
		
		//Transformation PD, the Friar's two subclasses
		curUser.ensureSubclassBuffs();
		if ((way == HeroSubClass.RUNEMAGE || way == HeroSubClass.COMBATMASTER)
				&& curUser.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing.class) == null) {
			com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing king = new com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing();
			king.identify();
			if (!king.collect(curUser.belongings.backpack)) Dungeon.level.drop(king, curUser.pos).sprite.drop();
		}
		if (way == HeroSubClass.TATTEKI_NINJA && curUser.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki.class) == null) {
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki t = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki();
			t.identify();
			if (!t.collect(curUser.belongings.backpack)) Dungeon.level.drop(t, curUser.pos).sprite.drop();
		}
		if (way == HeroSubClass.PIOUS) {
			if (curUser.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger.class) == null){
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger dagger = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger();
				dagger.identify();
				if (!dagger.collect(curUser.belongings.backpack)){
					Dungeon.level.drop(dagger, curUser.pos).sprite.drop();
				} else {
					dagger.resetRitual(curUser);
				}
			}
		}
		if (way == HeroSubClass.ALCHEMIST && curUser.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun.class) == null) {
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun gun = new com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun();
			gun.identify();
			if (!gun.collect(curUser.belongings.backpack)) Dungeon.level.drop(gun, curUser.pos).sprite.drop();
		}

		curUser.sprite.operate( curUser.pos );
		Sample.INSTANCE.play( Assets.Sounds.MASTERY );
		
		Emitter e = curUser.sprite.centerEmitter();
		e.pos(e.x-2, e.y-6, 4, 4);
		e.start(Speck.factory(Speck.MASK), 0.05f, 20);
		GLog.p( Messages.get(this, "used"));
		
	}
}
