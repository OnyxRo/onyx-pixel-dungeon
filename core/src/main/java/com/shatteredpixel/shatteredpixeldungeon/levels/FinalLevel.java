package com.shatteredpixel.shatteredpixeldungeon.levels;


import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ChronosSkull;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HeavenDoor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhantomSpirit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GroundStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WaterFlower;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FlameDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WindSwarm;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArt;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;


public class FinalLevel extends Level{

    public State pro;

    public State pro(){
        return pro;
    }




    //地图状态
    public enum State {
        Default,
        BrokenSeal,
        PillarsNext,
        PillarsFinal,
        Cthulhu,
        End,
        WHAT,
    }

    //BrokenSeal is the sealed arena with him asleep, PillarsNext and PillarsFinal only come out of saves made when
    //septium pillars stood here (taken out by Onyx, 2026-12-25)
    public void progress() {
        if (pro != State.Default) return;
        seal();
        pro = State.BrokenSeal;
    }


    {
        color1 = 0x801500;
        color2 = 0xa68521;

        viewDistance = Math.min(4, viewDistance);
    }

    //every roar of his gives the ground another world's look, kept in the save
    private String worldTiles = null, worldWater = null;

    @Override
    public String tilesTex() {
        return worldTiles != null ? worldTiles : Assets.Environment.TILES_HALLS;
    }

    @Override
    public String waterTex() {
        return worldWater != null ? worldWater : Assets.Environment.WATER_HALLS;
    }

    //The worlds whose floor looks right here, picked by eye. The others are too bright to see his targets on, or their
    //tiles do not fit this arena and look broken
    public static final String[] GROUNDS = {
            "necropolis", "spider_nest", "coldhouse", "citadel", "frost_archive", "gothic_castle",
            "arrangedtemple", "arena",
            "diedlands", "abyssalcaves", "dragonlair", "towermages", "deep_forest", "deep_gnoll",
            "spacebase_engineeringdeck", "sps_magiccave", "hallow", "hollowsewers"
    };

    /** The ground turns into another world's, never the one it already is. */
    public void nextWorld(){
        String tiles;
        do {
            tiles = "environment/worlds/tiles_" + Random.element( GROUNDS ) + ".png";
        } while (tiles.equals( tilesTex() ));
        loadWorld( tiles, Assets.Environment.WATER_HALLS );
    }

    public void loadWorld( String tiles, String water ){
        worldTiles = tiles;
        worldWater = water;
        GameScene.retexture();
    }

    private static final int F = Terrain.EMPTY;
    private static final int V = Terrain.CHASM;
    private static final int S = Terrain.ENTRANCE;
    private static final int B = Terrain.STATUE;
    private static final int C = Terrain.PEDESTAL;


    public static int finalphase = 1;
    private static final int WIDTH = 41;
    private static final int HEIGHT = 57;

    private static final int[] code_map = {
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,C,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,C,F,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,F,C,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,F,F,F,F,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,F,F,F,F,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,V,F,F,F,F,B,F,F,F,B,F,F,F,F,V,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,B,F,F,F,F,F,F,B,B,B,F,F,F,F,F,F,B,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,
            V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,
            V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,
            V,V,V,V,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,V,V,V,V,
            V,V,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,V,V,
            V,C,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,C,V,
            V,V,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,V,V,
            V,V,V,V,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,V,V,V,V,
            V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,
            V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,
            V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,B,F,F,F,F,F,F,B,B,B,F,F,F,F,F,F,B,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,V,F,F,F,F,B,F,F,F,B,F,F,F,F,V,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,F,F,F,F,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,F,F,F,F,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,C,F,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,F,C,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,S,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
    };

    private static final int[] fight_map = {
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,C,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,C,F,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,F,C,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,F,F,F,F,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,F,F,F,F,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,V,F,F,F,F,B,F,F,F,B,F,F,F,F,V,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,B,F,F,F,F,F,F,B,B,B,F,F,F,F,F,F,B,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,
            V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,
            V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,
            V,V,V,V,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,V,V,V,V,
            V,V,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,V,V,
            V,C,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,C,V,
            V,V,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,V,V,
            V,V,V,V,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,V,V,V,V,
            V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,
            V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,
            V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,F,F,F,F,F,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,B,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,B,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,B,F,F,F,F,F,F,B,B,B,F,F,F,F,F,F,B,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,F,F,F,F,F,V,F,F,F,F,B,F,F,F,B,F,F,F,F,V,F,F,F,F,F,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,F,F,F,F,V,V,V,F,F,F,F,F,F,F,F,F,F,F,F,F,V,V,V,F,F,F,F,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,C,F,V,V,V,V,V,V,B,F,F,F,F,F,F,F,F,F,B,V,V,V,V,V,V,F,C,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,B,F,F,F,F,F,B,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,F,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,F,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
            V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,V,
    };


    public static int getWidth() {
        return WIDTH;
    }

    @Override
    protected boolean build() {
        setSize(WIDTH, HEIGHT);
        map = code_map.clone();

        this.entrance = WIDTH*52 + 20;
        exit = 0;
        pro = State.Default;
        return true;
    }

    @Override
    protected void createMobs() {

    }

    @Override
    protected void createItems() {

    }

    @Override
    public void occupyCell( Char ch) {

        super.occupyCell( ch );

        if (map[entrance] == Terrain.ENTRANCE && ch == Dungeon.hero
                && Dungeon.level.distance(ch.pos,entrance) >= 13) {
            progress();
        }
    }

    //The monsters he dreams of, Abyssalnite's own for this fight (Bestiary.getTownMobRotation). Now and then a chronos
    //skull, heaven door or phantom spirit comes instead
    public static Mob arenaMob(){
        float r = Random.Float();
        if (r < 0.03f) return new ChronosSkull();
        if (r < 0.06f) return new HeavenDoor();
        if (r < 0.09f) return new PhantomSpirit();
        switch (Random.Int( 4 )){
            case 0: return new GroundStatue();
            case 1: return new WaterFlower();
            case 2: return new FlameDemon();
            default: return new WindSwarm();
        }
    }

    /** 我们需要存储延时器保证它退出游戏再次进入后也可以正常工作 */
    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        if (pro != null) bundle.put("fight_state", pro); //abyssalnite never saved it, a reload lost the fight's progress
        if (worldTiles != null) bundle.put("world_tiles", worldTiles);
        if (worldWater != null) bundle.put("world_water", worldWater);

    }
    /** 重新载入游戏后也可以工作 */
    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        worldTiles = bundle.contains("world_tiles") ? bundle.getString("world_tiles") : null;
        worldWater = bundle.contains("world_water") ? bundle.getString("world_water") : null;
        if (bundle.contains("fight_state")) pro = bundle.getEnum("fight_state", State.class);
        else if (locked) pro = State.BrokenSeal; //older saves
        if (pro == State.PillarsNext || pro == State.PillarsFinal) pro = State.BrokenSeal;
        buildFlagMaps(); //again, now the fight state is known
        if (pro != State.Default) lightUp();
    }

    //Boss monsters of his horde (Goo, the slime kings and so on) seal and unseal the floor they are on. Only his own fight
    //may do that here, or one of them opens the arena early, or calls a second Cthulhu once he is dead
    @Override
    public void unseal(){
        if (pro != State.Default && pro != State.End) return;
        super.unseal();
    }

    @Override
    public void seal(){
        if (pro != State.Default) return;
        super.seal();
        Cthulhu god= new Cthulhu();
        god.pos = WIDTH*21+20;
        GameScene.add(god);

        changeMap(fight_map);

        lightUp();
    }




    //Cthulhu's pit. The 5x5 pit and the cells of his eight floor tentacles cannot be walked on while he lives.
    private static final int CENTRE = WIDTH*21+20;
    private static boolean inPit( int cell ){
        int x = cell % WIDTH, y = cell / WIDTH;
        return x >= 18 && x <= 22 && y >= 19 && y <= 23;
    }

    private static boolean isTentacle( int cell ){
        for (int[] t : CthulhuArt.TENTACLES){
            if (cell == (t[1] / 16) * WIDTH + t[0] / 16) return true;
        }
        return false;
    }

    private boolean bossAlive(){
        return pro != State.End;
    }

    //a tap anywhere on his body attacks him
    public static int aimAt( int cell ){
        if (!(Dungeon.level instanceof FinalLevel) || !((FinalLevel) Dungeon.level).bossAlive() || !inPit( cell )) return cell;
        Char ch = Actor.findChar( CENTRE );
        return ch instanceof Cthulhu ? CENTRE : cell;
    }

    @Override
    public void buildFlagMaps() {
        super.buildFlagMaps();
        for (int i = 0; i < length(); i++){
            if (bossAlive() && (inPit( i ) || isTentacle( i ))){
                passable[i] = false;
                avoid[i] = false;
            }
        }
    }

    //Over the edge the hero catches hold and climbs back to the nearest floor, hurt, instead of falling a floor. Called
    //from Chasm.heroFall
    public boolean voidFall( int pos ){
        if (!locked || !bossAlive()) return false;
        Hero hero = Dungeon.hero;
        int best = -1;
        for (int i = 0; i < length(); i++){
            if (!passable[i] || avoid[i] || pit[i] || (Actor.findChar( i ) != null && Actor.findChar( i ) != hero)) continue;
            if (best < 0 || trueDistance( i, pos ) < trueDistance( best, pos )) best = i;
        }
        if (best < 0) return false;
        hero.interrupt();
        int from = hero.pos;
        hero.pos = best;
        if (hero.sprite != null && hero.sprite.parent != null){
            if (from != best) Actor.add( new Pushing( hero, from, best ) );
            else hero.sprite.place( best );
        }
        occupyCell( hero );
        Dungeon.observe();
        GameScene.updateFog();
        GLog.n( Messages.get( Cthulhu.class, "voidfall" ) );
        hero.damage( Math.max( 1, hero.HT / 6 ), Chasm.class );
        if (!hero.isAlive()) Dungeon.fail( Chasm.class );
        return true;
    }

    /** No monster of his moves itself or the hero by teleporting (Onyx, 2026-12-25). The hero's own scrolls still work. */
    public static boolean noTeleport(){
        if (!(Dungeon.level instanceof FinalLevel) || !Dungeon.level.locked) return false;
        Actor now = Actor.current();
        return now instanceof Mob && ((Mob) now).alignment == Char.Alignment.ENEMY;
    }

    private void lightUp(){
        //his slams need to be seen coming
        viewDistance = 8;
        if (Dungeon.hero != null && Dungeon.level == this) Dungeon.hero.viewDistance = viewDistance;
    }

    //he has been hurt enough to wake
    public void cthulhuWakes(){
        pro = State.Cthulhu;
        Dungeon.observe();
    }

    //opens the pit and puts the way to the Yendor hall where he was
    public void cthulhuDefeated(){
        pro = State.End;
        unseal();
        map[CENTRE] = Terrain.EXIT;
        exit = CENTRE;
        transitions.add( new LevelTransition( this, CENTRE, LevelTransition.Type.REGULAR_EXIT, 26, 0, LevelTransition.Type.REGULAR_ENTRANCE ) );
        buildFlagMaps();
        GameScene.updateMap( CENTRE );
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        visuals.add( new Image( CthulhuSprite.DIR + "pit.png" ) {{ x = CthulhuArt.PIT_X; y = CthulhuArt.PIT_Y; }} );
        if (pro == State.End){
            visuals.add( CthulhuSprite.remains() );
        }
        return visuals;
    }
}
