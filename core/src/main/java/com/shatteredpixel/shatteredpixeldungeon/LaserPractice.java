package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;

//The title screen's Laser fight button (Onyx, 2026-12-27). It opens Cthulhu's fight at its very start, the arena sealed and
//him still asleep, and runs through every phase to the eye in his head (from the start since 2027-01-02). It is a sandbox run in a save slot of its own that no list shows, written over every
//time, so it never takes a slot from a saved game and never earns badges or a place in the rankings
public class LaserPractice {

	//far past GamesInProgress.MAX_SLOTS
	public static final int SLOT = 999;
	//the same hero the arena test window gives Onyx, strong enough to see every phase. His light takes a share of the health
	private static final int HEALTH = 2000, STRENGTH = 200;
	//where the hero stands when the arena closes, six rows below the pit
	private static final int START = 41 * 27 + 20;

	private static boolean starting = false;

	public static boolean on(){
		return Dungeon.sandbox && GamesInProgress.curSlot == SLOT;
	}

	/** Starts the fight, or starts it over. */
	public static void start(){
		Dungeon.deleteGame( SLOT, true );
		Dungeon.sandbox = true;
		Dungeon.bossCrawl = false;
		Dungeon.daily = Dungeon.dailyReplay = false;
		GamesInProgress.selectedClass = HeroClass.MAGE;
		GamesInProgress.curSlot = SLOT;
		Dungeon.hero = null;
		Dungeon.initSeed();
		starting = true;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	/** Called by InterlevelScene before a new run's first floor is built. */
	public static void beforeFloor(){
		if (!starting) return;
		if (!on()) { starting = false; return; }
		Dungeon.depth = 25;
		Dungeon.sandboxSpecial = FinalLevel::new;
	}

	/** And once the hero stands on it. */
	public static void afterFloor(){
		if (!starting) return;
		starting = false;
		if (!(Dungeon.level instanceof FinalLevel)) return;
		FinalLevel level = (FinalLevel) Dungeon.level;
		//the light has to hurt
		Dungeon.sandboxGod = false;
		Hero hero = Dungeon.hero;
		//the highest level, so nothing levels him up in the middle of it
		hero.lvl = Hero.MAX_LEVEL;
		hero.STR = STRENGTH;
		hero.updateHT( true );
		hero.HTBoost += HEALTH - hero.HT;
		hero.updateHT( true );
		hero.HP = hero.HT;
		Item bow = new SpiritBow().identify();
		if (bow.collect()) Dungeon.quickslot.setSlot( 0, bow );

		level.progress();
		hero.pos = START;
		level.occupyCell( hero );
		Dungeon.observe();
		for (Mob m : level.mobs.toArray( new Mob[0] )){
			//there is no game screen yet, so nobody else has given them their turns
			if (!Actor.all().contains( m )) Actor.add( m );
		}
	}
}
