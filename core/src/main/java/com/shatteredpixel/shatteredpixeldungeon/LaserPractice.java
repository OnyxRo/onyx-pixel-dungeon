package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.FinalLevel;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;

//The title screen's Laser fight button (Onyx, 2026-12-27). It goes straight to the last part of Cthulhu's fight, inside his
//head with the eye already looking. It is a sandbox run in a save slot of its own that no list shows, written over every
//time, so it never takes a slot from a saved game and never earns badges or a place in the rankings
public class LaserPractice {

	//far past GamesInProgress.MAX_SLOTS
	public static final int SLOT = 999;
	//what a hero who walked down here would be
	private static final int LEVEL = 24;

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
		Dungeon.hero.lvl = LEVEL;
		Dungeon.hero.updateHT( true );
		Dungeon.hero.HP = Dungeon.hero.HT;

		level.progress();
		level.cthulhuWakes();
		for (Mob m : level.mobs.toArray( new Mob[0] )) if (m instanceof Cthulhu) ((Cthulhu) m).swallowNow();
		for (Mob m : level.mobs.toArray( new Mob[0] )){
			if (m instanceof CthulhuEye) ((CthulhuEye) m).look();
			//there is no game screen yet, so nobody else has given them their turns
			if (!Actor.all().contains( m )) Actor.add( m );
		}
	}
}
