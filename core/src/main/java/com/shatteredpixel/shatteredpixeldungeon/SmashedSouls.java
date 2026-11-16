/*
 * Smashed Pixel Dungeon by lukasanda (github.com/lukasanda/smashedpixeldungeon), on Shattered 0.6.5c.
 * Its whole idea is a currency that outlives a run. Monsters very rarely drop a soul stone, the stones
 * stay in a wallet between runs, and 50 of them buy one of four abilities for good. An ability bought
 * once applies to every later run.
 * Left out. Its seed pouch, wand holster, weightstone and dark spellbook, which Shattered itself grew
 * later as the velvet pouch, magical holster, weightstone and scroll holder, and its own shop scene,
 * which is a window here instead.
 */
package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MidasTouch;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TitanSkin;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.SoulStone;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.Locale;

public class SmashedSouls {

	public static final String SOULS = "smashed_souls";
	public static final String MOD = "Smashed Pixel Dungeon";

	//the mod's own rate, Mob.die drops a soul stone on 1 death in 100. Raise it here to make souls
	//come in faster, nothing else reads the number.
	public static final float DROP_CHANCE = 0.01f;

	public enum Ability {
		MIDAS_TOUCH, TITAN_SKIN, POTIONS_MASTER, SCROLLS_MASTER;

		//every ability costs the same in the mod
		public int price(){
			return 50;
		}

		public String title(){
			return Messages.get(SmashedSouls.class, name().toLowerCase(Locale.ENGLISH));
		}

		public String desc(){
			return Messages.get(SmashedSouls.class, name().toLowerCase(Locale.ENGLISH) + "_desc");
		}
	}

	public static void register(){
		GameModes.register(SOULS, MOD, 1, null);
	}

	public static boolean on(){
		return GameModes.on(SOULS) && !ModsUnlock.locked();
	}

	public static boolean has( Ability ability ){
		return on() && SoulStoneWallet.unlocked(ability);
	}

	//the shop. Returns false when the wallet cannot pay
	public static boolean buy( Ability ability ){
		if (SoulStoneWallet.unlocked(ability) || SoulStoneWallet.soulStones < ability.price()){
			return false;
		}
		SoulStoneWallet.soulStones -= ability.price();
		SoulStoneWallet.unlock(ability);
		SoulStoneWallet.saveNeeded = true;
		SoulStoneWallet.saveGlobal();
		return true;
	}

	//Mob.die, the only place souls come from
	public static void onMobDie( Mob mob ){
		if (!on() || mob.pos < 0 || Dungeon.level == null) return;
		if (Random.Float() < DROP_CHANCE){
			Dungeon.level.drop(new SoulStone(), mob.pos).sprite.drop();
		}
	}

	//Gold.doPickUp, Midas Touch doubles what the hero picks up
	public static int goldGain( int quantity ){
		return has(Ability.MIDAS_TOUCH) ? quantity * 2 : quantity;
	}

	//Hero.drRoll, Titan Skin adds half again to the armor roll
	public static int drBonus( Hero hero, int dr ){
		return (hero != null && hero.buff(TitanSkin.class) != null) ? Math.round(dr * 0.5f) : 0;
	}

	//called once when a run starts, the bought abilities are what the hero carries into it
	public static void applyToHero( Hero hero ){
		if (!on() || hero == null) return;
		if (has(Ability.MIDAS_TOUCH)) Buff.affect(hero, MidasTouch.class);
		if (has(Ability.TITAN_SKIN))  Buff.affect(hero, TitanSkin.class);
		//the mod handed the hero one identified potion and one identified scroll to start with
		if (has(Ability.POTIONS_MASTER)) giveIdentified(Generator.Category.POTION);
		if (has(Ability.SCROLLS_MASTER)) giveIdentified(Generator.Category.SCROLL);
	}

	private static void giveIdentified( Generator.Category category ){
		Item item = Generator.random(category);
		if (item != null) item.identify().collect();
	}
}
