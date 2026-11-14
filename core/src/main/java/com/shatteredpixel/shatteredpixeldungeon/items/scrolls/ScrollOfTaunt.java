package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class ScrollOfTaunt extends Scroll
{
	{
		icon = ItemSpriteSheet.Icons.SCROLL_CHALLENGE;
		image = ItemSpriteSheet.SCROLL_TIWAZ;
	}

	//outside the rune deck, so always known
	@Override
	public boolean isKnown()
	{
		return true;
	}

	@Override
	public void doRead()
	{
		taunt(false, false);
		readAnimation();
	}

	
	public void doShout()
	{
		taunt(true, false);
	}

	
	public void empoweredRead()
	{
		taunt(false, true);
		readAnimation();
	}

	private void taunt(boolean shouted, boolean empowered)
	{
		for(Mob m : Dungeon.level.mobs)
		{
			if(m.alignment != Char.Alignment.ALLY && (Dungeon.level.heroFOV[m.pos] || shouted))
			{
				//the mod's Taunted buff only marked the monster, its own Mob code did the hunting
				m.aggro(curUser);
				m.sprite.showStatus(CharSprite.NEGATIVE, "!!!");

				//Wake up any sleeping mobs that were affected
				m.beckon(m.pos);

				if(empowered)
					Buff.affect(m, Weakness.class);
			}
		}

		Sample.INSTANCE.play(Assets.Sounds.MIMIC);
		GLog.i(Messages.get(this, "taunt"));
	}
}
