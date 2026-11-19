import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ShivaBangle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.watabou.utils.Bundle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * Greedy PD. The Shiva bangle's extra weapon hands and the multi wielding attack.
 * Checks that the hands only open with the bangle worn, that every weapon held swings at one
 * enemy, that the turn costs the average delay, that a save keeps the hands, and that taking the
 * bangle off empties them.
 */
public class MultiWieldTest {

	static int failures = 0;
	static void fail( String what ) { failures++; System.out.println( "FAIL: " + what ); }

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 777777L;
		Dungeon.sandbox = true;
		Dungeon.init();
		MobArenaTest.level( 3 );
		Hero hero = Dungeon.hero;
		Belongings b = hero.belongings;
		hero.STR = 30;

		//no bangle, no extra hands
		if (b.freeExtraWeapon() >= 0) fail( "an extra hand was offered without the bangle" );
		if (hero.multiWielding.active()) fail( "multi wielding is on without the bangle" );

		//the bangle opens them
		ShivaBangle bangle = new ShivaBangle();
		bangle.identify();
		bangle.collect();
		if (!bangle.doEquip( hero )) fail( "the bangle did not equip" );
		if (hero.buff( ShivaBangle.MultiArmBlows.class ) == null) fail( "the bangle gave no buff" );
		if (!ShivaBangle.multiArmed( hero )) fail( "multiArmed is false with the bangle worn" );
		if (b.freeExtraWeapon() < 0) fail( "no extra hand with the bangle worn" );

		//a main hand weapon and three more, as the bangle's own window fills them
		Shortsword main = new Shortsword(); main.identify(); b.weapon = main;
		KindOfWeapon[] held = { new Dagger(), new Mace(), new WornShortsword() };
		for (int i = 0; i < held.length; i++) {
			held[i].identify();
			b.extraWeapons[i] = held[i];
			held[i].activate( hero );
		}
		if (b.allWeapons().size() != 4) fail( "expected 4 weapons held, got " + b.allWeapons().size() );
		if (!hero.multiWielding.active()) fail( "multi wielding is off with four weapons held" );
		for (KindOfWeapon w : held) if (!w.isEquipped( hero )) fail( w.name() + " in a hand does not count as equipped" );
		if (b.freeExtraWeapon() >= 0) fail( "a fifth hand was offered" );

		//the turn costs the average of the four delays, not one weapon's
		float avg = 0;
		for (KindOfWeapon w : b.allWeapons()) avg += w.delayFactor( hero );
		avg /= 4f;
		if (Math.abs( hero.multiWielding.attackDelay() - avg ) > 0.001f) {
			fail( "attack delay should be the average " + avg + ", got " + hero.multiWielding.attackDelay() );
		}

		//all four swing at one enemy, and the hand that swung is put back afterwards
		int cell = MobArenaTest.freeCellNextTo( hero.pos );
		if (cell < 0) fail( "no free cell beside the hero" );
		else {
			Rat rat = new Rat();
			rat.pos = cell;
			rat.HP = rat.HT = 400;
			rat.sprite = TestBoot.sprite();
			rat.sprite.ch = rat;
			Dungeon.level.mobs.add( rat );
			Actor.add( rat );

			int before = rat.HP;
			boolean hit = false;
			for (int i = 0; i < 30 && rat.isAlive(); i++) {
				hit = hero.multiWielding.attack( rat, 1f, 0f, 1f ) || hit;
			}
			if (!hit) fail( "thirty multi wielding attacks never landed" );
			if (rat.HP >= before) fail( "the rat took no damage from multi wielding" );
			if (b.abilityWeapon != null) fail( "the swinging weapon was left in abilityWeapon" );

			//blocking adds up over every weapon held, even where each one gives nothing
			int sum = 0;
			for (KindOfWeapon w : b.allWeapons()) sum += w.defenseFactor( hero );
			if (hero.multiWielding.weaponDefenseFactor( hero ) != sum) {
				fail( "blocking should be the sum " + sum + ", got " + hero.multiWielding.weaponDefenseFactor( hero ) );
			}
		}

		//a save keeps the hands
		Bundle bundle = new Bundle();
		b.storeInBundle( bundle );
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Bundle.write( bundle, out );
		Bundle again = Bundle.read( new ByteArrayInputStream( out.toByteArray() ) );
		//a scratch hero, so restoring does not hand this hero a second copy of every passive buff
		Hero scratch = new Hero();
		Belongings loaded = new Belongings( scratch );
		loaded.restoreFromBundle( again );
		for (int i = 0; i < held.length; i++) {
			if (loaded.extraWeapons[i] == null) fail( "hand " + i + " was empty after a reload" );
		}

		//an old save has no hands at all
		Bundle old = new Bundle();
		Belongings fresh = new Belongings( scratch );
		fresh.weapon = new Shortsword();
		fresh.storeInBundle( old );
		Belongings oldLoad = new Belongings( scratch );
		oldLoad.extraWeapons[1] = new Mace();
		oldLoad.restoreFromBundle( old );
		if (oldLoad.extraWeapons[1] != null) fail( "an old save should leave the hands empty" );

		//one weapon leaves its hand without touching the others
		held[1].doUnequip( hero, true, false );
		if (b.extraWeapons[1] != null) fail( "the hand was not emptied" );
		if (b.weapon != main) fail( "emptying a hand took the main weapon too" );
		if (b.extraWeapons[0] == null) fail( "emptying one hand emptied another" );

		//taking the bangle off closes every hand
		bangle.doUnequip( hero, true, false );
		for (int i = 0; i < b.extraWeapons.length; i++) {
			if (b.extraWeapons[i] != null) fail( "hand " + i + " still held a weapon after the bangle came off" );
		}
		if (hero.multiWielding.active()) fail( "multi wielding is still on with the bangle off" );
		if (b.freeExtraWeapon() >= 0) fail( "a hand was offered with the bangle off" );

		System.out.println( "SUMMARY multiwield failures=" + failures );
		if (failures > 0) System.exit( 1 );
	}
}
