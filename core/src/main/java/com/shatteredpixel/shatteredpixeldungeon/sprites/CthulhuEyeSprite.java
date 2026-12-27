package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye;

//The eye inside Cthulhu's head. A stand-in, it borrows Yog's picture until Onyx draws one
public class CthulhuEyeSprite extends YogSprite {

	@Override
	public void update() {
		super.update();
		if (!(ch instanceof CthulhuEye)) return;
		((CthulhuEye) ch).showTalk();
		((CthulhuEye) ch).showFight();
	}
}
