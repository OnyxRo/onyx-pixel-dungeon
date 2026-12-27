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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuArm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuRoot;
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
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArmSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuArt;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuFx;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CthulhuEye;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.Camera;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import java.util.ArrayDeque;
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
        mendFloor();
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
        bundle.put("head", head);

    }
    /** 重新载入游戏后也可以工作 */
    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        worldTiles = bundle.contains("world_tiles") ? bundle.getString("world_tiles") : null;
        worldWater = bundle.contains("world_water") ? bundle.getString("world_water") : null;
        head = bundle.contains("head") && bundle.getBoolean("head");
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

    // ---- the floor breaks where something comes up through it

    //cells of floor that can fall
    private static boolean breakable( int c ){
        Level l = Dungeon.level;
        if (!l.insideMap( c ) || !l.passable[c] || l.solid[c] || l.pit[c] || fight_map[c] != F) return false;
        //the rim round his pit holds, or nobody could get at him
        return l.distance( c, CENTRE ) > 3 && l.heaps.get( c ) == null;
    }

    /** Whether this cell was floor and is void now. The hole is drawn over it (CthulhuFx.Voids). */
    public static boolean broken( int c ){
        return Dungeon.level instanceof FinalLevel && ((FinalLevel) Dungeon.level).pro != State.Default
                && c < fight_map.length && fight_map[c] == F && Dungeon.level.map[c] == V && !inHeadRow( c );
    }

    //the near half of the arena is all void while the hero is in his head
    private static boolean inHeadRow( int c ){
        return ((FinalLevel) Dungeon.level).head && c / WIDTH >= 26;
    }

    private Cthulhu boss(){
        for (Mob m : mobs.toArray( new Mob[0] )) if (m instanceof Cthulhu && m.isAlive()) return (Cthulhu) m;
        return null;
    }

    /** Every cell with a hole in it, the ones with a tentacle standing in them too. */
    public int[] holes(){
        ArrayList<Integer> at = new ArrayList<>();
        if (Dungeon.level != this) return new int[0];
        for (int c = 0; c < WIDTH * 41; c++) if (broken( c )) at.add( c );
        for (Mob m : mobs.toArray( new Mob[0] )) if (m instanceof CthulhuArm && !(m instanceof CthulhuRoot) && !broken( m.pos )) at.add( m.pos );
        int[] a = new int[at.size()];
        for (int i = 0; i < a.length; i++) a[i] = at.get( i );
        return a;
    }

    /** The cells something is about to come up through. */
    public int[] cracking(){
        Cthulhu b = boss();
        if (b == null) return new int[0];
        int[] up = b.aimed( Cthulhu.BURST ), row = b.aimed( Cthulhu.DRAG );
        if (up == null) up = new int[0];
        if (row == null || row.length == 0) return up;
        int[] a = java.util.Arrays.copyOf( up, up.length + 1 );
        a[up.length] = row[0];
        return a;
    }

    //nothing is lost down his holes or under one of the eight
    @Override
    public Heap drop( Item item, int cell ){
        if (locked && !head && pro != State.Default && (pit[cell] || inPit( cell ) || isTentacle( cell ))){
            int best = -1;
            for (int i = 0; i < length(); i++){
                if (!passable[i] || solid[i] || pit[i] || avoid[i]) continue;
                if (best < 0 || trueDistance( i, cell ) < trueDistance( best, cell )) best = i;
            }
            if (best >= 0) cell = best;
        }
        return super.drop( item, cell );
    }

    /** Whether somebody on foot can walk from one cell to another, whoever is in the way. */
    public static boolean reaches( int from, int to ){
        Level l = Dungeon.level;
        boolean[] seen = new boolean[l.length()];
        ArrayDeque<Integer> open = new ArrayDeque<>();
        open.add( from );
        seen[from] = true;
        while (!open.isEmpty()){
            int c = open.poll();
            if (c == to) return true;
            for (int n : PathFinder.NEIGHBOURS8){
                int d = c + n;
                if (!l.insideMap( d ) || seen[d] || !l.passable[d] || l.pit[d]) continue;
                seen[d] = true;
                open.add( d );
            }
        }
        return false;
    }

    //a cell of the rim, the hero can always get there and so to him
    private static final int RIM = CENTRE + WIDTH * 3;

    /** These cells fall into the void. It never cuts the hero off from him or from a tentacle that stands, a cell that would do
     *  that stays. Gives back the ones somebody stands on, they fall once that one is gone. */
    public static ArrayList<Integer> breakFloor( ArrayList<Integer> cells ){
        ArrayList<Integer> later = new ArrayList<>();
        if (!(Dungeon.level instanceof FinalLevel) || Dungeon.hero == null) return later;
        int hero = Dungeon.hero.pos;
        ArrayList<Integer> keep = new ArrayList<>();
        if (reaches( hero, RIM )) keep.add( RIM );
        for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
            if (m instanceof CthulhuArm && !(m instanceof CthulhuRoot) && m.isAlive() && reaches( hero, m.pos )) keep.add( m.pos );
        }
        boolean any = false;
        for (int c : cells){
            if (!breakable( c )) continue;
            if (Actor.findChar( c ) != null){
                later.add( c );
                continue;
            }
            int was = Dungeon.level.map[c];
            set( c, V );
            boolean cut = false;
            for (int k : keep) if (!reaches( hero, k )) cut = true;
            if (cut){
                set( c, was );
                continue;
            }
            any = true;
            GameScene.updateMap( c );
            if (Dungeon.level.heroFOV[c]) CellEmitter.get( c ).burst( Speck.factory( Speck.ROCK ), 3 );
        }
        if (any) Dungeon.observe();
        return later;
    }

    //a new world comes with a whole floor
    private void mendFloor(){
        if (pro == State.Default || Dungeon.level != this) return;
        Cthulhu b = boss();
        if (b != null) b.mended();
        for (int i = 0; i < length(); i++){
            if (fight_map[i] == F && map[i] == V){
                set( i, F );
                GameScene.updateMap( i );
            }
        }
        buildFlagMaps();
    }

    // ---- the room inside his head, down in the empty part of the map

    private static final int HEAD = WIDTH*49+20;
    private static final String HEAD_TILES = "environment/worlds/tiles_lovecraft_halls.png";
    private boolean head = false;

    private static float fromHead( int cell ){
        int x = cell % WIDTH - 20, y = cell / WIDTH - 49;
        return (float) Math.sqrt( x * x + y * y );
    }

    public static boolean inHead( int cell ){
        return fromHead( cell ) <= 5.4f;
    }

    /** The middle of that room, in the world and as cells counted from it. */
    public static com.watabou.utils.PointF headMiddle(){
        return new com.watabou.utils.PointF( HEAD % WIDTH * 16 + 8, HEAD / WIDTH * 16 + 8 );
    }

    public static int headCell( int dx, int dy ){
        return HEAD + dx + dy * WIDTH;
    }

    /** The hero is swallowed. His monsters are gone, allies wait in the arena. */
    public void openHead( Cthulhu boss ){
        head = true;
        for (Mob m : mobs.toArray( new Mob[0] )){
            if (m == boss || m.alignment == Char.Alignment.ALLY) continue;
            m.destroyWithoutRewards();
        }
        for (Blob b : blobs.values()) b.fullyClear();
        carveHead( true );
        moveHero( HEAD + WIDTH * 4 );
        loadWorld( HEAD_TILES, Assets.Environment.WATER_HALLS );
        CthulhuEye eye = new CthulhuEye();
        eye.pos = HEAD - WIDTH * 3;
        GameScene.add( eye );
    }

    /** And comes back out, beside the pit. */
    public void closeHead(){
        if (!head) return;
        head = false;
        for (Mob m : mobs.toArray( new Mob[0] )){
            if (inHead( m.pos ) && !(m instanceof Cthulhu)) m.destroyWithoutRewards();
        }
        for (Heap h : heaps.valueList()){
            //nothing dropped in there is lost
            if (!inHead( h.pos )) continue;
            for (Item i : h.items.toArray( new Item[0] )) drop( i, RIM );
            h.destroy();
        }
        for (Blob b : blobs.values()) b.fullyClear();
        carveHead( false );
        int to = RIM;
        for (int i = 0; i < length(); i++){
            if (Actor.findChar( to ) == null) break;
            if (passable[i] && !pit[i] && Actor.findChar( i ) == null && distance( i, CENTRE ) == 4) to = i;
        }
        moveHero( to );
        nextWorld();
    }

    private void carveHead( boolean open ){
        for (int i = 0; i < length(); i++){
            float d = fromHead( i );
            if (d <= 7) map[i] = !open ? V : d <= 5.4f ? F : Terrain.WALL;
            //the near half of the arena is out of sight from in there, even with the whole map revealed
            else if (i / WIDTH >= 26 && Actor.findChar( i ) == null && heaps.get( i ) == null) map[i] = open ? V : fight_map[i];
        }
        buildFlagMaps();
        cleanWalls();
        BArray.setFalse( visited );
        BArray.setFalse( mapped );
        GameScene.resetMap();
    }

    private void moveHero( int to ){
        Hero hero = Dungeon.hero;
        hero.interrupt();
        hero.pos = to;
        if (hero.sprite != null && hero.sprite.parent != null){
            hero.sprite.interruptMotion();
            hero.sprite.place( to );
            Camera.main.snapTo( hero.sprite.center() );
            GameScene.flash( 0xFFFFFF );
        }
        occupyCell( hero );
        Dungeon.observe();
        GameScene.updateFog();
    }

    private void lightUp(){
        //his attacks need to be seen coming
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
        mendFloor();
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
        visuals.add( new CthulhuFx.Voids( this ) );
        CthulhuArmSprite.sheet(); //painted now, not when the first one comes up
        if (pro == State.End){
            visuals.add( CthulhuSprite.remains() );
        }
        return visuals;
    }
}
