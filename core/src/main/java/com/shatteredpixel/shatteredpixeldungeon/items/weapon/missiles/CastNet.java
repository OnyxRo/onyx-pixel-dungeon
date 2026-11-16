package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Tied;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class CastNet extends MissileWeapon {
	{
		image=ItemSpriteSheet.CAST_NET;
		tier=4;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//moonshine, the mod only tied on a throw. Ours is a missile weapon, so every hit ties
		Buff.affect(defender, Tied.class, Math.max(Random.Int((int)Tied.DURATION*(level()/2)), 2));
		return super.proc(attacker, defender, damage);
	}

	@Override
	public int min(int lvl) {
		return 0;
	}

	@Override
	public int max(int lvl) {
		return (int)(tier + tier*lvl*.75f);
	}
}
