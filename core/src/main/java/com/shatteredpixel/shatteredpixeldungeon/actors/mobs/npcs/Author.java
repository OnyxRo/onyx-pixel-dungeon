package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfHumor;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallowBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AuthorSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Satori PD, the mod's author waits on the Hallow boss floor. He cannot be hurt, talking to him walks the hero
//through three mazes, and when they are done he leaves a gift. In the mod the gift was the Amulet.
public class Author extends NPC {

    {
        spriteClass = AuthorSprite.class;

        properties.add(Property.BOSS);
        properties.add(Property.IMMOVABLE);
    }

    @Override
    protected boolean act() {
        throwItem();
        if (Dungeon.hero != null) sprite.turnTo(pos, Dungeon.hero.pos);
        spend(TICK);
        return true;
    }

    @Override
    public void damage(int dmg, Object src) {
        yell(Messages.get(this, "no_damage_" + Random.Int(1, 4)));
    }

    @Override
    public boolean add( Buff buff ) {
        return false;
    }

    @Override
    public boolean reset() {
        return true;
    }

    /** What he leaves when the mazes are done. A wand of humor from the mod itself, three times upgraded. */
    public static Item gift() {
        Item wand = new WandOfHumor().upgrade(3);
        wand.identify();
        return wand;
    }

    private boolean haventasked = true;

    @Override
    public boolean interact( Char c ) {
        sprite.turnTo(pos, c.pos);
        if (c != Dungeon.hero) return true;
        if (haventasked) {
            Game.runOnRenderThread(() -> GameScene.show(new WndMessage(Messages.get(this, "question"))));
            haventasked = false;
        } else if (Dungeon.level instanceof HallowBossLevel) {
            HallowBossLevel level = (HallowBossLevel) Dungeon.level;
            switch (level.levelstat) {
                case not_started:
                    yell(Messages.get(this, "find_me"));
                    break;
                case maze1:
                case maze2:
                    yell(Messages.get(this, "maze_finished"));
                    break;
                case maze3:
                    yell(Messages.get(this, "puzzle_finished"));
                    break;
                case ended:
                default:
                    yell(Messages.get(this, "right_answer"));
                    break;
            }
            level.process();
        } else {
            yell(Messages.get(this, "find_me"));
        }
        return true;
    }

    @Override
    public void die(Object cause) {
        if (Dungeon.level instanceof HallowBossLevel) {
            ((HallowBossLevel) Dungeon.level).finishFight();
            Heap heap = Dungeon.level.drop(gift(), pos);
            if (heap.sprite != null) heap.sprite.drop();
            GameScene.bossSlain();
            yell(Messages.get(this, "gift"));
        }
        super.die(cause);
    }

    @Override
    public void notice() {
        super.notice();
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
            yell(Messages.get(this, "notice"));
            for (Char ch : Actor.chars()) {
                if (ch instanceof DriedRose.GhostHero) {
                    GLog.n("\n");
                    ((DriedRose.GhostHero) ch).sayBoss();
                }
            }
        }
    }

    private static final String HAVENTASKED = "haventasked";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(HAVENTASKED, haventasked);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (Dungeon.level instanceof HallowBossLevel) BossHealthBar.assignBoss(this);
        haventasked = bundle.getBoolean(HAVENTASKED);
    }
}
