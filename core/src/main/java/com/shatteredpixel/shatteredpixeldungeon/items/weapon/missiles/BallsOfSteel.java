package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BallsOfSteelBlob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class BallsOfSteel extends MissileWeapon {
	{
		image=ItemSpriteSheet.BULLET1;
		tier=1;
		//moonshine, the mod gave every missile weapon an ammo count of its own. Ours are a stack
		quantity=4;
		bones=true;
	}

	//it does no damage of its own, it leaves a slick of ball bearings where it lands
	@Override
	public int min(int lvl) {
		return 0;
	}

	@Override
	public int max(int lvl) {
		return 0;
	}

	@Override
	protected void onThrow(int cell) {
		GameScene.add(Blob.seed(cell, 100, BallsOfSteelBlob.class));
		super.onThrow(cell);
	}
}
