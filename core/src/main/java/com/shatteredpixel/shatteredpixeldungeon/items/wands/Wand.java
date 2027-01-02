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

package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.items.MetalPart;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.engineer.ForceField;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ScrollEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class Wand extends Item {

	public static final String AC_ZAP	= "ZAP";
	public static final String AC_LIGHT	= "LIGHT";

	private static final float TIME_TO_ZAP	= 1f;
	
	public int maxCharges = initialCharges();
	public int curCharges = maxCharges;

	//summoning, Summoning PD wands scale their effect and recharge with these, here they only read the numbers
	public int chakraGain = 0;
	public float powerLevel(int level){ return 1f; }
	public float powerLevel(){ return powerLevel(buffedLvl()); }
	public float rechargeModifier(int level){ return 1f; }
	public float rechargeModifier(){ return rechargeModifier(level()); }
	protected void afterWandUsed(Char target){ }
	public float partialCharge = 0f;
	
	protected Charger charger;
	
	public boolean curChargeKnown = false;
	
	public boolean curseInfusionBonus = false;
	public int resinBonus = 0;

	private static final int USES_TO_ID = 10;
	private float usesLeftToID = USES_TO_ID;
	private float availableUsesToID = USES_TO_ID/2f;

	protected int collisionProperties = Ballistica.MAGIC_BOLT;
	
	{
		defaultAction = AC_ZAP;
		usesTargeting = true;
		bones = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (curCharges > 0 || !curChargeKnown) {
			actions.add( AC_ZAP );
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.addCurseAction(this, hero, actions); //scorched
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre.addChargeAction(this, hero, actions); //satori, Flandre pays mana for charges
		//Lovecraft PD, five knowledge buy a short burst of light and blessing
		if (hero.knowledgeGated() && hero.knowl >= 5) {
			actions.add( AC_LIGHT );
		}

		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.doCurse(this, hero, action)) return; //scorched
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre.doCharge(this, hero, action)) return; //satori

		if (action.equals( AC_ZAP )) {
			
			curUser = hero;
			curItem = this;
			showAimVisuals(); //toocruelold
			GameScene.selectCell( zapper );

		}

		if (action.equals( AC_LIGHT )) {
			hero.loseKnowl( 5 );
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong( hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless.DURATION/2 );
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong( hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless.DURATION/2 );
			hero.sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, Messages.get( Wand.class, "light_msg" ) );
			hero.spend( 1f );
			hero.busy();
		}
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		if (cursed && cursedKnown){
			return new Ballistica(user.pos, dst, Ballistica.MAGIC_BOLT).collisionPos;
		} else {
			return new Ballistica(user.pos, dst, collisionProperties).collisionPos;
		}
	}

	public abstract void onZap(Ballistica attack);

	public abstract void onHit( MagesStaff staff, Char attacker, Char defender, int damage);

	//not affected by enchantment proc chance changers
	public static float procChanceMultiplier( Char attacker ){
		if (attacker.buff(Talent.EmpoweredStrikeTracker.class) != null){
			return 1f + ((Hero)attacker).pointsInTalent(Talent.EMPOWERED_STRIKE)/2f;
		}
		return 1f;
	}

	public boolean tryToZap( Hero owner, int target ){

		if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.CUBE)) {
			GLog.w(Messages.get(com.shatteredpixel.shatteredpixeldungeon.Challenges.class, "cube.wand_zap"));
			return false;
		}

		if (owner.buff(WildMagic.WildMagicTracker.class) == null && owner.buff(MagicImmune.class) != null){
			GLog.w( Messages.get(this, "no_magic") );
			return false;
		}

		//if we're using wild magic, then assume we have charges
		if ( owner.buff(WildMagic.WildMagicTracker.class) != null || curCharges >= chargesPerCast()
				|| com.shatteredpixel.shatteredpixeldungeon.actors.hero.SummoningHooks.fuelCanZap(owner, this, chargesPerCast())){ //summoning
			return true;
		} else {
			GLog.w(Messages.get(this, "fizzles"));
			return false;
		}
	}

	@Override
	public boolean collect( Bag container ) {
		if (super.collect( container )) {
			if (container.owner != null) {
				if (container instanceof MagicalHolster)
					charge( container.owner, ((MagicalHolster) container).HOLSTER_SCALE_FACTOR );
				else
					charge( container.owner );
			}
			return true;
		} else {
			return false;
		}
	}

	//rearranged
	public void loseCharge() {
		while (curCharges > 0) {
			curCharges --;
			updateQuickslot();
		}
	}

	public void gainCharge( float amt ){
		gainCharge( amt, false );
	}

	public void gainCharge( float amt, boolean overcharge ){
		partialCharge += amt;
		while (partialCharge >= 1) {
			if (overcharge) curCharges = Math.min(maxCharges+(int)amt, curCharges+1);
			else curCharges = Math.min(maxCharges, curCharges+1);
			partialCharge--;
			updateQuickslot();
		}
	}
	
	public void charge( Char owner ) {
		if (charger == null) charger = new Charger();
		charger.attachTo( owner );
	}

	public void charge( Char owner, float chargeScaleFactor ){
		charge( owner );
		charger.setScaleFactor( chargeScaleFactor );
	}

	protected void wandProc(Char target, int chargesUsed){
		wandProc(target, buffedLvl(), chargesUsed);
	}

	//TODO Consider externalizing char awareness buff
	public static void wandProc(Char target, int wandLevel, int chargesUsed){ //public for pre-1.2 mod code
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onWandProc(target); //transformation, wand talents of the catalog
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.outsiderWandProc(target); //xun, Resonant Sensing and Ionizing Radiation
		if (Dungeon.hero.hasTalent(Talent.ARCANE_VISION)) {
			int dur = 5 + 5*Dungeon.hero.pointsInTalent(Talent.ARCANE_VISION);
			Buff.append(Dungeon.hero, TalismanOfForesight.CharAwareness.class, dur).charID = target.id();
		}

		//Reforged's Artificer talents. Volatile Chain marks the target for the next weapon hit, Arcshielding shields a hurt hero
		if (Dungeon.hero.hasTalent(Talent.VOLATILE_CHAIN) && Dungeon.hero.heroClass != com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.ARTIFICER
				&& target != null && target.isAlive() && target.alignment == Char.Alignment.ENEMY) {
			Buff.prolong(Dungeon.hero, Talent.VolatileChainTracker.class, 5f).object = target.id();
		}

		if (Dungeon.hero.hasTalent(Talent.ARCSHIELDING)) {
			float threshold = Dungeon.hero.pointsInTalent(Talent.ARCSHIELDING) == 2 ? 0.4f : 0.25f;
			if (Dungeon.hero.HP/(float)Dungeon.hero.HT <= threshold) {
				int shielding = Dungeon.hero.pointsInTalent(Talent.ARCSHIELDING) == 2 ? 5 : 3;
				Buff.affect(Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier.class).setShield(shielding);
			}
		}

		if (Dungeon.hero.hasTalent(Talent.CONFIRMED_BELIEF) && Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class) != null) {
			float dur;
			if (Dungeon.hero.pointsInTalent(Talent.CONFIRMED_BELIEF) == 1) dur = 0.67f;
			else dur = 1;

			Buff.prolong(Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class,
					Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class).cooldown() + dur);
		}

		wandLevel = com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.enhancedMark(wandLevel); //rearranged
		if (target != Dungeon.hero &&
				Dungeon.hero.subClass.is(HeroSubClass.WARLOCK) &&
				//standard 1 - 0.92^x chance, plus 7%. Starts at 15%
				Random.Float() > (Math.pow(0.92f, (wandLevel*chargesUsed)+1) - 0.07f)){
			SoulMark.prolong(target, SoulMark.class, SoulMark.DURATION + wandLevel);
		}

		if (Dungeon.hero.subClass.is(HeroSubClass.PRIEST) && target.buff(GuidingLight.Illuminated.class) != null) {
			target.buff(GuidingLight.Illuminated.class).detach();
			target.damage(Dungeon.hero.lvl+5, GuidingLight.INSTANCE);
		}

		if (target.alignment != Char.Alignment.ALLY
				&& !Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.SEARING_LIGHT)
				&& Dungeon.hero.buff(Talent.SearingLightCooldown.class) == null){
			Buff.affect(target, GuidingLight.Illuminated.class);
			Buff.affect(Dungeon.hero, Talent.SearingLightCooldown.class, 20f);
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.wardingLightItem(); //rearranged

		if (target.alignment != Char.Alignment.ALLY
				&& !Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.SUNRAY)){
			// 15/25% chance
			if (Random.Int(20) < 1 + 2*Dungeon.hero.pointsInTalent(Talent.SUNRAY)){
				Buff.prolong(target, Blindness.class, 4f);
			}
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.lifeEnergy(target, chargesUsed); //rearranged
	}

	@Override
	public void onDetach( ) {
		stopCharging();
	}

	public void stopCharging() {
		if (charger != null) {
			charger.detach();
			charger = null;
		}
	}
	
	public Item level( int value) {
		super.level( value );
		updateLevel();
		return this;
	}
	
	@Override
	public Item identify( boolean byHero ) {
		
		curChargeKnown = true;
		super.identify(byHero);
		
		updateQuickslot();
		
		return this;
	}

	public void setIDReady(){
		usesLeftToID = -1;
	}

	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!isIdentified() && availableUsesToID <= USES_TO_ID/2f) {
			//gains enough uses to ID over 1 level
			availableUsesToID = Math.min(USES_TO_ID/2f, availableUsesToID + levelPercent * USES_TO_ID/2f);
		}
	}

	@Override
	public String info() {
		String desc = super.info();

		desc += "\n\n" + statsDesc();

		if (resinBonus == 1){
			desc += "\n\n" + Messages.get(Wand.class, "resin_one");
		} else if (resinBonus > 1){
			desc += "\n\n" + Messages.get(Wand.class, "resin_many", resinBonus);
		}

		if (cursed && cursedKnown) {
			desc += "\n\n" + Messages.get(Wand.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			desc += "\n\n" + Messages.get(Wand.class, "not_cursed");
		}

		if (Dungeon.hero != null && Dungeon.hero.subClass.is(HeroSubClass.BATTLEMAGE)){
			String onHit = Messages.getOrEmpty(this, "bmage_desc");
			if (!onHit.isEmpty()) desc += "\n\n" + onHit;
		}

		if (modify != null) desc += "\n\n" + Messages.get(Wand.class, "has_modify", modify.title(), modDurability) + modify.desc(); //xun
		return desc;
	}

	public String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	public String upgradeStat1(int level){
		return null;
	}

	public String upgradeStat2(int level){
		return null;
	}

	public String upgradeStat3(int level){
		return null;
	}
	
	@Override
	public boolean isIdentified() {
		return super.isIdentified() && curChargeKnown;
	}
	
	@Override
	public String status() {
		if (levelKnown) {
			return (curChargeKnown ? curCharges : "?") + "/" + maxCharges;
		} else {
			return null;
		}
	}
	
	@Override
	public int level() {
		if (!cursed && curseInfusionBonus){
			curseInfusionBonus = false;
			updateLevel();
		}
		int level = super.level();
		if (curseInfusionBonus) level += 1 + level/6;
		level += resinBonus;
		return level;
	}
	
	@Override
	public Item upgrade() {

		super.upgrade();

		if (Random.Int(3) == 0) {
			cursed = false;
		}

		if (resinBonus > 0){
			resinBonus--;
		}

		updateLevel();
		curCharges = Math.min( curCharges + 1, maxCharges );
		updateQuickslot();
		
		return this;
	}
	
	@Override
	public Item degrade() {
		super.degrade();
		
		updateLevel();
		updateQuickslot();
		
		return this;
	}

	@Override
	public int buffedLvl() {
		int lvl = super.buffedLvl() + com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.curseBonus(cursed); //scorched, Enhanced Curse

		if (charger != null && charger.target != null) {

			//inside staff, still need to apply degradation
			if (charger.target == Dungeon.hero
					&& !Dungeon.hero.belongings.contains(this)
					&& Dungeon.hero.buff( Degrade.class ) != null){
				lvl = Dungeon.hero.buff(Degrade.class) != null ? Dungeon.hero.buff(Degrade.class).reduceLevelFor(lvl) : Degrade.reduceLevel(lvl);
			}

			if (charger.target.buff(ScrollEmpower.class) != null){
				lvl += 2;
			}
			lvl += com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.wandBonus(charger.target); //scorched, Wand-Troll
			lvl += com.shatteredpixel.shatteredpixeldungeon.FellowPD.wandBonus(charger.target); //fellow, the Magician's Wand Empower

			if (curCharges == 1 && charger.target instanceof Hero && ((Hero)charger.target).hasTalent(Talent.DESPERATE_POWER)){
				lvl += ((Hero)charger.target).pointsInTalent(Talent.DESPERATE_POWER);
			}
			if (charger != null && charger.target != null) lvl += com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.empoweredWandLevel(charger.target); //rearranged

			if (charger.target.buff(WildMagic.WildMagicTracker.class) != null){
				int bonus = 4 + ((Hero)charger.target).pointsInTalent(Talent.WILD_POWER);
				if (Random.Int(2) == 0) bonus++;
				bonus /= 2; // +2/+2.5/+3/+3.5/+4 at 0/1/2/3/4 talent points

				int maxBonusLevel = 3 + ((Hero)charger.target).pointsInTalent(Talent.WILD_POWER);
				if (lvl < maxBonusLevel) {
					lvl = Math.min(lvl + bonus, maxBonusLevel);
				}
			}

			WandOfMagicMissile.MagicCharge buff = charger.target.buff(WandOfMagicMissile.MagicCharge.class);
			if (buff != null && buff.level() > lvl){
				return buff.level();
			}
		}
		return lvl;
	}

	public void updateLevel() {
		maxCharges = Math.min( initialCharges() + level(), 10 );
		curCharges = Math.min( curCharges, maxCharges );
	}
	
	public int initialCharges() {
		return 2;
	}

	protected int chargesPerCast() {
		return 1;
	}
	
	//Magic Ling PD, a monster fires the wand
	public void fx(Ballistica bolt, com.shatteredpixel.shatteredpixeldungeon.actors.Char user, Callback callback) {
		MagicMissile.boltFromChar( user.sprite.parent,
				MagicMissile.MAGIC_MISSILE,
				user.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	public void rivalOnZap(Ballistica shot, com.shatteredpixel.shatteredpixeldungeon.actors.Char user) {
		com.shatteredpixel.shatteredpixeldungeon.actors.Char target = Actor.findChar( shot.collisionPos );
		if (target != null && target != user) {
			target.damage( Random.NormalIntRange( 2 + level() * 2, 8 + level() * 4 ), user );
		}
	}

	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.MAGIC_MISSILE,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	public void staffFx( MagesStaff.StaffParticle particle ){
		particle.color(0xFFFFFF); particle.am = 0.3f;
		particle.setLifespan( 1f);
		particle.speed.polar( Random.Float(PointF.PI2), 2f );
		particle.setSize( 1f, 2f );
		particle.radiateXY(0.5f);
	}

	//toocruelold, the tri wands show their effect chances while aiming
	protected void showAimVisuals(){
	}
	protected void hideAimVisuals(){
	}

	public void wandUsed() {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.onWandUsed(curUser); //scorched, Wand-Troll
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.EchAdventurer.onWandUsed(this); //ech, Dominance (Magic Proficiency)
		if (modify != null) decreaseModDurability(); //xun
		if (!isIdentified()) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(Dungeon.hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if (usesLeftToID <= 0 || Dungeon.hero.pointsInTalent(Talent.SCHOLARS_INTUITION) == 2) {
				if (ShardOfOblivion.passiveIDDisabled()){
					if (usesLeftToID > -1){
						GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
					}
					setIDReady();
				} else {
					identify();
					GLog.p(Messages.get(Wand.class, "identify"));
					Badges.validateItemLevelAquired(this);
				}
			}
			if (ShardOfOblivion.passiveIDDisabled()){
				Buff.prolong(curUser, ShardOfOblivion.WandUseTracker.class, 50f);
			}
		}

		//inside staff
		if (charger != null && charger.target == Dungeon.hero && !Dungeon.hero.belongings.contains(this)){
			if (Dungeon.hero.hasTalent(Talent.EXCESS_CHARGE) && curCharges >= maxCharges){
				int shieldToGive = Math.round(buffedLvl()*0.67f*Dungeon.hero.pointsInTalent(Talent.EXCESS_CHARGE));
				Buff.affect(Dungeon.hero, Barrier.class).setShield(shieldToGive);
				Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
			}
		}
		
		//transformation, Magic Recycling may keep the charge
		if (!(curUser == Dungeon.hero && com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.wandChargeSaved(this))
				&& !(curUser == Dungeon.hero && com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.preservesCharge())) { //rearranged, Charge Preservation
			curCharges -= cursed ? 1 : chargesPerCast() - com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.chargeDiscount(this, chargesPerCast()); //transformation, Marksman, Focused Casting, Devil Flame
		}

		com.shatteredpixel.shatteredpixeldungeon.actors.hero.SummoningHooks.fuelAfterZap(curUser, this); //summoning
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.LustrousHeroes.knowsWandOnZap(curUser)) levelKnown = true; //lustrous, the Mage sees a wand's level when zapping it
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.favoriteWorkCharge(this); //xun

		//remove magic charge at a higher priority, if we are benefiting from it are and not the
		//wand that just applied it
		WandOfMagicMissile.MagicCharge buff = curUser.buff(WandOfMagicMissile.MagicCharge.class);
		if (buff != null
				&& buff.wandJustApplied() != this
				&& buff.level() == buffedLvl()
				&& buffedLvl() > super.buffedLvl()){
			buff.detach();
		} else {
			ScrollEmpower empower = curUser.buff(ScrollEmpower.class);
			if (empower != null){
				empower.use();
			}
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.useMagicalEmpower(curUser); //rearranged
			com.shatteredpixel.shatteredpixeldungeon.FellowPD.useWandEmpower(curUser); //fellow
		}

		//If hero owns wand but it isn't in belongings it must be in the staff
		if (Dungeon.hero.hasTalent(Talent.EMPOWERED_STRIKE)
				&& charger != null && charger.target == Dungeon.hero
				&& !Dungeon.hero.belongings.contains(this)){

			Buff.prolong(Dungeon.hero, Talent.EmpoweredStrikeTracker.class, 10f);
		}

		if (Dungeon.hero.hasTalent(Talent.LINGERING_MAGIC)
				&& charger != null && charger.target == Dungeon.hero){

			Buff.prolong(Dungeon.hero, Talent.LingeringMagicTracker.class, 5f);
		}

		if (!Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.DIVINE_SENSE)){
			Buff.prolong(Dungeon.hero, DivineSense.DivineSenseTracker.class, Dungeon.hero.cooldown()+1);
		}

		// 10/20/30%
		if (!Dungeon.hero.heroClass.is(HeroClass.CLERIC)
				&& Dungeon.hero.hasTalent(Talent.CLEANSE)
				&& Random.Int(10) < Dungeon.hero.pointsInTalent(Talent.CLEANSE)){
			boolean removed = false;
			for (Buff b : Dungeon.hero.buffs()) {
				if (b.type == Buff.buffType.NEGATIVE
						&& !(b instanceof LostInventory)) {
					b.detach();
					removed = true;
				}
			}
			if (removed) new Flare( 6, 32 ).color(0xFF4CD2, true).show( Dungeon.hero.sprite, 2f );
		}

		com.shatteredpixel.shatteredpixeldungeon.TooCruel.wandUsed(curUser, this); //toocruel, Pandemonium
		Invisibility.dispel();
		updateQuickslot();

		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ClairvoyantHero.afterZap(curUser, this); //clairvoyant, the Channeller's overload
		com.shatteredpixel.shatteredpixeldungeon.FellowPD.onZap(curUser, level()); //fellow, the Magician's marks
		curUser.spendAndNext( com.shatteredpixel.shatteredpixeldungeon.FellowPD.zapTime(curUser, com.shatteredpixel.shatteredpixeldungeon.actors.hero.ClairvoyantHero.zapTime(curUser, TIME_TO_ZAP) / com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.plagueSpeed(curUser, 2)) ); //xun, Plague Eucharist //clairvoyant, Motivation //fellow, Quick Zap
	}
	
	@Override
	public Item random() {
		//+0: 66.67% (2/3)
		//+1: 26.67% (4/15)
		//+2: 6.67%  (1/15)
		int n = 0;
		if (Random.Int(3) == 0) {
			n++;
			if (Random.Int(5) == 0){
				n++;
			}
		}
		n = com.shatteredpixel.shatteredpixeldungeon.SinEffects.desireRoll(n); //Matt Edition, Sin of Desire
		n = com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero.rolledLevel(n); //pushpull, Effortless Control
		level(n);
		curCharges += n;
		
		//30% chance to be cursed
		if (Random.Float() < (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.I_HATE_MYSELF) ? 0.7f : 0.3f)) { //Matt Edition, I hate myself
			cursed = true;
		}

		return this;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (resinBonus == 0) return null;

		return new ItemSprite.Glowing(0xFFFFFF, 1f/(float)resinBonus);
	}

	@Override
	public int value() {
		int price = 75;
		if (cursed && cursedKnown) {
			price /= 2;
		}
		if (levelKnown) {
			if (level() > 0) {
				price *= (level() + 1);
			} else if (level() < 0) {
				price /= (1 - level());
			}
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}
	
	private static final String USES_LEFT_TO_ID     = "uses_left_to_id";
	private static final String AVAILABLE_USES      = "available_uses";
	private static final String CUR_CHARGES         = "curCharges";
	private static final String CUR_CHARGE_KNOWN    = "curChargeKnown";
	private static final String PARTIALCHARGE       = "partialCharge";
	private static final String CURSE_INFUSION_BONUS= "curse_infusion_bonus";
	private static final String RESIN_BONUS         = "resin_bonus";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (modify != null) bundle.put( "modify", modify ); //xun
		bundle.put( "mod_durability", modDurability );
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( CUR_CHARGES, curCharges );
		bundle.put( CUR_CHARGE_KNOWN, curChargeKnown );
		bundle.put( PARTIALCHARGE , partialCharge );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( RESIN_BONUS, resinBonus );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( "modify" )) modify = bundle.getEnum( "modify", Modification.class ); //xun
		modDurability = bundle.getInt( "mod_durability" );
		usesLeftToID = bundle.getFloat( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getFloat( AVAILABLE_USES );
		curseInfusionBonus = bundle.getBoolean(CURSE_INFUSION_BONUS);
		resinBonus = bundle.getInt(RESIN_BONUS);

		updateLevel();

		curCharges = bundle.getInt( CUR_CHARGES );
		curChargeKnown = bundle.getBoolean( CUR_CHARGE_KNOWN );
		partialCharge = bundle.getFloat( PARTIALCHARGE );
	}
	
	@Override
	public void reset() {
		super.reset();
		usesLeftToID = USES_TO_ID;
		availableUsesToID = USES_TO_ID/2f;
	}

	public int collisionProperties(int target){
		if (cursed)     return Ballistica.MAGIC_BOLT;
		else            return collisionProperties;
	}

	public static class PlaceHolder extends Wand {

		{
			image = ItemSpriteSheet.WAND_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			return item instanceof Wand;
		}

		@Override
		public void onZap(Ballistica attack) {}
		public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {}

		@Override
		public String info() {
			return "";
		}
	}
	
	//public for Tower PD's Gibberish spell, which zaps a random wand
	public static CellSelector.Listener zapper = new  CellSelector.Listener() {
		
		@Override
		public void onSelect( Integer target ) {

			if (curItem instanceof Wand) ((Wand) curItem).hideAimVisuals(); //toocruelold

			if (target != null) {
				
				//FIXME this safety check shouldn't be necessary
				//it would be better to eliminate the curItem static variable.
				final Wand curWand;
				if (curItem instanceof Wand) {
					curWand = (Wand) Wand.curItem;
				} else {
					return;
				}

				final Ballistica shot = new Ballistica( curUser.pos, target, curWand.collisionProperties(target));
				int cell = shot.collisionPos;
				
				if (target == curUser.pos || cell == curUser.pos) {
					if (target == curUser.pos && curUser.hasTalent(Talent.SHIELD_BATTERY)){

						if (curUser.buff(MagicImmune.class) != null){
							GLog.w( Messages.get(Wand.class, "no_magic") );
							return;
						}

						if (curWand.curCharges == 0){
							GLog.w( Messages.get(Wand.class, "fizzles") );
							return;
						}

						com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.magicalVent(curUser, target, false); //xun
						com.shatteredpixel.shatteredpixeldungeon.FellowPD.onZap(curUser, curWand.level()); //fellow, the Magician's marks
						float shield = curUser.HT * (0.04f*curWand.curCharges);
						if (curUser.pointsInTalent(Talent.SHIELD_BATTERY) == 2) shield *= 1.5f;
						Buff.affect(curUser, Barrier.class).setShield(Math.round(shield));
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.magicalCircle(curUser, curWand.curCharges); //rearranged
						curUser.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(Math.round(shield)), FloatingText.SHIELDING);
						curWand.curCharges = 0;
						curUser.sprite.operate(curUser.pos);
						Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
						ScrollOfRecharging.charge(curUser);
						updateQuickslot();
						curUser.spendAndNext(com.shatteredpixel.shatteredpixeldungeon.FellowPD.zapTime(curUser, Actor.TICK)); //fellow, Quick Zap
						return;
					}
					GLog.i( Messages.get(Wand.class, "self_target") );
					return;
				}

				curUser.sprite.zap(cell);

				//attempts to target the cell aimed at if something is there, otherwise targets the collision pos.
				if (Actor.findChar(target) != null)
					QuickSlotButton.target(Actor.findChar(target));
				else
					QuickSlotButton.target(Actor.findChar(cell));
				
				if (curWand.tryToZap(curUser, target)) {

					curUser.busy();
					com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.magicalVent(curUser, target, true); //xun

					//backup barrier logic
					//This triggers before the wand zap, mostly so the barrier helps vs skeletons
					if (curUser.hasTalent(Talent.BACKUP_BARRIER)
							&& curWand.curCharges == curWand.chargesPerCast()
							&& curWand.charger != null && curWand.charger.target == curUser){

						//regular. If hero owns wand but it isn't in belongings it must be in the staff
						if (curUser.heroClass.is(HeroClass.MAGE) && !curUser.belongings.contains(curWand)){
							//grants 3/5 shielding
							int shieldToGive = 1 + 2 * Dungeon.hero.pointsInTalent(Talent.BACKUP_BARRIER);
							Buff.affect(Dungeon.hero, Barrier.class).setShield(shieldToGive);
							Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);

						//metamorphed. Triggers if wand is highest level hero has
						} else if (!curUser.heroClass.is(HeroClass.MAGE)) {
							boolean highest = true;
							for (Item i : curUser.belongings.getAllItems(Wand.class)){
								if (i.level() > curWand.level()){
									highest = false;
								}
							}
							if (highest){
								//grants 3/5 shielding
								int shieldToGive = 1 + 2 * Dungeon.hero.pointsInTalent(Talent.BACKUP_BARRIER);
								Buff.affect(Dungeon.hero, Barrier.class).setShield(shieldToGive);
								Dungeon.hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
							}
						}
					}
					
					if (curWand.cursed){
						if (!curWand.cursedKnown){
							GLog.n(Messages.get(Wand.class, "curse_discover", curWand.name()));
						}
						CursedWand.cursedZap(curWand,
								curUser,
								new Ballistica(curUser.pos, target, Ballistica.MAGIC_BOLT),
								new Callback() {
									@Override
									public void call() {
										curWand.wandUsed();
									}
								});
					} else {
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onWandZap(curWand, shot.collisionPos); //transformation, Gas Spurt, Fire Ball, Out of Control Magic
						curWand.fx(shot, new Callback() {
							public void call() {
								com.shatteredpixel.shatteredpixeldungeon.DeisticPD.warlockZap = true; //deistic, warlock
								try { curWand.onZap(shot); } finally { com.shatteredpixel.shatteredpixeldungeon.DeisticPD.warlockZap = false; }
								if (Random.Float() < WondrousResin.extraCurseEffectChance()){
									WondrousResin.forcePositive = true;
									CursedWand.cursedZap(curWand,
											curUser,
											new Ballistica(curUser.pos, target, Ballistica.MAGIC_BOLT), new Callback() {
												@Override
												public void call() {
													WondrousResin.forcePositive = false;
													curWand.wandUsed();
												}
											});
								} else {
									curWand.wandUsed();
								}
							}
						});

					}
					curWand.cursedKnown = true;
					
				}
				
			}
		}
		
		@Override
		public String prompt() {
			return Messages.get(Wand.class, "prompt");
		}
	};
	
	public class Charger extends Buff {
		
		private static final float BASE_CHARGE_DELAY = 10f;
		private static final float SCALING_CHARGE_ADDITION = 40f;
		private static final float NORMAL_SCALE_FACTOR = 0.875f;

		private static final float CHARGE_BUFF_BONUS = 0.25f;

		float scalingFactor = NORMAL_SCALE_FACTOR;

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && Dungeon.hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}
		
		@Override
		public boolean act() {
			if (curCharges < maxCharges && target.buff(MagicImmune.class) == null
					&& com.shatteredpixel.shatteredpixeldungeon.actors.hero.SummoningHooks.wandCanRecharge(target) //summoning
					&& com.shatteredpixel.shatteredpixeldungeon.actors.hero.SatoriFlandre.wandRecharges(target)) //satori, Flandre's wands only charge with mana
				recharge();
			
			while (partialCharge >= 1 && curCharges < maxCharges) {
				partialCharge--;
				curCharges++;
				updateQuickslot();
			}
			
			if (curCharges == maxCharges){
				partialCharge = 0;
			}
			
			spend( TICK );
			
			return true;
		}

		private void recharge(){
			int missingCharges = maxCharges - curCharges;
			missingCharges = Math.max(0, missingCharges);

			//Experienced PD's Recharge Proficiency perk takes a quarter off the scaling part of the delay
			float scalingAddition = SCALING_CHARGE_ADDITION;
			if (Dungeon.hero != null && Dungeon.hero.perks.contains(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Perks.Perk.WAND_PRO)) {
				scalingAddition *= 0.75f;
			}
			float turnsToCharge = (float) (BASE_CHARGE_DELAY
					+ (scalingAddition * Math.pow(scalingFactor, missingCharges)));
			if (Wand.this.modify == Modification.STATIC_CHARGE) turnsToCharge /= 2f; //xun
			if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.toolWandMod(Modification.STATIC_CHARGE)) turnsToCharge /= 2f; //xun, Multi Modify
			turnsToCharge /= com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.cursedWandCharge(Wand.this); //xun, Cursed Power

			if (Regeneration.regenOn())
				partialCharge += (1f/turnsToCharge) * (target == Dungeon.hero ? com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.wandRechargeFactor() : 1f) * RingOfEnergy.wandChargeMultiplier(target)
						* com.shatteredpixel.shatteredpixeldungeon.items.helmets.Helmet.wandCharge(target)
						* (target == Dungeon.hero ? com.shatteredpixel.shatteredpixeldungeon.actors.hero.RearrangedRework.wandChargeMulti(1f) : 1f); //rearranged

			for (Recharging bonus : target.buffs(Recharging.class)){
				if (bonus != null && bonus.remainder() > 0f) {
					partialCharge += CHARGE_BUFF_BONUS * bonus.remainder();
				}
			}
		}
		
		public Wand wand(){
			return Wand.this;
		}

		public void gainCharge(float charge){
			if (curCharges < maxCharges) {
				partialCharge += charge;
				while (partialCharge >= 1f) {
					curCharges++;
					partialCharge--;
				}
				if (curCharges >= maxCharges){
					partialCharge = 0;
					curCharges = maxCharges;
				}
				updateQuickslot();
			}
		}

		private void setScaleFactor(float value){
			this.scalingFactor = value;
		}
	}

	//xun, Xun's PD's modifications, fitted by the Engineer with metal parts
	public enum Modification {
		STATIC_CHARGE,
		SPARROW,
		PRISM,
		REPEATING,
		DISINTEGRATING;

		public int partCost(){
			switch (this){
				case STATIC_CHARGE:
				case SPARROW:
				case PRISM:
				case REPEATING:      return 5;
				case DISINTEGRATING: return 10;
				default:             return 0;
			}
		}

		public int maxDurability(){
			switch (this){
				case PRISM:
				case REPEATING:
				case DISINTEGRATING:
				case STATIC_CHARGE:  return 15;
				case SPARROW:
				default:             return 25;
			}
		}

		public String title(){return Messages.get(Modification.class, toString());}
		public String desc() {return Messages.get(Modification.class, this + "_desc");}

		public boolean craftsman(){
			return this == REPEATING || this == DISINTEGRATING;
		}
	}

	public void decreaseModDurability(){
		if (Dungeon.hero.buff(ForceField.Field.class) == null
				|| Random.Int(4) >= Dungeon.hero.pointsInTalent(Talent.REPAIR_ABILITY))
			modDurability = Math.max(modDurability - 1, 0);
		if (modDurability <= 0) modify(null);
	}

	public void modify(Modification mod){
		boolean activeRepair = modify == mod && Dungeon.hero.hasTalent(Talent.ACTIVE_REPAIR);
		if (modify == Modification.DISINTEGRATING && mod != Modification.DISINTEGRATING) return;
		modify = mod;
		if (mod == null){
			modDurability = 0;
			GLog.n(Messages.get(this, "modify_break"));
			float chance = Dungeon.hero.pointsInTalent(Talent.PART_RECYCLING) / 2f;
			while (Random.Float() < chance){
				MetalPart part = new MetalPart();
				if (!part.collect()) Dungeon.level.drop(part, Dungeon.hero.pos).sprite.drop();
				chance --;
			}
			if (Dungeon.hero.pointsInTalent(Talent.KINETIC_FRAGMENT) >= 3){
				Buff.affect(Dungeon.hero, Recharging.class, 5);
				ScrollOfRecharging.charge(Dungeon.hero);
			}
		} else {
			if (!activeRepair)
				modDurability = 0;

			float duraToInc = mod.maxDurability() * (1 + 0.15f * Dungeon.hero.pointsInTalent(Talent.DURABLE_MODIFIES));
			if (Dungeon.hero.pointsInTalent(Talent.ACTIVE_REPAIR) >= 2 && activeRepair) duraToInc *= 1.2f;
			modDurability += Math.round(duraToInc);

			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			Transmuting.show(curUser, this, this);
			curUser.sprite.operate(curUser.pos);

			if (Dungeon.hero.pointsInTalent(Talent.ACTIVE_REPAIR) >= 3 && activeRepair){
				MetalPart part = new MetalPart();
				if (!part.collect()) Dungeon.level.drop(part, Dungeon.hero.pos).sprite.drop();
			}
		}
	}

	public Modification modify = null;
	public int modDurability = 0;

	//=== old API shims, see build/pipeline/shim-results.md
	@Deprecated //pre-1.2 mod code: Wand.processSoulMark(target, lvl, charges)
	public static void processSoulMark(Char target, int wandLevel, int chargesUsed){ wandProc( target, wandLevel, chargesUsed ); }

}
