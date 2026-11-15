/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * Ech Pixel Dungeon
 * Copyright (C) 2021 TrashboxBobylev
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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpectralBlades;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

import java.util.EnumMap;
import java.util.EnumSet;

//Ech PD's Adventurer (key ech), here ECH_ADVENTURER because Re-ARranged already has an Adventurer.
//He starts with every one of Shattered's four first classes' items, counts as all eight of their
//subclasses once he takes his own, and each of his talents stands for one talent of each of those
//classes (the BORROWED table, read by Hero.pointsInTalent). Every hook is one line in Shattered's code.
public class EchAdventurer {

	public static boolean is( Char ch ){
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.ECH_ADVENTURER;
	}

	//the mod's kit, the staff, seal, cloak, bow, knives, stones and all four bags
	public static void init( Hero hero ){
		MagesStaff staff = new MagesStaff(new WandOfMagicMissile());
		(hero.belongings.weapon = staff).identify();
		hero.belongings.weapon.activate(hero);

		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
		}

		SpiritBow bow = new SpiritBow();
		bow.identify().collect();

		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );

		ThrowingKnife knives = new ThrowingKnife();
		knives.quantity(3).collect();
		ThrowingStone stones = new ThrowingStone();
		stones.quantity(3).collect();

		Dungeon.quickslot.setSlot(0, staff);
		Dungeon.quickslot.setSlot(1, bow);
		Dungeon.quickslot.setSlot(2, cloak);
		Dungeon.quickslot.setSlot(3, knives);

		new VelvetPouch().collect();
		Dungeon.LimitedDrops.VELVET_POUCH.drop();
		new ScrollHolder().collect();
		Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		new PotionBandolier().collect();
		Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
		new MagicalHolster().collect();
		Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();

		new ScrollOfUpgrade().identify();
		new PotionOfLiquidFlame().identify();
		new PotionOfMindVision().identify();
		new ScrollOfLullaby().identify();
		new ScrollOfMagicMapping().identify();
		new PotionOfInvisibility().identify();
		new PotionOfHealing().identify();
		new ScrollOfRage().identify();

		hero.updateHT(false);
		hero.HP = hero.HT;
	}

	//13 health and 4.5 a level, as in the mod
	public static int baseHT( Hero hero, int ht ){
		if (hero.heroClass != HeroClass.ECH_ADVENTURER) return ht;
		return 13 + Math.round(4.5f * (hero.lvl - 1)) + hero.HTBoost;
	}

	//every armor ability the mod had, the four classes' and Ratmogrify
	public static ArmorAbility[] armorAbilities(){
		return new ArmorAbility[]{new HeroicLeap(), new Shockwave(), new Endure(),
				new ElementalBlast(), new WildMagic(), new WarpBeacon(),
				new SmokeBomb(), new DeathMark(), new ShadowClone(),
				new SpectralBlades(), new NaturesPower(), new SpiritHawk(), new Ratmogrify()};
	}

	//his one subclass counts as all eight of the mod's subclasses (HeroSubClass.is)
	private static final EnumSet<HeroSubClass> SUBCLASSES = EnumSet.of(
			HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR, HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK,
			HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER, HeroSubClass.SNIPER, HeroSubClass.WARDEN);

	public static boolean sharesSubclass( HeroSubClass sub ){
		return SUBCLASSES.contains(sub);
	}

	//talent of the other classes : the Adventurer talent that stands for it. Built from the mod's two
	//argument hasTalent and pointsInTalent calls. Talents Shattered renamed since the mod's base are
	//given under their new names (Test Subject is Provoked Anger, Restored Willpower is Liquid Willpower
	//and so on). Dominance stands for the mod's own talents, which EchAdventurer does itself below.
	private static final String[] BORROWED = {
			"HEARTY_MEAL:ECH_SMORGASBORD", "EMPOWERING_MEAL:ECH_SMORGASBORD", "CACHED_RATIONS:ECH_SMORGASBORD", "NATURES_BOUNTY:ECH_SMORGASBORD",
			"PROVOKED_ANGER:ECH_POWER_TRIP", "LINGERING_MAGIC:ECH_POWER_TRIP", "SUCKER_PUNCH:ECH_POWER_TRIP", "FOLLOWUP_STRIKE:ECH_POWER_TRIP",
			"IRON_WILL:ECH_BLOCKADE", "BACKUP_BARRIER:ECH_BLOCKADE", "PROTECTIVE_SHADOWS:ECH_BLOCKADE", "NATURES_AID:ECH_BLOCKADE",
			"IRON_STOMACH:ECH_SMORGASBORD_2", "ENERGIZING_MEAL:ECH_SMORGASBORD_2", "MYSTICAL_MEAL:ECH_SMORGASBORD_2", "INVIGORATING_MEAL:ECH_SMORGASBORD_2",
			"LIQUID_WILLPOWER:ECH_RENEW", "INSCRIBED_POWER:ECH_RENEW", "INSCRIBED_STEALTH:ECH_RENEW", "LIQUID_NATURE:ECH_RENEW",
			"RUNIC_TRANSFERENCE:ECH_PRAGMATISM", "WAND_PRESERVATION:ECH_PRAGMATISM", "WIDE_SEARCH:ECH_PRAGMATISM", "REJUVENATING_STEPS:ECH_PRAGMATISM",
			"LETHAL_MOMENTUM:ECH_CONTROL", "ARCANE_VISION:ECH_CONTROL", "SILENT_STEPS:ECH_CONTROL", "HEIGHTENED_SENSES:ECH_CONTROL",
			"IMPROVISED_PROJECTILES:ECH_DIVINE_SIGHT", "SHIELD_BATTERY:ECH_DIVINE_SIGHT", "ROGUES_FORESIGHT:ECH_DIVINE_SIGHT", "DURABLE_PROJECTILES:ECH_DIVINE_SIGHT",
			"HOLD_FAST:ECH_POWER_TRIP_2", "DESPERATE_POWER:ECH_POWER_TRIP_2", "ENHANCED_RINGS:ECH_POWER_TRIP_2", "POINT_BLANK:ECH_POWER_TRIP_2",
			"STRONGMAN:ECH_OMNISTRENGTH", "ALLY_WARP:ECH_OMNISTRENGTH", "LIGHT_CLOAK:ECH_OMNISTRENGTH", "SEER_SHOT:ECH_OMNISTRENGTH",
			"ENDLESS_RAGE:ECH_ENDURANCE", "CLEAVE:ECH_ENDURANCE", "EMPOWERED_STRIKE:ECH_ENDURANCE", "SOUL_EATER:ECH_ENDURANCE",
			"ENHANCED_LETHALITY:ECH_ENDURANCE", "EVASIVE_ARMOR:ECH_ENDURANCE", "FARSIGHT:ECH_ENDURANCE", "DURABLE_TIPS:ECH_ENDURANCE",
			"DEATHLESS_FURY:ECH_REACTION", "LETHAL_DEFENSE:ECH_REACTION", "MYSTICAL_CHARGE:ECH_REACTION", "SOUL_SIPHON:ECH_REACTION",
			"ASSASSINS_REACH:ECH_REACTION", "PROJECTILE_MOMENTUM:ECH_REACTION", "SHARED_ENCHANTMENT:ECH_REACTION", "BARKSKIN:ECH_REACTION",
			"ENRAGED_CATALYST:ECH_DIVERSITY", "ENHANCED_COMBO:ECH_DIVERSITY", "EXCESS_CHARGE:ECH_DIVERSITY", "NECROMANCERS_MINIONS:ECH_DIVERSITY",
			"BOUNTY_HUNTER:ECH_DIVERSITY", "SPEEDY_STEALTH:ECH_DIVERSITY", "SHARED_UPGRADES:ECH_DIVERSITY", "SHIELDING_DEW:ECH_DIVERSITY",
	};

	private static EnumMap<Talent, Talent> borrowed;

	public static EnumMap<Talent, Talent> borrowedMap(){
		if (borrowed == null){
			EnumMap<Talent, Talent> m = new EnumMap<>(Talent.class);
			for (String row : BORROWED){
				String[] kv = row.split(":");
				m.put(Talent.valueOf(kv[0]), Talent.valueOf(kv[1]));
			}
			borrowed = m;
		}
		return borrowed;
	}

	//the points the Adventurer has in another class's talent, through his own talent that stands for it
	public static int borrowedPoints( Hero hero, Talent talent ){
		if (hero.heroClass != HeroClass.ECH_ADVENTURER) return 0;
		Talent his = borrowedMap().get(talent);
		if (his == null) return 0;
		return Math.min(hero.pointsInTalent(his), talent.maxPoints());
	}

	//raising one of his talents raises the talents it stands for too
	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (hero.heroClass != HeroClass.ECH_ADVENTURER) return;
		for (java.util.Map.Entry<Talent, Talent> e : borrowedMap().entrySet()){
			if (e.getValue() == talent) Talent.onTalentUpgraded(hero, e.getKey());
		}
	}

	//the Rogue's wider search, as in the mod
	public static int searchBonus( Hero hero ){
		return hero.heroClass == HeroClass.ECH_ADVENTURER ? 1 : 0;
	}

	//Dominance stands for four of the mod's own talents, done here

	//Magic Proficiency, every wand zap gives back a quarter of a charge per point
	public static void onWandUsed( Wand wand ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.hasTalent(Talent.ECH_DOMINANCE)) return;
		wand.gainCharge(0.25f * hero.pointsInTalent(Talent.ECH_DOMINANCE), false);
	}

	//Spirit Javelins, a 25% chance a point that the spirit bow shoots a javelin with double damage that knocks back
	public static void knockArrow( SpiritBow.SpiritArrow arrow ){
		Hero hero = Dungeon.hero;
		if (hero != null && hero.hasTalent(Talent.ECH_DOMINANCE) && Random.Int(4) < hero.pointsInTalent(Talent.ECH_DOMINANCE)){
			arrow.echJavelin = true;
			arrow.image = ItemSpriteSheet.SHOCKING_DART;
		}
	}

	public static int javelinDamage( SpiritBow.SpiritArrow arrow, int dmg ){
		return arrow.echJavelin ? dmg * 2 : dmg;
	}

	public static int javelinProc( SpiritBow.SpiritArrow arrow, Char attacker, Char defender, int damage ){
		if (!arrow.echJavelin) return damage;
		return new com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic().proc(arrow, attacker, defender, damage);
	}

	//Trickery, an enemy that loses sight of him flees (1 point) or goes back to sleep (2 points).
	//Returns the points, Mob's hunting state does the rest
	public static int trickery( Char mob ){
		Hero hero = Dungeon.hero;
		if (hero == null || mob.alignment != Char.Alignment.ENEMY) return 0;
		return hero.pointsInTalent(Talent.ECH_DOMINANCE);
	}

	//Barbarian, 2 points let melee weapons strike at any range
	public static boolean anyRange( Char owner ){
		return owner instanceof Hero && ((Hero) owner).pointsInTalent(Talent.ECH_DOMINANCE) >= 2;
	}

	//Barbarian, 1 point lets a thrown melee weapon strike like a thrown weapon, then it lands under the target
	public static boolean barbarianThrow( MeleeWeapon weapon, Hero user, int cell ){
		if (user == null || !user.hasTalent(Talent.ECH_DOMINANCE)) return false;
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == user) return false;
		if (!user.shoot(enemy, weapon)) return false;
		Dungeon.level.drop(weapon, cell).sprite.drop();
		return true;
	}
}
