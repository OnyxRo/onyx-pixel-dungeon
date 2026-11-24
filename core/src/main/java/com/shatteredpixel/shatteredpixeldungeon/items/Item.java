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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.InfusionCD;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Item implements Bundlable {

	protected static final String TXT_TO_STRING_LVL		= "%s %+d";
	protected static final String TXT_TO_STRING_X		= "%s x%d";
	
	protected static final float TIME_TO_THROW		= 1.0f;
	protected static final float TIME_TO_PICK_UP	= 1.0f;
	protected static final float TIME_TO_DROP		= 1.0f;
	
	public static final String AC_DROP		= "DROP";
	public static final String AC_THROW		= "THROW";
	public static final String AC_INSPECT	= "INSPECT"; //Transformation PD, the Friar's Raven's Eye
	
	protected String defaultAction;
	public boolean usesTargeting;

	//TODO should these be private and accessed through methods?
	public int image = 0;
	//Shittened PD item skins, see SkinPaint. Null means the item was never painted and keeps its usual look.
	public com.shatteredpixel.shatteredpixeldungeon.Skin skin = null;
	public int icon = -1; //used as an identifier for items with randomized images
	public int extraIcon = -1; //Shittened PD, a second small icon for the weapon prefix
	
	public boolean stackable = false;
	protected int quantity = 1;
	public boolean dropsDownHeap = false;
	
	private int level = 0;
	public int scInnovation = 0, scInnovationLeft = 0; //scorched, the Innovator's spell, see ScorchedAlchemist

	public boolean levelKnown = false;
	//Deep PD, ghost shards raise this, a few Deep weapons read it
	public int shardlvl = 0;
	
	public boolean cursed;
	public boolean cursedKnown;
	
	// Unique items persist through revival
	public boolean unique = false;

	// These items are preserved even if the hero's inventory is lost via unblessed ankh
	// this is largely set by the resurrection window, items can override this to always be kept
	public boolean keptThoughLostInvent = false;

	// Devoted PD's bounty hunter infusion, an infused item returns to the pack after being used up
	public boolean isInfused = false;

	// whether an item can be included in heroes remains
	public boolean bones = false;

	public int customNoteID = -1;

	// Transformation PD's Scroll of Extraction. How many Scrolls of Upgrade or Magical Infusions
	// went into this item. Only those two write it, so ordinary upgrades are untouched.
	public int upgradeScrollUses = 0;

	public void recordUpgradeScrollUse() {
		upgradeScrollUses++;
	}
	
	public static final Comparator<Item> itemComparator = new Comparator<Item>() {
		@Override
		public int compare( Item lhs, Item rhs ) {
			return Generator.Category.order( lhs ) - Generator.Category.order( rhs );
		}
	};
	
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_DROP );
		actions.add( AC_THROW );
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.canRavensEyeInspect(hero, this)){
			actions.add( AC_INSPECT );
		}
		if (!com.shatteredpixel.shatteredpixeldungeon.ModsUnlock.locked()) SkinPaint.addActions(this, actions); //Shittened PD, paint a new skin
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.addActions(this, hero, actions); //scorched, Upgrade Mastery
		return actions;
	}

	//Transformation PD, the item gets a clean slate when a new cycle starts (not used here)
	public void resetUpgradeStateForNewCycle() {
	}

	public String actionName(String action, Hero hero){
		return Messages.get(this, "ac_" + action);
	}

	public final boolean doPickUp( Hero hero ) {
		return doPickUp( hero, hero.pos );
	}

	public boolean doPickUp(Hero hero, int pos) {
		if (collect( hero.belongings.backpack )) {
			com.shatteredpixel.shatteredpixeldungeon.TooCruel.onPickUp(this); //toocruel, Complete Knowledge
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onItemPickedUp(hero); //transformation
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onWeaponPickedUp(hero, this); //transformation, Be Inconstant
			
			GameScene.pickUp( this, pos );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.spendAndNext( pickupDelay() );
			return true;
			
		} else {
			return false;
		}
	}
	
	public void doDrop( Hero hero ) {
		hero.spendAndNext(TIME_TO_DROP);
		int pos = hero.pos;
		Dungeon.level.drop(detachAll(hero.belongings.backpack), pos).sprite.drop(pos);
	}

	//resets an item's properties, to ensure consistency between runs
	public void reset(){
		keptThoughLostInvent = false;
	}

	public boolean keptThroughLostInventory(){
		return keptThoughLostInvent;
	}

	public void doThrow( Hero hero ) {
		if (com.shatteredpixel.shatteredpixeldungeon.MusicImplant.clumsyFails(hero, this, false)) return; //musicimplant
		GameScene.selectCell(thrower);
	}
	
	public void execute( Hero hero, String action ) {

		GameScene.cancel();
		curUser = hero;
		curItem = this;
		if (com.shatteredpixel.shatteredpixeldungeon.TooCruel.actionBanned(this, action)) return; //toocruel, Curse Magnet
		if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.doAction(this, hero, action)) return; //scorched, Upgrade Mastery

		if (action.equals( AC_DROP )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				doDrop(hero);
			}
			
		} else if (action.equals( AC_THROW )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				doThrow(hero);
			}
			
		} else if (action.equals( AC_INSPECT )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.doRavensEyeInspect(hero, this);
			}

		} else {
			SkinPaint.execute(this, hero, action); //Shittened PD, paint a new skin
		}
	}

	//can be overridden if default action is variable
	public String defaultAction(){
		return defaultAction;
	}
	
	//summoning, Summoning PD's tiered items (staffs and spells) can be taken down a tier or show their tiers
	protected void tierableActions(String action) {
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.utils.Tierable){
			if (action.equals("DOWNGRADE")){
				GameScene.flash(0xFFFFFF);
				com.watabou.noosa.audio.Sample.INSTANCE.play( Assets.Sounds.HIT_STRONG );
				level(level()-1);
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.staffs.Staff.class, "lower_tier"));
			} else if (action.equals("TIERINFO")) {
				com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.runOnRenderThread(() -> com.watabou.noosa.Game.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndTierInfo(Item.this)));
			}
		}
	}

	public void execute( Hero hero ) {
		String action = defaultAction();
		if (action != null) {
			execute(hero, defaultAction());
		}
	}
	
	protected void onThrow( int cell ) {
		//transformation, Strong Throw, Weird Throw and Word Stun
		if (curUser != null && this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon){
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onMeleeThrown(curUser, (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) this, cell);
		} else if (curUser != null && this instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll){
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.onScrollThrown(curUser, cell);
		}
		Heap heap = Dungeon.level.drop( this, cell );
		if (!heap.isEmpty() && heap.sprite != null) {
			heap.sprite.drop( cell );
		}
	}
	
	//takes two items and merges them (if possible)
	public Item merge( Item other ){
		if (isSimilar( other )){
			quantity += other.quantity;
			other.quantity = 0;
		}
		return this;
	}
	
	public boolean collect( Bag container ) {

		if (quantity <= 0){
			return true;
		}

		ArrayList<Item> items = container.items;

		if (items.contains( this )) {
			return true;
		}

		Bag fallback = null;
		for (Item item:items) {
			if (item instanceof Bag) {
				Bag bag = (Bag) item;
				if (bag.isFallbackStorage()) {
					fallback = bag;
				} else if (bag.canHold( this ) && collect( bag )){
					return true;
				}
			}
		}

		if (!container.canHold(this)){
			return fallback != null && fallback.canHold(this) && collect(fallback);
		}
		
		if (stackable) {
			for (Item item:items) {
				if (isSimilar( item )) {
					item.merge( this );
					item.updateQuickslot();
					if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
						Badges.validateItemLevelAquired( this );
						Talent.onItemCollected(Dungeon.hero, item);
						if (isIdentified()) {
							Catalog.setSeen(getClass());
							Statistics.itemTypesDiscovered.add(getClass());
						}
					}
					if (TippedDart.lostDarts > 0){
						Dart d = new Dart();
						d.quantity(TippedDart.lostDarts);
						TippedDart.lostDarts = 0;
						if (!d.collect()){
							//have to handle this in an actor as we can't manipulate the heap during pickup
							Actor.add(new Actor() {
								{ actPriority = VFX_PRIO; }
								@Override
								protected boolean act() {
									Dungeon.level.drop(d, Dungeon.hero.pos).sprite.drop();
									Actor.remove(this);
									return true;
								}
							});
						}
					}
					return true;
				}
			}
		}

		if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Badges.validateItemLevelAquired( this );
			Talent.onItemCollected( Dungeon.hero, this );
			if (isIdentified()){
				Catalog.setSeen(getClass());
				Statistics.itemTypesDiscovered.add(getClass());
			}
		}

		items.add( this );
		Dungeon.quickslot.replacePlaceholder(this);
		Collections.sort( items, itemComparator );
		updateQuickslot();
		return true;

	}
	
	public final boolean collect() {
		return collect( Dungeon.hero.belongings.backpack );
	}
	
	//returns a new item if the split was sucessful and there are now 2 items, otherwise null
	public Item split( int amount ){
		if (amount <= 0 || amount >= quantity()) {
			return null;
		} else {
			//pssh, who needs copy constructors?
			Item split = Reflection.newInstance(getClass());
			
			if (split == null){
				return null;
			}
			
			Bundle copy = new Bundle();
			this.storeInBundle(copy);
			split.restoreFromBundle(copy);
			split.quantity(amount);
			quantity -= amount;
			
			return split;
		}
	}

	public Item duplicate(){
		Item dupe = Reflection.newInstance(getClass());
		if (dupe == null){
			return null;
		}
		Bundle copy = new Bundle();
		this.storeInBundle(copy);
		dupe.restoreFromBundle(copy);
		return dupe;
	}
	
	public final Item detach( Bag container ) {

		//Devoted PD's bounty hunter infusion. An infused item comes back to the pack a while after it leaves it
		if (isInfused && quantity > 0 && Dungeon.hero != null) {
			int cooldown = 50;
			if (energyVal() > 0) cooldown = energyVal() * 30;
			Buff.affect(Dungeon.hero, InfusionCD.class, cooldown).ToGiveBack = this;
		}

		if (quantity <= 0) {
			
			return null;
			
		} else
		if (quantity == 1) {

			if (stackable){
				Dungeon.quickslot.convertToPlaceholder(this);
			}

			return detachAll( container );
			
		} else {
			
			
			Item detached = split(1);
			updateQuickslot();
			if (detached != null) detached.onDetach( );
			return detached;
			
		}
	}
	
	public final Item detachAll( Bag container ) {
		Dungeon.quickslot.clearItem( this );

		for (Item item : container.items) {
			if (item == this) {
				container.items.remove(this);
				item.onDetach();
				container.grabItems(); //try to put more items into the bag as it now has free space
				updateQuickslot();
				return this;
			} else if (item instanceof Bag) {
				Bag bag = (Bag)item;
				if (bag.contains( this )) {
					return detachAll( bag );
				}
			}
		}

		updateQuickslot();
		return this;
	}
	
	public boolean isSimilar( Item item ) {
		return getClass() == item.getClass();
	}

	protected void onDetach(){}

	//returns the true level of the item, ignoring all modifiers aside from upgrades
	public final int trueLevel(){
		return level;
	}

	//returns the persistant level of the item, only affected by modifiers which are persistent (e.g. curse infusion)
	public int level(){
		return level;
	}
	
	//returns the level of the item, after it may have been modified by temporary boosts/reductions
	//note that not all item properties should care about buffs/debuffs! (e.g. str requirement)
	public int buffedLvl(){
		//only the hero can be affected by Degradation
		if (Dungeon.hero != null && Dungeon.hero.buff( Degrade.class ) != null
			&& (isEquipped( Dungeon.hero ) || Dungeon.hero.belongings.contains( this ))) {
			return Dungeon.hero.buff(Degrade.class).reduceLevelFor(level()) + com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.itemLevelBonus(this) + scInnovation;
		} else {
			return level() + com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.itemLevelBonus(this) + scInnovation; //transformation, Protect Curse and Mal Curse, scorched innovation
		}
	}

	public Item level( int value ){
		level = value;

		updateQuickslot();

		return this;
	}
	
	public Item upgrade() {
		
		this.level++;
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.onUpgrade(this); //scorched, Artisan's Intuition

		updateQuickslot();
		
		return this;
	}
	
	final public Item upgrade( int n ) {
		for (int i=0; i < n; i++) {
			upgrade();
		}
		
		return this;
	}
	
	public Item degrade() {
		
		this.level--;
		
		return this;
	}
	
	final public Item degrade( int n ) {
		for (int i=0; i < n; i++) {
			degrade();
		}
		
		return this;
	}
	
	public int visiblyUpgraded() {
		return levelKnown ? level() : 0;
	}

	public int buffedVisiblyUpgraded() {
		return levelKnown ? buffedLvl() : 0;
	}
	
	public boolean visiblyCursed() {
		return cursed && cursedKnown;
	}
	
	//rebluearchive, items Re Blue Archive PD keeps out of the Scroll of Transmutation
	public boolean transmutable() {
		return true;
	}

	public boolean isUpgradable() {
		//Pixel Dungeon Reforged, in the Cube challenge only the Force Cube can be upgraded
		if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.CUBE)) {
			return this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ForceCube;
		}
		return true;
	}
	
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	public boolean isEquipped( Hero hero ) {
		return false;
	}

	public final Item identify(){
		return identify(true);
	}

	public Item identify( boolean byHero ) {

		if (byHero && Dungeon.hero != null && Dungeon.hero.isAlive()){
			if (!isIdentified()) com.shatteredpixel.shatteredpixeldungeon.actors.hero.XunTalents.onItemIdentified(Dungeon.hero, this); //xun
			Catalog.setSeen(getClass());
			Statistics.itemTypesDiscovered.add(getClass());
			if (!isIdentified()) com.shatteredpixel.shatteredpixeldungeon.actors.hero.BATalents.onItemIdentified(Dungeon.hero); //bluearchive
			if (!isIdentified()) com.shatteredpixel.shatteredpixeldungeon.actors.hero.ClairvoyantHero.onItemIdentified(Dungeon.hero, this); //clairvoyant
			if (!isIdentified()) com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedHeretic.onItemIdentified(Dungeon.hero); //scorched, Knowledge is Power
			if (!isIdentified()) com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.onItemIdentified(Dungeon.hero); //scorched, Tested Stamina
		}

		levelKnown = true;
		cursedKnown = true;
		Item.updateQuickslot();
		
		return this;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		//do nothing by default
	}
	
	public static void evoke( Hero hero ) {
		hero.sprite.emitter().burst( Speck.factory( Speck.EVOKE ), 5 );
	}

	public String title() {

		String name = name();

		if (visiblyUpgraded() != 0)
			name = Messages.format( TXT_TO_STRING_LVL, name, visiblyUpgraded()  );

		if (quantity > 1)
			name = Messages.format( TXT_TO_STRING_X, name, quantity );

		return name;

	}
	
	public String name() {
		String skinName = SkinPaint.legendName(this); //Shittened PD, legendary skins rename their item
		return skinName != null ? skinName : trueName();
	}
	
	public final String trueName() {
		return Messages.get(this, "name");
	}
	
	public int image() {
		return image;
	}
	
	public ItemSprite.Glowing glowing() {
		return null;
	}

	public Emitter emitter() { return SkinPaint.emitter(this); } //Shittened PD, some skins sparkle
	
	public String info() {

		if (Dungeon.hero != null) {
			Notes.CustomRecord note = Notes.findCustomRecord(customNoteID);
			if (note != null) {
				//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
				return Messages.get(this, "custom_note", note.title().replace('_', 'ˍ')) + "\n\n" + desc();
			} else {
				note = Notes.findCustomRecord(getClass());
				if (note != null) {
					//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
					return Messages.get(this, "custom_note_type", note.title().replace('_', 'ˍ')) + "\n\n" + desc();
				}
			}
		}

		return desc() + com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.innovationDesc(this); //scorched
	}

	public String desc() {
		if (isInfused) return Messages.get(this, "desc") + Messages.get(Item.class, "infusion_info", energyVal() > 0 ? energyVal() * 30 : 50);
		return Messages.get(this, "desc");
	}
	
	public int quantity() {
		return quantity;
	}
	
	public Item quantity( int value ) {
		quantity = value;
		return this;
	}

	//item's value in gold coins
	public int value() {
		return 0;
	}

	//item's value in energy crystals
	public int energyVal() {
		return 0;
	}
	
	public Item virtual(){
		Item item = Reflection.newInstance(getClass());
		if (item == null) return null;
		
		item.quantity = 0;
		item.level = level;
		return item;
	}
	
	public Item random() {
		return this;
	}
	
	public String status() {
		return quantity != 1 ? Integer.toString( quantity ) : null;
	}

	//Deep PD, a ghost shard enhancement
	public Item enhance() {
		cursed = false;
		shardlvl++;
		updateQuickslot();
		return this;
	}

	public static void updateQuickslot() {
		GameScene.updateItemDisplays = true;
	}
	
	private static final String QUANTITY		= "quantity";
	private static final String LEVEL			= "level";
	private static final String LEVEL_KNOWN		= "levelKnown";
	private static final String CURSED			= "cursed";
	private static final String CURSED_KNOWN	= "cursedKnown";
	private static final String QUICKSLOT		= "quickslotpos";
	private static final String KEPT_LOST       = "kept_lost";
	private static final String INFUSED         = "infused";
	private static final String CUSTOM_NOTE_ID = "custom_note_id";
	private static final String UPGRADE_SCROLL_USES = "upgrade_scroll_uses";
	private static final String SHARD_LEVEL = "shard_level";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( QUANTITY, quantity );
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.store(this, bundle); //scorched
		bundle.put( LEVEL, level );
		bundle.put( LEVEL_KNOWN, levelKnown );
		bundle.put( CURSED, cursed );
		bundle.put( CURSED_KNOWN, cursedKnown );
		if (Dungeon.quickslot.contains(this)) {
			bundle.put( QUICKSLOT, Dungeon.quickslot.getSlot(this) );
		}
		bundle.put( KEPT_LOST, keptThoughLostInvent );
		bundle.put( INFUSED, isInfused );
		if (customNoteID != -1)     bundle.put(CUSTOM_NOTE_ID, customNoteID);
		if (upgradeScrollUses > 0)  bundle.put(UPGRADE_SCROLL_USES, upgradeScrollUses);
		if (shardlvl > 0)  bundle.put(SHARD_LEVEL, shardlvl);
		SkinPaint.store(this, bundle); //Shittened PD skin
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		quantity	= bundle.getInt( QUANTITY );
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedAlchemist.restore(this, bundle); //scorched
		levelKnown	= bundle.getBoolean( LEVEL_KNOWN );
		cursedKnown	= bundle.getBoolean( CURSED_KNOWN );
		upgradeScrollUses = bundle.contains( UPGRADE_SCROLL_USES ) ? bundle.getInt( UPGRADE_SCROLL_USES ) : 0;
		shardlvl = bundle.contains( SHARD_LEVEL ) ? bundle.getInt( SHARD_LEVEL ) : 0;
		
		int level = bundle.getInt( LEVEL );
		if (level > 0) {
			upgrade( level );
		} else if (level < 0) {
			degrade( -level );
		}
		
		cursed	= bundle.getBoolean( CURSED );

		//only want to populate slots when restoring belongings
		if (Belongings.bundleRestoring) {
			if (bundle.contains(QUICKSLOT)) {
				Dungeon.quickslot.setSlot(bundle.getInt(QUICKSLOT), this);
			}
		}

		keptThoughLostInvent = bundle.getBoolean( KEPT_LOST );
		isInfused = bundle.getBoolean( INFUSED );
		if (bundle.contains(CUSTOM_NOTE_ID))    customNoteID = bundle.getInt(CUSTOM_NOTE_ID);
		SkinPaint.restore(this, bundle); //Shittened PD skin
	}

	public int targetingPos( Hero user, int dst ){
		return throwPos( user, dst );
	}

	public int throwPos( Hero user, int dst){
		int pierced = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.arrowPenetration(user, dst, this); //transformation, Arrow Penetration
		if (pierced >= 0) return pierced;
		return new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos;
	}

	public void throwSound(){
		Sample.INSTANCE.play(Assets.Sounds.MISS, 0.6f, 0.6f, 1.5f);
	}
	
	//rearranged, Re-ARranged PD's guns, bows and juggling throw with a set delay, choose whether the item leaves
	//the pack, and run a callback when it lands
	public void cast( final Hero user, final int dst, final boolean detach, float turnsUse, final Callback callback ) {

		final int cell = throwPos( user, dst );
		user.sprite.zap( cell );
		user.busy();

		throwSound();

		final Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);

		final float delay = turnsUse;

		if (enemy != null) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							enemy.sprite,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = detach ? Item.this.detach(user.belongings.backpack) : Item.this;
							if (i != null) i.onThrow(cell);
							if (curUser.hasTalent(Talent.IMPROVISED_PROJECTILES)
									&& !(Item.this instanceof MissileWeapon)
									&& curUser.buff(Talent.ImprovisedProjectileCooldown.class) == null){
								if (enemy.alignment != curUser.alignment){
									Sample.INSTANCE.play(Assets.Sounds.HIT);
									Buff.affect(enemy, Blindness.class, 1f + curUser.pointsInTalent(Talent.IMPROVISED_PROJECTILES));
									Buff.affect(curUser, Talent.ImprovisedProjectileCooldown.class, 50f);
								}
							}
							if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.freeAttack(user)){ user.next(); } else if (user.buff(Talent.LethalMomentumTracker.class) != null){ //bluearchive, Miyu
								user.buff(Talent.LethalMomentumTracker.class).detach();
								user.next();
							} else {
								user.spendAndNext(delay);
							}
							if (callback != null) callback.call();
						}
					});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = detach ? Item.this.detach(user.belongings.backpack) : Item.this;
							user.spend(delay);
							if (i != null) i.onThrow(cell);
							user.next();
							if (callback != null) callback.call();
						}
					});
		}
		updateQuickslot();
	}

	public void cast( final Hero user, final int dst ) {
		
		final int cell = throwPos( user, dst );
		user.sprite.zap( cell );
		user.busy();

		throwSound();

		Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);
		
		final float delay = com.shatteredpixel.shatteredpixeldungeon.MusicImplant.actTime(this, castDelay(user, cell), false); //musicimplant, dexterous

		if (enemy != null) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							enemy.sprite,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = Item.this.detach(user.belongings.backpack);
							if (i != null) i.onThrow(cell);
							if (curUser.hasTalent(Talent.IMPROVISED_PROJECTILES)
									&& !(Item.this instanceof MissileWeapon)
									&& curUser.buff(Talent.ImprovisedProjectileCooldown.class) == null){
								if (enemy != null && enemy.alignment != curUser.alignment){
									Sample.INSTANCE.play(Assets.Sounds.HIT);
									Buff.affect(enemy, Blindness.class, 1f + curUser.pointsInTalent(Talent.IMPROVISED_PROJECTILES));
									Buff.affect(curUser, Talent.ImprovisedProjectileCooldown.class, 50f);
								}
							}
							if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.BAHero.freeAttack(user)){ user.next(); } else if (user.buff(Talent.LethalMomentumTracker.class) != null){ //bluearchive, Miyu
								user.buff(Talent.LethalMomentumTracker.class).detach();
								user.next();
							} else {
								user.spendAndNext(delay);
							}
						}
					});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = Item.this.detach(user.belongings.backpack);
							user.spend(delay);
							if (i != null) i.onThrow(cell);
							user.next();
						}
					});
		}
	}
	
	public float castDelay( Char user, int cell ){
		return TIME_TO_THROW;
	}

	public float pickupDelay(){
		return com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedTroll.pickupDelay(com.shatteredpixel.shatteredpixeldungeon.actors.hero.TransformationTalents.pickupDelay(TIME_TO_PICK_UP)); //transformation, Auto Pick. scorched, Industrious Hands
	}
	
	protected static Hero curUser = null;
	//musicimplant, a scroll read by mistake needs its user set from outside
	public static void setCurUser( Hero hero ){ curUser = hero; }
	protected static Item curItem = null;
	public void setCurrent( Hero hero ){
		curUser = hero;
		curItem = this;
	}

	protected static CellSelector.Listener thrower = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) {
				if (com.shatteredpixel.shatteredpixeldungeon.actors.hero.ScorchedElementalist.throwElec(curItem, target)) return; //scorched, the Binder's lightning
				curItem.cast( curUser, target );
			}
		}
		@Override
		public String prompt() {
			return Messages.get(Item.class, "prompt");
		}
	};

	//rearranged, Re-ARranged PD's hint for finding an item, its alchemy weapons name their recipe
	public String discoverHint() {
		String hint = Messages.get(this, "discover_hint");
		return hint.equals(Messages.NO_TEXT_FOUND) ? "" : hint;
	}
	//=== old API shims, see build/pipeline/shim-results.md
	@Deprecated //pre-0.7 mod code: Item.price()/Item.cost()
	public int price() { return value(); }
	@Deprecated //pre-0.7 mod code (Spacebase)
	public int cost() { return value(); }

}
