package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArmSprite;
import com.watabou.utils.Bundle;

//One of Cthulhu's tentacles that burst up through the floor and stayed. Hitting these is how he is hurt, one hit goes
//straight through to him wherever he is in the fight, and it sinks into the void it came out of.
public class CthulhuArm extends Mob {

	{
		spriteClass = CthulhuArmSprite.class;

		HP = HT = 1;
		defenseSkill = 0;
		EXP = 0;
		maxLvl = -999;
		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.DEMONIC);
		properties.add(Property.MINIBOSS);
	}

	//how long one stays that holds something of the hero's (CthulhuThief)
	public static final int HOLDING = 9;

	//turns it has stood here
	private int age = 0;
	private boolean holding = false;

	public CthulhuArm holding(){
		holding = true;
		return this;
	}

	public boolean isHolding(){ return holding; }
	public int age(){ return age; }

	/** The item in its grip, or null. Read by its sprite. */
	public Item held(){
		Cthulhu b = holding ? boss() : null;
		return b == null ? null : b.thief().held();
	}

	@Override
	public String description() {
		Item i = held();
		return i == null ? super.description() : Messages.get( this, "desc_holding", i.name() );
	}

	protected Cthulhu boss(){
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof Cthulhu && m.isAlive()) return (Cthulhu) m;
		return null;
	}

	@Override
	protected boolean act() {
		spend( TICK );
		age++;
		if (boss() == null || (holding && (age > HOLDING || held() == null))) retreat();
		return true;
	}

	/** It goes back down by itself. */
	public void retreat(){
		Cthulhu b = boss();
		leave();
		if (b != null) b.armGone( this );
	}

	/** Takes it off the floor. */
	public void leave(){
		HP = 0;
		destroy();
		if (sprite instanceof CthulhuArmSprite) ((CthulhuArmSprite) sprite).leave();
		else if (sprite != null) sprite.killAndErase();
	}

	@Override
	public void damage( int dmg, Object src ) {
		//his own horde does not count
		if (!isAlive() || (src instanceof Char && ((Char) src).alignment == alignment)) return;
		Cthulhu b = boss();
		HP = 0;
		destroy();
		if (sprite != null) sprite.die();
		if (b != null) b.armStruck( this, dmg, src );
	}

	@Override
	public void beckon( int cell ) {
		//it is not going anywhere
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String AGE = "age";
	private static final String HELD = "holding";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( AGE, age );
		bundle.put( HELD, holding );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//one from before 2026-12-27, still caught in the floor after a slam, counts as one that has stood here a while
		age = bundle.contains( AGE ) ? bundle.getInt( AGE ) : HOLDING;
		holding = bundle.getBoolean( HELD );
	}
}
