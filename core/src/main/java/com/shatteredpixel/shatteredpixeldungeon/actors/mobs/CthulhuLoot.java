package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//Phase 3, a tentacle flings the dungeon's own items at the hero. The cells are marked a turn ahead.
//The attacks named after the game's files were taken out, Onyx found they looked like bugs (2026-12-25)
public class CthulhuLoot {

	private final Cthulhu boss;
	private int[] cells = new int[0];

	public CthulhuLoot( Cthulhu boss ){
		this.boss = boss;
	}

	/** Whatever was about to be thrown is not. */
	public void drop(){
		cells = new int[0];
	}

	public boolean pending(){
		return cells.length > 0;
	}

	//Like a monster's attack animation, an attack that flies across the screen makes his turn wait until it lands.
	//resolve returns true when the attack is done now, false when it calls boss.resume() once it lands.

	/** Marks the cells, they are hit on his next turn. */
	public void start( Char enemy ){
		GLog.w( Messages.get( Cthulhu.class, "loot" ) );
		if (onScreen() && boss.sprite instanceof CthulhuSprite) ((CthulhuSprite) boss.sprite).fling( enemy.pos );
		markItems( enemy );
	}

	public boolean resolve(){
		int[] c = cells;
		cells = new int[0];
		return items( c );
	}

	//counts down the things in flight, the last one to land lets his turn end
	private static class Landing {
		private int left;
		private final Cthulhu boss;
		Landing( Cthulhu boss, int count ){ this.boss = boss; left = count; }
		void landed(){
			if (--left == 0) boss.resume();
		}
	}

	//text and pictures are made on the drawing thread, like FloatingText does
	private static void later( final Runnable r ){
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				r.run();
			}
		});
	}

	private boolean onScreen(){
		return boss.sprite != null && boss.sprite.parent != null;
	}

	private void mark( int c, int color ){
		boss.markCell( c, color );
	}

	private ArrayList<Integer> open( int centre, int[] shape ){
		ArrayList<Integer> list = new ArrayList<>();
		for (int n : shape){
			int c = centre + n;
			if (Dungeon.level.insideMap( c ) && !Dungeon.level.solid[c] && Dungeon.level.passable[c]) list.add( c );
		}
		return list;
	}

	private static int[] toArray( ArrayList<Integer> list ){
		int[] a = new int[list.size()];
		for (int i = 0; i < a.length; i++) a[i] = list.get( i );
		return a;
	}

	//He throws the game's own items at the hero. Six cells near them light up, one under their feet
	private static final Class<?>[] THROWN = {
			WarHammer.class, Greataxe.class, Longsword.class, Glaive.class, Crossbow.class, Sickle.class, PlateArmor.class,
			WandOfFireblast.class, WandOfLightning.class, Ankh.class, Food.class, MysteryMeat.class, Gold.class, Bomb.class,
			Honeypot.class, Torch.class, Shuriken.class, Amulet.class
	};

	private void markItems( Char enemy ){
		ArrayList<Integer> near = open( enemy.pos, PathFinder.NEIGHBOURS8 );
		for (int n : PathFinder.NEIGHBOURS8){
			int c = enemy.pos + n * 2;
			if (Dungeon.level.insideMap( c ) && Dungeon.level.passable[c] && !Dungeon.level.solid[c]) near.add( c );
		}
		ArrayList<Integer> picked = new ArrayList<>();
		picked.add( enemy.pos );
		while (picked.size() < 6 && !near.isEmpty()){
			Integer c = Random.element( near );
			near.remove( c );
			picked.add( c );
		}
		cells = toArray( picked );
		for (int c : cells) mark( c, -1 );
	}

	private boolean items( int[] where ){
		if (!onScreen() || where.length == 0){
			for (int c : where) itemHit( c );
			return true;
		}
		final Landing landing = new Landing( boss, where.length );
		for (int c : where){
			final int cell = c;
			Item thrown;
			try {
				thrown = (Item) Reflection.newInstance( Random.element( THROWN ) );
			} catch (Throwable t){
				thrown = null;
			}
			MissileSprite m = (MissileSprite) boss.sprite.parent.recycle( MissileSprite.class );
			m.reset( CthulhuSprite.eye(), DungeonTilemap.raisedTileCenterToWorld( cell ), thrown, new Callback() {
				@Override
				public void call() {
					itemHit( cell );
					landing.landed();
				}
			});
		}
		Sample.INSTANCE.play( Assets.Sounds.MISS );
		return false;
	}

	private void itemHit( int cell ){
		Char ch = Actor.findChar( cell );
		if (ch != null && ch != boss) boss.hurtBy( ch, Random.NormalIntRange( 12, 20 ) );
		if (onScreen()) CellEmitter.get( cell ).burst( Speck.factory( Speck.WOOL ), 4 );
	}

	/** When he dies, the names of every mod in the game float up out of his head. */
	public static void credits( Cthulhu boss ){
		if (boss.sprite == null || boss.sprite.parent == null) return;
		PointF head = CthulhuSprite.eye();
		ArrayList<String> mods = WorldShuffle.mods();
		mods.add( 0, "Shattered Pixel Dungeon" );
		for (int i = 0; i < mods.size(); i++){
			float dx = Random.Float( -60, 60 );
			final PointF from = new PointF( head.x + dx * 0.2f, head.y );
			final PointF to = new PointF( head.x + dx, head.y - 90 - Random.Float( 30 ) );
			final String name = mods.get( i );
			final int color = i == 0 ? 0xFFFFFF : 0xB98AF0;
			final float delay = i * 0.25f;
			later( new Runnable() {
				@Override
				public void run() {
					GameScene.overFog( new Words( name, color, from, to, 3f, delay, null ) );
				}
			});
		}
	}

	private static final String CELLS = "loot_cells";

	public void store( Bundle b ){
		b.put( CELLS, cells );
	}

	public void restore( Bundle b ){
		cells = b.contains( CELLS ) ? b.getIntArray( CELLS ) : null;
		if (cells == null) cells = new int[0];
	}

	/** Text that flies from one point to another, then calls back. Drawn over the fog. */
	public static class Words extends RenderedTextBlock {
		private final PointF from, to;
		private final float life;
		private float time;
		private Callback onArrive;

		public Words( String text, int color, PointF from, PointF to, float life, float delay, Callback onArrive ){
			super( text, 6 * PixelScene.defaultZoom );
			zoom( 1 / (float) PixelScene.defaultZoom );
			hardlight( color );
			setHightlighting( false );
			this.from = from;
			this.to = to;
			this.life = life;
			this.time = -delay;
			this.onArrive = onArrive;
			visible = false;
			place( 0 );
		}

		private void place( float p ){
			setPos( from.x + (to.x - from.x) * p - width() / 2, from.y + (to.y - from.y) * p - height() / 2 );
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			if (time < 0) return;
			visible = true;
			float p = Math.min( 1, time / life );
			place( p );
			if (onArrive == null) alpha( p > 0.6f ? (1 - p) / 0.4f : 1 );
			if (p >= 1){
				Callback c = onArrive;
				onArrive = null;
				if (c != null) c.call();
				killAndErase();
			}
		}
	}
}
