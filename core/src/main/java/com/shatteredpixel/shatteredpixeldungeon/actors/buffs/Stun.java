package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

//pushpull, Pushpull PD's stun from the Heavy Gunner's water gun. Halves move speed (Char.speed) and makes attacks
//take half again as long (PusherHero.attackDelay). A flying target is grounded while it lasts, so a push can drop it
//into a chasm. The mod kept that in a Char field (canFlying), here the buff keeps it.
public class Stun extends FlavourBuff {

	{
		type = buffType.NEGATIVE;
		announced = true;
		actPriority = -1;
	}

	private boolean grounded = false;

	@Override
	public boolean attachTo( Char target ){
		if (super.attachTo(target)){
			if (target.flying){
				target.flying = false;
				grounded = true;
			}
			return true;
		}
		return false;
	}

	@Override
	public void detach() {
		if (grounded && target != null) target.flying = true;
		grounded = false;
		super.detach();
	}

	@Override
	public int icon() {
		return BuffIndicator.DAZE;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, 1f - visualcooldown() / 4f);
	}

	@Override
	public String desc() {
		return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "desc", dispTurns());
	}

	private static final String GROUNDED = "grounded";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle(bundle);
		bundle.put(GROUNDED, grounded);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle(bundle);
		grounded = bundle.getBoolean(GROUNDED);
	}
}
