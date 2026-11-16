package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.PuzzleLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

//prismatic, Prismatic PD's fleecing trap. Only sheep and the hero set it off. A sheep is destroyed. The hero's armor is
//sent to the floor's exit the first time, after that the hero is sent back to the entrance.
//The mod sent the hero back to the first floor of the region, and kept the armor flag in a static field.
public class FleecingTrap extends Trap {

	{
		color = WHITE;
		shape = WAVES;
		canBeHidden = false;
	}

	@Override
	public void trigger(){
		if (Dungeon.level.heroFOV[pos]) {
			Sample.INSTANCE.play(Assets.Sounds.TRAP);
		}
		reveal();
		Char ch = Actor.findChar(pos);
		if (!(ch instanceof Hero) && !(ch instanceof Sheep)) {
			Level.set(pos, Terrain.TRAP);
		} else {
			disarm();
			activate();
		}
		GameScene.updateMap(pos);
	}

	@Override
	public void activate(){
		Char target = Actor.findChar(pos);
		Hero hero = Dungeon.hero;

		if (target instanceof Sheep) {
			target.die(this);
			if (Dungeon.level instanceof PuzzleLevel) ((PuzzleLevel) Dungeon.level).updatePads();
		} else if (target == hero) {
			PuzzleLevel puzzle = Dungeon.level instanceof PuzzleLevel ? (PuzzleLevel) Dungeon.level : null;
			boolean takeArmor = puzzle != null && !puzzle.armorTaken && hero.belongings.armor != null;
			if (takeArmor) {
				puzzle.armorTaken = true;
				EquipableItem armor = hero.belongings.armor;
				if (!armor.cursed) {
					//some hero classes cannot take their armor off, then the trap does nothing
					if (!armor.doUnequip(hero, false, true)) return;
					com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.drop(armor, Dungeon.level.exit());
					if (heap.sprite != null) heap.sprite.drop(Dungeon.level.exit());
					GLog.w(Messages.get(this, "move_armour"));
				} else {
					//cursed armor cannot be taken off, so the curse is lifted for the moment it is destroyed
					armor.cursed = false;
					if (!armor.doUnequip(hero, false, true)) {
						armor.cursed = true;
						return;
					}
					GLog.w(Messages.get(this, "destroy_armour"));
				}
			} else {
				Buff buff = hero.buff(TimekeepersHourglass.timeFreeze.class);
				if (buff != null) buff.detach();
				buff = hero.buff(Swiftthistle.TimeBubble.class);
				if (buff != null) buff.detach();

				GLog.w(Messages.get(this, "return_to_start"));
				ScrollOfTeleportation.appear(hero, Dungeon.level.entrance());
				Dungeon.observe();
			}
		}
	}
}
