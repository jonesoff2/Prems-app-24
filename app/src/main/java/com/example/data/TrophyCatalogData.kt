package com.example.data

import com.example.ui.i18n.AppLanguage

data class LocalizedTrophyEntry(
    val def: TrophyDefinition,
    val titleEn: String,
    val descEn: String,
    val titleFi: String,
    val descFi: String
)

data class SeasonalEventDefinition(
    val id: String,
    val monthDayPairs: Set<Pair<Int, Int>>, // (Calendar.MONTH 1-based 1..12, dayOfMonth 1..31)
    val bonusPoints: Long,
    val titleFr: String,
    val descFr: String,
    val titleEn: String,
    val descEn: String,
    val titleFi: String,
    val descFi: String
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.FR -> titleFr
        AppLanguage.EN -> titleEn
        AppLanguage.FI -> titleFi
    }

    fun localizedDesc(language: AppLanguage): String = when (language) {
        AppLanguage.FR -> descFr
        AppLanguage.EN -> descEn
        AppLanguage.FI -> descFi
    }
}

object TrophyCatalogData {
    val entries: List<LocalizedTrophyEntry> = buildList {
        fun addEntry(
            id: String,
            tier: TrophyTier,
            iconKey: String,
            target: Int,
            titleFr: String,
            descFr: String,
            titleEn: String,
            descEn: String,
            titleFi: String,
            descFi: String
        ) {
            add(
                LocalizedTrophyEntry(
                    def = TrophyDefinition(id, titleFr, descFr, tier, iconKey, target),
                    titleEn = titleEn,
                    descEn = descEn,
                    titleFi = titleFi,
                    descFi = descFi
                )
            )
        }

        // 1. Captures milestones (35)
        val captureMilestones = listOf(
            Triple("first_moon", 1, TrophyTier.BRONZE) to Triple("Première Lune", "First Moon", "Ensimmäinen Kuu"),
            Triple("captures_2", 2, TrophyTier.BRONZE) to Triple("Double Éclat", "Double Shine", "Kaksoisloisto"),
            Triple("captures_3", 3, TrophyTier.BRONZE) to Triple("Trilogie Sélène", "Lunar Trilogy", "Kuutrilogia"),
            Triple("captures_4", 4, TrophyTier.BRONZE) to Triple("Quatre Quartiers", "Four Quarters", "Neljä Neljännestä"),
            Triple("captures_5", 5, TrophyTier.BRONZE) to Triple("Cinq Nuits", "Five Nights", "Viisi Yötä"),
            Triple("captures_6", 6, TrophyTier.BRONZE) to Triple("Six Étoiles", "Six Stars", "Kuusi Tähteä"),
            Triple("captures_7", 7, TrophyTier.BRONZE) to Triple("Semaine Céleste", "Celestial Week", "Taivaallinen Viikko"),
            Triple("captures_8", 8, TrophyTier.BRONZE) to Triple("Octave Nocturne", "Night Octave", "Yön Oktaavi"),
            Triple("captures_10", 10, TrophyTier.SILVER) to Triple("Astronome Confirmé", "Skilled Astronomer", "Taitava Tähtitieteilijä"),
            Triple("captures_12", 12, TrophyTier.SILVER) to Triple("Douze Cycles", "Twelve Cycles", "Kaksitoista Kiertoa"),
            Triple("captures_15", 15, TrophyTier.SILVER) to Triple("Veilleur d'Argent", "Silver Watcher", "Hopeavahti"),
            Triple("captures_18", 18, TrophyTier.SILVER) to Triple("Dix-Huit Lunes", "Eighteen Moons", "Kahdeksantoista Kuuta"),
            Triple("captures_20", 20, TrophyTier.SILVER) to Triple("Vingt Lunes", "Twenty Moons", "Kaksikymmentä Kuuta"),
            Triple("captures_25", 25, TrophyTier.SILVER) to Triple("Quart de Siècle", "Quarter Century", "Neljännesvuosisata"),
            Triple("captures_30", 30, TrophyTier.GOLD) to Triple("Cycle Complet", "Full Cycle", "Täysi Kierto"),
            Triple("captures_35", 35, TrophyTier.GOLD) to Triple("Trente-Cinq Astres", "Thirty-Five Moons", "Kolmekymmentäviisi Kuuta"),
            Triple("captures_40", 40, TrophyTier.GOLD) to Triple("Observateur Assidu", "Devoted Observer", "Omistautunut Tarkkailija"),
            Triple("captures_45", 45, TrophyTier.GOLD) to Triple("Quarante-Cinq Nuits", "Forty-Five Nights", "Neljäkymmentäviisi Yötä"),
            Triple("captures_50", 50, TrophyTier.GOLD) to Triple("Cinquantaine Or", "Golden Fifty", "Kultainen Viisikymmentä"),
            Triple("captures_60", 60, TrophyTier.GOLD) to Triple("Deux Saisons", "Two Seasons", "Kaksi Kertaa Kolmekymmentä"),
            Triple("captures_65", 65, TrophyTier.GOLD) to Triple("Atlas Sélène", "Lunar Atlas", "Kuukartasto"),
            Triple("captures_75", 75, TrophyTier.GOLD) to Triple("Maître du Ciel", "Master of the Sky", "Taivaan Mestari"),
            Triple("captures_80", 80, TrophyTier.GOLD) to Triple("Quatre-Vingt Rayons", "Eighty Moonbeams", "Kahdeksankymmentä Kuunsädettä"),
            Triple("captures_90", 90, TrophyTier.GOLD) to Triple("Trimestre Lunaire", "Lunar Quarter", "Kuukolmannes"),
            Triple("captures_100", 100, TrophyTier.COSMIC) to Triple("Centurion Sélène", "Lunar Centurion", "Sadankunnan Kuu"),
            Triple("captures_110", 110, TrophyTier.COSMIC) to Triple("Archiviste Nocturne", "Night Archivist", "Yöarkistonhoitaja"),
            Triple("captures_125", 125, TrophyTier.COSMIC) to Triple("Sentinelle Éternelle", "Eternal Sentinel", "Ikuinen Vartija"),
            Triple("captures_140", 140, TrophyTier.COSMIC) to Triple("Souverain des Cieux", "Sky Sovereign", "Taivaan Valtias"),
            Triple("captures_150", 150, TrophyTier.COSMIC) to Triple("Astrophotographe", "Astrophotographer", "Tähtivalokuvaaja"),
            Triple("captures_175", 175, TrophyTier.COSMIC) to Triple("Veilleur Galactique", "Galactic Watcher", "Galaktinen Vahti"),
            Triple("captures_200", 200, TrophyTier.COSMIC) to Triple("Deux Cents Astres", "Two Hundred Moons", "Kaksisataa Kuuta"),
            Triple("captures_250", 250, TrophyTier.COSMIC) to Triple("Quart de Millier", "Quarter Thousand", "Neljännestuhannen Kuu"),
            Triple("captures_300", 300, TrophyTier.COSMIC) to Triple("Trois Cents Lunes", "Three Hundred Moons", "Kolmesataa Kuuta"),
            Triple("captures_365", 365, TrophyTier.COSMIC) to Triple("Légende Annuelle", "Annual Legend", "Vuoden Legenda"),
            Triple("captures_500", 500, TrophyTier.COSMIC) to Triple("Cinq Cents Lunes", "Five Hundred Moons", "Viisisataa Kuuta")
        )
        captureMilestones.forEach { (meta, names) ->
            val (id, target, tier) = meta
            val (fr, en, fi) = names
            addEntry(
                id = id, tier = tier, iconKey = if (target >= 100) "stars" else if (target >= 30) "telescope" else "moon", target = target,
                titleFr = fr, descFr = "Valider $target photo${if (target > 1) "s" else ""} authentique${if (target > 1) "s" else ""} de la Lune.",
                titleEn = en, descEn = "Validate $target authentic Moon photo${if (target > 1) "s" else ""}.",
                titleFi = fi, descFi = "Vahvista $target aito${if (target > 1) "a kuukuvaa" else " kuukuva"}."
            )
        }

        // 2. #1 Prems Victories (25)
        val winMilestones = listOf(
            Triple("prems_winner", 1, TrophyTier.GOLD) to Triple("Vrai Prems", "True Prems", "Aito Prems"),
            Triple("wins_2", 2, TrophyTier.GOLD) to Triple("Double Prems", "Double Prems", "Tupla-Prems"),
            Triple("wins_3", 3, TrophyTier.GOLD) to Triple("Triplé Mondial", "World Hat-Trick", "Maailman Hattutemppu"),
            Triple("wins_4", 4, TrophyTier.GOLD) to Triple("Quatre Couronnes", "Four Crowns", "Neljä Kruunua"),
            Triple("wins_5", 5, TrophyTier.GOLD) to Triple("Cinq Couronnes", "Five Crowns", "Viisi Kruunua"),
            Triple("wins_6", 6, TrophyTier.GOLD) to Triple("Six Fois Prems", "Six Times Prems", "Kuusinkertainen Prems"),
            Triple("wins_7", 7, TrophyTier.GOLD) to Triple("Roi de la Semaine", "King of the Week", "Viikon Kuningas"),
            Triple("wins_8", 8, TrophyTier.GOLD) to Triple("Huit Sceptres", "Eight Scepters", "Kahdeksan Valtikkaa"),
            Triple("wins_10", 10, TrophyTier.COSMIC) to Triple("Dix Fois Prems", "Ten Times Prems", "Kymmenkertainen Prems"),
            Triple("wins_12", 12, TrophyTier.COSMIC) to Triple("Douze Victoires", "Twelve Wins", "Kaksitoista Voittoa"),
            Triple("wins_15", 15, TrophyTier.COSMIC) to Triple("Éclair d'Or", "Golden Flash", "Kultainen Salama"),
            Triple("wins_18", 18, TrophyTier.COSMIC) to Triple("Maître du Chrono", "Chrono Master", "Ajan Mestari"),
            Triple("wins_20", 20, TrophyTier.COSMIC) to Triple("Champion Sélène", "Lunar Champion", "Kuun Mestari"),
            Triple("wins_25", 25, TrophyTier.COSMIC) to Triple("Vitesse Lumière", "Light Speed", "Valonnopeus"),
            Triple("wins_30", 30, TrophyTier.COSMIC) to Triple("Monarque du Mois", "Monarch of the Month", "Kuukauden Hallitsija"),
            Triple("wins_35", 35, TrophyTier.COSMIC) to Triple("Trente-Cinq Prems", "Thirty-Five Prems", "Kolmekymmentäviisi Prems"),
            Triple("wins_40", 40, TrophyTier.COSMIC) to Triple("Seigneur de Minuit", "Lord of Midnight", "Keskiyön Valtias"),
            Triple("wins_45", 45, TrophyTier.COSMIC) to Triple("Flèche d'Argent", "Silver Arrow", "Hopeanuoli"),
            Triple("wins_50", 50, TrophyTier.COSMIC) to Triple("Demi-Centenaire #1", "Fifty #1 Wins", "Viisikymmentä #1-voittoa"),
            Triple("wins_60", 60, TrophyTier.COSMIC) to Triple("Impérial", "Imperial", "Keisarillinen"),
            Triple("wins_70", 70, TrophyTier.COSMIC) to Triple("Soixante-Dix Couronnes", "Seventy Crowns", "Seitsemänkymmentä Kruunua"),
            Triple("wins_75", 75, TrophyTier.COSMIC) to Triple("Grand Maître Prems", "Grandmaster Prems", "Suurmestari Prems"),
            Triple("wins_85", 85, TrophyTier.COSMIC) to Triple("Souverain Absolu", "Supreme Sovereign", "Ylin Valtias"),
            Triple("wins_100", 100, TrophyTier.COSMIC) to Triple("Dieu de la Lune", "Lunar Deity", "Kuujumala"),
            Triple("wins_125", 125, TrophyTier.COSMIC) to Triple("Légende Éternelle #1", "Eternal #1 Legend", "Ikuinen #1-legenda")
        )
        winMilestones.forEach { (meta, names) ->
            val (id, target, tier) = meta
            val (fr, en, fi) = names
            addEntry(
                id = id, tier = tier, iconKey = "crown", target = target,
                titleFr = fr, descFr = "Décrocher $target victoire${if (target > 1) "s" else ""} #1 Prems mondiale.",
                titleEn = en, descEn = "Claim $target #1 worldwide Prems victory${if (target > 1) "ies" else ""}.",
                titleFi = fi, descFi = "Saavuta $target #1 Prems-voitto${if (target > 1) "a" else ""}."
            )
        }

        // 3. Daily Rank / Podiums (10)
        addEntry("rank_top100", TrophyTier.BRONZE, "medal", 1, "Top 100 Mondial", "Finir dans le Top 100 d'une journée.", "World Top 100", "Finish in the daily Top 100.", "Maailman Top 100", "Sijoitu päivän Top 100:aan.")
        addEntry("rank_top75", TrophyTier.BRONZE, "medal", 1, "Top 75 Mondial", "Finir dans le Top 75 d'une journée.", "World Top 75", "Finish in the daily Top 75.", "Maailman Top 75", "Sijoitu päivän Top 75:een.")
        addEntry("rank_top50", TrophyTier.BRONZE, "medal", 1, "Top 50 Mondial", "Finir dans le Top 50 d'une journée.", "World Top 50", "Finish in the daily Top 50.", "Maailman Top 50", "Sijoitu päivän Top 50:een.")
        addEntry("rank_top25", TrophyTier.BRONZE, "medal", 1, "Top 25 Mondial", "Finir dans le Top 25 d'une journée.", "World Top 25", "Finish in the daily Top 25.", "Maailman Top 25", "Sijoitu päivän Top 25:een.")
        addEntry("rank_top15", TrophyTier.SILVER, "medal", 1, "Top 15 Mondial", "Finir dans le Top 15 d'une course.", "World Top 15", "Finish in the daily Top 15.", "Maailman Top 15", "Sijoitu päivän Top 15:een.")
        addEntry("rank_top10", TrophyTier.SILVER, "medal", 1, "Top 10 Quotidien", "Entrer dans le Top 10 d'une course.", "Daily Top 10", "Enter the daily Top 10.", "Päivän Top 10", "Pääse päivän Top 10:een.")
        addEntry("rank_top5", TrophyTier.SILVER, "medal", 1, "Top 5 Élite", "Atteindre le Top 5 d'une course.", "Elite Top 5", "Reach the daily Top 5.", "Eliitti Top 5", "Saavuta päivän Top 5.")
        addEntry("rank_top4", TrophyTier.SILVER, "medal", 1, "Pied du Podium", "Terminer dans le Top 4 d'une course.", "Top 4 Contender", "Finish in the daily Top 4.", "Top 4 Haastaja", "Sijoitu päivän Top 4:ään.")
        addEntry("podium_top3", TrophyTier.SILVER, "medal", 1, "Sur le Podium", "Terminer dans le Top 3 d'une course quotidienne.", "On the Podium", "Finish in the Top 3 of a daily race.", "Palkintopallilla", "Sijoitu päivän kisan Top 3:een.")
        addEntry("rank_runner_up", TrophyTier.GOLD, "medal", 1, "Dauphin d'Argent", "Terminer 1er ou 2e d'une course quotidienne.", "Silver Runner-Up", "Finish #1 or #2 in a daily race.", "Hopeahaastaja", "Sijoitu päivän kisassa #1 tai #2.")

        // 4. Consecutive Streaks (24)
        val streakMilestones = listOf(
            Triple("streak_2", 2, TrophyTier.BRONZE) to Triple("Deux Soirs de Suite", "Two Nights Straight", "Kaksi Yötä Putkeen"),
            Triple("streak_3", 3, TrophyTier.BRONZE) to Triple("Chasseur Assidu", "Dedicated Hunter", "Ahkera Metsästäjä"),
            Triple("streak_4", 4, TrophyTier.BRONZE) to Triple("Quatuor Nocturne", "Night Quartet", "Yökvartetti"),
            Triple("streak_5", 5, TrophyTier.SILVER) to Triple("Premier Bonus Série", "First Streak Bonus", "Ensimmäinen Putkibonus"),
            Triple("streak_6", 6, TrophyTier.SILVER) to Triple("Six Nuits Fidèles", "Six Faithful Nights", "Kuusi Yötä Putkeen"),
            Triple("streak_7", 7, TrophyTier.GOLD) to Triple("Gardien de la Nuit", "Night Guardian", "Yön Vartija"),
            Triple("streak_8", 8, TrophyTier.GOLD) to Triple("Huit Soirs Clairs", "Eight Clear Nights", "Kahdeksan Kirkasta Yötä"),
            Triple("streak_9", 9, TrophyTier.GOLD) to Triple("Neuf Nuits Sélènes", "Nine Lunar Nights", "Yhdeksän Kuuyötä"),
            Triple("streak_10", 10, TrophyTier.GOLD) to Triple("Flamme Décennale", "Ten-Day Flame", "Kymmenen Päivän Liekki"),
            Triple("streak_12", 12, TrophyTier.GOLD) to Triple("Douze Nuits", "Twelve Nights", "Kaksitoista Yötä"),
            Triple("streak_14", 14, TrophyTier.GOLD) to Triple("Quinzaine Étoilée", "Starry Fortnight", "Kahden Viikon Putki"),
            Triple("streak_16", 16, TrophyTier.GOLD) to Triple("Seize Rayons", "Sixteen Rays", "Kuusitoista Sädettä"),
            Triple("streak_21", 21, TrophyTier.GOLD) to Triple("Trois Semaines", "Three Weeks", "Kolme Viikkoa"),
            Triple("streak_25", 25, TrophyTier.GOLD) to Triple("Vingt-Cinq Soirs", "Twenty-Five Evenings", "Kaksikymmentäviisi Iltaa"),
            Triple("streak_30", 30, TrophyTier.COSMIC) to Triple("Mois Ininterrompu", "Unbroken Month", "Katkeamaton Kuukausi"),
            Triple("streak_35", 35, TrophyTier.COSMIC) to Triple("Cinq Semaines", "Five Weeks Straight", "Viisi Viikkoa Putkeen"),
            Triple("streak_45", 45, TrophyTier.COSMIC) to Triple("Persévérance Cosmique", "Cosmic Perseverance", "Kosminen Sisu"),
            Triple("streak_50", 50, TrophyTier.COSMIC) to Triple("Cinquante Veillées", "Fifty Vigils", "Viisikymmentä Valvomista"),
            Triple("streak_60", 60, TrophyTier.COSMIC) to Triple("Soixante Soleils", "Sixty Nights", "Kuusikymmentä Yötä"),
            Triple("streak_75", 75, TrophyTier.COSMIC) to Triple("Flamme de Titane", "Titanium Flame", "Titaaniliekki"),
            Triple("streak_90", 90, TrophyTier.COSMIC) to Triple("Gardien des Saisons", "Season Keeper", "Vuodenajan Vartija"),
            Triple("streak_120", 120, TrophyTier.COSMIC) to Triple("Quatre Mois", "Four Full Months", "Neljä Kuukautta"),
            Triple("streak_180", 180, TrophyTier.COSMIC) to Triple("Demi-Année Sélène", "Half-Year Streak", "Puolen Vuoden Putki"),
            Triple("streak_365", 365, TrophyTier.COSMIC) to Triple("Orbite Complète", "Full Orbit", "Täysi Kiertorata")
        )
        streakMilestones.forEach { (meta, names) ->
            val (id, target, tier) = meta
            val (fr, en, fi) = names
            addEntry(
                id = id, tier = tier, iconKey = "flame", target = target,
                titleFr = fr, descFr = "Maintenir une série de $target jours consécutifs.",
                titleEn = en, descEn = "Maintain a $target-day consecutive capture streak.",
                titleFi = fi, descFi = "Pidä $target päivän kuvausputki."
            )
        }

        // 5. Photo Clarity / Sharpness (18)
        val clarityMilestones = listOf(
            Triple("clarity_40", 40, TrophyTier.BRONZE) to Triple("Premier Regard", "First Glimpse", "Ensisilmäys"),
            Triple("clarity_50", 50, TrophyTier.BRONZE) to Triple("Mise au Point", "In Focus", "Tarkennus"),
            Triple("clarity_55", 55, TrophyTier.BRONZE) to Triple("Croquis Lunaire", "Lunar Sketch", "Kuuluonnos"),
            Triple("clarity_60", 60, TrophyTier.BRONZE) to Triple("Contour Net", "Clear Outline", "Selkeä Ääriviiva"),
            Triple("clarity_65", 65, TrophyTier.BRONZE) to Triple("Lumière Douce", "Soft Light", "Pehmeä Valo"),
            Triple("clarity_70", 70, TrophyTier.BRONZE) to Triple("Vue Perçante", "Keen Sight", "Tarkka Katse"),
            Triple("clarity_75", 75, TrophyTier.SILVER) to Triple("Ciel Dégagé", "Clear Sky", "Kirkas Taivas"),
            Triple("clarity_78", 78, TrophyTier.SILVER) to Triple("Objectif Calibré", "Calibrated Lens", "Kalibroitu Linssi"),
            Triple("clarity_80", 80, TrophyTier.SILVER) to Triple("Optique Précise", "Sharp Optics", "Tarkka Optiikka"),
            Triple("clarity_82", 82, TrophyTier.SILVER) to Triple("Cratères Visibles", "Visible Craters", "Näkyvät Kraatterit"),
            Triple("clarity_85", 85, TrophyTier.SILVER) to Triple("Lentille d'Argent", "Silver Lens", "Hopealinssi"),
            Triple("clarity_88", 88, TrophyTier.GOLD) to Triple("Zénith Pur", "Pure Zenith", "Puhdas Zeniitti"),
            Triple("crystal_shot", 90, TrophyTier.GOLD) to Triple("Clarté Cristalline", "Crystal Clarity", "Kristallinkirkas"),
            Triple("clarity_92", 92, TrophyTier.GOLD) to Triple("Miroir Sélène", "Lunar Mirror", "Kuupeili"),
            Triple("clarity_95", 95, TrophyTier.GOLD) to Triple("Qualité Observatoire", "Observatory Grade", "Observatoriotaso"),
            Triple("clarity_97", 97, TrophyTier.COSMIC) to Triple("Précision Laser", "Laser Precision", "Lasertarkkuus"),
            Triple("clarity_98", 98, TrophyTier.COSMIC) to Triple("Ultra Haute Définition", "Ultra Sharp", "Huipputerävä"),
            Triple("clarity_100", 100, TrophyTier.COSMIC) to Triple("Perfection 100/100", "100/100 Perfection", "Täydellinen 100/100")
        )
        clarityMilestones.forEach { (meta, names) ->
            val (id, target, tier) = meta
            val (fr, en, fi) = names
            addEntry(
                id = id, tier = tier, iconKey = "spark", target = target,
                titleFr = fr, descFr = "Obtenir une netteté d'au moins $target/100.",
                titleEn = en, descEn = "Achieve a clarity score of $target/100 or higher.",
                titleFi = fi, descFi = "Saavuta vähintään $target/100 terävyys."
            )
        }

        // 6. All-Time Ranking Points (28)
        val pointMilestones = listOf(
            Triple("points_100", 100, TrophyTier.BRONZE) to Triple("Cent Premiers Pas", "First Hundred", "Ensimmäinen Sata"),
            Triple("points_150", 150, TrophyTier.BRONZE) to Triple("Cent Cinquante", "One Fifty", "Sata Viisikymmentä"),
            Triple("points_250", 250, TrophyTier.BRONZE) to Triple("Quart de Mille", "Quarter K", "Neljännestuhat"),
            Triple("points_350", 350, TrophyTier.BRONZE) to Triple("Trois Cent Cinquante", "Three Fifty", "Kolmesataaviisikymmentä"),
            Triple("points_500", 500, TrophyTier.SILVER) to Triple("Cinq Cents Étoiles", "Five Hundred Stars", "Viisisataa Tähteä"),
            Triple("points_600", 600, TrophyTier.SILVER) to Triple("Six Cents Feux", "Six Hundred Lights", "Kuusisataa Valoa"),
            Triple("points_750", 750, TrophyTier.SILVER) to Triple("Ascension Sélène", "Lunar Climb", "Kuunnousu"),
            Triple("month_legend", 1000, TrophyTier.GOLD) to Triple("Légende Stellaire", "Stellar Legend", "Tähtilegenda"),
            Triple("points_1200", 1200, TrophyTier.GOLD) to Triple("Douze Cents", "Twelve Hundred", "Tuhatkaksisataa"),
            Triple("points_1500", 1500, TrophyTier.GOLD) to Triple("Mille Cinq Cents", "Fifteen Hundred", "Tuhatviisisataa"),
            Triple("points_2000", 2000, TrophyTier.GOLD) to Triple("Deux Mille Astres", "Two Thousand", "Kaksituhatta"),
            Triple("points_2500", 2500, TrophyTier.GOLD) to Triple("Pilier Galactique", "Galactic Pillar", "Galaktinen Pilari"),
            Triple("points_3000", 3000, TrophyTier.GOLD) to Triple("Trois Mille Soleils", "Three Thousand", "Kolmetuhatta"),
            Triple("points_4000", 4000, TrophyTier.GOLD) to Triple("Quatre Mille Feux", "Four Thousand", "Neljätuhatta"),
            Triple("points_5000", 5000, TrophyTier.COSMIC) to Triple("Comète d'Or", "Golden Comet", "Kultainen Komeetta"),
            Triple("points_6000", 6000, TrophyTier.COSMIC) to Triple("Six Mille Éclats", "Six Thousand", "Kuusituhatta"),
            Triple("points_7500", 7500, TrophyTier.COSMIC) to Triple("Nébuleuse Vivante", "Living Nebula", "Elävä Sumu"),
            Triple("points_8500", 8500, TrophyTier.COSMIC) to Triple("Huit Mille Cinq Cents", "Eight Five Hundred", "Kahdeksantuhatta"),
            Triple("points_10000", 10000, TrophyTier.COSMIC) to Triple("Dix Mille Soleils", "Ten Thousand", "Kymmenentuhatta"),
            Triple("points_12500", 12500, TrophyTier.COSMIC) to Triple("Constellation Majeure", "Major Constellation", "Suuri Tähtikuvio"),
            Triple("points_15000", 15000, TrophyTier.COSMIC) to Triple("Supernova", "Supernova", "Supernova"),
            Triple("points_20000", 20000, TrophyTier.COSMIC) to Triple("Vingt Mille Lieues", "Twenty Thousand", "Kaksikymmentätuhatta"),
            Triple("points_25000", 25000, TrophyTier.COSMIC) to Triple("Voie Lactée", "Milky Way", "Linnunrata"),
            Triple("points_35000", 35000, TrophyTier.COSMIC) to Triple("Pulsar Royal", "Royal Pulsar", "Kuninkaallinen Pulsari"),
            Triple("points_50000", 50000, TrophyTier.COSMIC) to Triple("Cinquante Mille", "Fifty Thousand", "Viisikymmentätuhatta"),
            Triple("points_75000", 75000, TrophyTier.COSMIC) to Triple("Titan Sidéral", "Sidereal Titan", "Tähtitaivaan Titaani"),
            Triple("points_100000", 100000, TrophyTier.COSMIC) to Triple("Infini Lunaire", "Lunar Infinity", "Kuun Äärettömyys"),
            Triple("points_150000", 150000, TrophyTier.COSMIC) to Triple("Cosmos Absolu", "Absolute Cosmos", "Absoluuttinen Kosmos")
        )
        pointMilestones.forEach { (meta, names) ->
            val (id, target, tier) = meta
            val (fr, en, fi) = names
            addEntry(
                id = id, tier = tier, iconKey = "trophy", target = target,
                titleFr = fr, descFr = "Cumuler $target points au classement général.",
                titleEn = en, descEn = "Reach $target points in the global ranking.",
                titleFi = fi, descFi = "Kerää $target pistettä kokonaisrankingissa."
            )
        }

        // 7. Lunar Points Held (14)
        val lunarMilestones = listOf(
            Triple("lunar_1", 1, TrophyTier.BRONZE) to Triple("Premier Éclat Lunaire", "First Lunar Shard", "Ensimmäinen Kuusiru"),
            Triple("lunar_3", 3, TrophyTier.BRONZE) to Triple("Trio Sélène", "Lunar Trio", "Kuutrio"),
            Triple("lunar_5", 5, TrophyTier.BRONZE) to Triple("Poignée d'Argent", "Silver Handful", "Kourallinen Hopeaa"),
            Triple("lunar_10", 10, TrophyTier.SILVER) to Triple("Bourse Sélène", "Lunar Pouch", "Kuukukkaro"),
            Triple("lunar_15", 15, TrophyTier.SILVER) to Triple("Quinze Écus", "Fifteen Shards", "Viisitoista Sirua"),
            Triple("lunar_25", 25, TrophyTier.SILVER) to Triple("Réserve Astrale", "Astral Stash", "Tähtivarasto"),
            Triple("lunar_35", 35, TrophyTier.SILVER) to Triple("Trente-Cinq Éclats", "Thirty-Five Shards", "Kolmekymmentäviisi Sirua"),
            Triple("lunar_50", 50, TrophyTier.GOLD) to Triple("Coffre d'Éclipses", "Eclipse Vault", "Pimennysholvi"),
            Triple("lunar_75", 75, TrophyTier.GOLD) to Triple("Soixante-Quinze Lunes", "Seventy-Five Shards", "Seitsemänkymmentäviisi Sirua"),
            Triple("lunar_100", 100, TrophyTier.GOLD) to Triple("Banquier Lunaire", "Lunar Banker", "Kuupankkiiri"),
            Triple("lunar_150", 150, TrophyTier.GOLD) to Triple("Trésorier Nocturne", "Night Treasurer", "Yörahanvartija"),
            Triple("lunar_250", 250, TrophyTier.COSMIC) to Triple("Trésor de Crète", "Crater Treasure", "Kraatteriaarre"),
            Triple("lunar_500", 500, TrophyTier.COSMIC) to Triple("Empereur Lunaire", "Lunar Emperor", "Kuukeisari"),
            Triple("lunar_1000", 1000, TrophyTier.COSMIC) to Triple("Milliardaire Sélène", "Lunar Tycoon", "Kuumiljonääri")
        )
        lunarMilestones.forEach { (meta, names) ->
            val (id, target, tier) = meta
            val (fr, en, fi) = names
            addEntry(
                id = id, tier = tier, iconKey = "moon", target = target,
                titleFr = fr, descFr = "Posséder $target point${if (target > 1) "s" else ""} lunaire${if (target > 1) "s" else ""}.",
                titleEn = en, descEn = "Hold $target lunar point${if (target > 1) "s" else ""}.",
                titleFi = fi, descFi = "Omista $target kuupiste${if (target > 1) "ttä" else ""}."
            )
        }

        // 8. Time-of-Day Windows & Exact Hours UTC+1 (8 + 12 = 20)
        addEntry("hour_midnight", TrophyTier.GOLD, "alarm", 1, "Minuit Pile", "Capturer la Lune entre 00h00 et 00h59 UTC+1.", "Strike of Midnight", "Capture the Moon between 00:00 and 00:59 UTC+1.", "Tasan Keskiyöllä", "Kuvaa Kuu klo 00:00–00:59 UTC+1.")
        addEntry("hour_night_owl", TrophyTier.SILVER, "alarm", 1, "Chouette Nocturne", "Capturer la Lune entre 01h00 et 02h59 UTC+1.", "Night Owl", "Capture the Moon between 01:00 and 02:59 UTC+1.", "Yöpöllö", "Kuvaa Kuu klo 01:00–02:59 UTC+1.")
        addEntry("hour_deep_night", TrophyTier.SILVER, "alarm", 1, "Nuit Profonde", "Capturer la Lune entre 03h00 et 05h59 UTC+1.", "Deep Night", "Capture the Moon between 03:00 and 05:59 UTC+1.", "Syvä Yö", "Kuvaa Kuu klo 03:00–05:59 UTC+1.")
        addEntry("early_bird", TrophyTier.SILVER, "alarm", 1, "Lève-Tôt Lunaire", "Photographier la Lune entre 00h et 06h UTC+1.", "Lunar Early Bird", "Snap the Moon between 00:00 and 06:00 UTC+1.", "Varhainen Kuulintu", "Kuvaa Kuu klo 00:00–06:00 UTC+1.")
        addEntry("hour_dawn", TrophyTier.BRONZE, "alarm", 1, "Aube Bleue", "Capturer la Lune entre 06h00 et 08h59 UTC+1.", "Blue Dawn", "Capture the Moon between 06:00 and 08:59 UTC+1.", "Sininen Aamunkoitto", "Kuvaa Kuu klo 06:00–08:59 UTC+1.")
        addEntry("hour_daylight", TrophyTier.GOLD, "alarm", 1, "Lune de Midi", "Capturer la Lune en plein jour (09h–15h UTC+1).", "Daylight Moon", "Capture the Moon in daylight (09:00–15:59 UTC+1).", "Päiväkuu", "Kuvaa Kuu päivänvalossa (09:00–15:59 UTC+1).")
        addEntry("hour_dusk", TrophyTier.BRONZE, "alarm", 1, "Crépuscule Doré", "Capturer la Lune entre 16h00 et 19h59 UTC+1.", "Golden Dusk", "Capture the Moon between 16:00 and 19:59 UTC+1.", "Kultainen Hämärä", "Kuvaa Kuu klo 16:00–19:59 UTC+1.")
        addEntry("hour_evening", TrophyTier.BRONZE, "alarm", 1, "Soirée Étoilée", "Capturer la Lune entre 20h00 et 23h59 UTC+1.", "Starry Evening", "Capture the Moon between 20:00 and 23:59 UTC+1.", "Tähti-ilta", "Kuvaa Kuu klo 20:00–23:59 UTC+1.")

        val exactHours = listOf(
            Triple("exact_hour_01", 1, TrophyTier.SILVER) to Triple("1h du Matin", "1 AM Hunter", "Klo 01 Metsästäjä"),
            Triple("exact_hour_02", 2, TrophyTier.SILVER) to Triple("2h du Matin", "2 AM Hunter", "Klo 02 Metsästäjä"),
            Triple("exact_hour_04", 4, TrophyTier.SILVER) to Triple("4h du Matin", "4 AM Hunter", "Klo 04 Metsästäjä"),
            Triple("exact_hour_05", 5, TrophyTier.SILVER) to Triple("5h de l'Aube", "5 AM Dawn", "Klo 05 Aamuhämärä"),
            Triple("exact_hour_07", 7, TrophyTier.BRONZE) to Triple("7h du Matin", "7 AM Horizon", "Klo 07 Aamu"),
            Triple("exact_hour_12", 12, TrophyTier.GOLD) to Triple("Zénith 12h", "High Noon Moon", "Keskipäivän Kuu 12h"),
            Triple("exact_hour_18", 18, TrophyTier.BRONZE) to Triple("18h Crépuscule", "6 PM Dusk", "Klo 18 Ilta"),
            Triple("exact_hour_19", 19, TrophyTier.BRONZE) to Triple("19h Horizon", "7 PM Horizon", "Klo 19 Horisontti"),
            Triple("exact_hour_20", 20, TrophyTier.BRONZE) to Triple("20h Stellaire", "8 PM Starlight", "Klo 20 Tähtivalo"),
            Triple("exact_hour_21", 21, TrophyTier.BRONZE) to Triple("21h Rappel", "9 PM Reminder", "Klo 21 Muistutus"),
            Triple("exact_hour_22", 22, TrophyTier.BRONZE) to Triple("22h Nocturne", "10 PM Nocturne", "Klo 22 Yö"),
            Triple("exact_hour_23", 23, TrophyTier.SILVER) to Triple("Dernière Heure", "11 PM Last Hour", "Klo 23 Viime Tunti")
        )
        exactHours.forEach { (meta, names) ->
            val (id, hr, tier) = meta
            val (fr, en, fi) = names
            val hh = hr.toString().padStart(2, '0')
            addEntry(
                id = id, tier = tier, iconKey = "alarm", target = 1,
                titleFr = fr, descFr = "Capturer la Lune dans la tranche ${hh}h00–${hh}h59 UTC+1.",
                titleEn = en, descEn = "Capture the Moon during ${hh}:00–${hh}:59 UTC+1.",
                titleFi = fi, descFi = "Kuvaa Kuu klo ${hh}:00–${hh}:59 UTC+1."
            )
        }

        // 9. Moon Phases (8)
        addEntry("phase_new_moon", TrophyTier.GOLD, "moon", 1, "Ombre Nouvelle", "Valider une photo en Nouvelle lune.", "New Moon Shadow", "Validate a shot during the New Moon.", "Uudenkuun Varjo", "Vahvista kuva uudenkuun aikana.")
        addEntry("phase_waxing_crescent", TrophyTier.BRONZE, "moon", 1, "Premier Croissant", "Valider une photo au Premier croissant.", "Waxing Crescent", "Validate a shot during the Waxing Crescent.", "Kasvava Sirppi", "Vahvista kuva kasvavan sirpin aikana.")
        addEntry("phase_first_quarter", TrophyTier.SILVER, "moon", 1, "Premier Quartier", "Valider une photo au Premier quartier.", "First Quarter", "Validate a shot during the First Quarter.", "Ensimmäinen Neljännes", "Vahvista kuva ensimmäisen neljänneksen aikana.")
        addEntry("phase_waxing_gibbous", TrophyTier.SILVER, "moon", 1, "Gibbeuse Croissante", "Valider une photo en Gibbeuse croissante.", "Waxing Gibbous", "Validate a shot during the Waxing Gibbous.", "Kasvava Kuperakuu", "Vahvista kuva kasvavan kuperakuun aikana.")
        addEntry("phase_full_moon", TrophyTier.GOLD, "moon", 1, "Pleine Lune Sacrée", "Valider une photo en Pleine lune.", "Sacred Full Moon", "Validate a shot during the Full Moon.", "Täydenkuun Loisto", "Vahvista kuva täydenkuun aikana.")
        addEntry("phase_waning_gibbous", TrophyTier.SILVER, "moon", 1, "Gibbeuse Décroissante", "Valider une photo en Gibbeuse décroissante.", "Waning Gibbous", "Validate a shot during the Waning Gibbous.", "Vähenevä Kuperakuu", "Vahvista kuva vähenevän kuperakuun aikana.")
        addEntry("phase_last_quarter", TrophyTier.SILVER, "moon", 1, "Dernier Quartier", "Valider une photo au Dernier quartier.", "Last Quarter", "Validate a shot during the Last Quarter.", "Viimeinen Neljännes", "Vahvista kuva viimeisen neljänneksen aikana.")
        addEntry("phase_waning_crescent", TrophyTier.BRONZE, "moon", 1, "Dernier Croissant", "Valider une photo au Dernier croissant.", "Waning Crescent", "Validate a shot during the Waning Crescent.", "Vähenevä Sirppi", "Vahvista kuva vähenevän sirpin aikana.")

        // 10. Social, Locker, Shop, World Heatmap, Schedule & Seasonal Events (18) -> Total 200
        addEntry("card_stylist", TrophyTier.BRONZE, "spark", 1, "Créateur de Carte", "Personnaliser le thème, la bio ou l'avatar de votre carte.", "Card Stylist", "Customize your player card theme, bio, or avatar.", "Korttisuunnittelija", "Muokkaa korttisi teemaa, esittelyä tai kuvaketta.")
        addEntry("card_showcase", TrophyTier.SILVER, "stars", 1, "Vitrine d'Honneur", "Mettre un succès en avant sur votre carte joueur.", "Trophy Showcase", "Feature an unlocked trophy on your player card.", "Kunniavitriini", "Nosta avattu palkinto esille kortissasi.")
        addEntry("spotify_melomane", TrophyTier.SILVER, "spark", 1, "Mélomane Nocturne", "Relier votre compte Spotify à Prems.", "Night Melomaniac", "Link your Spotify account to Prems.", "Yömusiikin Ystävä", "Yhdistä Spotify-tilisi Premsiin.")
        addEntry("fav_music_set", TrophyTier.BRONZE, "spark", 1, "Hymne Sélène", "Définir une musique préférée dans votre Casier.", "Lunar Anthem", "Set a favorite track in your Locker.", "Kuuhymni", "Aseta suosikkikappale lokerossasi.")
        addEntry("card_bio_writer", TrophyTier.BRONZE, "spark", 1, "Plume Stellaire", "Écrire une bio personnalisée sur votre carte.", "Star Writer", "Write a custom bio on your player card.", "Tähtikirjoittaja", "Kirjoita oma esittely korttiisi.")
        addEntry("world_observer", TrophyTier.BRONZE, "telescope", 1, "Observateur Mondial", "Partager une capture avec votre pays sur la carte mondiale.", "World Observer", "Share a capture with your country on the world map.", "Maailmantarkkailija", "Jaa kuukuva maasi kanssa maailmankartalla.")
        addEntry("shop_first_buy", TrophyTier.BRONZE, "stars", 1, "Premier Achat", "Acheter votre premier objet dans la Boutique.", "First Purchase", "Buy your first item in the Shop.", "Ensimmäinen Ostos", "Osta ensimmäinen esine kaupasta.")
        addEntry("shop_collector_3", TrophyTier.SILVER, "stars", 3, "Collectionneur", "Posséder 3 objets de la Boutique.", "Collector", "Own 3 items from the Shop.", "Keräilijä", "Omista 3 esinettä kaupasta.")
        addEntry("shop_collector_5", TrophyTier.GOLD, "stars", 5, "Garde-Robe Cosmique", "Posséder 5 objets de la Boutique.", "Cosmic Wardrobe", "Own 5 items from the Shop.", "Kosminen Vaatekaappi", "Omista 5 esinettä kaupasta.")
        addEntry("shop_collector_all", TrophyTier.COSMIC, "crown", 8, "Mécène de la Boutique", "Posséder 8 objets de la Boutique.", "Shop Patron", "Own 8 items from the Shop.", "Kaupan Suojelija", "Omista 8 esinettä kaupasta.")
        addEntry("backdrop_stylist", TrophyTier.SILVER, "stars", 1, "Architecte du Ciel", "Équiper un arrière-plan d'application de la Boutique.", "Sky Architect", "Equip a Shop app backdrop from your Locker.", "Taivaan Arkkitehti", "Ota käyttöön kaupan taustakuva lokerostasi.")
        addEntry("weekend_hunter", TrophyTier.BRONZE, "moon", 1, "Veilleur du Week-end", "Capturer la Lune un samedi ou un dimanche.", "Weekend Watcher", "Capture the Moon on a Saturday or Sunday.", "Viikonloppuvahti", "Kuvaa Kuu lauantaina tai sunnuntaina.")
        addEntry("midweek_hunter", TrophyTier.BRONZE, "moon", 1, "Éclat de Semaine", "Capturer la Lune entre mardi et jeudi.", "Midweek Shine", "Capture the Moon between Tuesday and Thursday.", "Arkiloisto", "Kuvaa Kuu tiistain ja torstain välillä.")
        addEntry("event_hunter", TrophyTier.GOLD, "stars", 1, "Chasseur d'Événement", "Valider une Lune pendant un événement spécial actif.", "Event Hunter", "Validate a Moon capture during an active event.", "Tapahtumametsästäjä", "Kuvaa Kuu aktiivisen tapahtuman aikana.")
        addEntry("christmas_moon", TrophyTier.COSMIC, "crown", 1, "Lune de Noël", "Capturer la Lune pendant l'événement Noël Lunaire.", "Christmas Moon", "Capture the Moon during the Lunar Christmas event.", "Joulukuu", "Kuvaa Kuu Joulu-tapahtuman aikana.")
        addEntry("solstice_moon", TrophyTier.GOLD, "telescope", 1, "Lune du Solstice", "Capturer la Lune lors d'un solstice d'été ou d'hiver.", "Solstice Moon", "Capture the Moon during a summer or winter solstice.", "Päivänseisauksen Kuu", "Kuvaa Kuu päivänseisauksen aikana.")
        addEntry("new_year_moon", TrophyTier.COSMIC, "crown", 1, "Lune du Nouvel An", "Capturer la Lune lors du Réveillon ou du Nouvel An.", "New Year Moon", "Capture the Moon during New Year's Eve or Day.", "Uudenvuoden Kuu", "Kuvaa Kuu uudenvuotena.")
        addEntry("halloween_moon", TrophyTier.GOLD, "stars", 1, "Lune d'Halloween", "Capturer la Lune pendant l'événement d'Halloween.", "Halloween Moon", "Capture the Moon during the Halloween event.", "Halloween-Kuu", "Kuvaa Kuu Halloween-tapahtuman aikana.")
    }

    // Bonus Admin trophy (strictly excluded from the 200 regular trophies list)
    val adminTrophyEntry: LocalizedTrophyEntry = LocalizedTrophyEntry(
        def = TrophyDefinition(
            id = "admin_guardian",
            title = "ADMIN",
            description = "Succès spécial Admin (hors 200) : accès administrateur vérifié.",
            tier = TrophyTier.COSMIC,
            iconKey = "admin_shield",
            targetValue = 1
        ),
        titleEn = "ADMIN",
        descEn = "Special Admin Trophy (excluded from 200): verified administrator access.",
        titleFi = "ADMIN",
        descFi = "Erityinen ylläpitopalkinto (ei kuulu 200:aan): vahvistettu ylläpitäjä."
    )

    val byId: Map<String, LocalizedTrophyEntry> =
        entries.associateBy { it.def.id } + (adminTrophyEntry.def.id to adminTrophyEntry)

    val seasonalEvents: List<SeasonalEventDefinition> = listOf(
        SeasonalEventDefinition(
            id = "winter_solstice",
            monthDayPairs = setOf(12 to 21, 12 to 22),
            bonusPoints = 10L,
            titleFr = "Solstice d'Hiver",
            descFr = "La nuit la plus longue de l'année ! +10 pts bonus sur votre capture.",
            titleEn = "Winter Solstice",
            descEn = "The longest night of the year! +10 bonus pts on your capture.",
            titleFi = "Talvipäivänseisaus",
            descFi = "Vuoden pisin yö! +10 bonuspistettä kuvastasi."
        ),
        SeasonalEventDefinition(
            id = "christmas_lunar",
            monthDayPairs = setOf(12 to 24, 12 to 25),
            bonusPoints = 15L,
            titleFr = "Noël Lunaire",
            descFr = "Magie de Noël sous la Lune ! +15 pts bonus et succès exclusif.",
            titleEn = "Lunar Christmas",
            descEn = "Christmas magic under the Moon! +15 bonus pts and exclusive trophy.",
            titleFi = "Joulun Kuu",
            descFi = "Joulun taikaa Kuun alla! +15 bonuspistettä ja erikoispalkinto."
        ),
        SeasonalEventDefinition(
            id = "new_year_lunar",
            monthDayPairs = setOf(12 to 31, 1 to 1),
            bonusPoints = 15L,
            titleFr = "Réveillon & Nouvel An",
            descFr = "Premier rayon lunaire de la nouvelle année ! +15 pts bonus.",
            titleEn = "New Year Moon",
            descEn = "First lunar shine of the new year! +15 bonus pts.",
            titleFi = "Uudenvuoden Kuu",
            descFi = "Uuden vuoden ensimmäinen kuunvalo! +15 bonuspistettä."
        ),
        SeasonalEventDefinition(
            id = "snow_moon",
            monthDayPairs = setOf(2 to 14),
            bonusPoints = 8L,
            titleFr = "Lune des Neiges",
            descFr = "Soirée d'hiver céleste : +8 pts bonus aujourd'hui !",
            titleEn = "Snow Moon Night",
            descEn = "Celestial winter night: +8 bonus pts today!",
            titleFi = "Lumikuun Yö",
            descFi = "Talvinen tähti-ilta: +8 bonuspistettä tänään!"
        ),
        SeasonalEventDefinition(
            id = "spring_equinox",
            monthDayPairs = setOf(3 to 20, 3 to 21),
            bonusPoints = 10L,
            titleFr = "Équinoxe de Printemps",
            descFr = "Jour et nuit à égalité : +10 pts bonus sur votre Lune.",
            titleEn = "Spring Equinox",
            descEn = "Equal day and night: +10 bonus pts on your Moon.",
            titleFi = "Kevätpäiväntasaus",
            descFi = "Päivä ja yö tasan: +10 bonuspistettä kuukuvastasi."
        ),
        SeasonalEventDefinition(
            id = "summer_solstice",
            monthDayPairs = setOf(6 to 21, 6 to 22),
            bonusPoints = 10L,
            titleFr = "Solstice d'Été",
            descFr = "La nuit la plus courte ! Capturez la Lune pour +10 pts bonus.",
            titleEn = "Summer Solstice",
            descEn = "The shortest night! Snap the Moon for +10 bonus pts.",
            titleFi = "Kesäpäivänseisaus",
            descFi = "Vuoden lyhin yö! Kuvaa Kuu ja saat +10 bonuspistettä."
        ),
        SeasonalEventDefinition(
            id = "perseids_night",
            monthDayPairs = setOf(8 to 12, 8 to 13),
            bonusPoints = 12L,
            titleFr = "Nuit des Perséides",
            descFr = "Pluie d'étoiles filantes ! +12 pts bonus sur votre cliché.",
            titleEn = "Perseids Meteor Night",
            descEn = "Shooting stars night! +12 bonus pts on your capture.",
            titleFi = "Perseidien Yö",
            descFi = "Tähdenlentojen yö! +12 bonuspistettä kuvastasi."
        ),
        SeasonalEventDefinition(
            id = "halloween_blood_moon",
            monthDayPairs = setOf(10 to 31, 11 to 1),
            bonusPoints = 12L,
            titleFr = "Halloween — Lune Sanglante",
            descFr = "Nuit mystique d'Halloween ! +12 pts bonus sur votre capture.",
            titleEn = "Halloween — Blood Moon",
            descEn = "Mystical Halloween night! +12 bonus pts on your capture.",
            titleFi = "Halloween — Verikuu",
            descFi = "Mystinen Halloween-yö! +12 bonuspistettä kuvastasi."
        )
    )
}
