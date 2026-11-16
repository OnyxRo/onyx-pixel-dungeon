package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//Pixel Dungeon Rescue (bcasiello), a light reskin of Shattered 1.1 for young children.
//Its two rule changes are game modes here, off unless picked in the Game modes window.
//Bookshelves, the hero can bash an adjacent bookshelf, which may drop a scroll (1 in 10) or the
//unstable spellbook (1 in 50, once a run). Supplies, each normal floor has a 3 in 4 chance of an
//extra food and a 1 in 2 chance of an extra potion of healing.
//Left out, the reskin itself (pizza rations, miso soup, jellos, curing instead of killing, the
//male and female hero sprites), which is text and art over Shattered's own content.
public class RescuePD {

	public static final String MOD = "Pixel Dungeon Rescue";

	public static final String BOOKSHELVES = "rescue_bookshelves";
	public static final String SUPPLIES    = "rescue_supplies";

	public static void register(){
		GameModes.register(BOOKSHELVES, MOD, 1, null);
		GameModes.register(SUPPLIES, MOD, 1, null);
	}

	private static boolean on( String id ){
		return !ModsUnlock.locked() && GameModes.on(id);
	}

	//called from Level.create on every floor that is not a boss floor
	public static void extraDrops( Level level ){
		if (!on(SUPPLIES)) return;
		if (Random.Int(4) < 3) level.addItemToSpawn(Generator.random(Generator.Category.FOOD));
		if (Random.Int(2) == 0) level.addItemToSpawn(new PotionOfHealing());
	}

	//called from Hero.handle. True when the tap bashed a bookshelf and used the hero's turn.
	public static boolean bash( Hero hero, int cell ){
		if (!on(BOOKSHELVES) || Dungeon.level == null) return false;
		if (cell < 0 || cell >= Dungeon.level.length()) return false;
		if (Dungeon.level.map[cell] != Terrain.BOOKSHELF) return false;
		if (!Dungeon.level.adjacent(hero.pos, cell)) return false;

		breakShelf(cell);
		hero.spendAndNext(Actor.TICK);
		return true;
	}

	//breaks the shelf at cell and maybe drops a book, kept apart so the test can call it
	public static Item breakShelf( int cell ){
		Level.set(cell, Terrain.EMPTY_SP);
		Item drop = null;
		if (Random.Int(50) == 0) {
			drop = spellbook();
		}
		if (drop == null && Random.Int(10) == 0) {
			drop = Generator.random(Generator.Category.SCROLL);
		}
		if (drop != null) {
			Heap heap = Dungeon.level.drop(drop, cell);
			if (heap.sprite != null) heap.sprite.drop();
		}
		GameScene.updateMap(cell);
		if (Dungeon.level.heroFOV != null && Dungeon.level.heroFOV[cell]) {
			CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 6);
			Sample.INSTANCE.play(Assets.Sounds.OPEN);
			GLog.i(Messages.get(RescuePD.class, "bash"));
			Dungeon.observe();
		}
		return drop;
	}

	//the unstable spellbook, only while no other copy has spawned this run
	private static Artifact spellbook(){
		if (!Generator.removeArtifact(UnstableSpellbook.class)) return null;
		Artifact book = new UnstableSpellbook();
		book.random();
		return book;
	}
}
