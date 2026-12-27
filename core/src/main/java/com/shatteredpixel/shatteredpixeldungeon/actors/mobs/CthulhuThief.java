package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemKind;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuFx;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

//From the second phase on, a tentacle takes something out of the hero's quickslots and Cthulhu uses it on them, by what kind
//of item it is (ItemKind). He never uses it up. The hero gets the same item back when they strike that tentacle, when he has
//had enough of it, or when the fight is over. It is kept in his save, so nothing is lost by quitting
public class CthulhuThief {

	private static final int USE_EVERY = 2;

	private final Cthulhu boss;
	private Item held;
	private int cell = -1, slot = -1;
	//worn when it was taken, it goes back on
	private boolean worn;
	private int useCD;
	private int[] cells = new int[0];

	public CthulhuThief( Cthulhu boss ){
		this.boss = boss;
	}

	public Item held(){ return held; }
	/** Whether it is aimed and lands on his next turn. */
	public boolean aiming(){ return held != null && cells.length > 0; }

	// ---- taking it

	//what is in the hero's hands and on their back stays theirs, and so do bags, keys and amulets
	private static boolean canTake( Hero h, Item i ){
		if (i == null || i.quantity() <= 0 || ItemKind.of( i ) == ItemKind.KEEP) return false;
		if (i.isEquipped( h )) return (i instanceof Artifact || i instanceof Ring) && !i.cursed;
		return h.belongings.backpack.contains( i );
	}

	public boolean start( Hero h ){
		if (held != null || h == null || !h.isAlive()) return false;
		ArrayList<Item> can = new ArrayList<>();
		for (int i = 0; i < com.shatteredpixel.shatteredpixeldungeon.QuickSlot.SIZE; i++){
			Item q = Dungeon.quickslot.getItem( i );
			if (canTake( h, q )) can.add( q );
		}
		if (can.isEmpty()) return false;
		int at = boss.gripSpot( h.pos );
		return at >= 0 && take( h, Random.element( can ), at );
	}

	//also called by the test, with an item of its choice
	public boolean take( Hero h, Item i, int cell ){
		int s = Dungeon.quickslot.getSlot( i );
		boolean on = i.isEquipped( h );
		Item got = i;
		if (on){
			//losing it costs the hero no time
			float before = h.cooldown();
			if (!((KindofMisc) i).doUnequip( h, false, false )) return false;
			h.spendConstant( before - h.cooldown() );
		} else {
			got = i.detachAll( h.belongings.backpack );
			if (got == null) return false;
		}
		if (s >= 0) Dungeon.quickslot.clearSlot( s );
		Item.updateQuickslot();
		held = got;
		slot = s;
		worn = on;
		this.cell = cell;
		useCD = 1;
		boss.grip( cell );
		h.interrupt();
		GLog.n( Messages.get( Cthulhu.class, "steal", held.name() ) );
		if (boss.onScreen()){
			Sample.INSTANCE.play( Assets.Sounds.MISS, 1f, 0.6f );
			//out of the slot, over the buttons
			QuickSlotButton.snatch( s, held );
		}
		return true;
	}

	// ---- giving it back

	public void giveBack( String why ){
		if (held == null) return;
		Item i = held;
		int s = slot;
		boolean on = worn;
		held = null;
		cells = new int[0];
		cell = slot = -1;
		worn = false;
		Hero h = Dungeon.hero;
		if (on && putOn( h, i )){
			//back where it was worn
		} else if (!i.collect( h.belongings.backpack )){
			Dungeon.level.drop( i, h.pos );
			s = -1;
		}
		if (s >= 0 && (Dungeon.quickslot.getItem( s ) == null || Dungeon.quickslot.isPlaceholder( s ))){
			Item now = h.belongings.contains( i ) ? i : h.belongings.getSimilar( i );
			if (now != null) Dungeon.quickslot.setSlot( s, now );
		}
		Item.updateQuickslot();
		if (why != null) GLog.p( Messages.get( Cthulhu.class, why, i.name() ) );
	}

	private static boolean putOn( Hero h, Item i ){
		Belongings b = h.belongings;
		if (i instanceof Artifact){
			if (b.artifact == null) b.artifact = (Artifact) i;
			else if (b.misc == null) b.misc = (KindofMisc) i;
			else return false;
		} else if (i instanceof Ring){
			if (b.ring == null) b.ring = (Ring) i;
			else if (b.misc == null) b.misc = (KindofMisc) i;
			else return false;
		} else return false;
		((KindofMisc) i).activate( h );
		return true;
	}

	// ---- using it

	/** Whether he does something with it this turn. */
	public boolean busy(){
		return held != null && (cells.length > 0 || --useCD <= 0);
	}

	/** His turn with it. Returns true when it is over now, false when he calls resume() once something has landed. */
	public boolean act( Char enemy ){
		if (cells.length > 0) return resolve();
		use( enemy );
		return true;
	}

	private void use( Char enemy ){
		useCD = USE_EVERY + 1;
		ItemKind kind = ItemKind.of( held );
		GLog.w( Messages.get( Cthulhu.class, "use_" + kind.name().toLowerCase( Locale.ROOT ), held.name() ) );
		switch (kind){
			case THROWABLE: {
				ArrayList<Integer> near = open( enemy.pos, PathFinder.NEIGHBOURS8 ), pick = new ArrayList<>();
				pick.add( enemy.pos );
				while (pick.size() < 4 && !near.isEmpty()){
					Integer c = Random.element( near );
					near.remove( c );
					pick.add( c );
				}
				mark( pick, -1 );
				break;
			}
			case EXPLOSIVE:
				mark( open( enemy.pos, PathFinder.NEIGHBOURS9 ), 0xFFAA33 );
				break;
			case WAND:
			case GUN: {
				Ballistica b = new Ballistica( cell, enemy.pos, Ballistica.STOP_TARGET );
				mark( new ArrayList<>( b.subPath( 1, Math.max( 1, b.dist ) ) ), kind == ItemKind.WAND ? 0xAA44FF : -1 );
				break;
			}
			case WEAPON:
				mark( open( enemy.pos, new int[]{ 0, -1, 1, -Dungeon.level.width(), Dungeon.level.width() } ), -1 );
				break;
			case POTION:
				if (harmful( held )) mark( open( enemy.pos, new int[]{ 0 } ), 0x66DD66 );
				else heal( 40 );
				break;
			case FOOD:
				heal( 40 );
				break;
			case ARTIFACT:
			case ARMOR:
			case JEWELRY:
				Buff.affect( boss, Barrier.class ).setShield( 50 );
				if (boss.sprite != null && boss.onScreen()) boss.sprite.showStatus( CharSprite.POSITIVE, "+50" );
				break;
			case SCROLL:
				boss.hurtBy( enemy, Random.NormalIntRange( 8, 14 ) );
				if (enemy.isAlive()) switch (Random.Int( 4 )){
					case 0: Buff.prolong( enemy, Blindness.class, 4f ); break;
					case 1: Buff.prolong( enemy, Weakness.class, 8f ); break;
					case 2: Buff.prolong( enemy, Vulnerable.class, 8f ); break;
					default: Buff.prolong( enemy, Hex.class, 8f );
				}
				if (boss.onScreen()) Sample.INSTANCE.play( Assets.Sounds.READ );
				break;
			default:
				mark( open( enemy.pos, new int[]{ 0 } ), -1 );
		}
	}

	private static boolean harmful( Item i ){
		return i instanceof Potion && ((Potion) i).chancelHarmful();
	}

	private void heal( int hp ){
		hp = Math.min( hp, boss.HT - boss.HP );
		//he does not eat himself back over the half that opened his third eye
		if (boss.phase() >= 3) hp = Math.min( hp, Math.max( 0, boss.HT / 2 - boss.HP ) );
		boss.HP += hp;
		if (boss.sprite != null && boss.onScreen()){
			boss.sprite.showStatus( CharSprite.POSITIVE, Integer.toString( hp ) );
			Sample.INSTANCE.play( ItemKind.of( held ) == ItemKind.FOOD ? Assets.Sounds.EAT : Assets.Sounds.DRINK );
		}
	}

	private boolean resolve(){
		final int[] hit = cells;
		cells = new int[0];
		final ItemKind kind = ItemKind.of( held );
		final Item used = held;
		if (!boss.onScreen()){
			for (int c : hit) land( kind, used, c );
			return true;
		}
		switch (kind){
			case WAND:
			case GUN:
				//out of the tip that holds it
				PointF from = DungeonTilemap.tileCenterToWorld( cell ), to = DungeonTilemap.tileCenterToWorld( hit[hit.length - 1] );
				GameScene.effectOverFog( CthulhuFx.beam( from.x, from.y - 33, to.x, to.y, 0.45, 0xFFF0A0, 0xFF8A20, 0xB02A08 ) );
				Sample.INSTANCE.play( kind == ItemKind.WAND ? Assets.Sounds.ZAP : Assets.Sounds.HIT_CRUSH );
				for (int c : hit) land( kind, used, c );
				return true;
			case WEAPON:
				Sample.INSTANCE.play( Assets.Sounds.HIT_SLASH );
				for (int c : hit) land( kind, used, c );
				return true;
			case THROWABLE: {
				final int[] left = { hit.length };
				for (final int c : hit) missile( cell, c, new Callback() {
					@Override
					public void call() {
						land( kind, used, c );
						if (--left[0] == 0) boss.resume();
					}
				} );
				return false;
			}
			default:
				//one thing flies to the middle, and everything marked is hit when it gets there
				missile( cell, middle( hit ), new Callback() {
					@Override
					public void call() {
						if (kind == ItemKind.EXPLOSIVE) Sample.INSTANCE.play( Assets.Sounds.BLAST );
						for (int c : hit) land( kind, used, c );
						boss.resume();
					}
				} );
				return false;
		}
	}

	//the cell the others are all beside
	private static int middle( int[] hit ){
		for (int c : hit){
			boolean all = true;
			for (int o : hit) if (Dungeon.level.distance( c, o ) > 1) all = false;
			if (all) return c;
		}
		return hit[0];
	}

	private void land( ItemKind kind, Item used, int c ){
		if (kind == ItemKind.POTION){
			try {
				((Potion) used).shatter( c );
			} catch (Exception e){
				com.watabou.noosa.Game.reportException( e );
			}
			return;
		}
		if (boss.onScreen() && kind == ItemKind.EXPLOSIVE) CellEmitter.get( c ).burst( Speck.factory( Speck.ROCK ), 3 );
		Char ch = Actor.findChar( c );
		if (ch == null || ch == boss || ch instanceof CthulhuArm) return;
		switch (kind){
			case THROWABLE: boss.hurtBy( ch, Random.NormalIntRange( 12, 20 ) ); break;
			case EXPLOSIVE: boss.hurtBy( ch, Random.NormalIntRange( 22, 32 ) ); break;
			case GUN:       boss.hurtBy( ch, Random.NormalIntRange( 18, 28 ) ); break;
			case WEAPON:    boss.hurtBy( ch, Random.NormalIntRange( 20, 30 ) ); break;
			case WAND:
				boss.hurtBy( ch, Random.NormalIntRange( 16, 26 ) );
				if (ch.isAlive()) element( used, ch );
				break;
			default:        boss.hurtBy( ch, Random.NormalIntRange( 8, 14 ) );
		}
	}

	//fire burns, ice chills, poison poisons, going by what the wand is called in the code
	private static void element( Item wand, Char ch ){
		String n = wand.getClass().getSimpleName().toLowerCase( Locale.ROOT );
		if (n.contains( "fire" ) || n.contains( "flame" ) || n.contains( "blaz" )) Buff.affect( ch, Burning.class ).reignite( ch );
		else if (n.contains( "frost" ) || n.contains( "ice" ) || n.contains( "snow" )) Buff.prolong( ch, Chill.class, 5f );
		else if (n.contains( "poison" ) || n.contains( "corro" ) || n.contains( "venom" ) || n.contains( "toxi" )) Buff.affect( ch, Poison.class ).set( 5 );
	}

	private void missile( int from, int to, Callback then ){
		((MissileSprite) boss.sprite.parent.recycle( MissileSprite.class )).reset(
				DungeonTilemap.tileCenterToWorld( from ), DungeonTilemap.raisedTileCenterToWorld( to ), held, then );
	}

	private void mark( ArrayList<Integer> list, int color ){
		cells = new int[list.size()];
		for (int i = 0; i < cells.length; i++){
			cells[i] = list.get( i );
			boss.markCell( cells[i], color );
		}
	}

	private static ArrayList<Integer> open( int centre, int[] shape ){
		ArrayList<Integer> list = new ArrayList<>();
		for (int n : shape){
			int c = centre + n;
			if (n == 0 || (Dungeon.level.insideMap( c ) && !Dungeon.level.solid[c] && Dungeon.level.passable[c])) list.add( c );
		}
		return list;
	}

	// ---- saving

	public void store( Bundle b ){
		if (held == null) return;
		b.put( "thief_item", held );
		b.put( "thief_state", new int[]{ 0, cell, slot, worn ? 1 : 0, useCD } );
		b.put( "thief_cells", cells );
	}

	public void restore( Bundle b ){
		if (!b.contains( "thief_item" )) return;
		held = (Item) b.get( "thief_item" );
		int[] s = b.getIntArray( "thief_state" );
		if (held == null || s == null || s.length < 5){ held = null; return; }
		cell = s[1]; slot = s[2]; worn = s[3] == 1; useCD = s[4];
		cells = b.getIntArray( "thief_cells" );
		if (cells == null) cells = new int[0];
	}
}
