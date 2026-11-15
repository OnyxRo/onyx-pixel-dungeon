import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.EchAdventurer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.LinkedHashMap;

//ech, checks Ech PD's Adventurer headlessly. His kit, health, text, the borrowed talents,
//the subclass that counts as eight and the four Dominance powers.
public class EchAdventurerTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND ) && !s.contains( "NO_TEXT" ) && !s.startsWith( "actors." );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.ECH_ADVENTURER;
		Dungeon.seed = 1313L;
		Dungeon.init();
		Dungeon.challenges = 0;
		MobArenaTest.level( 6 );
		Hero hero = Dungeon.hero;
		HeroClass.ECH_ADVENTURER.initHero( hero );

		try {
			//the kit and health
			check( hero.heroClass == HeroClass.ECH_ADVENTURER, "the hero is not the Adventurer" );
			check( hero.belongings.weapon instanceof MagesStaff, "no mage's staff" );
			check( hero.belongings.armor != null && hero.belongings.armor.checkSeal() != null, "no broken seal on the armor" );
			check( hero.belongings.artifact instanceof CloakOfShadows, "no cloak of shadows" );
			check( hero.belongings.getItem( SpiritBow.class ) != null, "no spirit bow" );
			check( hero.belongings.getItem( ThrowingKnife.class ) != null && hero.belongings.getItem( ThrowingStone.class ) != null, "no knives or stones" );
			check( hero.belongings.getItem( VelvetPouch.class ) != null && hero.belongings.getItem( ScrollHolder.class ) != null
					&& hero.belongings.getItem( PotionBandolier.class ) != null && hero.belongings.getItem( MagicalHolster.class ) != null, "missing a bag" );
			check( hero.HT == 13 && hero.HP == 13, "health " + hero.HP + "/" + hero.HT + ", should be 13" );
			hero.lvl = 3; hero.updateHT( false );
			check( hero.HT == 22, "level 3 health " + hero.HT + ", should be 22" );
			hero.lvl = 1; hero.updateHT( false );
			check( HeroClass.ECH_ADVENTURER.isUnlocked(), "the Adventurer is locked" );
			check( HeroClass.ECH_ADVENTURER.armorAbilities().length == 13, "should have 13 armor abilities" );
			check( hasText( HeroClass.ECH_ADVENTURER.title() ) && hasText( HeroClass.ECH_ADVENTURER.desc() ) && hasText( HeroClass.ECH_ADVENTURER.shortDesc() ), "class text" );
			check( hasText( HeroSubClass.ECH_ALLROUNDER.title() ) && hasText( HeroSubClass.ECH_ALLROUNDER.desc() ) && hasText( HeroSubClass.ECH_ALLROUNDER.shortDesc() ), "subclass text" );

			//his talents and the table
			int found = 0;
			for (LinkedHashMap<Talent, Integer> tier : hero.talents) {
				for (Talent t : tier.keySet()) if (t.name().startsWith( "ECH_" )) found++;
			}
			check( found == 11, "found " + found + " of his 11 class talents" );
			for (Talent t : Talent.values()) {
				if (!t.name().startsWith( "ECH_" )) continue;
				check( hasText( t.title() ) && hasText( t.desc() ), t.name() + " has no text" );
			}
			check( EchAdventurer.borrowedMap().size() == 64, "the table has " + EchAdventurer.borrowedMap().size() + " rows, should be 64" );
			check( !hero.hasTalent( Talent.HEARTY_MEAL ), "has Hearty Meal with no points" );
			hero.upgradeTalent( Talent.ECH_SMORGASBORD );
			check( hero.pointsInTalent( Talent.HEARTY_MEAL ) == 1 && hero.pointsInTalent( Talent.NATURES_BOUNTY ) == 1, "Smorgasbord does not stand for the meal talents" );
			check( hero.pointsInTalent( Talent.IRON_WILL ) == 0, "Smorgasbord gives Iron Will" );
			for (Talent t : new Talent[]{Talent.ECH_SMORGASBORD_2, Talent.ECH_RENEW, Talent.ECH_PRAGMATISM, Talent.ECH_CONTROL, Talent.ECH_DIVINE_SIGHT,
					Talent.ECH_POWER_TRIP, Talent.ECH_BLOCKADE}) {
				hero.upgradeTalent( t ); hero.upgradeTalent( t );
			}
			check( hero.pointsInTalent( Talent.LIQUID_NATURE ) == 2 && hero.pointsInTalent( Talent.HEIGHTENED_SENSES ) == 2, "tier 2 talents not borrowed" );
			check( new Rat() != null && !Dungeon.hero.heroClass.is( HeroClass.ROGUE ), "the Adventurer counts as the Rogue" );

			//the subclass counts as all eight
			hero.subClass = HeroSubClass.ECH_ALLROUNDER;
			for (HeroSubClass s : new HeroSubClass[]{HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR, HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK,
					HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER, HeroSubClass.SNIPER, HeroSubClass.WARDEN}) {
				check( hero.subClass.is( s ), "the All Rounder is not a " + s );
			}
			check( !hero.subClass.is( HeroSubClass.CHAMPION ), "the All Rounder is a Champion" );
			check( !HeroSubClass.GLADIATOR.is( HeroSubClass.BERSERKER ), "a Gladiator counts as a Berserker" );
			Talent.initSubclassTalents( hero );
			check( hero.talents.get( 2 ).containsKey( Talent.ECH_ENDURANCE ), "no subclass talents" );
			for (int i = 0; i < 3; i++) { hero.upgradeTalent( Talent.ECH_ENDURANCE ); hero.upgradeTalent( Talent.ECH_REACTION ); hero.upgradeTalent( Talent.ECH_DIVERSITY ); }
			check( hero.pointsInTalent( Talent.CLEAVE ) == 3 && hero.pointsInTalent( Talent.BARKSKIN ) == 3 && hero.pointsInTalent( Talent.SHIELDING_DEW ) == 3, "subclass talents not borrowed" );

			//Dominance
			check( new Shortsword().reachFactor( hero ) == 1, "reach before Dominance" );
			hero.upgradeTalent( Talent.ECH_DOMINANCE ); hero.upgradeTalent( Talent.ECH_DOMINANCE );
			check( new Shortsword().reachFactor( hero ) == 100, "Barbarian does not give any range" );
			Wand wand = ((MagesStaff) hero.belongings.weapon).wand();
			wand.curCharges = 0;
			EchAdventurer.onWandUsed( wand ); EchAdventurer.onWandUsed( wand );
			check( wand.curCharges == 1, "Magic Proficiency gave " + wand.curCharges + " charges from two zaps, should be 1" );
			SpiritBow bow = hero.belongings.getItem( SpiritBow.class );
			int jav = 0;
			for (int i = 0; i < 400; i++) if (bow.knockArrow().echJavelin) jav++;
			check( jav > 140 && jav < 260, jav + " javelins in 400 shots, about 200 expected" );
			Rat rat = new Rat();
			check( EchAdventurer.trickery( rat ) == 2, "Trickery points for an enemy" );
			rat.alignment = com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ALLY;
			check( EchAdventurer.trickery( rat ) == 0, "Trickery touches allies" );
		} catch (Throwable t) {
			failures++;
			System.out.println( "FAIL: crashed, " + t );
			t.printStackTrace( System.out );
		}

		System.out.println( "SUMMARY ech adventurer, " + failures + " failures" );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
