package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MimicSprite;

public class TransformMimic extends Mimic {
    {
        spriteClass = MimicSprite.Black.class;
        adjustStats(Math.max(1, Dungeon.depth));
    }
    @Override
    public String name() {
        if (alignment == Alignment.NEUTRAL){
            return Messages.get(this, "hidden_name");
        } else {
            return super.name();
        }
    }

    @Override
    public String description() {
        if (alignment == Alignment.NEUTRAL){
            return Messages.get(this, "hidden_desc");
        } else {
            return super.description();
        }
    }

    @Override
    protected void generatePrize( boolean useDecks ){}

}
