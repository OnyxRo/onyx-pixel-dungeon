package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

//Thief PD (hoto-mocha), a Shattered 2.0.2 mod where every ordinary monster is a thief. Eight kinds
//(plain, bandit, blind, cripple, electric, fire, ice, water), each in five strengths, one per region.
//Here it is the game mode Thieves Only. While it is on, every floor's monster rotation (any world)
//is the mod's table for the floor's depth. Bosses and quest monsters are left alone, as in the mod.
public class ThiefPD {

	public static final String MOD = "Thief Pixel Dungeon";

	public static final String THIEVES = "thief_thieves";

	public static void register(){
		GameModes.register(THIEVES, MOD, 1, null);
	}

	public static boolean on(){
		return !ModsUnlock.locked() && GameModes.on(THIEVES);
	}

	//the mod's Bestiary, one strength of each kind per region, plus its rare stronger thief
	public static ArrayList<Class<? extends Mob>> rotation( int depth ){
		ArrayList<Class<? extends Mob>> mobs;
		if (depth <= 5) {
			mobs = new ArrayList<>(Arrays.asList(
					Thief_1.class, FireThief_1.class, ElectricThief_1.class,
					CrippleThief_1.class, WaterThief_1.class, BlindThief_1.class,
					IceThief_1.class, Bandit_1.class));
		} else if (depth <= 10) {
			mobs = new ArrayList<>(Arrays.asList(
					Thief_2.class, FireThief_2.class, ElectricThief_2.class,
					CrippleThief_2.class, WaterThief_2.class, BlindThief_2.class,
					IceThief_2.class, Bandit_2.class));
		} else if (depth <= 15) {
			mobs = new ArrayList<>(Arrays.asList(
					Thief_3.class, FireThief_3.class, ElectricThief_3.class,
					CrippleThief_3.class, WaterThief_3.class, BlindThief_3.class,
					IceThief_3.class, Bandit_3.class));
		} else if (depth <= 20) {
			mobs = new ArrayList<>(Arrays.asList(
					Thief_4.class, FireThief_4.class, ElectricThief_4.class,
					CrippleThief_4.class, WaterThief_4.class, BlindThief_4.class,
					IceThief_4.class, Bandit_4.class));
		} else {
			mobs = new ArrayList<>(Arrays.asList(
					Thief_5.class, FireThief_5.class, ElectricThief_5.class,
					CrippleThief_5.class, WaterThief_5.class, BlindThief_5.class,
					IceThief_5.class, Bandit_5.class));
		}
		if (Random.Float() < 0.025f) {
			switch (depth) {
				case 4:  mobs.add(Thief_2.class); break;
				case 9:  mobs.add(Thief_3.class); break;
				case 14: mobs.add(Thief_4.class); break;
				case 19: mobs.add(Thief_5.class); break;
				default: break;
			}
		}
		Random.shuffle(mobs);
		return mobs;
	}
}
