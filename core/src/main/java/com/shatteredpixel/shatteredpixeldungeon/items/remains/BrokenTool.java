package com.shatteredpixel.shatteredpixeldungeon.items.remains;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class BrokenTool extends RemainsItem {

    {
        image = ItemSpriteSheet.BROKEN_TOOL;
    }

    @Override
    protected void doEffect(Hero hero) {
        ScrollOfMirrorImage.spawnImages(hero,1);
    }
}
