package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.ArknightsSewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SarkazCenturionSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.Camera;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Arknights PD's floor 5 boss. Every few attacks it charges a blow that hits everything around it.
 * At half health and again near the end it flies into a rage (it summons two originium slugs, takes a tenth
 * of the damage and moves faster for 8 turns), then falls asleep and two Dublinn scouts join in.
 * The mod's own multi hit damage system was cut, damage() does the same work. The animations drive the
 * charged blow and the rage, and when there is no sprite (headless tests, sprite not in a scene yet) they run at once.
 */
public class SarkazCenturion extends Mob {

	{
		HP = HT = 150;
		EXP = 10;
		defenseSkill = 6;
		spriteClass = SarkazCenturionSprite.class;

		properties.add(Property.BOSS);
		properties.add(Property.DEMONIC);
	}

	//true from the moment the rage starts until its animation ends, it takes no damage then
	public boolean berserkUnannounced;

	private int phase = 1;
	private int abilityCd = resetAbilityCd();

	private int resetAbilityCd() {
		return 4-phase; //every 3/2/1 attacks trigger once
	}

	private boolean animates() {
		return sprite instanceof SarkazCenturionSprite && sprite.parent != null;
	}

	@Override
	protected boolean act() {

		if (buff(CenturionBerserk.class) == null) {
			if (sprite instanceof SarkazCenturionSprite) ((SarkazCenturionSprite) sprite).spray(false);
			BossHealthBar.bleed(false);
		}
		if (abilityCd == 0 && paralysed <= 0 && buff(MagicalSleep.class) == null) {
			//if it can use its blow it always does, unless controlled
			if (animates()) {
				((SarkazCenturionSprite) sprite).performAbility();
				return false;
			}
			doAbility( false );
			return true;
		}

		return super.act();
	}

	@Override
	public int damageRoll() {

		float bonus = 1f;
		if (abilityCd == 0) {
			switch (phase) {
				case 1: bonus = 1.2f; break;
				case 2: bonus = 1.5f; break;
				case 3: bonus = 2f; break;
			}
		}

		if (buff(CenturionBerserk.class) != null) {
			bonus += 0.6f;
		}

		return (int) (bonus * Random.NormalIntRange( 1, 8 ));
	}

	@Override
	public int attackSkill( Char target ) {
		int attack = 10;
		if (abilityCd == 0) {
			attack += 20;
		}
		return attack;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 2);
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {

		boolean result = super.attack( enemy, dmgMulti, dmgBonus, accMulti );

		if (abilityCd > 0) { //the blow does not charge itself
			abilityCd--;
			if (abilityCd == 0 && sprite instanceof SarkazCenturionSprite) {
				((SarkazCenturionSprite) sprite).chargingAbility();
			}
		}
		return result;
	}

	/** The charged blow, it hits every creature next to it, friend or foe. */
	public void doAbility( boolean fromSprite ) {
		int count = 0;
		for (int i : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(pos + i);
			if (ch != null && ch != this) {

				Char temp = null;
				if (ch instanceof Mob) {
					temp = ((Mob) ch).enemy;
				}
				attack(ch);

				//the blow should not turn the monsters it hits against the centurion
				if (ch instanceof Mob) {
					((Mob) ch).enemy = temp;
				}

				count++;
				if (ch instanceof Hero) {
					count += 3;
				}
			}
		}

		if (Camera.main != null) Camera.main.shake( 2 + GameMath.gate( 1, count, 8), 0.2f );

		abilityCd = resetAbilityCd();
		spend(attackDelay());
		if (fromSprite) next();
	}

	@Override
	public void damage( int dmg, Object src ) {

		if (berserkUnannounced) dmg = 0;

		if (phase == 3) {
			dmg /= 2;
		}

		if (buff(CenturionBerserk.class) != null) {
			dmg = (int) Math.ceil(dmg / 10f);
		}

		//a single hit never skips a phase, it stops at the next threshold
		if (phase == 1) dmg = Math.min( dmg, Math.max( 0, HP - 75 ) );
		else if (phase == 2) dmg = Math.min( dmg, Math.max( 0, HP - 15 ) );

		int before = HP;
		super.damage(dmg, src);

		LockedFloor lock = Dungeon.hero != null ? Dungeon.hero.buff(LockedFloor.class) : null;
		if (lock != null) lock.addTime( (before - HP) * 2 );

		if (phase == 1 && HP <= 75 && isAlive()) {
			HP = 75;
			phase++;
			startBerserk();
		} else if (phase == 2 && HP <= 15 && isAlive()) {
			HP = 15;
			phase++;
			startBerserk();
		}
	}

	private void startBerserk() {
		berserkUnannounced = true;
		Buff.affect(this, CenturionBerserk.class).on(8f);
		spend(1f);
		if (animates()) {
			((SarkazCenturionSprite) sprite).updateBerserk(true);
			((SarkazCenturionSprite) sprite).playBerserk(); //the sprite calls afterBerserk when the animation ends
		} else {
			afterBerserk();
		}
	}

	public void afterBerserk() {
		if (!berserkUnannounced) return;
		BossHealthBar.bleed(true);
		abilityCd = resetAbilityCd();
		if (sprite instanceof SarkazCenturionSprite) ((SarkazCenturionSprite) sprite).spray(true);
		int strength = 3;
		for (int i : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(pos + i);
			if (ch instanceof Hero) {
				int oppositeHero = ch.pos + (ch.pos - pos);
				Ballistica trajectory = new Ballistica(ch.pos, oppositeHero, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(ch, trajectory, 2);
				strength *= 3;
				break;
			}
		}
		if (Camera.main != null) Camera.main.shake( strength, 0.2f );

		if (Dungeon.level instanceof ArknightsSewerBossLevel) ((ArknightsSewerBossLevel) Dungeon.level).onBerserkBegin();
		berserkUnannounced = false;
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return berserkUnannounced || super.isInvulnerable( effect );
	}

	@Override
	public void die( Object cause ) {

		super.die( cause );

		Dungeon.level.unseal();

		GameScene.bossSlain();

		if (Dungeon.level instanceof ArknightsSewerBossLevel) {
			Dungeon.level.drop( new WornKey( Dungeon.depth ), pos ).sprite.drop();
		}

		Badges.validateBossSlain();

		yell( Messages.get(this, "defeated") );
	}

	@Override
	public float speed() {
		return super.speed() * (buff( CenturionBerserk.class ) != null ? 1.33f : 1f);
	}

	private static final String PHASE = "phase";
	private static final String ABILITY_CD = "ability_cd";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( PHASE, phase );
		bundle.put( ABILITY_CD, abilityCd );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt(PHASE);
		abilityCd = bundle.getInt(ABILITY_CD);
		if (phase < 1) phase = 1;

		BossHealthBar.assignBoss(this);
		if (buff(CenturionBerserk.class) != null) {
			BossHealthBar.bleed(true);
		}
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();

		if (abilityCd == 0 && sprite instanceof SarkazCenturionSprite) {
			((SarkazCenturionSprite) sprite).chargingAbility();
		}
	}

	public static class CenturionBerserk extends Buff {

		private static final String LEFT	= "left";
		private float left;

		@Override
		public boolean act() {
			spend( TICK );
			left -= TICK;

			if (left <= 0 && target.isAlive()) {
				if (Dungeon.level instanceof ArknightsSewerBossLevel) ((ArknightsSewerBossLevel) Dungeon.level).onBerserkEnd();
				if (target.sprite != null) target.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(SarkazCenturion.class, "sleep"));
				if (target.sprite instanceof SarkazCenturionSprite) {
					((SarkazCenturionSprite) target.sprite).updateBerserk(false);
					((SarkazCenturionSprite) target.sprite).spray(false);
				}
				Buff.affect(target, MagicalSleep.class);
				if (target instanceof SarkazCenturion) {
					((SarkazCenturion) target).abilityCd = ((SarkazCenturion) target).resetAbilityCd();
				}
				BossHealthBar.bleed(false);
				detach();
			}

			return true;
		}

		public void on(float time) {
			left = time;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( LEFT, left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			left = bundle.getFloat( LEFT );
		}
	}

	/** The slugs and scouts the centurion calls in. They leave when it falls. */
	public static class DerivativeOriginiumSlug extends OriginiumSlug {
		{
			EXP = 0;
			maxLvl = -2;
		}
	}

	public static class DerivativeDublinnScout extends DublinnScout {
		{
			EXP = 0;
			maxLvl = -2;
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
		}
	}
}
