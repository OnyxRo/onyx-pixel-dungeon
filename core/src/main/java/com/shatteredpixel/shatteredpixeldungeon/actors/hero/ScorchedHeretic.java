/*
 * Onyx's Pixel Dungeon, Scorched PD's Heretic.
 * Ported from Scorched Pixel Dungeon (dreamdream2020), GPL v3.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.heretic.Conflict;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.heretic.Metamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.HereticSummon;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BoneBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.BlindPowder;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//scorched, Scorched PD's Heretic. The kit and every talent hook live here, so each hook elsewhere is one line
public class ScorchedHeretic {

	public static final String AC_CURSE = "HERETIC_CURSE";
	public static final String AC_RUNE  = "HERETIC_RUNE";

	public static boolean is( Hero hero ){
		return hero != null && hero.heroClass == HeroClass.HERETIC;
	}

	private static int pts( Talent t ){
		return Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(t);
	}

	public static void init( Hero hero ){
		(hero.belongings.weapon = new BoneBlade()).identify();
		BlindPowder powders = new BlindPowder();
		powders.quantity(5).collect();
		Dungeon.quickslot.setSlot(0, powders);
		new ScrollOfRemoveCurse().identify();
		new PotionOfPurity().identify();
	}

	private static boolean anyBleeding(){
		if (Dungeon.level == null) return false;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.buff(Bleeding.class) != null) return true;
		}
		return false;
	}

	private static boolean cursedArmor( Hero hero ){
		Armor a = hero.belongings.armor();
		return a != null && (a.cursed || a.hasCurseGlyph());
	}

	private static boolean cursedWeapon( Hero hero ){
		return hero.belongings.weapon() instanceof MeleeWeapon
				&& (((MeleeWeapon) hero.belongings.weapon()).hasCurseEnchant() || hero.belongings.weapon().cursed);
	}

	// Ascetic, more strength while starving
	public static int strBonus( Hero hero ){
		if (!hero.hasTalent(Talent.ASCETIC)) return 0;
		return hero.isStarving() ? hero.pointsInTalent(Talent.ASCETIC) : 0;
	}

	// Malevolent Armor, cursed armor blocks more
	public static int drBonus( Hero hero ){
		if (hero.hasTalent(Talent.MALEVOLENT_ARMOR) && cursedArmor(hero)){
			return hero.pointsInTalent(Talent.MALEVOLENT_ARMOR) == 2 ? 2 : 1;
		}
		return 0;
	}

	// Rush of Blood, faster while something bleeds. The mod stacked this once per bleeding monster, here it counts once
	public static float speed( Hero hero, float speed ){
		if (hero.hasTalent(Talent.RUSH_OF_BLOOD) && anyBleeding()){
			speed *= hero.pointsInTalent(Talent.RUSH_OF_BLOOD) >= 2 ? 1.5f : 1.333f;
		}
		return speed;
	}

	public static float attackDelay( Hero hero, float delay ){
		if (hero.buff(Metamorphosis.RippingClawTracker.class) != null){
			hero.buff(Metamorphosis.RippingClawTracker.class).detach();
			return 0;
		}
		if (hero.pointsInTalent(Talent.RUSH_OF_BLOOD) == 3 && anyBleeding()) delay *= 0.75f;
		if (hero.buff(MetamorphosisBuff.class) != null) delay *= 0.5f;
		return delay;
	}

	//the demon form uses the eighth row of the Heretic's sheet
	public static boolean demonForm( Hero hero ){
		return is(hero) && hero.buff(MetamorphosisBuff.class) != null
				&& hero.belongings.armor() instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.HereticArmor;
	}

	public static void onHeroTurn( Hero hero ){
		if (hero.subClass == HeroSubClass.BLOODKNIGHT && hero.buff(BloodKnightTrigger.class) == null && Dungeon.level != null){
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
				if (m.buff(Bleeding.class) != null && Dungeon.level.heroFOV[m.pos]){
					Buff.affect(hero, BloodKnightTrigger.class).set();
					break;
				}
			}
		}
		if (hero.hasTalent(Talent.SUBLIMATION) && hero.buff(Sublimation.class) == null
				&& hero.isAlive() && hero.HP <= hero.HT/2){
			Buff.append(hero, Sublimation.class);
		}
	}

	public static int attackProc( Hero hero, Char enemy, int dmg ){
		if (hero.subClass == HeroSubClass.BLOODKNIGHT && cursedWeapon(hero)
				&& enemy.isAlive() && Random.Int(3) == 0){
			Buff.affect(enemy, Bleeding.class).set(Math.round(dmg * 0.25f));
		}

		if (hero.pointsInTalent(Talent.OVERWHELM) == 2 && enemy.isAlive()
				&& (enemy.buff(Terror.class) != null || enemy.buff(Charm.class) != null || enemy.buff(Vertigo.class) != null)){
			Buff.affect(enemy, Paralysis.class, 1f);
		}

		if (hero.hasTalent(Talent.TRANSFER_HARM) && enemy instanceof Mob && cursedWeapon(hero)
				&& hero.buff(TransferHarmCooldown.class) == null
				&& enemy.buff(TransferHarmTracker.class) == null){
			transferHarm(hero, enemy, dmg);
		}
		return dmg;
	}

	@SuppressWarnings("unchecked")
	private static final Class<? extends Buff>[] HARMS = new Class[]{ Poison.class, Cripple.class, Weakness.class,
			Vulnerable.class, Hex.class, Bleeding.class, Slow.class, Vertigo.class, Burning.class, Chill.class,
			Ooze.class, Roots.class, Blindness.class };

	private static void transferHarm( Hero hero, Char enemy, int dmg ){
		boolean any = false;
		for (Class<? extends Buff> c : HARMS) if (hero.buff(c) != null) any = true;
		if (!any) return;

		if (enemy.sprite != null) enemy.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
		Buff.affect(hero, TransferHarmCooldown.class, hero.pointsInTalent(Talent.TRANSFER_HARM) >= 2 ? 10f : 20f);
		Buff.affect(enemy, TransferHarmTracker.class);
		int pow = Math.max(1, Math.round(dmg * 0.6f));

		if (hero.buff(Poison.class) != null) Buff.affect(enemy, Poison.class).set(pow);
		if (hero.buff(Cripple.class) != null) Buff.affect(enemy, Cripple.class, pow);
		if (hero.buff(Weakness.class) != null) Buff.affect(enemy, Weakness.class, pow);
		if (hero.buff(Vulnerable.class) != null) Buff.affect(enemy, Vulnerable.class, pow);
		if (hero.buff(Hex.class) != null) Buff.affect(enemy, Hex.class, pow);
		if (hero.buff(Bleeding.class) != null) Buff.affect(enemy, Bleeding.class).set(pow);
		if (hero.buff(Slow.class) != null) Buff.affect(enemy, Slow.class, pow);
		if (hero.buff(Vertigo.class) != null) Buff.affect(enemy, Vertigo.class, pow);
		if (hero.buff(Burning.class) != null) Buff.affect(enemy, Burning.class).reignite(enemy);
		if (hero.buff(Chill.class) != null) Buff.affect(enemy, Chill.class, pow);
		if (hero.buff(Ooze.class) != null) Buff.affect(enemy, Ooze.class).set(pow);
		if (hero.buff(Roots.class) != null) Buff.affect(enemy, Roots.class, pow);
		if (hero.buff(Blindness.class) != null) Buff.affect(enemy, Blindness.class, pow);

		if (hero.pointsInTalent(Talent.TRANSFER_HARM) == 3){
			for (Class<? extends Buff> c : HARMS){
				Buff b = hero.buff(c);
				if (b != null) b.detach();
			}
		}
	}

	public static int damageTaken( Hero hero, int dmg, Object src ){
		if (src == null) return dmg;
		if (hero.hasTalent(Talent.MALEVOLENT_ARMOR) && cursedArmor(hero) && AntiMagic.RESISTS.contains(src.getClass())){
			dmg = Math.max(0, dmg - (hero.pointsInTalent(Talent.MALEVOLENT_ARMOR) == 2 ? 2 : 1));
		}
		if (hero.hasTalent(Talent.HELLISH_RESISTANCE) && src instanceof Eye.DeathGaze){
			dmg = hero.pointsInTalent(Talent.HELLISH_RESISTANCE) >= 3 ? 0 : Math.round(dmg * 0.5f);
		}
		if (src instanceof Char && hero.buff(MetamorphosisBuff.class) != null && hero.hasTalent(Talent.CRIPPLING_STING)
				&& Dungeon.level.distance(hero.pos, ((Char) src).pos) > 1){
			Metamorphosis.CripplingStingFire(((Char) src).pos);
		}
		return dmg;
	}

	// Pact of Knot at +3, the fiend dies in the hero's place
	public static boolean preventsDeath( Hero hero ){
		if (hero.pointsInTalent(Talent.PACT_OF_KNOT) < 3 || hero.buff(PactOfKnotCooldown.class) != null) return false;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof HereticSummon && m.isAlive()){
				hero.HP = 1;
				if (hero.sprite != null) hero.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
				Sample.INSTANCE.play( Assets.Sounds.CURSED );
				Buff.affect(hero, PactOfKnotCooldown.class, 100f);
				m.die(hero);
				return true;
			}
		}
		return false;
	}

	// Pact of Knot, potions the Summoner drinks also work on his fiend
	public static void sharePotion( Hero hero, String kind ){
		if (hero == null || !hero.hasTalent(Talent.PACT_OF_KNOT) || Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (!(m instanceof HereticSummon)) continue;
			switch (kind){
				case "healing": PotionOfHealing.cure(m); PotionOfHealing.heal(m); break;
				case "purity": Buff.prolong(m, BlobImmunity.class, BlobImmunity.DURATION); break;
				case "shielding": Buff.affect(m, Barrier.class).setShield((int) (0.6f * hero.HT + 10)); break;
			}
		}
	}

	// Pact of Knot at +2, healing from dew and plants is shared too
	public static void shareHeal( Hero hero, int amount ){
		if (hero == null || hero.pointsInTalent(Talent.PACT_OF_KNOT) < 2 || amount <= 0 || Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof HereticSummon){
				m.HP = Math.min(m.HT, m.HP + amount);
			}
		}
	}

	public static boolean freeUnequip( Hero hero ){
		return hero.pointsInTalent(Talent.ENHANCED_CURSE) == 3;
	}

	// Enhanced Curse, cursed gear counts as upgraded
	public static int curseBonus( boolean cursedGear ){
		if (!cursedGear) return 0;
		int p = pts(Talent.ENHANCED_CURSE);
		return p >= 2 ? 2 : p;
	}

	// the Heretic keeps curse enchantments and glyphs through upgrades
	public static boolean keepsCurse( boolean hasCurse ){
		return hasCurse && is(Dungeon.hero);
	}

	public static boolean quickMeal( Item food ){
		return food instanceof MysteryMeat && pts(Talent.BUTCHERY) == 2;
	}

	// Chaos Adept, cursed wands lose their worst effects at +1 and only roll good ones at +2
	public static boolean noVeryRare(){
		return pts(Talent.CHAOS_ADEPT) >= 1;
	}
	public static boolean chaosSafe(){
		return pts(Talent.CHAOS_ADEPT) >= 2;
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.ACCURSEDS_INTUITION){
			for (Item item : hero.belongings){
				item.cursedKnown = true;
				if (hero.pointsInTalent(Talent.ACCURSEDS_INTUITION) >= 2 || item.isEquipped(hero)){
					if (cursedItem(item)) item.identify();
				}
			}
		}
	}

	private static boolean cursedItem( Item item ){
		return item.cursed
				|| (item instanceof Weapon && ((Weapon) item).hasCurseEnchant())
				|| (item instanceof Armor && ((Armor) item).hasCurseGlyph());
	}

	public static void onItemEquipped( Hero hero, Item item ){
		if (hero.hasTalent(Talent.ACCURSEDS_INTUITION) && cursedItem(item)) item.identify();
	}

	public static void onItemCollected( Hero hero, Item item ){
		if (hero.hasTalent(Talent.ACCURSEDS_INTUITION)){
			item.cursedKnown = true;
			if (hero.pointsInTalent(Talent.ACCURSEDS_INTUITION) == 2 && cursedItem(item)) item.identify();
		}
	}

	public static void onItemIdentified( Hero hero ){
		if (hero != null && hero.hasTalent(Talent.KNOWLEDGE_IS_POWER)){
			Buff.affect(hero, AdrenalineSurge.class).reset(1, 10f + 5f * hero.pointsInTalent(Talent.KNOWLEDGE_IS_POWER));
		}
	}

	// Butchery, small beasts drop meat, four in all
	public static void onMobLoot( Mob mob ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.hasTalent(Talent.BUTCHERY)) return;
		if (!(mob instanceof Rat || mob instanceof Albino || mob instanceof Snake || mob instanceof Crab)) return;
		ButcheryMeat counter = Buff.affect(hero, ButcheryMeat.class);
		if (counter.count() < 4){
			counter.countUp(1);
			Dungeon.level.drop(new MysteryMeat(), mob.pos).sprite.drop();
		}
	}

	// Curse of Conflict talents
	public static void onMobDamaged( Mob mob, int damage ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || mob.buff(Conflict.ConflictTracker.class) == null) return;
		int shAmt = Math.round(damage * 0.2f * hero.pointsInTalent(Talent.EATER_OF_CONFLICT));
		if (shAmt > 0){
			Buff.affect(hero, Barrier.class).incShield(shAmt);
		}
	}

	public static void onMobDie( Mob mob ){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		if (mob.alignment != Char.Alignment.ALLY){
			MetamorphosisBuff morph = hero.buff(MetamorphosisBuff.class);
			if (morph != null && hero.hasTalent(Talent.CARNAGE)) morph.extend(hero.pointsInTalent(Talent.CARNAGE));
		}
		if (mob.buff(Conflict.ConflictTracker.class) != null && hero.hasTalent(Talent.END_OF_CONFLICT)){
			float power = mob.HT * (0.3f + 0.1f * hero.pointsInTalent(Talent.END_OF_CONFLICT));
			float dur = hero.pointsInTalent(Talent.END_OF_CONFLICT) == 4 ? 2f : 3f;
			if (hero.fieldOfView != null && hero.fieldOfView[mob.pos]){
				GameScene.flash(0x80FFFFFF);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
			}
			PathFinder.buildDistanceMap( mob.pos, com.watabou.utils.BArray.not( Dungeon.level.solid, null ), 2 );
			for (int i = 0; i < PathFinder.distance.length; i++){
				if (PathFinder.distance[i] < Integer.MAX_VALUE){
					Char ch = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(i);
					if (ch != null && ch != mob && ch.alignment != hero.alignment){
						ch.damage((int) power, mob);
						if (ch.isAlive() && hero.pointsInTalent(Talent.END_OF_CONFLICT) >= 3){
							Buff.prolong(ch, Blindness.class, dur);
						}
					}
				}
			}
		}
	}

	// Fiend Warp, the fiend swaps in from a distance
	public static boolean fiendWarp( Char ally, Char c ){
		return c instanceof Hero && ally instanceof HereticSummon && ally.alignment == Char.Alignment.ALLY
				&& Dungeon.level.distance(ally.pos, c.pos) <= 2 * pts(Talent.FIEND_WARP);
	}

	public static boolean hitsAnyway( Char attacker, Char defender ){
		return attacker == Dungeon.hero && Dungeon.hero.hasTalent(Talent.OVERWHELM)
				&& (defender.buff(Charm.class) != null || defender.buff(Terror.class) != null || defender.buff(Vertigo.class) != null);
	}

	// the Blood Knight sees bleeding monsters, Serum turns their blood into dew
	public static void onBleed( Char target, boolean afterDamage ){
		Hero hero = Dungeon.hero;
		if (hero == null || target == hero || target.alignment == hero.alignment) return;
		if (!afterDamage){
			if (hero.subClass == HeroSubClass.BLOODKNIGHT){
				Buff.append(hero, com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight.CharAwareness.class, 1f).charID = target.id();
			}
			if (hero.pointsInTalent(Talent.SERUM) == 3 && Random.Int(4) == 0){
				Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop(), target.pos).sprite.drop();
			}
		} else if (!target.isAlive() && hero.pointsInTalent(Talent.SERUM) >= 2){
			Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop(), target.pos).sprite.drop();
		}
	}

	// the curse action on weapons, armor and wands
	public static void addCurseAction( Item item, Hero hero, ArrayList<String> actions ){
		if (!is(hero)) return;
		if ((item instanceof MeleeWeapon || item instanceof Armor || item instanceof Wand) && !(item instanceof MissileWeapon)){
			actions.add(AC_CURSE);
		}
	}

	public static boolean doCurse( Item item, Hero hero, String action ){
		if (!AC_CURSE.equals(action)) return false;
		if (item instanceof Wand){
			if (item.cursed){
				GLog.w(Messages.get(ScorchedHeretic.class, "fail_curse"));
				return true;
			}
			item.cursed = true;
			item.cursedKnown = true;
		} else {
			if (!item.isEquipped(hero)){
				GLog.w(Messages.get(ScorchedHeretic.class, "need_equip"));
				return true;
			}
			if (item instanceof Weapon){
				Weapon w = (Weapon) item;
				if (w.hasCurseEnchant()){ GLog.w(Messages.get(ScorchedHeretic.class, "fail_curse")); return true; }
				w.enchant(Weapon.Enchantment.randomCurse());
			} else if (item instanceof Armor){
				Armor a = (Armor) item;
				if (a.hasCurseGlyph()){ GLog.w(Messages.get(ScorchedHeretic.class, "fail_curse")); return true; }
				a.inscribe(Armor.Glyph.randomCurse());
			}
			item.cursed = true;
			item.cursedKnown = true;
		}
		GLog.p(Messages.get(ScorchedHeretic.class, "cursed", item.name()));
		hero.spend(1f);
		hero.busy();
		if (hero.sprite != null){
			hero.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
			hero.sprite.operate(hero.pos);
		}
		Sample.INSTANCE.play( Assets.Sounds.CURSED );
		Item.updateQuickslot();
		return true;
	}

	// Rune of Curse, a runestone becomes a chosen curse on the equipped weapon or armor
	public static void addRuneAction( Hero hero, ArrayList<String> actions ){
		if (is(hero) && hero.hasTalent(Talent.RUNE_OF_CURSE)) actions.add(AC_RUNE);
	}

	public static boolean doRune( Runestone stone, Hero hero, String action ){
		if (!AC_RUNE.equals(action)) return false;
		final Weapon wep = hero.belongings.weapon() instanceof MeleeWeapon ? (Weapon) hero.belongings.weapon() : null;
		final Armor arm = hero.belongings.armor();
		if (wep == null && arm == null){
			GLog.w(Messages.get(ScorchedHeretic.class, "need_equip"));
			return true;
		}
		stone.detach(hero.belongings.backpack);
		if (wep != null && arm != null){
			GameScene.show(new WndOptions(Messages.titleCase(Messages.get(ScorchedHeretic.class, "rune_title")),
					Messages.get(ScorchedHeretic.class, "rune_pick"), wep.name(), arm.name()){
				@Override
				protected void onSelect( int index ){
					runeChoices(hero, index == 0 ? wep : null, index == 0 ? null : arm);
				}
			});
		} else {
			runeChoices(hero, wep, arm);
		}
		return true;
	}

	private static void runeChoices( Hero hero, Weapon wep, Armor arm ){
		int n = hero.pointsInTalent(Talent.RUNE_OF_CURSE) >= 2 ? 5 : 3;
		final Object[] picks = new Object[n];
		String[] names = new String[n];
		ArrayList<Class> seen = new ArrayList<>();
		if (wep != null && wep.enchantment != null) seen.add(wep.enchantment.getClass());
		if (arm != null && arm.glyph != null) seen.add(arm.glyph.getClass());
		for (int i = 0; i < n; i++){
			if (wep != null){
				Weapon.Enchantment e = Weapon.Enchantment.randomCurse(seen.toArray(new Class[0]));
				picks[i] = e; names[i] = e.name(); seen.add(e.getClass());
			} else {
				Armor.Glyph g = Armor.Glyph.randomCurse(seen.toArray(new Class[0]));
				picks[i] = g; names[i] = g.name(); seen.add(g.getClass());
			}
		}
		GameScene.show(new WndOptions(Messages.titleCase(Messages.get(ScorchedHeretic.class, "rune_title")),
				Messages.get(ScorchedHeretic.class, "rune_desc"), names){
			@Override
			protected void onSelect( int index ){
				if (wep != null) wep.enchant((Weapon.Enchantment) picks[index]);
				else arm.inscribe((Armor.Glyph) picks[index]);
				GLog.p(Messages.get(ScorchedHeretic.class, "rune_result"));
				Sample.INSTANCE.play( Assets.Sounds.MELD );
			}
		});
	}

	// cursed glyphs that turn in the Heretic's favour
	public static void glyphProc( Armor.Glyph glyph, Armor armor, Char defender ){
		if (defender != Dungeon.hero || !is(Dungeon.hero)) return;
		Hero hero = (Hero) defender;
		int lvl = armor.buffedLvl();
		String g = glyph.getClass().getSimpleName();
		switch (g){
			case "AntiEntropy":
				Buff.affect(hero, Swiftthistle.TimeBubble.class).set(Random.NormalFloat(2f, lvl + 2f));
				break;
			case "Corrosion":
				Buff.affect(hero, ElixirOfAquaticRejuvenation.AquaHealing.class).set(5 + Random.NormalIntRange(1 + lvl, Math.max(1 + lvl, 2 * lvl)));
				break;
			case "Overgrowth":
			case "Stench":
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
					if (mob.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[mob.pos]){
						if (g.equals("Overgrowth")){
							Buff.affect(mob, Roots.class, 5f + Random.NormalFloat(lvl * 0.5f, lvl * 1.5f));
						} else {
							Buff.affect(mob, Paralysis.class, 3f + Random.NormalFloat(lvl * 0.33f, lvl * 0.66f));
						}
					}
				}
				break;
		}
	}

	public static void multiplicityProc( Armor armor, Mob m ){
		if (!is(Dungeon.hero) || m == null || m.alignment != Char.Alignment.ENEMY) return;
		Buff.affect(m, Amok.class, 10f + armor.buffedLvl() * 2f);
		if (m.sprite != null) m.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
	}

	// the Summoner raises a fiend from a monster that dies under a harmful effect
	public static void onCharDeath( Char ch ){
		Hero hero = Dungeon.hero;
		if (hero == null || ch == hero || ch instanceof HereticSummon || Dungeon.level == null) return;
		if (hero.subClass != HeroSubClass.SUMMONER) return;
			int summmonPos = ch.pos;
			int summonHT = ch.HT;
			Char.Alignment alignment1 = ch.alignment;
			if (alignment1 != hero.alignment){
				if (Dungeon.hero.isAlive() && Dungeon.level.heroFOV[summmonPos]
						&& Dungeon.hero.subClass == HeroSubClass.SUMMONER) {
					boolean found = false;
					for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
						if (m instanceof HereticSummon) { found = true; } }
					// DoT first
					if (ch.buff(Burning.class) != null) {
						if (!found) {
							HereticSummon.FireSummon summon = new HereticSummon.FireSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9) {
								CellEmitter.get(summmonPos + i).burst(FlameParticle.FACTORY, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
					else if (ch.buff(Bleeding.class) != null) {
						if (!found) {
							HereticSummon.BloodSummon summon = new HereticSummon.BloodSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9){
								CellEmitter.get(summmonPos+i).burst(BloodParticle.FACTORY, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
					else if (ch.buff(Poison.class) != null
							|| ch.buff(Corrosion.class) != null
							|| ch.buff(Ooze.class) != null) {
						if (!found) {
							HereticSummon.PoisonSummon summon = new HereticSummon.PoisonSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9){
								CellEmitter.get(summmonPos+i).burst(PoisonParticle.SPLASH, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
					// non-DoT
					else if (ch.buff(Chill.class) != null
							|| ch.buff(Frost.class) != null) {
						if (!found) {
							HereticSummon.FrostSummon summon = new HereticSummon.FrostSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							summon.cantzap();
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9) {
								CellEmitter.get(summmonPos + i).burst(com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.MagicParticle.FACTORY, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
					else if (ch.buff(Doom.class) != null
							|| ch.buff(Corruption.class) != null) {
						if (!found) {
							HereticSummon.ArcaneSummon summon = new HereticSummon.ArcaneSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9) {
								CellEmitter.get(summmonPos + i).burst(PurpleParticle.BURST, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
					else if (ch.buff(Cripple.class) != null
							|| ch.paralysed > 0) {
						if (!found) {
							HereticSummon.EarthSummon summon = new HereticSummon.EarthSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							summon.cantzap();
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9) {
								CellEmitter.get(summmonPos + i).burst(com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.EarthParticle.FACTORY, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
					else if (ch.buff(Weakness.class) != null
							|| ch.buff(Vulnerable.class) != null
							|| ch.buff(Hex.class) != null) {
						if (!found) {
							HereticSummon.DarkSummon summon = new HereticSummon.DarkSummon();
							summon.pos = summmonPos;
							summon.summon(summonHT);
							GameScene.add(summon);
							if (summon.sprite != null) summon.sprite.alpha( 0 );
							if (summon.sprite != null) summon.sprite.parent.add( new AlphaTweener( summon.sprite, 1, 0.5f ) );
							for (int i : PathFinder.NEIGHBOURS9) {
								CellEmitter.get(summmonPos + i).burst(ShadowParticle.CURSE, 10); }
							Sample.INSTANCE.play(Assets.Sounds.MELD);
						}
					}
				}
			}
	}

	public static class TransferHarmTracker extends Buff {}

	public static class ButcheryMeat extends CounterBuff {
		{ revivePersists = true; }
	}

	public static class TransferHarmCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon( Image icon ) { icon.hardlight(0.7f, 0.0f, 0.0f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / (pts(Talent.TRANSFER_HARM) >= 2 ? 10 : 20)); }
		public String toString() { return Messages.get(this, "name"); }
		public String desc() { return Messages.get(this, "desc", dispTurns(visualcooldown())); }
	}

	public static class PactOfKnotCooldown extends FlavourBuff {
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon( Image icon ) { icon.hardlight(0.7f, 0.0f, 0.2f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 100); }
		public String toString() { return Messages.get(this, "name"); }
		public String desc() { return Messages.get(this, "desc", dispTurns(visualcooldown())); }
	}
}
