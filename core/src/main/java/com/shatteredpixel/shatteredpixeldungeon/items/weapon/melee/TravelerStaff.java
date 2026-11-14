package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.TravelerSpells;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.GnosisEye;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

//Ringed PD, the Traveler's staff. While the gnosis eye is in skill mode, zapping the staff casts
//the imbued wand's elemental skill instead, for two charges (four for warding).
public class TravelerStaff {

	public static final String AC_ELEMENTAL_SKILL = "ELEMENTAL_SKILL";

	private static GnosisEye skillEye(Hero hero) {
		if (hero == null || hero.subClass != HeroSubClass.TRAVELER) return null;
		GnosisEye eye = GnosisEye.getHeroGnosisEye(hero);
		return eye != null && eye.skillMode ? eye : null;
	}

	public static int skillChargeCost(Wand wand) {
		return wand instanceof WandOfWarding ? 4 : 2;
	}

	//returns true when it decided the zap actions itself
	public static boolean actions(MagesStaff staff, Hero hero, ArrayList<String> actions) {
		Wand wand = staff.wand();
		if (wand == null || skillEye(hero) == null) return false;
		if (wand.curCharges >= skillChargeCost(wand)) actions.add(AC_ELEMENTAL_SKILL);
		return true;
	}

	public static String defaultAction(MagesStaff staff) {
		if (staff.wand() != null && skillEye(Dungeon.hero) != null) return AC_ELEMENTAL_SKILL;
		return null;
	}

	//returns true when the action was a skill cast (or a failed one)
	public static boolean execute(final MagesStaff staff, final Hero hero, String action) {
		if (!action.equals(AC_ELEMENTAL_SKILL) && !action.equals(MagesStaff.AC_ZAP)) return false;
		final Wand wand = staff.wand();
		if (wand == null) return false;
		if (skillEye(hero) == null) return false;
		if (hero.buff(MagicImmune.class) != null) {
			GLog.w(Messages.get(Wand.class, "no_magic"));
			return true;
		}
		if (wand.curCharges < skillChargeCost(wand)) {
			GLog.w(Messages.get(Wand.class, "fizzles"));
			return true;
		}
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null) return;
				GnosisEye eye = GnosisEye.getHeroGnosisEye(hero);
				if (eye == null || staff.wand() == null) return;
				TravelerSpells.castSkill(wand, hero, target);
				wand.curCharges -= skillChargeCost(wand);
				eye.gainEnergy(2f + hero.pointsInTalent(Talent.ELEMENTAL_RECHARGE));
				hero.spendAndNext(Actor.TICK);
				staff.updateQuickslot();
			}

			@Override
			public String prompt() {
				return Messages.get(TravelerStaff.class, "skill_prompt");
			}
		});
		return true;
	}

	public static String status(MagesStaff staff) {
		Wand wand = staff.wand();
		if (wand == null || skillEye(Dungeon.hero) == null) return null;
		if (!wand.levelKnown) return null;
		int cost = skillChargeCost(wand);
		return (wand.curChargeKnown ? Integer.toString(wand.curCharges / cost) : "?") + "/" + (wand.maxCharges / cost);
	}
}
