package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.PusherHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stun;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AbyssCreation;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.text.Format;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

//pushpull, Pushpull PD's high pressure water gun, the Pusher's starting tool. It is never wielded. Its level follows
//the wielded weapon (studded gloves suit it best), and it shoots a jet that hits for a tenth of the hero's damage and
//pushes the target, into walls (stunned), other monsters (they take 80% and are pushed on) or chasms (they die).
//Changes from the mod. Property.ForceMove is PusherHero.unpushable, Char.HeroLastDamage is read from the target's
//health, the talent armor and ring levels are bonuses in PusherHero (the mod raised the true level and lowered it back).
public class HighPressureWaterGun extends Weapon {
    ////1级增加范围，4级增加力度，7级增加范围，9级增加力度
    //todo:可以考虑加一个降低/增加力度的按钮
    ////飞行动物在深渊不会飞行很远：不好处理。如果击退太远死了，那掉落物不好处理且飞行动物位于深渊之外时候——非飞行动物撞上去了很麻烦。代码的力度衰减似乎有点问题

    //todo:bug记录：应该在物品拾起的时候对其进行检测是否损毁(?)、
    public static final String AC_PUT		= "PUT";
    {
        image = ItemSpriteSheet.HIGH_PRESSURE_WATER_GUN;
        defaultAction = AC_PUT;
        usesTargeting = true;//是否需要选择目标

        unique = true;
        bones = false;

        ACC=1f;
        DLY=1f;
    }
    private int shatter_lvl=0;
    private int degrade_by_sacrifice_hose=0;

    String shatter_lvl_str="shatter_lvl_str";
    String degrade_by_sacrifice_hose_str="degrade_by_sacrifice_hose_str";
    protected String NONE="none";
    protected String FALL="fall";
    protected String COMA="coma";

    protected String BLOCK="block";

    protected String DIRECTION="";
    protected String RIGHT="right";
    protected String LEFT="left";
    protected String UP="up";
    protected String DOWN="down";
    protected String LEFT_UP="left_up";
    protected String LEFT_DOWN="left_down";
    protected String RIGHT_UP="right_up";
    protected String RIGHT_DOWN="right_down";

    //protected int strength=1;//仅能在setStrength更改，且位于选择单元格内

    private final ArrayList<Integer> pusher_range=new ArrayList<Integer>(Arrays.asList(4,8,12));
    private final ArrayList<Integer> pusher_strength=new ArrayList<Integer>(Arrays.asList(1,2,3));
    private final ArrayList<Integer> advanced_need_level=new ArrayList<Integer>(Arrays.asList(1,4,7,10));
    @Override
    public boolean isUpgradable() {
        return false;
    }

    //水枪伤害不依赖本身，错误的继承了Weapon类
    @Override
    public int damageRoll(Char owner) {
        return super.damageRoll(owner);
    }

    @Override
    public int min(int lvl) {
        return 888;
    }

    @Override
    public int max(int lvl) {
        //return (lvl+1)*2;
        return 999;
    }



    @Override
    public String desc() {
        return super.desc();
    }

    @Override
    public String info() {
        String info="";
        info=Messages.get(this,"desc");
        info+="\n\n";
        //受损水枪
        if(shatter_lvl!=0||degrade_by_sacrifice_hose!=0){

            if(level()<advanced_need_level.get(0)){//0
                info+=Messages.get(this,"ability");
            }
            else if (level()<Math.min(advanced_need_level.get(1),10-shatter_lvl)) {//1
                info+= Messages.get(this,"ability_add_shattered",pusher_range.get(1),pusher_strength.get(0),advanced_need_level.get(1));
            }
            else if (level()<Math.min(advanced_need_level.get(2),10-shatter_lvl)) {//4
                info+= Messages.get(this,"ability_add_shattered",pusher_range.get(1),pusher_strength.get(1),advanced_need_level.get(2));
            } else if (level()<Math.min(advanced_need_level.get(1),10-shatter_lvl)) {//7
                info+= Messages.get(this,"ability_add_shattered",pusher_range.get(2),pusher_strength.get(1),advanced_need_level.get(3));
            }
            else {
                if (level()<=4) {
                    info+=Messages.get(this,"max_level_shattered",pusher_range.get(1),pusher_strength.get(0));
                }else if (level()<=7) {
                    info+=Messages.get(this,"max_level_shattered",pusher_range.get(1),pusher_strength.get(1));
                }else if(level()<10){
                    info+=Messages.get(this,"max_level_shattered",pusher_range.get(2),pusher_strength.get(1));
                }

            }
            return info;
        }

        //正常水枪
        if(level()<advanced_need_level.get(0)){//0
            info+=Messages.get(this,"ability");
        } else if (level()<advanced_need_level.get(1)) {//1
            info+= Messages.get(this,"ability_add",pusher_range.get(1),pusher_strength.get(0),advanced_need_level.get(1));
        } else if (level()<advanced_need_level.get(2)) {//4
            info+= Messages.get(this,"ability_add",pusher_range.get(1),pusher_strength.get(1),advanced_need_level.get(2));
        } else if (level()<advanced_need_level.get(3)) {//7
            info+= Messages.get(this,"ability_add",pusher_range.get(2),pusher_strength.get(1),advanced_need_level.get(3));
        }
        else {
            info+=Messages.get(this,"max_level");
        }
        return info;
    }

    @Override
    public int STRReq(int lvl) {
        return STRReq(1, lvl);
    }



    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions=super.actions(hero);
        actions.remove(AC_EQUIP);
        actions.add(AC_PUT);
        return actions;
    }
    private static final String GUN_CHANGE="gun_change";
    @Override
    public void execute(Hero hero, String action) {//执行动作
        super.execute(hero, action);
        if (action.equals(AC_PUT)){
            GameScene.selectCell(put);
        }
    }

    @Override
    public int level() {
        Hero hero=Dungeon.hero;
        int lvl=0;

        if(hero!=null){
            KindOfWeapon weapon=hero.belongings.weapon;
            if(weapon instanceof Gloves){
                lvl=Math.min(weapon.level()-degrade_by_sacrifice_hose, 10-shatter_lvl);
            }
            else if(weapon!=null && weapon!=this){ //equipped itself, its level asked for its own level forever (2026-11-23)
                lvl= Math.min((int)(weapon.level()/1.5)-degrade_by_sacrifice_hose, 10-shatter_lvl);
            }

        }
        return lvl;
    }

    public void degrade_hone(){
        if(degrade_by_sacrifice_hose>6){
            return;
        }
        degrade_by_sacrifice_hose+=1;
        updateQuickslot();
    }

    private int setStrength(){
        if(this.level()>=4){
            return 2;
        } else if (this.level()>=9) {
            return 3;
        }
        return 1;
    }
    public void add_shatter_lvl(){
        shatter_lvl+=1;
        if(Dungeon.hero.hasTalent(Talent.ECHO_OF_HOSE)){
            int point=Dungeon.hero.pointsInTalent(Talent.ECHO_OF_HOSE);
                Dungeon.hero.HT+=point;
                Dungeon.hero.HP+=point;
        }
        updateQuickslot();
    }
    public int getShatter_lvl(){
        return shatter_lvl;
    }

    private CellSelector.Listener put = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer targetCell) {
            if (targetCell == null || !Dungeon.level.insideMap(targetCell)) {
                return; // 无效的选择，直接终止，避免_异常触发_
            }
            if (Dungeon.hero.buff(WaterGunCharge.class)!=null){
                GLog.p(Messages.get(HighPressureWaterGun.class,GUN_CHANGE));//水枪冷却
            }
            else if (targetCell != null) {
                Char targetEntity = Actor.findChar(targetCell);
                if(targetEntity==null){
                    return;
                }
                else if (targetEntity.alignment == Char.Alignment.ALLY){
                    return;//不推友方
                } else if (targetEntity instanceof NPC) {
                    GLog.p(Messages.get(HighPressureWaterGun.class,"refuse_put_npc"));
                } else if (targetEntity instanceof Mob) {//找到到敌对怪物
                    if(PusherHero.unpushable(targetEntity)){
                        if(Dungeon.hero.pointsInTalent(Talent.ECHO_OF_HOSE)==4&&shatter_lvl>=6){
                            GLog.h(Messages.get(HighPressureWaterGun.class,"echo_of_hose_attack"));
                        }
                        else {
                            GLog.h(Messages.get(HighPressureWaterGun.class,"can_no_force"));
                            return;
                        }
                    }
                    int strength=setStrength();
                    int targetPos=targetPos(targetCell,strength);//获取最终移动的目标地点
                    if(targetPos==-1){
                        GLog.h(Messages.get(HighPressureWaterGun.class,"can_no_reach"));
                        return;
                    }
                    WaterJet jet = new WaterJet(HighPressureWaterGun.this, Dungeon.hero);
                    jet.execute(targetEntity, targetCell, targetPos,strength);
                }
            }
        }

        @Override
        public String prompt() {
            return Messages.get(HighPressureWaterGun.class,"select");
        }
    };
    private int targetPos(int mobPos,int strength){//-1表示够不到
        int heroPos=Dungeon.hero.pos;
        int width=Dungeon.level.width();
        //虽然这里的row是减一的，但是不影响后续方向判断
        int mob_row=mobPos/Dungeon.level.width();
        int hero_row=heroPos/Dungeon.level.width();
        int mob_clo=mobPos%Dungeon.level.width();
        int hero_clo=heroPos%Dungeon.level.width();

        int scope=1;//第一层攻击范围
        if(this.level()>=1){
            scope=this.level()>=7?3:2;
        }

        //上下左右判断
        if(scope==3){//上下左右各扩充一个
            if(Math.abs(mob_row-hero_row)>2||Math.abs(mob_clo-hero_clo)>2){
                return -1;
            }
        }
        else {
            if(Math.abs(mob_row-hero_row)>1||Math.abs(mob_clo-hero_clo)>1){
                return -1;
            }
        }
        if(mob_row==hero_row){
            if(heroPos>mobPos){
                DIRECTION=LEFT;
                return targetPos(mobPos,strength,Dungeon.level.width(),LEFT);
            }
            else {
                DIRECTION=RIGHT;
                return targetPos(mobPos,strength,Dungeon.level.width(),RIGHT);
            }
        }
        else if(mob_clo==hero_clo){
            if(heroPos>mobPos){
                DIRECTION=UP;
                return targetPos(mobPos,strength,width,UP);
            } else {
                DIRECTION=DOWN;
                return targetPos(mobPos,strength,width,DOWN);
            }
        }

        if(scope<2){//未解锁新范围
            return -1;
        } else if (Math.abs(mob_row-hero_row)>1||Math.abs(mob_clo-hero_clo)>1) {
            return -1;
        }
        //斜方向的判断
        if (heroPos>mobPos) {
            if(hero_clo>mob_clo){
                return targetPos(mobPos,strength,width,LEFT_UP);
            }
            else {
                return targetPos(mobPos,strength,width,RIGHT_UP);
            }
        }
        else {
            if(hero_clo>mob_clo){
                return targetPos(mobPos,strength,width,LEFT_DOWN);
            }
            else {
                return targetPos(mobPos,strength,width,RIGHT_DOWN);
            }
        }

    }
    //纠正“出墙操作”
    private int targetPos(int mobPos, int strength, int width, String direction) {
        if (strength < 0) {
            return mobPos;
        }
        int newPos = mobPos;
        int current_width=mobPos/width;
        int target_width=0;
        if (Objects.equals(direction, RIGHT)) {
            newPos=mobPos+strength;
            target_width=current_width;
        } else if (Objects.equals(direction, LEFT)) {
                newPos = mobPos - strength;
                target_width=current_width;
        } else if (Objects.equals(direction, UP)) {
            newPos = mobPos - width * strength;
            target_width=current_width-strength;
        } else if (Objects.equals(direction, DOWN)) {
            newPos = mobPos + width * strength;
            target_width=current_width+strength;
        } else if (Objects.equals(direction, LEFT_UP)) {
            newPos = mobPos - width * strength - strength;
            target_width=current_width-strength;
        } else if (Objects.equals(direction, LEFT_DOWN)) {
            newPos = mobPos + width * strength - strength;
            target_width=current_width+strength;
        } else if (Objects.equals(direction, RIGHT_UP)) {
            newPos = mobPos - width * strength + strength;
            target_width=current_width-strength;
        } else if (Objects.equals(direction, RIGHT_DOWN)) {
            newPos = mobPos + width * strength + strength;
            target_width=current_width+strength;
        }

        return (newPos)/width==target_width?newPos:targetPos(mobPos,strength-1,width,direction);
    }
    private void move(Char mob, int from, int to,int strength,int damage){
        if(PusherHero.unpushable(mob)){
            return;//避免“溅射”位移
        }
        int sputter_damage=(int)(damage*0.8f);
        float originalInterval = CharSprite.DEFAULT_MOVE_INTERVAL;
        CharSprite.setMoveInterval(0.11f); //临时改变移动速度，方便动画

        ArrayList<Integer> detectionCells=new ArrayList<>();
        detectionCells=calculateCell(from,to,Dungeon.level.width());//计算需要移动的单元格

        Map.Entry<String, Integer> move=detectionCell(detectionCells,strength,sputter_damage,mob.flying);//判断单元格的移动
        if(move==null){
            return;
        }
        if(move.getValue()==-1){
            return;
        }
        //TODO:如果目的地存在其他的怪物或者npc，要给击退的怪物和撞到的怪物眩晕时间
        if(Objects.equals(move.getKey(), BLOCK)){//不移动，造成眩晕

        } else if (Objects.equals(move.getKey(), FALL)) {//坠落死亡
            mob.pos=move.getValue();
            if (mob.sprite != null) mob.sprite.move(from,move.getValue());
            mob.die(Hero.class);
        } else if (Objects.equals(move.getKey(), NONE)) {//正常移动
            mob.pos=move.getValue();
            if (mob.sprite != null) mob.sprite.move(from,move.getValue());
        } else if (Objects.equals(move.getKey(), COMA) ){//撞到墙壁，造成眩晕
            mob.pos=move.getValue();
            if (mob.sprite != null) mob.sprite.move(from,move.getValue());
        }
        CharSprite.setMoveInterval(originalInterval);//重置动画速度
    }
    private ArrayList<Integer> calculateCell(int from,int to,int width){
        ArrayList<Integer> detectionCell=new ArrayList<>();
        int from_width=from/width;//处于第几行（减一）
        int to_width=to/width;
        int width_dif=Math.abs(from_width-to_width);//两点间的行差
        int distance=to-from;//两点间的距离
        if(width_dif==0){//说明是左右移动
            if(distance>0){//往右
                for(int i=0;i<distance;i++){
                    detectionCell.add(from+i+1);
                }
            }
            else{
                for(int i=0;i<-distance;i++){
                    detectionCell.add(from-i-1);
                }
            }
        }
        else{
            for(int i=0;i<width_dif;i++){
                detectionCell.add(from+(distance/width_dif)*(i+1));
            }

        }
        return detectionCell;
    }
    private  Map.Entry<String, Integer> detectionCell(ArrayList<Integer> detectionCells,int strength,int sputtering_damage,boolean flying) {
        if(strength==0){//力气不够不移动了
            return null;
        }
        int lastCell=-1;//标记为没有移动
        int count=0;//每次移动削减一个力度
        for(int i:detectionCells){
            count+=1;

            if ((Dungeon.level.map[i] == Terrain.CHASM || Dungeon.level.map[i] == Terrain.PIT)&&(!flying)){//不会飞才会掉进深渊
                return new AbstractMap.SimpleEntry<>(FALL, i);//撞到深渊
            } else if(Dungeon.level.traps.get(i) != null&&!flying){//遇到陷阱
                Trap trap=Dungeon.level.traps.get(i);
                if(trap.active){
                    trap.trigger();
                }
                return new AbstractMap.SimpleEntry<>(NONE, i);
            }
            else if (!Dungeon.level.passable[i]&&!flying) {//不可通过
                if(lastCell !=-1){
                    return new AbstractMap.SimpleEntry<>(COMA, lastCell);
                }
                else{
                    return new AbstractMap.SimpleEntry<>(BLOCK, lastCell);
                }
            } else if (Actor.findChar(i)!=null&&Actor.findChar(i) instanceof Mob) {//撞到其他怪物和npc了
                int strength_remaining=strength-count;//造成移动
                WaterJet jet=new WaterJet(HighPressureWaterGun.this,Dungeon.hero);
                Mob targetEntity=(Mob)Actor.findChar(i);
                int width=Dungeon.level.width();

                if(strength_remaining!=0){
                    //jet.execute(targetEntity,i,targetPos(i,strength_remaining,width,DIRECTION),strength_remaining);
                    assert targetEntity != null;
                    targetEntity.damage(sputtering_damage,Dungeon.hero);
                    move(targetEntity,i,targetPos(i,strength_remaining,width,DIRECTION),strength_remaining,sputtering_damage);
                }
                else {//TODO:如果存在多个敌方单位站在一起时，动能会全部传给下一个，这不合理。可以考虑动能衰减一格
                    int targetPos=randomPoint(i);
                    jet.execute(targetEntity,i,targetPos,strength);
                    assert targetEntity != null;
                    targetEntity.damage(sputtering_damage,Dungeon.hero);
                    move(targetEntity,i,targetPos,strength_remaining,sputtering_damage);
                }
                return new AbstractMap.SimpleEntry<>(NONE, i);//todo:这里应该是眩晕


            }
            else if (flying){//飞行怪物的处理,最后是没撞到人
                if(!Dungeon.level.avoid[i]){
                    return new AbstractMap.SimpleEntry<>(NONE, i);//这个i可以到达
                } else{
                    return new AbstractMap.SimpleEntry<>(BLOCK, lastCell);
                }
            }
            lastCell=i;//更新检查的单元格

        }
        return new AbstractMap.SimpleEntry<>(NONE, lastCell);
    }
    private int randomPoint(int mobPos){
        //todo：会导致怪物重叠
        boolean dir=Random.Int(2)==1;
        int width=Dungeon.level.width();

        if (Objects.equals(DIRECTION, UP)){
            if(dir){
                return targetPos(mobPos,1,width,LEFT);
            }
            else {
                return targetPos(mobPos,1,width,RIGHT);
            }
        } else if (Objects.equals(DIRECTION, DOWN)) {
            if(dir){
                return targetPos(mobPos,1,width,LEFT);
            }
            else {
                return targetPos(mobPos,1,width,RIGHT);
            }
        } else if (Objects.equals(DIRECTION, LEFT)) {
            if(dir){
                return targetPos(mobPos,1,width,DOWN);
            }
            else {
                return targetPos(mobPos,1,width,UP);
            }
        } else if (Objects.equals(DIRECTION, RIGHT)) {
            if(dir){
                return targetPos(mobPos,1,width,DOWN);
            }
            else {
                return targetPos(mobPos,1,width,UP);
            }
        }
        else if (Objects.equals(DIRECTION, LEFT_DOWN)){
            if(dir){
                return targetPos(mobPos,1,width,DOWN);
            }
            else {
                return targetPos(mobPos,1,width,LEFT);
            }
        } else if (Objects.equals(DIRECTION, LEFT_UP)) {
            if(dir){
                return targetPos(mobPos,1,width,LEFT);
            }
            else {
                return targetPos(mobPos,1,width,UP);
            }
        } else if (Objects.equals(DIRECTION, RIGHT_DOWN)) {
            if(dir){
                return targetPos(mobPos,1,width,DOWN);
            }
            else {
                return targetPos(mobPos,1,width,RIGHT);
            }
        } else if (Objects.equals(DIRECTION, RIGHT_UP)) {
            if(dir){
                return targetPos(mobPos,1,width,RIGHT);
            }
            else {
                return targetPos(mobPos,1,width,UP);
            }
        }
        return mobPos;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(shatter_lvl_str,shatter_lvl);
        bundle.put(degrade_by_sacrifice_hose_str,degrade_by_sacrifice_hose);
        super.storeInBundle(bundle);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        shatter_lvl=bundle.getInt(shatter_lvl_str);
        degrade_by_sacrifice_hose=bundle.getInt(degrade_by_sacrifice_hose_str);
        super.restoreFromBundle(bundle);
    }

    //攻击的代理执行者
    public class WaterJet {
        private HighPressureWaterGun parent;
        private Hero user;
        public WaterJet(HighPressureWaterGun parent, Hero user) {
            this.parent = parent;
            this.user = user;
        }

        public void execute(Char targetMob, int targetCell, int pushPos,int strength) {
            float delay = parent.delayFactor(user); // 复用Weapon父类的延迟计算（自动结合攻速）
            float accMulti=1.0f;
            String lvl="";

            Map<String,Float> temp=talent_professional_caculate(lvl,accMulti);
            Map.Entry<String,Float> e = temp.entrySet().iterator().next();
            lvl      = e.getKey();
            accMulti = e.getValue();

            //todo:使用attack确实可以简化运算，但是这样会导致，水枪的伤害跟随主武器。
            int hpBefore = targetMob.HP + targetMob.shielding();
            boolean success = user.attack(targetMob, 0.1f, 1f, accMulti);//伤害倍率、固定伤害、精准倍率
            int dealt = Math.max(0, hpBefore - (targetMob.HP + targetMob.shielding()));
            if (success) {
                //重炮手
                if(Dungeon.hero.subClass== HeroSubClass.HEAVYGUNNER){
                    stun((Mob)targetMob,2);
                }

                //怪物
                if (targetMob.isAlive()) parent.move(targetMob, targetCell, pushPos,strength,dealt);

                //冷却
                if(Dungeon.hero.buff(ImmunityWaterGunCharge.class)==null){
                    float time=hone_charge_calculate(lvl,true);
                    if (time > 0) Buff.affect(user, WaterGunCharge.class, time);
                }
            }
            else{
                //冷却
                float time=hone_charge_calculate(lvl,false);
                if (time > 0) Buff.affect(user, WaterGunCharge.class, time);
            }

            user.spendAndNext(delay);


        }
        private Map<String,Float> talent_professional_caculate(String lvl, float accMulti){
            if (Dungeon.hero.hasTalent(Talent.PROFESSIONAL)){//未命中添加冷却buff
                lvl+="T";
                if(Dungeon.hero.pointsInTalent(Talent.PROFESSIONAL)==1){
                    accMulti=1.8f;
                    lvl+="1";
                }
                else{
                    accMulti=2.5f;
                    lvl+="2";
                }
            } else {
                lvl+="F";
            }
            return Map.of(lvl,accMulti);
        }
        private Float hone_charge_calculate(String profession_lvl,Boolean is_attack_success){
            float time=0;

            if(!is_attack_success){//未命中
                if (Dungeon.hero.buff(ImmunityWaterGunCharge.class)==null){
                    switch (profession_lvl) {
                        case "F":
                            time=3;
                            break;
                        case "T1":
                            time=1;
                            break;
                        case "T2":
                            //不进入冷却状态
                            break;
                    }
                }
                time+=shatter_lvl*0.5f;
            }
            else {//命中
                if(Dungeon.hero.hasTalent(Talent.EXPANDABLE_WATER_BAG)){
                    if (Dungeon.hero.pointsInTalent(Talent.EXPANDABLE_WATER_BAG)==1){
                        time=3;
                    }
                    else {
                        time=2;
                    }
                }
                else{
                    time=5;
                }
                time+=shatter_lvl;
            }

            return time;
        }
        private void stun(Mob targetMob,float time){

            if(Dungeon.hero.hasTalent(Talent.GUN_STUN)){
                int point=Dungeon.hero.pointsInTalent(Talent.GUN_STUN);
                if(point==3){
                    if(isDivisible(level(),0.75f)){
                        time+=(int)(level()/0.75f);
                    }
                    else {
                        time+=(int)(level()/0.75f)+1;
                    }
                }
                else {
                    time+=(int)(level()*point*0.25f);
                }
            }

            Buff.affect(targetMob,Stun.class,time);//buff会自动恢复飞行状态
        }
        private  boolean isDivisible(float a, float b) {
            if (b == 0) return false;               // 除零保护
            double q = a / b;                       // 商
            return Math.abs(q - Math.round(q)) < 1e-9;
        }

    }

    //The water gun's cooldown. Water Vapor Shield gives a shield when it starts. Water Gun Defence and Water Gun Attack
    //read it in PusherHero.armorBonus and ringBonus.
    public static class WaterGunCharge extends FlavourBuff {
        {
            type = buffType.NEUTRAL;
        }
        public int icon() {
            return BuffIndicator.TIME;
        }
        @Override
        public float iconFadePercent() {
            return Math.max(0, 1f - visualcooldown() / 5f);
        }
        @Override
        public String desc() {
            return Messages.get(HighPressureWaterGun.class,"waterguncharge.desc", dispTurns());
        }
        @Override
        public String name() {
            return Messages.get(HighPressureWaterGun.class,"waterguncharge.name");
        }
        @Override
        public boolean attachTo(Char target) {
            Hero hero=Dungeon.hero;
            if (hero != null && target == hero && hero.hasTalent(Talent.WATER_VAPOR_SHIELD)){
                int lvl=hero.pointsInTalent(Talent.WATER_VAPOR_SHIELD);
                Buff.affect(hero, Barrier.class).setShield((int)(hero.HP*(lvl >= 2 ? 0.2f : 0.1f)));
            }
            boolean ok = super.attachTo(target);
            updateQuickslot();
            return ok;
        }
        @Override
        public void detach() {
            super.detach();
            updateQuickslot();
        }
    }
    public static class ImmunityWaterGunCharge extends FlavourBuff{
        {immunities.add(WaterGunCharge.class);}
    }
}


