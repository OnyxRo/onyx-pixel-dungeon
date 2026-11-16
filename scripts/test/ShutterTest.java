import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.BetterPickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.PhantasticalBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.BetterBlocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AdvancedRapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BurntPan;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SacrificeRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.Arrays;

//shutter, checks Shutter PD's weapons, its blocking enchantment and the sacrifice room prizes headlessly
public class ShutterTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "items." );
	}

	static Mob ratNextTo( Hero hero ) {
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (Dungeon.level.passable[c] && Actor.findChar( c ) == null) {
				Rat r = new Rat();
				r.pos = c;
				r.HP = r.HT = 100000;
				Dungeon.level.mobs.add( r );
				Actor.add( r );
				r.sprite = TestBoot.sprite(); r.sprite.ch = r;
				return r;
			}
		}
		return null;
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4243L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 11 );
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) { hero.sprite = TestBoot.sprite(); hero.sprite.ch = hero; }

		//text
		Item[] items = { new AdvancedRapier(), new BurntPan(), new PhantasticalBow(), new BetterPickaxe() };
		for (Item it : items) {
			check( hasText( it.name() ) && hasText( it.desc() ), it.getClass().getSimpleName() + " has no text" );
			it.info();
		}
		Weapon w = new AdvancedRapier();
		w.enchant( new BetterBlocking() );
		check( hasText( w.name() ) && hasText( new BetterBlocking().desc() ), "blocking has no text" );

		//loot lists
		check( Arrays.asList( Generator.Category.WEP_T5.classes ).contains( AdvancedRapier.class ), "advanced rapier is not in the tier 5 list" );
		check( Arrays.asList( Weapon.Enchantment.rare ).contains( BetterBlocking.class ), "blocking is not a rare enchantment" );

		//sacrifice room prizes include the two Shutter weapons, upgraded with the region
		int pans = 0, bows = 0;
		Random.pushGenerator( 99 );
		for (int i = 0; i < 300; i++) {
			Item p = SacrificeRoom.prize( Dungeon.level );
			if (p instanceof BurntPan) { pans++; check( p.level() == Dungeon.depth / 5 && !p.cursed, "burnt pan prize level " + p.level() ); }
			if (p instanceof PhantasticalBow) { bows++; check( p.level() == Dungeon.depth / 5, "phantastical bow prize level " + p.level() ); }
		}
		Random.popGenerator();
		check( pans > 20 && bows > 20, "sacrifice prizes, pans " + pans + " bows " + bows );

		//phantastical bow levels up by hand, not with the hero
		PhantasticalBow bow = new PhantasticalBow();
		hero.lvl = 20;
		check( bow.level() == 0, "phantastical bow follows hero level " + bow.level() );
		bow.upgrade();
		check( bow.level() == 1 && bow.isUpgradable(), "phantastical bow upgrade " + bow.level() );
		check( bow.knockArrow() instanceof PhantasticalBow.PhantasticalArrow, "phantastical bow arrow" );

		//burnt pan streak grows with hits and a miss ends it
		BurntPan pan = new BurntPan();
		pan.identify();
		hero.belongings.weapon = pan;
		Mob rat = ratNextTo( hero );
		check( rat != null, "no room for a rat" );
		if (rat != null) {
			int base = pan.max();
			for (int i = 0; i < 3; i++) pan.proc( hero, rat, 1 );
			BurntPan.BurntPanTracker t = hero.buff( BurntPan.BurntPanTracker.class );
			check( t != null && t.level == 3, "burnt pan streak " + (t == null ? -1 : t.level) );
			check( pan.max() == base * 3, "burnt pan damage " + pan.max() + " vs " + base );
			pan.proc( hero, rat, 1 );
			check( hero.buff( BurntPan.BurntPanTracker.class ) == null, "burnt pan streak should reset after four hits" );
			pan.proc( hero, rat, 1 );
			rat.defenseSkill = 100000;
			for (int i = 0; i < 5 && hero.buff( BurntPan.BurntPanTracker.class ) != null; i++) hero.attack( rat );
			check( hero.buff( BurntPan.BurntPanTracker.class ) == null, "a miss should end the burnt pan streak" );

			//blocking fires rays and never loops forever
			Weapon sword = new AdvancedRapier();
			sword.upgrade( 30 ); //upgrade first, a high upgrade can strip the enchantment
			sword.enchant( new BetterBlocking() );
			hero.belongings.weapon = sword;
			for (int i = 0; i < 200; i++) sword.proc( hero, rat, 10 );
			check( rat.isAlive() && rat.HP < rat.HT, "blocking rays did no damage, hp " + rat.HP + " alive " + rat.isAlive() + " found " + (Actor.findChar( rat.pos ) == rat) + " hp max " + rat.HT);
		}

		System.out.println( "SUMMARY shutter failures=" + failures );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
