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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.HashSet;

public class Buff extends Actor {
	
	public Char target;

	//whether this buff was already extended by the mnemonic prayer spell
	public boolean mnemonicExtended = false;

	{
		actPriority = BUFF_PRIO; //low priority, towards the end of a turn
	}

	//determines how the buff is announced when it is shown.
	public enum buffType {POSITIVE, NEGATIVE, NEUTRAL}
	public buffType type = buffType.NEUTRAL;
	
	//whether or not the buff announces its name
	public boolean announced = false;

	//whether a buff should persist through revive effects or similar (e.g. transmogrify)
	public boolean revivePersists = false;

	//summoning, Summoning PD marks how bad a debuff is and which effects elementals resist
	public enum buffSeverity {NOTHING, HARMFUL, DAMAGING}
	public buffSeverity severity = buffSeverity.NOTHING;
	public static final java.util.HashSet<Class> ELEMENT_RESISTS = new java.util.HashSet<>(java.util.Arrays.asList(
			Burning.class, Charm.class, Chill.class, Frost.class, Ooze.class, Paralysis.class, Poison.class,
			Corrosion.class, Weakness.class, FrostBurn.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap.class,
			com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap.class,
			com.shatteredpixel.shatteredpixeldungeon.items.bombs.ArcaneBomb.class));
	
	protected HashSet<Class> resistances = new HashSet<>();
	
	public HashSet<Class> resistances() {
		return new HashSet<>(resistances);
	}
	
	protected HashSet<Class> immunities = new HashSet<>();
	
	public HashSet<Class> immunities() {
		return new HashSet<>(immunities);
	}
	
	public boolean attachTo( Char target ) {

		if (target.isImmune( getClass() )) {
			return false;
		}

		//greedy, nothing good sticks while the hard Dwarf King's prohibition is on
		if (com.shatteredpixel.shatteredpixeldungeon.custom.buffs.PositiveBuffProhibition.blocks(target, this)) {
			return false;
		}

		this.target = target;

		if (target.add( this )){
			if (target.sprite != null) fx( true );
			return true;
		} else {
			this.target = null;
			return false;
		}
	}
	
	public void detach() {
		boolean removed = target.remove( this ); //xun
		if (removed && target.sprite != null) fx( false );
		if (removed) com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.onBuffDetached(this); //xun, the Wraith gains a buff when a debuff wears off
	}
	
	@Override
	public boolean act() {
		diactivate();
		return true;
	}
	
	public int icon() {
		return BuffIndicator.NONE;
	}

	//some buffs may want to tint the base texture color of their icon
	public void tintIcon( Image icon ){
		//do nothing by default
	}

	//percent (0-1) to fade out out the buff icon, usually if buff is expiring
	public float iconFadePercent(){
		return 0;
	}

	//text to display on large buff icons in the desktop UI
	public String iconTextDisplay(){
		return "";
	}

	//visual effect usually attached to the sprite of the character the buff is attacked to
	public void fx(boolean on) {
		//do nothing by default
	}

	public String heroMessage(){
		String msg = Messages.get(this, "heromsg");
		if (msg.isEmpty()) {
			return null;
		} else {
			return msg;
		}
	}

	public String name() {
		return Messages.get(this, "name");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	//to handle the common case of showing how many turns are remaining in a buff description.
	protected String dispTurns(float input){
		return Messages.decimalFormat("#.##", input);
	}

	//buffs act after the hero, so it is often useful to use cooldown+1 when display buff time remaining
	public float visualcooldown(){
		return cooldown()+1f;
	}

	private static final String MNEMONIC_EXTENDED    = "mnemonic_extended";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (mnemonicExtended) bundle.put(MNEMONIC_EXTENDED, mnemonicExtended);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(MNEMONIC_EXTENDED)) {
			mnemonicExtended = bundle.getBoolean(MNEMONIC_EXTENDED);
		}
	}

	//creates a fresh instance of the buff and attaches that, this allows duplication.
	public static<T extends Buff> T append( Char target, Class<T> buffClass ) {
		T buff = Reflection.newInstance(buffClass);
		buff.attachTo( target );
		return buff;
	}

	public static<T extends FlavourBuff> T append( Char target, Class<T> buffClass, float duration ) {
		T buff = append( target, buffClass );
		buff.spend( duration * target.resist(buffClass) );
		return buff;
	}

	//Transformation PD. Extends an active buff by a number of turns without letting it pass the buff's own DURATION.
	public static<T extends FlavourBuff> T extend( Char target, Class<T> buffClass, float duration ) {
		float staticDuration;
		try {
			staticDuration = buffClass.getField("DURATION").getFloat(null);
		} catch (Exception e) {
			staticDuration = Float.MAX_VALUE;
		}
		return extend(target, buffClass, duration, staticDuration);
	}

	public static<T extends FlavourBuff> T extend( Char target, Class<T> buffClass, float duration, float maxDuration ) {
		if (target.buff(Virtue.Fearless.class) != null && buffClass == Panic.class) return null;
		T buff = affect( target, buffClass );
		duration = Math.min(duration, maxDuration - buff.cooldown());
		duration = BronzeWatch.adjustDuration(target, duration);
		buff.spend( duration * target.resist(buffClass) );
		return buff;
	}

	//same as append, but prevents duplication.
	public static<T extends Buff> T affect( Char target, Class<T> buffClass ) {
		T buff = target.buff( buffClass );
		if (buff != null) {
			return buff;
		} else {
			return append( target, buffClass );
		}
	}
	
	public static<T extends FlavourBuff> T affect( Char target, Class<T> buffClass, float duration ) {
		T buff = affect( target, buffClass );
		buff.spend( duration * target.resist(buffClass) * com.shatteredpixel.shatteredpixeldungeon.DeisticPD.durationScale(target) ); //deistic, warlock
		return buff;
	}

	//postpones an already active buff, or creates & attaches a new buff and delays that.
	public static<T extends FlavourBuff> T prolong( Char target, Class<T> buffClass, float duration ) {
		T buff = affect( target, buffClass );
		buff.postpone( duration * target.resist(buffClass) * com.shatteredpixel.shatteredpixeldungeon.DeisticPD.durationScale(target) ); //deistic, warlock
		return buff;
	}

	public static<T extends CounterBuff> T count( Char target, Class<T> buffclass, float count ) {
		T buff = affect( target, buffclass );
		buff.countUp( count );
		return buff;
	}
	
	public static void detach( Char target, Class<? extends Buff> cl ) {
		for ( Buff b : target.buffs( cl )){
			b.detach();
		}
	}

	//Buffs which declare their total incoming damage over time (even an average)
	// This is used in health bar visuals to show total incoming damage
	public interface DOTbuff {
		int totalIncomingDMG();
	}

	//greedy, cuts a buff's remaining time by a share of it. Greedy PD's reagent of first aid eases
	//weakness with this. spend() is protected in Actor, so it has to live inside a buff class.
	public static void reduce(Char target, Class<? extends Buff> buffClass, float reduce) {
		Buff buff = target.buff(buffClass);
		if (buff != null) {
			float remainingTime = buff.visualcooldown();
			buff.spend(-reduce * remainingTime * target.resist(buffClass));
		}
	}

	//rearranged, a harmful buff that is not an ally effect or lost inventory
	public static boolean isDebuff(Buff b) {
		return b.type == buffType.NEGATIVE
				&& !(b instanceof AllyBuff)
				&& !(b instanceof LostInventory);
	}
}
