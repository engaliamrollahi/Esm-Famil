package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.GameCharacterHero
import com.example.ui.localization.currentAppLanguage

/**
 * Resolves the bundled semi-realistic 3D CGI studio portrait drawable for any [GameCharacterHero].
 * All 93 heroes across Action, Strategy & Adventure franchises map directly to a studio JPG asset.
 */
@DrawableRes
fun heroDrawableRes(hero: GameCharacterHero): Int? {
    if (hero.usesLegacyDrawable) {
        return avatarDrawableRes(hero.linkedAvatar)
    }
    return when (hero.id) {
        // Call of Duty
        "cod_price" -> R.drawable.img_hero_cod_price
        "cod_ghost" -> R.drawable.img_hero_cod_ghost
        "cod_soap" -> R.drawable.img_hero_cod_soap
        "cod_gaz" -> R.drawable.img_hero_cod_gaz
        "cod_mason" -> R.drawable.img_hero_cod_mason
        "cod_woods" -> R.drawable.img_hero_cod_woods
        "cod_reznov" -> R.drawable.img_hero_cod_reznov
        "cod_shepherd" -> R.drawable.img_hero_cod_shepherd
        "cod_makarov" -> R.drawable.img_hero_cod_makarov
        "cod_alejandro" -> R.drawable.img_hero_cod_alejandro

        // God of War
        "gow_atreus" -> R.drawable.img_hero_gow_atreus
        "gow_freya" -> R.drawable.img_hero_gow_freya
        "gow_mimir" -> R.drawable.img_hero_gow_mimir
        "gow_zeus" -> R.drawable.img_hero_gow_zeus
        "gow_thor" -> R.drawable.img_hero_gow_thor

        // Halo
        "halo_cortana" -> R.drawable.img_hero_halo_cortana
        "halo_arbiter" -> R.drawable.img_hero_halo_arbiter
        "halo_johnson" -> R.drawable.img_hero_halo_johnson

        // Cyberpunk 2077
        "cp_johnny" -> R.drawable.img_hero_cp_johnny
        "cp_panam" -> R.drawable.img_hero_cp_panam
        "cp_judy" -> R.drawable.img_hero_cp_judy
        "cp_smasher" -> R.drawable.img_hero_cp_smasher

        // Dark Souls & Elden Ring
        "ds_artorias" -> R.drawable.img_hero_ds_artorias
        "ds_solaire" -> R.drawable.img_hero_ds_solaire
        "ds_malenia" -> R.drawable.img_hero_ds_malenia
        "ds_radahn" -> R.drawable.img_hero_ds_radahn

        // Hitman & Metal Gear
        "ops_snake" -> R.drawable.img_hero_ops_snake
        "ops_bigboss" -> R.drawable.img_hero_ops_bigboss
        "ops_diana" -> R.drawable.img_hero_ops_diana

        // Stronghold Crusader
        "sh_saladin" -> R.drawable.img_hero_sh_saladin
        "sh_richard" -> R.drawable.img_hero_sh_richard
        "sh_wolf" -> R.drawable.img_hero_sh_wolf
        "sh_rat" -> R.drawable.img_hero_sh_rat
        "sh_snake" -> R.drawable.img_hero_sh_snake
        "sh_pig" -> R.drawable.img_hero_sh_pig

        // Warcraft
        "wc_arthas" -> R.drawable.img_hero_wc_arthas
        "wc_illidan" -> R.drawable.img_hero_wc_illidan
        "wc_thrall" -> R.drawable.img_hero_wc_thrall
        "wc_jaina" -> R.drawable.img_hero_wc_jaina
        "wc_sylvanas" -> R.drawable.img_hero_wc_sylvanas

        // League of Legends & Arcane
        "lol_jinx" -> R.drawable.img_hero_lol_jinx
        "lol_vi" -> R.drawable.img_hero_lol_vi
        "lol_caitlyn" -> R.drawable.img_hero_lol_caitlyn
        "lol_ekko" -> R.drawable.img_hero_lol_ekko
        "lol_yasuo" -> R.drawable.img_hero_lol_yasuo

        // Clash Universe
        "clash_bk" -> R.drawable.img_hero_clash_bk
        "clash_aq" -> R.drawable.img_hero_clash_aq
        "clash_gw" -> R.drawable.img_hero_clash_gw
        "clash_pekka" -> R.drawable.img_hero_clash_pekka
        "clash_rc" -> R.drawable.img_hero_clash_rc

        // Command & Conquer: Generals & Red Alert
        "gen_granger" -> R.drawable.img_hero_gen_granger
        "gen_kwai" -> R.drawable.img_hero_gen_kwai
        "gen_townes" -> R.drawable.img_hero_gen_townes
        "gen_tanya" -> R.drawable.img_hero_gen_tanya
        "gen_yuri" -> R.drawable.img_hero_gen_yuri

        // The Witcher
        "wit_ciri" -> R.drawable.img_hero_wit_ciri
        "wit_yennefer" -> R.drawable.img_hero_wit_yennefer
        "wit_triss" -> R.drawable.img_hero_wit_triss
        "wit_vesemir" -> R.drawable.img_hero_wit_vesemir
        "wit_dandelion" -> R.drawable.img_hero_wit_dandelion

        // Assassin's Creed
        "ac_altair" -> R.drawable.img_hero_ac_altair
        "ac_connor" -> R.drawable.img_hero_ac_connor
        "ac_edward" -> R.drawable.img_hero_ac_edward
        "ac_bayek" -> R.drawable.img_hero_ac_bayek
        "ac_kassandra" -> R.drawable.img_hero_ac_kassandra

        // Red Dead Redemption
        "rdr_john" -> R.drawable.img_hero_rdr_john
        "rdr_dutch" -> R.drawable.img_hero_rdr_dutch
        "rdr_sadie" -> R.drawable.img_hero_rdr_sadie
        "rdr_charles" -> R.drawable.img_hero_rdr_charles

        // Tomb Raider
        "tr_jonah" -> R.drawable.img_hero_tr_jonah
        "tr_roth" -> R.drawable.img_hero_tr_roth
        "tr_amanda" -> R.drawable.img_hero_tr_amanda
        "tr_sam" -> R.drawable.img_hero_tr_sam

        // Ghost of Tsushima
        "got_yuna" -> R.drawable.img_hero_got_yuna
        "got_shimura" -> R.drawable.img_hero_got_shimura
        "got_khan" -> R.drawable.img_hero_got_khan
        "got_ishikawa" -> R.drawable.img_hero_got_ishikawa

        // Uncharted
        "unc_sully" -> R.drawable.img_hero_unc_sully
        "unc_elena" -> R.drawable.img_hero_unc_elena
        "unc_chloe" -> R.drawable.img_hero_unc_chloe
        "unc_sam" -> R.drawable.img_hero_unc_sam

        else -> avatarDrawableRes(hero.linkedAvatar)
    }
}

/**
 * Renders the semi-realistic 3D CGI studio portrait for any [GameCharacterHero],
 * with subtle studio rim sheen and circular medallion clipping.
 */
@Composable
fun GameCharacterPortrait3D(
    hero: GameCharacterHero,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val lang = currentAppLanguage()
    val contentDesc = if (lang == AppLanguage.ENGLISH) hero.nameEn else hero.nameFa
    val portraitRes = remember(hero.id) { heroDrawableRes(hero) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape),
    ) {
        if (portraitRes != null) {
            Image(
                painter = painterResource(id = portraitRes),
                contentDescription = contentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.18f),
                            )
                        )
                    ),
            )
        } else {
            val primary = Color(hero.primaryHex)
            val accent = Color(hero.secondaryHex)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.radialGradient(colors = listOf(primary, Color(0xFF0B1120)))),
            ) {
                Text(
                    text = hero.emblemLetters,
                    color = accent,
                    fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.34f).coerceIn(10f, 28f).sp,
                    maxLines = 1,
                )
            }
        }
    }
}
