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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AdrenalineSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HoldFast;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MpRegen;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PhysicalEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BodyForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HallowedGround;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWard;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Smite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EscapeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ThirteenLeafClover;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.WeakFloorRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.WelcomeScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ImpSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTradeItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;

public class Hero extends Char {

	{
		actPriority = HERO_PRIO;
		
		alignment = Alignment.ALLY;
	}
	
	public static final int MAX_LEVEL = 30;

	public static final int STARTING_STR = 10;
	
	private static final float TIME_TO_REST		    = 1f;
	private static final float TIME_TO_SEARCH	    = 2f;
	private static final float HUNGER_FOR_SEARCH	= 6f;
	
	public HeroClass heroClass = HeroClass.ROGUE;
	public HeroSubClass subClass = HeroSubClass.NONE;

	//Magic Ling PD, assassins and freerunners count as each other
	public boolean isSubclass(HeroSubClass sc) {
		if (this.subClass.is(HeroSubClass.ASSASSIN) || this.subClass.is(HeroSubClass.FREERUNNER)) return true;
		return sc == this.subClass;
	}
	public ArmorAbility armorAbility = null;
	public ArrayList<LinkedHashMap<Talent, Integer>> talents = new ArrayList<>();
	public LinkedHashMap<Talent, Talent> metamorphedTalents = new LinkedHashMap<>();
	
	//public so quest rewards ported from Devoted Pixel Dungeon can raise them
	public int attackSkill = 10;
	public int defenseSkill = 5;

	public boolean ready = false;
	//SPS compat. Set by the SPS Strength Down buff, nothing here reads it.
	public boolean weakened = false;
	public boolean damageInterrupt = true;
	public HeroAction curAction = null;
	public HeroAction lastAction = null;

	//reference to the enemy the hero is currently in the process of attacking
	private Char attackTarget;

	public Char enemy(){
		return attackTarget;
	}

	//from Transformation PD, a weapon ability picks the enemy before it attacks
	public void chooseEnemy( Char c ){
		attackTarget = c;
	}

	public boolean isResolvingAttackAction(){
		return false;
	}
	
	public boolean resting = false;
	
	public Belongings belongings;
	//greedy, swings every weapon the hero holds. Only ever more than one with the Shiva bangle worn
	public MultiWielding multiWielding = new MultiWielding( this );
	
	//Lovecraft PD sanity and knowledge. Mental health falls from horrors and rises from healing things.
	//At 0 the hero is insane and sometimes hurts themself when walking. Knowledge only counts up and down,
	//the mod's scroll and wand gating was left out.
	public int MHP = 10;
	public int MHT = 10;
	public int knowl = 0;

	public void reduceMentalHealth( int value ){
		if (value <= 0) return;
		MHP = Math.max( 0, MHP - value );
		if (sprite != null) sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.MENTAL, Messages.get(this, "redmentalh", value) );
		GLog.n( Messages.get(this, "redmentalh", value) );
	}

	public void increaseMentalHealth( int value ){
		if (value <= 0 || MHP >= MHT) return;
		MHP = Math.min( MHT, MHP + value );
		if (sprite != null) sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.MENTAL, Messages.get(this, "incmentalh", value) );
		GLog.p( Messages.get(this, "incmentalh", value) );
	}

	public boolean isInsane(){
		return MHP <= 0 && MHT > 0;
	}

	public int maxKnowl(){
		return 5 + lvl * 5;
	}

	/** Lovecraft PD gates scrolls and wands on knowledge, only in its worlds and never in a sandbox run with god mode. */
	public boolean knowledgeGated(){
		return Dungeon.level != null && !Dungeon.godMode()
				&& "lovecraft".equals( com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle.modKey( Dungeon.level ) );
	}

	public void gainKnowl( int amount ){
		if (amount <= 0) return;
		knowl = Math.min( maxKnowl(), knowl + amount );
		if (sprite != null) sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.MENTAL, Messages.get(this, "knowlplus", amount) );
	}

	public void loseKnowl( int amount ){
		if (amount <= 0) return;
		knowl = Math.max( 0, knowl - amount );
		if (sprite != null) sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.MENTAL, Messages.get(this, "knowlminus", amount) );
	}

	//summoning, what a level up gives in Summoning PD. Every hero gets one more attunement at level 6,
	//the Conjurer gets half a point every third level, 5 more mana and a new spell at levels 5, 7, 9, 11 and 15
	private void summoningLevelUp(){
		if (heroClass == HeroClass.CONJURER) {
			if (lvl % 3 == 0) attunement += 0.5f;
			maxMana += 5;
			com.shatteredpixel.shatteredpixeldungeon.items.Item spell = null;
			switch (lvl) {
				case 5: spell = new com.shatteredpixel.shatteredpixeldungeon.items.magic.Barrier(); break;
				case 7: spell = new com.shatteredpixel.shatteredpixeldungeon.items.magic.Wave(); break;
				case 9: spell = new com.shatteredpixel.shatteredpixeldungeon.items.magic.Shocker(); break;
				case 11: spell = new com.shatteredpixel.shatteredpixeldungeon.items.magic.Necro(); break;
				case 15: spell = new com.shatteredpixel.shatteredpixeldungeon.items.magic.Field(); break;
			}
			if (spell != null) spell.identify().collect();
		} else if (lvl == 6) {
			attunement++;
		}
	}

	//summoning, Summoning PD attunement (room for staff minions) and the Conjurer's mana for spells
	public float attunement = 1;
	public int mana = 0;
	public int maxMana = 0;

	public float usedAttunement(){
		float att = 0;
		if (Dungeon.level == null) return 0;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs){
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.minions.Minion){
				att += ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.minions.Minion) mob).attunement;
			}
		}
		return att;
	}

	public float maxAttunement(){
		float boost = 0f;
		com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.roseRecharge rose = buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.roseRecharge.class);
		if (rose != null) boost = 0.5f * rose.itemLevel();
		return attunement + boost + (subClass == HeroSubClass.SOUL_REAVER ? 1 : 0);
	}

	//Cursed PD mana, spent by its Power items and refilled by MpRegen
	public int magicSkill = 5;
	public int MAX_MP = 10;
	public int MP = 10;

	public void increaseMagicSkill( int amount ){
		magicSkill += amount;
		MAX_MP = 5 + magicSkill;
	}

	public void loseMP( int amount, Object src ){
		MP -= amount;
		if (MP < 0) {
			int damage = -MP * (HT / 20);
			MP = 0;
			damage( damage, src );
		}
	}

	//Experienced PD, the Fate Lock's grinding mode turns experience into scrolls of upgrade
	public boolean grinding = false;
	public int totalExp = 0;

	public int STR;
	public int CakeUsed = 0; // Magic Ling cake, strength bonuses used
	
	public float awareness;
	
	public int lvl = 1;
	public int exp = 0;
	
	public int HTBoost = 0;
	public Item lastEaten; //Devoted PD's Devotee, the last food eaten decides what the Blood Vial does

	//Pixel Dungeon Reforged's Artificer. The Construct comes back 50 turns after it dies, and Pattern Recognition
	//remembers which potion kinds it has already half identified
	public int constructRespawnTimer = 0;
	public boolean doesConstructExist = false;
	public java.util.ArrayList<Class> PatternRecognitionPotions = new java.util.ArrayList<>();

	public void NotifyConstructDeath() {
		constructRespawnTimer = 50;
		doesConstructExist = false;
	}
	//Shittened PD's spray paint. Shittened redraws the hero's hair, this game tints the sprite a little instead.
	private com.shatteredpixel.shatteredpixeldungeon.mechanics.HairColor hairColor = com.shatteredpixel.shatteredpixeldungeon.mechanics.HairColor.DEFAULT;
	public com.shatteredpixel.shatteredpixeldungeon.mechanics.HairColor hairColor() { return hairColor; }
	public void hairColor(com.shatteredpixel.shatteredpixeldungeon.mechanics.HairColor color) { hairColor = color; }

	public float bountyhunterbuff = 0; //Devoted PD's bounty hunter, 3 max HP for each upgrade turned into hardening
	public int vitalityBonus = 0; //Matt Edition's Potion of Vitality, extra max HP on top of level and HTBoost
	public ArrayList<Perks.Perk> perks = new ArrayList<>(); //Experienced PD's perks

	private ArrayList<Mob> visibleEnemies;

	//This list is maintained so that some logic checks can be skipped
	// for enemies we know we aren't seeing normally, resulting in better performance
	public ArrayList<Mob> mindVisionEnemies = new ArrayList<>();

	public Hero() {
		super();

		HP = HT = com.shatteredpixel.shatteredpixeldungeon.RearrangedChallenges.baseHT(20); //rearranged, Superman
		STR = STARTING_STR;
		
		belongings = new Belongings( this );
		multiWielding = new MultiWielding( this ); //greedy

		visibleEnemies = new ArrayList<>();
	}
	
	public void updateHT( boolean boostHP ){
		int curHT = HT;
		
		if (heroClass == HeroClass.SLIMEGIRL){
			//Transformation PD, the Slime Girl is sturdier to start and gains more a level
			HT = 25 + 6*(lvl-1) + HTBoost;
		} else if (heroClass == HeroClass.DM400) {
			HT = 15 + 5*(lvl-1) + HTBoost;
		} else if (heroClass == HeroClass.CONJURER) {
			//summoning, the Conjurer is frail, 13 health and 3 more a level
			HT = 13 + 3*(lvl-1) + HTBoost;
		} else {
			HT = 20 + 5*(lvl-1) + HTBoost;
		}
		HT = RemixedHeroes.baseHT(this, HT); //reremixed, the Elf is frail
		HT = EchAdventurer.baseHT(this, HT); //ech, 13 health and 4.5 a level
		HT += SerenityCleric.bonusHT(this); //serenity, Strong Faith
		HT += com.shatteredpixel.shatteredpixeldungeon.SerenityPD.bonusHT(); //serenity, Hardier Heroes mode
		HT += BAHero.bonusHT(this); //bluearchive
		HT = com.shatteredpixel.shatteredpixeldungeon.RearrangedChallenges.baseHT(HT); //rearranged, Superman
		HT = com.shatteredpixel.shatteredpixeldungeon.actors.DerangedChar.heroHT(this, HT); //deranged, No HP
		if (subClass.is(HeroSubClass.WATERSLIME)){
			HT += (int) Math.round(0.5 * lvl * (1 + pointsInTalent(Talent.WATER_BODY)));
		}
		//Pixel Dungeon Reforged, x1.1 easy, x1.0 medium, x0.9 hard, x0.8 impossible
		HT += PusherHero.bonusHT(this); //pushpull, Echo of the Hose
		HT = Math.round(HT * (1.2f - 0.1f * Dungeon.difficulty));
		HT = com.shatteredpixel.shatteredpixeldungeon.Playstyles.maxHP(HT); //radar
		float multiplier = RingOfMight.HTMultiplier(this);
		HT = Math.round(multiplier * HT);
		HT = com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.maxHP(this, HT);

		if (buff(ElixirOfMight.HTBoost.class) != null){
			HT += buff(ElixirOfMight.HTBoost.class).boost();
		}
		HT += com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.bonusHT(this); //expanded, food health boost

		HT += vitalityBonus;
		HT += (int) (bountyhunterbuff * 3);
		HT += RearrangedHero.bonusHT(this); //rearranged
		if (subClass.is(HeroSubClass.DARKSLIME)){
			HT *= 0.8f;
		}
		HT = TransformationTalents.maxHP(this, HT); //Transformation PD talent catalog
		HT = RBAHero.maxHP(this, HT); //rebluearchive
		HT = com.shatteredpixel.shatteredpixeldungeon.MusicImplant.maxHP(this, HT); //musicimplant, sturdy, frail and satiation
		HT -= com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.soulPact(this); //expanded, soul pact
		if (HT < 1) HT = 1;

		if (boostHP){
			HP += Math.max(HT - curHT, 0);
		}
		HP = Math.min(HP, HT);
	}

	public int STR() {
		int strBonus = 0;

		strBonus += RingOfMight.strengthBonus( this );
		//Transformation PD's Falsehood Power, heavy gear is easier to carry
		if (hasTalent(Talent.FALSEHOOD_POWER)) strBonus += pointsInTalent(Talent.FALSEHOOD_POWER) + 2;
		
		AdrenalineSurge buff = buff(AdrenalineSurge.class);
		if (buff != null){
			strBonus += buff.boost();
		}

		if (hasTalent(Talent.STRONGMAN)){
			strBonus += (int)Math.floor(STR * (0.03f + 0.05f*pointsInTalent(Talent.STRONGMAN)));
		}
		strBonus += TransformationTalents.strBonus(this); //Transformation PD talent catalog
		strBonus += RBAHero.strBonus(this, STR); //rebluearchive
		strBonus += ScorchedHeretic.strBonus(this); //scorched, Ascetic
		strBonus += ScorchedAlchemist.strBonus(this); //scorched, Hydraulic Piston
		strBonus += ScorchedElementalist.strBonus(this); //scorched, Ember Blood
		strBonus += com.shatteredpixel.shatteredpixeldungeon.MusicImplant.strBonus(this); //musicimplant
		strBonus += com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.strBonus(this); //toocruelold, No Rest's Legendary

		//Matt Edition, Sin of Envy
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.ENVY) && belongings.totalItemsCount() <= 15) {
			strBonus += (int) com.shatteredpixel.shatteredpixeldungeon.SinEffects.envyMultiplier(this, true);
		}

		return STR + strBonus;
	}

	private static final String CLASS       = "class";
	private static final String SUBCLASS    = "subClass";
	private static final String ABILITY     = "armorAbility";

	private static final String ATTACK		= "attackSkill";
	private static final String DEFENSE		= "defenseSkill";
	private static final String STRENGTH	= "STR";
	private static final String GRINDING = "grinding";
	private static final String TOTAL_EXPERIENCE = "totalExp";
	private static final String MANA = "MP";
	private static final String MANA_MAX = "MAX_MP";
	private static final String MENTAL_HP = "mhp";
	private static final String MENTAL_HT = "mht";
	private static final String KNOWLEDGE = "knowl";
	private static final String MAGIC_SKILL = "magicSkill";
	private static final String LEVEL		= "lvl";
	private static final String EXPERIENCE	= "exp";
	private static final String HTBOOST     = "htboost";
	
	@Override
	public void storeInBundle( Bundle bundle ) {

		super.storeInBundle( bundle );
		ElementalTalents.store( bundle ); //elemental

		bundle.put( CLASS, heroClass );
		bundle.put( SUBCLASS, subClass );
		bundle.put( ABILITY, armorAbility );
		Talent.storeTalentsInBundle( bundle, this );
		
		bundle.put( ATTACK, attackSkill );
		bundle.put( DEFENSE, defenseSkill );
		
		bundle.put( STRENGTH, STR );
		bundle.put( MANA, MP );
		bundle.put( GRINDING, grinding );
		bundle.put( TOTAL_EXPERIENCE, totalExp );
		bundle.put( MANA_MAX, MAX_MP );
		//summoning
		bundle.put( "summ_attunement", attunement );
		bundle.put( "summ_mana", mana );
		bundle.put( "summ_max_mana", maxMana );
		bundle.put( MENTAL_HP, MHP );
		bundle.put( MENTAL_HT, MHT );
		bundle.put( KNOWLEDGE, knowl );
		bundle.put( MAGIC_SKILL, magicSkill );
		
		bundle.put( LEVEL, lvl );
		bundle.put( EXPERIENCE, exp );
		
		bundle.put( HTBOOST, HTBoost );
		if (necklaceRing != null) bundle.put( "necklaceBuff", necklaceRing ); //rearranged
		bundle.put( "justMoved", justMoved );
		bundle.put( "vitality_bonus", vitalityBonus );
		bundle.put( "bountyhunterbuff", bountyhunterbuff );
		bundle.put( "hair_color", hairColor );
		if (lastEaten != null) bundle.put( "last_eaten", lastEaten );
		bundle.put( "construct_respawn_timer", constructRespawnTimer );
		bundle.put( "pattern_recognition_potions", PatternRecognitionPotions.toArray( new Class[0] ) );
		Perks.storeInBundle( bundle, perks );

		belongings.storeInBundle( bundle );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {

		ElementalTalents.restore( bundle ); //elemental
		lvl = bundle.getInt( LEVEL );
		exp = bundle.getInt( EXPERIENCE );

		HTBoost = bundle.getInt(HTBOOST);
		//rearranged, the ring worn through the necklace trinket
		necklaceRing = (com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring) bundle.get("necklaceBuff");
		if (necklaceRing != null) {
			com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring.RingBuff ringBuff = necklaceRing.raBuff();
			ringBuff.attachTo( this );
			com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Necklace.buff = ringBuff;
		}
		justMoved = bundle.getBoolean("justMoved");
		vitalityBonus = bundle.getInt("vitality_bonus");
		bountyhunterbuff = bundle.getFloat("bountyhunterbuff");
		hairColor = bundle.contains("hair_color") ? bundle.getEnum( "hair_color", com.shatteredpixel.shatteredpixeldungeon.mechanics.HairColor.class ) : com.shatteredpixel.shatteredpixeldungeon.mechanics.HairColor.DEFAULT;
		lastEaten = bundle.contains("last_eaten") ? (Item) bundle.get("last_eaten") : null;
		constructRespawnTimer = bundle.getInt( "construct_respawn_timer" );
		PatternRecognitionPotions.clear();
		if (bundle.contains("pattern_recognition_potions")) {
			for (Class c : bundle.getClassArray( "pattern_recognition_potions" )) if (c != null) PatternRecognitionPotions.add( c );
		}
		Perks.restoreFromBundle( bundle, perks );

		super.restoreFromBundle( bundle );

		heroClass = bundle.getEnum( CLASS, HeroClass.class );
		subClass = bundle.getEnum( SUBCLASS, HeroSubClass.class );
		armorAbility = (ArmorAbility)bundle.get( ABILITY );
		Talent.restoreTalentsFromBundle( bundle, this );
		TransformationTalents.onRestore( this );
		
		attackSkill = bundle.getInt( ATTACK );
		defenseSkill = bundle.getInt( DEFENSE );
		
		STR = bundle.getInt( STRENGTH );

		belongings.restoreFromBundle( bundle );

		grinding = bundle.getBoolean( GRINDING );
		totalExp = bundle.getInt( TOTAL_EXPERIENCE );

		if (bundle.contains( MENTAL_HT )) {
			MHP = bundle.getInt( MENTAL_HP );
			MHT = bundle.getInt( MENTAL_HT );
			knowl = bundle.getInt( KNOWLEDGE );
		}
		if (bundle.contains( MANA_MAX )) {
			MP = bundle.getInt( MANA );
			MAX_MP = bundle.getInt( MANA_MAX );
			magicSkill = bundle.getInt( MAGIC_SKILL );
		}
		if (buff( MpRegen.class ) == null && !com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) Buff.affect( this, MpRegen.class );
		//summoning
		if (bundle.contains( "summ_attunement" )) {
			attunement = bundle.getFloat( "summ_attunement" );
			mana = bundle.getInt( "summ_mana" );
			maxMana = bundle.getInt( "summ_max_mana" );
		}
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.level = bundle.getInt( LEVEL );
		info.str = bundle.getInt( STRENGTH );
		info.exp = bundle.getInt( EXPERIENCE );
		info.hp = bundle.getInt( Char.TAG_HP );
		info.ht = bundle.getInt( Char.TAG_HT );
		info.shld = bundle.getInt( Char.TAG_SHLD );
		info.heroClass = bundle.getEnum( CLASS, HeroClass.class );
		info.subClass = bundle.getEnum( SUBCLASS, HeroSubClass.class );
		Belongings.preview( info, bundle );
	}

	public boolean hasTalent( Talent talent ){
		return pointsInTalent(talent) > 0;
	}

	//Transformation PD, the points put in without counting anything that borrows them
	//Transformation PD's negative talents, the fewer points put in, the stronger the curse (2 points cancel it)
	public int pointsNegative( Talent talent ){
		if (talent == null) return 0;
		for (LinkedHashMap<Talent, Integer> tier : talents){
			Integer pts = tier.get(talent);
			if (pts != null) return Math.max(0, talent.maxPoints() - pts);
		}
		return 0;
	}

	//Transformation PD, the Duelist's weapon abilities for everyone (a package from its Dongyusangyu gives it)
	private boolean martialMastery = false;

	public void grantMartialMastery() {
		martialMastery = true;
	}

	public boolean hasMartialMastery() {
		return martialMastery;
	}

	public int rawTalentPoints( Talent talent ){
		return pointsInTalent( talent );
	}

	//xun, Xun's PD's elixir of crash course raises the base skills the way a level up does
	public void xunIncSkills(int attack, int defense){
		attackSkill += attack;
		defenseSkill += defense;
	}

	public int pointsInTalent( Talent talent ){
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				if (f == talent) {
					int pts = tier.get(f);
					//transformation, the Revelation spell lifts every positive talent by one point for a while
					if (pts > 0 && buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Revelation.RevelationBuff.class) != null
							&& talent.type() != Talent.TalentType.NEGATIVE) {
						pts = Math.min(pts + 1, talent.maxPoints());
					}
					return pts;
				}
			}
		}
		//deranged, the Rat King's talents stand for other heroes' talents
		if (heroClass == HeroClass.RAT_KING) return DerangedKing.borrowedPoints(this, talent);
		if (heroClass == HeroClass.ECH_ADVENTURER) return EchAdventurer.borrowedPoints(this, talent); //ech
		return 0;
	}

	public void upgradeTalent( Talent talent ){
		for (LinkedHashMap<Talent, Integer> tier : talents){
			for (Talent f : tier.keySet()){
				if (f == talent) tier.put(talent, tier.get(talent)+1);
			}
		}
		Talent.onTalentUpgraded(this, talent);
		DerangedKing.onTalentUpgraded(this, talent); //deranged
		EchAdventurer.onTalentUpgraded(this, talent); //ech
	}

	public int talentPointsSpent(int tier){
		int total = 0;
		for (int i : talents.get(tier-1).values()){
			total += i;
		}
		return total;
	}

	public int talentPointsAvailable(int tier){
		if (heroClass == HeroClass.RAT_KING) return DerangedKing.talentPointsAvailable(this, tier); //deranged
		if (lvl < (Talent.tierLevelThresholds[tier] - 1)
			|| (tier == 3 && subClass == HeroSubClass.NONE && heroClass != HeroClass.FREEMAN)
			|| (tier == 4 && armorAbility == null)) {
			return 0;
		} else if (lvl >= Talent.tierLevelThresholds[tier+1]){
			return Talent.tierLevelThresholds[tier+1] - Talent.tierLevelThresholds[tier] - talentPointsSpent(tier) + bonusTalentPoints(tier);
		} else {
			return 1 + lvl - Talent.tierLevelThresholds[tier] - talentPointsSpent(tier) + bonusTalentPoints(tier);
		}
	}

	public int bonusTalentPoints(int tier){
		if (lvl < (Talent.tierLevelThresholds[tier]-1)
				|| (tier == 3 && subClass == HeroSubClass.NONE && heroClass != HeroClass.FREEMAN)
				|| (tier == 4 && armorAbility == null)) {
			return 0;
		} else if (buff(PotionOfDivineInspiration.DivineInspirationTracker.class) != null
					&& buff(PotionOfDivineInspiration.DivineInspirationTracker.class).isBoosted(tier)) {
			return Math.max(2, com.shatteredpixel.shatteredpixeldungeon.items.ancientrunes.ElektroHooks.bonusTalentPoints(this, tier)) + RearrangedHero.bonusTalentPoints(this, tier); //elektro, Propagation rune
		} else {
			return com.shatteredpixel.shatteredpixeldungeon.items.ancientrunes.ElektroHooks.bonusTalentPoints(this, tier) + RearrangedHero.bonusTalentPoints(this, tier); //rearranged, the Elixir of Talent. elektro, Propagation rune
		}
	}
	
	public String className() {
		return subClass == null || subClass == HeroSubClass.NONE ? heroClass.title() : subClass.title();
	}

	@Override
	public String name(){
		if (buff(HeroDisguise.class) != null) {
			return buff(HeroDisguise.class).getDisguise().title();
		} else {
			return className();
		}
	}

	@Override
	public void hitSound(float pitch) {
		if (!RingOfForce.fightingUnarmed(this)) {
			belongings.attackingWeapon().hitSound(pitch);
		} else if (RingOfForce.getBuffedBonus(this, RingOfForce.Force.class) > 0) {
			//pitch deepens by 2.5% (additive) per point of strength, down to 75%
			super.hitSound( pitch * GameMath.gate( 0.75f, 1.25f - 0.025f*STR(), 1f) );
		} else {
			super.hitSound(pitch * 1.1f);
		}
	}

	@Override
	public boolean blockSound(float pitch) {
		//greedy, every hand helps turn a blow aside
		if ( multiWielding.active() && multiWielding.weaponDefenseFactor(this) >= 4 ){
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, pitch);
			return true;
		}
		if ( belongings.weapon() != null && belongings.weapon().defenseFactor(this) >= 4 ){
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, pitch);
			return true;
		}
		return super.blockSound(pitch);
	}

	//Transformation PD. The buffs and action buttons that come with a subclass. Called when the subclass is chosen and when a run loads.
	public void ensureSubclassBuffs() {
		XunHeroes.ensureBuffs(this); //xun
		//rearranged, the buffs that run Re-ARranged's subclasses
		if (subClass.is(HeroSubClass.ENGINEER)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Build.class);
		if (subClass.is(HeroSubClass.HORSEMAN) && buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HorseRiding.class) == null) {
			Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HorseRiding.class).set();
		}
		if (subClass.is(HeroSubClass.CRUSADER)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pray.class);
		if (subClass.is(HeroSubClass.MEDICALOFFICER)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Command.class);
		if (subClass.is(HeroSubClass.SHARPSHOOTER)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SharpShooterBuff.class);
		if (subClass.is(HeroSubClass.PIOUS)) {
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason reason = Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason.class);
			com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.setAction(reason);
		}
		if (subClass.is(HeroSubClass.DARKSLIME)) {
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DarkHook darkHook = Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DarkHook.class);
			if (buff(Talent.DarkHookCooldown.class) == null) {
				com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.setAction(darkHook);
			} else {
				com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.clearAction(darkHook);
			}
		}
		if (subClass.is(HeroSubClass.COMBATMASTER)) {
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FightStance fightStance = Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FightStance.class);
			com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.setAction(fightStance);
		}
		if (subClass.is(HeroSubClass.NINJA_MASTER)) {
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy ninjaEnergy = Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy.class);
			com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator.setAction(ninjaEnergy);
		}
	}

	@Override
	protected void onAttackResolved( Char target, boolean hit, int damageDealt, DamageTag... damageTags ) {
		super.onAttackResolved( target, hit, damageDealt, damageTags );
		KindOfWeapon wep = belongings.attackingWeapon();
		if (wep != null) wep.onAttackResolved( this, target, hit, damageDealt, damageTags );
	}

	private boolean directAttackDamageInProgress;

	public void beginDirectAttackDamage() { directAttackDamageInProgress = true; }
	public void endDirectAttackDamage() { directAttackDamageInProgress = false; }
	public boolean directAttackDamageInProgress() { return directAttackDamageInProgress; }

	public void live() {
		java.util.ArrayList<Class<? extends Buff>> rbaKeep = RBAHero.liveKeep(this); //rebluearchive
		for (Buff b : buffs()){
			if (!b.revivePersists) b.detach();
		}
		RBAHero.liveRestore(this, rbaKeep); //rebluearchive
		Buff.affect( this, Regeneration.class );
		Buff.affect( this, Hunger.class );
		//Matt Edition, sins and the consuming greed challenge
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.GREED)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Greed.class);
		if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.CONSUMING_GREED)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ConsumingGreed.class);
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AliceThresholdBuff.start(this); //ringed, the Threshold Line challenge
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.SLOTH)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sloth.class);
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.PRIDE)) Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class);
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) Buff.affect( this, MpRegen.class );
		com.shatteredpixel.shatteredpixeldungeon.actors.DerangedChar.live(this); //deranged, Forget Path
		//Dragonic PD, the Dragon Knight sears raw meat
		if (heroClass == HeroClass.DRAGONKNIGHT) Buff.affect( this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sear.class );
		ensureSubclassBuffs();
		com.shatteredpixel.shatteredpixeldungeon.TooCruel.heroLive(this); //toocruel
		com.shatteredpixel.shatteredpixeldungeon.MusicImplant.heroLive(this); //musicimplant
	}
	
	public int tier() {
		int dm = AddedDM.tier( this ); //added, his plating counts by the way he took
		if (dm >= 0) return dm;
		Armor armor = belongings.armor();
		if (armor instanceof ClassArmor){
			return ScorchedHeretic.demonForm(this) || ScorchedAlchemist.exoForm(this) ? 7 : 6; //scorched, Metamorphosis and the exoskeleton have their own row
		} else if (armor != null){
			//only picks the hero's look, the sheets have rows 0 to 6 and some mod armors go past tier 6
			return Math.max( 0, Math.min( armor.tier, 6 ) );
		} else {
			return 0;
		}
	}
	
	//summoning, Summoning PD's thrown knife hits with a melee weapon from range
	public boolean shoot( Char enemy, com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon weapon ) {
		attackTarget = enemy;
		KindOfWeapon equipped = belongings.weapon;
		belongings.weapon = weapon;
		boolean hit = enemy.alignment != Alignment.ALLY && attack( enemy );
		Invisibility.dispel();
		belongings.weapon = equipped;
		attackTarget = null;
		return hit;
	}

	public boolean shoot( Char enemy, MissileWeapon wep ) {
		return shoot( enemy, wep, 1f, 0, 1f );
	}

	//bluearchive, Blue Archive PD's guns shoot with damage and accuracy multipliers
	public boolean shoot( Char enemy, MissileWeapon wep, float dmgMulti, float dmgBonus, float accMulti ) {

		attackTarget = enemy;
		boolean wasEnemy = enemy.alignment == Alignment.ENEMY
				|| (enemy instanceof Mimic && enemy.alignment == Alignment.NEUTRAL);

		//temporarily set the hero's weapon to the missile weapon being used
		//TODO improve this!
		belongings.thrownWeapon = wep;
		dmgMulti = BAHero.critMulti(this, wep, dmgMulti); //bluearchive
		boolean hit = attack( enemy, dmgMulti, dmgBonus, accMulti );
		Invisibility.dispel();
		belongings.thrownWeapon = null;

		if (hit && subClass.is(HeroSubClass.GLADIATOR) && wasEnemy){
			Buff.affect( this, Combo.class ).hit( enemy );
		}

		if (hit && heroClass.is(HeroClass.DUELIST) && wasEnemy){
			Buff.affect( this, Sai.ComboStrikeTracker.class).addHit( attackTarget );
		}

		attackTarget = null;
		return hit;
	}
	
	@Override
	public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti) {
		KindOfWeapon tfWep = belongings.attackingWeapon();
		com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon tfMelee = tfWep instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon ? (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) tfWep : null;
		if (tfMelee != null) tfMelee.beforeHeroAttack(this, enemy);
		boolean result = super.attack(enemy, dmgMulti, dmgBonus, accMulti);
		if (tfMelee != null) { tfMelee.afterHeroAttack(this, enemy, result); tfMelee.afterHeroAttackDelayResolved(this); }
		if (!(belongings.attackingWeapon() instanceof MissileWeapon)){
			if (buff(Talent.PreciseAssaultTracker.class) != null){
				buff(Talent.PreciseAssaultTracker.class).detach();
			} else if (buff(Talent.LiquidAgilACCTracker.class) != null
						&& buff(Talent.LiquidAgilACCTracker.class).uses <= 0){
				buff(Talent.LiquidAgilACCTracker.class).detach();
			}
		}
		RBAHero.afterAttack(this); //rebluearchive
		return result;
	}

	@Override
	public int attackSkill( Char target ) {
		KindOfWeapon wep = belongings.attackingWeapon();

		if (com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.guaranteedHit(this)) {
			return INFINITE_ACCURACY;
		}
		if (RBAHero.infiniteAccuracy(this, wep)) return INFINITE_ACCURACY; //rebluearchive, Mari's light bullets

		float accuracy = 1;
		accuracy *= RingOfAccuracy.accuracyMultiplier( this );
		accuracy *= com.shatteredpixel.shatteredpixeldungeon.TrapDungeon.accuracy( this ); //trap dungeon armor
		accuracy *= com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.accuracy( this );
		if (ScorchedAlchemist.ownAccuracy(wep)) return (int)(attackSkill * accuracy * ((MissileWeapon)wep).accuracyFactor(this, target)); //scorched, pistol shots
		//Shittened PD, being well fed makes the hero a little better at everything
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Satisfied.class) != null) {
			accuracy *= 1f + buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Satisfied.class).statBoost();
		}
		
		//precise assault and liquid agility
		if (!(wep instanceof MissileWeapon)) {
			if ((hasTalent(Talent.PRECISE_ASSAULT) || hasTalent(Talent.LIQUID_AGILITY))
					//does not trigger on ability attacks
					&& belongings.abilityWeapon != wep && buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) == null){

				//non-duelist benefit for precise assault, can stack with liquid agility
				if (!heroClass.is(HeroClass.DUELIST)) {
					//persistent +10%/20%/30% ACC for other heroes
					accuracy *= 1f + 0.1f * pointsInTalent(Talent.PRECISE_ASSAULT);
				}

				if ((wep instanceof Flail || com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.isSpinFlail(wep)) && buff(Flail.SpinAbilityTracker.class) != null){
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (wep instanceof Crossbow && buff(Crossbow.ChargedShot.class) != null){
					//do nothing, this is not a regular attack so don't consume talent fx
				} else if (buff(Talent.PreciseAssaultTracker.class) != null) {
					// 2x/5x/inf. ACC for duelist if she just used a weapon ability
					switch (pointsInTalent(Talent.PRECISE_ASSAULT)){
						default: case 1:
							accuracy *= 2; break;
						case 2:
							accuracy *= 5; break;
						case 3:
							accuracy *= Float.POSITIVE_INFINITY; break;
					}
				} else if (buff(Talent.LiquidAgilACCTracker.class) != null){
					// 3x/inf. ACC, depending on talent level
					accuracy *= pointsInTalent(Talent.LIQUID_AGILITY) == 2 ? Float.POSITIVE_INFINITY : 3f;
					Talent.LiquidAgilACCTracker buff = buff(Talent.LiquidAgilACCTracker.class);
					buff.uses--;
				}
			}
		} else {
			if (buff(Momentum.class) != null && buff(Momentum.class).freerunning()){
				accuracy *= 1f + pointsInTalent(Talent.PROJECTILE_MOMENTUM)/2f;
			}
		}

		if (buff(Scimitar.SwordDance.class) != null){
			accuracy *= 1.50f;
		}
		accuracy *= Talent.stanceFactor(this, 0);
		accuracy = SummoningHooks.accuracy(this, target, wep, accuracy); //summoning
		//Transformation PD, the Friar
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer.HolyPrayerBlessing.class) != null){
			accuracy *= buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason.class) != null && hasTalent(Talent.HUMAN_GLORY)){
			accuracy *= 1f + 0.1f * pointsInTalent(Talent.HUMAN_GLORY);
		}
		if (BAHero.doubleTap(this, target, wep)) return INFINITE_ACCURACY; //bluearchive
		accuracy = BAHero.accuracy(this, target, wep, accuracy); //bluearchive
		accuracy = RearrangedHero.accuracy(this, wep, accuracy); //rearranged
		accuracy = RBAHero.accuracy(this, wep, accuracy); //rebluearchive
		if (accuracy == Float.POSITIVE_INFINITY) return INFINITE_ACCURACY;
		int rbaSkill = attackSkill + RBAHero.accuracyBonus(this); //rebluearchive, Noa's Taking Aim
		accuracy *= XunHeroes.accuracyFactor(this) * XunTalents.accuracy(this, target); //xun
		accuracy *= com.shatteredpixel.shatteredpixeldungeon.MusicImplant.accuracyFactor(this); //musicimplant, horror

		if (!RingOfForce.fightingUnarmed(this)) {
			accuracy *= TransformationTalents.accuracy(this, target); //Transformation PD talent catalog
			return Math.max(1, Math.round(rbaSkill * accuracy * wep.accuracyFactor( this, target )));
		} else {
			return Math.max(1, Math.round(rbaSkill * accuracy * TransformationTalents.accuracy(this, target)));
		}
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		int skill = defenseSkillBase(enemy);
		return skill >= INFINITE_EVASION ? skill : com.shatteredpixel.shatteredpixeldungeon.DeisticPD.defenseSkill(skill); //deistic, wraith
	}

	private int defenseSkillBase( Char enemy ) {

		if (buff(Combo.ParryTracker.class) != null){
			if (canAttack(enemy) && !isCharmedBy(enemy)){
				Buff.affect(this, Combo.RiposteTracker.class).enemy = enemy;
			}
			return INFINITE_EVASION;
		}

		if (buff(RoundShield.GuardTracker.class) != null){
			return INFINITE_EVASION;
		}

		if (ElementalTalents.fluidMovesDodge(this)){ //elemental, Fluid Moves
			return INFINITE_EVASION;
		}

		//rearranged, the nunchaku's parry and the Slayer's evasive move
		if (RearrangedHero.dodgesEverything(this, enemy)) return INFINITE_EVASION;
		if (RBAHero.dodges(this, enemy)) return INFINITE_EVASION; //rebluearchive

		if (TransformationBossTalents.phantomDodge(this)) return INFINITE_EVASION; //transformation, Phantom Step
		if (TransformationTalents.skilledParry(this)) return INFINITE_EVASION; //transformation, Skilled Parry
		
		//Reforged's Quick Calibration, eating makes the next hits easy to dodge
		if (buff(Talent.ArtificerFoodEvasionBonus.class) != null){
			if (pointsInTalent(Talent.QUICK_CALIBRATION) == 2 || Random.Int(4) == 0){
				return INFINITE_EVASION;
			}
		}

		if (SerenityCleric.luckyDodge(this)) return INFINITE_EVASION; //serenity, Blessing of Luck

		float evasion = defenseSkill;
		evasion += SerenityCleric.dexterity(this); //serenity, Blessing of Dexterity

		evasion *= RingOfEvasion.evasionMultiplier( this );
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Satisfied.class) != null) evasion *= 1f + buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Satisfied.class).statBoost();
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.class) != null) evasion *= (1.0f + (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.multiplier(this) - 1.0f) / 2f); //Halved for evasion
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ketchup.class) != null) evasion *= 0.8f;

		if (buff(Talent.LiquidAgilEVATracker.class) != null){
			if (pointsInTalent(Talent.LIQUID_AGILITY) == 1){
				evasion *= 3f;
			} else if (pointsInTalent(Talent.LIQUID_AGILITY) == 2){
				return INFINITE_EVASION;
			}
		}

		if (buff(Quarterstaff.DefensiveStance.class) != null){
			evasion *= 3;
		}

		evasion *= Talent.stanceFactor(this, 1);
		evasion *= BAHero.evasionMulti(this); //bluearchive
		//Transformation PD, the Friar
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Ecstasy.class) != null){
			evasion *= 0.5f;
		}
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer.HolyPrayerBlessing.class) != null){
			evasion *= buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer.HolyPrayerBlessing.class).accuracyAndEvasionFactor();
		}
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason.class) != null && hasTalent(Talent.HUMAN_GLORY)){
			evasion *= 1f + 0.1f * pointsInTalent(Talent.HUMAN_GLORY);
		}
		evasion = RearrangedHero.evasion(this, evasion); //rearranged
		evasion = RBAHero.evasion(this, evasion); //rebluearchive
		
		evasion *= TransformationTalents.innerPeace(this); //transformation, Inner Peace
		evasion *= com.shatteredpixel.shatteredpixeldungeon.MusicImplant.evasionFactor(this); //musicimplant
		evasion += TransformationTalents.evasionBonus(this); //Transformation PD talent catalog
		evasion += SummoningHooks.evasion(this); //summoning

		if (paralysed > 0) {
			evasion /= 2;
		}

		if (belongings.armor() != null) {
			evasion = belongings.armor().evasionFactor(this, evasion);

			//stone specifically overrides to 0 always, guaranteed hit
			if (belongings.armor().hasGlyph(Stone.class, this) && !Stone.testingEvasion()){
				return 0;
			}
		}

		//greedy, the shiva bangle makes a bare handed hero harder to hit
		if (buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class) != null
				&& belongings.attackingWeapon() == null) {
			evasion += buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class).evasionBonus();
		}

		//Ryuse's PD, armor worn in extra slots
		for (Armor extra : belongings.extraArmorsWorn()) {
			evasion = extra.evasionFactor(this, evasion);
		}
		evasion = RearrangedHero.evasionAfterArmor(this, evasion); //rearranged

		if (perks.contains(Perks.Perk.PROTEIN_INFUSION) && buff(Hunger.class) != null){
			//Experienced PD. Up to 1.5x evasion depending on how well fed the hero is
			float hunger = buff(Hunger.class).hunger();
			evasion *= 1f + 0.5f*((Hunger.STARVING - hunger)/Hunger.STARVING);
		}
		evasion *= XunHeroes.evasionFactor(this); //xun

		//Matt Edition, bulky cannot dodge, envy slows evasion along with speed
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bulky.class) != null) return 0;
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.ENVY)) evasion *= Math.min(1f, com.shatteredpixel.shatteredpixeldungeon.SinEffects.envyMultiplier(this, false) * 0.9f);

		return Math.max(1, Math.round(evasion));
	}

	@Override
	public String defenseVerb() {
		Combo.ParryTracker parry = buff(Combo.ParryTracker.class);
		if (parry != null){
			parry.parried = true;
			if (buff(Combo.class) == null || buff(Combo.class).getComboCount() < 9 || pointsInTalent(Talent.ENHANCED_COMBO) < 2){
				parry.detach();
			}
			return Messages.get(Monk.class, "parried");
		}

		if (buff(RoundShield.GuardTracker.class) != null){
			buff(RoundShield.GuardTracker.class).hasBlocked = true;
			BuffIndicator.refreshHero();
			Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			return Messages.get(RoundShield.GuardTracker.class, "guarded");
		}

		if (buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class).detach();
			if (sprite != null && sprite.visible) {
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			}
			return Messages.get(Monk.class, "parried");
		}

		//rearranged
		String raVerb = RearrangedHero.defenseVerb(this);
		if (raVerb != null) return raVerb;
		String rbaVerb = RBAHero.defenseVerb(this); //rebluearchive
		if (rbaVerb != null) return rbaVerb;

		return super.defenseVerb();
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll();
		dr += com.shatteredpixel.shatteredpixeldungeon.SmashedSouls.drBonus(this, dr); //smashed, Titan Skin
		//Dragonic PD, Fortify hardens the skin
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Fortify.class) != null) dr += Random.NormalIntRange(1, 2 + Dungeon.depth / 4);

		if (belongings.armor() != null) {
			int armDr = Random.NormalIntRange( belongings.armor().DRMin(), belongings.armor().DRMax());
			if (STR() < belongings.armor().STRReq()){
				armDr -= 2*(belongings.armor().STRReq() - STR());
			}
			if (armDr > 0) dr += armDr;
		}
		//Ryuse's PD, armor worn in extra slots
		for (Armor extra : belongings.extraArmorsWorn()) {
			int armDr = Random.NormalIntRange( extra.DRMin(), extra.DRMax());
			if (STR() < extra.STRReq()){
				armDr -= 2*(extra.STRReq() - STR());
			}
			if (armDr > 0) dr += armDr;
		}
		if (belongings.weapon() != null && !RingOfForce.fightingUnarmed(this))  {
			int wepDr = Random.NormalIntRange( 0 , belongings.weapon().defenseFactor( this ) );
			if (STR() < ((Weapon)belongings.weapon()).STRReq()){
				wepDr -= 2*(((Weapon)belongings.weapon()).STRReq() - STR());
			}
			if (wepDr > 0) dr += wepDr;
		}
		//greedy, a weapon held in one of the Shiva bangle's extra hands blocks as well
		if (!RingOfForce.fightingUnarmed(this)) {
			for (com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon extra : belongings.extraWeapons) {
				if (extra == null) continue;
				int wepDr = Random.NormalIntRange( 0 , extra.defenseFactor( this ) );
				if (extra instanceof Weapon && STR() < ((Weapon)extra).STRReq()){
					wepDr -= 2*(((Weapon)extra).STRReq() - STR());
				}
				if (wepDr > 0) dr += wepDr;
			}
		}

		//Shittened PD's steadfast and protective weapons add a little armor
		if (belongings.weapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) {
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon mw = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) belongings.weapon();
			if (mw.prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.STEADFAST
					|| mw.prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.PROTECTIVE) {
				dr += Random.NormalIntRange( 0 , mw.tier );
			}
		}

		//Reforged's Armorer, a little extra armor, a lot more when badly hurt
		if (subClass == HeroSubClass.ARMORER && belongings.armor() != null) {
			dr += 2;
			if (hasTalent(Talent.ARMOR_MOD_EMERGENCY_DEFENSE)) {
				float hpThreshold = 0.15f + 0.05f * (pointsInTalent(Talent.ARMOR_MOD_EMERGENCY_DEFENSE) - 1);
				if ((float) HP / (float) HT <= hpThreshold) dr += 4;
			}
		}

		dr = Math.round(dr * Talent.stanceFactor(this, 2));

		if (buff(HoldFast.class) != null){
			dr += buff(HoldFast.class).armorBonus();
		}
		if (buff(Perks.PerkHoldFast.class) != null){
			dr += buff(Perks.PerkHoldFast.class).armorBonus();
		}
		dr += RearrangedHero.bonusDR(this); //rearranged
		dr += BAHero.drBonus(this); //bluearchive
		dr += RBAHero.bonusDR(this); //rebluearchive
		dr += ScorchedHeretic.drBonus(this); //scorched, Malevolent Armor
		dr += ScorchedTroll.drBonus(this); //scorched, Armored Troll
		dr += ScorchedAlchemist.drBonus(this); //scorched, the exoskeleton
		dr += ScorchedElementalist.drBonus(this); //scorched, the Binder's frost
		dr += SerenityCleric.steelSkin(this); //serenity, Steel Skin

		dr = TransformationTalents.armor(this, dr); //Transformation PD talent catalog
		dr = com.shatteredpixel.shatteredpixeldungeon.Playstyles.armor(dr); //radar
		
		return dr;
	}
	
	@Override
	public int damageRoll() {
		return com.shatteredpixel.shatteredpixeldungeon.DeisticPD.damageRoll(this, damageRollBase()); //deistic, dwarf, monk and brute
	}

	private int damageRollBase() {
		if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.on()) return com.shatteredpixel.shatteredpixeldungeon.LoreGoo.damageRoll(this); //lore
		KindOfWeapon wep = belongings.attackingWeapon();
		int dmg;

		if (!RingOfForce.fightingUnarmed(this)) {
			dmg = wep.damageRoll( this );
			dmg = RearrangedHero.rollCritical(this, wep, dmg); //rearranged

			if (!(wep instanceof MissileWeapon)) dmg += RingOfForce.armedDamageBonus(this);
		} else {
			dmg = RingOfForce.damageRoll(this);
			dmg += AddedDM.unarmedBonus(this); //added, the DM hits with his own arms
			if (RingOfForce.unarmedGetsWeaponAugment(this)){
				dmg = ((Weapon)belongings.attackingWeapon()).augment.damageFactor(dmg);
			}
		}

		dmg = com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.heroDamage(this, dmg); //expanded, hunter's sandwich

		PhysicalEmpower emp = buff(PhysicalEmpower.class);
		if (emp != null){
			dmg += emp.dmgBoost;
			emp.left--;
			if (emp.left <= 0) {
				emp.detach();
			}
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 0.75f, 1.2f);
		}

		if (!heroClass.is(HeroClass.DUELIST)
				&& hasTalent(Talent.WEAPON_RECHARGING)
				&& (buff(Recharging.class) != null || buff(ArtifactRecharge.class) != null)){
			dmg = Math.round(dmg * (1.025f + .025f*pointsInTalent(Talent.WEAPON_RECHARGING)));
		}

		//summoning, Summoning PD's soul weakness and the Soul Reaver hit softer, their minions do the work
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.powers.SoulWeakness.class) != null) dmg /= 4;
		if (subClass == HeroSubClass.SOUL_REAVER) dmg = Math.round(dmg * 0.75f);

		//radar, playstyle damage, thrown weapons count as ranged
		dmg = wep instanceof MissileWeapon ? com.shatteredpixel.shatteredpixeldungeon.Playstyles.rangedDamage(this, dmg)
				: com.shatteredpixel.shatteredpixeldungeon.Playstyles.meleeDamage(this, dmg);
		//Matt Edition, wrath and pride
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.WRATH)) dmg = Math.round(dmg * 1.2f);
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class) != null) dmg = Math.round(dmg * buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class).getDamageMultiplier());

		if (dmg < 0) dmg = 0;
		dmg = com.shatteredpixel.shatteredpixeldungeon.TrapDungeon.damageRoll( this, dmg ); //trap dungeon armor
		return dmg;
	}

	//damage rolls that come from the hero can have their RNG influenced by clover
	public static int heroDamageIntRange(int min, int max ){
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruel.on(com.shatteredpixel.shatteredpixeldungeon.TooCruel.ROTTEN_LUCK)) return com.shatteredpixel.shatteredpixeldungeon.TooCruel.rottenLuck(min, max); //toocruel
		if (Random.Float() < ThirteenLeafClover.alterHeroDamageChance()){
			return ThirteenLeafClover.alterDamageRoll(min, max);
		} else {
			return Random.NormalIntRange(min, max);
		}
	}
	
	@Override
	public float speed() {

		float speed = super.speed();

		speed *= RingOfHaste.speedMultiplier(this);
		speed *= SerenityCleric.speed(this); //serenity, Blessing of Wind
		speed *= com.shatteredpixel.shatteredpixeldungeon.MusicImplant.speedFactor(this); //musicimplant
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Overstuffed.class) != null) {
			speed *= 0.8f;
		}

		speed *= Talent.stanceFactor(this, 4);
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.MarchForward.Forward forward = buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.princess.MarchForward.Forward.class);
		if (forward != null) speed *= 1 + forward.speed;
		//Transformation PD, the One Sword stance
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.OneSword.OKU_OneSword.class) != null){
			float onespd = 2f;
			if (hasTalent(Talent.GLIMPSE)) onespd += 0.375f*pointsInTalent(Talent.GLIMPSE);
			speed *= onespd;
		}

		//Reforged's Adrenaline talent for the Reflection ability
		speed *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.artificer.Reflection.speedMultiplier(this);

		if (belongings.armor() != null) {
			speed = belongings.armor().speedFactor(this, speed);
		}
		//Ryuse's PD, armor worn in extra slots
		for (Armor extra : belongings.extraArmorsWorn()) {
			speed = extra.speedFactor(this, speed);
		}
		
		Momentum momentum = buff(Momentum.class);
		if (momentum != null){
			((HeroSprite)sprite).sprint( momentum.freerunning() ? 1.5f : 1f );
			speed *= momentum.speedMultiplier();
		} else {
			if (sprite instanceof HeroSprite) ((HeroSprite)sprite).sprint( 1f ); //summoning, safe for headless tests
		}

		if (perks.contains(Perks.Perk.PROTEIN_INFUSION) && buff(Hunger.class) != null){
			//Experienced PD. Up to 2x speed depending on how well fed the hero is
			float hunger = buff(Hunger.class).hunger();
			speed *= 1f + 1f*((Hunger.STARVING - hunger)/Hunger.STARVING);
		}

		NaturesPower.naturesPowerTracker natStrength = buff(NaturesPower.naturesPowerTracker.class);
		if (natStrength != null){
			speed *= (2f + 0.25f*pointsInTalent(Talent.GROWING_POWER));
		}
		speed = RearrangedHero.speed(this, speed); //rearranged
		speed = RBAHero.speed(this, speed); //rebluearchive

		speed *= TransformationTalents.speed(this); //Transformation PD talent catalog
		speed *= BAHero.speedMulti(this); //bluearchive
		speed *= com.shatteredpixel.shatteredpixeldungeon.SinEffects.envyMultiplier(this, false);

		speed = AscensionChallenge.modifyHeroSpeed(speed);
		speed = SummoningHooks.speed(this, speed); //summoning
		speed *= XunHeroes.speedFactor(this); //xun
		speed *= RemixedHeroes.speedFactor(this); //reremixed
		speed = com.shatteredpixel.shatteredpixeldungeon.Playstyles.moveSpeed(speed); //radar
		speed = ScorchedHeretic.speed(this, speed); //scorched, Rush of Blood
		speed = ScorchedTroll.speed(this, speed); //scorched, the Troll squeezes through doors
		speed = PusherHero.speed(this, speed); //pushpull, Echo of the Hose

		return speed;
		
	}

	@Override
	public boolean canSurpriseAttack(){
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruel.on(com.shatteredpixel.shatteredpixeldungeon.TooCruel.PREPARED_ENEMIES)) return false; //toocruel
		if (com.shatteredpixel.shatteredpixeldungeon.MusicImplant.noSurprise(this)) return false; //musicimplant
		KindOfWeapon w = belongings.attackingWeapon();
		if (!(w instanceof Weapon))             return true;
		if (RingOfForce.fightingUnarmed(this))  return true;
		if (STR() < ((Weapon)w).STRReq())       return false;
		if (w instanceof Flail)                 return false;
		if (w instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SG.BASG.SGBullet) return false; //bluearchive
		if (com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.isSpinFlail(w)) return false; //xun
		if (SummoningHooks.blocksSurpriseAttack(this)) return false; //summoning
		if (w instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.alchemy.ChainFlail) return false; //rearranged
		if (w instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon
				&& ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) w).forcesSurpriseAttack(this, null)) return true;

		return super.canSurpriseAttack();
	}

	public boolean canAttack(Char enemy){
		if (enemy == null || pos == enemy.pos || !Actor.chars().contains(enemy)) {
			return false;
		}

		//can always attack adjacent enemies
		if (Dungeon.level.adjacent(pos, enemy.pos)) {
			return true;
		}

		//Cthulhu fills his pit, he can be hit from its edge
		if (enemy instanceof Cthulhu && Dungeon.level.distance(pos, enemy.pos) <= 3) {
			return true;
		}

		KindOfWeapon wep = Dungeon.hero.belongings.attackingWeapon();

		if (wep != null){
			return wep.canReach(this, enemy.pos);
		} else if (buff(AscendedForm.AscendBuff.class) != null) {
			boolean[] passable = BArray.not(Dungeon.level.solid, null);
			for (Char ch : Actor.chars()) {
				if (ch != this) passable[ch.pos] = false;
			}

			PathFinder.buildDistanceMap(enemy.pos, passable, 3);

			return PathFinder.distance[pos] <= 3;
		} else {
			return false;
		}
	}
	
	public float attackDelay() {
		return PusherHero.attackDelay(this, ScorchedHeretic.attackDelay(this, HackerHero.attackDelay(this, com.shatteredpixel.shatteredpixeldungeon.DeisticPD.attackDelay(this, attackDelayBase())))); //deistic, mercenary. ringed, Overclock. scorched, demon form. pushpull, stun and Echo of the Hose
	}

	private float attackDelayBase() {
		if (BAHero.freeAttack(this)) return 0; //bluearchive
		if (com.shatteredpixel.shatteredpixeldungeon.TrapDungeon.freeAttack(this)) return 0; //trap dungeon armor
		if (buff(Talent.LethalMomentumTracker.class) != null){
			buff(Talent.LethalMomentumTracker.class).detach();
			return 0;
		}

		float delay = TransformationTalents.attackDelayFactor(this); //transformation, Relentless Combat
		delay *= com.shatteredpixel.shatteredpixeldungeon.MusicImplant.attackDelayFactor(this); //musicimplant, adrenaline
		//rearranged, Re-ARranged's talents give the hero adrenaline
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline.class) != null) delay /= 1.5f;
		//Dragonic PD, Fortify also speeds up attacks
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Fortify.class) != null) delay *= 0.75f;
		delay = SummoningHooks.attackDelay(this, delay); //summoning
		delay /= XunTalents.plagueSpeed(this, 3); //xun, Plague Eucharist
		delay /= XunTalents.convenientShovel(this); //xun, Convenient Shovel for other heroes

		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.OneSword.OKU_OneSword.class) != null
				&& belongings.attackingWeapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon){
			float oneSwordSpeed = 1.5f;
			if (hasTalent(Talent.OFFENSIVE)) oneSwordSpeed += 0.125f * pointsInTalent(Talent.OFFENSIVE);
			delay /= oneSwordSpeed;
		}

		if (!RingOfForce.fightingUnarmed(this)) {

			//greedy, swinging several weapons in the turn costs the average of their delays
			float armed = delay * (multiWielding.active()
					? multiWielding.attackDelay()
					: belongings.attackingWeapon().delayFactor( this ));
			if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Furor.class ) != null) armed /= 4f;
			return com.shatteredpixel.shatteredpixeldungeon.Playstyles.attackDelay(armed); //radar
			
		} else {
			//Normally putting furor speed on unarmed attacks would be unnecessary
			//But there's going to be that one guy who gets a furor+force ring combo
			//This is for that one guy, you shall get your fists of fury!
			float speed = RingOfFuror.attackSpeedMultiplier(this);
			if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Furor.class ) != null) speed *= 4f;
			speed = RearrangedRework.unarmedSpeed(this, speed); //rearranged

			//ditto for furor + sword dance!
			if (buff(Scimitar.SwordDance.class) != null){
				speed += 0.6f;
			}

			//and augments + brawler's stance! My goodness, so many options now compared to 2014!
			if (RingOfForce.unarmedGetsWeaponAugment(this)){
				delay = ((Weapon)belongings.weapon).augment.delayFactor(delay);
			}

			//greedy, the shiva bangle speeds up bare handed blows
			if (buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class) != null
					&& belongings.attackingWeapon() == null) {
				delay = buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class).attackDelayBonus(delay);
			}

			return delay/speed;
		}
	}

	private void checkLeech( float time ) {
		for (com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon weapon : belongings.getAllItems(com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.class)) {
			if (weapon.isEquipped(this) && weapon.enchantment instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Leech) {
				((com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Leech) weapon.enchantment).triggerDamage(this, time);
			}
		}
	}

	@Override
	public void spend( float time ) {
		time *= com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTimetraveler.timeMultiplier(this); //ringed, ring of time traveler
		super.spend(time);
		checkLeech( time );
	}

	@Override
	public void spendConstant(float time) {
		justMoved = false; //rearranged
		com.shatteredpixel.shatteredpixeldungeon.TooCruel.heroSpent(this, time); //toocruel
		super.spendConstant(time);
	}

	//rearranged, set by a step and cleared by the next action, for the Gunslinger's moving shot
	public boolean justMoved = false;
	//rearranged, the ring worn through Re-ARranged's necklace trinket
	public com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring necklaceRing;

	public void removeNecklaceRing() {
		necklaceRing = null;
	}

	public void setNecklaceRing(com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring r) {
		necklaceRing = r;
	}

	public void onSTRGained() {
	}

	public void onSTRLost() {
	}

	public boolean isHeroDebuffed() {
		for (Buff b : this.buffs()) {
			if (Buff.isDebuff(b)) {
				return true;
			}
		}
		return false;
	}

	public boolean expUsed(int useExp) {
		if (this.exp < useExp) {
			return false;
		} else {
			this.exp = Math.max(this.exp - useExp, 0);
			if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(-useExp));
			return true;
		}
	}

	public float critChance( Weapon wep ){
		return RearrangedHero.critChance(this, wep);
	}

	public int criticalDamage( int damage, Weapon wep ){
		return RearrangedHero.criticalDamage(this, damage, wep);
	}

	public void spendAndNextConstant(float time ) {
		busy();
		spendConstant( time );
		next();
	}

	public void spendAndNext( float time ) {
		busy();
		spend( time );
		next();
	}
	
	@Override
	public boolean act() {

		TransformationBossTalents.onHeroTurn(this); //transformation, Aquatic Recover
		ScorchedHeretic.onHeroTurn(this); //scorched, Blood Knight and Sublimation
		ScorchedTroll.onHeroTurn(this); //scorched, the Geomancer
		ScorchedAlchemist.onHeroTurn(this); //scorched, Rebreather
		com.shatteredpixel.shatteredpixeldungeon.LoreGoo.onHeroTurn(this); //lore, water soaks into the Goo

		//Shittened PD, now and then a friend request pops up
		if (Random.Int(8000) == 0) {
			GameScene.friendRequest();
		}
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) com.shatteredpixel.shatteredpixeldungeon.items.SkinPaint.onHeroAct(this); //Shittened PD, the sheep seal bleats

		//calls to dungeon.observe will also update hero's local FOV.
		fieldOfView = Dungeon.level.heroFOV;
		Dungeon.level.onHeroTurnStarted(this);

		if (buff(Endure.EndureTracker.class) != null){
			buff(Endure.EndureTracker.class).endEnduring();
		}

		//summoning, the Conjurer's minions grow stronger while she is below half health, and the Occultist's goat clone follows her
		if (heroClass == HeroClass.CONJURER) {
			if (HP <= HT / 2) {
				Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Attunement.class);
			} else if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Attunement.class) != null) {
				buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Attunement.class).detach();
			}
		}
		if (subClass == HeroSubClass.OCCULTIST && Dungeon.level != null
				&& com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GoatClone.findClone() == null){
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GoatClone.spawnClone();
		}

		if (!ready) {
			//do a full observe (including fog update) if not resting.
			if (!resting || buff(MindVision.class) != null || buff(Awareness.class) != null) {
				Dungeon.observe();
			} else {
				//otherwise just directly re-calculate FOV
				Dungeon.level.updateFieldOfView(this, fieldOfView);
			}
		}
		
		checkVisibleMobs();
		BuffIndicator.refreshHero();
		BuffIndicator.refreshBoss();
		
		if (paralysed > 0) {
			
			curAction = null;
			
			spendAndNext( TICK );
			return false;
		}
		
		//toocruelold, No Rest's Possessed and Zealot choose actions for the hero
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.heroAct(this)) return false;

		boolean actResult;
		if (curAction == null) {
			
			if (resting) {
				spendConstant( TIME_TO_REST );
				next();
			} else {
				ready();
			}

			//if we just loaded into a level and have a search buff, make sure to process them
			if(Actor.now() == 0){
				if (buff(Foresight.class) != null){
					search(false);
				} else if (buff(TalismanOfForesight.Foresight.class) != null){
					buff(TalismanOfForesight.Foresight.class).checkAwareness();
				}
			}
			
			actResult = false;
			
		} else {
			
			resting = false;
			
			ready = false;
			
			if (curAction instanceof HeroAction.Move) {
				actResult = actMove( (HeroAction.Move)curAction );
				
			} else if (curAction instanceof HeroAction.Interact) {
				actResult = actInteract( (HeroAction.Interact)curAction );
				
			} else if (curAction instanceof HeroAction.Buy) {
				actResult = actBuy( (HeroAction.Buy)curAction );
				
			}else if (curAction instanceof HeroAction.PickUp) {
				actResult = actPickUp( (HeroAction.PickUp)curAction );
				
			} else if (curAction instanceof HeroAction.OpenChest) {
				actResult = actOpenChest( (HeroAction.OpenChest)curAction );
				
			} else if (curAction instanceof HeroAction.Unlock) {
				actResult = actUnlock((HeroAction.Unlock) curAction);
				
			} else if (curAction instanceof HeroAction.Mine) {
				actResult = actMine( (HeroAction.Mine)curAction );

			}else if (curAction instanceof HeroAction.LvlTransition) {
				actResult = actTransition( (HeroAction.LvlTransition)curAction );
				
			} else if (curAction instanceof HeroAction.Attack) {
				actResult = actAttack( (HeroAction.Attack)curAction );
				
			} else if (curAction instanceof HeroAction.Alchemy) {
				actResult = actAlchemy( (HeroAction.Alchemy)curAction );
				
			} else {
				actResult = false;
			}
		}
		//Reforged's Constructor, a construct fights beside the hero and comes back after it falls
		if (subClass == HeroSubClass.CONSTRUCTOR && Dungeon.level != null) {
			if (constructRespawnTimer <= 0 && !doesConstructExist) {
				for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
					if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ConstructHero) {
						doesConstructExist = true;
						break;
					}
				}

				if (!doesConstructExist) {
					ArrayList<Integer> spawnPoints = new ArrayList<>();
					for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
						int p = pos + PathFinder.NEIGHBOURS8[i];
						if (Actor.findChar(p) == null && (Dungeon.level.passable[p] && Dungeon.level.map[p] != Terrain.DOOR)) {
							spawnPoints.add(p);
						}
					}

					if (spawnPoints.size() > 0) {
						com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ConstructHero construct = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ConstructHero();
						construct.setupActionIndicator();
						construct.pos = Random.element(spawnPoints);

						interrupt();

						GameScene.add(construct, 1f);

						doesConstructExist = true;
					}
				}
			}
			else if (constructRespawnTimer > 0) {
				--constructRespawnTimer;
			}
		}

		RearrangedHero.onAct(this); //rearranged
		RBAHero.onAct(this); //rebluearchive

		BAHero.onAct(this); //bluearchive
		return actResult;
	}

	public void busy() {
		ready = false;
	}
	
	//Cursed PD's guard action. Resting this turn lets the hero counter the next blows. See the Defense buff.
	public void defend() {
		spendAndNext( TIME_TO_REST );
		Buff.affect( this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Defense.class ).setDefensivePower( this );
		com.watabou.noosa.Camera.main.shake( 1f, 0.2f );
	}

	public void ready() {
		if (sprite.looping()) sprite.idle();
		curAction = null;
		damageInterrupt = true;
		waitOrPickup = false;
		ready = true;
		canSelfTrample = true;

		AttackIndicator.updateState();
		
		GameScene.ready();
		//check statistics to see if vault warned?
		//or just used shared prefs?
		if (Dungeon.level instanceof VaultLevel
				&& HP < HT*0.334f
				&& !Statistics.vaultInjureWarned
				&& SPDSettings.vaultInjureWarns() < 3){
			SPDSettings.vaultInjureWarns(SPDSettings.vaultInjureWarns()+1);
			Statistics.vaultInjureWarned = true;
			ShatteredPixelDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					String text = Messages.get(EscapeCrystal.class, "injure_warning_1");
					if (!Dungeon.level.locked) {
						text += "\n\n" + Messages.get(EscapeCrystal.class, "injure_warning_2");
					}
					text += "\n\n" + Messages.get(EscapeCrystal.class, "injure_warning_3");
					GameScene.show(new WndOptions(new ImpSprite(),
							Messages.titleCase(Messages.get(Imp.class, "name")),
							text,
							//recycling this one
							Messages.get(WelcomeScene.class, "controller_okay")){

						@Override
						protected void onSelect(int index) {
							super.onSelect(index);
						}

						@Override
						public void onBackPressed() {
							//do nothing, must close via button
						}
					});
				}
			});
		}
	}
	
	public void interrupt() {
		if (isAlive() && curAction != null &&
			((curAction instanceof HeroAction.Move && curAction.dst != pos) ||
			(curAction instanceof HeroAction.LvlTransition))) {
			lastAction = curAction;
		}
		curAction = null;
		GameScene.resetKeyHold();
		resting = false;
	}
	
	public void resume() {
		curAction = lastAction;
		lastAction = null;
		damageInterrupt = false;
		next();
	}

	private boolean canSelfTrample = false;
	public boolean canSelfTrample(){
		return canSelfTrample && !rooted && !flying &&
				//standing in high grass
				(Dungeon.level.map[pos] == Terrain.HIGH_GRASS ||
				//standing in furrowed grass and not huntress
				(!heroClass.is(HeroClass.HUNTRESS) && !subClass.is(HeroSubClass.SPECIALIST) && Dungeon.level.map[pos] == Terrain.FURROWED_GRASS) ||
				//standing on a plant
				Dungeon.level.plants.get(pos) != null);
	}
	
	private boolean actMove( HeroAction.Move action ) {

		if (getCloser( action.dst )) {
			canSelfTrample = false;
			TransformationTalents.onMove(this); //Transformation PD talent catalog
			return true;

		//Hero moves in place if there is grass to trample
		} else if (pos == action.dst && canSelfTrample()){
			canSelfTrample = false;
			Dungeon.level.pressCell(pos);
			spendAndNext( 1 / speed() );
			return false;
		} else {
			ready();
			return false;
		}
	}
	
	private boolean actInteract( HeroAction.Interact action ) {
		
		Char ch = action.ch;

		if (ch.isAlive() && ch.canInteract(this)) {
			
			ready();
			sprite.turnTo( pos, ch.pos );
			return ch.interact(this);
			
		} else {
			
			if ((fieldOfView[ch.pos] || Char.hasProp(ch, Property.OBJECT)) && getCloser( ch.pos )) {

				return true;

			} else {
				ready();
				return false;
			}
			
		}
	}
	
	private boolean actBuy( HeroAction.Buy action ) {
		int dst = action.dst;
		if (pos == dst) {

			ready();
			
			Heap heap = Dungeon.level.heaps.get( dst );
			if (heap != null && heap.type == Type.FOR_SALE && heap.size() == 1) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndTradeItem( heap ) );
					}
				});
			} else if (heap != null && heap.type == Type.FOR_SOUL_SALE && heap.size() == 1) { //expanded
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.expanded.windows.WndSoulTradeItem( heap ) );
					}
				});
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actAlchemy( HeroAction.Alchemy action ) {
		int dst = action.dst;
		if (Dungeon.level.distance(dst, pos) <= 1) {

			ready();
			
			AlchemistsToolkit.kitEnergy kit = buff(AlchemistsToolkit.kitEnergy.class);
			if (kit != null && kit.isCursed()){
				GLog.w( Messages.get(AlchemistsToolkit.class, "cursed"));
				return false;
			}

			AlchemyScene.clearToolkit();
			ShatteredPixelDungeon.switchScene(AlchemyScene.class);
			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	//used to keep track if the wait/pickup action was used
	// so that the hero spends a turn even if the fail to pick up an item
	public boolean waitOrPickup = false;

	private boolean actPickUp( HeroAction.PickUp action ) {
		int dst = action.dst;
		if (pos == dst) {
			
			Heap heap = Dungeon.level.heaps.get( pos );
			if (heap != null) {
				Item item = heap.peek();
				//lore, the Goo walks onto the item and absorbs it instead of carrying it
				if (com.shatteredpixel.shatteredpixeldungeon.LoreGoo.absorb( this, heap, item )) {
					curAction = null;
					return false;
				}
				if (item.doPickUp( this )) {
					heap.pickUp();

					//TODO this statement is getting silly, might be better to handle this as a propery of items
					if (item instanceof Dewdrop
							|| (item instanceof DwarfToken && Imp.Quest.mirrorUsed)
							|| item instanceof TimekeepersHourglass.sandBag
							|| item instanceof DriedRose.Petal
							|| item instanceof Key
							|| item instanceof Guidebook
							|| (item instanceof MissileWeapon && !MissileWeapon.UpgradedSetTracker.pickupValid(this, (MissileWeapon) item))) {
						//Do Nothing
					} else if (item instanceof DarkGold) {
						DarkGold existing = belongings.getItem(DarkGold.class);
						if (existing != null){
							if (existing.quantity() >= 40) {
								GLog.p(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
							} else {
								GLog.i(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
							}
						}
					} else {

						boolean important = item.unique && item.isIdentified() &&
								(item instanceof Scroll || item instanceof Potion);
						if (important) {
							GLog.p( Messages.capitalize(Messages.get(this, "you_now_have", item.name())) );
						} else {
							GLog.i( Messages.capitalize(Messages.get(this, "you_now_have", item.name())) );
						}
					}
					
					curAction = null;
				} else {

					if (waitOrPickup) {
						spendAndNextConstant(TIME_TO_REST);
					}

					//allow the hero to move between levels even if they can't collect the item
					if (Dungeon.level.getTransition(pos) != null){
						throwItems();
					} else {
						heap.sprite.drop();
					}

					if (item instanceof Dewdrop
							|| item instanceof TimekeepersHourglass.sandBag
							|| item instanceof DriedRose.Petal
							|| item instanceof Key) {
						//Do Nothing
					} else {
						GLog.newLine();
						GLog.n(Messages.capitalize(Messages.get(this, "you_cant_have", item.name())));
					}

					ready();
				}
			} else {
				ready();
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actOpenChest( HeroAction.OpenChest action ) {
		int dst = action.dst;
		if (Dungeon.level.adjacent( pos, dst ) || pos == dst) {
			path = null;
			
			Heap heap = Dungeon.level.heaps.get( dst );
			if (heap != null && (heap.type != Type.HEAP && heap.type != Type.FOR_SALE)) {

				boolean noKey = false;
				if (heap.type == Type.LOCKED_CHEST){
					noKey = Dungeon.branch != 0 || Notes.keyCount(new GoldenKey(Dungeon.depth)) < 1;
				} else if (heap.type == Type.CRYSTAL_CHEST){
					noKey = Dungeon.branch != 0 || Notes.keyCount(new CrystalKey(Dungeon.depth)) < 1;
				} else if (Heap.lovecraftKey( heap.type, Dungeon.depth ) != null){
					noKey = Dungeon.branch != 0 || Notes.keyCount( Heap.lovecraftKey( heap.type, Dungeon.depth ) ) < 1;
				}

				if (noKey){

						GLog.w( Messages.get(this, "locked_chest") );
						ready();
						return false;

				}
				
				switch (heap.type) {
				case TOMB:
					Sample.INSTANCE.play( Assets.Sounds.TOMB );
					PixelScene.shake( 1, 0.5f );
					break;
				case SKELETON:
				case REMAINS:
					break;
				default:
					Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
				}
				
				sprite.operate( dst );
				
			} else {
				ready();
			}

			return false;

		} else if (getCloser( dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actUnlock( HeroAction.Unlock action ) {
		int doorCell = action.dst;
		if (Dungeon.level.adjacent( pos, doorCell )) {
			path = null;
			
			boolean hasKey = false;
			int door = Dungeon.level.map[doorCell];
			
			if (Dungeon.branch != 0) {

				//keys currently do not apply to sub-floors
				hasKey = false;

			} else if (door == Terrain.LOCKED_DOOR
					&& Notes.keyCount(new IronKey(Dungeon.depth)) > 0) {
				
				hasKey = true;

			} else if (door == Terrain.HERO_LKD_DR){

				if (belongings.getItem(SkeletonKey.class) != null
						&& !belongings.getItem(SkeletonKey.class).cursed){
					GLog.i(Messages.get(SkeletonKey.class, "locked_with_key"));
					ready();
					return false;
				} else {
					hasKey = true;
				}
				
			} else if (door == Terrain.CRYSTAL_DOOR
					&& Notes.keyCount(new CrystalKey(Dungeon.depth)) > 0) {

				hasKey = true;

			} else if (door == Terrain.LOCKED_EXIT
					&& Notes.keyCount(new WornKey(Dungeon.depth)) > 0) {

				hasKey = true;
				
			}
			
			if (hasKey) {
				
				sprite.operate( doorCell );
				
				//Shittened PD, the exit gate has a sound of its own
				if (door == Terrain.LOCKED_EXIT) {
					Sample.INSTANCE.play( Assets.Sounds.GATE_UNLOCK );
				} else {
					Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
				}
				
			} else {
				GLog.w( Messages.get(this, "locked_door") );
				if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) Sample.INSTANCE.play(Random.oneOf(Assets.Sounds.LOCKED_DOOR_1,
						Assets.Sounds.LOCKED_DOOR_2, Assets.Sounds.LOCKED_DOOR_3), 0.3f, Random.Float(0.95f, 1.05f));
				ready();
			}

			return false;

		} else if (getCloser( doorCell )) {

			return true;

		} else {
			ready();
			return false;
		}
	}

	private boolean actMine(HeroAction.Mine action){
		if (Dungeon.level.adjacent(pos, action.dst)){
			path = null;
			if ((Dungeon.level.map[action.dst] == Terrain.WALL
					|| Dungeon.level.map[action.dst] == Terrain.WALL_DECO
					|| Dungeon.level.map[action.dst] == Terrain.MINE_CRYSTAL
					|| Dungeon.level.map[action.dst] == Terrain.MINE_BOULDER)
				&& Dungeon.level.insideMap(action.dst)){
				sprite.attack(action.dst, new Callback() {
					@Override
					public void call() {

						boolean crystalAdjacent = false;
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.map[action.dst + i] == Terrain.MINE_CRYSTAL){
								crystalAdjacent = true;
								break;
							}
						}

						//1 hunger spent total
						if (Dungeon.level.map[action.dst] == Terrain.WALL_DECO){
							DarkGold gold = new DarkGold();
							if (gold.doPickUp( Dungeon.hero )) {
								DarkGold existing = Dungeon.hero.belongings.getItem(DarkGold.class);
								if (existing != null && existing.quantity()%5 == 0){
									if (existing.quantity() >= 40) {
										GLog.p(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
									} else {
										GLog.i(Messages.get(DarkGold.class, "you_now_have", existing.quantity()));
									}
								}
								spend(-Actor.TICK); //picking up the gold doesn't spend a turn here
							} else {
								Dungeon.level.drop( gold, pos ).sprite.drop();
							}
							PixelScene.shake(0.5f, 0.5f);
							CellEmitter.center( action.dst ).burst( Speck.factory( Speck.STAR ), 7 );
							Sample.INSTANCE.play( Assets.Sounds.EVOKE );
							Level.set( action.dst, Terrain.EMPTY_DECO );

							//mining gold doesn't break crystals
							crystalAdjacent = false;

						//4 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.WALL){
							buff(Hunger.class).affectHunger(-3);
							PixelScene.shake(0.5f, 0.5f);
							CellEmitter.get( action.dst ).burst( Speck.factory( Speck.ROCK ), 2 );
							Sample.INSTANCE.play( Assets.Sounds.MINE );
							Level.set( action.dst, Terrain.EMPTY_DECO );

						//1 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.MINE_CRYSTAL){
							Splash.at(action.dst, 0xFFFFFF, 5);
							Sample.INSTANCE.play( Assets.Sounds.SHATTER );
							Level.set( action.dst, Terrain.EMPTY );

						//1 hunger spent total
						} else if (Dungeon.level.map[action.dst] == Terrain.MINE_BOULDER){
							Splash.at(action.dst, 0x555555, 5);
							Sample.INSTANCE.play( Assets.Sounds.MINE, 0.6f );
							Level.set( action.dst, Terrain.EMPTY_DECO );
						}

						for (int i : PathFinder.NEIGHBOURS9) {
							Dungeon.level.discoverable[action.dst + i] = true;
						}
						for (int i : PathFinder.NEIGHBOURS9) {
							GameScene.updateMap( action.dst+i );
						}

						if (crystalAdjacent){
							sprite.parent.add(new Delayer(0.2f){
								@Override
								protected void onComplete() {
									boolean broke = false;
									for (int i : PathFinder.NEIGHBOURS8) {
										if (Dungeon.level.map[action.dst+i] == Terrain.MINE_CRYSTAL){
											Splash.at(action.dst+i, 0xFFFFFF, 5);
											Level.set( action.dst+i, Terrain.EMPTY );
											broke = true;
										}
									}
									if (broke){
										Sample.INSTANCE.play( Assets.Sounds.SHATTER );
									}

									for (int i : PathFinder.NEIGHBOURS9) {
										GameScene.updateMap( action.dst+i );
									}
									spendAndNext(TICK);
									ready();
								}
							});
						} else {
							spendAndNext(TICK);
							ready();
						}

						Dungeon.observe();
					}
				});
			} else {
				ready();
			}
			return false;
		} else if (getCloser( action.dst )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actTransition(HeroAction.LvlTransition action ) {
		int stairs = action.dst;
		LevelTransition transition = Dungeon.level.getTransition(stairs);

		if (rooted) {
			PixelScene.shake(1, 1f);
			ready();
			return false;

		} else if (!Dungeon.level.locked && transition != null && transition.inside(pos)
				&& com.shatteredpixel.shatteredpixeldungeon.TrapDungeon.blockTransition(this)) {
			ready(); //trap dungeon, the rat ritual needs rat dust to change floors
			return false;

		} else if (!Dungeon.level.locked && transition != null && transition.inside(pos)) {

			//Pixel Dungeon Reforged's Half Ripper, an escort. Close by, it goes up with the hero. Otherwise ask first.
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper hr = null;
			if (Dungeon.depth >= 21 && Dungeon.depth <= 24 && Dungeon.branch == 0
					&& com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.started()
					&& !com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.failed()
					&& !com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.completed()) {
				for (Mob m : Dungeon.level.mobs) {
					if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper) {
						hr = (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper) m;
						break;
					}
				}
			}

			if (hr != null) {
				final boolean goingUp = transition.type == LevelTransition.Type.REGULAR_ENTRANCE;
				if (goingUp && Dungeon.level.trueDistance(pos, hr.pos) < 5.0f) {
					hr.ascend();
					if (Dungeon.depth == 21) {
						ready();
					} else if (Dungeon.level.activateTransition(this, transition)) {
						curAction = null;
					} else {
						ready();
					}
				} else {
					final com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper finalHr = hr;
					final LevelTransition finalTransition = transition;
					final String abandonTitle = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.GetAbandonTitleKey();
					final String abandonDescriptionKey = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HalfRipper.Quest.GetAbandonDescriptionKey(goingUp);
					com.watabou.noosa.Game.runOnRenderThread(new com.watabou.utils.Callback() {
						public void call() {
							GameScene.show(
									new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions(new com.watabou.noosa.Image(finalHr.sprite),
											Messages.get(finalHr.getClass(), abandonTitle),
											Messages.get(finalHr.getClass(), abandonDescriptionKey),
											Messages.get(finalHr.getClass(), "hero_leave"), Messages.get(finalHr.getClass(), "hero_stay")) {
										@Override
										protected void onSelect(int index) {
											if (index == 0 && Dungeon.level.activateTransition(Hero.this, finalTransition)) {
												curAction = null;
											} else {
												ready();
											}
										}
									}
							);
						}
					});
				}
				return false;
			}

			if (Dungeon.level.activateTransition(this, transition)){
				curAction = null;
			} else {
				ready();
			}

			return false;

		} else if (getCloser( stairs )) {

			return true;

		} else {
			ready();
			return false;
		}
	}
	
	private boolean actAttack( HeroAction.Attack action ) {

		attackTarget = com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.switchEnemy(this, action.target); //toocruelold, No Rest's Erratic

		//Pixel Dungeon Reforged Randomizer, with Partial Resistance a charmed hero can still strike the succubus
		if (isCharmedBy(attackTarget) && !(attackTarget instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus
				&& com.shatteredpixel.shatteredpixeldungeon.Randomizer.getCreatureNerf(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus.class) == 3)){
			GLog.w( Messages.get(Charm.class, "cant_attack"));
			ready();
			return false;
		}

		if (attackTarget.isAlive() && canAttack(attackTarget) && attackTarget.invisible == 0) {

			if (!heroClass.is(HeroClass.DUELIST)
					&& hasTalent(Talent.AGGRESSIVE_BARRIER)
					&& buff(Talent.AggressiveBarrierCooldown.class) == null
					&& (HP / (float)HT) <= 0.5f){
				int shieldAmt = 1 + 2*pointsInTalent(Talent.AGGRESSIVE_BARRIER);
				Buff.affect(this, Barrier.class).setShield(shieldAmt);
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldAmt), FloatingText.SHIELDING);
				Buff.affect(this, Talent.AggressiveBarrierCooldown.class, 50f);

			}
			//attack target cleared on onAttackComplete
			sprite.attack( attackTarget.pos );

			return false;

		} else {

			if (fieldOfView[attackTarget.pos] && getCloser( attackTarget.pos )) {

				attackTarget = null;
				return true;

			} else {
				ready();
				attackTarget = null;
				return false;
			}

		}
	}

	public Char attackTarget(){
		return attackTarget;
	}
	
	//summoning, Summoning PD helpers
	public int getAttackSkill(){
		return attackSkill;
	}

	public void setEnemy(Char enemy){
		this.attackTarget = enemy;
	}

	public static com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE arrangeBlast(int pos, com.watabou.noosa.Visual sprite, int type){
		return arrangeBlast(pos, sprite, type, 1.5f);
	}

	public static com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE arrangeBlast(int pos, com.watabou.noosa.Visual sprite, int type, float range) {
		com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica aim;
		if (pos % Dungeon.level.width() > 10){
			aim = new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(pos, pos - 1, com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.WONT_STOP);
		} else {
			aim = new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(pos, pos + 1, com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.WONT_STOP);
		}
		com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE aoe = new com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE(aim, range, 360, com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.FRIENDLY_PROJECTILE);
		if (sprite.visible) {
			for (com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica ray : aoe.rays) {
				((com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile) sprite.parent.recycle(com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.class)).reset(
						type, sprite, ray.path.get(ray.dist), null);
			}
		}
		return aoe;
	}

	public void rest( boolean fullRest ) {
		Dungeon.level.onHeroWaited(this);
		TransformationTalents.onRest(this); //Transformation PD talent catalog
		com.shatteredpixel.shatteredpixeldungeon.actors.XunHooks.onRest(this); //xun
		spendAndNextConstant( TIME_TO_REST );
		if (perks.contains(Perks.Perk.HOLD_FAST)){
			Buff.affect(this, Perks.PerkHoldFast.class).pos = pos;
		}
		if (hasTalent(Talent.HOLD_FAST)){
			if (!heroClass.is(HeroClass.WARRIOR) || buff(BrokenSeal.WarriorShield.class) != null) {
				Buff.affect(this, HoldFast.class).pos = pos;
			}
		}
		if (hasTalent(Talent.PATIENT_STRIKE)){
			Buff.affect(Dungeon.hero, Talent.PatientStrikeTracker.class).pos = Dungeon.hero.pos;
		}
		if (!fullRest) ScorchedAlchemist.onRest(this); //scorched, Steady Aim
		if (!fullRest) {
			if (sprite != null && com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) {
				sprite.showStatus(CharSprite.DEFAULT, Messages.get(this, "wait"));
			} else if (sprite != null) {
				//Shittened PD, the hero mutters something different each time
				int min = 0, max = 17;
				int randomNumber = min + (int)(max * (1f - Math.sqrt(0.96f - Random.Float() * Random.Float())));
				if (randomNumber > 15) {
					randomNumber = 15;
				}

				String status = Messages.get(this, "wait_" + randomNumber);

				sprite.showStatus(CharSprite.DEFAULT, status);
				if (status.contains("dies")) {
					for (Item item : belongings.backpack) {
						if (item instanceof Ankh) {
							item.detach(belongings.backpack);
						}
					}

					for (int i = 0; i < 5; i++) damage(999, this);
					GLog.n("You waited yourself to death");
					Badges.validateBoredom();
				}
			}
		}
		RearrangedHero.onRest(this, fullRest); //rearranged
		resting = fullRest;
	}
	
	@Override
	public int attackProc( final Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		damage = XunHeroes.attackProc( this, enemy, damage ); //xun
		damage = RemixedSkills.attackProc( this, enemy, damage ); //reremixed, the Gnoll's rage
		damage = com.shatteredpixel.shatteredpixeldungeon.MusicImplant.attackProc( this, enemy, damage ); //musicimplant
		com.shatteredpixel.shatteredpixeldungeon.DeisticPD.onHeroHit( this, enemy ); //deistic, blue wraith
		com.shatteredpixel.shatteredpixeldungeon.LoreGoo.attackProc( this, enemy ); //lore

		KindOfWeapon wep;
		if (RingOfForce.fightingUnarmed(this) && !RingOfForce.unarmedGetsWeaponEnchantment(this)){
			wep = null;
		} else {
			wep = belongings.attackingWeapon();
		}

		//greedy, the shiva bangle learns from every blow
		if (buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class) != null) {
			buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class).onAttack();
		}

		damage = Talent.onAttackProc( this, enemy, damage );
		if (buff(com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.LeanyElixir.Lean.class) != null) damage *= 2; //Community PD
		damage = dragonicOnAttackProc( enemy, damage );
		damage = Perks.onAttackProc( this, enemy, damage );
		damage = com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.onAttackProc( this, enemy, damage );

		if (wep != null) {
			damage = wep.proc( this, enemy, damage );
		} else {

			if (buff(BodyForm.BodyFormBuff.class) != null && buff(BodyForm.BodyFormBuff.class).enchant() != null){
				damage = buff(BodyForm.BodyFormBuff.class).enchant().proc(new WornShortsword(), this, enemy, damage);
			}
			if (enemy.isAlive() && buff(HolyWeapon.HolyWepBuff.class) != null) {
				int dmg = subClass.is(HeroSubClass.PALADIN) ? 6 : 2;
				enemy.damage(Math.round(dmg * Weapon.Enchantment.genericProcChanceMultiplier(this)), HolyWeapon.INSTANCE);
			}
			if (enemy.isAlive() && buff(Smite.SmiteTracker.class) != null) {
				enemy.damage(Smite.bonusDmg(this, enemy), Smite.INSTANCE);
			}
			//greedy, the shiva bangle hits harder bare handed
			if (buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class) != null) {
				damage = buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class).damageBonus(damage);
			}
		}
		
		switch (subClass) {
		case SNIPER:
		case ECH_ALLROUNDER: //ech, also a Sniper
			if (wep instanceof MissileWeapon && !(wep instanceof SpiritBow.SpiritArrow) && enemy != this) {
				Actor.add(new Actor() {
					
					{
						actPriority = VFX_PRIO;
					}
					
					@Override
					protected boolean act() {
						if (enemy.isAlive()) {
							if (hasTalent(Talent.SHARED_UPGRADES)){
								int levelBonus = Math.min( 2*pointsInTalent(Talent.SHARED_UPGRADES), wep.buffedLvl() );
								// bonus dmg is 16.67% x weapon level, max of 2/4/6
								float bonusDmg = levelBonus/6f;
								Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION + levelBonus).set(enemy.id(), bonusDmg);
							} else {
								Buff.prolong(Hero.this, SnipersMark.class, SnipersMark.DURATION).set(enemy.id(), 0);
							}
						}
						Actor.remove(this);
						return true;
					}
				});
			}
			break;
		default:
		}

		damage = RearrangedHero.attackProc(this, enemy, wep, damage); //rearranged
		damage = BAHero.attackProc(this, enemy, damage, wep); //bluearchive
		damage = RBAHero.attackProc(this, enemy, wep, damage); //rebluearchive

		return damage;
	}
	
	@Override
	public int defenseProc( Char enemy, int damage ) {
		damage = BAHero.defenseProc(this, enemy, damage); //bluearchive
		damage = HackerHero.reverseProxy(this, enemy, damage); //ringed
		ElementalTalents.onDefense(this, enemy); //elemental, Charming Chemicals

		//Cursed PD's guard turns a blow aside, see Defense
		if (guardProc( enemy, damage )) return 0;

		//Transformation PD, the Slime Girl
		damage = Talent.onSlimeDefense( this, enemy, damage );
		damage = TransformationTalents.onDefenseProc( this, enemy, damage );
		
		if (damage > 0 && subClass.is(HeroSubClass.BERSERKER)){
			Berserk berserk = Buff.affect(this, Berserk.class);
			berserk.damage(damage);
		}
		
		if (belongings.armor() != null) {
			damage = belongings.armor().proc( enemy, this, damage );
		} else {
			if (buff(BodyForm.BodyFormBuff.class) != null
				&& buff(BodyForm.BodyFormBuff.class).glyph() != null){
				damage = buff(BodyForm.BodyFormBuff.class).glyph().proc(new ClothArmor(), enemy, this, damage);
			}
			if (buff(HolyWard.HolyArmBuff.class) != null){
				int blocking = subClass.is(HeroSubClass.PALADIN) ? 3 : 1;
				damage -= Math.round(blocking * Armor.Glyph.genericProcChanceMultiplier(enemy));
			}
		}

		//Ryuse's PD, armor worn in extra slots
		for (Armor extra : belongings.extraArmorsWorn()) {
			damage = extra.proc( enemy, this, damage );
		}

		damage = RearrangedHero.shieldProc(this, enemy, damage); //rearranged, the Knight's shield

		WandOfLivingEarth.RockArmor rockArmor = buff(WandOfLivingEarth.RockArmor.class);
		if (rockArmor != null) {
			damage = rockArmor.absorb(damage);
		}

		damage = RearrangedHero.defenseProc(this, enemy, damage); //rearranged
		damage = RBAHero.defenseProc(this, enemy, damage); //rebluearchive
		XunTalents.interruptMeal(this); //xun, Toilsome Meal

		damage = ScorchedTroll.defenseProc(this, enemy, damage); //scorched, the Warsmith's anvil
		return super.defenseProc( enemy, damage );
	}

	@Override
	public int glyphLevel(Class<? extends Armor.Glyph> cls) {
		if (com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.bookCurse(this)) return -1; //expanded, cursed Spectronomicon
		//Ryuse's PD, a glyph on armor worn in an extra slot counts too
		for (Armor extra : belongings.extraArmorsWorn()) {
			if (extra.hasGlyph(cls, this)) {
				int lvl = Math.max(super.glyphLevel(cls), extra.buffedLvl());
				if (belongings.armor() != null && belongings.armor().hasGlyph(cls, this)) {
					lvl = Math.max(lvl, belongings.armor.buffedLvl());
				}
				return lvl;
			}
		}
		//rearranged, glyphs on the Knight's shield
		if (belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.KnightsShield.class) != null
				&& (belongings.armor() == null || !belongings.armor().hasGlyph(cls, this))
				&& belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.KnightsShield.class).hasGlyph(cls, this)) {
			return Math.max(super.glyphLevel(cls), belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.KnightsShield.class).buffedLvl());
		}
		if (belongings.armor() != null && belongings.armor().hasGlyph(cls, this)){
			return Math.max(super.glyphLevel(cls), belongings.armor.buffedLvl());
		} else if (buff(BodyForm.BodyFormBuff.class) != null
				&& buff(BodyForm.BodyFormBuff.class).glyph() != null
				&& buff(BodyForm.BodyFormBuff.class).glyph().getClass() == cls){
			return belongings.armor() != null ? belongings.armor.buffedLvl() : 0;
		} else {
			return super.glyphLevel(cls);
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		dmg = com.shatteredpixel.shatteredpixeldungeon.TrapDungeon.damageTaken( this, dmg, src ); //trap dungeon armor
		dmg = com.shatteredpixel.shatteredpixeldungeon.DeisticPD.damageTaken( this, dmg, src ); //deistic races
		dmg = ScorchedHeretic.damageTaken( this, dmg, src ); //scorched
		dmg = ScorchedTroll.damageTaken( this, dmg, src ); //scorched, the Troll
		dmg = ScorchedElementalist.damageTaken( this, dmg, src ); //scorched, the Elementalist
		dmg = com.shatteredpixel.shatteredpixeldungeon.EchPD.heroDamage( this, dmg, src ); //ech, Ech Rules
		if (Dungeon.godMode()) {
			return;
		}

		if (buff(TimekeepersHourglass.timeStasis.class) != null
				|| buff(TimeStasis.class) != null) {
			return;
		}

		//regular damage interrupt, triggers on any damage except specific mild DOT effects
		// unless the player recently hit 'continue moving', in which case this is ignored
		if (!(src instanceof Hunger || src instanceof Viscosity.DeferedDamage || src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementBuff) && damageInterrupt) {
			interrupt();
		}
		//ringed, the ring of Nahida softens elemental reactions on the wearer
		if (src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementBuff && buff(com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfNahida.Nahida.class) != null) {
			dmg = Math.round(dmg / com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfNahida.elementalMastery(this));
		}

		if (this.buff(Drowsy.class) != null){
			Buff.detach(this, Drowsy.class);
			GLog.w( Messages.get(this, "pain_resist") );
		}

		//the Zealot's Hidden Power (Devoted PD), a big hit hides them for a moment
		if (pointsInTalent(Talent.HIDDEN_POWER) != 0){
			if (dmg >= HT/5) Buff.affect(this, Invisibility.class, 1f+pointsInTalent(Talent.HIDDEN_POWER));
		}

		//Experienced PD's Steel Skin. A hit that would kill from full health is halved
		if (perks.contains(Perks.Perk.NO_ONESHOTS) && dmg >= HT && HP == HT){
			dmg /= 2;
		}

		//temporarily assign to a float to avoid rounding a bunch
		float damage = dmg;

		//Matt Edition, wrath and pride
		if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.WRATH)) damage *= 1.3f;
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class) != null) {
			buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class).onHeroGotHit();
			damage *= buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class).getIncomingDamageMultiplier();
		}

		Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
		if (!(src instanceof Char)){
			//reduce damage here if it isn't coming from a character (if it is we already reduced it)
			if (endure != null){
				damage = endure.adjustDamageTaken(dmg);
			}
			//the same also applies to challenge scroll damage reduction
			if (buff(ScrollOfChallenge.ChallengeArena.class) != null){
				damage *= 0.67f;
			}
			//and to monk meditate damage reduction
			if (buff(MonkEnergy.MonkAbility.Meditate.MeditateResistance.class) != null){
				damage *= 0.2f;
			}
			//rearranged, the Medic's painkiller
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PainKiller.class) != null) {
				damage *= 0.5f;
			}
		}

		//unused, could be removed
		CapeOfThorns.Thorns thorns = buff( CapeOfThorns.Thorns.class );
		if (thorns != null) {
			damage = thorns.proc((int)damage, (src instanceof Char ? (Char)src : null),  this);
		}

		if (buff(Talent.WarriorFoodImmunity.class) != null){
			if (pointsInTalent(Talent.IRON_STOMACH) == 1)       damage /= 4f;
			else if (pointsInTalent(Talent.IRON_STOMACH) == 2)  damage = 0;
		}

		//Reforged's Reflection, a share of every hit goes back at the attacker and the rest is softened
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.artificer.Reflection.ReflectionTracker reflection =
				buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.artificer.Reflection.ReflectionTracker.class);
		if (reflection != null && src instanceof Char) {
			damage = reflection.handledamageTaken((Char) src, damage);
		}

		//the Zealot's Esoteric Mind (Devoted PD), the trinket soaks up a little of every hit
		if (hasTalent(Talent.ESOTERIC_MIND)) {
			com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket ref = belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket.class);
			if (ref != null) {
				int max = ref.level();

				if (pointsInTalent(Talent.ESOTERIC_MIND) == 1 && max == 3) damage -= Random.NormalIntRange(0, max);
				else if (pointsInTalent(Talent.ESOTERIC_MIND) == 2) damage -= Random.NormalIntRange(0, max);
				damage = Math.max(0, damage);
			}
		}

		//Ryuse's PD helmets
		damage = com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.onDamageTaken( this, damage, src );

		dmg = Math.round(damage);
		dmg = RearrangedHero.damageTaken(this, dmg, src); //rearranged
		dmg = BAHero.magicShield(this, dmg, src); //bluearchive
		dmg = RBAHero.damageTaken(this, dmg, src); //rebluearchive

		//we ceil this one to avoid letting the player easily take 0 dmg from tenacity early
		dmg = (int)Math.ceil(dmg * RingOfTenacity.damageMultiplier( this ));
		com.shatteredpixel.shatteredpixeldungeon.actors.DerangedChar.onHeroDamaged(this, dmg); //deranged, No HP

		//Transformation PD talents that react to a hit (Alchemy Shield, Dying Will, the Friar's sanity loss)
		dmg = Talent.onHeroDamage( this, dmg, src );
		XunTalents.onHeroDamaged( this, dmg, src ); //xun, Psionic Blast

		dmg = com.shatteredpixel.shatteredpixeldungeon.items.rings.specialrings.IronRing.capDamage(this, dmg); //ringed, iron thimble
		int preHP = HP + shielding();
		if (src instanceof Hunger) preHP -= shielding();
		super.damage( dmg, src );
		ScorchedTroll.afterDamage(this, dmg, src); //scorched, stone skin and Boulder is Coming
		if (isAlive() && HP <= HT / 5f) Badges.validateXunUnlock(Badges.Badge.UNLOCK_WRAITH); //xun
		int postHP = HP + shielding();
		if (src instanceof Hunger) postHP -= shielding();
		int effectiveDamage = preHP - postHP;

		if (effectiveDamage <= 0) return;

		if (buff(Challenge.DuelParticipant.class) != null){
			buff(Challenge.DuelParticipant.class).addDamage(effectiveDamage);
		}

		//flash red when hit for serious damage.
		float percentDMG = effectiveDamage / (float)preHP; //percent of current HP that was taken
		float percentHP = 1 - ((HT - postHP) / (float)HT); //percent health after damage was taken
		// The flash intensity increases primarily based on damage taken and secondarily on missing HP.
		float flashIntensity = 0.25f * (percentDMG * percentDMG) / percentHP;
		//if the intensity is very low don't flash at all
		if (flashIntensity >= 0.05f){
			flashIntensity = Math.min(1/3f, flashIntensity); //cap intensity at 1/3
			GameScene.flash( (int)(0xFF*flashIntensity) << 16 );
			if (isAlive()) {
				if (flashIntensity >= 1/6f) {
					Sample.INSTANCE.play(Assets.Sounds.HEALTH_CRITICAL, 1/3f + flashIntensity * 2f);
					BAHero.healthYell(this, true); //bluearchive
					RBAHero.healthWarn(this, true); //rebluearchive
				} else {
					Sample.INSTANCE.play(Assets.Sounds.HEALTH_WARN, 1/3f + flashIntensity * 4f);
					BAHero.healthYell(this, false); //bluearchive
					RBAHero.healthWarn(this, false); //rebluearchive
				}
				//hero gets interrupted on taking serious damage, regardless of any other factor
				interrupt();
				damageInterrupt = true;
			}
		}
	}
	
	public void checkVisibleMobs() {
		ArrayList<Mob> visible = new ArrayList<>();

		boolean newMob = false;

		Mob target = null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (fieldOfView[ m.pos ] && m.landmark() != null){
				Notes.add(m.landmark());
			}

			//the eight tentacles round Cthulhu are always there and never a danger by themselves
			if (fieldOfView[ m.pos ] && m.alignment == Alignment.ENEMY && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuRoot)) {
				visible.add(m);
				if (!visibleEnemies.contains( m )) {
					newMob = true;
				}

				//only do a simple check for mind visioned enemies, better performance
				if ((!mindVisionEnemies.contains(m) && QuickSlotButton.autoAim(m) != -1)
						|| (mindVisionEnemies.contains(m) && new Ballistica( pos, m.pos, Ballistica.PROJECTILE ).collisionPos == m.pos)) {
					if (target == null) {
						target = m;
					} else if (distance(target) > distance(m)) {
						target = m;
					}
					if (m instanceof Snake && Dungeon.level.distance(m.pos, pos) <= 4
							&& !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_EXAMINING)){
						GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_EXAMINING);
						//we set to read here to prevent this message popping up a bunch
						Document.ADVENTURERS_GUIDE.readPage(Document.GUIDE_EXAMINING);
					}
				}
			}
		}

		Char lastTarget = QuickSlotButton.lastTarget;
		if (target != null && (lastTarget == null ||
							!lastTarget.isAlive() || !lastTarget.isActive() ||
							lastTarget.alignment == Alignment.ALLY ||
							!fieldOfView[lastTarget.pos])){
			QuickSlotButton.target(target);
		}
		
		if (newMob) {
			if (resting){
				Dungeon.observe();
			}
			interrupt();
		}

		visibleEnemies = visible;

		//we also scan for blob landmarks here
		for (Blob b : Dungeon.level.blobs.values().toArray(new Blob[0])){
			if (b.volume > 0 && b.landmark() != null && !Notes.contains(b.landmark())){
				int cell;
				boolean found = false;
				//if a single cell within the blob is visible, we add the landmark
				for (int i=b.area.top; i < b.area.bottom; i++) {
					for (int j = b.area.left; j < b.area.right; j++) {
						cell = j + i* Dungeon.level.width();
						if (fieldOfView[cell] && b.cur[cell] > 0) {
							Notes.add( b.landmark() );
							found = true;
							break;
						}
					}
					if (found) break;
				}

				//Clear blobs that only exist for landmarks.
				// Might want to make this a properly if it's used more
				if (found && b instanceof WeakFloorRoom.WellID){
					b.fullyClear();
				}
			}
		}
	}
	
	public ArrayList<Mob> visibleEnemiesList() { return new ArrayList<>(visibleEnemies); } //Magic Ling

	public int visibleEnemies() {
		return visibleEnemies.size();
	}
	
	public Mob visibleEnemy( int index ) {
		return visibleEnemies.get(index % visibleEnemies.size());
	}

	public ArrayList<Mob> getVisibleEnemies(){
		return new ArrayList<>(visibleEnemies);
	}
	
	private boolean walkingToVisibleTrapInFog = false;
	
	private boolean getCloser( final int target ) {

		if (target == pos)
			return false;

		if (rooted) {
			PixelScene.shake( 1, 1f );
			return false;
		}
		
		int step = -1;

		//magicling, the hollow's box pushing floor only allows one straight step at a time
		if (Dungeon.level != null && Dungeon.level.onlyBoxMove) {
			int w = Dungeon.level.width();
			int dx = (target % w) - (pos % w);
			int dy = (target / w) - (pos / w);
			if (Math.abs(dx) + Math.abs(dy) != 1) {
				sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "not_move"));
				return false;
			}
		}
		
		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			if (Actor.findChar( target ) == null) {
				if (Dungeon.level.passable[target] || Dungeon.level.avoid[target]) {
					step = target;
				}
				if (walkingToVisibleTrapInFog
						&& Dungeon.level.traps.get(target) != null
						&& Dungeon.level.traps.get(target).visible
						&& Dungeon.level.traps.get(target).active){
					return false;
				}
			}
			
		} else {

			boolean newPath = false;
			if (path == null || path.isEmpty() || !Dungeon.level.adjacent(pos, path.getFirst()))
				newPath = true;
			else if (path.getLast() != target)
				newPath = true;
			else {
				if (!Dungeon.level.passable[path.get(0)] || Actor.findChar(path.get(0)) != null) {
					newPath = true;
				}
			}

			if (newPath) {

				int len = Dungeon.level.length();
				boolean[] p = Dungeon.level.passable;
				boolean[] v = Dungeon.level.visited;
				boolean[] m = Dungeon.level.mapped;
				boolean[] passable = new boolean[len];
				for (int i = 0; i < len; i++) {
					passable[i] = p[i] && (v[i] || m[i]);
				}

				PathFinder.Path newpath = Dungeon.findPath(this, target, passable, fieldOfView, true);
				if (newpath != null && path != null && newpath.size() > 2*path.size()){
					path = null;
				} else {
					path = newpath;
				}
			}

			if (path == null) return false;
			step = path.removeFirst();

		}

		if (step != -1) {

			float delay = 1;

			if (buff(GreaterHaste.class) != null){
				delay = 0;
			}
			delay = RBAHero.moveDelay(this, delay); //rebluearchive, Shiroko's bicycle

			if (Dungeon.level.pit[step] && !Dungeon.level.solid[step]
					&& (!flying || buff(Levitation.class) != null && buff(Levitation.class).detachesWithinDelay(delay / speed()))){
				if (!Chasm.jumpConfirmed){
					Chasm.heroJump(this);
					interrupt();
				} else {
					flying = false;
					remove(buff(Levitation.class)); //directly remove to prevent cell pressing
					Chasm.heroFall(target);
				}
				canSelfTrample = false;
				return false;
			}

			if (buff(GreaterHaste.class) != null){
				buff(GreaterHaste.class).spendMove();
			}

			if (subClass.is(HeroSubClass.FREERUNNER)){
				Buff.affect(this, Momentum.class).gainStack();
			}
			SummoningHooks.onStep(this); //summoning

			RearrangedHero.onStep(this); //rearranged
			RBAHero.onStep(this); //rebluearchive

			step = com.shatteredpixel.shatteredpixeldungeon.TooCruel.heroMove(this, step); //toocruel, Slippery Floor
			sprite.move(pos, step);
			move(step);

			spend( delay / speed() );
			if (BAHero.onMove(this)) spend( -delay / speed() ); //bluearchive
			RearrangedRework.afterStep(this, delay / speed()); //rearranged, Quick Step
			justMoved = true; //rearranged
			ScorchedTroll.onStep(this, step); //scorched, the Geomancer
			
			search(false);

			//Pixel Dungeon Reforged, the Barrier Breaker challenge burns every door the hero walks into
			if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.BARRIER_BREAKER)
					&& (Dungeon.level.map[step] == Terrain.DOOR || Dungeon.level.map[step] == Terrain.OPEN_DOOR)) {
				Level.set(step, Terrain.EMBERS);
				com.watabou.noosa.audio.Sample.INSTANCE.play(Assets.Sounds.BLAST);
				CellEmitter.center(step).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle.FACTORY, 10);
				spend(speed());
				GameScene.updateMap(step);
			}

			return true;

		} else {

			return false;
			
		}

	}
	
	public boolean handle( int cell ) {
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.outOfControl( this )) return false; //toocruelold, Zealot
		cell = FinalLevel.aimAt( cell );
		
		if (cell == -1) {
			return false;
		}

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
			Dungeon.level.updateFieldOfView( this, fieldOfView );
		}

		if (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell]
				&& Dungeon.level.traps.get(cell) != null
				&& Dungeon.level.traps.get(cell).visible
				&& Dungeon.level.traps.get(cell).active) {
			walkingToVisibleTrapInFog = true;
		} else {
			walkingToVisibleTrapInFog = false;
		}
		
		if (com.shatteredpixel.shatteredpixeldungeon.RescuePD.bash( this, cell )) return false; //rescue, Bashable Bookshelves mode

		Char ch = Actor.findChar( cell );
		Heap heap = Dungeon.level.heaps.get( cell );

		if (Dungeon.level.map[cell] == Terrain.ALCHEMY && cell != pos) {
			
			curAction = new HeroAction.Alchemy( cell );
			
		} else if (ch instanceof Mob && (fieldOfView[cell] || Char.hasProp(ch, Property.OBJECT))) {

			if (((Mob) ch).heroShouldInteract()) {
				curAction = new HeroAction.Interact( ch );
			} else {
				curAction = new HeroAction.Attack( ch );
			}

		//TODO perhaps only trigger this if hero is already adjacent? reducing mistaps
		} else if (Dungeon.level instanceof MiningLevel &&
					belongings.getItem(Pickaxe.class) != null &&
				(Dungeon.level.map[cell] == Terrain.WALL
						|| Dungeon.level.map[cell] == Terrain.WALL_DECO
						|| Dungeon.level.map[cell] == Terrain.MINE_CRYSTAL
						|| Dungeon.level.map[cell] == Terrain.MINE_BOULDER)){

			curAction = new HeroAction.Mine( cell );

		} else if (heap != null
				//moving to an item doesn't auto-pickup when enemies are near...
				&& (visibleEnemies.size() == 0 || cell == pos ||
				//...but only for standard heaps. Chests and similar open as normal.
				(heap.type != Type.HEAP && heap.type != Type.FOR_SALE))) {

			switch (heap.type) {
			case HEAP:
				curAction = new HeroAction.PickUp( cell );
				break;
			case FOR_SALE: case FOR_SOUL_SALE:
				curAction = heap.size() == 1 && heap.peek().value() > 0 ?
					new HeroAction.Buy( cell ) :
					new HeroAction.PickUp( cell );
				break;
			default:
				curAction = new HeroAction.OpenChest( cell );
			}
			
		} else if (Dungeon.level.map[cell] == Terrain.LOCKED_DOOR
				|| Dungeon.level.map[cell] == Terrain.HERO_LKD_DR
				|| Dungeon.level.map[cell] == Terrain.CRYSTAL_DOOR
				|| Dungeon.level.map[cell] == Terrain.LOCKED_EXIT) {
			
			curAction = new HeroAction.Unlock( cell );
			
		} else if (Dungeon.level.getTransition(cell) != null
				//moving to a transition doesn't automatically trigger it when enemies are near
				&& (visibleEnemies.size() == 0 || cell == pos)
				&& !Dungeon.level.locked
				&& !Dungeon.level.plants.containsKey(cell)
				&& (Dungeon.depth < 26 || Dungeon.level.getTransition(cell).type == LevelTransition.Type.REGULAR_ENTRANCE) ) {

			curAction = new HeroAction.LvlTransition( cell );
			
		}  else {
			
			curAction = new HeroAction.Move( cell );
			lastAction = null;
			
		}

		return true;
	}
	
	public void earnExp( int exp, Class source ) {
		exp = com.shatteredpixel.shatteredpixeldungeon.TooCruel.earnExp(this, exp, source); //toocruel
		exp = PusherHero.earnExp(this, exp); //pushpull, Experience Increase
		exp = com.shatteredpixel.shatteredpixeldungeon.MusicImplant.expGain(exp, source); //musicimplant, quick learner
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) exp = Math.round(exp * com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAptitude.experienceMultiplier(this)); //chancel

		//xp granted by ascension challenge is only for on-exp gain effects
		if (source != AscensionChallenge.class) {
			this.exp += exp;
			this.totalExp += exp;
		}
		float percent = exp/(float)maxExp();

		int neededExp = com.shatteredpixel.shatteredpixeldungeon.items.PsycheChest.neededExp();
		if (grinding && totalExp >= neededExp){
			int souCount = 0;
			while (totalExp >= neededExp) {
				totalExp -= neededExp;
				souCount++;
			}
			com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade sou = new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade();
			sou.quantity(souCount);
			if (!sou.collect()){
				Dungeon.level.drop(sou, pos);
			} else {
				GLog.p( Messages.get(this, "you_now_have", sou.name()) );
			}
		}

		EtherealChains.chainsRecharge chains = buff(EtherealChains.chainsRecharge.class);
		if (chains != null) chains.gainExp(percent);

		HornOfPlenty.hornRecharge horn = buff(HornOfPlenty.hornRecharge.class);
		if (horn != null) horn.gainCharge(percent);
		
		AlchemistsToolkit.kitEnergy kit = buff(AlchemistsToolkit.kitEnergy.class);
		if (kit != null) kit.gainCharge(percent);
		ScorchedAlchemist.onExp(this, percent); //scorched, Portable Kit

		MasterThievesArmband.Thievery armband = buff(MasterThievesArmband.Thievery.class);
		if (armband != null) armband.gainCharge(percent);

		Berserk berserk = buff(Berserk.class);
		if (berserk != null) berserk.recover(percent);
		com.shatteredpixel.shatteredpixeldungeon.items.Hulu.Charger hulu = buff(com.shatteredpixel.shatteredpixeldungeon.items.Hulu.Charger.class); //fellow
		if (hulu != null) hulu.gainExp(percent);
		com.shatteredpixel.shatteredpixeldungeon.actors.CommunityHooks.onHeroExp(this, exp); //Community PD, Necklace of Ice
		
		if (source != PotionOfExperience.class) {
			for (Item i : belongings) {
				i.onHeroGainExp(percent, this);
			}
			if (buff(Talent.RejuvenatingStepsFurrow.class) != null){
				buff(Talent.RejuvenatingStepsFurrow.class).countDown(percent*200f);
				if (buff(Talent.RejuvenatingStepsFurrow.class).count() <= 0){
					buff(Talent.RejuvenatingStepsFurrow.class).detach();
				}
			}
			if (buff(ElementalStrike.ElementalStrikeFurrowCounter.class) != null){
				buff(ElementalStrike.ElementalStrikeFurrowCounter.class).countDown(percent*20f);
				if (buff(ElementalStrike.ElementalStrikeFurrowCounter.class).count() <= 0){
					buff(ElementalStrike.ElementalStrikeFurrowCounter.class).detach();
				}
			}
			if (buff(HallowedGround.HallowedFurrowTracker.class) != null){
				buff(HallowedGround.HallowedFurrowTracker.class).countDown(percent*100f);
				if (buff(HallowedGround.HallowedFurrowTracker.class).count() <= 0){
					buff(HallowedGround.HallowedFurrowTracker.class).detach();
				}
			}
		}
		
		boolean levelUp = false;
		while (this.exp >= maxExp()) {
			this.exp -= maxExp();

			if (buff(Talent.WandPreservationCounter.class) != null
				&& pointsInTalent(Talent.WAND_PRESERVATION) == 2){
				buff(Talent.WandPreservationCounter.class).detach();
			}

			if (lvl < com.shatteredpixel.shatteredpixeldungeon.GameModes.maxLevel()) { //even shorter caps the level
				lvl++;
				levelUp = true;
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AliceThresholdBuff.onLevelUp(this); //ringed, the Threshold Line challenge
				com.shatteredpixel.shatteredpixeldungeon.items.rings.RingedRing.refreshAllEquippedOfType(this, com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfDiscount.class); //ringed
				TransformationTalents.onLevelUp(this); //Transformation PD talent catalog
				RBAHero.onLevelUp(this); //rebluearchive
				
				if (buff(ElixirOfMight.HTBoost.class) != null){
					buff(ElixirOfMight.HTBoost.class).onLevelUp();
				}
				
				updateHT( true );
				attackSkill++;
				defenseSkill++;
				if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) Perks.earnPerk(this);
				RearrangedTalents.onLevelUp(this); //rearranged
				com.shatteredpixel.shatteredpixeldungeon.ButteredArena.onLevelUp(this); //buttered, heals and starts the next wave
				summoningLevelUp();

			} else {
				Buff.prolong(this, Bless.class, Bless.DURATION);
				this.exp = 0;

				GLog.newLine();
				GLog.p( Messages.get(this, "level_cap"));
				Sample.INSTANCE.play( levelUpSound() );
			}
			
		}
		
		if (levelUp) {
			
			if (sprite != null) {
				GLog.newLine();
				GLog.p( Messages.get(this, "new_level") );
				sprite.showStatus( CharSprite.POSITIVE, Messages.get(Hero.class, "level_up") );
				BAHero.levelUpYell(this); //bluearchive
				Sample.INSTANCE.play( levelUpSound() );
				if (lvl < Talent.tierLevelThresholds[Talent.MAX_TALENT_TIERS+1]){
					GLog.newLine();
					GLog.p( Messages.get(this, "new_talent") );
					StatusPane.talentBlink = 10f;
					WndHero.lastIdx = 1;
				}
			}
			
			Item.updateQuickslot();
			
			Badges.validateLevelReached();
		}
	}
	
	public int maxExp() {
		return maxExp( lvl );
	}
	
	public static int maxExp( int lvl ){
		//Matt Edition, Sin of Sloth
		if (Dungeon.hero == null) {
			if (Dungeon.isSinActive(com.shatteredpixel.shatteredpixeldungeon.Sins.SLOTH)) return com.shatteredpixel.shatteredpixeldungeon.GameModes.maxExp(lvl, (int)(4 + lvl * 4.5));
		} else if (Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sloth.class) != null) {
			return com.shatteredpixel.shatteredpixeldungeon.GameModes.maxExp(lvl, 4 + lvl * 4);
		}
		return com.shatteredpixel.shatteredpixeldungeon.GameModes.maxExp(lvl, 5 + lvl * 5); //half
	}
	
	public boolean isStarving() {
		if (com.shatteredpixel.shatteredpixeldungeon.MusicImplant.satiationOn()) return com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Satiation.isStarving(this); //musicimplant
		return Buff.affect(this, Hunger.class).isStarving();
	}
	
	@Override
	public boolean add( Buff buff ) {

		if (buff.type == Buff.buffType.NEGATIVE &&
				(buff(TimekeepersHourglass.timeStasis.class) != null || buff(TimeStasis.class) != null)) {
			return false;
		}

		boolean added = super.add( buff );

		if (sprite != null && added) {
			String msg = buff.heroMessage();
			if (msg != null){
				GLog.w(msg);
			}

			if (buff instanceof Paralysis || buff instanceof Vertigo) {
				interrupt();
			}

		}
		
		BuffIndicator.refreshHero();

		return added;
	}
	
	@Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			BuffIndicator.refreshHero();
			return true;
		}
		return false;
	}
	
	@Override
	protected synchronized void onRemove() {
		//same as super, except we retain charger for rankings purposes
		for (Buff buff : buffs()) {
			if (buff instanceof MeleeWeapon.Charger){
				Actor.remove(buff);
			} else {
				buff.detach();
			}
		}
	}

	@Override
	public void die( Object cause ) {

		//transformation, the Resurrection spell brings the hero back once
		if (TransformationTalents.revives(this)) return;

		//catches anything that kills without dealing damage
		if (Dungeon.godMode()) {
			HP = HT;
			return;
		}

		if (RearrangedHero.preventsDeath(this, cause)) return; //rearranged
		if (RemixedSkills.necroRevive(this)) return; //reremixed
		RBAHero.onDie(this, cause); //rebluearchive
		if (ScorchedHeretic.preventsDeath(this)) return; //scorched, Pact of Knot

		curAction = null;

		Ankh ankh = null;

		//look for ankhs in player inventory, prioritize ones which are blessed.
		for (Ankh i : belongings.getAllItems(Ankh.class)){
			if (ankh == null || i.isBlessed()) {
				ankh = i;
			}
		}

		if (ankh != null) {
			interrupt();

			if (ankh.isBlessed()) {
				this.HP = HT / 4;

				PotionOfHealing.cure(this);
				Buff.prolong(this, Invulnerability.class, Invulnerability.DURATION);

				SpellSprite.show(this, SpellSprite.ANKH);
				GameScene.flash(0x80FFFF40);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.w(Messages.get(this, "revive"));
				Statistics.ankhsUsed++;
				Catalog.countUse(Ankh.class);

				//Transformation PD, a blessed ankh clears the Friar's mind a little
				if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason.class) != null){
					com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason.gainReason(this, 50);
					Buff.detach(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Fear.class);
					Buff.detach(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Despair.class);
					Buff.detach(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Paranoia.class);
					Buff.detach(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Ecstasy.class);
				}

				ankh.detach(belongings.backpack);

				for (Char ch : Actor.chars()) {
					if (ch instanceof DriedRose.GhostHero) {
						((DriedRose.GhostHero) ch).sayAnhk();
						return;
					}
				}
			} else {

				//this is hacky, basically we want to declare that a wndResurrect exists before
				//it actually gets created. This is important so that the game knows to not
				//delete the run or submit it to rankings, because a WndResurrect is about to exist
				//this is needed because the actual creation of the window is delayed here
				WndResurrect.instance = new Object();
				Ankh finalAnkh = ankh;
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndResurrect(finalAnkh) );
					}
				});

				if (cause instanceof Hero.Doom) {
					((Hero.Doom)cause).onDeath();
				}

				SacrificialFire.Marked sacMark = buff(SacrificialFire.Marked.class);
				if (sacMark != null){
					sacMark.detach();
				}

			}
			return;
		}
		
		if (SerenityCleric.blessingOfLife(this)) return; //serenity, Blessing of Life

		Actor.fixTime();
		super.die( cause );
		reallyDie( cause );
	}
	
	public static void reallyDie( Object cause ) {
		
		int length = Dungeon.level.length();
		int[] map = Dungeon.level.map;
		boolean[] visited = Dungeon.level.visited;
		boolean[] discoverable = Dungeon.level.discoverable;
		
		for (int i=0; i < length; i++) {
			
			int terr = map[i];
			
			if (discoverable[i]) {
				
				visited[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
					Dungeon.level.discover( i );
				}
			}
		}
		
		Bones.leave();
		
		Dungeon.observe();
		GameScene.updateFog();
				
		Dungeon.hero.belongings.identify();

		BAHero.dieYell(Dungeon.hero); //bluearchive
		int pos = Dungeon.hero.pos;

		ArrayList<Integer> passable = new ArrayList<>();
		for (Integer ofs : PathFinder.NEIGHBOURS8) {
			int cell = pos + ofs;
			if ((Dungeon.level.passable[cell] || Dungeon.level.avoid[cell]) && Dungeon.level.heaps.get( cell ) == null) {
				passable.add( cell );
			}
		}
		Collections.shuffle( passable );

		ArrayList<Item> items = new ArrayList<>(Dungeon.hero.belongings.backpack.items);
		for (Integer cell : passable) {
			if (items.isEmpty()) {
				break;
			}

			Item item = Random.element( items );
			Dungeon.level.drop( item, cell ).sprite.drop( pos );
			items.remove( item );
		}

		for (Char c : Actor.chars()){
			if (c instanceof DriedRose.GhostHero){
				((DriedRose.GhostHero) c).sayHeroKilled();
			}
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.gameOver();
				//Shittened PD, a dozen ways to die
				if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) Sample.INSTANCE.play( Assets.Sounds.DEATH );
				else Sample.INSTANCE.play( Random.oneOf(Assets.Sounds.DEATH_1, Assets.Sounds.DEATH_2, Assets.Sounds.DEATH_3,
						Assets.Sounds.DEATH_4, Assets.Sounds.DEATH_5, Assets.Sounds.DEATH_6,
						Assets.Sounds.DEATH_7, Assets.Sounds.DEATH_8, Assets.Sounds.DEATH_9,
						Assets.Sounds.DEATH_10, Assets.Sounds.DEATH_11, Assets.Sounds.DEATH_12, Assets.Sounds.OOF) );
			}
		});

		if (cause instanceof Hero.Doom) {
			((Hero.Doom)cause).onDeath();
		}

		if (Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KetchupStormed.class) != null) Badges.validateDeathWithKetchup();

		//Shittened PD, the Dwarf King's throne room gets his victory tune, everywhere else goes quiet
		if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) {
			//Shattered leaves the music playing
		} else if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.CityBossLevel) {
			com.watabou.noosa.audio.Music.INSTANCE.play(Assets.Music.KING_VICTORY, false);
		} else {
			com.watabou.noosa.audio.Music.INSTANCE.stop();
		}

		Dungeon.deleteGame( GamesInProgress.curSlot, true );
	}

	//effectively cache this buff to prevent having to call buff(...) a bunch.
	//This is relevant because we call isAlive during drawing, which has both performance
	//and thread coordination implications if that method calls buff(...) frequently
	private Berserk berserk;

	@Override
	public boolean isAlive() {
		
		if (HP <= 0){
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Undead.class) != null) return true; //rearranged
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KromerNoDeath.class) != null) return true; //deranged
			if (berserk == null) berserk = buff(Berserk.class);
			return berserk != null && berserk.berserking();
		} else {
			berserk = null;
			return super.isAlive();
		}
	}

	//Shittened PD, the hero may take a shit, and the larva that comes out is not happy about it
	public void defecate(float larvaParalysisLength) {
		Sample.INSTANCE.play( Assets.Sounds.TURD, Random.Float(1f,3f) );
		Sample.INSTANCE.play( Assets.Sounds.GAS, 5f );
		Statistics.shitsTaken++;
		Badges.validateTurd();
		GLog.newLine();
		GLog.w( Messages.get(this, "dump") );

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa.Larva larva = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa.Larva();
		larva.pos = Dungeon.hero.pos;
		larva.HP = larva.HT = Dungeon.depth * 2;
		Buff.affect(larva, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class, larvaParalysisLength);
		GameScene.add(larva);
	}

	@Override
	public void move(int step, boolean travelling) {
		boolean wasHighGrass = Dungeon.level.map[step] == Terrain.HIGH_GRASS;

		//Onyx's badges, stepping into a capybara nest
		if (Dungeon.level.customTiles != null) for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap tiles : Dungeon.level.customTiles){
			if (tiles instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CapybaraNestRoom.NestTiles) {
				int x = step % Dungeon.level.width(), y = step / Dungeon.level.width();
				if (x >= tiles.tileX && x < tiles.tileX + tiles.tileW && y >= tiles.tileY && y < tiles.tileY + tiles.tileH) {
					Badges.validateCapybaraNest();
				}
			}
		}

		//Lovecraft PD insanity, the hero stumbles and hurts themself half the time
		if (isInsane() && isAlive() && Random.Int( 2 ) == 0){
			damage( 1, this );
			if (sprite != null) sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.MENTAL, Messages.get(this, "insane_stumble") );
		}

		//HERO MAY TAKE A SHIT (most of the time only when something was drunk or eaten that disagrees with them)
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked() && Random.Int(0,1500) == 4 && Dungeon.depth > 0 && Dungeon.branch == 0 && Dungeon.level != null && !Dungeon.level.locked){
			defecate(3f);
		}
		if (Random.Int(300) == 69 && buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CaffeineRush.class) != null) {
			defecate(3f);
			GLog.w("Damn... That coffee is really acting up.");
		}
		if (Random.Int(300) == 69 && buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Lavage.class) != null) {
			defecate(3f);
		}
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) com.shatteredpixel.shatteredpixeldungeon.items.SkinPaint.onHeroMove(this); //Shittened PD, the hero may step on a lego

		int tfFrom = pos;
		super.move( step, travelling);
		if (belongings.weapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) {
			((com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) belongings.weapon()).onHeroStep(this, tfFrom, step);
		}
		
		if (!flying && travelling) {
			stepSound( step, wasHighGrass );
		}
	}

	//Shittened PD, every kind of floor has its own footsteps (and so do the floors Shattered would have used one sound for)
	private void stepSound( int step, boolean wasHighGrass ) {
		//a copy from GitHub keeps Shattered's footsteps until Yog is beaten, see ModsUnlock
		if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) {
			if (Dungeon.level.water[pos]) {
				Sample.INSTANCE.play( Assets.Sounds.WATER, 1, Random.Float( 0.8f, 1.25f ) );
			} else if (Dungeon.level.map[pos] == Terrain.EMPTY_SP) {
				Sample.INSTANCE.play( Assets.Sounds.STURDY, 1, Random.Float( 0.96f, 1.05f ) );
			} else if (Dungeon.level.map[pos] == Terrain.GRASS
					|| Dungeon.level.map[pos] == Terrain.EMBERS
					|| Dungeon.level.map[pos] == Terrain.FURROWED_GRASS){
				if (step == pos && wasHighGrass) {
					Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				} else {
					Sample.INSTANCE.play( Assets.Sounds.GRASS, 1, Random.Float( 0.96f, 1.05f ) );
				}
			} else {
				Sample.INSTANCE.play( Assets.Sounds.STEP, 1, Random.Float( 0.96f, 1.05f ) );
			}
			return;
		}
		int depth = Dungeon.depth;
		boolean grassy = Dungeon.level.map[pos] == Terrain.GRASS
				|| Dungeon.level.map[pos] == Terrain.EMBERS
				|| Dungeon.level.map[pos] == Terrain.FURROWED_GRASS;
		String[] water = {Assets.Sounds.WATER_1, Assets.Sounds.WATER_2, Assets.Sounds.WATER_3};
		String[] wood = {Assets.Sounds.WOOD_1, Assets.Sounds.WOOD_2, Assets.Sounds.WOOD_3};
		String[] metal = {Assets.Sounds.METAL_1, Assets.Sounds.METAL_2, Assets.Sounds.METAL_3, Assets.Sounds.METAL_4};
		String[] trample = {Assets.Sounds.TRAMPLE_1, Assets.Sounds.TRAMPLE_2};
		String[] grass = {Assets.Sounds.GRASS_1, Assets.Sounds.GRASS_2, Assets.Sounds.GRASS_3};
		String[] sand = {Assets.Sounds.SAND_1, Assets.Sounds.SAND_2, Assets.Sounds.SAND_3, Assets.Sounds.SAND_4, Assets.Sounds.SAND_5};
		String[] dirt = {Assets.Sounds.DIRT_1, Assets.Sounds.DIRT_2, Assets.Sounds.DIRT_3, Assets.Sounds.DIRT_4, Assets.Sounds.DIRT_5, Assets.Sounds.DIRT_6};
		String[] step_ = {Assets.Sounds.STEP_1, Assets.Sounds.STEP_2, Assets.Sounds.STEP_3, Assets.Sounds.STEP_4,
				Assets.Sounds.STEP_5, Assets.Sounds.STEP_6, Assets.Sounds.STEP_7};

		if (Dungeon.level.water[pos]) {
			Sample.INSTANCE.play( Random.oneOf(water), 2f, Random.Float( 0.8f, 1.25f ) );
		} else if (Dungeon.level.map[pos] == Terrain.EMPTY_SP) {
			if (depth <= 0 || depth < 6 || depth > 14) {
				Sample.INSTANCE.play( Random.oneOf(wood), 1, Random.Float( 0.96f, 1.05f ) );
			} else {
				Sample.INSTANCE.play( Random.oneOf(metal), 1, Random.Float( 0.96f, 1.05f ) );
			}
		} else if (grassy) {
			if (step == pos && wasHighGrass) {
				Sample.INSTANCE.play( Random.oneOf(trample), 1, Random.Float( 0.96f, 1.05f ) );
				if (depth <= 0) Sample.INSTANCE.play( Random.oneOf(grass), 4f, Random.Float( 0.9f, 1.15f ) );
			} else if (depth < 0) {
				Sample.INSTANCE.play( Random.oneOf(sand), 3f, Random.Float( 0.9f, 1.15f ) );
			} else {
				Sample.INSTANCE.play( Random.oneOf(grass), 2f, Random.Float( 0.9f, 1.15f ) );
			}
		} else if (depth < 0) {
			Sample.INSTANCE.play( Random.oneOf(sand), 3f, Random.Float( 0.9f, 1.15f ) );
		} else if (depth == 0) {
			Sample.INSTANCE.play( Random.oneOf(grass), 2f, Random.Float( 0.9f, 1.15f ) );
		} else if (depth > 5 && depth < 11) {
			Sample.INSTANCE.play( Random.oneOf(dirt), 1.5f, Random.Float( 0.96f, 1.05f ) );
		} else {
			Sample.INSTANCE.play( Random.oneOf(step_), 1.5f, Random.Float( 0.96f, 1.05f ) );
		}
	}

	public static String levelUpSound() {
		if (com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) return Assets.Sounds.LEVELUP; //a copy from GitHub, see ModsUnlock
		return Random.oneOf(Assets.Sounds.LEVELUP_1, Assets.Sounds.LEVELUP_2, Assets.Sounds.LEVELUP_3,
				Assets.Sounds.LEVELUP_4, Assets.Sounds.LEVELUP_5, Assets.Sounds.LEVELUP_6);
	}
	
	@Override
	public void onAttackComplete() {

		if (attackTarget == null){
			curAction = null;
			super.onAttackComplete();
			return;
		}
		
		AttackIndicator.target(attackTarget);
		boolean wasEnemy = attackTarget.alignment == Alignment.ENEMY
				|| (attackTarget instanceof Mimic && attackTarget.alignment == Alignment.NEUTRAL);

		//greedy, with the Shiva bangle worn every weapon in reach takes a swing
		boolean hit = multiWielding.active()
				? multiWielding.attack(attackTarget, 1f, 0f, 1f)
				: attack(attackTarget);

		Invisibility.dispel();
		RearrangedRework.afterAttack(this, attackTarget, hit, wasEnemy); //rearranged
		if (RearrangedHero.attackUsesTurn(this)) {
			spend( attackDelay() );
		} else {
			spend( 0 ); //rearranged, a critical hit while awake or a flash slash is free
		}

		if (hit && subClass.is(HeroSubClass.GLADIATOR) && wasEnemy){
			Buff.affect( this, Combo.class ).hit(attackTarget);
		}

		if (hit && heroClass.is(HeroClass.DUELIST) && wasEnemy){
			Buff.affect( this, Sai.ComboStrikeTracker.class).addHit( attackTarget );
		}

		RearrangedHero.afterAttack(this, attackTarget); //rearranged
		RBAHero.onAttackComplete(this); //rebluearchive
		ScorchedElementalist.afterAttack(this); //scorched, the Binder's fire blade

		curAction = null;
		attackTarget = null;

		super.onAttackComplete();
	}
	
	@Override
	public void onMotionComplete() {
		GameScene.checkKeyHold();
	}
	
	@Override
	public void onOperateComplete() {
		
		if (curAction instanceof HeroAction.Unlock) {

			int doorCell = ((HeroAction.Unlock)curAction).dst;
			int door = Dungeon.level.map[doorCell];

			SkeletonKey.keyRecharge skele = buff(SkeletonKey.keyRecharge.class);
			SkeletonKey.KeyReplacementTracker keyUseTrack = buff(SkeletonKey.KeyReplacementTracker.class);

			if (skele != null && skele.isCursed() && Random.Int(6) != 0){
				GLog.n(Messages.get(this, "key_distracted"));
				spendAndNext(2*Key.TIME_TO_UNLOCK);
				Buff.affect(this, Hunger.class).affectHunger(-4);
			} else if (Dungeon.level.distance(pos, doorCell) <= 1) {
				boolean hasKey = true;
				if (Dungeon.branch != 0){
					hasKey = false; //keys currently do not work in sub-floors
				} else if (door == Terrain.LOCKED_DOOR) {
					hasKey = Notes.remove(new IronKey(Dungeon.depth));
					if (hasKey) {
						if (keyUseTrack != null){
							keyUseTrack.processIronLockOpened();
						}
						Level.set(doorCell, Terrain.DOOR);
					}
				} else if (door == Terrain.HERO_LKD_DR) {
					hasKey = true;
					Level.set(doorCell, Terrain.DOOR);
					GLog.i( Messages.get(SkeletonKey.class, "force_lock"));
				} else if (door == Terrain.CRYSTAL_DOOR) {
					hasKey = Notes.remove(new CrystalKey(Dungeon.depth));
					if (hasKey) {
						if (keyUseTrack != null){
							keyUseTrack.processCrystalLockOpened();
						}
						Level.set(doorCell, Terrain.EMPTY);
						Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
						CellEmitter.get( doorCell ).start( Speck.factory( Speck.DISCOVER ), 0.025f, 20 );
					}
				} else {
					hasKey = Notes.remove(new WornKey(Dungeon.depth));
					if (hasKey) {
						Level.set(doorCell, Terrain.UNLOCKED_EXIT);
					}
				}
				
				if (hasKey) {
					GameScene.updateKeyDisplay();
					GameScene.updateMap(doorCell);
					spend(Key.TIME_TO_UNLOCK);
				}
			}
			
		} else if (curAction instanceof HeroAction.OpenChest) {
			
			Heap heap = Dungeon.level.heaps.get( ((HeroAction.OpenChest)curAction).dst );
			SkeletonKey.keyRecharge skele = buff(SkeletonKey.keyRecharge.class);
			SkeletonKey.KeyReplacementTracker keyUseTrack = buff(SkeletonKey.KeyReplacementTracker.class);

			if (skele != null && skele.isCursed()
					&& (heap.type == Type.LOCKED_CHEST || heap.type == Type.CRYSTAL_CHEST)
					&& Random.Int(6) != 0){
				GLog.n(Messages.get(this, "key_distracted"));
				spend(2*Key.TIME_TO_UNLOCK);
				Buff.affect(this, Hunger.class).affectHunger(-4);
			} else if (Dungeon.level.distance(pos, heap.pos) <= 1){
				boolean hasKey = true;
				if (heap.type == Type.SKELETON || heap.type == Type.REMAINS) {
					Sample.INSTANCE.play( Assets.Sounds.BONES );
				} else if (heap.type == Type.LOCKED_CHEST){
					//keys currently do not work in sub-floors
					hasKey = Dungeon.branch == 0 && Notes.remove(new GoldenKey(Dungeon.depth));
					if (hasKey && keyUseTrack != null){
						keyUseTrack.processGoldLockOpened();
					}
				} else if (heap.type == Type.CRYSTAL_CHEST){
					//keys currently do not work in sub-floors
					hasKey = Dungeon.branch == 0 && Notes.remove(new CrystalKey(Dungeon.depth));
					if (hasKey && keyUseTrack != null){
						keyUseTrack.processCrystalLockOpened();
					}
				} else if (Heap.lovecraftKey( heap.type, Dungeon.depth ) != null){
					hasKey = Dungeon.branch == 0 && Notes.remove( Heap.lovecraftKey( heap.type, Dungeon.depth ) );
				}

				if (hasKey) {
					GameScene.updateKeyDisplay();
					heap.open(this);
					if (knowledgeGated()) gainKnowl(1);
					spend(Key.TIME_TO_UNLOCK);
				}
			}
			
		}
		curAction = null;

		if (!ready) {
			super.onOperateComplete();
		}
	}

	//Dragonic PD, the Viking hits undead and demons harder, and its and the Dragon Knight's subclasses add effects to a hit
	private int dragonicOnAttackProc( Char enemy, int damage ){
		if (heroClass == HeroClass.VIKING
				&& (enemy.properties().contains(Char.Property.DEMONIC) || enemy.properties().contains(Char.Property.UNDEAD))
				&& !enemy.properties().contains(Char.Property.BOSS) && !enemy.properties().contains(Char.Property.MINIBOSS)){
			if (enemy.sprite != null) enemy.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.LIGHT), 6);
			damage = Math.round(damage * 1.15f);
		}
		switch (subClass){
			case MESSOREM:
				if (Random.Int(5) == 0 && enemy.isAlive()){
					Buff.affect(enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding.class).set(Math.max(1, damage / 4));
				}
				break;
			case DRUID:
				if (Random.Int(100) < 8 && enemy instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob
						&& !enemy.properties().contains(Char.Property.BOSS) && !enemy.properties().contains(Char.Property.MINIBOSS)
						&& enemy.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption.class) == null
						&& !enemy.isImmune(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption.class)){
					com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption.corruptionHeal(enemy);
					com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff.affectAndLoot((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob)enemy, this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption.class);
				}
				break;
			case ICEBREAKER:
				if (Random.Int(5) == 0 && enemy.isAlive()){
					Buff.prolong(enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill.class, Random.Float(4f, 6f));
				}
				break;
			default:
		}
		return damage;
	}

	@Override
	public boolean isImmune(Class effect) {
		if (RemixedHeroes.isImmune(this, effect)) return true; //reremixed, the Elf
		if (ScorchedTroll.isImmune(this, effect)) return true; //scorched, Crucible
		if (ScorchedElementalist.isImmune(this, effect)) return true; //scorched, Ardent Blade
		if (ElementalTalents.isImmune(this, effect)) return true; //elemental, the Elementalist
		if (XunTalents.isImmune(this, effect)) return true; //xun, the Plague God
		//Dragonic PD, an Icebreaker does not feel the cold and a Dragon Knight does not burn
		if (subClass == HeroSubClass.ICEBREAKER && (effect == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost.class
				|| effect == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill.class)){
			return true;
		}
		if (heroClass == HeroClass.DRAGONKNIGHT && effect == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class){
			return true;
		}
		//Ryuse's PD, an Attractor cannot be charmed
		if (subClass == HeroSubClass.ATTRACTOR && effect == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm.class){
			return true;
		}
		//rearranged, brimstone on the Knight's shield
		if (effect == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class
				&& belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.KnightsShield.class) != null
				&& belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.KnightsShield.class).hasGlyph(com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone.class, this)){
			return true;
		}
		return super.isImmune(effect);
	}

	//rearranged, the Specialist's stealth talent, gun attachments, obfuscation on the Knight's shield
	@Override
	public float stealth() {
		return RBAHero.stealth(this, RearrangedHero.stealth(this, super.stealth()) + BAHero.stealthBonus(this) + XunTalents.stealthBonus(this) + com.shatteredpixel.shatteredpixeldungeon.MusicImplant.stealthBonus()); //xun, the Incubus //bluearchive, rebluearchive //musicimplant
	}

	public boolean search( boolean intentional ) {
		
		if (!isAlive()) return false;
		
		boolean smthFound = false;

		boolean circular = pointsInTalent(Talent.WIDE_SEARCH) == 1;
		int distance = heroClass.is(HeroClass.ROGUE) ? 2 : 1;
		if (hasTalent(Talent.WIDE_SEARCH)) distance++;
		distance += BAHero.searchBonus(this); //bluearchive
		distance += EchAdventurer.searchBonus(this); //ech, searches like the Rogue
		if (pointsInTalent(Talent.BA_WIDER_SEARCH) == 1) circular = true; //bluearchive
		distance += RBAHero.searchDistance(this); //rebluearchive, Noa
		distance += com.shatteredpixel.shatteredpixeldungeon.SoftPD.searchBonus(); //soft
		
		boolean foresight = buff(Foresight.class) != null;
		boolean foresightScan = foresight && !Dungeon.level.mapped[pos];

		if (foresightScan){
			Dungeon.level.mapped[pos] = true;
		}

		if (foresight) {
			distance = Foresight.DISTANCE;
			circular = true;
		}

		Point c = Dungeon.level.cellToPoint(pos);

		TalismanOfForesight.Foresight talisman = buff( TalismanOfForesight.Foresight.class );
		boolean cursed = talisman != null && talisman.isCursed();

		int[] rounding = ShadowCaster.rounding[distance];

		int left, right;
		int curr;
		//ringed, the Hacker's Breadth-First Search picks its own cells, otherwise the usual square
		ArrayList<Integer> searchCells = HackerHero.searchCells(this, foresight);
		if (searchCells == null){
		searchCells = new ArrayList<>();
		for (int y = Math.max(0, c.y - distance); y <= Math.min(Dungeon.level.height()-1, c.y + distance); y++) {
			if (!circular){
				left = c.x - distance;
			} else if (rounding[Math.abs(c.y - y)] < Math.abs(c.y - y)) {
				left = c.x - rounding[Math.abs(c.y - y)];
			} else {
				left = distance;
				while (rounding[left] < rounding[Math.abs(c.y - y)]){
					left--;
				}
				left = c.x - left;
			}
			right = Math.min(Dungeon.level.width()-1, c.x + c.x - left);
			left = Math.max(0, left);
			for (curr = left + y * Dungeon.level.width(); curr <= right + y * Dungeon.level.width(); curr++){
				searchCells.add(curr);
			}
		}
		}
		for (int searchCell : searchCells) {
				curr = searchCell;

				if ((foresight || fieldOfView[curr]) && curr != pos) {

					if ((foresight && (!Dungeon.level.mapped[curr] || foresightScan))){
						GameScene.checkedCell(curr, foresightScan ? pos : curr);
					} else if (intentional) {
						GameScene.checkedCell(curr, pos);
					}

					if (foresight){
						Dungeon.level.mapped[curr] = true;
					}
					
					if (Dungeon.level.secret[curr]){
						
						Trap trap = Dungeon.level.traps.get( curr );
						float chance;

						//searches aided by foresight always succeed, even if trap isn't searchable
						if (foresight){
							chance = 1f;

						//otherwise if the trap isn't searchable, searching always fails
						} else if (trap != null && !trap.canBeSearched){
							chance = 0f;

						//intentional searches always succeed against regular traps and doors
						} else if (intentional){
							chance = 1f;
						
						//unintentional searches always fail with a cursed talisman
						} else if (cursed) {
							chance = 0f;
							
						//unintentional trap detection scales from 40% at floor 0 to 30% at floor 25
						} else if (Dungeon.level.map[curr] == Terrain.SECRET_TRAP) {
							chance = com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BrokenMagnifyingGlass.trapNoticeChance(); //rearranged
							chance += 0.2f * pointsInTalent(Talent.ADAPTIVE_MINEFIELD);
							
						//unintentional door detection scales from 20% at floor 0 to 0% at floor 20
						} else {
							chance = com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BrokenMagnifyingGlass.doorNoticeChance(); //rearranged
						}

						if (!foresight && !intentional) chance *= BAHero.searchChance(this); //bluearchive
						//don't want to let the player search though hidden doors in tutorial
						if (SPDSettings.intro()){
							chance = 0;
						}
						
						if (Random.Float() < chance) {
						
							int oldValue = Dungeon.level.map[curr];
							
							GameScene.discoverTile( curr, oldValue );
							
							Dungeon.level.discover( curr );
							
							ScrollOfMagicMapping.discover( curr );
							
							if (fieldOfView[curr]) smthFound = true;
							if (knowledgeGated() && isAlive()) gainKnowl(2);

							if (talisman != null){
								if (oldValue == Terrain.SECRET_TRAP){
									talisman.charge(2);
								} else if (oldValue == Terrain.SECRET_DOOR){
									talisman.charge(10);
								}
							}
						}
					}
				}
		}
		
		if (intentional) {
			sprite.showStatus( CharSprite.DEFAULT, Messages.get(this, "search") );
			sprite.operate( pos );
			if (!Dungeon.level.locked) {
				if (cursed) {
					GLog.n(Messages.get(this, "search_distracted"));
					Buff.affect(this, Hunger.class).affectHunger(TIME_TO_SEARCH - (2 * HUNGER_FOR_SEARCH));
				} else if (hasTalent(Talent.QUICK_SEARCH)) {
					Buff.affect(this, Hunger.class).affectHunger(-1); //transformation, Quick Search
				} else {
					Buff.affect(this, Hunger.class).affectHunger(TIME_TO_SEARCH - HUNGER_FOR_SEARCH);
				}
			}
			spendAndNext(hasTalent(Talent.QUICK_SEARCH) ? 1f : TIME_TO_SEARCH); //transformation, Quick Search
			
		}
		
		if (smthFound) {
			GLog.w( Messages.get(this, "noticed_smth") );
			Sample.INSTANCE.play( Assets.Sounds.SECRET );
			interrupt();
		}

		if (foresight){
			GameScene.updateFog(pos, Foresight.DISTANCE+1);
		}

		//Experienced PD's Ratforcements. Searching on purpose calls a friendly rat
		if (perks.contains(Perks.Perk.RAT_SUMMONS) && intentional){
			ArrayList<Integer> spawnPoints = new ArrayList<>();

			for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
				int p = pos + PathFinder.NEIGHBOURS8[i];
				if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
					spawnPoints.add( p );
				}
			}

			if (!spawnPoints.isEmpty()) {
				int index = Random.index( spawnPoints );

				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat rat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat();
				rat.alignment = Char.Alignment.ALLY;
				rat.state = rat.HUNTING;
				Buff.affect(rat, AscensionChallenge.AscensionBuffBlocker.class);
				GameScene.add( rat );
				com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear( rat, spawnPoints.get( index ) );
				Buff.affect(rat, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline.class, 25f);
			}
		}

		if (talisman != null){
			talisman.checkAwareness();
		}
		
		return smthFound;
	}
	
	public void resurrect() {
		HP = HT;
		live();

		MagicalHolster holster = belongings.getItem(MagicalHolster.class);

		Buff.affect(this, LostInventory.class);
		Buff.affect(this, Invisibility.class, 3f);
		//lost inventory is dropped in interlevelscene

		//activate items that persist after lost inventory
		//FIXME this is very messy, maybe it would be better to just have one buff that
		// handled all items that recharge over time?
		for (Item i : belongings){
			if (i instanceof EquipableItem && i.isEquipped(this)){
				((EquipableItem) i).activate(this);
			} else if (i instanceof CloakOfShadows && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_CLOAK)) {
				((CloakOfShadows) i).activate(this);
			} else if (i instanceof HolyTome  && i.keptThroughLostInventory() && hasTalent(Talent.LIGHT_READING)) {
				((HolyTome) i).activate(this);
			} else if (i instanceof Wand && i.keptThroughLostInventory()){
				if (holster != null && holster.contains(i)){
					((Wand) i).charge(this, MagicalHolster.HOLSTER_SCALE_FACTOR);
				} else {
					((Wand) i).charge(this);
				}
			} else if (i instanceof MagesStaff && i.keptThroughLostInventory()){
				((MagesStaff) i).applyWandChargeBuff(this);
			}
		}

		updateHT(false);
	}

	@Override
	public void next() {
		if (isAlive())
			super.next();
	}

	public static interface Doom {
		public void onDeath();
	}
	//=== old API shims, see build/pipeline/shim-results.md
	@Deprecated //pre-2.x mod code: hero.givenName()
	public String givenName() { return name(); }

}
