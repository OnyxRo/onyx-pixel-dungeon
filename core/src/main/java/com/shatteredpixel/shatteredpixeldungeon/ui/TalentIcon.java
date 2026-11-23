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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

public class TalentIcon extends Image {

	private static TextureFilm film;
	private static TextureFilm raFilm;
	private static TextureFilm drFilm;
	private static final int SIZE = 16;

	public TalentIcon(Talent talent){
		this(talent.icon());
	}

	//Transformation PD's talent catalog, icons from 4096 up come from the mod's own sheet
	public static final int TRANSFORMATION_BASE = 4096;
	private static TextureFilm transFilm;
	private static TextureFilm xunFilm;

	private static TextureFilm baFilm;
	private static TextureFilm rbaFilm;
	private static TextureFilm cvFilm; //clairvoyant
	private static TextureFilm ringedFilm; //ringed
	private static TextureFilm scorchedFilm; //scorched
	private static TextureFilm serenityFilm; //serenity
	private static TextureFilm echFilm; //ech
	private static TextureFilm ppFilm; //pushpull
	private static TextureFilm fellowFilm; //fellow

	public TalentIcon(int icon){
		super( icon >= 120000 ? Assets.Interfaces.FELLOW_TALENT_ICONS : icon >= 110000 ? Assets.Interfaces.PP_TALENT_ICONS : icon >= 100000 ? Assets.Interfaces.ECH_TALENT_ICONS : icon >= 90000 ? Assets.Interfaces.SERENITY_TALENT_ICONS : icon >= 80000 ? Assets.Interfaces.SCORCHED_TALENT_ICONS : icon >= 70000 ? Assets.Interfaces.RINGED_TALENT_ICONS : icon >= 60000 ? Assets.Interfaces.CV_TALENT_ICONS : icon >= 50000 ? Assets.Interfaces.RBA_TALENT_ICONS : icon >= 40000 ? Assets.Interfaces.XUN_TALENT_ICONS : icon >= 30000 ? Assets.Interfaces.BA_TALENT_ICONS : icon >= 20000 ? Assets.Interfaces.DR_TALENT_ICONS : icon >= 10000 ? Assets.Interfaces.RA_TALENT_ICONS
				: icon >= TRANSFORMATION_BASE ? Assets.Interfaces.TALENT_ICONS_TRANSFORMATION : Assets.Interfaces.TALENT_ICONS );

		//fellow, icons of 120000 and up come from Fellow PD's sheet
		if (icon >= 120000){
			if (fellowFilm == null) fellowFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(fellowFilm.get(icon - 120000));
			return;
		}
		//pushpull, icons of 110000 and up come from Pushpull PD's sheet
		if (icon >= 110000){
			if (ppFilm == null) ppFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(ppFilm.get(icon - 110000));
			return;
		}
		//ech, icons of 100000 and up come from Ech PD's sheet
		if (icon >= 100000){
			if (echFilm == null) echFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(echFilm.get(icon - 100000));
			return;
		}

		//serenity, icons of 90000 and up come from Serenity PD's sheet
		if (icon >= 90000){
			if (serenityFilm == null) serenityFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(serenityFilm.get(icon - 90000));
			return;
		}

		//scorched, icons of 80000 and up come from Scorched PD's sheet
		if (icon >= 80000){
			if (scorchedFilm == null) scorchedFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(scorchedFilm.get(icon - 80000));
			return;
		}

		//ringed, icons of 70000 and up come from Ringed PD's sheet
		if (icon >= 70000){
			if (ringedFilm == null) ringedFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(ringedFilm.get(icon - 70000));
			return;
		}

		//clairvoyant, icons of 60000 and up come from Clairvoyant PD's sheet
		if (icon >= 60000){
			if (cvFilm == null) cvFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(cvFilm.get(icon - 60000));
			return;
		}

		//rebluearchive, icons of 50000 and up come from Re Blue Archive PD's own sheet
		if (icon >= 50000){
			if (rbaFilm == null) rbaFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(rbaFilm.get(icon - 50000));
			return;
		}

		//bluearchive, icons of 30000 and up come from Blue Archive PD's own sheet
		if (icon >= 30000 && icon < 40000){
			if (baFilm == null) baFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(baFilm.get(icon - 30000));
			return;
		}

		//deranged, icons of 20000 and up come from DERanged PD's own sheet
		if (icon >= 20000 && icon < 30000){
			if (drFilm == null) drFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(drFilm.get(icon - 20000));
			return;
		}

		//xun, icons of 40000 and up come from Xun's PD's own sheet
		if (icon >= 40000){
			if (xunFilm == null) xunFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(xunFilm.get(icon - 40000));
			return;
		}

		//rearranged, icons of 10000 and up come from Re-ARranged PD's own sheet
		if (icon >= 10000){
			if (raFilm == null) raFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(raFilm.get(icon - 10000));
			return;
		}

		//transformation, icons from 4096 come from Transformation PD's sheet
		if (icon >= TRANSFORMATION_BASE){
			if (transFilm == null) transFilm = new TextureFilm(texture, SIZE, SIZE);
			frame(transFilm.get(icon - TRANSFORMATION_BASE));
			return;
		}

		if (film == null) film = new TextureFilm(texture, SIZE, SIZE);

		frame(film.get(icon));
	}

}
