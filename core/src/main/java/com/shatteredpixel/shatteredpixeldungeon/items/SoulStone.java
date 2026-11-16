/*
 * Smashed PD. Monsters drop one on 1 death in 100 while the Smashed Souls mode is on. Picking it up
 * puts it in the wallet, which outlives the run, and the wallet buys abilities in the soul shop.
 */
package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.SoulStoneWallet;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SoulStone extends Item {

	private static final String TXT_VALUE = "%+d";

	{
		//borrowed from the Regrown Sprouted port, the mod's own stone is a recoloured gold pile
		image = ItemSpriteSheet.MONSTER_SOUL;
		stackable = true;
	}

	public SoulStone() {
		this.quantity(1);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		Catalog.setSeen(getClass());

		SoulStoneWallet.gain( quantity );

		hero.sprite.showStatus( CharSprite.MYSTERIOUS, TXT_VALUE, quantity );
		hero.spendAndNext( TIME_TO_PICK_UP );

		Sample.INSTANCE.play( Assets.Sounds.GOLD, 1, 1, Random.Float( 0.9f, 1.1f ) );

		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public Item random() {
		quantity = 1;
		return this;
	}
}
