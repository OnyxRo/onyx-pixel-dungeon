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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BodyForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Smite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Annoying;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Dazzling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Displacing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Explosive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Friendly;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Polarized;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Pressurized;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Sacrificial;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Wayward;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Wondrous;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blooming;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Eldritch;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Unstable;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Venomous;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vorpal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

abstract public class Weapon extends KindOfWeapon {

	public float    ACC = 1f;	// Accuracy modifier
	public float	DLY	= 1f;	// Speed modifier
	public int      RCH = 1;    // Reach modifier (only applies to melee hits)

	public enum Augment {
		SPEED   (0.7f, 2/3f),
		DAMAGE  (1.5f, 5/3f),
		NONE	(1.0f, 1f),
		//from Transformation PD, set by the Auxiliary Core. Adds magic damage, and speed or reach by weapon reach
		MAGIC   (1.0f, 1f);

		private float damageFactor;
		private float delayFactor;

		Augment(float dmg, float dly){
			damageFactor = dmg;
			delayFactor = dly;
		}

		public int damageFactor(int dmg){
			return Math.round(dmg * damageFactor);
		}

		public float damageFactor(float dmg){
			return dmg * damageFactor;
		}

		public float delayFactor(float dly){
			return dly * delayFactor;
		}
	}
	
	public Augment augment = Augment.NONE;

	//Matt Edition special augment (Icy Core), kept next to Shattered's speed and damage augment
	public com.shatteredpixel.shatteredpixeldungeon.items.weapon.augments.WeaponAugment special = null;

	protected int usesToID(){
		return 20;
	}
	protected float usesLeftToID = usesToID();
	protected float availableUsesToID = usesToID()/2f;
	
	public Enchantment enchantment;
	public boolean enchantHardened = false;
	public boolean curseInfusionBonus = false;
	public boolean masteryPotionBonus = false;

	//Shittened PD's prefixes. Most melee weapons find a prefix that nudges their damage, accuracy and speed.
	public com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix prefix = !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked() && Random.Float() > 0.4f && this instanceof MeleeWeapon
			? com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.all[Random.Int(0, com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.all.length - 1)] : com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE;

	{
		extraIcon = prefix != null && prefix != com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE ? prefix.icon() : -1;
	}
	
	//Transformation PD's Falsehood Power makes heavy weapons easier to carry
	protected int falsehoodPowerEncumbranceReduction(Hero owner) {
		return owner.hasTalent(Talent.FALSEHOOD_POWER)
				? owner.pointsInTalent(Talent.FALSEHOOD_POWER) + 2 : 0;
	}

	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		if (attacker == Dungeon.hero && this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.onItemUsed(this); //scorched, innovation wears off

		//xun, the Engineer's weapon modifications
		if (modify == Modification.BATTLE_MODULE){
			defender.damage(Math.round(damage/2f), new BattleModule());
		}
		if (modify == Modification.SHARP_BLADE
				|| (modify == Modification.LONG_HANDLE && !com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.adjacent(attacker.pos, defender.pos))
				|| (modify == Modification.CONDUCTIVE && enchantment != null)
				|| modify == Modification.BATTLE_MODULE
				|| modify == Modification.PNEUMATICS)
			decreaseModDurability();
		if (modify == Modification.SHARP_BLADE) damage = Math.max(damage, Math.round((min() + max()) / 2f));
		damage = com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.toolWeaponProc(this, attacker, defender, damage); //xun, Multi Modify

		if (special != null && attacker.buff(MagicImmune.class) == null) {
			damage = special.proc(this, attacker, defender, damage);
		}

		if (attacker.buff(MagicImmune.class) == null && !com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.bookCurse(attacker)) { //expanded, cursed Spectronomicon
			Enchantment trinityEnchant = null;
			//only when it's the hero or a char that uses the hero's weapon
			if (Dungeon.hero.buff(BodyForm.BodyFormBuff.class) != null && this instanceof MeleeWeapon
					&& (attacker == Dungeon.hero || attacker instanceof MirrorImage || attacker instanceof ShadowClone.ShadowAlly)){
				trinityEnchant = Dungeon.hero.buff(BodyForm.BodyFormBuff.class).enchant();
				if (enchantment != null && trinityEnchant != null && trinityEnchant.getClass() == enchantment.getClass()){
					trinityEnchant = null;
				}
			}

			//Transformation PD, the Ring of the King carries an enchantment of its own
			Enchantment ringEnchant = null;
			com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing kingRing = Dungeon.hero == null ? null : Dungeon.hero.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing.class);
			if (kingRing != null && kingRing.enchantment != null && !kingRing.cursed && kingRing.isEquipped(Dungeon.hero)
					&& (attacker == Dungeon.hero || attacker instanceof MirrorImage || attacker instanceof ShadowClone.ShadowAlly)){
				ringEnchant = kingRing.enchantment;
			}
			if (attacker == Dungeon.hero && defender != Dungeon.hero) {
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.princessRuneMark(Dungeon.hero, defender, enchantment, ringEnchant, trinityEnchant);
			}
			if (attacker instanceof Hero && isEquipped((Hero) attacker)
					&& attacker.buff(HolyWeapon.HolyWepBuff.class) != null){
				if (defender.isAlive() && ringEnchant != null){
					damage = ringEnchant.proc(kingRing.getWeapon(), attacker, defender, damage);
				}
				if (enchantment != null &&
						(((Hero) attacker).subClass.is(HeroSubClass.PALADIN) || hasCurseEnchant())){
					damage = enchantment.proc(this, attacker, defender, damage);
				}
				if (defender.isAlive() && trinityEnchant != null){
					damage = trinityEnchant.proc(this, attacker, defender, damage);
				}
				if (defender.isAlive()) {
					int dmg = ((Hero) attacker).subClass.is(HeroSubClass.PALADIN) ? 6 : 2;
					defender.damage(Math.round(dmg * Enchantment.genericProcChanceMultiplier(attacker)), HolyWeapon.INSTANCE);
				}

			} else {
				if (enchantment != null) {
					damage = enchantment.proc(this, attacker, defender, damage);
				}

				if (defender.isAlive() && trinityEnchant != null){
					damage = trinityEnchant.proc(this, attacker, defender, damage);
				}
				if (defender.isAlive() && ringEnchant != null){
					damage = ringEnchant.proc(kingRing.getWeapon(), attacker, defender, damage);
				}
			}

			if (attacker instanceof Hero && isEquipped((Hero) attacker) &&
					attacker.buff(Smite.SmiteTracker.class) != null && defender.isAlive()){
				defender.damage(Smite.bonusDmg((Hero) attacker, defender), Smite.INSTANCE);
			}
		}

		if (augment == Augment.MAGIC && attacker != defender && defender.isAlive()
				&& weaponTier() >= 1 && weaponTier() <= 5) {
			defender.damage(Random.IntRange(weaponTier(), magicDamageMax()), this);
		}

		//do not progress toward ID in the specific case of a missile weapon with no parent using
		// up it's last shot, as in this case there's nothing left to ID anyway
		if (this instanceof MissileWeapon
				&& ((MissileWeapon) this).durabilityLeft() <= ((MissileWeapon) this).durabilityPerUse()
				&& ((MissileWeapon) this).parent == null){
			return damage;
		}
		
		if (!levelKnown && attacker == Dungeon.hero) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(Dungeon.hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					if (usesLeftToID > -1){
						GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
					}
					setIDReady();
				} else {
					identify();
					GLog.p(Messages.get(Weapon.class, "identify"));
					Badges.validateItemLevelAquired(this);
				}
			}
		}

		return damage;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!levelKnown && (isEquipped(hero) || this instanceof MissileWeapon)
				&& availableUsesToID <= usesToID()/2f) {
			//gains enough uses to ID over 0.5 levels
			availableUsesToID = Math.min(usesToID()/2f, availableUsesToID + levelPercent * usesToID());
		}
	}
	
	private static final String USES_LEFT_TO_ID = "uses_left_to_id";
	private static final String AVAILABLE_USES  = "available_uses";
	private static final String ENCHANTMENT	    = "enchantment";
	private static final String ENCHANT_HARDENED = "enchant_hardened";
	private static final String CURSE_INFUSION_BONUS = "curse_infusion_bonus";
	private static final String MASTERY_POTION_BONUS = "mastery_potion_bonus";
	private static final String AUGMENT	        = "augment";
	private static final String SPECIAL	        = "special_augment";
	private static final String PREFIX	        = "prefix";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( ENCHANTMENT, enchantment );
		bundle.put( ENCHANT_HARDENED, enchantHardened );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( MASTERY_POTION_BONUS, masteryPotionBonus );
		bundle.put( AUGMENT, augment );
		bundle.put( SPECIAL, special );
		bundle.put( PREFIX, prefix );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		usesLeftToID = bundle.getFloat( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getFloat( AVAILABLE_USES );
		enchantment = (Enchantment)bundle.get( ENCHANTMENT );
		enchantHardened = bundle.getBoolean( ENCHANT_HARDENED );
		curseInfusionBonus = bundle.getBoolean( CURSE_INFUSION_BONUS );
		masteryPotionBonus = bundle.getBoolean( MASTERY_POTION_BONUS );

		augment = bundle.getEnum(AUGMENT, Augment.class);
		special = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.augments.WeaponAugment) bundle.get( SPECIAL );
		prefix = bundle.contains( PREFIX ) ? bundle.getEnum( PREFIX, com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.class ) : com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE;
		extraIcon = prefix != com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE ? prefix.icon() : -1;
	}

	public Weapon applyAugment( com.shatteredpixel.shatteredpixeldungeon.items.weapon.augments.WeaponAugment special ){
		if (this.special != null){
			GLog.i(Messages.get(Weapon.class, "removed_augment", this.name(), this.special.name()));
		}
		this.special = special;
		updateQuickslot();
		if (special != null) {
			GLog.p(Messages.get(Weapon.class, "got_augment", this.name(), special.name()));
		}
		return this;
	}
	
	@Override
	public void reset() {
		super.reset();
		usesLeftToID = usesToID();
		availableUsesToID = usesToID()/2f;
	}

	@Override
	public boolean collect(Bag container) {
		if(super.collect(container)){
			if (Dungeon.hero != null && Dungeon.hero.isAlive() && isIdentified() && enchantment != null){
				Catalog.setSeen(enchantment.getClass());
				Statistics.itemTypesDiscovered.add(enchantment.getClass());
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public Item identify(boolean byHero) {
		if (enchantment != null && byHero && Dungeon.hero != null && Dungeon.hero.isAlive()){
			Catalog.setSeen(enchantment.getClass());
			Statistics.itemTypesDiscovered.add(enchantment.getClass());
		}
		return super.identify(byHero);
	}

	public void setIDReady(){
		usesLeftToID = -1;
	}

	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}
	
	//Magic Ling PD, weapon hooks for mobs that carry weapons. Plain weapons give nothing extra here
	public int DRMax(Char owner) { return 0; }
	public int defenseRoll(Char owner) { return 0; }
	public float speedFactor(Char owner) { return 1f; }

	@Override
	public float accuracyFactor(Char owner, Char target) {
		
		int encumbrance = 0;
		
		if( owner instanceof Hero ){
			encumbrance = STRReq() - ((Hero)owner).STR();
		}

		float ACC = this.ACC + prefix.acc();

		if (owner.buff(Wayward.WaywardBuff.class) != null && enchantment instanceof Wayward){
			ACC /= 5;
		}

		if (modify == Modification.PNEUMATICS) ACC *= 1.25f; //xun
		if (owner == com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero && com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.toolWeaponMod(this, Modification.PNEUMATICS)) ACC *= 1.25f; //xun, Multi Modify
		ACC *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.favoriteWork(owner, modify != null); //xun
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.neverHits(this, owner)) return 0; //toocruelold, No Rest's Wayward
		return encumbrance > 0 ? (float)(ACC / Math.pow( 1.5, encumbrance )) : ACC;
	}
	
	@Override
	public float delayFactor( Char owner ) {
		float xunMod = modify == Modification.BATTLE_MODULE ? 1.25f : modify == Modification.PNEUMATICS ? 0.625f : 1f; //xun
		if (owner == com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero && com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.toolWeaponMod(this, Modification.PNEUMATICS)) xunMod *= 0.625f; //xun, Multi Modify
		return xunMod * baseDelay(owner) * (1f/speedMultiplier(owner))
				* com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.delayFactor(this, owner); //toocruelold, No Rest's Erratic
	}

	protected float baseDelay( Char owner ){
		float delay = augment.delayFactor(this.DLY);
		if (augment == Augment.MAGIC) {
			delay *= magicDelayMultiplier(RCH);
		}
		if (owner instanceof Hero) {
			int encumbrance = STRReq() - ((Hero)owner).STR();
			if (encumbrance > 0){
				delay *= Math.pow( 1.2, encumbrance );
			}
		}

		return delay;
	}

	protected float speedMultiplier(Char owner ){
		float multi = RingOfFuror.attackSpeedMultiplier(owner);
		//from Shittened PD
		if ( owner.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.class ) != null) multi *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.multiplier(owner);
		if ( owner.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Furor.class ) != null) multi *= 2f;
		multi *= 1 + prefix.speed();
		multi *= com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RearrangedWeapons.speedFactor(owner); //rearranged
		multi *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.weaponSpeed(owner); //rearranged

		if (owner.buff(Scimitar.SwordDance.class) != null){
			multi += 0.6f;
		}

		return multi;
	}

	@Override
	public int reachFactor(Char owner) {
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon && com.shatteredpixel.shatteredpixeldungeon.actors.hero.EchAdventurer.anyRange(owner)) return 100; //ech, Dominance (Barbarian)
		int reach = RCH + (prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.LONG ? 1 : 0) + com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.reachBonus(owner, this);
		if (augment == Augment.MAGIC) {
			reach += magicReachBonus(RCH);
		}
		if (owner instanceof Hero && RingOfForce.fightingUnarmed((Hero) owner)){
			reach = 1; //brawlers stance benefits from enchantments, but not innate reach
			if (!RingOfForce.unarmedGetsWeaponEnchantment((Hero) owner)){
				return reach;
			}
		}
		if (owner instanceof Hero && owner.buff(AscendedForm.AscendBuff.class) != null){
			reach += 2;
		}
		reach += com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RearrangedWeapons.bonusReach(owner); //rearranged
		if (modify == Modification.LONG_HANDLE) reach++; //xun
		if (owner == com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero && com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.toolWeaponMod(this, Modification.LONG_HANDLE)) reach++; //xun, Multi Modify
		if (hasEnchant(Projecting.class, owner)){
			return reach + Math.round(Enchantment.genericProcChanceMultiplier(owner));
		} else {
			return reach;
		}
	}

	public int STRReq(){
		return STRReq(level() + com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.innovationStr(this)); //scorched
	}

	public abstract int STRReq(int lvl);

	protected static int STRReq(int tier, int lvl){
		lvl = Math.max(0, lvl);

		//strength req decreases at +1,+3,+6,+10,etc.
		return (8 + tier * 2) - (int)(Math.sqrt(8 * lvl + 1) - 1)/2;
	}

	@Override
	public int level() {
		int level = super.level();
		if (curseInfusionBonus) level += 1 + level/6;
		level += com.shatteredpixel.shatteredpixeldungeon.items.rings.A_New_RefiningRing.bonus(this); //pushpull
		return level;
	}
	
	//rearranged, the Knight's Smithing Spell lends a held weapon extra levels
	@Override
	public int buffedLvl() {
		return com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RearrangedWeapons.enhancedLevel(this, super.buffedLvl())
				+ com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.curseBonus(cursed || hasCurseEnchant()) //scorched, Enhanced Curse
				+ com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.ChallengedCurse.levelBonus(enchantment); //toocruelold, No Rest's Universal
	}

	@Override
	public Item upgrade() {
		return upgrade(false);
	}
	
	public Item upgrade(boolean enchant ) {
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.keepsCurse(hasCurseEnchant())) return super.upgrade(); //scorched, the Heretic keeps his curses
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.upgradeMastery(this)) return super.upgrade(); //scorched, Upgrade Mastery

		if (enchantment != null && com.shatteredpixel.shatteredpixeldungeon.RBAHooks.keepsEnchant()) enchant = true; //rebluearchive, Aris
		if (enchant){
			if (enchantment == null){
				enchant(Enchantment.random());
			}
		} else if (enchantment != null) {
			//chance to lose harden buff is 10/20/40/80/100% when upgrading from +6/7/8/9/10
			if (enchantHardened){
				if (level() >= 6 && Random.Float(10) < Math.pow(2, level()-6)){
					enchantHardened = false;
				}

			//chance to remove curse is a static 33%
			} else if (hasCurseEnchant()) {
				if (enchantment.removableByUpgrade() && Random.Int(3) == 0) enchant(null);

			//otherwise chance to lose enchant is 10/20/40/80/100% when upgrading from +4/5/6/7/8
			} else if (level() >= 4 && Random.Float(10) < Math.pow(2, level()-4)){
				enchant(null);
			}

			//if we still have a crystal enchant, repair it (just like thrown weapon repair)
			if (enchantment instanceof Crystal){
				((Crystal) enchantment).repair(this, false, 100);
			}
		}
		
		if (!(hasCurseEnchant() && !enchantment.removableByUpgrade())) {
			cursed = false;
		}

		return super.upgrade();
	}
	
	@Override
	public String name() {
		String prefixName = prefix != com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE && isIdentified() ? Messages.capitalize(prefix.toString().toLowerCase()) + " " : "";
		return prefixName + enchantedName();
	}

	private String enchantedName() {
		if (isEquipped(Dungeon.hero) && !hasCurseEnchant() && Dungeon.hero.buff(HolyWeapon.HolyWepBuff.class) != null
			&& (!Dungeon.hero.subClass.is(HeroSubClass.PALADIN) || enchantment == null)){
				return Messages.get(HolyWeapon.class, "ench_name", super.name());
			} else {
				return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name(super.name()) : super.name();

		}
	}
	
	//Shittened PD, what the prefix does, shown in the weapon's description
	public String getStatChanges() {

		String stats = "";

		if (prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.NONE || !isIdentified()) {
			return stats;
		}

		float minDmg = prefix.min();
		float maxDmg = prefix.max();
		float acc = prefix.acc();
		float speed = prefix.speed();

		stats += "\n\n" + Messages.capitalize(prefix.toString().toLowerCase()) + ":\n";

		if (minDmg != 0) stats += (minDmg > 0 ? "+" : "") + Math.round(minDmg * 100) + "% Minimum damage\n";
		if (maxDmg != 0) stats += (maxDmg > 0 ? "+" : "") + Math.round(maxDmg * 100) + "% Maximum damage\n";
		if (acc != 0) stats += (acc > 0 ? "+" : "") + Math.round(acc * 100) + "% Accuracy\n";
		if (speed != 0) stats += (speed > 0 ? "+" : "") + Math.round(speed * 100) + "% Speed\n";
		if ((prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.STEADFAST || prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.PROTECTIVE) && this instanceof MeleeWeapon) {
			stats += "+0-" + ((MeleeWeapon) this).tier  + " Armor\n";
		}
		if (prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.VENOMOUS && this instanceof MeleeWeapon) {
			stats += "+5% Poison chance\n";
		}
		if (prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.LONG && this instanceof MeleeWeapon) {
			stats += "+1 Range\n";
		}

		return stats;
	}

	public void reforge(com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix prefix) {
		this.prefix = prefix;
		this.extraIcon = prefix.icon();
		updateQuickslot();
	}

	@Override
	public Item random() {
		//+0: 75% (3/4)
		//+1: 20% (4/20)
		//+2: 5%  (1/20)
		int n = 0;
		if (Random.Int(4) == 0) {
			n++;
			if (Random.Int(5) == 0) {
				n++;
			}
		}
		n = com.shatteredpixel.shatteredpixeldungeon.SinEffects.desireRoll(n); //Matt Edition, Sin of Desire
		n = com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero.rolledLevel(n); //pushpull, Effortless Control
		level(n);

		//we use a separate RNG here so that variance due to things like parchment scrap
		//does not affect levelgen
		Random.pushGenerator(Random.Long());

			//30% chance to be cursed
			//10% chance to be enchanted
			float effectRoll = Random.Float();
			if (effectRoll < (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.I_HATE_MYSELF) ? 0.7f : 0.3f) * ParchmentScrap.curseChanceMultiplier()) { //Matt Edition, I hate myself
				enchant(Enchantment.randomCurse());
				cursed = true;
			} else if (effectRoll >= 1f - (0.1f * ParchmentScrap.enchantChanceMultiplier())){
				enchant();
			}

		Random.popGenerator();

		return this;
	}
	
	public Weapon enchant( Enchantment ench ) {
		if (ench == null || !ench.curse()) curseInfusionBonus = false;
		//toocruelold, No Rest curses that keep a buff on the hero swap it when the enchantment changes
		boolean worn = Dungeon.hero != null && Dungeon.hero.belongings != null && isEquipped(Dungeon.hero);
		if (worn && enchantment != ench) com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.deactivate(enchantment, Dungeon.hero);
		enchantment = ench;
		if (worn) com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.activate(enchantment, Dungeon.hero);
		updateQuickslot();
		if (ench != null && isIdentified() && Dungeon.hero != null
				&& Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains(this)){
			Catalog.setSeen(ench.getClass());
			Statistics.itemTypesDiscovered.add(ench.getClass());
		}
		return this;
	}

	public Weapon enchant() {

		Class<? extends Enchantment> oldEnchantment = enchantment != null ? enchantment.getClass() : null;
		Enchantment ench = Enchantment.random( oldEnchantment );
		ench = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.kebiEnchant(ench, oldEnchantment); //transformation, Kebi

		return enchant( ench );
	}

	public boolean hasEnchant(Class<?extends Enchantment> type, Char owner) {
		if (owner.buff(MagicImmune.class) != null) {
			return false;
		} else if (enchantment != null
				&& !enchantment.curse()
				&& owner instanceof Hero
				&& isEquipped((Hero) owner)
				&& owner.buff(HolyWeapon.HolyWepBuff.class) != null
				&& !((Hero) owner).subClass.is(HeroSubClass.PALADIN)) {
			return false;
		} else if (owner.buff(BodyForm.BodyFormBuff.class) != null
				&& owner.buff(BodyForm.BodyFormBuff.class).enchant() != null
				&& owner.buff(BodyForm.BodyFormBuff.class).enchant().getClass().equals(type)){
			return true;
		} else if (owner instanceof Hero && ((Hero) owner).belongings != null
				&& ((Hero) owner).belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing.class) != null
				&& ((Hero) owner).belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing.class).enchantment != null
				&& ((Hero) owner).belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing.class).enchantment.getClass() == type
				&& ((Hero) owner).belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing.class).isEquipped((Hero) owner)){
			return true;
		} else if (enchantment instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Universal
				&& type != com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Universal.class) {
			return ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Universal) enchantment).hasEnchant(type, owner); //toocruelold
		} else if (enchantment != null) {
			return enchantment.getClass() == type
					|| (enchantment instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.DoubleEnchant
						&& ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.DoubleEnchant) enchantment).has(type)); //Clover PD
		} else {
			return false;
		}
	}
	
	//these are not used to process specific enchant effects, so magic immune doesn't affect them
	public boolean hasGoodEnchant(){
		return enchantment != null && !enchantment.curse();
	}

	public boolean hasCurseEnchant(){
		return enchantment != null && enchantment.curse();
	}

	private static ItemSprite.Glowing HOLY = new ItemSprite.Glowing( 0xFFFF00 );

	@Override
	public ItemSprite.Glowing glowing() {
		if (isEquipped(Dungeon.hero) && !hasCurseEnchant() && Dungeon.hero.buff(HolyWeapon.HolyWepBuff.class) != null
				&& (!Dungeon.hero.subClass.is(HeroSubClass.PALADIN) || enchantment == null)){
			return HOLY;
		} else {
			if (enchantment == null && special != null) return special.glowing();
			return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.glowing() : null;
		}
	}

	//from Transformation PD, magic augment numbers
	public static int magicDamageMax() {
		return 10;
	}

	public static int magicReachBonus(int baseReach) {
		return baseReach < 2 ? 1 : 0;
	}

	public static float magicDelayMultiplier(int baseReach) {
		return baseReach > 1 ? 2f / 3f : 1f;
	}

	public int weaponTier() {
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) return ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) this).tier;
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon) return ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon) this).tier;
		return 0;
	}

	//from Transformation PD
	public Enchantment getEnchant(){
		return enchantment;
	}

	//toocruelold, the enchantment of this type, also from inside No Rest's Universal
	@SuppressWarnings("unchecked")
	public <T extends Enchantment> T getEnchant( Class<? extends T> type ){
		if (enchantment instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Universal
				&& type != com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Universal.class) {
			return ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged.Universal) enchantment).getEnchant(type);
		}
		if (enchantment != null && enchantment.getClass() == type) return (T) enchantment;
		return null;
	}

	//toocruelold, the No Rest curses that keep a buff on whoever holds the weapon
	@Override
	public void activate( Char ch ) {
		super.activate( ch );
		com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.activate( enchantment, ch );
	}

	public static abstract class Enchantment implements Bundlable {

		public static final Class<?>[] common = new Class<?>[]{
				Blazing.class, Chilling.class, Kinetic.class, Shocking.class, Venomous.class,
				//Lovecraft PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Midas.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Stunning.class
		};

		public static final Class<?>[] uncommon = new Class<?>[]{
				Blocking.class, Blooming.class, Eldritch.class, Elastic.class,
				Lucky.class, Projecting.class, Unstable.class, Vorpal.class,
				//Lovecraft PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Exploding.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Friendship.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Glowing.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Hunting.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Sting.class,
				//xun, Xun's PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Peaceful.class,
				//torment, Torment PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Impulse.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Soporific.class
		};

		public static final Class<?>[] rare = new Class<?>[]{
				Corrupting.class, Crystal.class, Grim.class, Vampiric.class,
				//Lovecraft PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Holy.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.TimeFreezing.class,
				//Elektrocheckers PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corroding.class,
				//xun, Xun's PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Alienating.class,
				//shutter, Shutter PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.BetterBlocking.class
		};

		public static final float[] typeChances = new float[]{
				50, //10% each
				40, //5%  each
				10  //2.5% each
		};

		public static final Class<?>[] curses = new Class<?>[]{
				Annoying.class, Displacing.class, Dazzling.class, Explosive.class, Friendly.class,
				Polarized.class, Pressurized.class, Sacrificial.class, Wayward.class, Wondrous.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Leech.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Binding.class,
				//Lovecraft PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Menacing.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Blowback.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Cowardice.class,
				//lustrous, Lustrous PD
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Chaotic.class,
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Necromantic.class
		};
			
		public abstract int proc( Weapon weapon, Char attacker, Char defender, int damage );

		//from Transformation PD, a weapon ability can force one enchantment to proc
		private static final ThreadLocal<Enchantment> forcedProc = new ThreadLocal<>();

		protected boolean procChance( float chance ){
			return isForcedProc() || Random.Float() < chance;
		}

		protected boolean isForcedProc(){
			return this == forcedProc.get();
		}

		public static void forceProc( Enchantment enchantment ){
			forcedProc.set( enchantment );
		}

		public static void clearForcedProc( Enchantment enchantment ){
			if (forcedProc.get() == enchantment) forcedProc.remove();
		}

		protected float procChanceMultiplier( Char attacker ){
			return genericProcChanceMultiplier( attacker );
		}

		public static float genericProcChanceMultiplier( Char attacker ){
			float multi = RingOfArcana.enchantPowerMultiplier(attacker);
			multi *= com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfNahida.enchantPowerMultiplier(attacker); //ringed
			Berserk rage = attacker.buff(Berserk.class);
			if (rage != null) {
				multi = rage.enchantFactor(multi);
			}
			multi = com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RearrangedWeapons.procChance(attacker, multi); //rearranged
			multi += com.shatteredpixel.shatteredpixeldungeon.actors.hero.ClairvoyantHero.procBonus(attacker); //clairvoyant, the Channeller
			multi = com.shatteredpixel.shatteredpixeldungeon.RBAHooks.enchantFactor(attacker, multi); //rebluearchive, bullet mods

			if (attacker.buff(RunicBlade.RunicSlashTracker.class) != null){
				multi += attacker.buff(RunicBlade.RunicSlashTracker.class).boost;
				attacker.buff(RunicBlade.RunicSlashTracker.class).detach();
			}

			if (attacker.buff(Smite.SmiteTracker.class) != null){
				multi += 3f;
			}

			if (attacker.buff(ElementalStrike.DirectedPowerTracker.class) != null){
				multi += attacker.buff(ElementalStrike.DirectedPowerTracker.class).enchBoost;
				attacker.buff(ElementalStrike.DirectedPowerTracker.class).detach();
			}

			if (attacker.buff(Talent.SpiritBladesTracker.class) != null
					&& ((Hero)attacker).pointsInTalent(Talent.SPIRIT_BLADES) == 4){
				multi += 0.1f;
			}
			if (attacker.buff(Talent.StrikingWaveTracker.class) != null
					&& ((Hero)attacker).pointsInTalent(Talent.STRIKING_WAVE) == 4){
				multi += 0.2f;
			}

			multi = com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.procChance(attacker, multi); //scorched, Arcanesmith
			multi = com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.procChance(attacker, multi); //scorched, Catalyst Mk2
			return multi;
		}

		public String name() {
			if (!curse())
				return name( Messages.get(this, "enchant"));
			else
				return name( Messages.get(Item.class, "curse"));
		}

		public String name( String weaponName ) {
			return Messages.get(this, "name", weaponName);
		}

		public String desc() {
			return Messages.get(this, "desc");
		}

		public boolean curse() {
			return false;
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
		}

		//Matt Edition. A curse that returns false here survives upgrades
		public boolean removableByUpgrade() {
			return true;
		}

		public abstract ItemSprite.Glowing glowing();
		
		@SuppressWarnings("unchecked")
		public static Enchantment random( Class<? extends Enchantment> ... toIgnore ) {
			switch(Random.chances(typeChances)){
				case 0: default:
					return randomCommon( toIgnore );
				case 1:
					return randomUncommon( toIgnore );
				case 2:
					return randomRare( toIgnore );
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomCommon( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(common));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) enchants.removeIf(c -> !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.isOriginal(c)); //a copy from GitHub, see ModsUnlock
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomUncommon( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(uncommon));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) enchants.removeIf(c -> !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.isOriginal(c)); //a copy from GitHub, see ModsUnlock
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomRare( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(rare));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) enchants.removeIf(c -> !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.isOriginal(c)); //a copy from GitHub, see ModsUnlock
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}

		@SuppressWarnings("unchecked")
		public static Enchantment randomCurse( Class<? extends Enchantment> ... toIgnore ){
			//toocruelold, Ain't No Rest For the Wicked
			if (com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.noRest()) return com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.randomCurse(Arrays.asList(toIgnore));
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(curses));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) enchants.removeIf(c -> !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.isOriginal(c)); //a copy from GitHub, see ModsUnlock
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
	}
}
