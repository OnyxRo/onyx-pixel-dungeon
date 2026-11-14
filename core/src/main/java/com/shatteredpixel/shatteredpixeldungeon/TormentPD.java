package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Electroshock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ExperienceBelt;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.watabou.utils.Random;

//Torment PD's hooks into Shattered's own classes, one line each at the call site.
public class TormentPD {

	//Char.damage. In Torment, lightning (the wand, the shocking enchantment, the potential glyph and the
	//old lightning shaman, here the DM-100's bolt) leaves an electric shock behind one time in five.
	public static void onDamage(Char target, int dmg, Object src){
		if (ModsUnlock.locked() || dmg <= 0 || target == null || !target.isAlive()) return;
		if (src instanceof WandOfLightning || src instanceof Shocking || src instanceof Potential
				|| src instanceof DM100.LightningBolt){
			if (Random.Int(5) == 0) Buff.affect(target, Electroshock.class).set(Random.IntRange(4, 10));
		}
	}

	//Mob.die, the experience belt. Each level of the belt gives 20% more experience per kill
	//and lets monsters up to 2 levels further below the hero still give some.
	public static int killExp(int exp, int baseExp, int maxLvl){
		if (ModsUnlock.locked() || Dungeon.hero == null) return exp;
		ExperienceBelt.ExpObtain belt = Dungeon.hero.buff(ExperienceBelt.ExpObtain.class);
		if (belt == null) return exp;
		int lvl = belt.itemLevel() + 1;
		if (exp == 0 && baseExp > 0 && Dungeon.hero.lvl <= maxLvl + 2*lvl) exp = baseExp;
		exp = Math.round(exp * (1f + 0.2f*lvl));
		if (exp > 0) belt.obtain(exp);
		return exp;
	}
}
