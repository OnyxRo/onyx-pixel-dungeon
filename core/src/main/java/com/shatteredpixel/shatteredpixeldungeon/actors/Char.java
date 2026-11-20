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

package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cursed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Fury;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Speed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Perks;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.AuraOfProtection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BeamingRay;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.LifeLinkSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ShieldOfLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Bulk;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Flow;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Obfuscation;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Swiftness;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FerretTuft;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vorpal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GnollRockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;

public abstract class Char extends Actor {
	
	public int pos = 0;
	
	public CharSprite sprite;
	
	public int HT;
	public int HP;
	
	public float baseSpeed	= 1; //public for Summoning PD
	//summoning, set when a cleaver kills in one hit
	public boolean oneShottedByCleaver;
	protected PathFinder.Path path;

	public int paralysed	    = 0;
	public boolean rooted		= false;
	public boolean flying		= false;
	public int invisible		= 0;

	//these are relative to the hero
	public enum Alignment{
		ENEMY,
		NEUTRAL,
		ALLY
	}
	public Alignment alignment;
	
	public int viewDistance	= 8;
	
	public boolean[] fieldOfView = null;
	
	private LinkedHashSet<Buff> buffs = new LinkedHashSet<>();

	//from Devoted PD
	public void Heal(int amnt)
	{
		HP = Math.min(HT, HP + amnt);
	}

	public void SetHealth(int newhealth)
	{
		Heal(newhealth - HP);
	}

	//from Transformation PD, healing returns what was gained, the tags on damage are dropped
	public int heal( int h ){
		for (Buff b : buffs()) if (b instanceof HealingBlocker && ((HealingBlocker)b).blocksIncomingHealing()) return 0;
		float reduction = 0f;
		for (Buff b : buffs()) if (b instanceof HealingModifier) reduction += ((HealingModifier) b).incomingHealingReduction();
		int modified = Math.max(0, (int)(h * (1f - Math.min(0.95f, reduction))));
		modified = com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfHeal.boost(this, modified); //ringed, ring of healing
		int before = HP;
		Heal( modified );
		int gained = HP - before;
		for (Buff b : buffs()) if (b instanceof HealingModifier) ((HealingModifier) b).afterIncomingHealing(h, gained);
		return gained;
	}

	public int heal( int h, boolean visual ){
		return heal( h );
	}

	public void damage( int dmg, Object src, DamageTag... tags ){
		damage( dmg, src );
	}

	public static boolean hit( Char attacker, Char defender, DamageTag... tags ){
		boolean magic = false;
		for (DamageTag t : tags) if (t == DamageTag.MAGICAL) magic = true;
		return hit( attacker, defender, magic );
	}
	
	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//throw any items that are on top of an immovable char
		if (properties().contains(Property.IMMOVABLE)){
			throwItems();
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementBuff.updateWaterAttachment(this); //ringed
		return false;
	}

	protected void throwItems(){
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null && heap.type == Heap.Type.HEAP
				&& !(heap.peek() instanceof Tengu.BombAbility.BombItem)
				&& !(heap.peek() instanceof Tengu.ShockerAbility.ShockerItem)) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.passable[pos+n]){
					candidates.add(pos+n);
				}
			}
			if (!candidates.isEmpty()){
				Dungeon.level.drop( heap.pickUp(), Random.element(candidates) ).sprite.drop( pos );
			}
		}
	}

	//summoning, Summoning PD names, fixed armor values and armor rolls
	public String getName(){
		return name();
	}

	public int defenseValue(){
		return 0;
	}

	public int actualDrRoll(){
		return drRoll();
	}

	public String name(){
		//Ryuse's PD, the Summoner knows the ghost by another name
		if (Dungeon.hero != null && Dungeon.hero.heroClass == com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.SUMMONER
				&& (this instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost
				|| this instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero)){
			return Messages.get(this, "name_summoner");
		}
		return Messages.get(this, "name");
	}

	public boolean canInteract(Char c){
		if (Dungeon.level.adjacent( pos, c.pos )){
			return true;
		} else if (c instanceof Hero
				&& alignment == Alignment.ALLY
				&& !hasProp(this, Property.IMMOVABLE)
				&& Dungeon.level.distance(pos, c.pos) <= 2*Dungeon.hero.pointsInTalent(Talent.ALLY_WARP)){
			return true;
		} else if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.fiendWarp(this, c)){ //scorched, Fiend Warp
			return true;
		} else {
			return false;
		}
	}
	
	//swaps places by default
	public boolean interact(Char c){

		//don't allow char to swap onto hazard unless they're flying
		//you can swap onto a hazard though, as you're not the one instigating the swap
		if (!Dungeon.level.passable[pos] && !c.flying){
			return true;
		}

		//can't swap into a space without room
		if (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[c.pos]
			|| c.properties().contains(Property.LARGE) && !Dungeon.level.openSpace[pos]){
			return true;
		}

		//we do a little raw position shuffling here so that the characters are never
		// on the same cell when logic such as occupyCell() is triggered
		int oldPos = pos;
		int newPos = c.pos;

		//can't swap or ally warp if either char is immovable
		if (hasProp(this, Property.IMMOVABLE) || hasProp(c, Property.IMMOVABLE)){
			return true;
		}

		//warp instantly with allies in this case
		if (c == Dungeon.hero && (Dungeon.hero.hasTalent(Talent.ALLY_WARP) || com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.fiendWarp(this, c))){ //scorched, Fiend Warp
			PathFinder.buildDistanceMap(c.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
			if (PathFinder.distance[pos] == Integer.MAX_VALUE){
				return true;
			}
			pos = newPos;
			c.pos = oldPos;
			ScrollOfTeleportation.appear(this, newPos);
			ScrollOfTeleportation.appear(c, oldPos);
			Dungeon.observe();
			GameScene.updateFog();
			return true;
		}

		//can't swap places if one char has restricted movement
		if (paralysed > 0 || c.paralysed > 0 || rooted || c.rooted
				|| buff(Vertigo.class) != null || c.buff(Vertigo.class) != null){
			return true;
		}

		c.pos = oldPos;
		moveSprite( oldPos, newPos );
		move( newPos );

		c.pos = newPos;
		c.sprite.move( newPos, oldPos );
		c.move( oldPos );
		
		c.spend( 1 / c.speed() );

		if (c == Dungeon.hero){
			if (Dungeon.hero.subClass.is(HeroSubClass.FREERUNNER)){
				Buff.affect(Dungeon.hero, Momentum.class).gainStack();
			}

			Dungeon.hero.busy();
		}
		
		return true;
	}
	
	protected boolean moveSprite( int from, int to ) {
		
		if (sprite.isVisible() && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) {
			sprite.move( from, to );
			return true;
		} else {
			sprite.turnTo(from, to);
			sprite.place( to );
			return true;
		}
	}

	public void hitSound( float pitch ){
		Sample.INSTANCE.play(Assets.Sounds.HIT, 1, pitch);
	}

	public boolean blockSound( float pitch ) {
		return false;
	}
	
	protected static final String POS       = "pos";
	protected static final String PREV_POS  = "prev_pos";
	protected static final String TAG_HP    = "HP";
	protected static final String TAG_HT    = "HT";
	protected static final String TAG_SHLD  = "SHLD";
	protected static final String BUFFS	    = "buffs";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );
		
		bundle.put( POS, pos );
		bundle.put( PREV_POS, previousPos );
		bundle.put( TAG_HP, HP );
		bundle.put( TAG_HT, HT );
		bundle.put( BUFFS, buffs );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );
		
		pos = bundle.getInt( POS );
		previousPos = bundle.getInt( PREV_POS );
		HP = bundle.getInt( TAG_HP );
		HT = bundle.getInt( TAG_HT );
		
		for (Bundlable b : bundle.getCollection( BUFFS )) {
			if (b != null) {
				((Buff)b).attachTo( this );
			}
		}
	}

	final public boolean attack( Char enemy ){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedElementalist.binderAttack(this, enemy); //scorched, the Binder's fire blade
		//rearranged, the Samurai's Awake ability makes every hit in a fight with her harder
		Hero h = Dungeon.hero;
		if (h != null && h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.samurai.Awake.awakeTracker.class) != null
				&& (this instanceof Hero || enemy instanceof Hero)) {
			return attack(enemy, 1.2f+0.2f*h.pointsInTalent(Talent.AWAKE_LIMIT), 0f, 1f);
		}
		return attack(enemy, 1f, 0f, 1f);
	}
	
	//Transformation PD. Specialised attacks can skip the accuracy roll, and name how their physical hits are delivered.
	protected boolean attackAlwaysHits( Char enemy, DamageTag... damageTags ) {
		return false;
	}

	protected DamageTag physicalAttackDeliveryTag() {
		return DamageTag.MELEE;
	}

	protected int modifyPreShieldDamage( int damage, Object source, DamageTag... damageTags ) {
		return damage;
	}

	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti, DamageTag... damageTags ) {
		return attack( enemy, dmgMulti, dmgBonus, accMulti );
	}

	//Transformation PD, chars that do not block shots (a decoy, a spirit)
	public boolean blocksBallistica() {
		return true;
	}

	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {

		if (enemy == null) return false;

		//rearranged, the Explorer uses up rope to reach far, the Medic's stim pack
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedChar.useRope(this, enemy);
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.StimPack.class) != null) {
			accMulti *= 1.6f;
			dmgMulti *= 1.3f;
		}
		boolean raDirectedToHero = false;

		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];

		if (enemy.isInvulnerable(getClass())) {

			if (visibleFight) {
				enemy.sprite.showStatus( CharSprite.POSITIVE, Messages.get(this, "invulnerable") );

				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.96f, 1.05f));
			}

			return false;

		} else if (attackAlwaysHits( enemy ) || hit( this, enemy, accMulti, buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicInfuse.class) != null )) {

			//rearranged, the Knight's Chivalry takes the hit for an ally in sight
			Char raGuard = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedChar.chivalryGuard(this, enemy);
			if (raGuard != enemy) {
				enemy = raGuard;
				raDirectedToHero = true;
			}

			int dr = Math.round(enemy.drRoll() * AscensionChallenge.statModifier(enemy));
			dr = modifyEnemyArmor(enemy, dr);
			if (attackIgnoresArmor(enemy)) dr = 0;
			if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.reactionShot(this)) dr = 0; //scorched, the Trailblazer
			dr = com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ZeroDefense.apply(enemy, dr); //greedy
			
			if (this instanceof Hero){
				Hero h = (Hero)this;
				if (h.belongings.attackingWeapon() instanceof MissileWeapon
						&& h.subClass.is(HeroSubClass.SNIPER)
						&& !Dungeon.level.adjacent(h.pos, enemy.pos)){
					dr = 0;
				}
				//shutter, phantastical arrows ignore armor a third of the time at range
				if (h.belongings.attackingWeapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.PhantasticalBow.PhantasticalArrow
						&& !Dungeon.level.adjacent(h.pos, enemy.pos) && Random.Float() <= 0.33f){
					dr = 0;
				}

				if (h.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null){
					dr = 0;
				}

				//rearranged, piercing arrows, bullet armor factors, the Samurai's shadow blade
				dr = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedChar.heroArmorPierce(h, enemy, dr);
				dr = com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.enemyDR(this, enemy, dr); //bluearchive
				dr = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.enemyArmor(h, enemy, dr); //rebluearchive
				if (h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.samurai.ShadowBlade.shadowBladeTracker.class) != null && Random.Int(2) == 0) {
					if (h.hasTalent(Talent.CRITICAL_SHADOW)) {
						dmgBonus += Random.NormalIntRange(0, 5*h.pointsInTalent(Talent.CRITICAL_SHADOW));
					}
					if (h.hasTalent(Talent.HERBAL_SHADOW)) {
						h.heal(h.pointsInTalent(Talent.HERBAL_SHADOW));
					}
				}
				//Matt Edition, magic infusion ignores armor
				if (h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicInfuse.class) != null){
					dr = 0;
				}
			}

			//we use a float here briefly so that we don't have to constantly round while
			// potentially applying various multiplier effects
			float dmg;
			Preparation prep = buff(Preparation.class);
			if (prep != null){
				dmg = prep.damageRoll(this);
				if (this == Dungeon.hero && Dungeon.hero.hasTalent(Talent.BOUNTY_HUNTER)) {
					Buff.affect(Dungeon.hero, Talent.BountyHunterTracker.class, 0.0f);
				}
			} else {
				dmg = damageRoll();
				//Pixel Dungeon Reforged, on easy a surprise attack always rolls the most damage the weapon can
				if (this == Dungeon.hero && Dungeon.difficulty == 1 && enemy instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob
						&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) enemy).surprisedBy(this)) {
					com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon surpriseWep = Dungeon.hero.belongings.attackingWeapon();
					dmg = Math.max(dmg, surpriseWep != null ? surpriseWep.max() : Math.max(1, Dungeon.hero.STR() - 8));
				}
			}

			dmg = com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ZeroAttack.apply(this, dmg); //greedy
			dmg = dmg*dmgMulti;
			dmg *= com.shatteredpixel.shatteredpixeldungeon.mechanics.Cycles.damage( this );

			//flat damage bonus is affected by multipliers
			dmg += dmgBonus;

			if (enemy.buff(GuidingLight.Illuminated.class) != null){
				enemy.buff(GuidingLight.Illuminated.class).detach();
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onIlluminatedHit(this); //transformation, Healattack
				if (this == Dungeon.hero && Dungeon.hero.hasTalent(Talent.SEARING_LIGHT)){
					dmg += com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.searingLight(1 + 2*Dungeon.hero.pointsInTalent(Talent.SEARING_LIGHT)); //rearranged
				}
				if (this == Dungeon.hero) com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.wardingLight(Dungeon.hero); //rearranged
				if (this != Dungeon.hero && Dungeon.hero.subClass.is(HeroSubClass.PRIEST)){
					enemy.damage(5+Dungeon.hero.lvl, GuidingLight.INSTANCE);
				}
			}

			dmg = com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.attackDamage(this, enemy, dmg); //expanded, talented enemies' buffs
			dmg = com.shatteredpixel.shatteredpixeldungeon.EchPD.attackDamage(this, enemy, dmg); //ech, Ech Rules

			Berserk berserk = buff(Berserk.class);
			if (berserk != null) dmg = berserk.damageFactor(dmg);

			if (buff( Fury.class ) != null) {
				dmg *= 1.5f;
			}

			if (buff( PowerOfMany.PowerBuff.class) != null){
				if (buff( BeamingRay.BeamingRayBoost.class) != null
					&& buff( BeamingRay.BeamingRayBoost.class).object == enemy.id()){
					dmg *= 1.3f + 0.05f*Dungeon.hero.pointsInTalent(Talent.BEAMING_RAY);
				} else {
					dmg *= 1.25f;
				}
			}

			dmg *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.damageMulti(this, enemy); //bluearchive
			for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
				dmg *= buff.meleeDamageFactor();
			}

			dmg *= AscensionChallenge.statModifier(this);

			//friendly endure
			Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
			if (endure != null) dmg = endure.damageFactor(dmg);

			//enemy endure
			endure = enemy.buff(Endure.EndureTracker.class);
			if (endure != null){
				dmg = endure.adjustDamageTaken(dmg);
			}

			if (enemy.buff(ScrollOfChallenge.ChallengeArena.class) != null){
				dmg *= 0.67f;
			}

			if (Dungeon.hero.alignment == enemy.alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(enemy.pos, Dungeon.hero.pos) <= 2 || enemy.buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)){
				dmg *= 0.9f - 0.1f*Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION);
			}

			if (enemy.buff(MonkEnergy.MonkAbility.Meditate.MeditateResistance.class) != null){
				dmg *= 0.2f;
			}

			if ( buff(Weakness.class) != null ){
				dmg *= 0.67f;
			}
			dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.markOfWeakness(this, dmg); //rearranged
			dmg = com.shatteredpixel.shatteredpixeldungeon.PolishedPD.brittleAttack(this, dmg); //polished, Brittle

			//rearranged
			if (enemy.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PainKiller.class) != null) {
				dmg *= 0.5f;
			}
			if (raDirectedToHero && Dungeon.hero.pointsInTalent(Talent.CHIVALRY) > 1) {
				dmg *= 0.5f;
			}

			//Transformation PD, the Friar's sanity effects and blessings
			if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Fear.class ) != null ) dmg *= 0.75f;
			if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Suffering.Ecstasy.class ) != null ) dmg *= 1.3f;
			if ( buff( Talent.HeavyWound.class ) != null ) dmg *= 0.5f;
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.friar.HolyPrayer.HolyPrayerBlessing.class) != null
					&& (enemy.properties().contains(Property.UNDEAD) || enemy.properties().contains(Property.DEMONIC))
					&& Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.HATRED_OF_EVIL)) {
				dmg *= 1f+0.2f+0.1f*Dungeon.hero.pointsInTalent(Talent.HATRED_OF_EVIL);
			}
			dmg = TowerChar.attackDamage(this, dmg); //tower
			dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.attackDamage(this, enemy, dmg); //rebluearchive

			dmg = com.shatteredpixel.shatteredpixeldungeon.TooCruel.attackDamage(this, enemy, dmg); //toocruel
			dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.trailblazerHit(this, enemy, dmg); //scorched, the Trailblazer
			int effectiveDamage = enemy.defenseProc( this, Math.round(dmg) );
			//do not trigger on-hit logic if defenseProc returned a negative value
			if (effectiveDamage >= 0) {
				effectiveDamage = Math.max(effectiveDamage - dr, 0) + com.shatteredpixel.shatteredpixeldungeon.actors.hero.ClairvoyantHero.armorPiercing(this, effectiveDamage); //clairvoyant, Force Conversion
				effectiveDamage = TowerChar.afterArmor(this, enemy, effectiveDamage); //tower

				if (enemy.buff(Viscosity.ViscosityTracker.class) != null) {
					effectiveDamage = enemy.buff(Viscosity.ViscosityTracker.class).deferDamage(effectiveDamage);
					enemy.buff(Viscosity.ViscosityTracker.class).detach();
				}

				//vulnerable specifically applies after armor reductions
				if (enemy.buff(Vulnerable.class) != null) {
					effectiveDamage *= 1.33f;
				}
				effectiveDamage = Math.round(effectiveDamage * com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.takenFactor(enemy)); //expanded, blue shaman blessing
				effectiveDamage = com.shatteredpixel.shatteredpixeldungeon.PolishedPD.brittleTaken(enemy, effectiveDamage); //polished, Brittle

				effectiveDamage = attackProc(enemy, effectiveDamage);
				effectiveDamage = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HackerHero.allyHit(this, enemy, effectiveDamage); //ringed, Botnet
				com.shatteredpixel.shatteredpixeldungeon.TooCruel.afterHit(this, enemy, effectiveDamage); //toocruel
			}
			if (visibleFight) {
				if (effectiveDamage > 0 || !enemy.blockSound(Random.Float(0.96f, 1.05f))) {
					hitSound(Random.Float(0.87f, 1.15f));
				}
			}

			// If the enemy is already dead, interrupt the attack.
			// This matters as defence procs can sometimes inflict self-damage, such as armor glyphs.
			if (!enemy.isAlive()){
				return true;
			}
			if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.potionShotNoDamage(this, enemy, effectiveDamage)) return true; //scorched, infused rounds

			enemy.damage( effectiveDamage, buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicInfuse.class) != null ? buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicInfuse.class) : this );
			com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.afterHit(this, effectiveDamage); //expanded, vitality glyph
			onAttackResolved( enemy, true, effectiveDamage );

			//Matt Edition, Sin of Pride counts hits in a row
			if (Dungeon.hero != null && Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class) != null) {
				Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class).onSuccessfulHit();
			}

			if (buff(FireImbue.class) != null)  buff(FireImbue.class).proc(enemy);
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EarthImbue.class) != null) buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EarthImbue.class).proc(enemy);
			if (buff(FrostImbue.class) != null) buff(FrostImbue.class).proc(enemy);
			//rearranged
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ThunderImbue.class) != null) buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ThunderImbue.class).proc(enemy, effectiveDamage);
			if (buff(com.shatteredpixel.shatteredpixeldungeon.items.spells.ElectricityImbue.ElectricityImbueBuff.class) != null) buff(com.shatteredpixel.shatteredpixeldungeon.items.spells.ElectricityImbue.ElectricityImbueBuff.class).proc(enemy, effectiveDamage);
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedChar.judgement(this, enemy);
			if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KetchupImbue.class) != null) buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KetchupImbue.class).proc(enemy);
			//Shittened PD, a venomous weapon sometimes poisons
			if (this instanceof Hero && Dungeon.hero.belongings.weapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) {
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon weapon = (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) Dungeon.hero.belongings.weapon();
				if (weapon.prefix == com.shatteredpixel.shatteredpixeldungeon.mechanics.Prefix.VENOMOUS && Random.Float() < 0.05f) {
					Buff.affect(enemy, Poison.class).set(Math.round(1f + Math.min(weapon.level() / 2f, 3f) + Dungeon.scalingDepth() / 7f));
				}
			}

			if (enemy.isAlive() && enemy.alignment != alignment && prep != null && prep.canKO(enemy)){
				enemy.HP = 0;
				for (Buff b : enemy.buffs(Brute.BruteRage.class)){
					b.detach();
				}
				if (!enemy.isAlive()) {
					enemy.die(this);
				} else {
					//helps with triggering any on-damage effects that need to activate
					enemy.damage(-1, this);
					DeathMark.processFearTheReaper(enemy);
				}
				if (enemy.sprite != null) {
					enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Preparation.class, "assassinated"));
				}
				if (this instanceof Hero) com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.energyDraw((Hero) this); //rearranged
			}

			Talent.CombinedLethalityAbilityTracker combinedLethality = buff(Talent.CombinedLethalityAbilityTracker.class);
			if (combinedLethality != null && this instanceof Hero && ((Hero) this).belongings.attackingWeapon() instanceof MeleeWeapon && combinedLethality.weapon != ((Hero) this).belongings.attackingWeapon()){
				if ( enemy.isAlive() && enemy.alignment != alignment && !Char.hasProp(enemy, Property.BOSS)
						&& !Char.hasProp(enemy, Property.MINIBOSS) &&
						(enemy.HP/(float)enemy.HT) <= 0.4f*((Hero)this).pointsInTalent(Talent.COMBINED_LETHALITY)/3f) {
					enemy.HP = 0;
					for (Buff b : enemy.buffs(Brute.BruteRage.class)){
						b.detach();
					}
					if (!enemy.isAlive()) {
						enemy.die(this);
					} else {
						//helps with triggering any on-damage effects that need to activate
						enemy.damage(-1, this);
						DeathMark.processFearTheReaper(enemy);
					}
					if (enemy.sprite != null) {
						enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Talent.CombinedLethalityAbilityTracker.class, "executed"));
					}
				}
				combinedLethality.detach();
			}
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.afterHit(this, enemy); //rebluearchive, Hoshino's executes

			if (enemy.sprite != null) {
				enemy.sprite.bloodBurstA(sprite.center(), effectiveDamage);
				enemy.sprite.flash();
			}

			if (!enemy.isAlive() && visibleFight) {
				if (enemy == Dungeon.hero) {
					
					if (this == Dungeon.hero) {
						return true;
					}

					if (this instanceof WandOfLivingEarth.EarthGuardian
							|| this instanceof MirrorImage || this instanceof PrismaticImage){
						Badges.validateDeathFromFriendlyMagic();
					}
					Dungeon.fail( this );
					GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
					
				} else if (this == Dungeon.hero) {
					GLog.i( Messages.capitalize(Messages.get(Char.class, "defeat", enemy.name())) );
				}
			}
			
			return true;
			
		} else if (!Char.hasProp(enemy, Property.OBJECT)) {

			if (enemy instanceof Hero) com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.onHeroDodged((Hero) enemy); //rearranged
			Buff.detach(this, com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BurntPan.BurntPanTracker.class); //shutter, a miss ends the burnt pan streak
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.onDodge(enemy); //bluearchive

			if (enemy.sprite != null){
				if (hitMissIcon != -1){
					//dooking is a playful sound Ferrets can make, like low pitched chirping
					// I doubt this will translate, so it's only in English
					if (hitMissIcon == FloatingText.MISS_TUFT && Messages.lang() == Languages.ENGLISH && Random.Int(10) == 0) {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, "dooked", hitMissIcon);
					} else {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, enemy.defenseVerb(), hitMissIcon);
					}
					hitMissIcon = -1;
				} else {
					enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				}
			}
			if (enemy instanceof Hero) Talent.onHeroDodged((Hero) enemy, this); //Transformation PD
			if (enemy instanceof Hero) com.shatteredpixel.shatteredpixeldungeon.DeisticPD.onHeroDodged((Hero) enemy); //deistic, mercenary
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.onMiss(this); //rebluearchive, Noa's Taking Aim
			if (visibleFight) {
				//TODO enemy.defenseSound? currently miss plays for monks/crab even when they parry
				Sample.INSTANCE.play(Assets.Sounds.MISS);
			}

			//greedy, the shiva bangle charges off every blow it turns aside
			if (enemy.buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class) != null) {
				enemy.buff(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle.MultiArmBlows.class).onEvade();
			}

			//Matt Edition, a miss ends the Sin of Pride streak
			if (Dungeon.hero != null && Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class) != null) {
				Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pride.class).onMissedAttack();
			}

			return false;
			
		} else {
			return false;
		}

	}

	public static int INFINITE_ACCURACY = 1_000_000;
	public static int INFINITE_EVASION = 1_000_000;

	final public static boolean hit( Char attacker, Char defender, boolean magic ) {
		return hit(attacker, defender, magic ? 2f : 1f, magic);
	}

	public static boolean hit( Char attacker, Char defender, float accMulti, boolean magic ) {
		float acuStat = attacker.attackSkill( defender ) * com.shatteredpixel.shatteredpixeldungeon.mechanics.Cycles.skill( attacker );
		float defStat = defender.defenseSkill( attacker ) * com.shatteredpixel.shatteredpixeldungeon.mechanics.Cycles.skill( defender );
		acuStat = com.shatteredpixel.shatteredpixeldungeon.Playstyles.accuracy(attacker, acuStat); //radar
		defStat = com.shatteredpixel.shatteredpixeldungeon.Playstyles.evasion(defender, defStat); //radar

		if (defender instanceof Hero && ((Hero) defender).damageInterrupt){
			((Hero) defender).interrupt();
		}

		//invisible chars always hit (for the hero this is surprise attacking)
		if (attacker.invisible > 0 && attacker.canSurpriseAttack()){
			acuStat = INFINITE_ACCURACY;
		}
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.hitsAnyway(attacker, defender)) acuStat = INFINITE_ACCURACY; //scorched, Overwhelm
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedElementalist.clairvoyantDodge(defender)) return false; //scorched, Clairvoyance

		if (defender.buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			defStat = INFINITE_EVASION;
		}

		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.alwaysDodges(defender)) defStat = INFINITE_EVASION; //rebluearchive

		//if accuracy or evasion are large enough, treat them as infinite.
		//note that infinite evasion beats infinite accuracy
		if (defStat >= INFINITE_EVASION){
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuStat, defender, INFINITE_EVASION);
			return false;
		} else if (acuStat >= INFINITE_ACCURACY){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, INFINITE_ACCURACY, defender, defStat);
			return true;
		}

		float acuRoll = Random.Float( acuStat );
		if (attacker.buff(Bless.class) != null) acuRoll *= 1.25f;
		acuRoll *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.ClairvoyantHero.accuracy(attacker); //clairvoyant, Motivation
		if (attacker.buff(  Hex.class) != null) acuRoll *= 0.8f;
		if (attacker.buff( Daze.class) != null) acuRoll *= 0.5f;
		//from Shittened PD
		if (attacker.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Gotted.class) != null) acuRoll *= 0.9f;
		if (attacker.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ketchup.class) != null) acuRoll *= 1.5f;
		if (attacker.buff(Cursed.class) != null) acuRoll *= 0.9f;
		acuRoll *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.HackerHero.accuracy(attacker); //ringed, Overclock
		acuRoll *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drunk.factor(attacker); //powered
		acuRoll *= com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.rollFactor(attacker); //expanded, purple shaman blessing
		for (ChampionEnemy buff : attacker.buffs(ChampionEnemy.class)){
			acuRoll *= buff.evasionAndAccuracyFactor();
		}
		acuRoll *= AscensionChallenge.statModifier(attacker);
		if (!Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.BLESS)
				&& attacker.alignment == Alignment.ALLY){
			// + 3%/5%
			acuRoll *= 1.01f + 0.02f*Dungeon.hero.pointsInTalent(Talent.BLESS);
		}
		acuRoll *= accMulti;

		float defRoll = Random.Float( defStat );
		if (defender.buff(Bless.class) != null) defRoll *= 1.25f;
		if (defender.buff(  Hex.class) != null) defRoll *= 0.8f;
		if (defender.buff( Daze.class) != null) defRoll *= 0.5f;
		if (defender.buff( com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.LeanyElixir.Lean.class) != null) defRoll *= 1.5f; //Community PD
		if (defender.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Gotted.class) != null) defRoll *= 1.1f;
		if (defender.buff(Cursed.class) != null) defRoll *= 0.7f;
		defRoll *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drunk.factor(defender); //powered
		defRoll *= com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.rollFactor(defender); //expanded, purple shaman blessing
		for (ChampionEnemy buff : defender.buffs(ChampionEnemy.class)){
			defRoll *= buff.evasionAndAccuracyFactor();
		}
		defRoll *= AscensionChallenge.statModifier(defender);
		if (defender.buff(Talent.XiaDef.class) != null) defRoll *= 1.5f; //Transformation PD, the Ninja
		if (!Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.BLESS)
				&& defender.alignment == Alignment.ALLY){
			// + 3%/5%
			defRoll *= 1.01f + 0.02f*Dungeon.hero.pointsInTalent(Talent.BLESS);
		}
		defRoll *= FerretTuft.evasionMultiplier();
		defRoll *= com.shatteredpixel.shatteredpixeldungeon.TooCruel.defRollMult(attacker, defender); //toocruel

		if (acuRoll >= defRoll){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, acuRoll, defender, defRoll);
			return true;
		} else {
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuRoll, defender, defRoll);
			return false;
		}
	}

	private static int hitMissIcon = -1;

	public int attackSkill( Char target ) {
		return 0;
	}
	
	public int defenseSkill( Char enemy ) {
		return 0;
	}
	
	public String defenseVerb() {
		return Messages.get(this, "def_verb");
	}
	
	public int drRoll() {
		int dr = 0;

		dr += Random.NormalIntRange( 0 , Barkskin.currentLevel(this) );
		dr += com.shatteredpixel.shatteredpixeldungeon.LoreGoo.slimeArmor(this); //lore
		dr -= com.shatteredpixel.shatteredpixeldungeon.items.trinkets.GrindStone.drRoll(); //rearranged
		dr -= com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.armorBreak(this); //rebluearchive
		//summoning, monsters from Summoning PD give a fixed armor value, rolled from 20 to 80 percent
		int fixedArmor = defenseValue();
		if (fixedArmor > 0) dr += Random.NormalIntRange( Math.round(fixedArmor * 0.2f), Math.round(fixedArmor * 0.8f) );
		dr += com.shatteredpixel.shatteredpixeldungeon.TooCruel.drBonus(this); //toocruel

		//Matt Edition
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bulky.class) != null) dr = Math.round(dr * com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bulky.drMultiplier());

		return dr;
	}
	
	public int damageRoll() {
		return 1;
	}
	
	//TODO it would be nice to have a pre-armor and post-armor proc.
	// atm attack is always post-armor and defence is already pre-armor
	
	public int attackProc( Char enemy, int damage ) {
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			buff.onAttackProc( enemy );
		}
		DerangedChar.attackProc(this, enemy); //deranged
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob){
			damage = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.mobAttackProc((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) this, enemy, damage);
		}
		return damage;
	}
	
	public int defenseProc( Char enemy, int damage ) {

		Earthroot.Armor armor = buff( Earthroot.Armor.class );
		if (armor != null) {
			damage = armor.absorb( damage );
		}
		damage = CommunityHooks.necklaceBlock(this, damage); //Community PD, Necklace of Ice
		damage = com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.defense(this, damage); //expanded, brie tart and breads

		ShieldOfLight.ShieldOfLightTracker shield = buff( ShieldOfLight.ShieldOfLightTracker.class);
		if (shield != null && shield.object == enemy.id()){
			int min = 1 + Dungeon.hero.pointsInTalent(Talent.SHIELD_OF_LIGHT);
			damage -= Random.NormalIntRange(min, 2*min);
			damage = Math.max(damage, 0);
		} else if (this == Dungeon.hero
				&& !Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.SHIELD_OF_LIGHT)
				&& TargetHealthIndicator.instance.target() == enemy){
			//33/50%
			if (Random.Int(6) < 1+Dungeon.hero.pointsInTalent(Talent.SHIELD_OF_LIGHT)){
				damage -= 1;
			}
		}

		// hero and pris images skip this as they already benefit from hero's armor glyph proc
		if (!(this instanceof Hero || this instanceof PrismaticImage)) {
			if (Dungeon.hero.alignment == alignment && Dungeon.hero.belongings.armor() != null
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				damage = Dungeon.hero.belongings.armor().proc( enemy, this, damage );
			}
		}

		return damage;
	}

	//Returns the level a glyph is at for a char, or -1 if they are not benefitting from that glyph
	//This function is needed as (unlike enchantments) many glyphs trigger in a variety of cases
	public int glyphLevel(Class<? extends Armor.Glyph> cls){
		if (Dungeon.hero != null && Dungeon.level != null
				&& this != Dungeon.hero && Dungeon.hero.alignment == alignment
				&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
				&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
			return Dungeon.hero.glyphLevel(cls);
		} else {
			return -1;
		}
	}
	
	public float speed() {
		float speed = baseSpeed;
		//Clover PD, riding the flying carpet sets its own speed
		com.shatteredpixel.shatteredpixeldungeon.items.artifacts.FlyingCarpet.carpetFlying carpet = buff( com.shatteredpixel.shatteredpixeldungeon.items.artifacts.FlyingCarpet.carpetFlying.class );
		if (carpet != null) return baseSpeed * carpet.speedFactor();
		if ( buff( Cripple.class ) != null ) speed /= 2f;
		speed *= com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.speedFactor(this); //expanded, sticky slime
		speed *= com.shatteredpixel.shatteredpixeldungeon.EchPD.speedFactor(this); //ech, flowing champions
		if ( buff( Stamina.class ) != null) speed *= 1.5f;
		speed *= com.shatteredpixel.shatteredpixeldungeon.LoreGoo.speed(this); //lore, Slippery Slime
		if ( buff( Adrenaline.class ) != null) speed *= 2f;
		if ( buff( Haste.class ) != null) speed *= 3f;
		speed = TowerChar.speed(this, speed); //tower
		speed = XunHooks.speed(this, speed); //xun
		if ( buff( Dread.class ) != null) speed *= 2f;
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.A_New_Prayer.class ) != null) speed *= 0.5f; //pushpull
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stun.class ) != null) speed *= 0.5f; //pushpull, the water gun's stun
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.LeanyElixir.Lean.class ) != null) speed *= 2f; //Community PD
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy.WaterSmooth.class ) != null && Dungeon.level.water[pos]) speed *= 2f; //Transformation PD
		//from Shittened PD
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CaffeineRush.class ) != null) speed *= 1.25f;
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.class ) != null) speed *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Acceleration.multiplier(this);
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ketchup.class ) != null) speed *= properties.contains(Property.BOSS) ? 0.25f : 0.75f;
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Furor.class ) != null) speed *= 0.25f;

		speed *= Swiftness.speedBoost(this, glyphLevel(Swiftness.class));
		speed *= Flow.speedBoost(this, glyphLevel(Flow.class));
		speed *= Bulk.speedBoost(this, glyphLevel(Bulk.class));
		speed = com.shatteredpixel.shatteredpixeldungeon.TooCruel.speed(this, speed); //toocruel
		//rearranged, the Researcher's sticky ooze
		if (this.alignment != Alignment.ALLY && buff(Ooze.class) != null && Dungeon.hero != null
				&& Dungeon.hero.hasTalent(Talent.STICKY_OOZE)) speed *= 1-0.1f*Dungeon.hero.pointsInTalent(Talent.STICKY_OOZE);
		//Matt Edition
		if ( buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bulky.class ) != null) speed *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bulky.speedBoost(this);

		return speed;
	}

	//currently only used by invisible chars, or by the hero
	public boolean canSurpriseAttack(){
		return true;
	}
	
	//used so that buffs(Shieldbuff.class) isn't called every time unnecessarily
	private int cachedShield = 0;
	public boolean needsShieldUpdate = true;
	
	public int shielding(){
		if (!needsShieldUpdate){
			return cachedShield;
		}
		
		cachedShield = 0;
		for (ShieldBuff s : buffs(ShieldBuff.class)){
			cachedShield += s.shielding();
		}
		needsShieldUpdate = false;
		return cachedShield;
	}

	//just as above, used to avoid excess calls to buffs()
	protected int cachedIncomingDOT = 0;
	public boolean needsIncomingDOTUpdate = true;

	public int incomingDOT(){
		if (!needsIncomingDOTUpdate){
			return cachedIncomingDOT;
		}

		cachedIncomingDOT = 0;
		for (Buff b : buffs()){
			if (b instanceof Buff.DOTbuff){
				cachedIncomingDOT += Math.round(resist(b.getClass()) * ((Buff.DOTbuff) b).totalIncomingDMG());
			}
		}
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			cachedIncomingDOT = (int) Math.ceil(cachedIncomingDOT * buff.damageTakenFactor());
		}

		needsIncomingDOTUpdate = false;
		return cachedIncomingDOT;
	}
	
	//Magic Ling PD, damage types. Its overrides take a type, ours are rewritten to the plain form by renames.py
	public enum DamageType { PHYSICAL, MAGIC, REAL, Element, HG }

	public void damage( int dmg, Object src, DamageType type ) {
		damage( dmg, src );
	}

	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti, DamageType type ) {
		return attack( enemy, dmgMulti, dmgBonus, accMulti );
	}

	public void damage( int dmg, Object src ) {

		if (!isAlive() || dmg < 0) {
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.A_New_DesperateThreeBlades.counter(this, dmg, src); //pushpull
		if (src == Dungeon.hero && Dungeon.hero != null && dmg > 0) com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTimetraveler.reduceEfficiency(Dungeon.hero); //ringed

		if (buff(Cursed.class) != null) dmg = Math.round(dmg * 1.1f);
		//Transformation PD talent catalog
		if (src instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onWandDamage((com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand) src, this, dmg);
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.mobDamageTaken((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) this, dmg);

		if(isInvulnerable(src.getClass())){
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			return;
		}
		dmg = TowerChar.damageTaken(this, dmg, src); //tower
		if (dmg >= 0) dmg = com.shatteredpixel.shatteredpixeldungeon.TooCruel.incomingDamage(this, dmg, src); //toocruel
		if (dmg < 0) return;
		com.shatteredpixel.shatteredpixeldungeon.TormentPD.onDamage(this, dmg, src); //torment, electroshock
		dmg = com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss.HDKItem.cheatDamage(this, dmg); //greedy, the king's amulet
		if (dmg < 0) return;

		if (!(src instanceof LifeLink || src instanceof Hunger) && buff(LifeLink.class) != null){
			HashSet<LifeLink> links = buffs(LifeLink.class);
			for (LifeLink link : links.toArray(new LifeLink[0])){
				if (Actor.findById(link.object) == null){
					links.remove(link);
					link.detach();
				}
			}
			dmg = (int)Math.ceil(dmg / (float)(links.size()+1));
			for (LifeLink link : links){
				Char ch = (Char)Actor.findById(link.object);
				if (ch != null) {
					ch.damage(dmg, link);
					if (!ch.isAlive()) {
						link.detach();
						if (ch == Dungeon.hero){
							Badges.validateDeathFromFriendlyMagic();
							Dungeon.fail(src);
							GLog.n( Messages.get(LifeLink.class, "ondeath") );
						}
					}
				}
			}
		}

		//temporarily assign to a float to avoid rounding a bunch
		float damage = dmg;

		//if dmg is from a character we already reduced it in Char.attack
		if (!(src instanceof Char)) {
			if (Dungeon.hero.alignment == alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				damage *= 0.9f - 0.1f*Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION);
			}
		}

		if (buff(PowerOfMany.PowerBuff.class) != null){
			if (buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null){
				damage *= 0.70f - 0.05f*Dungeon.hero.pointsInTalent(Talent.LIFE_LINK);
			} else {
				damage *= 0.75f;
			}
		}
		damage = com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.outsiderDamageTaken(this, damage, src); //xun, Aggressive Roadblock and Strong Pulse for other heroes

		Terror t = buff(Terror.class);
		if (t != null){
			t.recover();
		}
		Dread d = buff(Dread.class);
		if (d != null){
			d.recover();
		}
		Charm c = buff(Charm.class);
		if (c != null){
			c.recover(src);
		}
		if (this.buff(Frost.class) != null){
			Buff.detach( this, Frost.class );
		}
		if (this.buff(MagicalSleep.class) != null && !XunHooks.pacified(this)){ //xun, peaceful
			Buff.detach(this, MagicalSleep.class);
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.heroWoken(this, (int) damage); //xun
		}
		XunHooks.endPeace(this); //xun
		if (this.buff(Doom.class) != null && !isImmune(Doom.class)){
			damage *= 1.67f;
		}
		damage *= DerangedChar.damageMult(this, src); //deranged
		if (alignment != Alignment.ALLY && this.buff(DeathMark.DeathMarkTracker.class) != null){
			damage *= 1.25f;
		}
		damage = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.damageFactor(this, damage, src); //rebluearchive
		damage = com.shatteredpixel.shatteredpixeldungeon.TooCruel.damageMultiplier(this, damage, src); //toocruel

		//two separate things can convert dmg to bleed, we handle that here
		//we do this before modifiers are applied back to dmg as we don't want to stack them twice (from this and bleed)
		float bleedAmt = 0;
		Class bleedSrc = null;
		if (src instanceof Char && ((Char) src).buff(Sickle.HarvestBleedTracker.class) != null){
			if (!isImmune(Bleeding.class)){
				bleedAmt = dmg;
				bleedSrc = Sickle.HarvestBleedTracker.class;
			}
			((Char) src).buff(Sickle.HarvestBleedTracker.class).detach();
		} else if (src instanceof Char && ((Char) src).buff(Vorpal.VorpalTracker.class) != null){
			if (!isImmune(Bleeding.class)){
				bleedAmt = ((Char) src).buff(Vorpal.VorpalTracker.class).powerMulti*(2+dmg/2f);
				bleedSrc = Vorpal.class;
			}
			((Char) src).buff(Vorpal.VorpalTracker.class).detach();
		}

		dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.holyMantle(this, dmg); //rearranged
		Class<?> srcClass = src.getClass();
		if (isImmune( srcClass )) {
			damage = 0;
		} else {
			damage *= resist( srcClass );
		}

		dmg = Math.round(damage);

		//we ceil these specifically to favor the player vs. champ dmg reduction
		// most important vs. giant champions in the earlygame
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
		}
		
		//TODO improve this when I have proper damage source logic
		if (AntiMagic.RESISTS.contains(src.getClass())){
			//Matt Edition, armor with a magic level blocks magic damage
			if (this instanceof Hero && ((Hero)this).belongings.armor() != null){
				com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor mArmor = ((Hero)this).belongings.armor();
				dmg -= Random.NormalIntRange(mArmor.magicDRMin(), mArmor.magicDRMax());
			}
			dmg -= AntiMagic.drRoll(this, glyphLevel(AntiMagic.class));
			if (buff(ArcaneArmor.class) != null) {
				dmg -= Random.NormalIntRange(0, buff(ArcaneArmor.class).level());
			}
			dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.magicReduction(this, dmg); //rebluearchive
			if (dmg < 0) dmg = 0;
		}
		
		if (buff( Paralysis.class ) != null) {
			buff( Paralysis.class ).processDamage(dmg);
		}
		com.shatteredpixel.shatteredpixeldungeon.PolishedPD.onDamage(this, dmg, src); //polished, Electrified

		BrokenSeal.WarriorShield shield = buff(BrokenSeal.WarriorShield.class);
		if (!(src instanceof Hunger)
				&& dmg > 0
				//either HP is already half or below (ignoring shield)
				// or the hit will reduce it to half or below
				&& (HP <= HT/2 || HP + shielding() - dmg <= HT/2)
				&& shield != null && !shield.coolingDown()){
			sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(buff(BrokenSeal.WarriorShield.class).maxShield()), FloatingText.SHIELDING);
			shield.activate();
		}

		//cancel bleed if the vorpal hit is going to kill
		if (bleedSrc == Vorpal.class && dmg > (shielding() + HP)){
			bleedAmt = 0;
		}

		if (bleedAmt > 0){
			Bleeding b = buff(Bleeding.class);
			if (b == null){
				b = new Bleeding();
			}
			b.announced = false;
			b.attachTo(this);
			b.set(bleedAmt, bleedSrc);
			sprite.showStatus(CharSprite.WARNING, Messages.titleCase(b.name()) + " " + dmg);
			Splash.at( sprite.center(), -PointF.PI / 2, PointF.PI / 6, sprite.blood(), 10 );
			return;
		}

		dmg = Math.max(0, modifyPreShieldDamage(dmg, src)); //Transformation PD
		dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.damageReduction(this, dmg, src); //rebluearchive
		dmg = com.shatteredpixel.shatteredpixeldungeon.TooCruel.beforeShield(this, dmg, src); if (dmg < 0) return; //toocruel
		dmg = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TormentArcher.damageTaken(this, dmg); //torment, the Archer takes 15% more
		int shielded = dmg;
		dmg = ShieldBuff.processDamage(this, dmg, src);
		shielded -= dmg;
		dmg = Math.max(0, modifyFinalDamage(dmg, src)); //Transformation PD
		HP -= dmg;

		if (HP > 0 && src instanceof Char && ((Char) src).buff(Grim.GrimTracker.class) != null){

			float finalChance = ((Char) src).buff(Grim.GrimTracker.class).maxChance;
			finalChance *= (float)Math.pow( ((HT - HP) / (float)HT), 2);

			if (Random.Float() < finalChance) {
				int extraDmg = Math.round(HP*resist(Grim.class));
				dmg += extraDmg;
				HP -= extraDmg;

				sprite.emitter().burst( ShadowParticle.UP, 5 );
				if (!isAlive() && ((Char) src).buff(Grim.GrimTracker.class).qualifiesForBadge){
					Badges.validateGrimWeapon();
				}
			}
		}

		if (src instanceof Char && ((Char) src).buff(Kinetic.KineticTracker.class) != null){
			int dmgToAdd = 0;
			//hitting an ally can spend conserved dmg, but not build it
			if (HP < 0 && alignment != ((Char) src).alignment){
				dmgToAdd = -HP;
				dmgToAdd -= ((Char) src).buff(Kinetic.KineticTracker.class).conservedDamage;
				dmgToAdd = Math.round(dmgToAdd * Weapon.Enchantment.genericProcChanceMultiplier((Char) src));
			}
			if (dmgToAdd > 0){
				Buff.affect((Char) src, Kinetic.ConservedDamage.class).setBonus(dmgToAdd);
			} else if (((Char) src).buff(Kinetic.ConservedDamage.class) != null){
				((Char) src).buff(Kinetic.ConservedDamage.class).detach();
			}
			((Char) src).buff(Kinetic.KineticTracker.class).detach();
		}
		
		com.shatteredpixel.shatteredpixeldungeon.TooCruel.damageTaken(this, dmg, src); //toocruel
		if (sprite != null) {
			//defaults to normal damage icon if no other ones apply
			int                                                         icon = FloatingText.PHYS_DMG;
			if (NO_ARMOR_PHYSICAL_SOURCES.contains(src.getClass()))     icon = FloatingText.PHYS_DMG_NO_BLOCK;
			if (AntiMagic.RESISTS.contains(src.getClass()))             icon = FloatingText.MAGIC_DMG;
			if (src instanceof Pickaxe)                                 icon = FloatingText.PICK_DMG;

			//special case for sniper when using ranged attacks
			if (src == Dungeon.hero
					&& Dungeon.hero.subClass.is(HeroSubClass.SNIPER)
					&& !Dungeon.level.adjacent(Dungeon.hero.pos, pos)
					&& Dungeon.hero.belongings.attackingWeapon() instanceof MissileWeapon){
				icon = FloatingText.PHYS_DMG_NO_BLOCK;
			}

			//special case for monk using unarmed abilities
			if (src == Dungeon.hero
					&& Dungeon.hero.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null){
				icon = FloatingText.PHYS_DMG_NO_BLOCK;
			}

			if (src instanceof Hunger)                                  icon = FloatingText.HUNGER;
			if (src instanceof Burning)                                 icon = FloatingText.BURNING;
			if (src instanceof Chill || src instanceof Frost)           icon = FloatingText.FROST;
			if (src instanceof GeyserTrap || src instanceof StormCloud) icon = FloatingText.WATER;
			if (src instanceof Burning)                                 icon = FloatingText.BURNING;
			if (src instanceof Electricity)                             icon = FloatingText.SHOCKING;
			if (src instanceof Bleeding)                                icon = FloatingText.BLEEDING;
			if (src instanceof ToxicGas)                                icon = FloatingText.TOXIC;
			if (src instanceof Corrosion)                               icon = FloatingText.CORROSION;
			if (src instanceof Poison)                                  icon = FloatingText.POISON;
			if (src instanceof Ooze)                                    icon = FloatingText.OOZE;
			if (src instanceof Viscosity.DeferedDamage)                 icon = FloatingText.DEFERRED;
			if (src instanceof Corruption)                              icon = FloatingText.CORRUPTION;
			if (src instanceof AscensionChallenge)                      icon = FloatingText.AMULET;
			icon = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.damageIcon(this, src, icon, hitMissIcon); //rebluearchive, miracles and student skills

			//Experienced PD's Iron Reflection perk, below half health a physical or magic hit sends out a blast
			boolean ironWill = this instanceof Hero && ((Hero) this).perks.contains(Perks.Perk.IRON_WILL) && HP <= HT/2
					&& (icon == FloatingText.PHYS_DMG || icon == FloatingText.PHYS_DMG_NO_BLOCK || icon == FloatingText.MAGIC_DMG);

			if ((icon == FloatingText.PHYS_DMG || icon == FloatingText.PHYS_DMG_NO_BLOCK) && hitMissIcon != -1){
				if (icon == FloatingText.PHYS_DMG_NO_BLOCK) hitMissIcon += 18; //extra row
				icon = hitMissIcon;
			}
			hitMissIcon = -1;

			sprite.showStatusWithIcon(CharSprite.NEGATIVE, com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.damageText(Integer.toString(dmg + shielded)), icon); //bluearchive

			if (ironWill) Perks.ironWillBlast((Hero) this, dmg, src);
		}

		if (HP < 0) HP = 0;

		if (!isAlive() && TowerChar.cheatDeath(this)) {
			//tower, Undying
		} else if (!isAlive() && com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero.sacrificeHose(this)) {
			//pushpull, Sacrifice the Hose
		} else if (!isAlive()) {
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.onCharDeath(this); //scorched, the Summoner's fiends
			die( src );
		} else if (HP == 0 && buff(DeathMark.DeathMarkTracker.class) != null){
			DeathMark.processFearTheReaper(this);
		} else {
			XunHooks.afterDamage(this, dmg); //xun
		}
	}

	//these are misc. sources of physical damage which do not apply armor, they get a different icon
	private static HashSet<Class> NO_ARMOR_PHYSICAL_SOURCES = new HashSet<>();
	{
		NO_ARMOR_PHYSICAL_SOURCES.add(CrystalSpire.SpireSpike.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.Boulder.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.GnollRockFall.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollRockfallTrap.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.KingDamager.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.Summoning.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(LifeLink.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Chasm.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(WandOfBlastWave.Knockback.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Heap.class); //damage from wraiths attempting to spawn from heaps
		NO_ARMOR_PHYSICAL_SOURCES.add(Necromancer.SummoningBlockDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DriedRose.GhostHero.NoRoseDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfAvalanche.class); //xun
	}
	
	public void destroy() {
		HP = 0;
		Actor.remove( this );
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.onCharDie(this); //bluearchive

		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.buff(Charm.class) != null && ch.buff(Charm.class).object == id()){
				ch.buff(Charm.class).detach();
			}
			if (ch.buff(Dread.class) != null && ch.buff(Dread.class).object == id()){
				ch.buff(Dread.class).detach();
			}
			if (ch.buff(Terror.class) != null && ch.buff(Terror.class).object == id()){
				ch.buff(Terror.class).detach();
			}
			if (ch.buff(SnipersMark.class) != null && ch.buff(SnipersMark.class).object == id()){
				ch.buff(SnipersMark.class).detach();
			}
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.RBAHero.onCharDie(this, ch); //rebluearchive
			if (ch.buff(Talent.FollowupStrikeTracker.class) != null
					&& ch.buff(Talent.FollowupStrikeTracker.class).object == id()){
				ch.buff(Talent.FollowupStrikeTracker.class).detach();
			}
			if (ch.buff(Talent.DeadlyFollowupTracker.class) != null
					&& ch.buff(Talent.DeadlyFollowupTracker.class).object == id()){
				ch.buff(Talent.DeadlyFollowupTracker.class).detach();
			}
		}
	}
	
	//Shittened PD, anything that dies while the Ketchup storm is on it leaves a splat that fights for a while
	private void Ketchupify() {
		int splatDmg = 3;
		//Roll a random damage for splat's damage roll with quadruple advantage.
		for (int i = 0; i <= 3; i++) {
			int dmgroll = damageRoll();
			if (dmgroll > splatDmg) splatDmg = dmgroll;
		}

		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.KetchupSplat splat = new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.KetchupSplat(HT, splatDmg);
		splat.state = splat.WANDERING;
		splat.pos = pos;
		GameScene.add(splat);
	}

	//from Transformation PD, a hook after a hit lands, and listeners told when anything dies
	protected void onAttackResolved( Char target, boolean hit, int damageDealt, DamageTag... damageTags ) {
	}

	protected final DamageTag[] effectiveDamageTags( DamageTag... damageTags ) {
		return damageTags;
	}

	//from Transformation PD, a buff that stops healing
	public interface HealingBlocker { boolean blocksIncomingHealing(); }

	//Transformation PD, buffs that scale damage a char deals or takes, and that cut the healing it gets
	public interface DamageMultiplier {
		default float outgoingDamageMultiplier(Object source, DamageTag... tags) { return 1f; }
		default float incomingDamageMultiplier(Object source, DamageTag... tags) { return 1f; }
	}

	public interface HealingModifier {
		float incomingHealingReduction();
		default void afterIncomingHealing(int requested, int actual) {}
	}

	protected int modifyFinalDamage( int damage, Object source, DamageTag... damageTags ) {
		float multiplier = 1f;
		if (source instanceof Char) {
			for (Buff buff : ((Char) source).buffs()) {
				if (buff instanceof DamageMultiplier) {
					multiplier *= Math.max(0f, ((DamageMultiplier) buff).outgoingDamageMultiplier(source, damageTags));
				}
			}
		}
		for (Buff buff : buffs()) {
			if (buff instanceof DamageMultiplier) {
				multiplier *= Math.max(0f, ((DamageMultiplier) buff).incomingDamageMultiplier(source, damageTags));
			}
		}
		return Math.round(damage * multiplier);
	}

	//from Transformation PD, lets an attack change or skip the armor of its target
	protected int modifyEnemyArmor(Char enemy, int armor) {
		return armor;
	}

	protected boolean attackIgnoresArmor(Char enemy) {
		//Transformation PD, the DM400's Big Fist
		if (this instanceof Hero && ((Hero) this).hasTalent(Talent.BIG_FIST) && ((Hero) this).belongings.attackingWeapon() == null) return true;
		//summoning, Summoning PD attackers that hit through armor
		if (properties.contains(Property.IGNORE_ARMOR)) return true;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.SummoningHooks.ignoresArmor(this, enemy)) return true;
		return false;
	}

	//summoning, Summoning PD changes properties while a buff lasts
	public void addProperty(Property prop) { properties.add(prop); }
	public void removeProperty(Property prop) { properties.remove(prop); }

	public interface DeathListener {
		void onCharDied( Char deceased );
	}

	private void notifyDeathListeners() {
		if (Actor.findById( id() ) != this) return;
		for (Char character : Actor.chars().toArray( new Char[0] )) {
			if (character != this && character instanceof DeathListener) {
				((DeathListener) character).onCharDied( this );
			}
		}
	}

	public void die( Object src ) {
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.charismaRevive(this, src)) return; //xun, Charisma
		notifyDeathListeners();
		com.shatteredpixel.shatteredpixeldungeon.TooCruel.onDeath(this, src); //toocruel
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onAllyDie(this); //Transformation PD talent catalog
		//something else is forcing death, so remove death mark to prevent conflicts
		if (buff(DeathMark.DeathMarkTracker.class) != null){
			buff(DeathMark.DeathMarkTracker.class).detachOnDeath();
		}
		if (buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.KetchupStormed.class) != null
				&& !(this instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.KetchupSplat)) {
			Ketchupify();
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.scapegoat(this); //xun
		destroy();
		if (src != Chasm.class && sprite != null) {
			sprite.die();
			if (!flying && Dungeon.level != null && sprite instanceof MobSprite && Dungeon.level.map[pos] == Terrain.CHASM){
				((MobSprite) sprite).fall();
			}
		}
	}

	//Tower PD, this char is sucked into a portal at postp
	public void damagePortal(int postp){
		com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(postp).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SacrificialParticle.FACTORY, 3);
		com.watabou.noosa.Camera.main.panFollow(sprite,2f);

		final CharSprite s = sprite;
		destroy();

		s.jump(this.pos, postp, 5,0.5f, new com.watabou.utils.Callback() {
			@Override
			public void call() {
				s.killAndErase();
			}
		});
	}

	//we cache this info to prevent having to call buff(...) in isAlive.
	//This is relevant because we call isAlive during drawing, which has both performance
	//and thread coordination implications
	public boolean deathMarked = false;
	
	//Cursed PD's guard action, see the Defense buff. Resting turns the hero's weapon into a counter attack.
	public boolean guardProc( Char attacker, int damage ){
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Defense defense = buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Defense.class );
		return defense != null && defense.proc( this, attacker, damage );
	}

	//shims for Pixel Dungeon Reforged, whose items call these. The damage types only label the hit here.
	public int GetMaxHP(){
		return HT;
	}

	public int Damage( int dmg, Object src, java.util.EnumSet<com.shatteredpixel.shatteredpixeldungeon.combat.DamageType> types ){
		int before = HP;
		damage( dmg, src );
		return before - HP;
	}

	//shims for Cursed PD
	public boolean isEnemy() {
		return alignment == Alignment.ENEMY;
	}

	public int missingHP() {
		return HT - HP;
	}

	public float HPPercent() {
		return HT <= 0 ? 0f : HP / (float)HT;
	}

	public float missingHPPercent() {
		return 1f - HPPercent();
	}

	public boolean isAlive() {
		return HP > 0 || deathMarked;
	}

	public boolean isActive() {
		return isAlive();
	}

	//xun, Xun's PD's time bomb freezes everything caught in it
	public void xunFreezeTime(float time) { spendConstant(time); }

	@Override
	protected void spendConstant(float time) {
		TimekeepersHourglass.timeFreeze freeze = buff(TimekeepersHourglass.timeFreeze.class);
		if (freeze != null) {
			freeze.processTime(time);
			return;
		}

		Swiftthistle.TimeBubble bubble = buff(Swiftthistle.TimeBubble.class);
		if (bubble != null){
			bubble.processTime(time);
			return;
		}

		super.spendConstant(time);
	}

	//Tower PD, lets a boss time another char
	public void spendPublic( float time ) {
		spend( time );
	}

	@Override
	protected void spend( float time ) {

		float timeScale = 1f;
		if (buff( Slow.class ) != null) {
			timeScale *= 0.5f;
			//slowed and chilled do not stack
		} else if (buff( Chill.class ) != null) {
			timeScale *= buff( Chill.class ).speedFactor();
		}
		timeScale *= com.shatteredpixel.shatteredpixeldungeon.ExpandedPD.timeFactor(this); //expanded, swarm poison fever
		timeScale *= com.shatteredpixel.shatteredpixeldungeon.TooCruelOld.timeScale(this); //toocruelold, No Rest's Timebending
		if (buff( Speed.class ) != null) {
			timeScale *= 2.0f;
		}
		timeScale *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.timeScale(this); //bluearchive
		timeScale = TowerChar.timeScale(this, timeScale); //tower
		timeScale *= DerangedChar.timeScale(this); //deranged
		timeScale *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.timeScale(this); //xun, the Wavechaser in water

		super.spend( time / timeScale );
	}
	
	public synchronized LinkedHashSet<Buff> buffs() {
		return new LinkedHashSet<>(buffs);
	}
	
	@SuppressWarnings("unchecked")
	//returns all buffs assignable from the given buff class
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		HashSet<T> filtered = new HashSet<>();
		for (Buff b : buffs) {
			if (c.isInstance( b )) {
				filtered.add( (T)b );
			}
		}
		return filtered;
	}

	@SuppressWarnings("unchecked")
	//returns an instance of the specific buff class, if it exists. Not just assignable
	public synchronized  <T extends Buff> T buff( Class<T> c ) {
		for (Buff b : buffs) {
			if (b.getClass() == c) {
				return (T)b;
			}
		}
		return null;
	}

	public synchronized boolean isCharmedBy( Char ch ) {
		int chID = ch.id();
		for (Buff b : buffs) {
			if (b instanceof Charm && ((Charm)b).object == chID) {
				return true;
			}
		}
		return false;
	}

	public synchronized boolean add( Buff buff ) {

		if (buff(PotionOfCleansing.Cleanse.class) != null) { //cleansing buff
			if (buff.type == Buff.buffType.NEGATIVE
					&& !(buff instanceof AllyBuff)
					&& !(buff instanceof LostInventory)){
				return false;
			}
		}

		if (sprite != null && buff(Challenge.SpectatorFreeze.class) != null){
			return false; //can't add buffs while frozen and game is loaded
		}

		buffs.add( buff );
		if (Actor.chars().contains(this)) Actor.add( buff );

		if (sprite != null && sprite.alive && buff.announced) {
			switch (buff.type) {
				case POSITIVE:
					sprite.showStatus(CharSprite.POSITIVE, Messages.titleCase(buff.name()));
					break;
				case NEGATIVE:
					sprite.showStatus(CharSprite.WARNING, Messages.titleCase(buff.name()));
					break;
				case NEUTRAL:
				default:
					sprite.showStatus(CharSprite.NEUTRAL, Messages.titleCase(buff.name()));
					break;
			}
		}

		return true;

	}
	
	public synchronized boolean remove( Buff buff ) {
		
		buffs.remove( buff );
		Actor.remove( buff );

		return true;
	}
	
	public synchronized void remove( Class<? extends Buff> buffClass ) {
		for (Buff buff : buffs( buffClass )) {
			remove( buff );
		}
	}
	
	@Override
	protected synchronized void onRemove() {
		for (Buff buff : buffs.toArray(new Buff[buffs.size()])) {
			buff.detach();
		}
	}
	
	public synchronized void updateSpriteState() {
		for (Buff buff:buffs) {
			buff.fx( true );
		}
	}
	
	public float stealth() {
		float stealth = 0;

		stealth += Obfuscation.stealthBoost(this, glyphLevel(Obfuscation.class));
		stealth += XunHooks.stealth(this); //xun, elixir of concealment

		return stealth;
	}

	public final void move( int step ) {
		move( step, true );
	}

	//used in various bits of gameplay logic to determine the direction of movement
	protected int previousPos = -1;

	//travelling may be false when a character is moving instantaneously, such as via teleportation
	public void move( int step, boolean travelling ) {

		if (travelling && Dungeon.level.adjacent( step, pos ) && (buff( Vertigo.class ) != null
				|| buff( com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.LeanyElixir.Lean.class ) != null //Community PD, lean staggers like vertigo
				|| com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drunk.stumbles(this))) { //powered
			sprite.interruptMotion();
			int newPos = pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			if (!(Dungeon.level.passable[newPos] || Dungeon.level.avoid[newPos])
					|| (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[newPos])
					|| Actor.findChar( newPos ) != null)
				return;
			else {
				sprite.move(pos, newPos);
				step = newPos;
			}
		}

		if (Dungeon.level.map[pos] == Terrain.OPEN_DOOR) {
			Door.leave( pos );
		}

		if (travelling){
			previousPos = pos;
		} else {
			previousPos = -1;
		}
		pos = step;
		
		if (this != Dungeon.hero) {
			sprite.visible = Dungeon.level.heroFOV[pos];
		}
		
		Dungeon.level.occupyCell(this );
		com.shatteredpixel.shatteredpixeldungeon.TooCruel.onMove(this, step, travelling); //toocruel
	}

	public int distance( Char other ) {
		return Dungeon.level.distance( pos, other.pos );
	}

	public boolean[] modifyPassable( boolean[] passable){
		//do nothing by default, but some chars can pass over terrain that others can't
		return com.shatteredpixel.shatteredpixeldungeon.TooCruel.modifyPassable(this, passable); //toocruel, Moles
	}
	
	public void onMotionComplete() {
		//Does nothing by default
		//The main actor thread already accounts for motion,
		// so calling next() here isn't necessary (see Actor.process)
	}
	
	public void onAttackComplete() {
		next();
	}
	
	public void onOperateComplete() {
		next();
	}
	
	protected final HashSet<Class> resistances = new HashSet<>();
	//SPS compat. Classes this character takes extra damage from, filled in by SPS monsters.
	protected final HashSet<Class> weakness = new HashSet<>();
	//SPS compat. Three argument damage, the third argument is the SPS damage type and is ignored.
	public void damage( int dmg, Object src, int spsType ) { damage( dmg, src ); }
	
	//returns percent effectiveness after resistances
	//TODO currently resistances reduce effectiveness by a static 50%, and do not stack.
	public float resist( Class effect ){
		HashSet<Class> resists = new HashSet<>(resistances);
		for (Property p : properties()){
			resists.addAll(p.resistances());
		}
		for (Buff b : buffs()){
			resists.addAll(b.resistances());
		}
		
		float result = 1f;
		for (Class c : resists){
			if (c.isAssignableFrom(effect)){
				result *= 0.5f;
			}
		}
		return result * RingOfElements.resist(this, effect) * XunHooks.resist(this, effect) * com.shatteredpixel.shatteredpixeldungeon.DeisticPD.resist(this, effect); //xun, elemental mask, deistic races
	}
	
	protected final HashSet<Class> immunities = new HashSet<>();

	//magicling, the Dead Bomb enchantment marks a target that will die for good
	public boolean TrueDied = false;

	//magicling, lets a boss make the monsters it summons immune to something
	public void addImmunity( Class c ){
		immunities.add( c );
	}
	
	//summoning, Summoning PD helpers
	public boolean isWet(){
		return Dungeon.level != null && Dungeon.level.water[pos] || buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Wet.class) != null;
	}

	public boolean isResist(Class effect){
		return resist(effect) < 1f;
	}

	public boolean isImmune(Class effect ){
		HashSet<Class> immunes = new HashSet<>(immunities);
		for (Property p : properties()){
			immunes.addAll(p.immunities());
		}
		for (Buff b : buffs()){
			immunes.addAll(b.immunities());
		}
		if (glyphLevel(Brimstone.class) >= 0){
			immunes.add(Burning.class);
			immunes.add(com.shatteredpixel.shatteredpixeldungeon.expanded.actors.buffs.DemonicFire.class); //expanded
		}
		XunHooks.addImmunities(this, immunes); //xun, frost glyph
		
		for (Class c : immunes){
			if (c.isAssignableFrom(effect)){
				return true;
			}
		}
		return false;
	}

	//similar to isImmune, but only factors in damage.
	//Is used in AI decision-making
	public boolean isInvulnerable( Class effect ){
		return buff(Challenge.SpectatorFreeze.class) != null || buff(Invulnerability.class) != null
				|| buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.A_New_Prayer.class) != null //pushpull
				|| com.shatteredpixel.shatteredpixeldungeon.TooCruel.isInvulnerable(this, effect); //toocruel
	}

	public HashSet<Property> properties = new HashSet<>(); //public for pre-1.x mod code

	//Transformation PD
	public void addProperties(Property... added) {
		for (Property p : added) properties.add(p);
	}

	public HashSet<Property> properties() {
		HashSet<Property> props = new HashSet<>(properties);
		//TODO any more of these and we should make it a property of the buff, like with resistances/immunities
		if (buff(ChampionEnemy.Giant.class) != null) {
			props.add(Property.LARGE);
		}
		return props;
	}

	//Tower PD shim, a short floating text over the character
	public void speak( String text, int color ){
		if (sprite != null) sprite.showStatus( color, text );
	}

	public enum Property{
		BOSS ( new HashSet<Class>( Arrays.asList(Grim.class, GrimTrap.class, ScrollOfRetribution.class, ScrollOfPsionicBlast.class)),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		MINIBOSS ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		BOSS_MINION,
		UNDEAD,
		DEMONIC,
		INORGANIC ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Bleeding.class, ToxicGas.class, Poison.class) )),
		FIERY ( new HashSet<Class>( Arrays.asList(WandOfFireblast.class, Elemental.FireElemental.class,
				com.shatteredpixel.shatteredpixeldungeon.items.spells.ElementalSpell.ElementalSpellFire.class, com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.elementalist.Conduit.ConduitNPC.ConduitFire.class)), //scorched
				new HashSet<Class>( Arrays.asList(Burning.class, Blazing.class))),
		ICY ( new HashSet<Class>( Arrays.asList(WandOfFrost.class, Elemental.FrostElemental.class,
				com.shatteredpixel.shatteredpixeldungeon.items.spells.ElementalSpell.ElementalSpellIce.class, com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.elementalist.Conduit.ConduitNPC.ConduitIce.class)), //scorched
				new HashSet<Class>( Arrays.asList(Frost.class, Chill.class))),
		ACIDIC ( new HashSet<Class>( Arrays.asList(Corrosion.class)),
				new HashSet<Class>( Arrays.asList(Ooze.class))),
		ELECTRIC ( new HashSet<Class>( Arrays.asList(WandOfLightning.class, Shocking.class, Potential.class,
										Electricity.class, ShockingDart.class, Elemental.ShockElemental.class,
				com.shatteredpixel.shatteredpixeldungeon.items.spells.ElementalSpell.ElementalSpellElec.class, com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.elementalist.Conduit.ConduitNPC.ConduitElec.class )), //scorched
				new HashSet<Class>()),
		LARGE,
		KISEKI, //Abyssalnite's septium pillar fight marks the monsters that belong to it
		IMMOVABLE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Vertigo.class) )),
		//A character that is functionally an interactable object or piece of scenery
		// (or a mimic that is effectively pretending to be one with the help of a mimic tooth)
		OBJECT,
		//A character that acts in an unchanging manner. immune to AI state debuffs or stuns/slows
		STATIC( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class, Terror.class, Amok.class, Charm.class, Sleep.class,
									Paralysis.class, Frost.class, Chill.class, Slow.class, Speed.class) )),
		//Shittened PD, a character that is simply irritating
		ANNOYING,
		HUMAN,
		//summoning, Summoning PD's attackers from range and animals
		RANGED,
		ANIMAL,
		IGNORE_ARMOR,
		BLOB_IMMUNE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.class) )),
		//Transformation PD, marsh slime and kin
		DARKSLIME,
		EVIL,
		GOLD,
		//Transformation PD, cannot be put to sleep
		UNSLEEP( new HashSet<Class>(Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy.class, Terror.class)),
				new HashSet<Class>( Arrays.asList(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy.class) )),
		//SPS monster kinds, plain tags with no built in resistances
		MAGICER, ORC, FISHER, ELF, DWARF, TROLL, GOBLIN, BEAST, DRAGON, PLANT, ELEMENT, MECH, ALIEN, UNKNOW,
		//Magic Ling PD
		SEARCH, PETS, HOLLOW, ABYSS, NECRO, TUMULUS, NOKOCK, NOBIG, NPC, HUNTER, MIMIC, UNKNOWN, GODCRACK, UNLESS;

		private HashSet<Class> resistances;
		private HashSet<Class> immunities;
		
		Property(){
			this(new HashSet<Class>(), new HashSet<Class>());
		}
		
		Property( HashSet<Class> resistances, HashSet<Class> immunities){
			this.resistances = resistances;
			this.immunities = immunities;
		}
		
		public HashSet<Class> resistances(){
			return new HashSet<>(resistances);
		}
		
		public HashSet<Class> immunities(){
			return new HashSet<>(immunities);
		}

	}

	public static boolean hasProp( Char ch, Property p){
		return (ch != null && ch.properties().contains(p));
	}
	//=== old API shims, see build/pipeline/shim-results.md
	@Deprecated //pre-0.3 mod code read HP/HT through getters
	public int HP() { return HP; }
	@Deprecated //pre-0.3 mod code
	public int HT() { return HT; }
	@Deprecated //pre-0.6 mod code: ch.immunities().contains(X.class)
	public HashSet<Class> immunities() { return immunities; }
	@Deprecated //pre-0.6 mod code: ch.resistances().contains(X.class)
	public HashSet<Class> resistances() { return resistances; }

}
