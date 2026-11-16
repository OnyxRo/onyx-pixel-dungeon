package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.challenged;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

//The original Too Cruel PD's weapon curses (Ain't No Rest For the Wicked, the No Rest game mode).
//The mod added these members to Weapon.Enchantment itself, here they live in a shared base so
//Shattered's own enchantments stay as they are. Weapon calls the hooks through TooCruelOld.
public abstract class ChallengedCurse extends Weapon.Enchantment {

	@Override
	public boolean curse() {
		return true;
	}

	//the weapon was equipped, or the game was loaded with it equipped
	public void activate( Char ch ){}

	//the weapon was taken off or lost this curse
	public void deactivate( Char ch ){}

	public int levelBonus(){
		return 0;
	}

	public int tierBonus(){
		return 0;
	}

	public static int levelBonus( Weapon.Enchantment e ){
		return e instanceof ChallengedCurse ? ((ChallengedCurse) e).levelBonus() : 0;
	}

	public static int tierBonus( Weapon.Enchantment e ){
		return e instanceof ChallengedCurse ? ((ChallengedCurse) e).tierBonus() : 0;
	}

	public static Set<Char> getValidTargetsInFov( Char attacker, KindOfWeapon wep ) {
		return getValidTargetsInFov( attacker, ( c ) -> wep.canReach( attacker, c.pos ) );
	}

	//every other character the attacker can see that passes the test
	public static Set<Char> getValidTargetsInFov( Char attacker, Predicate<Char> validator ) {
		HashSet<Char> chars = new HashSet<>();
		if (Dungeon.level == null) return chars;
		boolean[] fov = attacker.fieldOfView;
		HashSet<Char> all = new HashSet<>();
		for (Mob m : Dungeon.level.mobs) all.add( m );
		if (Dungeon.hero != null) all.add( Dungeon.hero );
		for (Char ch : all) {
			if (ch == attacker || !ch.isAlive()) continue;
			if (fov != null && (ch.pos < 0 || ch.pos >= fov.length || !fov[ch.pos])) continue;
			if (validator.test( ch ) && Actor.findChar( ch.pos ) == ch) {
				chars.add( ch );
			}
		}
		return chars;
	}

	//MissileWeapon.targetValid from the mod, a thrown weapon or arrow reaches this cell
	public static boolean targetValid( Char user, int target, boolean projecting ){
		if (projecting && !Dungeon.level.solid[target] && Dungeon.level.distance( user.pos, target ) <= 4) {
			return true;
		}
		return new Ballistica( user.pos, target, Ballistica.PROJECTILE ).collisionPos == target;
	}

	//a buff that does something when its carrier dies, the mod called it from Char.die
	public interface DeathProc {
		void onDeathProc( Object src, boolean fakeDeath );
	}

	public static void deathProcs( Char ch, Object src ){
		for (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff b : ch.buffs().toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff[0] )) {
			if (b instanceof DeathProc) ((DeathProc) b).onDeathProc( src, false );
		}
	}
}
