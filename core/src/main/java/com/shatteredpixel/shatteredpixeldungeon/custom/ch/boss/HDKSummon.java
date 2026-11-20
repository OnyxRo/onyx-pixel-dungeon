/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. The court the mod's second hard Dwarf King
 * fights behind. Four statues, a ghoul and six reworked monks and warlocks.
 *
 * Changes from the mod. The statues listened for DeathCounter.class as the cause of their own
 * death, and three places named a Class as the source of a kill, so a death to any of them read
 * wrong on the rankings screen. All of them name the king, or the servant that did it, now. The
 * cursed bolt a statue fires on its timer was drawn without checking there was a sprite to draw
 * from, which crashes a headless run, and it kills either way now. The healing warlock compared a
 * wounded ally against its own health instead of that ally's, so it would heal a full monk and skip
 * a hurt one. Every servant also honours the IgnoreArmor the king hands out, which the mod showed
 * on the buff bar and never read.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.DeathCounter;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.IgnoreArmor;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.VirtualActor;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhoulSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MonkSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WarlockSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class HDKSummon {

	/** The king on this floor, or null when a servant was put somewhere he is not. */
	static Mob king(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof NewHardDK) return m;
		}
		return null;
	}

	public static class HDKStatue extends Mob {
		{
			HT = HP = 256;
			EXP = 0;
			maxLvl = -9999;
			defenseSkill = 0;
			viewDistance = 0;

			properties.add(Property.INORGANIC);
			properties.add(Property.IMMOVABLE);
			properties.add(Property.BOSS);

			spriteClass = StatueSprite.class;
		}

		@Override
		protected boolean act() {
			spend(TICK);
			return true;
		}

		@Override
		public int drRoll() {
			return Random.Int(20, 32);
		}
	}

	//the four statues of the first phase. The king's shield only drops once all of them are down
	public static class HDKStatueP1 extends HDKStatue {
		@Override
		public void die(Object cause) {
			super.die(cause);
			boolean contain = false;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof HDKStatue){
					contain = true;
					break;
				}
			}
			if (!contain){
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
					if (m instanceof NewHardDK){
						Buff.detach(m, HDKBuff.NeutralBarrier.class);
					}
				}
			}
		}
	}

	//the four statues of the third phase, each on its own countdown. Letting one run out is fatal
	public static class HDKStatueP3 extends HDKStatue {
		@Override
		public void die(Object cause) {
			if (cause instanceof DeathCounter){
				VirtualActor.delay(2f);
				final Object blame = king() != null ? king() : this;
				final Callback curse = new Callback() {
					@Override
					public void call() {
						final Char ch = findChar(Dungeon.hero.pos);
						if (ch != null){
							if (ch.sprite != null) ch.sprite.showStatus(CharSprite.NEGATIVE, String.valueOf(ch.HP));
							ch.HP = 0;
							ch.die(blame);
							if (ch == Dungeon.hero && !ch.isAlive()){
								GameScene.flash(0x101010, false);
								Dungeon.fail(blame);
								GLog.n(Messages.get(NewHardDK.class, "curse_kill"));
							}
						}
					}
				};
				if (sprite != null && sprite.parent != null){
					MagicMissile.boltFromChar(sprite.parent, MagicMissile.ELMO, sprite, Dungeon.hero.pos, curse);
				} else {
					curse.call();
				}
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
			}
			super.die(cause);
		}
	}

	public static class HDKGhoul extends Mob {
		{
			spriteClass = GhoulSprite.class;

			HP = HT = 50;
			defenseSkill = 22;

			maxLvl = -9999;

			state = HUNTING;

			properties.add(Property.UNDEAD);
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(16, 25);
		}

		@Override
		public int attackSkill( Char target ) {
			return 26;
		}

		@Override
		public int drRoll() {
			return Random.NormalIntRange(0, 4);
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}
	}

	public static class SpeedyMonk extends Monk {
		{
			baseSpeed = 1.5f;
			maxLvl = -9999;
			spriteClass = SpeedyMonkSprite.class;
			state = HUNTING;
			HT = HP = 50;
		}

		@Override
		protected boolean act() {
			focusCooldown = 9999f;
			return super.act();
		}

		@Override
		public float attackDelay() {
			return 1 / 3f;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(12, 17);
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}

		public static class SpeedyMonkSprite extends MonkSprite {
			{
				tint(0x00FF00, 0.4f);
			}

			@Override
			public void resetColor() {
				super.resetColor();
				tint(0x00FF00, 0.4f);
			}
		}
	}

	public static class EvasiveMonk extends Monk {
		{
			maxLvl = -9999;
			defenseSkill = 45;
			state = HUNTING;
			HT = HP = 60;
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}
	}

	public static class TankMonk extends Monk {
		{
			maxLvl = -9999;
			defenseSkill = 20;
			spriteClass = TankMonkSprite.class;
			state = HUNTING;
			baseSpeed = 0.85f;
			HP = HT = 90;
		}

		@Override
		public int drRoll() {
			return Random.IntRange(4, 10);
		}

		@Override
		public float attackDelay() {
			return 1f;
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(22, 32);
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}

		public static class TankMonkSprite extends MonkSprite {
			{
				tint(0xFF0000, 0.4f);
			}

			@Override
			public void resetColor() {
				super.resetColor();
				tint(0xFF0000, 0.4f);
			}
		}
	}

	public static class CurseWarlock extends Warlock {
		{
			maxLvl = -9999;
			state = HUNTING;
			HT = HP = 60;
		}

		protected void castDebuff(Char enemy){
			switch (Random.Int(5)){
				case 0:
					Buff.prolong(enemy, Weakness.class, 20f);
					break;
				case 1:
					Buff.prolong(enemy, Blindness.class, 6f);
					break;
				case 2:
					Buff.prolong(enemy, Vulnerable.class, 12f);
					break;
				case 3:
					Buff.prolong(enemy, Hex.class, 20f);
					break;
				case 4:
					Buff.prolong(enemy, Vertigo.class, 3f);
					break;
			}
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}

		@Override
		protected void zap() {

			spend(TICK);

			if (hit(this, enemy, true)) {
				if (enemy == Dungeon.hero) {
					if (Random.Int(3) == 0){
						Buff.prolong(enemy, Degrade.class, 15f);
						Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
					} else if (Random.Int(2) == 0){
						for (Item i : Dungeon.hero.belongings){
							if (i instanceof Wand){
								((Wand) i).curCharges -= 1;
							}
						}
						Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
					} else if (Random.Int(3) < 2){
						castDebuff(enemy);
						Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
					}

				} else if (Random.Int(2) == 0){
					castDebuff(enemy);
				}

				int dmg = Random.NormalIntRange(9, 13);
				enemy.damage(dmg, this);

				if (enemy == Dungeon.hero && !enemy.isAlive()) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "bolt_kill"));
				}
			} else if (enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		}
	}

	public static class DPSWarlock extends Warlock {
		{
			baseSpeed = 0.6f;
			spriteClass = DPSWarlockSprite.class;
			maxLvl = -9999;
			state = HUNTING;
			HT = HP = 80;
		}

		@Override
		public void damage(int dmg, Object src) {
			if (src instanceof Wand){
				dmg = 0;
				Buff.affect(this, Barrier.class).incShield(1);
				Buff.detach(this, Barrier.class);
			}
			super.damage(dmg, src);
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}

		@Override
		protected void zap() {

			spend(TICK * 2);
			if (hit(this, enemy, true)) {

				int dmg = Random.NormalIntRange(28, 45);
				enemy.damage(dmg, this);

				if (enemy == Dungeon.hero && !enemy.isAlive()) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "bolt_kill"));
				}
			} else if (enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		}

		public static class DPSWarlockSprite extends WarlockSprite {
			{
				tint(0xFF0000, 0.4f);
			}

			@Override
			public void resetColor() {
				super.resetColor();
				tint(0xFF0000, 0.4f);
			}
		}
	}

	public static class HealingWarlock extends Warlock {
		{
			spriteClass = HealingWarlockSprite.class;
			maxLvl = -9999;
			state = HUNTING;
			HT = HP = 55;
		}

		@Override
		protected boolean act() {
			Buff.affect(this, BlobImmunity.class, 100f);
			return super.act();
		}

		@Override
		protected boolean attackIgnoresArmor(Char enemy) {
			return IgnoreArmor.on(this) || super.attackIgnoresArmor(enemy);
		}

		@Override
		protected void zap() {

			spend(TICK);

			if (hit(this, enemy, true)) {

				int dmg = Random.NormalIntRange(5, 9);
				enemy.damage(dmg, this);

				if (enemy == Dungeon.hero && !enemy.isAlive()) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(Messages.get(this, "bolt_kill"));
				}

				healChar(15);

			} else if (enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			healChar(5);
			return super.attackProc(enemy, damage);
		}

		protected void healChar(int amount){
			Mob healingTarget = null;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof NewHardDK && m.HT - m.HP > 5){
					healingTarget = m;
					break;
				}
			}
			if (healingTarget == null){
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
					//the mod compared against this warlock's own health, so it picked the wrong ally
					if (m.HP < m.HT - 5 && m != this && Dungeon.level.distance(this.pos, m.pos) < 5){
						healingTarget = m;
					}
				}
			}
			if (healingTarget != null){
				healingTarget.HP = Math.min(healingTarget.HP + amount, healingTarget.HT);
				if (healingTarget.sprite != null) {
					healingTarget.sprite.showStatus(0x00FF00, String.valueOf(amount));
				}
			}
		}

		public static class HealingWarlockSprite extends WarlockSprite {
			{
				tint(0x00FF00, 0.4f);
			}

			@Override
			public void resetColor() {
				super.resetColor();
				tint(0x00FF00, 0.4f);
			}
		}
	}
}
