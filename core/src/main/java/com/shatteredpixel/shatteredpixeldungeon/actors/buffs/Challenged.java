package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class Challenged extends FlavourBuff
{
	public static float DURATION = 10f;

	{
		type = buffType.NEGATIVE;
	}

	@Override
	public boolean attachTo(Char target)
	{
		return super.attachTo(target);
	}

	@Override
	public int icon()
	{
		return BuffIndicator.AMOK;
	}

	@Override
	public void tintIcon(Image icon)
	{
		icon.hardlight(0.95f, 0.75f, 0.5f);
	}

	@Override
	public String toString()
	{
		return Messages.get(this, "name");
	}

	@Override
	public String desc()
	{
		return Messages.get(this, "desc", dispTurns());
	}
}
