package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ExoskeletonBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reaction;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ToxicImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.alchemist.Exoskeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EnergyParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScorchedAlchemistArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.AlchemicalCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfIcyTouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfToxicEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDragonsBreath;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.ScorchedPistol;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Scorched PD's Alchemist. Every hook in Shattered's classes is one line calling a method here.
public class ScorchedAlchemist {

	public static void init( Hero hero ){
		ScorchedPistol pistol = new ScorchedPistol();
		pistol.identify().collect();
		pistol.reload_start();

		AlchemistsToolkit kit = new AlchemistsToolkit();
		(hero.belongings.artifact = kit).identify();
		hero.belongings.artifact.activate( hero );
		kit.bones = false;

		Dungeon.quickslot.setSlot(0, pistol);
		Dungeon.quickslot.setSlot(1, kit);

		new ScrollOfTransmutation().identify();
		new PotionOfStrength().identify();
	}

	private static boolean isAlchemist( Hero hero ){
		return hero != null && hero.heroClass == HeroClass.SC_ALCHEMIST;
	}

	public static boolean isPistolShot( KindOfWeapon wep ){
		return wep instanceof ScorchedPistol.PistolShot;
	}

	public static boolean firesPistol( Char ch ){
		return ch instanceof Hero && isPistolShot(((Hero) ch).belongings.attackingWeapon());
	}

	private static ScorchedPistol pistol( Hero hero ){
		return hero.belongings.getItem(ScorchedPistol.class);
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent == Talent.ADVANCED_PISTOL && hero.pointsInTalent(Talent.ADVANCED_PISTOL) == 3){
			ScorchedPistol p = pistol(hero);
			if (p != null) p.setReloadTime(1f);
		}
	}

	//Fresh Meal, 5/8 turns of gas immunity
	public static void onFoodEaten( Hero hero ){
		if (hero.hasTalent(Talent.FRESH_MEAL)){
			Buff.affect( hero, BlobImmunity.class, 2 + 3*hero.pointsInTalent(Talent.FRESH_MEAL));
		}
	}

	//Reloading Upgrade
	public static void onUpgradeScrollUsed( Hero hero ){
		if (hero.hasTalent(Talent.RELOADING_UPGRADE)){
			ScorchedPistol p = pistol(hero);
			if (p != null) p.reload_talent();
		}
	}

	public static class PreemptiveFireTracker extends Buff {}

	public static int attackProc( Hero hero, Char enemy, int dmg ){
		//Preemptive Fire, the first shot at each enemy hits harder
		if (hero.hasTalent(Talent.PREEMPTIVE_FIRE) && firesPistol(hero)
				&& enemy.buff(PreemptiveFireTracker.class) == null){
			dmg += hero.pointsInTalent(Talent.PREEMPTIVE_FIRE);
			Buff.affect(enemy, PreemptiveFireTracker.class);
		}

		//Hydraulic Piston, melee hits in the exoskeleton knock back
		if (!(hero.belongings.attackingWeapon() instanceof MissileWeapon)
				&& hero.pointsInTalent(Talent.HYDRAULIC_PISTON) >= 3
				&& hero.buff(ExoskeletonBuff.class) != null && enemy.isAlive()){
			Ballistica trajectory = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
			trajectory = new Ballistica(trajectory.collisionPos,
					trajectory.path.get(trajectory.path.size() - 1), Ballistica.PROJECTILE);
			int dist = hero.pointsInTalent(Talent.HYDRAULIC_PISTON) == 4 ? 3 : 2;
			if (!enemy.flying) {
				while (dist > trajectory.dist ||
						(dist > 0 && Dungeon.level.pit[trajectory.path.get(dist)])) {
					dist--;
				}
			}
			WandOfBlastWave.throwChar(enemy, trajectory, dist, true, false, hero);
		}

		//Kinetic Charger
		if (hero.belongings.armor() instanceof ScorchedAlchemistArmor && hero.hasTalent(Talent.KINETIC_CHARGER)) {
			Exoskeleton.proc(hero.belongings.armor(), hero);
		}
		return dmg;
	}

	//Hydraulic Piston, strength while in the exoskeleton
	public static int strBonus( Hero hero ){
		if (hero.buff(ExoskeletonBuff.class) != null && hero.hasTalent(Talent.HYDRAULIC_PISTON)){
			return 2 + hero.pointsInTalent(Talent.HYDRAULIC_PISTON);
		}
		return 0;
	}

	//the exoskeleton has its own row on the hero sheet
	public static boolean exoForm( Hero hero ){
		return hero.buff(ExoskeletonBuff.class) != null && hero.belongings.armor() instanceof ScorchedAlchemistArmor;
	}

	public static int drBonus( Hero hero ){
		if (hero.buff(ExoskeletonBuff.class) != null) return Random.NormalIntRange(10, 30);
		return 0;
	}

	//pistol shots skip the thrown weapon range rules
	public static boolean ownAccuracy( KindOfWeapon wep ){
		return isPistolShot(wep);
	}

	//Steady Aim, waiting a turn readies a reaction shot
	public static void onRest( Hero hero ){
		if (hero.hasTalent(Talent.STEADY_AIM)) {
			Reaction reaction = Buff.affect(hero, Reaction.class);
			reaction.removeTap();
			if (hero.hasTalent(Talent.DOUBLE_TAP)) reaction.setTap();
		}
	}

	//the Trailblazer's reaction shot ignores armor
	public static boolean reactionShot( Char attacker ){
		if (!(attacker instanceof Hero)) return false;
		Hero hero = (Hero) attacker;
		return firesPistol(hero) && hero.subClass == HeroSubClass.TRAILBLAZER && hero.buff(Reaction.class) != null;
	}

	public static float trailblazerHit( Char attacker, Char enemy, float dmg ){
		if (!reactionShot(attacker)) return dmg;
		Hero hero = (Hero) attacker;
		Sample.INSTANCE.play(Assets.Sounds.CHAINS, 0.66f, 0.66f);
		Reaction reaction = hero.buff(Reaction.class);
		if (hero.hasTalent(Talent.DOUBLE_TAP) && reaction.getTap()) {
			if (hero.pointsInTalent(Talent.DOUBLE_TAP) >= 2) dmg *= 1.5f;
			if (hero.pointsInTalent(Talent.DOUBLE_TAP) == 3) Buff.affect(enemy, Paralysis.class, 1f);
			reaction.removeTap();
		} else {
			reaction.removeTap();
			reaction.detach();
		}
		if (enemy.isAlive()){
			Ballistica trajectory = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
			trajectory = new Ballistica(trajectory.collisionPos,
					trajectory.path.get(trajectory.path.size()-1), Ballistica.PROJECTILE);
			WandOfBlastWave.throwChar(enemy, trajectory, 2, true, false, hero);
		}
		return dmg;
	}

	//some infused rounds replace the damage with an effect
	public static boolean potionShotNoDamage( Char attacker, Char enemy, int effectiveDamage ){
		if (!firesPistol(attacker)) return false;
		ScorchedPistol p = pistol((Hero) attacker);
		if (p == null) return false;
		if (p.potionAttrib instanceof PotionOfSnapFreeze) {
			Buff.prolong(enemy, Frost.class, Frost.DURATION);
			return true;
		} else if (p.potionAttrib instanceof PotionOfCorrosiveGas) {
			if (enemy.sprite != null) Splash.at( enemy.sprite.center(), 0xFF8800, 5);
			Buff.affect(enemy, Corrosion.class).set(2f + p.delayFactor(attacker), (int) (effectiveDamage * 0.666f));
			return true;
		} else if (p.potionAttrib instanceof PotionOfDragonsBreath) {
			return true;
		}
		return false;
	}

	public static class RebreatherCooldown extends FlavourBuff {}
	public static class TransporterCooldown extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
	}

	public static void onHeroTurn( Hero hero ){
		//Rebreather, standing in harmful gas gives a short immunity, once every 20 turns
		if (hero.hasTalent(Talent.REBREATHER) && hero.buff(RebreatherCooldown.class) == null
				&& hero.buff(BlobImmunity.class) == null && Dungeon.level != null){
			for (Class c : new BlobImmunity().immunities()){
				Blob b = Dungeon.level.blobs.get(c);
				if (b != null && b.volume > 0 && b.cur[hero.pos] > 0){
					Buff.affect(hero, BlobImmunity.class, 1 + 2*hero.pointsInTalent(Talent.REBREATHER));
					Buff.affect(hero, RebreatherCooldown.class, 20f);
					break;
				}
			}
		}
	}

	//Food Alchemy and Gaseous Warfare make some recipes cheaper
	public static int recipeCost( Recipe recipe, int cost ){
		Hero hero = Dungeon.hero;
		if (hero == null) return cost;
		if (hero.hasTalent(Talent.FOOD_ALCHEMY) && recipe instanceof Recipe.SimpleRecipe
				&& ((Recipe.SimpleRecipe) recipe).sampleOutput(null) instanceof StewedMeat){
			return Math.max(0, cost - (hero.pointsInTalent(Talent.FOOD_ALCHEMY) == 2 ? 3 : 1));
		}
		if (hero.pointsInTalent(Talent.GASEOUS_WARFARE) == 2 && recipe instanceof Recipe.SimpleRecipe
				&& ((Recipe.SimpleRecipe) recipe).sampleOutput(null) instanceof Brew){
			return cost - cost/2;
		}
		return cost;
	}

	//Elixir Formula and Inventor's Intuition
	public static void afterDrink( Hero hero, Potion potion ){
		int formula = hero.pointsInTalent(Talent.ELIXIR_FORMULA);
		if (formula > 0){
			float extra = formula == 1 ? 0.5f : 0.666f;
			if (potion instanceof ElixirOfDragonsBlood) Buff.affect(hero, FireImbue.class).set(FireImbue.DURATION * (1 + extra));
			if (potion instanceof ElixirOfIcyTouch) Buff.affect(hero, FrostImbue.class, FrostImbue.DURATION * extra);
			if (potion instanceof ElixirOfToxicEssence) Buff.affect(hero, ToxicImbue.class).set(ToxicImbue.DURATION * (1 + extra));
		}
		if (potion instanceof AlchemicalCatalyst && hero.hasTalent(Talent.INVENTORS_INTUITION)){
			hero.belongings.observe();
			if (hero.pointsInTalent(Talent.INVENTORS_INTUITION) == 2){
				for (Item item : hero.belongings.backpack) {
					if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem) item.identify();
				}
			}
		}
	}

	//the Alchemist knows every potion he brews, and Experimental Barrier shields him when he brews
	public static void afterBrew( Item result ){
		Hero hero = Dungeon.hero;
		if (hero == null || result == null) return;
		if (isAlchemist(hero) && result instanceof Potion && !((Potion) result).isKnown()) result.identify();
		if (hero.hasTalent(Talent.EXPERIMENTAL_BARRIER)) {
			Buff.affect(hero, Barrier.class).setShield(2 + 2*hero.pointsInTalent(Talent.EXPERIMENTAL_BARRIER));
		}
	}

	//Dewchemy, dew drops at full health charge the toolkit
	public static boolean dewchemy( Hero hero ){
		if (hero.pointsInTalent(Talent.DEWCHEMY) < 2) return false;
		AlchemistsToolkit kit = hero.belongings.getItem(AlchemistsToolkit.class);
		if (kit == null) return false;
		kit.charge(hero, hero.pointsInTalent(Talent.DEWCHEMY) == 3 ? 4f : 2f);
		return true;
	}

	//Portable Kit, the toolkit works from the bag
	public static boolean portableKit( Hero hero ){
		return hero != null && hero.hasTalent(Talent.PORTABLE_KIT);
	}

	public static void onExp( Hero hero, float percent ){
		//an innovated ring wears off as the hero earns experience
		for (Item r : new Item[]{hero.belongings.ring(), hero.belongings.misc()}){
			if (r instanceof Ring && r.scInnovation != 0){
				r.scInnovationLeft--;
				if (r.scInnovationLeft == 5) GLog.w(Messages.get(ScorchedAlchemist.class, "innovation_msg"));
				if (r.scInnovationLeft <= 0) r.scInnovation = 0;
			}
		}
		if (!portableKit(hero) || hero.buff(AlchemistsToolkit.kitEnergy.class) != null) return;
		AlchemistsToolkit kit = hero.belongings.getItem(AlchemistsToolkit.class);
		if (kit != null && !kit.cursed) kit.charge(hero, percent * 0.4f * hero.pointsInTalent(Talent.PORTABLE_KIT) / 3f * 100f);
	}

	//Arcane Engineer, a thrown Alchemical Catalyst wins over machines or heals allies
	public static boolean arcaneEngineer( int cell ){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.hasTalent(Talent.ARCANE_ENGINEER)) return false;
		Char ch = Actor.findChar(cell);
		if (ch == null || ch == hero) return false;
		if (ch.alignment != hero.alignment){
			if (ch instanceof DM100 || ch instanceof DM200
					|| (ch instanceof Golem && hero.pointsInTalent(Talent.ARCANE_ENGINEER) >= 2)){
				ch.alignment = Char.Alignment.ALLY;
				if (ch.sprite != null) ch.sprite.centerEmitter().burst(EnergyParticle.FACTORY, 10);
				return true;
			}
		} else if (hero.pointsInTalent(Talent.ARCANE_ENGINEER) == 3){
			PotionOfHealing.cure(ch);
			PotionOfHealing.heal(ch);
			if (ch.sprite != null) ch.sprite.centerEmitter().burst(EnergyParticle.FACTORY, 10);
			return true;
		}
		return false;
	}

	//the mod's PotionOfPurity.purify(cell), clears gas around one cell
	public static void purify( int cell ){
		PathFinder.buildDistanceMap( cell, com.watabou.utils.BArray.not( Dungeon.level.solid, null ), 1 );
		ArrayList<Blob> blobs = new ArrayList<>();
		for (Class c : new BlobImmunity().immunities()){
			Blob b = Dungeon.level.blobs.get(c);
			if (b != null && b.volume > 0) blobs.add(b);
		}
		for (int i = 0; i < Dungeon.level.length(); i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				for (Blob blob : blobs) blob.clear(i);
				if (Dungeon.level.heroFOV[i]) CellEmitter.get( i ).burst( Speck.factory( Speck.DISCOVER ), 2 );
			}
		}
	}

	//the Innovator's spell, a weapon, armor or ring works a few levels higher for a while
	public static final String INNOVATION = "sc_innovation";
	public static final String INNOVATION_LEFT = "sc_innovation_left";

	public static void setInnovation( Item item, int bonus, int left ){
		if (item.level() >= 4) bonus--;
		if (item.level() >= 8) bonus--;
		item.scInnovation = Math.max(0, bonus);
		item.scInnovationLeft = left;
	}

	public static int innovationBonus( Item item ){
		return item.scInnovation;
	}

	//strength need follows the boosted level, Catalyst Mk2 takes one more off
	public static int innovationStr( Item item ){
		if (item.scInnovation == 0) return 0;
		Hero hero = Dungeon.hero;
		return item.scInnovation + (hero != null && hero.pointsInTalent(Talent.CATALYST_MK2) >= 2 ? 1 : 0);
	}

	public static void onItemUsed( Item item ){
		if (item.scInnovation == 0 || item instanceof Ring) return;
		item.scInnovationLeft--;
		if (item.scInnovationLeft == 5) GLog.w(Messages.get(ScorchedAlchemist.class, "innovation_msg"));
		if (item.scInnovationLeft <= 0) item.scInnovation = 0;
		Item.updateQuickslot();
	}

	//Catalyst Mk2, enchantments proc more on an innovated weapon
	public static float procChance( Char attacker, float multi ){
		if (attacker instanceof Hero && ((Hero) attacker).hasTalent(Talent.CATALYST_MK2)){
			KindOfWeapon w = ((Hero) attacker).belongings.attackingWeapon();
			if (w != null && w.scInnovationLeft > 0 && w.scInnovation > 0) return multi * 1.3f;
		}
		return multi;
	}

	public static String innovationDesc( Item item ){
		if (item.scInnovation == 0) return "";
		if (item instanceof Ring) return "\n\n" + Messages.get(ScorchedAlchemist.class, "innovation_ring", item.scInnovation, item.scInnovationLeft);
		return "\n\n" + Messages.get(ScorchedAlchemist.class, "innovation", item.scInnovation, item.scInnovationLeft);
	}

	public static void store( Item item, Bundle bundle ){
		if (item.scInnovation != 0){
			bundle.put(INNOVATION, item.scInnovation);
			bundle.put(INNOVATION_LEFT, item.scInnovationLeft);
		}
	}

	public static void restore( Item item, Bundle bundle ){
		item.scInnovation = bundle.getInt(INNOVATION);
		item.scInnovationLeft = bundle.getInt(INNOVATION_LEFT);
	}

	//Dewchemy, an empty waterskin can be filled in the alchemy pot
	public static class DewchemyRecipe extends Recipe {

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			if (Dungeon.hero == null || !Dungeon.hero.hasTalent(Talent.DEWCHEMY)) return false;
			return ingredients.size() == 1 && ingredients.get(0) instanceof Waterskin
					&& !((Waterskin) ingredients.get(0)).isFull();
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 10;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			if (!testIngredients(ingredients)) return null;
			Item skin = ingredients.get(0).duplicate();
			ingredients.get(0).quantity(0);
			((Waterskin) skin).fill();
			return skin;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			Waterskin skin = new Waterskin();
			skin.fill();
			return skin;
		}
	}
}
