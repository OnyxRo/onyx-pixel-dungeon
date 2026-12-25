package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArmSprite;
import com.watabou.utils.Bundle;

//The tip of one of Cthulhu's floor tentacles, caught in the floor after a slam that hit nobody. It is the soft spot of
//the whole fight, one hit on it hurts him wherever he is in it. It works itself free after a few turns.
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

	public static final int CAUGHT = 3;

	//which of the eight tentacles this is
	private int arm = -1;
	private int left = CAUGHT;
	//this one holds something of the hero's (CthulhuThief) and lies there longer
	public static final int HOLDING = 9;

	public CthulhuArm(){
		super();
	}

	public CthulhuArm( int arm ){
		this();
		this.arm = arm;
	}

	public int arm(){
		return arm;
	}

	public CthulhuArm holding(){
		left = HOLDING;
		return this;
	}

	/** The item in its grip, or null. Read by its sprite. */
	public com.shatteredpixel.shatteredpixeldungeon.items.Item held(){
		Cthulhu b = boss();
		return b != null && b.thief().arm() == arm ? b.thief().held() : null;
	}

	@Override
	public String description() {
		com.shatteredpixel.shatteredpixeldungeon.items.Item i = held();
		return i == null ? super.description() : com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( this, "desc_holding", i.name() );
	}

	private Cthulhu boss(){
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof Cthulhu && m.isAlive()) return (Cthulhu) m;
		return null;
	}

	@Override
	protected boolean act() {
		spend( TICK );
		if (left-- <= 0 || boss() == null) free();
		return true;
	}

	private void free(){
		Cthulhu b = boss();
		if (b != null) b.armFree( arm );
		leave();
	}

	/** Takes it off the floor. */
	public void leave(){
		HP = 0;
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public void damage( int dmg, Object src ) {
		//his own horde does not count
		if (!isAlive() || (src instanceof Char && ((Char) src).alignment == alignment)) return;
		Cthulhu b = boss();
		leave();
		if (b != null) b.armStruck( arm, dmg, src );
	}

	@Override
	public void beckon( int cell ) {
		//it is not going anywhere
	}

	@Override
	public boolean reset() {
		return true;
	}

	private static final String ARM = "arm";
	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ARM, arm );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		arm = bundle.getInt( ARM );
		left = bundle.getInt( LEFT );
	}
}
