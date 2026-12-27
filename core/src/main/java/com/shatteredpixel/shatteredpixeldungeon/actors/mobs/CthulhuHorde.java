package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

//Cthulhu's horde. In the second phase of the final fight they come from the earlier parts of the dungeon (earlier). Once his
//third eye is open any monster of the whole game can come, Shattered's own and every mod's monster that spawns on its own
//(ModRoster with weight above 0), and the purple pulse turns every monster he can see into one of these.
public class CthulhuHorde {

	private static final Class<?>[] SHATTERED = {
			Rat.class, Albino.class, Gnoll.class, Snake.class, Crab.class, Slime.class, CausticSlime.class, Swarm.class,
			Thief.class, Bandit.class, Skeleton.class, DM100.class, Guard.class, Necromancer.class, SpectralNecromancer.class,
			Bat.class, Brute.class, ArmoredBrute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class, Shaman.PurpleShaman.class,
			Spinner.class, DM200.class, DM201.class, Ghoul.class, Elemental.FireElemental.class, Elemental.FrostElemental.class,
			Elemental.ShockElemental.class, Warlock.class, Monk.class, Senior.class, Golem.class, Succubus.class, Eye.class,
			Scorpio.class, Acidic.class, RipperDemon.class, Wraith.class
	};

	//ported monsters that broke on their own turns or deaths in the headless arena (scripts/test/mob-baseline.txt),
	//they keep to their own worlds and are left out of the horde
	private static final HashSet<String> LEFT_OUT = new HashSet<>( Arrays.asList(
			"Adventurer", "BleedingFrogeat", "Boombox", "Bunny", "Capybara", "CapybaraPile", "CaveBat", "ConfusingFrogeat",
			"Conjurer", "DemonGoo", "Drone", "ElderGnoll", "ElderThing", "Fairy", "FireKlik", "FlameDemon", "FrostKlik",
			"GnollBattlemage", "GnollTwilight", "GraniteElder", "GraniteTroll", "GreenGoo", "KindSpirit", "Leader", "MetalKlik",
			"NeuronSentry", "NonBossGoo", "OOFThief", "Pepe", "PetBee", "PetVelocirooster", "PhaseKlik", "PoisonFrogeat",
			"PoisonKlik", "RedBrawler", "RuneSpinner", "Scorpion", "SoulCollector", "SpiderKlik", "SugarplumFairy", "Warden",
			"WaterElemental", "Piranha", "Mimic", "GoldenMimic", "CrystalMimic", "EbonyMimic", "Statue", "ArmoredStatue"
	));

	private static ArrayList<Class<? extends Mob>> pool;

	@SuppressWarnings("unchecked")
	public static ArrayList<Class<? extends Mob>> pool(){
		if (pool != null) return pool;
		pool = new ArrayList<>();
		for (Class<?> c : SHATTERED) pool.add( (Class<? extends Mob>) c );
		for (ModRoster.Entry e : ModRoster.ROSTER){
			if (e.weight <= 0 || pool.contains( e.mob ) || LEFT_OUT.contains( e.mob.getSimpleName() )) continue;
			if (java.lang.reflect.Modifier.isAbstract( e.mob.getModifiers() )) continue;
			//statues drop their gear and mimics hide as chests, neither suits a horde
			if (Statue.class.isAssignableFrom( e.mob ) || Mimic.class.isAssignableFrom( e.mob )) continue;
			pool.add( e.mob );
		}
		return pool;
	}

	private static ArrayList<Class<? extends Mob>> earlier;

	/** A random monster of the sewers, the prison, the caves or the city, everything above the demon halls. */
	@SuppressWarnings("unchecked")
	public static Mob earlier(){
		if (earlier == null){
			earlier = new ArrayList<>();
			for (Class<?> c : SHATTERED){
				if (c == Succubus.class) break;
				earlier.add( (Class<? extends Mob>) c );
			}
		}
		return random( earlier );
	}

	/** A random monster from anywhere in the game, never a boss, never an ally, or null when ten tries all failed. */
	public static Mob random(){
		return random( pool() );
	}

	private static Mob random( ArrayList<Class<? extends Mob>> from ){
		for (int i = 0; i < 10; i++){
			Mob m;
			try {
				m = Reflection.newInstance( Random.element( from ) );
			} catch (Throwable t){
				continue;
			}
			if (m == null || m.alignment != Char.Alignment.ENEMY) continue;
			if (m.properties().contains( Char.Property.BOSS ) || m.properties().contains( Char.Property.MINIBOSS )) continue;
			//they come for the fight, not for loot or experience
			m.lootChance = 0;
			m.maxLvl = -2;
			m.state = m.HUNTING;
			return m;
		}
		return null;
	}

	/** Swaps a monster for a random one in the same cell, keeping its share of health. True when it changed. */
	public static boolean transform( Mob old ){
		if (old == null || !old.isAlive() || !Dungeon.level.mobs.contains( old )) return false;
		Mob m = random();
		if (m == null) return false;
		int cell = old.pos;
		float share = old.HT > 0 ? Math.max( 0.25f, old.HP / (float) old.HT ) : 1f;
		old.destroy();
		if (old.sprite != null) old.sprite.killAndErase();
		Dungeon.level.mobs.remove( old );
		m.pos = cell;
		GameScene.add( m );
		m.HP = Math.max( 1, Math.round( m.HT * share ) );
		if (m.sprite != null && m.sprite.parent != null){
			CellEmitter.get( cell ).burst( Speck.factory( Speck.STAR ), 6 );
			//say what it became, it can be anything
			m.sprite.showStatus( 0xC080FF, m.name() );
		}
		Dungeon.level.occupyCell( m );
		return true;
	}

	/** Every enemy monster of the arena he can see, but never himself or one of his tentacles. */
	public static ArrayList<Mob> onScreen( Cthulhu boss ){
		ArrayList<Mob> list = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m == boss || m instanceof CthulhuArm || m.alignment != Char.Alignment.ENEMY || !m.isAlive()) continue;
			if (m.properties().contains( Char.Property.BOSS )) continue;
			if (boss.fieldOfView != null && m.pos >= 0 && m.pos < boss.fieldOfView.length && !boss.fieldOfView[m.pos]) continue;
			list.add( m );
		}
		return list;
	}

	/** How many monsters are fighting for him now. */
	public static int count( Cthulhu boss ){
		int n = 0;
		for (Mob m : Dungeon.level.mobs){
			if (m != boss && m.alignment == Char.Alignment.ENEMY && !(m instanceof CthulhuArm)) n++;
		}
		return n;
	}

	/** A free cell from min to max steps from a cell, or -1. */
	public static int spot( int from, int min, int max ){
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance( c, from );
			if (d >= min && d <= max && Dungeon.level.passable[c] && !Dungeon.level.solid[c]
					&& !Dungeon.level.avoid[c] && !Dungeon.level.pit[c] && Actor.findChar( c ) == null) spots.add( c );
		}
		return spots.isEmpty() ? -1 : Random.element( spots );
	}
}
