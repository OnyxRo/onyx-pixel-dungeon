import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameModes;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SmashedSouls;
import com.shatteredpixel.shatteredpixeldungeon.SoulStoneWallet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MidasTouch;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TitanSkin;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.SoulStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//smashed, checks Smashed PD's Smashed Souls mode headlessly. Registration and text, the wallet
//keeping souls and bought abilities, the shop refusing what the wallet cannot pay, and the two
//buffs changing gold and armor only once their ability is bought.
public class SmashedTest {

	static int failures = 0;

	static void check( boolean ok, String what ) {
		if (!ok) { failures++; System.out.println( "FAIL: " + what ); }
	}

	static boolean hasText( String s ) {
		return s != null && !s.isEmpty() && !s.equals( Messages.NO_TEXT_FOUND )
				&& !s.contains( "NO_TEXT" ) && !s.startsWith( "gamemodes." )
				&& !s.startsWith( "smashedsouls." ) && !s.startsWith( "items." );
	}

	public static void main( String[] args ) throws Exception {
		TestBoot.boot();
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 4242L;
		Dungeon.sandbox = true;
		Dungeon.init();
		Dungeon.challenges = 0;
		Dungeon.sandboxGod = false;
		MobArenaTest.level( 6 );

		//1. the mode and its text
		check( GameModes.get( SmashedSouls.SOULS ) != null, "Smashed Souls is not registered" );
		check( hasText( Messages.get( GameModes.class, SmashedSouls.SOULS ) )
				&& hasText( Messages.get( GameModes.class, SmashedSouls.SOULS + "_desc" ) ),
				"Smashed Souls has no text" );

		//2. every ability has a name and a description
		for (SmashedSouls.Ability a : SmashedSouls.Ability.values()) {
			check( hasText( a.title() ), a.name() + " has no name" );
			check( hasText( a.desc() ), a.name() + " has no description" );
			check( a.price() > 0, a.name() + " is free" );
		}

		//3. the soul stone itself
		SoulStone stone = new SoulStone();
		check( hasText( stone.name() ), "the soul stone has no name" );
		check( hasText( stone.desc() ), "the soul stone has no description" );
		check( stone.stackable, "the soul stone does not stack" );
		check( Catalog.MISC_CONSUMABLES.items().contains( SoulStone.class ), "the soul stone is not in the catalog" );

		//4. the wallet. It outlives a run, so the test puts it back where it found it
		int keptSouls = SoulStoneWallet.soulStones;
		java.util.Set<SmashedSouls.Ability> keptAbilities =
				new java.util.LinkedHashSet<>( SoulStoneWallet.unlocked() );
		try {
			SoulStoneWallet.reset();
			check( SoulStoneWallet.soulStones == 0, "a reset wallet still has souls" );
			check( SoulStoneWallet.unlocked().isEmpty(), "a reset wallet still has abilities" );

			SoulStoneWallet.gain( 10 );
			check( SoulStoneWallet.soulStones == 10, "the wallet did not take 10 souls" );

			//5. the shop refuses what the wallet cannot pay
			SmashedSouls.Ability midas = SmashedSouls.Ability.MIDAS_TOUCH;
			check( !SmashedSouls.buy( midas ), "the shop sold Midas Touch for 10 souls" );
			check( !SoulStoneWallet.unlocked( midas ), "Midas Touch unlocked without paying" );

			SoulStoneWallet.gain( midas.price() );
			check( SmashedSouls.buy( midas ), "the shop would not sell Midas Touch when paid" );
			check( SoulStoneWallet.unlocked( midas ), "Midas Touch was paid for but not unlocked" );
			check( SoulStoneWallet.soulStones == 10, "the shop took the wrong number of souls" );
			check( !SmashedSouls.buy( midas ), "the shop sold Midas Touch twice" );

			//6. the mode gates the abilities. With it off, has() is false even when bought
			GameModes.active.remove( SmashedSouls.SOULS );
			check( !SmashedSouls.has( midas ), "Midas Touch applies with the mode off" );
			check( SmashedSouls.goldGain( 10 ) == 10, "gold is doubled with the mode off" );

			GameModes.active.put( SmashedSouls.SOULS, 1 );
			check( SmashedSouls.has( midas ), "Midas Touch does not apply with the mode on" );
			check( SmashedSouls.goldGain( 10 ) == 20, "Midas Touch does not double gold" );

			//7. Titan Skin reads the buff, not the wallet, so a run keeps what it started with
			check( SmashedSouls.drBonus( Dungeon.hero, 10 ) == 0, "Titan Skin adds armor with no buff" );
			Buff.affect( Dungeon.hero, TitanSkin.class );
			check( SmashedSouls.drBonus( Dungeon.hero, 10 ) == 5, "Titan Skin does not add half again" );
			Dungeon.hero.buff( TitanSkin.class ).detach();

			//8. the buffs have text and an icon
			check( hasText( Buff.affect( Dungeon.hero, MidasTouch.class ).desc() ), "Midas Touch has no description" );
			check( hasText( Buff.affect( Dungeon.hero, TitanSkin.class ).desc() ), "Titan Skin has no description" );
			Dungeon.hero.buff( MidasTouch.class ).detach();
			Dungeon.hero.buff( TitanSkin.class ).detach();

		} finally {
			SoulStoneWallet.reset();
			SoulStoneWallet.gain( keptSouls );
			for (SmashedSouls.Ability a : keptAbilities) SoulStoneWallet.unlock( a );
			SoulStoneWallet.saveNeeded = true;
			SoulStoneWallet.saveGlobal();
		}

		System.out.println( "SUMMARY smashed: " + (failures == 0 ? "passed" : failures + " failures") );
		System.exit( failures == 0 ? 0 : 1 );
	}
}
