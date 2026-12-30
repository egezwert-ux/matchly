package com.matchly.predictions.data

object TranslationService {
    
    private val leagueTranslations = mapOf(
        "tr" to mapOf(
            "English Premier League" to "İngiltere Premier Lig",
            "Spanish La Liga" to "İspanya La Liga",
            "German Bundesliga" to "Almanya Bundesliga",
            "Italian Serie A" to "İtalya Serie A",
            "French Ligue 1" to "Fransa Ligue 1",
            "Turkish Super Lig" to "Trendyol Süper Lig",
            "UEFA Champions League" to "UEFA Şampiyonlar Ligi",
            "UEFA Europa League" to "UEFA Avrupa Ligi",
            "Netherlands Eredivisie" to "Hollanda Eredivisie",
            "Portugal Primeira Liga" to "Portekiz Premier Lig"
        ),
        "es" to mapOf(
            "English Premier League" to "Premier League",
            "Spanish La Liga" to "LaLiga",
            "German Bundesliga" to "Bundesliga",
            "Italian Serie A" to "Serie A",
            "French Ligue 1" to "Ligue 1",
            "Turkish Super Lig" to "Superliga de Turquía",
            "UEFA Champions League" to "Liga de Campeones",
            "UEFA Europa League" to "Liga Europa",
            "Netherlands Eredivisie" to "Eredivisie",
            "Portugal Primeira Liga" to "Primeira Liga"
        ),
        "fr" to mapOf(
            "English Premier League" to "Premier League",
            "Spanish La Liga" to "La Liga",
            "German Bundesliga" to "Bundesliga",
            "Italian Serie A" to "Série A",
            "French Ligue 1" to "Ligue 1",
            "Turkish Super Lig" to "Süper Lig Turque",
            "UEFA Champions League" to "Ligue des Champions",
            "UEFA Europa League" to "Ligue Europa",
            "Netherlands Eredivisie" to "Eredivisie",
            "Portugal Primeira Liga" to "Primeira Liga"
        ),
        "de" to mapOf(
            "English Premier League" to "Premier League",
            "Spanish La Liga" to "La Liga",
            "German Bundesliga" to "Bundesliga",
            "Italian Serie A" to "Serie A",
            "French Ligue 1" to "Ligue 1",
            "Turkish Super Lig" to "Süper Lig",
            "UEFA Champions League" to "Champions League",
            "UEFA Europa League" to "Europa League",
            "Netherlands Eredivisie" to "Eredivisie",
            "Portugal Primeira Liga" to "Primeira Liga"
        ),
        "it" to mapOf(
            "English Premier League" to "Premier League",
            "Spanish La Liga" to "La Liga",
            "German Bundesliga" to "Bundesliga",
            "Italian Serie A" to "Serie A",
            "French Ligue 1" to "Ligue 1",
            "Turkish Super Lig" to "Süper Lig",
            "UEFA Champions League" to "Champions League",
            "UEFA Europa League" to "Europa League",
            "Netherlands Eredivisie" to "Eredivisie",
            "Portugal Primeira Liga" to "Primeira Liga"
        ),
        "pt" to mapOf(
            "English Premier League" to "Premier League",
            "Spanish La Liga" to "La Liga",
            "German Bundesliga" to "Bundesliga",
            "Italian Serie A" to "Serie A",
            "French Ligue 1" to "Ligue 1",
            "Turkish Super Lig" to "Süper Lig Turca",
            "UEFA Champions League" to "Liga dos Campeões",
            "UEFA Europa League" to "Liga Europa",
            "Netherlands Eredivisie" to "Eredivisie",
            "Portugal Primeira Liga" to "Primeira Liga"
        ),
        "hi" to mapOf(
            "English Premier League" to "इंग्लिश प्रीमियर लीग",
            "Spanish La Liga" to "ला लीगा",
            "German Bundesliga" to "बुंडेसलिगा",
            "Italian Serie A" to "सीरी ए",
            "French Ligue 1" to "लीग 1",
            "Turkish Super Lig" to "तुर्की सुपर लिग",
            "UEFA Champions League" to "यूईएफए चैंपियंस लीग",
            "UEFA Europa League" to "यूईएफए यूरोपा लीग",
            "Netherlands Eredivisie" to "इरेडिविसी",
            "Portugal Primeira Liga" to "प्राइमीरा लीगा"
        ),
        "zh" to mapOf(
            "English Premier League" to "英超联赛",
            "Spanish La Liga" to "西甲联赛",
            "German Bundesliga" to "德甲联赛",
            "Italian Serie A" to "意甲联赛",
            "French Ligue 1" to "法甲联赛",
            "Turkish Super Lig" to "土耳其足球超级联赛",
            "UEFA Champions League" to "欧冠联赛",
            "UEFA Europa League" to "欧联杯",
            "Netherlands Eredivisie" to "荷甲联赛",
            "Portugal Primeira Liga" to "葡超联赛"
        )
    )

    private val predictionTranslations = mapOf(
        "tr" to mapOf(
            "Home Win" to "MS 1",
            "Away Win" to "MS 2",
            "Draw" to "MS X",
            "Home Win & Over 2.5" to "1 & 2.5 Üst",
            "Away Win & Over 2.5" to "2 & 2.5 Üst",
            "Home Win & Under 3.5" to "1 & 3.5 Alt",
            "Away Win & Under 3.5" to "2 & 3.5 Alt",
            "Draw & Under 2.5" to "X & 2.5 Alt",
            "Over 1.5" to "1.5 Üst",
            "Over 2.5" to "2.5 Üst",
            "Over 3.5" to "3.5 Üst",
            "Under 2.5" to "2.5 Alt",
            "Under 3.5" to "3.5 Alt",
            "Both Teams to Score" to "KG Var",
            "No Goal" to "KG Yok",
            "Yes" to "Evet",
            "No" to "Hayır",
            "pending" to "Bekliyor",
            "won" to "Kazandı",
            "lost" to "Kaybetti"
        ),
        "es" to mapOf(
            "Home Win" to "Gana Local",
            "Away Win" to "Gana Visitante",
            "Draw" to "Empate",
            "Home Win & Over 2.5" to "1 y +2.5 Goles",
            "Over 2.5" to "Más de 2.5",
            "Under 2.5" to "Menos de 2.5",
            "Both Teams to Score" to "Ambos marcan",
            "Yes" to "Sí",
            "No" to "No"
        ),
        "de" to mapOf(
            "Home Win" to "Heimsieg",
            "Away Win" to "Auswärtssieg",
            "Draw" to "Unentschieden",
            "Home Win & Over 2.5" to "Heimsieg & Über 2.5",
            "Over 2.5" to "Über 2.5",
            "Under 2.5" to "Unter 2.5",
            "Both Teams to Score" to "Beide treffen",
            "Yes" to "Ja",
            "No" to "Nein"
        ),
        "fr" to mapOf(
            "Home Win" to "Victoire Domicile",
            "Away Win" to "Victoire Extérieur",
            "Draw" to "Match Nul",
            "Over 2.5" to "Plus de 2.5",
            "Under 2.5" to "Moins de 2.5",
            "Both Teams to Score" to "Les deux marquent",
            "Yes" to "Oui",
            "No" to "Non"
        )
    )

    fun translateLeague(league: String, langCode: String): String {
        return leagueTranslations[langCode.lowercase()]?.get(league) ?: league
    }

    fun translatePrediction(value: String, langCode: String): String {
        return predictionTranslations[langCode.lowercase()]?.get(value) ?: value
    }
}
