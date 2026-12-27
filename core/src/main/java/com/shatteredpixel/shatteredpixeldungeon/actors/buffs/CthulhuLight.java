package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Cthulhu's light on somebody invisible. It stays for as long as the light does and ends with it
public abstract class CthulhuLight extends Buff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	protected abstract int light();
	protected abstract void tint( Image icon );

	@Override
	public boolean act() {
		if (Cthulhu.lightOn( target ) != light()) detach();
		else spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.MIND_VISION;
	}

	@Override
	public void tintIcon( Image icon ) {
		tint( icon );
	}

	/** The red light. He and his tentacles see them, his monsters do not. */
	public static class Seen extends CthulhuLight {
		@Override
		protected int light(){ return Cthulhu.RED; }
		@Override
		protected void tint( Image icon ){ icon.hardlight( 1f, 0.3f, 0.2f ); }
	}

	/** The purple light. Everybody sees them. */
	public static class Revealed extends CthulhuLight {
		@Override
		protected int light(){ return Cthulhu.PURPLE; }
		@Override
		protected void tint( Image icon ){ icon.hardlight( 0.75f, 0.35f, 1f ); }
	}
}
