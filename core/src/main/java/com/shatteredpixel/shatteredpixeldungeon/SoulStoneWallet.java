/*
 * Smashed PD, the wallet that outlives a run. Souls and the abilities they bought are kept in their
 * own file in the save folder, not in the run, so they survive a death and a new game.
 */
package com.shatteredpixel.shatteredpixeldungeon;

import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class SoulStoneWallet {

	private static final String WALLET_FILE = "smashed_wallet.dat";
	private static final String SOUL_STONES = "soul_stones";
	private static final String ABILITIES = "abilities";

	private static boolean loaded = false;
	public static boolean saveNeeded = false;

	public static int soulStones;

	private static final Set<SmashedSouls.Ability> bought = new LinkedHashSet<>();

	public static void loadGlobal(){
		if (loaded) return;

		Bundle bundle;
		try {
			bundle = FileUtils.bundleFromFile( WALLET_FILE );
		} catch (IOException e){
			bundle = new Bundle();
		}

		soulStones = bundle.getInt( SOUL_STONES );
		bought.clear();
		if (bundle.contains( ABILITIES )){
			for (String name : bundle.getStringArray( ABILITIES )){
				try {
					bought.add( SmashedSouls.Ability.valueOf( name ) );
				} catch (IllegalArgumentException e){
					//an ability that no longer exists, drop it quietly
				}
			}
		}

		loaded = true;
	}

	public static void saveGlobal(){
		if (!saveNeeded) return;

		Bundle bundle = new Bundle();
		bundle.put( SOUL_STONES, soulStones );

		ArrayList<String> names = new ArrayList<>();
		for (SmashedSouls.Ability a : bought) names.add( a.name() );
		bundle.put( ABILITIES, names.toArray( new String[0] ) );

		try {
			FileUtils.bundleToFile( WALLET_FILE, bundle );
			saveNeeded = false;
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public static boolean unlocked( SmashedSouls.Ability ability ){
		loadGlobal();
		return bought.contains( ability );
	}

	public static void unlock( SmashedSouls.Ability ability ){
		loadGlobal();
		bought.add( ability );
	}

	public static Set<SmashedSouls.Ability> unlocked(){
		loadGlobal();
		return Collections.unmodifiableSet( bought );
	}

	//picking a soul stone up
	public static void gain( int amount ){
		loadGlobal();
		soulStones += amount;
		saveNeeded = true;
		saveGlobal();
	}

	//the sandbox and the tests need a way back to nothing
	public static void reset(){
		loadGlobal();
		soulStones = 0;
		bought.clear();
		saveNeeded = true;
		saveGlobal();
	}
}
