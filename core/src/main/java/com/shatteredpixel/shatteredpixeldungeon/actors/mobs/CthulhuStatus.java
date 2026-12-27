package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuPaint;
import com.watabou.utils.Random;

//The status effects Cthulhu can put in a tentacle and fire at somebody, with the colour the tentacle turns. What he
//crushes off himself is the next one he fires. The first eight are the ones he picks from by himself
public enum CthulhuStatus {

	POISON( CthulhuPaint.POISON, Poison.class ),
	FIRE( CthulhuPaint.FIRE, Burning.class ),
	FROST( CthulhuPaint.FROST, Chill.class, Frost.class ),
	BLEEDING( CthulhuPaint.BLEEDING, Bleeding.class ),
	OOZE( CthulhuPaint.OOZE, Ooze.class ),
	BLINDNESS( CthulhuPaint.BLINDNESS, Blindness.class ),
	WEAKNESS( CthulhuPaint.WEAKNESS, Weakness.class ),
	VULNERABLE( CthulhuPaint.VULNERABLE, Vulnerable.class ),
	//only when somebody did it to him first
	PARALYSIS( CthulhuPaint.PARALYSIS, Paralysis.class ),
	CHARM( CthulhuPaint.CHARM, Charm.class ),
	HEX( CthulhuPaint.HEX, Hex.class ),
	CRIPPLE( CthulhuPaint.CRIPPLE, Cripple.class ),
	SLOW( CthulhuPaint.SLOW, Slow.class ),
	VERTIGO( CthulhuPaint.VERTIGO, Vertigo.class ),
	CORROSION( CthulhuPaint.CORROSION, Corrosion.class ),
	DAZE( CthulhuPaint.PARALYSIS, Daze.class ),
	ROOTS( CthulhuPaint.ROOTS, Roots.class ),
	DEGRADE( CthulhuPaint.CORROSION, Degrade.class );

	private static final int OWN = 8;

	public final int[] color;
	private final Class<?>[] buffs;

	CthulhuStatus( int[] color, Class<?>... buffs ){
		this.color = color;
		this.buffs = buffs;
	}

	public static CthulhuStatus random(){
		return values()[Random.Int( OWN )];
	}

	/** The one a status effect of his is, or null for one from a mod that is none of these. */
	public static CthulhuStatus of( Buff b ){
		for (CthulhuStatus s : values()) for (Class<?> c : s.buffs) if (c.isInstance( b )) return s;
		return null;
	}

	public void apply( Char ch, Char from ){
		switch (this){
			case POISON:     Buff.affect( ch, Poison.class ).set( 6 ); break;
			case FIRE:       Buff.affect( ch, Burning.class ).reignite( ch ); break;
			case FROST:      Buff.prolong( ch, Chill.class, 5f ); break;
			case BLEEDING:   Buff.affect( ch, Bleeding.class ).set( 8 ); break;
			case OOZE:       Buff.affect( ch, Ooze.class ).set( 8 ); break;
			case BLINDNESS:  Buff.prolong( ch, Blindness.class, 4f ); break;
			case WEAKNESS:   Buff.prolong( ch, Weakness.class, 10f ); break;
			case VULNERABLE: Buff.prolong( ch, Vulnerable.class, 10f ); break;
			//he lets go of the hero on his next turn (Cthulhu.letGo), so these two cost one turn and never more
			case PARALYSIS:  Buff.prolong( ch, Paralysis.class, 1f ); break;
			case ROOTS:      Buff.prolong( ch, Roots.class, 2f ); break;
			case CHARM:      Buff.affect( ch, Charm.class, 3f ).object = from.id(); break;
			case HEX:        Buff.prolong( ch, Hex.class, 10f ); break;
			case CRIPPLE:    Buff.prolong( ch, Cripple.class, 4f ); break;
			case SLOW:       Buff.prolong( ch, Slow.class, 3f ); break;
			case VERTIGO:    Buff.prolong( ch, Vertigo.class, 3f ); break;
			case CORROSION:  Buff.affect( ch, Corrosion.class ).set( 4f, 3 ); break;
			case DAZE:       Buff.prolong( ch, Daze.class, 5f ); break;
			case DEGRADE:    Buff.prolong( ch, Degrade.class, 10f ); break;
		}
	}
}
