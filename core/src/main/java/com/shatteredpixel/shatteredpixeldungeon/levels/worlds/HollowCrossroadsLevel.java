package com.shatteredpixel.shatteredpixeldungeon.levels.worlds;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.RegularPainter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

//ported, hollow. Hollow Dungeon's Forgotten Crossroads (its HallownestLevel), the first big area under
//Dirtmouth. The mod's sewer sheet, rebuilt for this game's tile layout, with murky sewer water.
public class HollowCrossroadsLevel extends WorldLevel {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_hollowsewers.png";
	}

	@Override
	public String waterTex() {
		return "environment/water0.png";
	}

	@Override
	protected RegularPainter basePainter() {
		return new HallownestPainter();
	}

	@Override
	protected float grassFill() {
		return feeling == Feeling.GRASS ? 0.80f : 0.15f;
	}

	@Override
	protected int standardRooms( boolean forceMax ) {
		//6 to 9, as the mod had
		if (forceMax) return 9;
		return 6 + Random.chances(new float[]{2, 3, 3, 1});
	}

	@Override
	protected int specialRooms( boolean forceMax ) {
		if (forceMax) return 3;
		return 1 + Random.chances(new float[]{2, 4, 4});
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		//the mod put Cornifer the mapmaker by the entrance of Forgotten Crossroads
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Cornifer.place( this );
	}

	@Override
	protected MusicSet musicSet() {
		return MusicSet.SEWERS;
	}

	@Override
	protected Ambience ambience() {
		return Ambience.SEWERS;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get( HollowCrossroadsLevel.class, "water_name" );
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.EMPTY_DECO: return Messages.get( HollowCrossroadsLevel.class, "empty_deco_desc" );
			case Terrain.BOOKSHELF:  return Messages.get( HollowCrossroadsLevel.class, "bookshelf_desc" );
			default: return super.tileDesc( tile );
		}
	}
}
