package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuRootSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//One of the eight tentacles round Cthulhu. Nothing hurts these, and every hit on one says so with the sound of a parry
//(Onyx, 2026-12-27). A blow gets that from Char.attack, anything thrown at it or cast on it gets it here
public class CthulhuRoot extends CthulhuArm {

	{
		spriteClass = CthulhuRootSprite.class;
	}

	@Override
	protected boolean act() {
		spend( TICK );
		if (boss() == null) leave();
		return true;
	}

	@Override
	public void leave(){
		HP = 0;
		destroy();
		if (sprite != null) sprite.killAndErase();
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return true;
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!(src instanceof Item || src instanceof Char) || (src instanceof Char && ((Char) src).alignment == alignment)) return;
		if (sprite == null || sprite.parent == null) return;
		sprite.showStatus( CharSprite.POSITIVE, Messages.get( Char.class, "invulnerable" ) );
		Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1f, Random.Float( 0.96f, 1.05f ) );
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}
}
