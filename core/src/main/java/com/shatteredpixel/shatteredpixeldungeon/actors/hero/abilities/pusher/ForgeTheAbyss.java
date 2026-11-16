package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.pusher;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AbyssCreation;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;

public class ForgeTheAbyss extends ArmorAbility {
/// 持续追踪由怪物的ai决定
/// 暂时不写跨楼层追击，本层存在深渊造物时，不可以继续召唤深渊，并且会将深渊造物传送过来（可以传送的话）
    {
        baseChargeUse=60f;
    }
    private Mob mob;

    public Boolean hasMob=false;//todo：跨楼层追逐的时候或许有用
    private int mobDepth=0;
    private String hasMob_str="hasMob_str";
    private String mobDepth_str="mobDepth_str";


    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }
    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        if(target==null){
            return;

        }
        //攻击范围
        if(!attackProc(target)){
            GLog.p(Messages.get(this,"can_not_reach"));
            return;
        }
        //修正状态
        recoveryDetection();

        if(!hasMob){//首次创建
            int serene_summons=0;
            if(Dungeon.hero.hasTalent(Talent.SERENE_SUMMONS)){
                serene_summons=Dungeon.hero.pointsInTalent(Talent.SERENE_SUMMONS);
            }
            boolean canForge=Dungeon.level.passable[target]&&(Dungeon.level.map[target]==Terrain.EMPTY||Dungeon.level.map[target]==Terrain.EMPTY_SP||Dungeon.level.map[target]==Terrain.EMPTY_DECO
            ||(serene_summons >= 2 && (Dungeon.level.map[target] == Terrain.GRASS||Dungeon.level.map[target] == Terrain.HIGH_GRASS||Dungeon.level.map[target] == Terrain.FURROWED_GRASS)))
            ||(serene_summons>=4&&Dungeon.level.map[target] == Terrain.WATER);
            if(canForge){
                Level.set(target, Terrain.CHASM);//todo:添加粒子效果

                //召唤

                if(serene_summons==0&&invokeAbyssCreation(target)){
                    recoveryDetection();//读取mob
                    randomDefense((AbyssCreation) mob);
                } else if (serene_summons!=0) {
                    int p=15*serene_summons;
                    //pushpull, the mod rolled Random.Int(1) > p, which never summoned. Its text says each point lowers the chance by 15%
                    if(Random.Int(100)>=p&&invokeAbyssCreation(target)){
                        recoveryDetection();//读取mob
                        randomDefense((AbyssCreation) mob);
                    }
                }

                GameScene.updateMap(target);
                armor.charge -= chargeUse( hero );//更新能量的显示
                Dungeon.hero.spend(1f);
                Dungeon.hero.next();
            }
            else {
                GLog.w(Messages.get(this,"can_not_forge"));
            }
        }
        else if(target!=null){
            EternalHunt buff=mob.buff(EternalHunt.class);
            if(buff==null){
                buff=Buff.affect(mob,EternalHunt.class);
            }
            else {
                buff.addLvl();
            }
            GLog.p(Messages.get(this,String.format(Locale.ROOT, "mask_%d", buff.getLvl())));//切换文本描述
        }
    }
    private void randomDefense(AbyssCreation mob){
        int depth=Dungeon.depth;
        int defense;

        if(depth>25&&depth<=0){
            return;
        }

        if(depth%5==0){
            defense=25;
        } else if (depth>20) {
            int p=depth*10-190;
            if(Random.Int(100)<p){
                defense=25;
            }
            else {
                p=depth*10-160;
                if(Random.Int(100)<p){
                    defense=19;
                }
                else {
                    defense=12;
                }
            }
        }
        else {
            int p=depth*3-3;
            if(Random.Int(100)<p){
                defense=19;
            } else {
                p=4*depth+16;
                if(Random.Int(100)<p){
                    defense=12;
                }
                else {
                    defense=5;
                }
            }
        }
        mob.setDefense(defense);
    }
    private boolean attackProc(int target){
        Hero hero=Dungeon.hero;
        for(int i:PathFinder.NEIGHBOURS8){
            if(hero.pos+i==target){
                return true;
            }
        }
        return false;
    }
    private void recoveryDetection(){
        for (Mob _mob : Dungeon.level.mobs) {
            if (_mob instanceof AbyssCreation) {
                if(_mob.isAlive()){
                    hasMob=true;
                    mob=_mob;//必须是本层的
                    return;
                }
            }
        }
        hasMob=false;//其他情况均代表怪物在本层不存在
    }
    private boolean invokeAbyssCreation(int targetCell){
        Mob mob=new AbyssCreation();
        //优先判断用哪个召唤
        int pos= neigh8AndRandom(targetCell);
        if (pos==-1) {

            return invokeAbyssCreation(mob);
        }

        mob.pos=pos;
        GameScene.add(mob);
        hasMob=true;
        mobDepth=Dungeon.depth;
        return true;
    }

    //备用召唤
    private boolean invokeAbyssCreation(Mob mob){
        int pos=randomRoomCell();
        if(pos!=-1){
            mob.pos=pos;
            GameScene.add(mob);
            hasMob=true;
            mobDepth=Dungeon.depth;
            return true;
        }
        return false;
    }

    private int randomRoomCell(){//返回随机房间的位置
        Level level=Dungeon.level;
        if(level instanceof RegularLevel){//常规房间
            ArrayList<Room> allRooms = ((RegularLevel) level).rooms();
            if(allRooms==null||allRooms.isEmpty()){
                return -1;
            }
            for(int i = 0; i<4; i++){//尝试4次
                if (allRooms.isEmpty()) {
                    break;
                }
                int randomIndex=Random.Int(allRooms.size());
                Room randomRoom = allRooms.get(randomIndex);
                allRooms.remove(randomIndex);
                int pos=randomRoomCell(randomRoom);
                if(pos!=-1){
                    return pos;
                }
            }
            GLog.w(Messages.get(this,"easter_egg"));
        }

        return -1;
    }
    private int randomRoomCell(Room room){
        Point point=room.center();
        int center=point.x+point.y*Dungeon.level.width();
        for(int i=0;i<3;i+=1){//尝试3次随机偏移,检查24格
            int pos=neigh8AndRandom(center+i*2);
            if(pos!=-1){
                return pos;
            }
        }
        return -1;
    }
    //不一定要在房间内召唤，只要召唤出来就好了。
    //因为怪物会有追踪玩家的代码。
    private int neigh8AndRandom(int cell){
        ArrayList<Integer> possiblePositions = new ArrayList<>();
        for(int i:PathFinder.NEIGHBOURS8){
            int pos=cell+i;
            if(pos>0&&pos<Dungeon.level.length()-1&&Dungeon.level.passable[pos] && Actor.findChar(pos) == null&&Dungeon.level.openSpace[pos]){//pos>0在地图内
                possiblePositions.add(pos);
            }
        }
        if(!possiblePositions.isEmpty()){
            return possiblePositions.get(Random.Int(possiblePositions.size()));
        }
        return -1;
    }


    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(hasMob_str,hasMob);
        bundle.put(mobDepth_str,mobDepth);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        hasMob=bundle.getBoolean(hasMob_str);
        mobDepth=bundle.getInt(mobDepth_str);
    }

    @Override
    public int icon() {
        return HeroIcon.PP_FORGE_THE_ABYSS;
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.MYSTIC_BYPASS_ARMOR,Talent.KINDRED_STRIKE,Talent.SERENE_SUMMONS,Talent.HEROIC_ENERGY};
    }

    public static class EternalHunt extends Buff{//永恒狩猎

        private int lvl=1;

        private String LVL="lvl";
        public void addLvl(){
            if(lvl>=3){
                return;
            }
            lvl+=1;
        }
        public int getLvl(){
            return lvl;
        }

        @Override
        public int icon() {
            return BuffIndicator.MARK;
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put(LVL,lvl);
            super.storeInBundle(bundle);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            lvl=bundle.getInt(LVL);
            super.restoreFromBundle(bundle);
        }
    }
    public static class AbyssMark extends Buff{//todo：可以添加一个buff告诉玩家现在被标记到什么程度了

    }
}
