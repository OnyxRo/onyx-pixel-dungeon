/*
 * Greedy Pixel Dungeon (贪婪像素地牢), by Cuizhaoyu. The second hard Dwarf King the mod wrote, the
 * other fight it offers on floor 20. He never leaves his hall. Four phases, each one hiding him
 * behind something different, and a court of ghouls, monks and warlocks he feeds back to himself.
 *
 * Changes from the mod. Every cell he works out from the hall's own pedestals falls back to a cell
 * beside him when he is somewhere else, so the sandbox and the test arena work. Drawing is guarded
 * for the headless tests, where there is no scene, no sprite parent and no emitter, and the damage
 * happens either way. Three places that named NewHardDK.class as the source of a kill now name the
 * king himself, so the rankings screen is right. The cell the teleport throws him to is bounds
 * tested. SkeletonKey is an artifact in this base, so he calls Dungeon.level.unseal() when he dies
 * the way Shattered's own Dwarf King does, which the mod already wrote, and the iron keys he leaves
 * are cut for the floor he actually died on instead of always for floor 20. His thorn aura and the
 * armour break he hands his court both do something now, which they did not in the mod.
 */
package com.shatteredpixel.shatteredpixeldungeon.custom.ch.boss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.DeathCounter;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.IgnoreArmor;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.PositiveBuffProhibition;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ThornsShield;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ZeroAttack;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.GME;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.RepeatedCallback;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.VirtualActor;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KingSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class NewHardDK extends Boss {
	{
		initProperty();
		initBaseStatus(22, 42, 40, 26, 250, 6, 16);
		initStatus(300);

		spriteClass = KingSprite.class;
		properties.add(Property.UNDEAD);
		viewDistance = 99; //the king sees his whole hall
		state = HUNTING;
	}

	{
		immunities.add( Terror.class );
		immunities.add( Amok.class );
		immunities.add( Charm.class );
		immunities.add( Sleep.class );
		immunities.add( Vertigo.class );
		immunities.add( Frost.class );
		immunities.add( Paralysis.class );
	}

	private int phase = 0;
	private float summonCD = 1f;
	private boolean shouldEmpower = false;
	private int empowered = 0;
	private boolean need_tele = false;
	private int p3_statue = 0;
	private boolean sacrifice_prepared = false;
	private int sacrifice_executed = 0;
	private float sacrifice_cd = 75f;

	/** The hall, or null when the king has been put somewhere else (the sandbox, the test arena). */
	private static NewHDKLevel arena(){
		return Dungeon.level instanceof NewHDKLevel ? (NewHDKLevel) Dungeon.level : null;
	}

	/** The group an effect can be drawn into, or null in a headless run where there is no scene. */
	private static Group layer( Char ch ){
		return (ch != null && ch.sprite != null) ? ch.sprite.parent : null;
	}

	/** Shows a flare on a character, when there is anything to show it on. */
	private static void flare( Char ch, Flare f, float duration ){
		flare(ch, f, duration, -1);
	}

	/** The same, tinting the flare once it is up. A colour below zero leaves it alone. */
	private static void flare( Char ch, Flare f, float duration, int colorAfter ){
		if (ch != null && ch.sprite != null && ch.sprite.parent != null){
			f.show(ch.sprite, duration);
			if (colorAfter >= 0) f.color(colorAfter);
		}
	}

	/** A puff of healing on the king, where there is a scene to draw it in. */
	private void healingPuff(){
		if (sprite != null && sprite.parent != null){
			sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
		}
	}

	/** Fires a bolt at the hero, or just does what the bolt was going to do when nothing can draw. */
	private void bolt( Callback onHit ){
		Group parent = layer(this);
		if (parent != null){
			MagicMissile.boltFromChar(parent, MagicMissile.ELMO, sprite, Dungeon.hero.pos, onHit);
		} else {
			onHit.call();
		}
	}

	/** A cell inside the floor that nothing solid and nobody is standing in. */
	private static boolean open( int cell ){
		return cell >= 0 && cell < Dungeon.level.length()
				&& Dungeon.level.passable[cell] && Actor.findChar(cell) == null;
	}

	@Override
	protected boolean act() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.state == m.SLEEPING){
				if (m != this){
					m.damage(0, this);
				}
			}
		}

		if (phase == 0 || phase == 1) {
			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
				fieldOfView = new boolean[Dungeon.level.length()];
			}
			Dungeon.level.updateFieldOfView(this, fieldOfView);

			enemy = chooseEnemy();

			if (enemy == null) enemy = Dungeon.hero;

			enemySeen = enemy != null && enemy.isAlive() && fieldOfView[enemy.pos] && enemy.invisible <= 0;
		}

		if (phase == 0){
			if (Dungeon.hero.viewDistance >= Dungeon.level.distance(pos, Dungeon.hero.pos)) {
				Dungeon.observe();
			}
			if (Dungeon.level.heroFOV[pos]) {
				notice();
			}
		}

		if (phase == 0){
			spend(TICK);
			return true;
		} else if (phase == 1){
			spend(TICK);
			summonCD -= 1f;
			actSummon();
			if (buff(HDKBuff.NeutralBarrier.class) == null){
				shiftPhase();
			}
			return true;
		} else if (phase == 2){
			if (need_tele){
				need_tele = false;
				teleportSubject();
				spend(TICK);
				return true;
			}
			actSummon();
			summonCD -= TICK;
			return super.act();
		} else if (phase == 3){
			shouldEmpower = getStatueCount() < p3_statue;
			if (shouldEmpower && paralysed <= 0){
				p3_statue = getStatueCount();
				if (empowered == 0){
					actEmpower(5);
				} else if (empowered == 1){
					actEmpower(3);
				} else if (empowered == 2){
					actEmpower(9);
				} else {
					actEmpower(15);
				}
				return true;
			}
			if (need_tele){
				need_tele = false;
				teleportSubject();
				spend(TICK / 2f);
				return true;
			}
			actSummon();
			summonCD -= TICK;
			return super.act();
		} else if (phase == 4){
			if (paralysed > 0){
				return super.act();
			}
			if (sacrifice_prepared){
				actSacrifice();
				return true;
			} else if (sacrifice_cd < 0f){
				actSacrificePreparation();
				return true;
			}
			actSummon();
			summonCD -= 1f + sacrifice_executed * 0.25f;
			return super.act();
		}

		return super.act();
	}

	private boolean actSummon(){
		if (paralysed > 0) return false;

		if (phase == 1){
			if (getSummoningAlive() < 2) {
				summonCD -= 3f;
			}
			if (summonCD > 0){ return false; }
			summonCD += 20f + getStatueCount() * 4f;
			summonSingle(3, 0);
			if (Random.Int(2) == 0) {
				summonSingle(7, Random.IntRange(1, 6));
			} else {
				summonSingle(3, 0);
			}
		} else if (phase == 2){
			if (getSummoningAlive() < 3){
				summonCD -= 7f;
			}
			if (summonCD > 0){ return false; }
			summonCD += 40f;
			summonSingle(1, 0);
			summonSingle(3, Random.IntRange(1, 6));
		} else if (phase == 3){
			if (getSummoningAlive() < 4){
				summonCD -= 9f;
			}
			if (summonCD > 0){ return false; }
			summonCD += 24f + getStatueCount() * 6f;
			if (Random.Int(2) == 0) {
				summonSingle(3, 0);
			} else {
				summonSingle(4, Random.IntRange(1, 6));
			}
			summonSingle(4, Random.IntRange(1, 6));

			need_tele = true;
		} else if (phase == 4){
			if (getSummoningAlive() < 4){
				summonCD -= 11f;
			}
			if (summonCD > 0){ return false; }
			summonCD += 40f;
			summonSingle(2, 0);
			summonSingle(4, Random.IntRange(1, 3));
			summonSingle(6, Random.IntRange(4, 6));
		}
		return true;
	}

	private void actSacrificePreparation(){
		Buff.detach(this, HDKBuff.HDKSummoning.class);
		Buff.affect(this, Barrier.class).setShield(50);
		backToStay(2);
		flare(this, new Flare(5, 32), 3f, 0x444444);
		Buff.affect(this, ThornsShield.class, 10f);
		spend(TICK * 7);
		sacrifice_prepared = true;
		yell(Messages.get(this, "prepare_to_sacrifice"));
		if (sacrifice_executed == 0){
			GLog.w(Messages.get(this, "hint_phase_4"));
		}
	}

	private void actSacrifice(){
		int sacrificed = 0;
		Buff.detach(this, Barrier.class);
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (isSummonedMob(m)){
				++sacrificed;
				CellEmitter.get(m.pos).burst(ShadowParticle.UP, 12);
				m.die(this);
			}
		}

		int power = Math.max(sacrificed - 1, 0);
		power = Math.min(power, 10);

		this.HP = Math.min(this.HP + 50, this.HT);
		if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, String.valueOf(50));

		RepeatedCallback.executeChain(0.5f, power, new Callback() {
			@Override
			public void call() {
				HP = Math.min(HP + 15, HT);
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, String.valueOf(15));
			}
		});
		if (power > 1) {
			RepeatedCallback.executeChain(new float[]{1f}, new Callback() {
				@Override
				public void call() {
					PotionOfCleansing.cleanse(NewHardDK.this);
					Buff.affect(NewHardDK.this, BlobImmunity.class, 20f);
				}
			});
		}
		if (power > 2){
			RepeatedCallback.executeChain(new float[]{1.5f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							Buff.affect(Dungeon.hero, ZeroAttack.class, 15f);
						}
					});
				}
			});
		}
		if (power > 3){
			RepeatedCallback.executeChain(new float[]{2f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							Buff.affect(Dungeon.hero, Blindness.class, 10f);
							Buff.affect(Dungeon.hero, Vertigo.class, 15f);
						}
					});
				}
			});
		}
		if (power > 4){
			RepeatedCallback.executeChain(new float[]{2.5f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							for (Item item : Dungeon.hero.belongings){
								if (item instanceof Wand){
									((Wand) item).curCharges -= 10;
								}
							}
							if (Dungeon.hero.sprite != null) {
								Dungeon.hero.sprite.showStatus(CharSprite.NEGATIVE, String.valueOf(-10));
							}
						}
					});
					Buff.affect(NewHardDK.this, Stamina.class, 20f);
				}
			});
		}
		if (power > 5){
			RepeatedCallback.executeChain(new float[]{3f}, new Callback() {
				@Override
				public void call() {
					Buff.affect(NewHardDK.this, Adrenaline.class, 15f);
				}
			});
		}
		if (power > 6){
			RepeatedCallback.executeChain(new float[]{3.5f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							Buff.affect(Dungeon.hero, PositiveBuffProhibition.class, 15f);
						}
					});
				}
			});
		}
		if (power > 7){
			RepeatedCallback.executeChain(new float[]{4f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							Buff.affect(Dungeon.hero, Slow.class, 20f);
						}
					});
				}
			});
		}
		if (power > 8){
			RepeatedCallback.executeChain(new float[]{4.5f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							Buff.affect(Dungeon.hero, PositiveBuffProhibition.class, 666f);
							Buff.affect(Dungeon.hero, ZeroAttack.class, 666f);
						}
					});
				}
			});
		}
		if (power > 9){
			RepeatedCallback.executeChain(new float[]{5f}, new Callback() {
				@Override
				public void call() {
					bolt(new Callback() {
						@Override
						public void call() {
							Dungeon.hero.HP = 1;
							GameScene.flash(0x80ff0000);
						}
					});
				}
			});
		}

		VirtualActor.delay(power * 0.5f + 0.5f);

		++sacrifice_executed;
		sacrifice_prepared = false;
		sacrifice_cd += 75f;
		for (int type = 1; type <= 6; type++){
			summonSingle(3, type);
		}
		spend(TICK * 3);

		if (sacrifice_executed < 3) {
			yell(Messages.get(this, "sacrifice_finished", Dungeon.hero.name()));
		} else {
			//the third sacrifice is the last one, and it is what finally kills him
			Buff.affect(this, DeathCounter.class).countUp(20);
			yell(Messages.get(this, "why_this", Dungeon.hero.name()));
			sacrifice_cd = 99999f;
		}
	}

	private int getSummoningAlive(){
		int count = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (isSummonedMob(m) && m.alignment == Alignment.ENEMY){
				++count;
			}
		}
		for (Buff b : buffs()){
			if (b instanceof HDKBuff.HDKSummoning){
				++count;
			}
		}
		return count;
	}

	private int getStatueCount(){
		int count = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof HDKSummon.HDKStatue){
				++count;
			}
		}
		return count;
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
			if (phase == 0) {
				yell(Messages.get(this, "notice"));
				shiftPhase();
			}
		}
	}

	private void actEmpower(int cate){
		if (paralysed > 0) return;
		backToStay(2);
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (isSummonedMob(m)){
				if ((cate & 1) > 0) {
					Buff.affect(m, IgnoreArmor.class, 100f);
				}
				if ((cate & 2) > 0) {
					Buff.affect(m, BlobImmunity.class, 10f);
					PotionOfCleansing.cleanse(m);
				}
				if ((cate & 4) > 0) {
					Buff.affect(m, Healing.class).setHeal(m.HT * 3 / 10, 1f, 1);
				}
				if ((cate & 8) > 0){
					Buff.affect(m, Haste.class, 6f);
				}
			}
		}
		flare(this, new Flare(5, 32).color(0xFFFF00, true), 1f);
		++empowered;
		shouldEmpower = false;
		spend(TICK);
		yell(Messages.get(this, "empower"));
	}

	private void shiftPhase(){
		if (phase == 0){
			phase = 1;
			Buff.detach(this, Barrier.class);
			if (HP < HT){
				HP = HT;
				healingPuff();
			}
			summonStatue(1);
			Buff.affect(this, HDKBuff.NeutralBarrier.class).setShield(99999999);
			GLog.w(Messages.get(this, "hint_phase_1"));
		} else if (phase == 1){
			phase = 2;
			PotionOfCleansing.cleanse(this);
			Buff.affect(this, BlobImmunity.class, 30f);
			Buff.affect(this, HDKBuff.MustPhysicalAtk.class);
			yell(Messages.get(this, "phase_1_done"));
			GLog.w(Messages.get(this, "hint_phase_2"));
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m instanceof HDKSummon.HDKStatue){
					m.die(this);
				}
			}
		} else if (phase == 2){
			phase = 3;
			p3_statue = 4;
			backToStay(1);
			summonStatue(2);
			PotionOfCleansing.cleanse(this);
			Buff.affect(this, BlobImmunity.class, 30f);
			Buff.affect(this, Healing.class).setHeal(this.HT, .1f, 1);
			Buff.affect(this, IgnoreArmor.class, 9999f);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (isSummonedMob(m)){
					m.die(this);
				}
			}
			VirtualActor.delay(5.1f);
			RepeatedCallback.executeChain(0.05f, 100, new Callback() {
				@Override
				public void call() {
					HP = Math.min(HT, HP + 3);
					if (Random.Int(5) == 0){
						healingPuff();
					}
				}
			});
			spend(TICK * 2);
			yell(Messages.get(this, "phase_2_done"));
			GLog.w(Messages.get(this, "hint_phase_3"));
		} else if (phase == 3){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (isSummonedMob(m) || m instanceof HDKSummon.HDKStatue){
					m.die(this);
				}
			}
			Buff.detach(this, HDKBuff.HDKSummoning.class);
			phase = 4;
			backToStay(2);
			VirtualActor.delay(5.1f);
			RepeatedCallback.executeChain(0.05f, 100, new Callback() {
				@Override
				public void call() {
					HP = Math.min(HT, HP + 3);
					if (Random.Int(4) == 0){
						healingPuff();
					}
				}
			});
			PotionOfCleansing.cleanse(this);
			Buff.affect(this, BlobImmunity.class, 30f);
			Buff.affect(this, Healing.class).setHeal(this.HT, .1f, 1);
			Buff.affect(this, IgnoreArmor.class, 9999f);
			spend(TICK * 2);
			for (int type = 1; type <= 6; type++){
				summonSingle(3, type);
			}
			yell(Messages.get(this, "phase_3_done", Dungeon.hero.name()));
		}
	}

	private void backToStay(int stay){
		NewHDKLevel arena = arena();
		if (arena == null) return;
		int stayPos = arena.getKingStay(stay);
		if (stayPos != -1 && stayPos < Dungeon.level.length()){
			Char ch = Actor.findChar(stayPos);
			if (ch == null){
				ScrollOfTeleportation.appear(this, stayPos);
			} else if (ch != this) {
				ScrollOfTeleportation.appear(ch, this.pos);
				ScrollOfTeleportation.appear(this, stayPos);
			}
		}
	}

	//off the hall there are no summoning wells, so a servant arrives beside the king instead
	private int nearbySummoningPos(){
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			if (open(pos + i)) candidates.add(pos + i);
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	private boolean summonSingle(int delay, int type){
		NewHDKLevel arena = arena();
		int spos = arena != null ? arena.getSummoningPos() : nearbySummoningPos();
		if (spos <= 0) return false;

		Class<? extends Mob> summoncls;
		switch (type){
			case 1:
				summoncls = HDKSummon.SpeedyMonk.class;
				break;
			case 2:
				summoncls = HDKSummon.EvasiveMonk.class;
				break;
			case 3:
				summoncls = HDKSummon.TankMonk.class;
				break;
			case 4:
				summoncls = HDKSummon.CurseWarlock.class;
				break;
			case 5:
				summoncls = HDKSummon.DPSWarlock.class;
				break;
			case 6:
				summoncls = HDKSummon.HealingWarlock.class;
				break;
			case 0: default:
				summoncls = HDKSummon.HDKGhoul.class;
				break;
		}

		HDKBuff.HDKSummoning s = new HDKBuff.HDKSummoning();
		s.pos = spos;
		s.summon = summoncls;
		s.delay = delay;
		s.attachTo(this);
		return true;
	}

	//the four corners of the hall, or four open cells near the king when he is somewhere else
	private int[] statuePositions(){
		NewHDKLevel arena = arena();
		if (arena != null) return arena.getStatuePos().clone();

		int[] fallback = new int[]{-1, -1, -1, -1};
		int found = 0;
		for (int i : PathFinder.NEIGHBOURS8){
			if (found >= 4) break;
			if (open(pos + i)) fallback[found++] = pos + i;
		}
		return fallback;
	}

	private void summonStatue(int settings){
		int[] position = statuePositions();

		if (settings == 1){
			for (int i = 0; i < 4; ++i){
				if (position[i] < 0) continue;
				HDKSummon.HDKStatue hdks = new HDKSummon.HDKStatueP1();
				hdks.pos = position[i];
				hdks.state = HUNTING;
				GameScene.add(hdks);
				Buff.affect(hdks, Light.class, 10000f);
				flare(hdks, new Flare(5, 32), 3f, 0xFFFF00);
			}
		} else if (settings == 2){
			for (int i = 0; i < 4; ++i){
				int j = Random.Int(i, 4);
				if (j != i) {
					int t = position[i];
					position[i] = position[j];
					position[j] = t;
				}
			}
			for (int i = 0; i < 4; ++i){
				if (position[i] < 0) continue;
				HDKSummon.HDKStatue hdks = new HDKSummon.HDKStatueP3();
				hdks.pos = position[i];
				hdks.state = HUNTING;
				GameScene.add(hdks);
				Buff.affect(hdks, Light.class, 10000f);
				flare(hdks, new Flare(5, 32), 3f, 0xFFFF00);
				Buff.affect(hdks, DeathCounter.class).countUp(50 + i * 20);
			}
		}
	}

	private boolean teleportSubject(){
		if (enemy == null) return false;

		if (paralysed > 0) return false;

		Mob furthest = null;

		for (Mob m : getSubjects()){
			if (furthest == null || Dungeon.level.distance(pos, furthest.pos) < Dungeon.level.distance(pos, m.pos)){
				furthest = m;
			}
		}

		if (furthest != null){

			float bestDist;
			int bestPos = pos;

			Ballistica trajectory = new Ballistica(enemy.pos, pos, Ballistica.STOP_TARGET);
			//the cell past the king can be off the end of the path, so it is checked before it is used
			int targetCell = trajectory.dist + 1 < trajectory.path.size() ? trajectory.path.get(trajectory.dist + 1) : -1;

			//if the position opposite the direction of the hero is open, go there
			if (open(targetCell)){
				bestPos = targetCell;

			//otherwise go to the neighbour cell that is open and is furthest
			} else {
				bestDist = Dungeon.level.trueDistance(pos, enemy.pos);

				for (int i : PathFinder.NEIGHBOURS8){
					if (open(pos + i)
							&& Dungeon.level.trueDistance(pos + i, enemy.pos) > bestDist){
						bestPos = pos + i;
						bestDist = Dungeon.level.trueDistance(pos + i, enemy.pos);
					}
				}
			}

			Actor.add(new Pushing(this, pos, bestPos));
			pos = bestPos;

			//find closest cell that is adjacent to the enemy, and put the servant there
			bestDist = Dungeon.level.trueDistance(enemy.pos, pos);
			bestPos = enemy.pos;
			for (int i : PathFinder.NEIGHBOURS8){
				if (open(enemy.pos + i)
						&& Dungeon.level.trueDistance(enemy.pos + i, pos) < bestDist){
					bestPos = enemy.pos + i;
					bestDist = Dungeon.level.trueDistance(enemy.pos + i, pos);
				}
			}

			if (bestPos != enemy.pos) ScrollOfTeleportation.appear(furthest, bestPos);
			yell(Messages.get(this, "teleport_" + Random.IntRange(1, 2)));
			return true;
		}
		return false;
	}

	private HashSet<Mob> getSubjects(){
		HashSet<Mob> subjects = new HashSet<>();
		for (Mob m : Dungeon.level.mobs){
			if (m.alignment == alignment && (isSummonedMob(m))){
				subjects.add(m);
			}
		}
		return subjects;
	}

	private boolean isSummonedMob(Mob m){
		return isSummonedMob(m.getClass());
	}

	private boolean isSummonedMob(Class<?> c){
		return HDKSummon.HDKGhoul.class.isAssignableFrom(c)
				|| Warlock.class.isAssignableFrom(c)
				|| Monk.class.isAssignableFrom(c);
	}

	private boolean damageFromMagic(Object cause){
		return cause instanceof Wand || cause instanceof Buff || cause instanceof Blob
				|| cause instanceof Scroll || cause instanceof Stone || cause instanceof Bomb;
	}

	private boolean damageFromMissile(Char enemy){
		if (enemy instanceof Hero) {
			return ((Hero) enemy).belongings.thrownWeapon instanceof MissileWeapon;
		}
		return false;
	}

	@Override
	public int defenseProc(Char enemy, int damage) {

		if (phase == 2) {
			if (damageFromMissile(enemy)) {
				if (buff(HDKBuff.MustPhysicalAtk.class) == null) {
					Buff.affect(this, HDKBuff.MustPhysicalAtk.class);
				} else {
					damage = 0;
					if (sprite != null) {
						sprite.add(CharSprite.State.SHIELDED);
						sprite.remove(CharSprite.State.SHIELDED);
					}
				}
			} else if (enemy instanceof Hero) {
				Buff.detach(this, HDKBuff.MustPhysicalAtk.class);
			}
		}

		//the thorn aura of the fourth phase throws the blow straight back
		ThornsShield.reflect(this, enemy, damage);

		return super.defenseProc(enemy, damage);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		if (dmg > HT / 4){
			dmg = (dmg - HT / 4) / 4 + HT / 4;
		}

		//while the aura is up nothing but a blow from a character touches him
		if (ThornsShield.immuneTo(this, src)){
			dmg = 0;
		}

		if (phase == 2){
			if (damageFromMagic(src)) {
				if (buff(HDKBuff.MustPhysicalAtk.class) == null) {
					Buff.affect(this, HDKBuff.MustPhysicalAtk.class);
				} else {
					dmg = 0;
					if (sprite != null) {
						sprite.add(CharSprite.State.SHIELDED);
						sprite.remove(CharSprite.State.SHIELDED);
					}
				}
			}
		}

		if (phase == 3){
			dmg = GME.accurateRound(dmg * (1f / (1 << getStatueCount())));
		}

		if (phase <= 0){
			dmg = 0;
			notice();
		}
		int beforeHP = HP;
		super.damage(dmg, src);
		int lostHP = -HP + beforeHP;

		summonCD -= lostHP / 4f;

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null) {
			lock.addTime(dmg);
		}

		if (phase == 4 && !sacrifice_prepared){
			sacrifice_cd -= lostHP / 2.1f;
			if (sacrifice_cd < 0){
				spend(-TICK);
			}
		}

		if (HP <= 0 && isAlive()){
			shiftPhase();
		}

		if (phase == 2 && lostHP >= HT / 10){
			need_tele = true;
		}
	}

	@Override
	public boolean isAlive() {
		return !(HP <= 0 && phase >= 4);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		GameScene.bossSlain();
		Dungeon.level.unseal();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment == Alignment.ENEMY){
				m.die(this);
			}
		}
		//the keys are cut for the floor he died on, so they still work in the sandbox
		IronKey key = new IronKey();
		key.depth = Dungeon.depth;
		key.quantity(4);
		Dungeon.level.drop(key, pos).sprite.drop();
		GoldenKey gkey = new GoldenKey();
		gkey.depth = Dungeon.depth;
		gkey.quantity(3);
		Dungeon.level.drop(gkey, pos).sprite.drop();
		Dungeon.level.drop(new KingsCrown(), pos).sprite.drop();
		yell(Messages.get(this, "defeated"));
		Buff.detach(Dungeon.hero, ZeroAttack.class);
		Buff.detach(Dungeon.hero, PositiveBuffProhibition.class);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("phase_king", phase);
		bundle.put("summoncd_king", summonCD);
		bundle.put("should_empower", shouldEmpower);
		bundle.put("empowered_times", empowered);
		bundle.put("sacrifice_is_prepared", sacrifice_prepared);
		bundle.put("sacrifice_has_executed", sacrifice_executed);
		bundle.put("sacrifice_cd", sacrifice_cd);
		bundle.put("p3_statue_last", p3_statue);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt("phase_king");
		summonCD = bundle.getFloat("summoncd_king");
		shouldEmpower = bundle.getBoolean("should_empower");
		empowered = bundle.getInt("empowered_times");
		sacrifice_prepared = bundle.getBoolean("sacrifice_is_prepared");
		sacrifice_executed = bundle.getInt("sacrifice_has_executed");
		sacrifice_cd = bundle.getFloat("sacrifice_cd");
		p3_statue = bundle.getInt("p3_statue_last");
	}
}
