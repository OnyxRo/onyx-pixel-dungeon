package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.A_New_InstantHeal;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.A_New_Prayer;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AdrenalineSurge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class A_New_sword extends MeleeWeapon{
    {
        tier=1;
        image= ItemSpriteSheet.A_New_DesperateThreeBlades;

    }

    @Override
    public String name() {
        return Messages.get(this,"name");
    }

    // 如果需要物品描述，也需要添加这个方法
    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }

    //覆写最低伤害
    @Override
    public int min(int lvl) {
        return 100;
    }
    //覆写最高伤害

    @Override
    public int max(int lvl) {
        return 200;
    }

    //覆写武器原有效果
    @Override
    public int proc(Char attacker, Char defender, int damage) {
        damage=super.proc(attacker,defender,damage);//保存武器的原有效果

        Buff.affect(attacker, A_New_Prayer.class,2f);//对象，效果，持续时间
        //Buff.affect(attacker,Adrenaline.class,2f);

        //
        Buff.affect(attacker,A_New_InstantHeal.class);//自己加的瞬间治疗

        return damage;
    }
}
