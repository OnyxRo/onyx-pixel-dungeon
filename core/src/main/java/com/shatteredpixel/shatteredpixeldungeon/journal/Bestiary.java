/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.journal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Acidic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Albino;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredBrute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bandit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CausticSlime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalGuardian;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalWisp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGuard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollSapper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HermitCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhantomPiranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotHeart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotLasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Senior;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SpectralNecromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TormentedSpirit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VaultLaser;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VaultSentry;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultBossElemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultDM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultDM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultElemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultGhoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultGolem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultShaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultSkeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ConfusionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlockTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GatewayTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GnollRockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.OozeTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TeleportationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TenguDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ToxicTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WeakeningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;

//contains all the game's various entities, mostly enemies, NPCS, and allies, but also traps and plants
public enum Bestiary {

	REGIONAL,
	BOSSES,
	UNIVERSAL,
	RARE,
	QUEST,
	NEUTRAL,
	ALLY,
	TRAP,
	PLANT;

	/** Whether a monster was ported from another mod, going by where its class lives or its name. */
	public static boolean isPorted( Class<?> cls ){
		String name = cls.getName();
		if (name.contains(".altregion.")) return true;
		Class<?> top = cls.getEnclosingClass() == null ? cls : cls.getEnclosingClass();
		return PORTED_NAMES.contains( top.getSimpleName() )
				|| com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ModRoster.contains( top );
	}

	//ported monsters that sit in the main monster package
	private static final java.util.HashSet<String> PORTED_NAMES = new java.util.HashSet<>(java.util.Arrays.asList(
			"Burglar", "Snatcher", "FrozenSwarm", "DM100F", "IceSnake", "IceGolem", "DM151", "DM166",
			"ElderGnoll", "GnollBaby", "GnollMyth", "Goopling", "SpiritNecromancer", "DarkKing", "RatUsurper"
	));

	//tracks whether an entity has been encountered
	private final LinkedHashMap<Class<?>, Boolean> seen = new LinkedHashMap<>();
	//tracks enemy kills, trap activations, plant tramples, or just sets to 1 for seen on allies
	private final LinkedHashMap<Class<?>, Integer> encounterCount = new LinkedHashMap<>();

	//should only be used when initializing
	private void addEntities(Class<?>... classes ){
		for (Class<?> cls : classes){
			seen.put(cls, false);
			encounterCount.put(cls, 0);
		}
	}

	public Collection<Class<?>> entities(){
		return seen.keySet();
	}

	public String title(){
		return Messages.get(this, name() + ".title");
	}

	public int totalEntities(){
		return seen.size();
	}

	public int totalSeen(){
		int seenTotal = 0;
		for (boolean entitySeen : seen.values()){
			if (entitySeen) seenTotal++;
		}
		return seenTotal;
	}

	static {

		REGIONAL.addEntities(Rat.class, Snake.class, Gnoll.class, Swarm.class, Crab.class, Slime.class,
				Skeleton.class, Thief.class, DM100.class, Guard.class, Necromancer.class,
				Bat.class, Brute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class, Shaman.PurpleShaman.class, Spinner.class, DM200.class,
				Ghoul.class, Elemental.FireElemental.class, Elemental.FrostElemental.class, Elemental.ShockElemental.class, Warlock.class, Monk.class, Golem.class,
				RipperDemon.class, DemonSpawner.class, Succubus.class, Eye.class, Scorpio.class);

		//Devoted Pixel Dungeon
		REGIONAL.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Toad.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Grub.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Butterfly.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Druid.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.ThornLasher.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.PoisonToad.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.RoyalGrub.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.ColdCorpse.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.MeatRack.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Banshee.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.GlassKnight.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Wererat.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.PrimeRib.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Revenant.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.GraniteTroll.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.TrollRanger.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Mole.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.RockGolem.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.GraniteElder.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.FlamingMole.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Cultist.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Giant.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Leader.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Trapper.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Warden.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Conjurer.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Puppet.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Sacrifice.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.BedrockGolem.class);

		REGIONAL.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.TrollBrawler.YellowBrawler.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.TrollBrawler.PurpleBrawler.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.TrollBrawler.RedBrawler.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Frogeat.BleedingFrogeat.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Frogeat.PoisonFrogeat.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Frogeat.ConfusingFrogeat.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.EldritchBrain.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.NeuronSentry.class);

		BOSSES.addEntities(Goo.class,
				Tengu.class,
				Pylon.class, DM300.class,
				DwarfKing.class,
				YogDzewa.Larva.class, YogFist.BurningFist.class, YogFist.SoiledFist.class, YogFist.RottingFist.class, YogFist.RustedFist.class,YogFist.BrightFist.class, YogFist.DarkFist.class, YogDzewa.class);

		//Devoted Pixel Dungeon's bosses, quest monsters and characters
		BOSSES.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Emperor.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.RatBeast.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.BlastFurnace.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.FurnaceGolem.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Thymor.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Yuria.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Wendar.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.VelEssence.Unearth.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.VelEssence.Snipe.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.VelEssence.Bombard.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.VelEssence.Ram.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.VelEssence.Restrain.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.VelTaleth.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.BlackHole.class);
		QUEST.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.HornedToad.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.EmperorButterfly.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.ElderThorn.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.CragWolf.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.LavaPiranha.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.QuakeWolf.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.TrollSpearman.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.Pyronaut.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.altregion.TrollKnight.class);
		NEUTRAL.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SageCorpse.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BountyHunter.class);

		//Shattered Pixel Dungeon Matt Edition
		REGIONAL.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Burglar.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snatcher.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FrozenSwarm.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100F.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IceSnake.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IceGolem.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM151.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM166.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ElderGnoll.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollBaby.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollMyth.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goopling.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SpiritNecromancer.class);
		//every other mod, registered in ModRoster
		REGIONAL.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ModRoster.mobs().toArray(new Class<?>[0]));
		BOSSES.addEntities(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DarkKing.class);

		UNIVERSAL.addEntities(Wraith.class, Piranha.class, Mimic.class, GoldenMimic.class, EbonyMimic.class, Statue.class, GuardianTrap.Guardian.class, SentryRoom.Sentry.class);

		RARE.addEntities(Albino.class, GnollExile.class, HermitCrab.class, CausticSlime.class,
				Bandit.class, SpectralNecromancer.class,
				ArmoredBrute.class, DM201.class,
				Elemental.ChaosElemental.class, Senior.class,
				Acidic.class,
				TormentedSpirit.class, PhantomPiranha.class, CrystalMimic.class, ArmoredStatue.class);

		QUEST.addEntities(FetidRat.class, GnollTrickster.class, GreatCrab.class,
				Elemental.NewbornFireElemental.class, RotLasher.class, RotHeart.class,
				CrystalWisp.class, CrystalGuardian.class, CrystalSpire.class, GnollGuard.class, GnollSapper.class, GnollGeomancer.class,
				VaultSkeleton.class, VaultDM100.class, VaultShaman.class, VaultDM200.class, VaultSentry.class, VaultLaser.class, VaultBossElemental.class);

		NEUTRAL.addEntities(Ghost.class, RatKing.class, Shopkeeper.class, Wandmaker.class, Blacksmith.class, Imp.class, Sheep.class, Bee.class);

		ALLY.addEntities(MirrorImage.class, PrismaticImage.class,
				DriedRose.GhostHero.class,
				WandOfWarding.Ward.class, WandOfWarding.Ward.WardSentry.class, WandOfLivingEarth.EarthGuardian.class,
				ShadowClone.ShadowAlly.class, SmokeBomb.NinjaLog.class, SpiritHawk.HawkAlly.class, PowerOfMany.LightAlly.class);

		TRAP.addEntities(WornDartTrap.class, PoisonDartTrap.class, DisintegrationTrap.class, GatewayTrap.class,
				ChillingTrap.class, BurningTrap.class, ShockingTrap.class, AlarmTrap.class, GrippingTrap.class, TeleportationTrap.class, OozeTrap.class,
				FrostTrap.class, BlazingTrap.class, StormTrap.class, GuardianTrap.class, FlashingTrap.class, WarpingTrap.class,
				ConfusionTrap.class, ToxicTrap.class, CorrosionTrap.class,
				FlockTrap.class, SummoningTrap.class, WeakeningTrap.class, CursingTrap.class,
				GeyserTrap.class, ExplosiveTrap.class, RockfallTrap.class, PitfallTrap.class,
				DistortionTrap.class, DisarmingTrap.class, GrimTrap.class);

		//Sandbox PD's traps, placed from the sandbox panel's trap list
		TRAP.addEntities(com.shatteredpixel.shatteredpixeldungeon.levels.traps.ParalyticTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShroudingTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.RageTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.ActionTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.GoldDiggerTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.LooseItemsTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.UnstableTrap.class,
				com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpwayTrap.class);
		//Chancel PD's ninja trap, also a throwable item
		TRAP.addEntities(com.shatteredpixel.shatteredpixeldungeon.levels.traps.NinjaTrap.class);
		//Lustrous PD's armageddon trap, sandbox only (the mod put it on floors 22 to 24)
		TRAP.addEntities(com.shatteredpixel.shatteredpixeldungeon.levels.traps.ArmageddonTrap.class);
		//Shattered Trap Dungeon
		for (Class<?> t : com.shatteredpixel.shatteredpixeldungeon.levels.traps.TrapDungeonTraps.CLASSES) {
			if (!TRAP.entities().contains(t)) TRAP.addEntities(t);
		}

		PLANT.addEntities(Rotberry.class, Sungrass.class, Fadeleaf.class, Icecap.class,
				Firebloom.class, Sorrowmoss.class, Swiftthistle.class, Blindweed.class,
				Stormvine.class, Earthroot.class, Mageroyal.class, Starflower.class,
				BlandfruitBush.class,
				WandOfRegrowth.Dewcatcher.class, WandOfRegrowth.Seedpod.class, WandOfRegrowth.Lotus.class);

	}

	//some mobs and traps have different internal classes in some cases, so need to convert here
	private static final HashMap<Class<?>, Class<?>> classConversions = new HashMap<>();
	static {
		classConversions.put(CorpseDust.DustWraith.class,       Wraith.class);

		classConversions.put(Necromancer.NecroSkeleton.class,   Skeleton.class);

		classConversions.put(TenguDartTrap.class,               PoisonDartTrap.class);
		classConversions.put(GnollRockfallTrap.class,           RockfallTrap.class);

		classConversions.put(VaultGhoul.class,                  Ghoul.class);
		classConversions.put(VaultElemental.Fire.class,         Elemental.FireElemental.class);
		classConversions.put(VaultElemental.Frost.class,        Elemental.FrostElemental.class);
		classConversions.put(VaultElemental.Shock.class,        Elemental.ShockElemental.class);
		classConversions.put(VaultGolem.class,                  Golem.class);

		classConversions.put(DwarfKing.DKGhoul.class,           Ghoul.class);
		classConversions.put(DwarfKing.DKWarlock.class,         Warlock.class);
		classConversions.put(DwarfKing.DKMonk.class,            Monk.class);
		classConversions.put(DwarfKing.DKGolem.class,           Golem.class);

		classConversions.put(YogDzewa.YogRipper.class,          RipperDemon.class);
		classConversions.put(YogDzewa.YogEye.class,             Eye.class);
		classConversions.put(YogDzewa.YogScorpio.class,         Scorpio.class);
	}

	public static boolean isSeen(Class<?> cls){
		for (Bestiary cat : values()) {
			if (cat.seen.containsKey(cls)) {
				return cat.seen.get(cls);
			}
		}
		return false;
	}

	public static void setSeen(Class<?> cls){
		if (Dungeon.sandbox) return;
		if (classConversions.containsKey(cls)){
			cls = classConversions.get(cls);
		}
		for (Bestiary cat : values()) {
			if (cat.seen.containsKey(cls) && !cat.seen.get(cls)) {
				cat.seen.put(cls, true);
				Journal.saveNeeded = true;
			}
		}
		Badges.validateCatalogBadges();
	}

	public static int encounterCount(Class<?> cls) {
		for (Bestiary cat : values()) {
			if (cat.encounterCount.containsKey(cls)) {
				return cat.encounterCount.get(cls);
			}
		}
		return 0;
	}

	//used primarily when bosses are killed and need to clean up their minions
	public static boolean skipCountingEncounters = false;

	public static void countEncounter(Class<?> cls){
		countEncounters(cls, 1);
	}

	public static void countEncounters(Class<?> cls, int encounters){
		if (skipCountingEncounters || Dungeon.sandbox){
			return;
		}
		if (classConversions.containsKey(cls)){
			cls = classConversions.get(cls);
		}
		for (Bestiary cat : values()) {
			if (cat.encounterCount.containsKey(cls) && cat.encounterCount.get(cls) != Integer.MAX_VALUE){
				cat.encounterCount.put(cls, cat.encounterCount.get(cls)+encounters);
				if (cat.encounterCount.get(cls) < -1_000_000_000){ //to catch cases of overflow
					cat.encounterCount.put(cls, Integer.MAX_VALUE);
				}
				Journal.saveNeeded = true;
			}
		}
	}

	private static final String BESTIARY_CLASSES    = "bestiary_classes";
	private static final String BESTIARY_SEEN       = "bestiary_seen";
	private static final String BESTIARY_ENCOUNTERS = "bestiary_encounters";

	public static void store( Bundle bundle ){

		ArrayList<Class<?>> classes = new ArrayList<>();
		ArrayList<Boolean> seen = new ArrayList<>();
		ArrayList<Integer> encounters = new ArrayList<>();

		for (Bestiary cat : values()) {
			for (Class<?> entity : cat.entities()) {
				if (cat.seen.get(entity) || cat.encounterCount.get(entity) > 0){
					classes.add(entity);
					seen.add(cat.seen.get(entity));
					encounters.add(cat.encounterCount.get(entity));
				}
			}
		}

		Class<?>[] storeCls = new Class[classes.size()];
		boolean[] storeSeen = new boolean[seen.size()];
		int[] storeEncounters = new int[encounters.size()];

		for (int i = 0; i < storeCls.length; i++){
			storeCls[i] = classes.get(i);
			storeSeen[i] = seen.get(i);
			storeEncounters[i] = encounters.get(i);
		}

		bundle.put( BESTIARY_CLASSES, storeCls );
		bundle.put( BESTIARY_SEEN, storeSeen );
		bundle.put( BESTIARY_ENCOUNTERS, storeEncounters );

	}

	public static void restore( Bundle bundle ){

		if (bundle.contains(BESTIARY_CLASSES)
				&& bundle.contains(BESTIARY_SEEN)
				&& bundle.contains(BESTIARY_ENCOUNTERS)){
			Class<?>[] classes = bundle.getClassArray(BESTIARY_CLASSES);
			boolean[] seen = bundle.getBooleanArray(BESTIARY_SEEN);
			int[] encounters = bundle.getIntArray(BESTIARY_ENCOUNTERS);

			for (int i = 0; i < classes.length; i++){
				for (Bestiary cat : values()){
					if (cat.seen.containsKey(classes[i])){
						cat.seen.put(classes[i], seen[i]);
						cat.encounterCount.put(classes[i], encounters[i]);
					}
				}
			}
		}

	}

}
