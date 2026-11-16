/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2018 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SarkazCenturion;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.HashSet;

public class ArknightsSewerBossLevel extends Level {

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

    //private static final int WIDTH = 13;
    //private static final int HEIGHT = 24;

    private static final int WIDTH = 15;
    private static final int HEIGHT = 25;

    public static Mob boss;

    private static final Rect entry = new Rect(2, 14, 13, 25);
    private static final Rect arena = new Rect(2, 2, 13, 13);

    private static final int bottomDoor = 7 + (arena.bottom) * WIDTH;
    private static final int topDoor = 7 + WIDTH; //(2,7)

    private boolean triggered = false;

    private static final String TRIGGERED	= "triggered";

    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle( bundle );
        bundle.put( TRIGGERED, triggered );
    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle( bundle );
        triggered = bundle.getBoolean( TRIGGERED );
    }

    @Override
    protected boolean build() {

        setSize(WIDTH, HEIGHT);

        //entrance room
        Painter.fill(this, entry, Terrain.WALL);
        Painter.fill(this, entry, 1, Terrain.BOOKSHELF);
        Painter.fill(this, entry, 2, Terrain.EMPTY);

        Painter.fill(this, entry.left+3, entry.top+3, 1, 5, Terrain.WALL);
        Painter.fill(this, entry.right-4, entry.top+3, 1, 5, Terrain.WALL);

        Point c = entry.center();

        Painter.fill(this, c.x-1, c.y-2, 3, 1, Terrain.STATUE);
        Painter.fill(this, c.x-1, c.y, 3, 1, Terrain.STATUE);
        Painter.fill(this, c.x-1, c.y+2, 3, 1, Terrain.STATUE);
        Painter.fill(this, c.x, entry.top+1, 1, 6, Terrain.EMPTY_SP);

        Painter.set(this, c.x, entry.top, Terrain.EMPTY);
        Painter.set(this, c.x, entry.top - 1, Terrain.DOOR);


        int entrance = c.x + (c.y+3)*width();
        Painter.set(this, entrance, Terrain.ENTRANCE);
        this.entrance = entrance;

        //Arena room
        Painter.fill(this, arena,Terrain.EMPTY);

        Painter.fill(this, arena, 4, Terrain.EMPTY_SP);

        c = arena.center();
        Painter.set(this, c.x-3, c.y - 3, Terrain.WALL);
        Painter.set(this, c.x, c.y - 3, Terrain.WALL_DECO);
        Painter.set(this, c.x+3, c.y - 3, Terrain.WALL);

        Painter.set(this, c.x-3, c.y, Terrain.WALL_DECO);
        Painter.set(this, c.x+3, c.y, Terrain.WALL_DECO);

        Painter.set(this, c.x-3, c.y + 3, Terrain.WALL);
        Painter.set(this, c.x, c.y + 3, Terrain.WALL_DECO);
        Painter.set(this, c.x+3, c.y + 3, Terrain.WALL);

        //Painter.set(this, c.x, arena.top, Terrain.LOCKED_DOOR);
        exit = topDoor;
        map[exit] = Terrain.LOCKED_EXIT;

        return true;
    }

    @Override
    public String tilesTex() {
        return Assets.Sprites.TILES_SEWERS;
    }

    @Override
    public String waterTex() {
        return Assets.Sprites.WATER_SEWERS;
    }


    @Override
    public Mob createMob() {
        return null;
    }

    public Actor respawner() {
		return null;
	}

    @Override
    protected void createMobs() {} //do nothing
	@Override
	protected void createItems() {
        java.util.ArrayList<Item> itemList = Bones.get(); Item item = (itemList == null || itemList.isEmpty()) ? null : itemList.get(0);
        if (item != null) {
            int pos;
            do {
                pos = randomRespawnCell( null );
            } while (pos == entrance);
            drop( item, pos ).type = Heap.Type.REMAINS;
        }else {
            Item toDrop = Generator.random();
            int pos;
            do {
                pos = randomRespawnCell( null );
            } while (pos == entrance);
            mobs.add( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic.spawnAt( pos, toDrop ) );
        }
	}

    @Override
    public int randomRespawnCell( Char ch ) {
        int cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
        while (!passable[cell]){
            cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
        }
        return cell;
    }
	
	public void seal() {
		if (entrance != 0) {
			super.seal();
			
			set( entrance, Terrain.EMPTY );
			GameScene.updateMap( entrance );

            set( bottomDoor, Terrain.LOCKED_DOOR );
            GameScene.updateMap( bottomDoor );
            Dungeon.observe();
		}
	}
	
	public void unseal() {
        super.unseal();

        set( entrance, Terrain.ENTRANCE );
        GameScene.updateMap( entrance );

        set( bottomDoor, Terrain.DOOR );
        GameScene.updateMap( bottomDoor );

        for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
            if(m instanceof SarkazCenturion.DerivativeOriginiumSlug || m instanceof SarkazCenturion.DerivativeDublinnScout){
                m.die(null);
            }
        }

        Dungeon.observe();
	}

    @Override
    public void occupyCell( Char ch ) {

        super.occupyCell( ch );

        int cell = ch.pos;

        if (!triggered && map[bottomDoor] != Terrain.LOCKED_DOOR //&& map[topDoor] == Terrain.LOCKED_DOOR
                && cell == arena.center().x + arena.center().y * WIDTH && ch == Dungeon.hero) {

            triggered = true;

            seal();

            boss = new SarkazCenturion();

            boss.state = boss.WANDERING;
            boss.pos = getSummoningPos();
            if (boss.pos == -1) boss.pos = arena.center().x + (arena.top + 1) * WIDTH;
            GameScene.add( boss );
            boss.beckon(Dungeon.hero.pos);

            boss.yell( Messages.get( SarkazCenturion.class, "notice" ) );
            if (heroFOV[boss.pos] && boss.sprite != null && boss.sprite.parent != null) {
                boss.sprite.alpha( 0 );
                boss.sprite.parent.add( new AlphaTweener( boss.sprite, 1, 0.1f ) );
            }
        }
    }

	/** Two originium slugs join the fight when the centurion flies into a rage. */
	public void onBerserkBegin()
    {
        for(int i=0;i<2;i++){
            summon( new SarkazCenturion.DerivativeOriginiumSlug() );
        }
    }

	/** Two Dublinn scouts join the fight when the rage wears off. */
    public void onBerserkEnd()
    {
        for(int i=0;i<2;i++){
            summon( new SarkazCenturion.DerivativeDublinnScout() );
        }
    }

    private void summon( Mob m ){
        int cell = getSummoningPos();
        if (cell == -1) return;
        m.state = m.WANDERING;
        m.pos = cell;
        GameScene.add( m );
        m.beckon(Dungeon.hero.pos);
        if (heroFOV[cell] && m.sprite != null && m.sprite.parent != null) {
            m.notice();
            m.sprite.alpha( 0 );
            m.sprite.parent.add( new AlphaTweener( m.sprite, 1, 0.1f ) );
        }
    }

    static final HashSet<Integer> positions = new HashSet<>();

    static {
        int k;
        for (int i = 2;i < 12;i++) {
            //3,2 to 3,12
            k = i + 3 * WIDTH;
            positions.add(k);

            //3,2 to 13,2
            k = 2 + (i + 1) * WIDTH;
            positions.add(k);

            //3,12 to 13,12
            k = 12 + (i + 1) * WIDTH;
            positions.add(k);

            //13,2 to 13,12
            k = i + 13 * WIDTH;
            positions.add(k);
        }

    }

    public int getSummoningPos(){

        for(int i = 0;i<10;i++)
        {
            int temp = Random.element(positions);
            if(Actor.findChar(temp)==null && !solid[temp]){
                return temp;
            }
        }
            return -1;//this should not happen
    }
}
