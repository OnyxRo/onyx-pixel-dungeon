package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class A_New_BloodvenomDartblade extends MissileWeapon{
    {
        image= ItemSpriteSheet.A_New_BloodvenomDartblade;
        hitSound = Assets.Sounds.HIT_STAB;
        hitSoundPitch = 1.1f;

        tier=1;
    }

    @Override
    public int min(int lvl) {
        return 0;
    }

    @Override
    public int max(int lvl) {
        return 1;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        //流血效果
        Bleeding bleeding= Buff.affect(defender,Bleeding.class);
        bleeding.set(1f);
        //中毒效果(延迟添加)
        Actor.add(new Actor() {
            {
                actPriority=VFX_PRIO;
                spend(2);
            }
            @Override
            protected boolean act() {
                // 检查目标是否仍然存活且在视野内
                if (defender.isAlive()) {
                    Buff.affect(defender, Poison.class).set(3);
                    defender.sprite.burst(0x00FF00, 5); // 绿色粒子效果
                }
                // 移除这个临时actor
                Actor.remove(this);
                return true;
            }
        });
        return super.proc(attacker, defender, damage);
    }


}
