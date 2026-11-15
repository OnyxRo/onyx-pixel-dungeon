/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * Serenity Pixel Dungeon
 * Copyright (C) 2021-2021 Mikael Hjønnevåg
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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Handwraps;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//Serenity PD's Cleric (key serenity), here SR_CLERIC because Shattered has its own Cleric.
//Every hook the mod wrote into Hero, Mob, Talent, Regeneration and Hunger is one method here,
//so each place in Shattered's code calls a single line.
public class SerenityCleric {

	public static boolean isCleric( Char ch ){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.SR_CLERIC;
	}

	//the mod's kit, handwraps, the spirit bow, a potion of healing and a potion bandolier
	public static void init( Hero hero ){
		(hero.belongings.weapon = new Handwraps()).identify();
		SpiritBow bow = new SpiritBow();
		bow.identify().collect();
		PotionOfHealing pot = new PotionOfHealing();
		pot.collect();

		Dungeon.quickslot.setSlot(0, bow);
		Dungeon.quickslot.setSlot(3, pot);

		new PotionBandolier().collect();
		Dungeon.LimitedDrops.POTION_BANDOLIER.drop();

		new PotionOfHealing().identify();
		new ScrollOfUpgrade().identify();
	}

	//Strong Faith, 6 or 7 max health a level instead of 5
	public static int bonusHT( Hero hero ){
		return hero.pointsInTalent(Talent.SR_STRONG_FAITH) * (hero.lvl - 1);
	}

	//Blessing of Dexterity, 2 or 4 more evasion
	public static int dexterity( Hero hero ){
		return 2 * hero.pointsInTalent(Talent.SR_BLESSING_OF_DEXTERITY);
	}

	//Blessing of Luck, a 5 or 10 percent chance to dodge any attack, as its description says
	public static boolean luckyDodge( Hero hero ){
		int pts = hero.pointsInTalent(Talent.SR_BLESSING_OF_LUCK);
		return pts > 0 && Random.Int(100) < 5 * pts;
	}

	//Steel Skin, 4 armor a point
	public static int steelSkin( Hero hero ){
		return 4 * hero.pointsInTalent(Talent.SR_STEEL_SKIN);
	}

	//Blessing of Wind. The mod listed it and never wired it up, here it is 10 or 20 percent faster movement
	public static float speed( Hero hero ){
		return 1f + 0.1f * hero.pointsInTalent(Talent.SR_BLESSING_OF_WIND);
	}

	//Divine Touch, 1 or 2 more experience a kill, even when overleveled
	public static int killExp( int exp ){
		if (Dungeon.hero == null) return exp;
		return exp + Dungeon.hero.pointsInTalent(Talent.SR_DIVINE_TOUCH);
	}

	//Healing Meal, called from Talent.onFoodEaten
	public static void onFoodEaten( Hero hero ){
		int pts = hero.pointsInTalent(Talent.SR_HEALING_MEAL);
		if (pts == 0) return;
		int heal = 0;
		if (hero.HP <= hero.HT / 3)      heal = 2 + 2 * pts;
		else if (hero.HP <= hero.HT / 2) heal = 2 + pts;
		if (heal > 0){
			hero.HP = Math.min(hero.HP + heal, hero.HT);
			if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), pts);
		}
	}

	//Rejuvenating Upgrade, a scroll of upgrade heals 10 a point
	public static void onUpgradeScrollUsed( Hero hero ){
		int pts = hero.pointsInTalent(Talent.SR_REJUVENATING_UPGRADE);
		if (pts == 0) return;
		hero.HP = Math.min(hero.HT, hero.HP + 10 * pts);
		if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), pts);
	}

	//Blessing of Power (Priest) and Empower (Monk), called from Talent.onAttackProc
	public static int attackProc( Hero hero, Char enemy, int dmg ){
		if (!(enemy instanceof Mob)) return dmg;
		int power = hero.pointsInTalent(Talent.SR_BLESSING_OF_POWER);
		if (power > 0){
			dmg += power;
			if (hero.HP <= hero.HT - power) hero.HP += power;
		}
		dmg += 2 * hero.pointsInTalent(Talent.SR_EMPOWER);
		return dmg;
	}

	//Blessing of Regeneration, natural healing two, three or four times as fast
	public static float regenFactor( Char target ){
		if (!(target instanceof Hero)) return 1f;
		int pts = ((Hero) target).pointsInTalent(Talent.SR_BLESSING_OF_REGENERATION);
		return pts == 0 ? 1f : 1f + pts;
	}

	public static class ProtectionCooldown extends FlavourBuff {}

	//Blessing of Protection. At full health and with no barrier, a barrier of 10, 15 or 20 percent
	//of max health, once every 10 turns as the mod's regeneration tick did.
	public static void protectionTick( Hero hero ){
		int pts = hero.pointsInTalent(Talent.SR_BLESSING_OF_PROTECTION);
		if (pts == 0 || hero.HP < hero.HT || hero.buff(ProtectionCooldown.class) != null) return;
		Barrier b = hero.buff(Barrier.class);
		if (b != null && b.shielding() > 0) return;
		int shield = Math.round(hero.HT * (0.05f + 0.05f * pts));
		if (shield <= 0) return;
		Buff.affect(hero, Barrier.class).setShield(shield);
		Buff.affect(hero, ProtectionCooldown.class, 10f);
	}

	//Blessing of Wealth, Blessing of Strength (Monk) and Blessing of Restoration (Priest), from Mob.rollToDropLoot.
	//The chances use the mod's own roll, a bell curve from 1 to 100 that has to reach 90, 80 or 70.
	public static void onMobLoot( Mob mob ){
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null || mob.alignment != Char.Alignment.ENEMY) return;
		int wealth = hero.pointsInTalent(Talent.SR_BLESSING_OF_WEALTH);
		if (wealth > 0){
			drop(new Gold(5 * wealth), mob.pos);
		}
		int str = hero.pointsInTalent(Talent.SR_BLESSING_OF_STRENGTH);
		if (str > 0 && Random.NormalIntRange(1, 100) >= 100 - 10 * str){
			drop(new PotionOfStrength().identify(), mob.pos);
		}
		int rest = hero.pointsInTalent(Talent.SR_BLESSING_OF_RESTORATION);
		if (rest > 0 && Random.NormalIntRange(1, 100) >= 100 - 10 * rest){
			drop(new PotionOfHealing().identify(), mob.pos);
		}
	}

	private static void drop( com.shatteredpixel.shatteredpixeldungeon.items.Item item, int pos ){
		com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.drop(item, pos);
		if (heap != null && heap.sprite != null) heap.sprite.drop();
	}

	//Mantra, hunger grows 10 or 30 percent slower
	public static float hungerRate( Hero hero ){
		switch (hero.pointsInTalent(Talent.SR_MANTRA)){
			case 1: return 0.9f;
			case 2: return 0.7f;
			default: return 1f;
		}
	}

	//Blessing of Life. With no ankh and at level 10 or more, the deity brings the hero back
	//at the cost of 2 levels (1 at +2). The mod sent the hero back through the unblessed ankh's
	//reset, which in this game would need the lost-items window, so here the hero rises where he fell.
	public static boolean blessingOfLife( Hero hero ){
		int pts = hero.pointsInTalent(Talent.SR_BLESSING_OF_LIFE);
		if (pts == 0 || hero.lvl < 10) return false;
		hero.lvl = Math.max(1, hero.lvl - 3 + pts);
		hero.exp = 0;
		hero.updateHT(false);
		hero.HP = hero.HT;
		Buff.prolong(hero, Invulnerability.class, Invulnerability.DURATION);
		if (hero.sprite != null){
			SpellSprite.show(hero, SpellSprite.ANKH);
			GameScene.flash(0x80FFFF40);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		}
		GLog.w(Messages.get(SerenityCleric.class, "revive"));
		return true;
	}
}
