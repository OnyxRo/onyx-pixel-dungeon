package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.pusher.ForgeTheAbyss;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AbyssCreationSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class AbyssCreation extends Mob{
    {
        spriteClass= AbyssCreationSprite.class;
        HP = HT = 60;

        defenseSkill = 1;//越高闪避能力越强

        maxLvl = 30;
        properties.add(Property.INORGANIC);
        properties.add(Property.LARGE);

        WANDERING = new AbyssCreation.Wandering();
        HUNTING = new AbyssCreation.Hunting();
    }
    private int defense=5;//防御
    private boolean fixed_damage=false;
    private final String DEFENSE="defense";
    @Override
    public int damageRoll() {
        return Random.NormalIntRange( 20,35);
    }//伤害天花板是30-40


    @Override
    public int attackSkill( Char target ) {
        return 20;
    }//蝙蝠
    public void setDefense(int num){
        if (num != 5 && num != 12 && num != 19 && num != 25) {
            return;
        }
        defense=num;
    }
    private int getDefense(){
        int lase_defense=defense;
        if(Dungeon.hero.hasTalent(Talent.MYSTIC_BYPASS_ARMOR)){
            int point=Dungeon.hero.pointsInTalent(Talent.MYSTIC_BYPASS_ARMOR);
            lase_defense= (int)(defense*(1-0.15*point));
        }

        if(Dungeon.hero.hasTalent(Talent.KINDRED_STRIKE)){
            int point=Dungeon.hero.pointsInTalent(Talent.KINDRED_STRIKE);
                lase_defense-=point;
        }
        return lase_defense;
    }
    @Override
    public int drRoll() {
        return super.drRoll() + getDefense();
    }//防御天花板是0-18

    @Override
    public String description() {
        return Messages.get(this, "desc",getDefense());
    }

    @Override
    public void damage(int dmg, Object src) {
        if(Dungeon.hero.hasTalent(Talent.KINDRED_STRIKE)){
            fixed_damage=true;
            int point=Dungeon.hero.pointsInTalent(Talent.KINDRED_STRIKE);
            super.damage(point*2,Dungeon.hero);
            fixed_damage=false;//造成伤害时不会存档，所以不用存储这个变量
        }
        super.damage(dmg, src);
    }

    //传送
    private int selfTeleCooldown = 0; // 漫游/主动传送的冷却（复用石魔像的“自身传送”冷却）
    private int enemyTeleCooldown = 0; // todo：可以考虑增加连续追踪
    private boolean teleporting = false; // 传送中状态标记（必留）

    private int teleTarget=-1;
    private static final String TELEPORTING = "teleporting";
    private static final String SELF_COOLDOWN = "self_cooldown";
    private static final String ENEMY_COOLDOWN = "enemy_cooldown";

    private static final String TELETARGET_STR="teleTarget_str";

    private boolean canTele(int targetPos) {
        mandatoryTeleportation();//永恒狩猎的强制传送
        if (selfTeleCooldown > 0) return false; // 用自身传送冷却控制频率
        // 构建“以目标位置（玩家附近）为中心”的可达地图，检查自己能否传过去（非实心地形可通行）
        int limit=10;
        ForgeTheAbyss.EternalHunt buff=this.buff(ForgeTheAbyss.EternalHunt.class);
        if(buff!=null){
            int lvl=buff.getLvl();
            limit+=lvl*10;
        }
        PathFinder.buildDistanceMap(targetPos, BArray.not(Dungeon.level.solid, null), limit); // todo：修正
        return PathFinder.distance[pos] != Integer.MAX_VALUE;
    }
    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(TELEPORTING, teleporting);
        bundle.put(SELF_COOLDOWN, selfTeleCooldown);
        bundle.put(ENEMY_COOLDOWN, enemyTeleCooldown);
        bundle.put(TELETARGET_STR,teleTarget);
        bundle.put(DEFENSE,defense);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        teleporting = bundle.getBoolean( TELEPORTING );
        selfTeleCooldown = bundle.getInt( SELF_COOLDOWN );
        enemyTeleCooldown = bundle.getInt( ENEMY_COOLDOWN );
        teleTarget=bundle.getInt(TELETARGET_STR);
        defense=bundle.getInt(DEFENSE);
    }

    @Override
    protected boolean act() {
        if(mandatoryTeleportation()){
            return true;//完成行动——强制传送
        }

        selfTeleCooldown--; // 冷却每回合递减
        enemyTeleCooldown--; // 用不到可删除
        if (teleporting) {
            ((AbyssCreationSprite)sprite).teleParticles(false);
            // 校验目标位置：空的开阔地才传送
            if (teleTarget!=-1&&Actor.findChar(teleTarget) == null && Dungeon.level.openSpace[teleTarget]) {
                ScrollOfTeleportation.appear(this, teleTarget); // 自己传送到目标位置
                teleTarget=-1;
                selfTeleCooldown = 30; // 重置冷却（可调整时长）
            } else {
                target = Dungeon.level.randomDestination(this); // 位置不可用则随机目标
            }
            teleporting = false;
            spend(TICK);
            return true;
        }
        return super.act();
    }

    private boolean mandatoryTeleportation(){
        // 核心：检测永恒狩猎buff + 玩家存活，按“传送最大范围”判断是否触发
        ForgeTheAbyss.EternalHunt eternalHunt = this.buff(ForgeTheAbyss.EternalHunt.class);
        Hero hero = Dungeon.hero;
        if (eternalHunt != null && hero != null && hero.isAlive()) {
            // 1. 强制锁定玩家为目标（不受父类干扰）
            this.enemy = hero;

            // 2. 计算当前传送最大范围（和 canTele() 保持一致：基础10格 + buff等级×10）
            int teleportMaxRange = 10;
            teleportMaxRange += eternalHunt.getLvl() * 10;
            if(eternalHunt.getLvl()>=3) teleportMaxRange=Integer.MAX_VALUE;

            // 3. 判断条件：冷却结束 + 未在传送中 + 玩家在传送最大范围内
            if (selfTeleCooldown <= 0 && !teleporting
                    && Dungeon.level.distance(this.pos, enemy.pos) <= teleportMaxRange) {

                int targetPos = findPlayerNearbyPos();
                if (targetPos != -1) {
                    /// 这个传送不需要更新状态
                    teleTarget = targetPos;
                    ((AbyssCreationSprite) sprite).teleParticles(true);
                    ScrollOfTeleportation.appear(this, teleTarget);
                    teleTarget=-1;
                    selfTeleCooldown = 30;
                    spend(2f);
                    return true;
                }
            }
        }
        return false;
    }
    private class Wandering extends Mob.Wandering {
        @Override
        protected boolean continueWandering() {
            enemySeen = false; // 漫游时没看到玩家
            int oldPos = pos;
            // 有目标（随机目的地）且能靠近，就移动
            if (target != -1 && getCloser(target)) {
                spend(1 / speed());
                return moveSprite(oldPos, pos);
            }
            // 卡地形时瞬移（非BOSS层、有目标、冷却结束）
            else if (!Dungeon.bossLevel() && target != -1 && target != pos && selfTeleCooldown <= 0) {
                ((AbyssCreationSprite)sprite).teleParticles(true); // 传送前动画
                teleporting = true;
                spend(2*TICK); // 传送前消耗时间（可调整）
            }
            // 无目标则随机目的地
            else {
                target = randomDestination();
                spend(TICK);
            }
            return true;
        }
    }
    private class Hunting extends Mob.Hunting {
        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            // 1. 先执行父类基础逻辑（比如更新敌人位置、判断是否在攻击范围）
            boolean parentAct = super.act(enemyInFOV,justAlerted);
            if (!parentAct) return false;

            // 2. 核心：看到玩家（enemy存在且可见），尝试主动传送到玩家附近
            if (enemy != null && enemySeen) {
                int targetPos = findPlayerNearbyPos();
                // 3. 满足条件：冷却结束 + 能传送到目标位置 + 不在攻击范围内（没必要传送）
                if (targetPos>0&&selfTeleCooldown <= 0 && canTele(targetPos) && distance(enemy) > 2) {
                    ((AbyssCreationSprite) sprite).teleParticles(true); // 传送前动画
                    teleporting = true; // 标记传送中，触发act()中的实际瞬移
                    spend(2 * TICK); // 传送消耗时间（可调整）
                    teleTarget=targetPos;
                    return true; // 暂停当前行动，等待传送完成
                }
            }

            return true;
        }

    }
    public int findPlayerNearbyPos() {
        // 遍历玩家周围8格
        for (int i : PathFinder.NEIGHBOURS8) {
            int pos = enemy.pos + i;
            // 条件：可通行 + 无其他生物 + 是开阔地
            if (Dungeon.level.passable[pos] && Actor.findChar(pos) == null && Dungeon.level.openSpace[pos]) {
                return pos; // 找到第一个合法位置就返回
            }
        }
        //无法传送就不传送了
        return -1;
    }
}
