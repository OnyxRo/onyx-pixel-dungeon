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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Cthulhu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuFx;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;
import com.watabou.utils.RectF;

public class BossHealthBar extends Component {

	private Image bar;

	private Image shieldHP;
	private Image hp;
	private Image Dot; //a visual darkening over HP and shield that shows total incoming DOT
	private BitmapText hpText;

	private Button bossInfo;
	private BuffIndicator buffs;

	private static Mob boss;

	private Image skull;
	private Emitter blood;

	private static String asset = Assets.Interfaces.BOSSHP;

	private static BossHealthBar instance;
	private static boolean bleeding;

	private boolean large;

	public BossHealthBar() {
		super();
		visible = active = (boss != null);
		instance = this;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
		if (buffs != null) BuffIndicator.setBossInstance(null);
	}

	@Override
	protected void createChildren() {
		this.large = SPDSettings.interfaceSize() != 0;

		bar = large ? new Image(asset, 0, 16, 128, 30) : new Image(asset, 0, 0, 64, 16);
		add(bar);

		width = bar.width;
		height = bar.height;

		shieldHP = large ? new Image(asset, 0, 55, 96, 9) : new Image(asset, 71, 5, 47, 4);
		add(shieldHP);

		hp = large ? new Image(asset, 0, 46, 96, 9) : new Image(asset, 71, 0, 47, 4);
		add(hp);

		Dot = large ? new Image(asset, 0, 46, 96, 9) : new Image(asset, 71, 0, 47, 4);
		Dot.hardlight(0, 0, 0);
		Dot.alpha(0.25f);
		add(Dot);

		hpText = new BitmapText(PixelScene.pixelFont);
		hpText.alpha(0.6f);
		add(hpText);

		bossInfo = new Button(){
			@Override
			protected void onClick() {
				super.onClick();
				if (boss != null){
					GameScene.show(new WndInfoMob(boss));
				}
			}

			@Override
			protected String hoverText() {
				if (boss != null){
					return boss.name();
				}
				return super.hoverText();
			}
		};
		add(bossInfo);

		if (boss != null) {
			buffs = new BuffIndicator(boss, large);
			BuffIndicator.setBossInstance(buffs);
			add(buffs);
		}

		if (boss != null && large) {
			skull = portrait(boss);
		} else {
			skull = new Image(asset, 64, 0, 6, 6);
		}
		add(skull);

		blood = new Emitter();
		blood.pos(skull);
		blood.pour(BloodParticle.FACTORY, 0.3f);
		blood.autoKill = false;
		blood.on = false;
		add( blood );
	}

	@Override
	protected void layout() {
		bar.x = x;
		bar.y = y;

		hp.x = shieldHP.x = Dot.x = bar.x+(large ? 30 : 15);
		hp.y = shieldHP.y = Dot.y = bar.y+(large ? 2 : 3);

		if (!large) hpText.scale.set(PixelScene.align(0.5f));
		hpText.x = hp.x + (large ? (96-hpText.width())/2f : 1);
		hpText.y = hp.y + (hp.height - (hpText.baseLine()+hpText.scale.y))/2f;
		hpText.y -= 0.001f; //prefer to be slightly higher
		PixelScene.align(hpText);

		bossInfo.setRect(x, y, bar.width, bar.height);

		if (buffs != null) {
			buffs.maxBuffs = 12;
			if (large) {
				//little extra width here for a 6th column
				buffs.setRect(hp.x+1, hp.y + 12, 102, 34);
			} else {
				buffs.setRect(hp.x, hp.y + 5, 47, 16);
			}
		}

		int paneSize = large ? 30 : 16;

		if (large && boss instanceof Cthulhu){
			//his head is far bigger than the frame, rounding the shrink left it over the bar in small windows
			skull.scale.set( 24f / 88f );
		} else if (skull.height() > 24 || skull.width() > 24){
			skull.scale.set(skull.scale.x * PixelScene.align(24f/Math.max(skull.width(), skull.height())));
		}

		skull.x = bar.x + (paneSize - skull.width())/2f;
		skull.y = bar.y + (paneSize - skull.height())/2f;
	}

	@Override
	public void update() {
		super.update();
		squeeze();
		if (boss != null){
			if (!boss.isAlive() || !Dungeon.level.mobs.contains(boss)){
				boss = null;
				visible = active = false;
				if (buffs != null) {
					BuffIndicator.setBossInstance(null);
					remove(buffs);
					buffs.destroy();
					buffs = null;
				}
			} else {

				int health = boss.HP;
				int shield = boss.shielding();
				int incomingDOT = boss.incomingDOT();
				int max = boss.HT;

				float healthPercent = health/(float)max;
				float shieldPercent = shield/(float)max;
				float DOTPercent    = incomingDOT/(float)max;

				if (healthPercent + shieldPercent > 1f){
					float excess = healthPercent + shieldPercent;
					healthPercent /= excess;
					shieldPercent /= excess;
					DOTPercent    /= excess;
				}

				hp.scale.x = healthPercent;
				shieldHP.scale.x = healthPercent + shieldPercent;
				Dot.scale.x = Math.min(DOTPercent, shieldHP.scale.x);
				Dot.x = shieldHP.x + shieldHP.width() - Dot.width();

				if (bleeding != blood.on){
					if (bleeding)   skull.tint( 0xcc0000, large ? 0.3f : 0.6f );
					else            skull.resetColor();
					bringToFront(blood);
					blood.pos(skull);
					blood.on = bleeding;
				}

				if (shield <= 0){
					hpText.text(health + "/" + max);
				} else {
					hpText.text(health + "+" + shield +  "/" + max);
				}
				hpText.measure();
				hpText.x = hp.x + (large ? (96-hpText.width())/2f : 1);

			}
		}
	}

	//Cthulhu's cleanse. A tentacle drops in from above the screen, winds round this bar and crushes one of the status
	//effects on it. onBreak runs when it shatters, or straight away when the bar is not on screen
	private CthulhuFx.Bar tentacle;
	private float restX;

	public static void cleanse( final Buff debuff, final Callback onBreak ){
		final BossHealthBar bar = instance;
		if (bar == null || bar.parent == null || !bar.visible || bar.buffs == null || (bar.tentacle != null && bar.tentacle.alive)){
			onBreak.call();
			return;
		}
		//pictures are made on the drawing thread
		ShatteredPixelDungeon.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				Image icon = instance == bar && bar.buffs != null ? bar.buffs.iconOf( debuff ) : null;
				if (icon == null){
					onBreak.call();
					return;
				}
				bar.buffs.crushed = debuff;
				bar.restX = bar.x;
				bar.tentacle = new CthulhuFx.Bar( bar.bar.x, icon.x + icon.width() / 2, icon.y + icon.height() / 2,
						bar.bar.y, bar.bar.y + bar.bar.height, bar.large ? 5 : 3, pixels( icon ), onBreak );
				bar.addToBack( bar.tentacle.behind );
				bar.add( bar.tentacle );
			}
		} );
	}

	//the bar trembles in its grip
	private void squeeze(){
		if (tentacle == null) return;
		if (tentacle.alive && tentacle.squeezing()){
			setPos( restX + ((int)(Game.timeTotal * 30) % 2 == 0 ? 1 : -1), y );
		} else {
			if (x != restX) setPos( restX, y );
			if (!tentacle.alive) tentacle = null;
		}
	}

	//the icon's own pixels, width, height, then rgba, so it breaks into its own pieces
	private static int[] pixels( Image icon ){
		RectF f = icon.frame();
		int w = Math.round( f.width() * icon.texture.width ), h = Math.round( f.height() * icon.texture.height );
		int[] p = new int[2 + w * h];
		p[0] = w;
		p[1] = h;
		if (icon.texture.bitmap == null) return p;
		int left = Math.round( f.left * icon.texture.width ), top = Math.round( f.top * icon.texture.height );
		for (int i = 0; i < w * h; i++){
			int c = icon.texture.bitmap.getPixel( left + i % w, top + i / w );
			int r = tinted( c >>> 24, icon.rm, icon.ra ), g = tinted( c >> 16 & 255, icon.gm, icon.ga ), b = tinted( c >> 8 & 255, icon.bm, icon.ba );
			p[2 + i] = r << 24 | g << 16 | b << 8 | (c & 255);
		}
		return p;
	}

	private static int tinted( int c, float mul, float add ){
		return Math.max( 0, Math.min( 255, Math.round( c * mul + add * 255 ) ) );
	}

	//Cthulhu's sprite is the whole pit, the bar shows his head
	private static Image portrait(Mob boss){
		Image im = boss.sprite();
		if (im instanceof CthulhuSprite) return new Image( CthulhuSprite.DIR + "idle1.png", 46, 42, 88, 88 );
		if (im instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.CthulhuEyeSprite) return new Image( Assets.Sprites.YOG, 0, 0, 20, 19 );
		return im;
	}

	public static void assignBoss(Mob boss){
		assignBoss(boss, false);
	}

	public static void assignBoss(Mob boss, boolean forceSpriteRefresh){
		if (BossHealthBar.boss == boss && instance != null) {
			//re-assign sprite if it has changed
			if (forceSpriteRefresh && instance.large){
				ShatteredPixelDungeon.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						instance.remove(instance.skull);
						instance.skull.destroy();
						instance.skull = portrait(boss);
						instance.addToFront(instance.skull); //the slot his tentacle left is behind the frame
						instance.layout();
					}
				});
			}
			return;
		}
		BossHealthBar.boss = boss;
		bleed(false);
		if (instance != null) {
			ShatteredPixelDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					instance.visible = instance.active = true;
					if (boss != null){
						if (instance.large){
							if (instance.skull != null){
								instance.remove(instance.skull);
								instance.skull.destroy();
							}
							instance.skull = portrait(boss);
							instance.addToFront(instance.skull); //the slot his tentacle left is behind the frame
						}
						if (instance.buffs != null){
							instance.remove(instance.buffs);
							instance.buffs.destroy();
						}
						instance.buffs = new BuffIndicator(boss, instance.large);
						BuffIndicator.setBossInstance(instance.buffs);
						instance.addToFront(instance.buffs);
						instance.layout();
					}
				}
			});
		}
	}
	
	public static boolean isAssigned(){
		return boss != null && boss.isAlive() && Dungeon.level.mobs.contains(boss);
	}

	public static void bleed(boolean value){
		bleeding = value;
	}

	public static boolean isBleeding(){
		return isAssigned() && bleeding;
	}

}
