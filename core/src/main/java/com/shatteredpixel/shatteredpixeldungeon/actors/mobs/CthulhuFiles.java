package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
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
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Glaive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.WorldShuffle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//The third phase of the final fight. Cthulhu's head has split open and he reaches into the game itself, pulling files
//out and using them on the hero. Each attack is named after a file of this game, shown in green over his head.
//Attacks that do damage are marked a turn ahead (red cells), the others act at once.
public class CthulhuFiles {

	public enum File {
		ITEMS     ( "assets/sprites/items.png" ),
		STRINGS   ( "assets/messages/actors/actors.properties" ),
		BANNER    ( "assets/interfaces/banners.png" ),
		CRASH     ( "crashes/crashes.jsonl" ),
		SEED      ( "Dungeon.seed" ),
		HERO      ( "actors/hero/Hero.java" ),
		BESTIARY  ( "actors/mobs/ModRoster.java" ),
		WORLD     ( "levels/WorldShuffle.java" ),
		SAVE      ( "saves/game1.dat" );

		public final String path;
		File( String path ){ this.path = path; }
	}

	public static final int CODE = 0x44FF77;

	private final Cthulhu boss;
	private File pending = null;
	private int[] cells = new int[0];
	private int[] deck = new int[0];
	private int next = 0;

	public CthulhuFiles( Cthulhu boss ){
		this.boss = boss;
	}

	public boolean pending(){
		return pending != null;
	}

	private File draw(){
		if (next >= deck.length){
			File[] all = File.values();
			deck = new int[all.length];
			for (int i = 0; i < deck.length; i++) deck[i] = i;
			for (int i = deck.length - 1; i > 0; i--){
				int j = Random.Int( i + 1 );
				int t = deck[i]; deck[i] = deck[j]; deck[j] = t;
			}
			next = 0;
		}
		return File.values()[deck[next++]];
	}

	//Like a monster's attack animation, an attack that flies across the screen makes his turn wait until it lands.
	//start and resolve return true when the attack is done now, false when it calls boss.resume() once it lands.

	/** Starts the next file attack on a target. */
	public boolean start( Char enemy ){
		File f = draw();
		//the save delete is a fake out, he only tries it once the hero has seen a few others
		if (f == File.SAVE && next < 3) f = draw();
		return start( f, enemy );
	}

	/** Starts one file attack, the screenshot tour calls each in turn. */
	public boolean start( File f, Char enemy ){
		show( f, enemy );
		switch (f){
			case ITEMS: markItems( enemy ); return true;
			case STRINGS: return strings( enemy );
			case BANNER: markBanner( enemy ); return true;
			case CRASH: markCrash( enemy ); return true;
			case SEED: seed(); return true;
			case HERO: hero( enemy ); return true;
			case BESTIARY: bestiary( enemy ); return true;
			case WORLD: world(); return true;
			case SAVE: save(); return true;
		}
		return true;
	}

	/** The marked attacks land the turn after they were shown. */
	public boolean resolve(){
		File f = pending;
		int[] c = cells;
		pending = null;
		cells = new int[0];
		if (f == null) return true;
		switch (f){
			case ITEMS: return items( c );
			case BANNER: return banner( c );
			case CRASH: crash( c ); return true;
			default: return true;
		}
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

	//the file's path floats up out of his head, and the log says what he pulled out
	private void show( File f, Char enemy ){
		GLog.w( Messages.get( Cthulhu.class, "file_" + f.name().toLowerCase(), f.path ) );
		if (!onScreen()) return;
		PointF head = CthulhuSprite.eye();
		FloatingText.show( head.x, head.y - 18, f.path, CODE );
		if (boss.sprite instanceof CthulhuSprite) ((CthulhuSprite) boss.sprite).reach( enemy != null ? enemy.pos : boss.pos + 5 );
		Sample.INSTANCE.play( Assets.Sounds.READ );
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

	// items.png, he throws the game's own items at the hero. Six cells near them light up, one under their feet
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
		pending = File.ITEMS;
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

	// actors.properties, he tears lines out of the game's text and hurls them, three lines in a row
	private boolean strings( final Char enemy ){
		final int LINES = 3;
		if (!onScreen() || enemy.sprite == null || enemy.sprite.parent == null){
			for (int i = 0; i < LINES; i++) lineHit( enemy, i == 0 );
			return true;
		}
		final Landing landing = new Landing( boss, LINES );
		final PointF from = CthulhuSprite.eye();
		final PointF to = enemy.sprite.center();
		for (int i = 0; i < LINES; i++){
			final String line = line();
			final boolean first = i == 0;
			final float delay = i * 0.35f;
			later( new Runnable() {
				@Override
				public void run() {
					GameScene.overFog( new Words( line, CODE, from, to, 0.55f, delay, new Callback() {
						@Override
						public void call() {
							lineHit( enemy, first );
							landing.landed();
						}
					}) );
				}
			});
		}
		return false;
	}

	private void lineHit( Char target, boolean first ){
		if (!target.isAlive()) return;
		if (Char.hit( boss, target, false )){
			boss.hurtBy( target, Random.NormalIntRange( 6, 10 ) );
			if (first && onScreen()) Camera.main.shake( 1, 0.2f );
		} else if (target.sprite != null){
			target.sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEUTRAL, target.defenseVerb() );
		}
	}

	//a line of the game's own text, the first sentence of a monster's description
	private static String line(){
		for (int i = 0; i < 5; i++){
			Class<? extends Mob> c = Random.element( CthulhuHorde.pool() );
			String desc = Messages.get( c, "desc" );
			if (desc == null || desc.isEmpty() || desc.startsWith( Messages.NO_TEXT_FOUND )) continue;
			int dot = desc.indexOf( '.' );
			String s = dot > 0 ? desc.substring( 0, dot + 1 ) : desc;
			if (s.length() > 46) s = s.substring( 0, 44 ) + "...";
			return "\"" + s + "\"";
		}
		return "\"" + Messages.get( Cthulhu.class, "name" ) + "\"";
	}

	// banners.png, he pulls the title banner out of the game and drops it on the hero, a 3x3 marked two turns ahead
	private void markBanner( Char enemy ){
		//the hero's cell first, it is where the banner lands
		ArrayList<Integer> list = open( enemy.pos, PathFinder.NEIGHBOURS8 );
		list.add( 0, enemy.pos );
		cells = toArray( list );
		pending = File.BANNER;
		for (int c : cells) boss.markCell( c, 0xFFCC44, 2 );
		boss.delayFiles( 1 );
	}

	private boolean banner( final int[] where ){
		if (where.length == 0) return true;
		final int centre = where[0];
		Callback land = new Callback() {
			@Override
			public void call() {
				for (int c : where){
					Char ch = Actor.findChar( c );
					if (ch == null || ch == boss) continue;
					boss.hurtBy( ch, Random.NormalIntRange( 24, 34 ) );
					boss.throwFrom( ch, centre, 2 );
				}
				if (onScreen()){
					Camera.main.shake( 4, 0.5f );
					Sample.INSTANCE.play( Assets.Sounds.BLAST );
					for (int c : where) CellEmitter.get( c ).burst( Speck.factory( Speck.ROCK ), 3 );
				}
			}
		};
		if (!onScreen()){
			land.call();
			return true;
		}
		final PointF at = DungeonTilemap.tileCenterToWorld( centre );
		later( new Runnable() {
			@Override
			public void run() {
				GameScene.overFog( new Drop( BannerSprites.get( BannerSprites.Type.TITLE_PORT ), at, 0.42f, new Callback() {
					@Override
					public void call() {
						land.call();
						boss.resume();
					}
				}) );
			}
		});
		return false;
	}

	// crashes.jsonl, he throws a crash at the hero. A plus of cells, and for anything in it the screen goes black
	private void markCrash( Char enemy ){
		cells = toArray( open( enemy.pos, new int[]{ 0, 1, -1, Dungeon.level.width(), -Dungeon.level.width() } ) );
		pending = File.CRASH;
		for (int c : cells) mark( c, 0x8888AA );
	}

	private void crash( int[] where ){
		boolean heroHit = false;
		for (int c : where){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == boss) continue;
			boss.hurtBy( ch, Random.NormalIntRange( 14, 22 ) );
			if (ch.isAlive()) Buff.prolong( ch, Blindness.class, 3f );
			if (ch == Dungeon.hero) heroHit = true;
		}
		if (onScreen()){
			GameScene.flash( 0x404050 );
			Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
			if (where.length > 0){
				PointF p = DungeonTilemap.tileCenterToWorld( where[0] );
				FloatingText.show( p.x, p.y - 8, "java.lang.NullPointerException", 0xFF5555 );
			}
		}
		if (heroHit) GLog.n( Messages.get( Cthulhu.class, "crash_hit" ) );
	}

	// Dungeon.seed, he rerolls the floor. The hero lands somewhere else and every monster turns into another
	private void seed(){
		String code = DungeonSeed.convertToCode( Dungeon.seed );
		GLog.w( Messages.get( Cthulhu.class, "seed_reroll", code ) );
		Char h = Dungeon.hero;
		if (h != null && h.isAlive() && !h.properties().contains( Char.Property.IMMOVABLE )){
			int to = CthulhuHorde.spot( boss.pos, 4, 10 );
			if (to >= 0){
				if (h.sprite != null && h.sprite.parent != null) ScrollOfTeleportation.appear( h, to );
				else h.pos = to;
				Dungeon.level.occupyCell( h );
				Dungeon.observe();
				GameScene.updateFog();
			}
		}
		for (Mob m : CthulhuHorde.onScreen( boss )) CthulhuHorde.transform( m );
		if (onScreen()) GameScene.flash( 0x103020 );
	}

	// Hero.java, he edits the hero's own code. A line of Java floats over them and comes true for a while
	private void hero( Char enemy ){
		int pick = Random.Int( 3 );
		String code;
		switch (pick){
			case 0: code = "hero.defense = 0;"; Buff.prolong( enemy, Vulnerable.class, 8f ); break;
			case 1: code = "hero.STR -= 3;"; Buff.prolong( enemy, Weakness.class, 10f ); break;
			default: code = "hero.luck = -1;"; Buff.prolong( enemy, Hex.class, 8f ); break;
		}
		if (enemy.sprite != null && enemy.sprite.parent != null){
			PointF p = enemy.sprite.center();
			FloatingText.show( p.x, p.y - 12, code, CODE );
			Sample.INSTANCE.play( Assets.Sounds.DEBUFF );
		}
	}

	// ModRoster.java, he opens the bestiary and three monsters from anywhere in the game climb out
	private void bestiary( Char enemy ){
		for (int i = 0; i < 3; i++) boss.callHorde( enemy.pos, 2, 6 );
	}

	// WorldShuffle.java, he loads another world over the arena, it looks like that world and two of its monsters come
	private void world(){
		int count = WorldShuffle.worldCount();
		if (count <= WorldShuffle.HALLS + 1 || !(Dungeon.level instanceof FinalLevel)) return;
		int w = WorldShuffle.HALLS + 1 + Random.Int( count - WorldShuffle.HALLS - 1 );
		String tiles, water;
		try {
			com.shatteredpixel.shatteredpixeldungeon.levels.Level lv = WorldShuffle.create( w );
			tiles = lv.tilesTex();
			water = lv.waterTex();
		} catch (Throwable t){
			return;
		}
		if (tiles == null) return;
		((FinalLevel) Dungeon.level).loadWorld( tiles, water );
		GLog.p( Messages.get( Cthulhu.class, "world_load", WorldShuffle.menuName( w ), WorldShuffle.modName( w ) ) );
		if (onScreen()) GameScene.flash( 0x202040 );
		String key = WorldShuffle.keyOfWorld( w );
		ArrayList<Class<? extends Mob>> rot = key == null ? null : ModRoster.rotation( key, Dungeon.depth );
		Char h = Dungeon.hero;
		for (int i = 0; i < 2 && h != null; i++){
			Mob m = null;
			if (rot != null && !rot.isEmpty()){
				try {
					Class<? extends Mob> c = Random.element( rot );
					if (CthulhuHorde.pool().contains( c )) m = Reflection.newInstance( c );
				} catch (Throwable t){
					m = null;
				}
			}
			if (m != null){
				m.lootChance = 0;
				m.maxLvl = -2;
				m.state = m.HUNTING;
			}
			boss.callHorde( h.pos, 2, 6, m );
		}
	}

	// game1.dat, he tries to delete the hero's save. It does not work, the game will not let him, and he reels
	private void save(){
		GLog.n( Messages.get( Cthulhu.class, "save_try" ) );
		GLog.p( Messages.get( Cthulhu.class, "save_denied" ) );
		boss.stagger( 3 );
		if (onScreen()){
			PointF head = CthulhuSprite.eye();
			FloatingText.show( head.x, head.y - 30, "Permission denied", 0xFF5555 );
			Sample.INSTANCE.play( Assets.Sounds.CURSED );
		}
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
			final int color = i == 0 ? 0xFFFFFF : CODE;
			final float delay = i * 0.25f;
			later( new Runnable() {
				@Override
				public void run() {
					GameScene.overFog( new Words( name, color, from, to, 3f, delay, null ) );
				}
			});
		}
	}

	private static final String PENDING = "files_pending";
	private static final String CELLS = "files_cells";
	private static final String DECK = "files_deck";
	private static final String NEXT = "files_next";

	public void store( Bundle b ){
		b.put( PENDING, pending == null ? -1 : pending.ordinal() );
		b.put( CELLS, cells );
		b.put( DECK, deck );
		b.put( NEXT, next );
	}

	public void restore( Bundle b ){
		if (!b.contains( PENDING )) return;
		int p = b.getInt( PENDING );
		pending = p >= 0 && p < File.values().length ? File.values()[p] : null;
		cells = b.getIntArray( CELLS );
		if (cells == null) cells = new int[0];
		deck = b.getIntArray( DECK );
		if (deck == null) deck = new int[0];
		next = b.getInt( NEXT );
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

	/** A picture that falls from above onto a point, then calls back. */
	public static class Drop extends Image {
		private final float tx, ty;
		private float time = 0;
		private static final float FALL = 0.5f, STAY = 0.6f;
		private Callback onLand;

		public Drop( Image src, PointF at, float scale, Callback onLand ){
			super( src );
			this.scale.set( scale );
			tx = at.x - width() / 2;
			ty = at.y - height() / 2;
			x = tx;
			y = ty - 140;
			this.onLand = onLand;
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			if (time < FALL){
				float p = time / FALL;
				y = ty - 140 * (1 - p * p);
			} else {
				y = ty;
				if (onLand != null){
					Callback c = onLand;
					onLand = null;
					c.call();
				}
				float p = (time - FALL) / STAY;
				alpha( 1 - p );
				if (p >= 1) killAndErase();
			}
		}
	}
}
