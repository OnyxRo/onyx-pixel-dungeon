package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class EnticementGas extends GasBlob
{
	@Override
	protected void evolve()
	{
		super.evolve();

		for(Mob mob : Dungeon.level.mobs)
		{
			Point p = (Point) Random.element(area.getPoints().toArray());
			int cell = p.x + p.y * Dungeon.level.width();

			if(Dungeon.level.trueDistance(cell, mob.pos) <= volume / 4f)
				mob.beckon(cell);
		}
	}

	@Override
	void affect(Char ch, int cell)
	{
		//Just a visual effect
		if(Dungeon.level.heroFOV[cell])
			ch.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 2);
	}

	@Override
	void affect(int cell)
	{
	}

	@Override
	public void use(BlobEmitter emitter)
	{
		super.use(emitter);

		emitter.pour(Speck.factory(Speck.HEART), 0.4f);
	}

	@Override
	public String tileDesc()
	{
		return Messages.get(this, "desc");
	}
}
