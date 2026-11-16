/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2018 Evan Debenham
 *
 * Torment Pixel Dungeon
 * Copyright (C) 2018 TrashboxBobylev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EarthImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Arrow;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Torment PD's bow. A melee weapon that also shoots arrows with the Shoot action.
//In the mod arrows were a counter kept in Dungeon. Here they are a normal stack of Arrow items in the
//backpack, so no core change is needed. Each bow brings a quiver of arrows the first time it is picked up,
//arrows that hit nothing land on the floor, and an arrow that hits has a fair chance to land under the target.
public class TormentBow extends MeleeWeapon {

	public static final String AC_SHOT = "SHOT";

	{
		defaultAction = AC_SHOT;
		usesTargeting = true;

		DLY = 1.5f; //0.66 speed
		ACC = 0.4f*rangedACC();
		tier = 1;
	}

	private boolean quiverGiven = false;

	//the Archer's starting bow, his 50 arrows are given apart
	public void markQuiverGiven(){
		quiverGiven = true;
	}

	public int minRanged(){
		return minRanged(buffedLvl());
	}

	public int minRanged(int lvl){
		return tier + lvl;
	}

	public float rangedACC(){
		return 1f;
	}

	public int maxRanged(){
		return maxRanged(buffedLvl());
	}

	public int maxRanged(int lvl){
		return 5*(tier+1) + //base
				lvl*(tier+1); //scaling
	}

	@Override
	public int min(int lvl){
		return (tier+1) + lvl;
	}

	@Override
	public int max(int lvl){
		return Math.round(maxRanged(lvl)*0.4f);
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		if (!quiverGiven){
			quiverGiven = true;
			Arrow quiver = new Arrow(Random.IntRange(20, 30));
			if (quiver.collect(hero.belongings.backpack)){
				GLog.i(Messages.get(TormentBow.class, "quiver", quiver.quantity()));
			}
		}
		return super.doPickUp(hero, pos);
	}

	public static int arrowsLeft(Hero hero){
		Arrow a = hero.belongings.getItem(Arrow.class);
		return a == null ? 0 : a.quantity();
	}

	@Override
	public String info() {
		String info = super.info();
		if (levelKnown) {
			info += "\n\n" + Messages.get(TormentBow.class, "ranged_known", augment.damageFactor(minRanged()), augment.damageFactor(maxRanged()));
		} else {
			info += "\n\n" + Messages.get(TormentBow.class, "ranged_unknown", minRanged(0), maxRanged(0));
		}
		if (Dungeon.hero != null) {
			info += " " + Messages.get(TormentBow.class, "arrows", arrowsLeft(Dungeon.hero));
		}
		return info;
	}

	protected int collisionProperties = Ballistica.PROJECTILE;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped(hero)) actions.add( AC_SHOT );
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_SHOT)) return Messages.get(TormentBow.class, "ac_shot");
		return super.actionName(action, hero);
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_SHOT )) {
			if (!isEquipped(hero)) {
				GLog.w(Messages.get(TormentBow.class, "not_equipped"));
				return;
			}
			if (arrowsLeft(hero) <= 0) {
				GLog.w(Messages.get(TormentBow.class, "no_arrows"));
				return;
			}
			curUser = hero;
			curItem = this;
			GameScene.selectCell( zapper );
		}
	}

	protected static CellSelector.Listener zapper = new CellSelector.Listener() {

		@Override
		public void onSelect( Integer target ) {
			if (target == null || !(curItem instanceof TormentBow)) return;
			final TormentBow curBow = (TormentBow) curItem;
			final Hero user = curUser;

			Arrow stack = user.belongings.getItem(Arrow.class);
			if (stack == null) return;

			final Ballistica shot = new Ballistica( user.pos, target, curBow.collisionProperties);
			final int cell = shot.collisionPos;

			if (target == user.pos || cell == user.pos) {
				GLog.i( Messages.get(Wand.class, "self_target") );
				return;
			}

			final Item arrow = stack.detach(user.belongings.backpack);
			user.sprite.zap(cell);
			//attempts to target the cell aimed at if something is there, otherwise targets the collision pos.
			if (Actor.findChar(target) != null)
				QuickSlotButton.target(Actor.findChar(target));
			else
				QuickSlotButton.target(Actor.findChar(cell));

			user.busy();

			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							arrow,
							new Callback() {
								@Override
								public void call() {
									Char ch = Actor.findChar(cell);
									boolean dropIt;
									if (ch != null && ch != user) {
										boolean hit = curBow.shoot(user, ch);
										Invisibility.dispel();
										dropIt = hit && Random.Int(2) == 0;
									} else {
										dropIt = true;
									}
									if (dropIt && arrow != null) {
										Heap heap = Dungeon.level.drop( arrow, cell );
										if (heap.sprite != null && !heap.isEmpty()) heap.sprite.drop( cell );
									}
									user.spendAndNext(curBow.augment.delayFactor(curBow.DLY));
								}
							});
		}

		@Override
		public String prompt() {
			return Messages.get(TormentBow.class, "prompt");
		}
	};

	public boolean shoot( Hero user, Char enemy ){
		if (enemy == null || !enemy.isAlive()) return false;

		boolean visibleFight = Dungeon.level.heroFOV[user.pos] || Dungeon.level.heroFOV[enemy.pos];

		if (hit( user, enemy )) {

			int dr = user.subClass == HeroSubClass.SNIPER ? 0 : enemy.drRoll();

			int dmg = augment.damageFactor(Random.NormalIntRange(minRanged(), maxRanged()));
			int effectiveDamage = Math.max( dmg - dr / 2, 1 );

			effectiveDamage = user.attackProc( enemy, effectiveDamage );
			effectiveDamage = enemy.defenseProc( user, effectiveDamage );
			if (visibleFight) {
				Sample.INSTANCE.play( Assets.Sounds.HIT, 1, 1, Random.Float( 0.8f, 1.25f ) );
			}
			//defence procs can kill the attacker or the target first
			if (!enemy.isAlive()){
				return true;
			}
			enemy.damage( effectiveDamage, this );
			if (user.buff(FireImbue.class) != null)
				user.buff(FireImbue.class).proc(enemy);
			if (user.buff(EarthImbue.class) != null)
				user.buff(EarthImbue.class).proc(enemy);
			if (enemy.sprite != null) {
				enemy.sprite.bloodBurstA( user.sprite.center(), effectiveDamage );
				enemy.sprite.flash();
			}
			return true;

		} else {

			if (visibleFight && enemy.sprite != null) {
				enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );
				Sample.INSTANCE.play(Assets.Sounds.MISS);
			}
			return false;
		}
	}

	public boolean hit( Hero user, Char defender ) {
		float acuRoll = Random.Float( user.attackSkill( defender )*2.5f );
		float defRoll = Random.Float( defender.defenseSkill( user ) );
		if (user.buff(Bless.class) != null) acuRoll *= 1.25f;
		if (defender.buff(Bless.class) != null) defRoll *= 1.25f;
		return acuRoll >= defRoll;
	}

	private static final String QUIVER = "quiver_given";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(QUIVER, quiverGiven);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		quiverGiven = bundle.getBoolean(QUIVER);
	}
}
