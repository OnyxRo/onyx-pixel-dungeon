package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class A_New_LifeStaff extends Wand{
    {
        image= ItemSpriteSheet.A_New_LifeStaff;

        collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID;
    }
    @Override
    public String statsDesc() {
        if (levelKnown)
            return Messages.get(this, "stats_desc", 1+3*buffedLvl());
        else
            return Messages.get(this, "stats_desc", 1);
    }
    @Override
    public void onZap(Ballistica attack) {//释放逻辑
        Char target=Char.findChar(attack.collisionPos);
        if(target instanceof Mob){
            int current_hp=Dungeon.hero.HP;
            int add_hp=1+buffedLvl()*3;
            if(current_hp+add_hp>=Dungeon.hero.HT){
                Dungeon.hero.HP=Dungeon.hero.HT;
            }
            else{
                Dungeon.hero.HP+=add_hp;
            }
        }
    }

    @Override
    public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {//战斗法师触发
        if (defender instanceof Mob) {
            // 用具体子类 Barrier 替代抽象类 ShieldBuff
            Barrier shieldBuff = Buff.affect(attacker, Barrier.class);
            int addShield = Math.round(defender.HT*0.2f);//
            shieldBuff.incShield(addShield);

            // 可选：添加视觉反馈，让效果更明显
            //attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, String.valueOf(addShield), "shield");
        }
    }

    @Override
    public String upgradeStat1(int level) {
        return Integer.toString(1+3*level);
    }

    @Override
    protected void wandProc(Char target, int chargesUsed) {//元素风暴效果
        super.wandProc(target, chargesUsed);
    }

    @Override
    public Item random() {
        int n=1;
        //+1 30%
        //+2 50%
        //+3 %18
        //+4 %2
        int random_value=Random.Int(100);
        if(random_value<2){
            n=4;
        } else if (random_value<2+18) {
            n=3;
        } else if (random_value<2+18+50) {
            n=2;
        }
        else{
            n=1;
        }
        //Onyx: the mod's Pusher hero talent hook here is left out with the hero class
        n = com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero.rolledLevel(n); //pushpull, Effortless Control
        level(n);
        curCharges+=n;

        //cursed
        if(Random.Float(1)<0.5f){
            cursed=true;
        }

        return this;
    }

    @Override
    public Item upgrade() {
        //Onyx: the mod's version skipped the level up, keep it and only make curses harder to lift (one in five)
        boolean wasCursed = cursed;
        super.upgrade();
        cursed = wasCursed && Random.Float(1) >= 0.2f;
        return this;
    }
}
