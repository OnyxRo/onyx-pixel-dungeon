package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CthulhuEndScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//What Cthulhu's eye gives a hero who lets it live. It can end the run, and once on every floor it shows the whole floor and
//everything on it
public class EyeOfYendor extends Item {

	public static final String AC_LOOK = "LOOK", AC_END = "END";

	{
		//borrowed picture, Onyx is drawing his own
		image = ItemSpriteSheet.EYE_OF_WISDOM;
		unique = true;
		defaultAction = AC_LOOK;
	}

	//the floor it last looked over
	private int looked = -1;

	private static int here(){
		return Dungeon.depth * 100 + Dungeon.branch;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> a = super.actions( hero );
		a.add( AC_LOOK );
		//in a boss crawl the run ends at the last boss, wherever this one stood
		if (!Dungeon.bossCrawl) a.add( AC_END );
		return a;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_END )) CthulhuEndScene.show( true );
		if (action.equals( AC_LOOK )){
			if (looked == here()){
				GLog.w( Messages.get( this, "looked" ) );
				return;
			}
			looked = here();
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (!Dungeon.level.discoverable[i]) continue;
				Dungeon.level.mapped[i] = true;
				if ((Terrain.flags[Dungeon.level.map[i]] & Terrain.SECRET) != 0){
					Dungeon.level.discover( i );
					GameScene.discoverTile( i, Dungeon.level.map[i] );
				}
			}
			Buff.affect( hero, MindVision.class, 20f );
			Dungeon.observe();
			GameScene.updateFog();
			Sample.INSTANCE.play( Assets.Sounds.READ );
			GLog.p( Messages.get( this, "look" ) );
			hero.spendAndNext( 1f );
		}
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "looked", looked );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		looked = bundle.getInt( "looked" );
	}
}
