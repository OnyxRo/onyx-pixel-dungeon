/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. A visual that calls something back a few times
 * over the next couple of seconds, used to spread a boss's volley out instead of firing it all in
 * one frame.
 *
 * Changes from the mod. The mod hung it off Dungeon.hero.sprite.parent with no check, which is
 * null in a headless run and in the moment before the scene is built. The callbacks here do real
 * things (healing, debuffs, bolts), so when there is nowhere to draw they are simply run at once
 * and the game state ends up the same.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Visual;
import com.watabou.utils.Callback;

import java.util.Arrays;
import java.util.LinkedList;

public class RepeatedCallback extends Visual {

	public RepeatedCallback() {
		super(0, 0, 0, 0);
	}

	private LinkedList<Float> times;
	private float time = 0;
	private int count;
	private float step;
	private boolean simple = false;
	private Callback callback;

	/** Where these visuals live, or null in a headless run and before the scene exists. */
	private static Group layer(){
		if (Dungeon.hero == null || Dungeon.hero.sprite == null) return null;
		return Dungeon.hero.sprite.parent;
	}

	private static void runNow( int repeats, Callback callback ){
		if (callback == null) return;
		for (int i = 0; i < repeats; i++){
			callback.call();
		}
	}

	public static void executeChain(float[] triggerTimes, Callback callback){
		Group layer = layer();
		if (layer == null){
			runNow(triggerTimes.length, callback);
			return;
		}
		RepeatedCallback rc = new RepeatedCallback();
		rc.initChain(triggerTimes, callback);
		layer.add(rc);
	}

	public static void executeChain(float step, int repeats, Callback callback){
		Group layer = layer();
		if (layer == null){
			runNow(repeats, callback);
			return;
		}
		RepeatedCallback rc = new RepeatedCallback();
		rc.initSimple(step, repeats, callback);
		layer.add(rc);
	}

	private void initChain(float[] triggerTimes, Callback callback){
		Arrays.sort(triggerTimes);
		times = new LinkedList<>();
		for (float t : triggerTimes){
			times.add(t);
		}
		count = triggerTimes.length;
		simple = false;
		this.callback = callback;
	}

	private void initSimple(float step, int repeats, Callback callback){
		this.step = step;
		this.count = repeats;
		this.callback = callback;
		this.simple = true;
		this.time = step;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (count <= 0 || (!simple && (times == null || times.isEmpty()))){
			times = null;
			killAndErase();
			return;
		}
		if (simple){
			if (time > step){
				time -= step;
				--count;
				if (callback != null) callback.call();
			}
		} else {
			float current = times.getFirst();
			if (time > current){
				--count;
				if (callback != null) callback.call();
				times.removeFirst();
			}
		}
	}
}
