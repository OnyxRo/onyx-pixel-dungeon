package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

//Pushpull PD's Desperate Three Blades. Whoever hurts the hero takes double back, but every melee hit also cuts the hero for half
public class A_New_DesperateThreeBlades extends MeleeWeapon {

    //marks the returned damage, so it never bounces back again
    public static class Counter {}
    private static final Counter COUNTER_SOURCE = new Counter();

    {
        image = ItemSpriteSheet.A_New_DesperateThreeBlades;
        hitSound = Assets.Sounds.HIT_STAB;
        hitSoundPitch = 0.5f;
        tier = 1;
    }

    //the mod left these fixed at 1 to 5 with a todo, Onyx's version lets upgrades raise them
    @Override
    public int max(int lvl) {
        return 5 + 2*lvl;
    }

    @Override
    public int min(int lvl) {
        return 1 + lvl;
    }

    //called from Char.damage
    public static void counter(Char target, int dmg, Object src){
        Hero hero = Dungeon.hero;
        if (hero == null || dmg <= 0 || src instanceof Counter) return;
        if (!(hero.belongings.weapon() instanceof A_New_DesperateThreeBlades)) return;
        if (target == hero && src instanceof Mob && ((Mob) src).isAlive()){
            ((Mob) src).damage(dmg*2, COUNTER_SOURCE);
            if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(A_New_DesperateThreeBlades.class, "counter_attack"));
        } else if (target instanceof Mob && src == hero && hero.isAlive() && hero.belongings.attackingWeapon() instanceof MeleeWeapon){
            int back = dmg/2;
            if (back <= 0) return;
            hero.damage(back, COUNTER_SOURCE);
            if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(A_New_DesperateThreeBlades.class, "counter_damage"));
            if (!hero.isAlive()){
                Dungeon.fail(A_New_DesperateThreeBlades.class);
                GLog.n(Messages.get(A_New_DesperateThreeBlades.class, "ondeath"));
            }
        }
    }
}
