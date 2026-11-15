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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SpellWeave;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmorVariant;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfEmberBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ElementalSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//scorched, Scorched PD's Elementalist. Every place Shattered's own code calls into the hero is one line that lands here.
public class ScorchedElementalist {

	public static void init( Hero hero ){
		hero.STR = 8;

		ClothArmorVariant variant = new ClothArmorVariant();
		(hero.belongings.armor = variant).identify();

		new ScrollHolder().collect();
		new PotionBandolier().collect();
		Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		Dungeon.LimitedDrops.POTION_BANDOLIER.drop();

		ElementalSpell.ElementalSpellFire fire = new ElementalSpell.ElementalSpellFire();
		fire.collect(); Dungeon.quickslot.setSlot(0, fire);
		ElementalSpell.ElementalSpellIce ice = new ElementalSpell.ElementalSpellIce();
		ice.collect(); Dungeon.quickslot.setSlot(1, ice);
		ElementalSpell.ElementalSpellElec elec = new ElementalSpell.ElementalSpellElec();
		elec.collect(); Dungeon.quickslot.setSlot(2, elec);

		new ScrollOfTeleportation().identify();
		new PotionOfLevitation().identify();
	}

	private static boolean isElementalist( Hero hero ){
		return hero != null && hero.heroClass == HeroClass.SC_ELEMENTALIST;
	}

	//the mod's Invisibility.dispel_bendTime, everything but the time bubble from Bend Time
	public static void dispelBendTime(){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		for (Buff invis : hero.buffs( Invisibility.class )){
			invis.detach();
		}
		CloakOfShadows.cloakStealth cloakBuff = hero.buff( CloakOfShadows.cloakStealth.class );
		if (cloakBuff != null) cloakBuff.dispel();
		TimekeepersHourglass.timeFreeze timeFreeze = hero.buff( TimekeepersHourglass.timeFreeze.class );
		if (timeFreeze != null) timeFreeze.detach();
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.ELEMENT_OF_CHAOS && hero.pointsInTalent(Talent.ELEMENT_OF_CHAOS) == 1){
			ElementalSpell.ElementalSpellChaos chaos = new ElementalSpell.ElementalSpellChaos();
			if (chaos.doPickUp( hero )) {
				GLog.i( Messages.get(hero, "you_now_have", chaos.name() ));
			} else {
				Dungeon.level.drop( chaos, hero.pos ).sprite.drop();
			}
		}
	}

	public static void onFoodEaten( Hero hero ){
		if (hero.hasTalent(Talent.SHIELDING_MEAL)){
			//grants 5/8 shielding
			Buff.affect(hero, Barrier.class).setShield(2 + 3*hero.pointsInTalent(Talent.SHIELDING_MEAL));
		}
		if (hero.hasTalent(Talent.PENETRATING_MEAL)){
			//3/5 turns of magical sight
			Buff.affect(hero, MagicalSight.class, 1 + 2*hero.pointsInTalent(Talent.PENETRATING_MEAL));
			Dungeon.observe();
		}
	}

	//Elixir of Ember Blood, one strength while burning
	public static int strBonus( Hero hero ){
		if (hero.buff(ElixirOfEmberBlood.EmberBlood.class) != null && hero.buff(Burning.class) != null) return 1;
		return 0;
	}

	//the Binder's ice focus adds armor
	public static int drBonus( Hero hero ){
		ElementalSpell.IceFocus focus = hero.buff(ElementalSpell.IceFocus.class);
		if (hero.subClass == HeroSubClass.BINDER && focus != null){
			return Random.NormalIntRange(focus.DRMin(), focus.DRMax());
		}
		return 0;
	}

	public static int damageTaken( Hero hero, int dmg, Object src ){
		ElementalSpell.IceFocus focus = hero.buff(ElementalSpell.IceFocus.class);
		if (hero.subClass == HeroSubClass.BINDER && focus != null) {
			if (hero.pointsInTalent(Talent.WALKING_GLACIER) == 3
					&& src != null && AntiMagic.RESISTS.contains(src.getClass())){
				dmg -= Random.NormalIntRange(focus.DRMin(), focus.DRMax());
			}
			for (int n : PathFinder.NEIGHBOURS8) {
				int frost = hero.pos + n;
				Char ch = Actor.findChar(frost);
				if (ch != null && ch != hero && ch.alignment != hero.alignment) {
					if (hero.pointsInTalent(Talent.WALKING_GLACIER) >= 1 && ch.buff(Chill.class) != null){
						Buff.affect(ch, Frost.class, Frost.DURATION);
					}
				}
			}
		}

		if (hero.hasTalent(Talent.ICEMAIL)) {
			if (hero.buff(Frost.class) != null)
				dmg = Math.round(dmg * 0.05f * (2 - hero.pointsInTalent(Talent.ICEMAIL)));
			else if (hero.pointsInTalent(Talent.ICEMAIL) == 2 && hero.buff(Chill.class) != null)
				dmg = Math.round(dmg * 0.5f);
		}
		return Math.max(0, dmg);
	}

	public static boolean isImmune( Hero hero, Class effect ){
		return effect == Burning.class && hero.hasTalent(Talent.ARDENT_BLADE)
				&& hero.buff(ElementalSpell.FireFocus.class) != null;
	}

	//the Binder hits with a blade of fire while the fire focus is up. The mod kept the real weapon in Belongings.stashedWeapon
	private static KindOfWeapon stashed = null;
	private static boolean swapped = false;

	public static void binderAttack( Char attacker, Char enemy ){
		if (!(attacker instanceof Hero) || enemy == null) return;
		Hero hero = (Hero)attacker;
		if (hero.subClass != HeroSubClass.BINDER || !Dungeon.level.adjacent(hero.pos, enemy.pos)) return;
		if (!(hero.belongings.weapon instanceof MeleeWeapon || hero.belongings.weapon == null)) return;
		if (hero.belongings.weapon instanceof ElementalSpell.BinderFire) return;
		if (hero.buff(ElementalSpell.FireFocus.class) == null) return;
		stashed = hero.belongings.weapon;
		swapped = true;
		hero.belongings.weapon = new ElementalSpell.BinderFire();
	}

	public static void afterAttack( Hero hero ){
		if (swapped && hero.belongings.weapon instanceof ElementalSpell.BinderFire){
			hero.belongings.weapon = stashed;
		}
		swapped = false;
		stashed = null;
	}

	//Clairvoyance, the Spellweaver dodges the next few attacks
	public static boolean clairvoyantDodge( Char defender ){
		if (defender == null) return false;
		SpellWeave weave = defender.buff(SpellWeave.class);
		if (weave != null && weave.clairvoyance_left > 0) {
			weave.checkClairvoyance();
			return true;
		}
		return false;
	}

	public static int clairvoyantSense( Char c, int sense ){
		if (!(c instanceof Hero)) return sense;
		SpellWeave weave = c.buff(SpellWeave.class);
		if (weave != null && weave.clairvoyance_left > 0
				&& ((Hero)c).pointsInTalent(Talent.CLAIRVOYANT) == 3) {
			sense += weave.clairvoyance_left;
		}
		return sense;
	}

	//Wildfire, a foe burnt to death can light the fire focus again
	public static void onBurnDamage( Char target ){
		Hero hero = Dungeon.hero;
		if (hero == null || target == hero) return;
		if (!target.isAlive() && hero.hasTalent(Talent.WILDFIRE)
				&& Random.Float() < 0.34f + 0.33f * hero.pointsInTalent(Talent.WILDFIRE)) {
			float extend = 3f + hero.pointsInTalent(Talent.WILDFIRE);
			Buff.affect(hero, ElementalSpell.FireFocus.class).set(hero, extend);
		}
	}

	//Walking Glacier, thawing out with the ice focus cleans off bad effects
	public static void onFrostEnds( Char target ){
		Hero hero = Dungeon.hero;
		if (hero == null || target != hero || !target.isAlive()) return;
		if (target.buff(ElementalSpell.IceFocus.class) == null || hero.pointsInTalent(Talent.WALKING_GLACIER) < 2) return;
		for (Buff b : target.buffs()){
			if (b.type == Buff.buffType.NEGATIVE && !(b instanceof Chill) && !(b instanceof Hunger)){
				b.detach();
			}
		}
	}

	//the Binder's lightning focus throws a bolt in place of whatever was thrown
	public static boolean throwElec( Item item, int target ){
		Hero hero = Dungeon.hero;
		if (hero == null || item instanceof ElementalSpell.BinderElec) return false;
		if (hero.subClass != HeroSubClass.BINDER || hero.buff(ElementalSpell.ElecFocus.class) == null) return false;
		MissileWeapon elec = new ElementalSpell.BinderElec();
		elec.cast( hero, target );
		return true;
	}

	public static boolean isBinderElec( Item item ){
		return item instanceof ElementalSpell.BinderElec;
	}

	//a lightning bolt that misses sparks and presses the cell instead of lying there
	public static boolean elecLands( Item item, int cell ){
		if (!(item instanceof ElementalSpell.BinderElec)) return false;
		if (Dungeon.level != null && cell >= 0 && cell < Dungeon.level.length()) {
			if (Dungeon.level.heroFOV[cell])
				com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.center(cell).burst(
						com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 20);
			if (com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof GameScene)
				Dungeon.level.pressCell( cell );
		}
		return true;
	}

	//Pythoness Intuition, reading identify also identifies another item, or lets you pick one at two points
	public static void pythoness( Hero hero ){
		if (hero == null || !hero.hasTalent(Talent.PYTHONESS_INTUITION)) return;
		ArrayList<Item> unId = new ArrayList<>();
		for (Item i : hero.belongings) if (!i.isIdentified()) unId.add(i);
		if (unId.isEmpty()) return;
		if (hero.pointsInTalent(Talent.PYTHONESS_INTUITION) == 1){
			Item toId = Random.element(unId);
			toId.identify();
			GLog.p(Messages.get(ScrollOfIdentify.class, "pythoness_it_is", toId));
		} else {
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override
				public String textPrompt() {
					return Messages.get(ScrollOfIdentify.class, "inv_title");
				}
				@Override
				public boolean itemSelectable(Item item) {
					return !item.isIdentified();
				}
				@Override
				public void onSelect(Item item) {
					if (item != null) {
						item.identify();
						GLog.p(Messages.get(ScrollOfIdentify.class, "pythoness_it_is", item));
					}
				}
			});
		}
	}
}
