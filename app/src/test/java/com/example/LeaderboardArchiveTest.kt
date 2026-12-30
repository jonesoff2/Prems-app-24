package com.example

import com.example.data.PremsCatalog
import com.example.ui.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class LeaderboardArchiveTest {

    @Test
    fun shiftMonthKey_crossesYearBoundaryProperly() {
        assertEquals("2026-11", PremsCatalog.shiftMonthKey("2026-12", -1))
        assertEquals("2027-01", PremsCatalog.shiftMonthKey("2026-12", 1))
        assertEquals("2026-12", PremsCatalog.shiftMonthKey("2027-01", -1))
    }

    @Test
    fun shiftYearKey_shiftsAndClampsProperly() {
        assertEquals("2025", PremsCatalog.shiftYearKey("2026", -1))
        assertEquals("2027", PremsCatalog.shiftYearKey("2026", 1))
    }

    @Test
    fun formatPremsOfMonthTitle_handlesFrenchElisionAndLanguages() {
        assertEquals("Prems de décembre 2026", PremsCatalog.formatPremsOfMonthTitle("2026-12", AppLanguage.FR))
        assertEquals("Prems d'avril 2026", PremsCatalog.formatPremsOfMonthTitle("2026-04", AppLanguage.FR))
        assertEquals("Prems d'août 2026", PremsCatalog.formatPremsOfMonthTitle("2026-08", AppLanguage.FR))
        assertEquals("December 2026 Prems", PremsCatalog.formatPremsOfMonthTitle("2026-12", AppLanguage.EN))
    }

    @Test
    fun formatPremsOfYearTitle_formatsPerLanguage() {
        assertEquals("Prems de l'année 2026", PremsCatalog.formatPremsOfYearTitle("2026", AppLanguage.FR))
        assertEquals("2026 Prems", PremsCatalog.formatPremsOfYearTitle("2026", AppLanguage.EN))
        assertEquals("Vuoden 2026 Prems", PremsCatalog.formatPremsOfYearTitle("2026", AppLanguage.FI))
    }
}
