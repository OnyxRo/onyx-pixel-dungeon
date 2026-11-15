package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Forgetful;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

//Clover PD (sethoscope). Its Forgetful challenge is a game mode here, off unless picked in the Game modes window.
//The hero carries the Forgetful buff for the whole run and now and then forgets a known potion or scroll.
public class CloverPD {

	public static final String MOD = "Clover Pixel Dungeon";

	public static final String FORGETFUL = "clover_forgetful";

	public static void register(){
		GameModes.register(FORGETFUL, MOD, 1, null);
	}

	public static void onStart( Hero hero ){
		if (ModsUnlock.locked() || !GameModes.on(FORGETFUL)) return;
		Buff.affect(hero, Forgetful.class);
	}
}
