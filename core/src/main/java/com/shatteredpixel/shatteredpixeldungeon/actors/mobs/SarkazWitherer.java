package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SarkazWithererSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SarkazWitherer extends Mob {

    //raw Skeleton

    {
        spriteClass = SarkazWithererSprite.class;

        HP = HT = 20;
        defenseSkill = 8;

        EXP = 6;
        maxLvl = 13;

        loot = Generator.Category.WEAPON;
        lootChance = 0.125f;

        properties.add(Property.UNDEAD);
        properties.add(Property.INORGANIC);
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(2, 8);
    }

    @Override
    public void die(Object cause) {

        super.die(cause);

        if (cause == Chasm.class) return;

        GameScene.add( Blob.seed( pos, 30, ToxicGas.class ) );

        if (Dungeon.level.heroFOV[pos]) {
            //Sample.INSTANCE.play(Assets.Sounds.BONES);
        }

        //if (heroKilled) {
        //    Dungeon.fail(getClass());
        //    GLog.n(Messages.get(this, "explo_kill"));
        //}
    }

    @Override
    public Item createLoot() {
        Item loot;
        do {
            loot = Generator.randomWeapon();
            //50% chance of re-rolling tier 4 or 5 melee weapons
        } while (((MeleeWeapon) loot).tier >= 4 && Random.Int(2) == 0);
        loot.level(0);
        return loot;
    }

    @Override
    public int attackSkill(Char target) {
        return 11;
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(0, 4);
    }
}
