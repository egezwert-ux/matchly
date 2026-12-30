package com.matchly.predictions.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.matchly.predictions.R
import java.util.Locale

/**
 * Senior Mobile Engineering - Translation Engine
 * Zırhlı çeviri sistemi: Boşluk, büyük/küçük harf ve sayısal varyasyonları yakalar.
 */
@Composable
fun translatePick(pick: String, category: String? = null): String {
    val normalizedPick = pick.lowercase(Locale.ROOT).replace(" ", "").trim()
    
    // Regex: Metin içindeki sayısal baremi bulur (9.5, 2.5 vb)
    val number = "([0-9]+\\.[0-9]+|[0-9]+)".toRegex().find(normalizedPick)?.value ?: ""

    return when {
        // --- MAÇ SONUCU (MS 1-X-2) ---
        normalizedPick == "ms1" || normalizedPick == "1" || normalizedPick.contains("homewin") -> stringResource(R.string.pick_home_win)
        normalizedPick == "ms2" || normalizedPick == "2" || normalizedPick.contains("awaywin") -> stringResource(R.string.pick_away_win)
        normalizedPick == "msx" || normalizedPick == "x" || normalizedPick.contains("draw") -> stringResource(R.string.pick_draw)

        // --- İLK YARI (HT / İY) ---
        normalizedPick.contains("iy1") || normalizedPick.contains("ht1") -> stringResource(R.string.pick_ht_home)
        normalizedPick.contains("iy2") || normalizedPick.contains("ht2") -> stringResource(R.string.pick_ht_away)
        normalizedPick.contains("iy0") || normalizedPick.contains("htx") -> stringResource(R.string.pick_ht_draw)
        
        // --- ÜST / ALT (OVER/UNDER) ---
        normalizedPick.contains("üst") || normalizedPick.contains("over") -> {
            val isCorner = category == "corners" || normalizedPick.contains("corner") || normalizedPick.contains("korner")
            if (isCorner) stringResource(R.string.pick_over_corners, number)
            else stringResource(R.string.pick_over_goals, number)
        }
        normalizedPick.contains("alt") || normalizedPick.contains("under") -> {
            val isCorner = category == "corners" || normalizedPick.contains("corner") || normalizedPick.contains("korner")
            if (isCorner) stringResource(R.string.pick_under_corners, number)
            else stringResource(R.string.pick_under_goals, number)
        }

        // --- KARŞILIKLI GOL (BTTS) ---
        normalizedPick.contains("kgvar") || normalizedPick.contains("bttsyes") || normalizedPick.contains("yes") -> stringResource(R.string.pick_btts_yes)
        normalizedPick.contains("kgyok") || normalizedPick.contains("bttsno") || normalizedPick.contains("no") -> stringResource(R.string.pick_btts_no)
        
        // --- ÇİFTE ŞANS (DC) ---
        normalizedPick.contains("çifte") || normalizedPick.contains("doublechance") || normalizedPick.contains("1x") || normalizedPick.contains("x2") -> stringResource(R.string.pick_double_chance_x2)

        else -> pick.uppercase()
    }
}
