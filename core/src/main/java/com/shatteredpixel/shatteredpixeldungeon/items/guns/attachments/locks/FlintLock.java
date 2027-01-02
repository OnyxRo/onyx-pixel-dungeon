

package com.shatteredpixel.shatteredpixeldungeon.items.guns.attachments.locks;


public class FlintLock extends Lock {

    @Override
    public float missloadChance() {
        return 1.25f;
    }

    @Override
    public float reloadTimeMod() {
        return .8f;
    }
}
