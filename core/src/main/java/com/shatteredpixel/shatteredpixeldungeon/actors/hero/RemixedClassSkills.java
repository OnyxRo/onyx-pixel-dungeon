/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * Re-Remixed Dungeon, by QuasiStellar, ported into Onyx's Pixel Dungeon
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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ModsUnlock;
import com.shatteredpixel.shatteredpixeldungeon.RemixedLayout;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EarthImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.DewVial;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import static com.shatteredpixel.shatteredpixeldungeon.actors.hero.RemixedSkills.Skill;

//reremixed, the skills Re-Remixed Dungeon gives Shattered's Warrior, Mage, Rogue and Huntress.
//Only in a run with the "Re-Remixed skills" game mode on, and never while the mods are locked.
//They share the Skills button and the blue mana bar with the Necromancer and the Gnoll (RemixedSkills).
//Mana as in the mod. The Warrior trades health for it with Overcoming, the Mage gains 1 every 10 turns,
//the Rogue gains 1 a turn while invisible and loses 1 every 2 turns otherwise, the Huntress's mana is her dew vial.
public class RemixedClassSkills {

	public static final int WARRIOR_MANA = 20;
	public static final int MAGE_MANA = 100;
	public static final int ROGUE_MANA = 20;
	public static final int HUNTRESS_MANA = 20;

	public static boolean on(){
		return !ModsUnlock.locked() && RemixedLayout.skillsOn();
	}

	public static boolean has( Hero hero ){
		if (hero == null || !on()) return false;
		switch (hero.heroClass){
			case WARRIOR: case MAGE: case ROGUE: case HUNTRESS: return true;
			default: return false;
		}
	}

	public static Skill[] skills( Hero hero ){
		if (!has(hero)) return null;
		switch (hero.heroClass){
			case WARRIOR: return new Skill[]{Skill.OVERCOMING, Skill.HEADBUTT, Skill.BATTLECRY};
			case MAGE: return new Skill[]{Skill.RECHARGE, Skill.FLOCK, Skill.DEVASTATION};
			case ROGUE: return new Skill[]{Skill.THEFT, Skill.BYPASS, Skill.ILLUSION};
			default: return new Skill[]{Skill.PIERCING, Skill.FLOWERFIRE, Skill.BLAST};
		}
	}

	public static void initHero( Hero hero ){
		if (!has(hero)) return;
		switch (hero.heroClass){
			case WARRIOR: hero.MAX_MP = WARRIOR_MANA; break;
			case MAGE: hero.MAX_MP = MAGE_MANA; break;
			case ROGUE: hero.MAX_MP = ROGUE_MANA; break;
			default: hero.MAX_MP = HUNTRESS_MANA; break;
		}
		hero.MP = 0;
		Buff.affect(hero, RemixedSkills.SkillAction.class);
	}

	//the Huntress's mana is her dew vial
	public static void syncMana( Hero hero ){
		if (!has(hero) || hero.heroClass != HeroClass.HUNTRESS) return;
		DewVial vial = hero.belongings.getItem(DewVial.class);
		hero.MP = vial == null ? 0 : Math.min(hero.MAX_MP, vial.volume());
	}

	//returns true when it handled the change
	public static boolean earnMana( Hero hero, int amount ){
		if (!has(hero) || hero.heroClass != HeroClass.HUNTRESS) return false;
		DewVial vial = hero.belongings.getItem(DewVial.class);
		if (vial != null) vial.addVolume(amount);
		syncMana(hero);
		return true;
	}

	//one turn of the Skills buff. The Mage's slow refill and the Rogue's stealth mana
	public static void tick( Hero hero, RemixedSkills.SkillAction counter ){
		if (!has(hero) || !hero.isAlive()) return;
		if (hero.heroClass == HeroClass.MAGE){
			if (++counter.turns >= 10){
				counter.turns = 0;
				if (hero.MP < hero.MAX_MP) RemixedSkills.earnMana(hero, 1);
			}
		} else if (hero.heroClass == HeroClass.ROGUE){
			if (hero.invisible > 0){
				RemixedSkills.earnMana(hero, 1);
				counter.turns = 0;
			} else if (++counter.turns >= 2){
				counter.turns = 0;
				RemixedSkills.earnMana(hero, -1);
			}
		}
	}

	public static boolean visible( Hero hero, Skill s ){
		switch (s){
			case OVERCOMING:
				return hero.HP > 5;
			case HEADBUTT:
				for (Mob m : Dungeon.level.mobs){
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(hero.pos, m.pos)) return true;
				}
				return false;
			case BYPASS:
				for (Mob m : Dungeon.level.mobs){
					if (m.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) return true;
				}
				return false;
			default:
				return true;
		}
	}

	//runs a skill from the Skills window. Targeted skills ask for a cell first
	public static boolean use( Hero hero, Skill s ){
		switch (s){
			case OVERCOMING: return overcoming(hero);
			case BATTLECRY: return battlecry(hero);
			case RECHARGE: return recharge(hero);
			case DEVASTATION: return devastation(hero);
			default:
				GameScene.selectCell(new Target(s));
				return true;
		}
	}

	//a targeted skill on a cell, also what the headless test calls
	public static boolean useAt( Hero hero, Skill s, int cell ){
		if (!RemixedSkills.canUse(hero, s)) return false;
		switch (s){
			case HEADBUTT: return headbutt(hero, cell);
			case FLOCK: return flock(hero, cell);
			case THEFT: return theft(hero, cell);
			case BYPASS: return bypass(hero, cell);
			case ILLUSION: return illusion(hero, cell);
			case PIERCING: return piercing(hero, cell);
			case FLOWERFIRE: return flowerfire(hero, cell);
			case BLAST: return blast(hero, cell);
			default: return false;
		}
	}

	private static class Target extends CellSelector.Listener {
		private final Skill skill;

		Target( Skill skill ){
			this.skill = skill;
		}

		@Override
		public void onSelect( Integer cell ){
			if (cell == null || Dungeon.hero == null) return;
			useAt(Dungeon.hero, skill, cell);
		}

		@Override
		public String prompt(){
			return Messages.get(RemixedClassSkills.class, skill.name().toLowerCase() + "_prompt");
		}
	}

	private static void bad( Skill s ){
		GLog.w(Messages.get(RemixedClassSkills.class, "bad_target"));
	}

	//pays and ends the hero's turn
	private static void done( Hero hero, int cost, boolean operate ){
		RemixedSkills.earnMana(hero, -cost);
		hero.spend(1f);
		hero.busy();
		if (hero.sprite != null){
			if (operate) hero.sprite.operate(hero.pos);
			hero.next();
		}
	}

	private static SpiritBow bow( Hero hero ){
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (bow == null){
			bow = new SpiritBow();
			bow.level(hero.lvl / 5);
		}
		return bow;
	}

	//shows a missile from the hero, then runs the hit
	private static void shoot( Hero hero, int cell, Item missile, Callback hit ){
		if (hero.sprite == null || hero.sprite.parent == null){
			hit.call();
			return;
		}
		hero.sprite.zap(cell);
		((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).reset(hero.pos, cell, missile, hit);
	}

	//Warrior

	private static boolean overcoming( Hero hero ){
		if (hero.HP <= 5){
			GLog.w(Messages.get(RemixedClassSkills.class, "lowhp"));
			return false;
		}
		hero.HP -= 5;
		RemixedSkills.earnMana(hero, 1);
		done(hero, 0, true);
		return true;
	}

	private static boolean headbutt( final Hero hero, int cell ){
		final Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == hero || !Dungeon.level.heroFOV[cell]
				|| !Dungeon.level.adjacent(hero.pos, enemy.pos) || hero.isCharmedBy(enemy)){
			bad(Skill.HEADBUTT);
			return false;
		}
		if (hero.sprite != null){
			hero.busy();
			hero.sprite.attack(cell, new Callback() {
				@Override
				public void call() {
					headbuttHit(hero, enemy);
				}
			});
		} else {
			headbuttHit(hero, enemy);
		}
		return true;
	}

	private static void headbuttHit( Hero hero, Char enemy ){
		int dmg = Math.round(hero.damageRoll() / 4f);
		dmg = enemy.defenseProc(hero, dmg);
		dmg -= enemy.drRoll();
		dmg = hero.attackProc(enemy, dmg);
		enemy.damage(Math.max(0, dmg), hero);

		if (hero.buff(FireImbue.class) != null) hero.buff(FireImbue.class).proc(enemy);
		if (hero.buff(EarthImbue.class) != null) hero.buff(EarthImbue.class).proc(enemy);
		if (hero.buff(FrostImbue.class) != null) hero.buff(FrostImbue.class).proc(enemy);

		//both are knocked back two cells, away from each other
		if (hero.sprite != null){
			if (enemy.isAlive() && !enemy.properties().contains(Char.Property.IMMOVABLE)){
				Ballistica t = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
				t = new Ballistica(t.collisionPos, t.path.get(t.path.size() - 1), Ballistica.PROJECTILE);
				WandOfBlastWave.throwChar(enemy, t, 2);
			}
			Ballistica t = new Ballistica(enemy.pos, hero.pos, Ballistica.STOP_TARGET);
			t = new Ballistica(t.collisionPos, t.path.get(t.path.size() - 1), Ballistica.PROJECTILE);
			WandOfBlastWave.throwChar(hero, t, 2);
			Sample.INSTANCE.play(Assets.Sounds.EVOKE, 1, 1, Random.Float(0.8f, 1.25f));
			if (enemy.sprite != null){
				enemy.sprite.bloodBurstA(hero.sprite.center(), dmg);
				enemy.sprite.flash();
			}
		}
		if (!enemy.isAlive()) GLog.i(Messages.capitalize(Messages.get(Char.class, "defeat", enemy.name())));
		done(hero, Skill.HEADBUTT.cost, false);
	}

	private static boolean battlecry( Hero hero ){
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob instanceof Mimic && Dungeon.level.heroFOV[mob.pos] && mob.alignment == Char.Alignment.NEUTRAL){
				((Mimic) mob).stopHiding();
			}
		}
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) Buff.affect(mob, Doom.class);
		}
		GLog.n(Messages.get(RemixedClassSkills.class, "cry"));
		if (hero.sprite != null){
			hero.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.5f, 5);
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		}
		Invisibility.dispel();
		done(hero, Skill.BATTLECRY.cost, true);
		return true;
	}

	//Mage

	private static boolean recharge( Hero hero ){
		Buff.affect(hero, Recharging.class, 4f);
		done(hero, Skill.RECHARGE.cost, true);
		return true;
	}

	private static boolean flock( Hero hero, int cell ){
		if (!Dungeon.level.heroFOV[cell]){
			bad(Skill.FLOCK);
			return false;
		}
		//the mod needs all nine cells clear
		for (int i : PathFinder.NEIGHBOURS9){
			int c = cell + i;
			if (c < 0 || c >= Dungeon.level.length() || Dungeon.level.solid[c] || Dungeon.level.pit[c] || Actor.findChar(c) != null){
				bad(Skill.FLOCK);
				return false;
			}
		}
		for (int i : PathFinder.NEIGHBOURS9){
			Sheep sheep = new Sheep();
			sheep.initialize(Random.IntRange(5, 8));
			sheep.pos = cell + i;
			GameScene.add(sheep);
			Dungeon.level.occupyCell(sheep);
			if (hero.sprite != null) CellEmitter.get(sheep.pos).burst(Speck.factory(Speck.WOOL), 4);
		}
		if (hero.sprite != null) Sample.INSTANCE.play(Assets.Sounds.PUFF);
		done(hero, Skill.FLOCK.cost, true);
		return true;
	}

	private static boolean devastation( Hero hero ){
		if (hero.sprite != null){
			GameScene.flash(0xFFFFFF);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}
		Invisibility.dispel();
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ALLY || !Dungeon.level.heroFOV[mob.pos]) continue;
			if (mob.properties().contains(Char.Property.BOSS) || mob.properties().contains(Char.Property.MINIBOSS)){
				mob.damage(Math.round(mob.HT / 5f + mob.HP / 5f), hero);
			} else {
				mob.damage(Math.round(mob.HT / 2f + mob.HP / 2f), hero);
			}
			if (mob.isAlive()) Buff.prolong(mob, Blindness.class, 10f);
		}
		Buff.prolong(hero, Weakness.class, 50f);
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).read();
		done(hero, Skill.DEVASTATION.cost, false);
		return true;
	}

	//Rogue

	private static boolean theft( Hero hero, int cell ){
		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap == null || !Dungeon.level.heroFOV[cell]){
			GLog.w(Messages.get(RemixedClassSkills.class, "nothing"));
			return false;
		}
		int cost = Skill.THEFT.cost;
		switch (heap.type){
			case HEAP:
				steal(hero, heap);
				break;
			case CHEST: case TOMB: case SKELETON: case REMAINS:
				heap.open(hero);
				break;
			case FOR_SALE:
				//each try costs mana, run out before one works and the shopkeeper flees with his wares
				int success = Random.Int(3);
				while (success != 0 && hero.MP >= cost){
					RemixedSkills.earnMana(hero, -cost);
					success = Random.Int(3);
				}
				if (success != 0){
					for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
						if (mob instanceof Shopkeeper){
							mob.yell(Messages.get(mob, "thief"));
							((Shopkeeper) mob).flee();
							break;
						}
					}
				} else {
					steal(hero, heap);
				}
				break;
			default:
				GLog.w(Messages.get(RemixedClassSkills.class, "nothing"));
				return false;
		}
		done(hero, 0, true);
		return true;
	}

	private static void steal( Hero hero, Heap heap ){
		Item item = heap.pickUp();
		if (item == null) return;
		if (item.doPickUp(hero, hero.pos)){
			GLog.i(Messages.get(RemixedClassSkills.class, "you_now_have", item.name()));
		} else {
			Heap h = Dungeon.level.drop(item, hero.pos);
			if (h.sprite != null) h.sprite.drop();
		}
		RemixedSkills.earnMana(hero, -Skill.THEFT.cost);
	}

	private static boolean bypass( Hero hero, int cell ){
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == hero || !Dungeon.level.heroFOV[cell]
				|| enemy.properties().contains(Char.Property.IMMOVABLE)
				|| Dungeon.level.distance(hero.pos, enemy.pos) > 3){
			bad(Skill.BYPASS);
			return false;
		}
		int heroPos = hero.pos;
		int enemyPos = enemy.pos;
		if (enemy.sprite != null) enemy.sprite.move(enemyPos, heroPos);
		enemy.move(heroPos, false);
		if (hero.sprite != null) hero.sprite.jump(heroPos, enemyPos, null);
		hero.move(enemyPos, false);
		Dungeon.level.occupyCell(hero);
		Dungeon.level.occupyCell(enemy);
		Dungeon.observe();
		if (hero.sprite != null) GameScene.updateFog();
		done(hero, Skill.BYPASS.cost, false);
		return true;
	}

	private static boolean illusion( Hero hero, int cell ){
		if (Actor.findChar(cell) != null || !Dungeon.level.heroFOV[cell] || !Dungeon.level.adjacent(hero.pos, cell)
				|| !(Dungeon.level.passable[cell] || Dungeon.level.avoid[cell])){
			GLog.w(Messages.get(RemixedClassSkills.class, "adjacent"));
			return false;
		}
		int heroPos = hero.pos;
		if (hero.sprite != null) hero.sprite.move(heroPos, cell);
		hero.move(cell, false);
		Dungeon.level.occupyCell(hero);
		MirrorImage image = new MirrorImage();
		image.duplicate(hero);
		GameScene.add(image);
		if (image.sprite != null) ScrollOfTeleportation.appear(image, heroPos);
		else image.pos = heroPos;
		Dungeon.observe();
		if (hero.sprite != null) GameScene.updateFog();
		done(hero, Skill.ILLUSION.cost, false);
		return true;
	}

	//Huntress

	private static boolean piercing( final Hero hero, final int cell ){
		if (cell == hero.pos){
			bad(Skill.PIERCING);
			return false;
		}
		RemixedSkills.earnMana(hero, -Skill.PIERCING.cost);
		hero.busy();
		shoot(hero, cell, new Dart(), new Callback() {
			@Override
			public void call() {
				ArrayList<Char> chars = new ArrayList<>();
				Ballistica shot = new Ballistica(hero.pos, cell, Ballistica.WONT_STOP);
				for (int c : shot.subPath(1, shot.path.size() - 1)){
					Char ch = Actor.findChar(c);
					if (ch != null && ch != hero) chars.add(ch);
				}
				//each one it passes through makes it half again as strong
				float power = (float) Math.pow(1.5, chars.size());
				SpiritBow bow = bow(hero);
				for (Char ch : chars){
					ch.damage(Math.round(bow.damageRoll(hero) * power), hero);
					if (ch.sprite != null) ch.sprite.flash();
				}
				done(hero, 0, false);
			}
		});
		return true;
	}

	private static boolean flowerfire( final Hero hero, final int cell ){
		if (!Dungeon.level.heroFOV[cell] || cell == hero.pos){
			bad(Skill.FLOWERFIRE);
			return false;
		}
		RemixedSkills.earnMana(hero, -Skill.FLOWERFIRE.cost);
		hero.busy();
		shoot(hero, cell, new Dart(), new Callback() {
			@Override
			public void call() {
				Ballistica shot = new Ballistica(hero.pos, cell, Ballistica.PROJECTILE);
				for (int c : shot.subPath(1, shot.path.size() - 1)){
					if (c == cell) break;
					if (Dungeon.level.map[c] != Terrain.ALCHEMY && !Dungeon.level.pit[c]
							&& Dungeon.level.traps.get(c) == null && Dungeon.level.passable[c]){
						Plant.Seed seed = null;
						for (int tries = 0; tries < 20 && seed == null; tries++){
							Item it = Generator.random(Generator.Category.SEED);
							if (it instanceof Plant.Seed && !(it instanceof Sungrass.Seed)) seed = (Plant.Seed) it;
						}
						if (seed != null) Dungeon.level.plant(seed, c);
					}
				}
				Char enemy = Actor.findChar(cell);
				if (enemy != null && enemy != hero) enemy.damage(bow(hero).damageRoll(hero), hero);
				done(hero, 0, false);
			}
		});
		return true;
	}

	private static boolean blast( final Hero hero, final int cell ){
		if (!Dungeon.level.heroFOV[cell] || !Dungeon.level.passable[cell]){
			bad(Skill.BLAST);
			return false;
		}
		RemixedSkills.earnMana(hero, -Skill.BLAST.cost);
		hero.busy();
		shoot(hero, cell, new Bomb(), new Callback() {
			@Override
			public void call() {
				new Bomb().explode(cell);
				done(hero, 0, false);
			}
		});
		return true;
	}
}
