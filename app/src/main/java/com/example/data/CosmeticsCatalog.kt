package com.example.data

import com.example.ui.i18n.AppLanguage

enum class RarityTier(val key: String, val hex: Long) {
    COMMON("common", 0xFF7AD7F0),
    RARE("rare", 0xFF5CE6B4),
    EPIC("epic", 0xFFB388FF),
    COSMIC("cosmic", 0xFFF4D078);

    fun label(lang: AppLanguage): String = when (this) {
        COMMON -> when (lang) {
            AppLanguage.FR -> "Commun"
            AppLanguage.EN -> "Common"
            AppLanguage.FI -> "Yleinen"
        }
        RARE -> when (lang) {
            AppLanguage.FR -> "Rare"
            AppLanguage.EN -> "Rare"
            AppLanguage.FI -> "Harvinainen"
        }
        EPIC -> when (lang) {
            AppLanguage.FR -> "Épique"
            AppLanguage.EN -> "Epic"
            AppLanguage.FI -> "Eeppinen"
        }
        COSMIC -> when (lang) {
            AppLanguage.FR -> "Cosmique"
            AppLanguage.EN -> "Cosmic"
            AppLanguage.FI -> "Kosminen"
        }
    }
}

enum class FrameStyle {
    NONE,
    SOLID,
    DOUBLE,
    GLOW,
    GRADIENT,
    DASHED
}

data class CardThemeSpec(
    val key: String,
    val labelFr: String,
    val labelEn: String,
    val labelFi: String,
    val accentHex: Long,
    val topHex: Long,
    val midHex: Long,
    val bottomHex: Long,
    val rarity: RarityTier,
    val shopItemId: String? = null,
    val price: Long = 0L,
    val adminOnly: Boolean = false
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.FI -> labelFi
    }
}

data class CardFrameSpec(
    val key: String,
    val labelFr: String,
    val labelEn: String,
    val labelFi: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val style: FrameStyle,
    val strokeDp: Float,
    val rarity: RarityTier,
    val shopItemId: String? = null,
    val price: Long = 0L,
    val adminOnly: Boolean = false
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.FI -> labelFi
    }
}

data class ExclusiveAvatarSpec(
    val key: String,
    val iconKey: String,
    val labelFr: String,
    val labelEn: String,
    val labelFi: String,
    val tintHex: Long,
    val bgHex: Long,
    val rarity: RarityTier,
    val shopItemId: String? = null,
    val price: Long = 0L,
    val adminOnly: Boolean = false
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> labelFr
        AppLanguage.EN -> labelEn
        AppLanguage.FI -> labelFi
    }
}

object CosmeticsCatalog {
    const val PRICE_THEME_R1 = 15L
    const val PRICE_THEME_R2 = 25L
    const val PRICE_THEME_R3 = 40L
    const val PRICE_FRAME_R1 = 15L
    const val PRICE_FRAME_R2 = 30L
    const val PRICE_FRAME_R3 = 50L
    const val PRICE_AVATAR_R1 = 15L
    const val PRICE_AVATAR_R2 = 30L
    const val PRICE_AVATAR_R3 = 45L

    // 40 Card Themes & Gradients (6 free starters + 2 legacy shop + 32 tiered shop)
    val themes: List<CardThemeSpec> = listOf(
        // Free starters
        CardThemeSpec("gold", "Or Lunaire", "Lunar Gold", "Kuukulta", 0xFFF4D078, 0xFF322814, 0xFF1D1810, 0xFF0B0E1A, RarityTier.COMMON),
        CardThemeSpec("cyan", "Cyan Nébuleuse", "Nebula Cyan", "Sumusyaani", 0xFF7CC4FA, 0xFF132C40, 0xFF0D1D2C, 0xFF0B0E1A, RarityTier.COMMON),
        CardThemeSpec("emerald", "Émeraude", "Emerald", "Smaragdi", 0xFF5CE6B4, 0xFF11332B, 0xFF0D211D, 0xFF0B0E1A, RarityTier.COMMON),
        CardThemeSpec("violet", "Violet Astral", "Astral Violet", "Astraalivioletti", 0xFFB388FF, 0xFF281A45, 0xFF18122E, 0xFF0B0E1A, RarityTier.COMMON),
        CardThemeSpec("crimson", "Cramoisi", "Crimson", "Karmiini", 0xFFFF7A7A, 0xFF3A161E, 0xFF221118, 0xFF0B0E1A, RarityTier.COMMON),
        CardThemeSpec("eclipse", "Éclipse", "Eclipse", "Pimennys", 0xFFD6DEEB, 0xFF232836, 0xFF151924, 0xFF080A12, RarityTier.COMMON),
        // Legacy shop themes
        CardThemeSpec("aurora", "Aurore Boréale", "Aurora Borealis", "Revontulet", 0xFF66E3A5, 0xFF0C3433, 0xFF12233E, 0xFF0A101D, RarityTier.RARE, "theme_aurora", 20L),
        CardThemeSpec("supernova", "Supernova", "Supernova", "Supernova", 0xFFFF9B54, 0xFF421A14, 0xFF2A1424, 0xFF0B0E1A, RarityTier.EPIC, "theme_supernova", 30L),
        // Tier 1 (15 lun) — 12 Rare gradients
        tR1("indigo_dusk", "Crépuscule Indigo", "Indigo Dusk", "Indigohämärä", 0xFF8C9EFF, 0xFF1C234D, 0xFF141833),
        tR1("ice_fjord", "Fjord Glacé", "Ice Fjord", "Jäävuono", 0xFF80DEEA, 0xFF11353D, 0xFF10222E),
        tR1("mint_mist", "Brume Menthe", "Mint Mist", "Minttusumu", 0xFF69F0AE, 0xFF12382B, 0xFF0E2321),
        tR1("amber_glow", "Lueur Ambre", "Amber Glow", "Meripihka", 0xFFFFCA28, 0xFF3B2B0E, 0xFF241B0D),
        tR1("rose_quartz", "Quartz Rose", "Rose Quartz", "Ruusukvartsi", 0xFFF48FB1, 0xFF3D1D2E, 0xFF241422),
        tR1("slate_moon", "Ardoise Lunaire", "Lunar Slate", "Kuuliuske", 0xFFB0BEC5, 0xFF263238, 0xFF161E24),
        tR1("lagoon", "Lagon Profond", "Deep Lagoon", "Syvä laguuni", 0xFF26C6DA, 0xFF0D363D, 0xFF0D202A),
        tR1("peach_sky", "Ciel Pêche", "Peach Sky", "Persikkataivas", 0xFFFFAB91, 0xFF3E221A, 0xFF26161B),
        tR1("sage_zen", "Sauge Zen", "Zen Sage", "Salvia", 0xFFA5D6A7, 0xFF1F3323, 0xFF14211A),
        tR1("steel_blue", "Bleu Acier", "Steel Blue", "Terässininen", 0xFF90CAF9, 0xFF162C42, 0xFF111C2B),
        tR1("plum_night", "Nuit Prune", "Plum Night", "Luumuyö", 0xFFCE93D8, 0xFF341A3B, 0xFF1E1228),
        tR1("bronze_dusk", "Bronze Nocturne", "Night Bronze", "Yöpronssi", 0xFFD7A86E, 0xFF362516, 0xFF201812),
        // Tier 2 (25 lun) — 12 Epic gradients
        tR2("cyber_neon", "Néon Cyber", "Cyber Neon", "Kyberneon", 0xFF00E5FF, 0xFF0B3548, 0xFF2A1447),
        tR2("sunset_mars", "Coucher Martien", "Mars Sunset", "Marsin lasku", 0xFFFF7043, 0xFF471C19, 0xFF28122E),
        tR2("synth_wave", "Synthwave", "Synthwave", "Synthwave", 0xFFFF4081, 0xFF441336, 0xFF1A1446),
        tR2("jade_palace", "Palais de Jade", "Jade Palace", "Jadepalatsi", 0xFF1DE9B6, 0xFF0B3830, 0xFF10243C),
        tR2("sapphire_velvet", "Velours Saphir", "Sapphire Velvet", "Safiirisametti", 0xFF448AFF, 0xFF102454, 0xFF1B1338),
        tR2("orchid_storm", "Orage Orchidée", "Orchid Storm", "Orkideamyrsky", 0xFFEA80FC, 0xFF3A1447, 0xFF132240),
        tR2("coral_reef", "Récif Corail", "Coral Reef", "Koralliriutta", 0xFFFF6E6E, 0xFF421C24, 0xFF102D38),
        tR2("copper_flare", "Éclat Cuivré", "Copper Flare", "Kuparihehku", 0xFFFF8A65, 0xFF422216, 0xFF241621),
        tR2("glacier_pulse", "Pouls Glacier", "Glacier Pulse", "Jäätikköpulssi", 0xFF40C4FF, 0xFF0F3147, 0xFF163834),
        tR2("violet_plasma", "Plasma Violet", "Violet Plasma", "Violetti plasma", 0xFFE040FB, 0xFF3A114A, 0xFF1A1940),
        tR2("lime_comet", "Comète Citron", "Lime Comet", "Limekomeetta", 0xFFB2FF59, 0xFF223614, 0xFF0E2626),
        tR2("ruby_eclipse", "Éclipse Rubis", "Ruby Eclipse", "Rubiinipimennys", 0xFFFF5252, 0xFF4A101C, 0xFF1B0E24),
        // Tier 3 (40 lun) — 8 Cosmic gradients
        tR3("andromeda", "Andromède", "Andromeda", "Andromeda", 0xFFD5A6FF, 0xFF341859, 0xFF0F2D4F),
        tR3("solar_crown", "Couronne Solaire", "Solar Crown", "Aurinkokruunu", 0xFFFFD54F, 0xFF52350B, 0xFF361224),
        tR3("nebula_prism", "Prisme Nébuleux", "Nebula Prism", "Sumuprisma", 0xFF64FFDA, 0xFF0B3F3B, 0xFF35174D),
        tR3("event_horizon", "Horizon Noir", "Event Horizon", "Tapahtumahorisontti", 0xFFFF9100, 0xFF4A2007, 0xFF090A14),
        tR3("stardust_rose", "Poussière Rose", "Stardust Rose", "Ruusutähtipöly", 0xFFFF80AB, 0xFF4C1430, 0xFF19244B),
        tR3("celestial_opal", "Opale Céleste", "Celestial Opal", "Taivaallinen opaali", 0xFFA7FFEB, 0xFF183D47, 0xFF3A1E4A),
        tR3("quasar_gold", "Quasar d'Or", "Golden Quasar", "Kultainen kvasaari", 0xFFFFE57F, 0xFF4F380E, 0xFF162C47),
        tR3("void_emperor", "Empereur du Vide", "Void Emperor", "Tyhjyyden keisari", 0xFFEA80FC, 0xFF280E3D, 0xFF0E1D3B)
    )

    // 32 Card Frames & Glowing Borders (2 free starters + 30 tiered shop)
    val frames: List<CardFrameSpec> = listOf(
        // Free starters
        CardFrameSpec("none", "Classique", "Classic", "Klassinen", 0x33FFFFFF, 0x1AFFFFFF, FrameStyle.NONE, 1f, RarityTier.COMMON),
        CardFrameSpec("lunar_thin", "Liseré Fin", "Thin Rim", "Ohut reuna", 0xFF8E9BB5, 0xFF3E4A63, FrameStyle.SOLID, 1.5f, RarityTier.COMMON),
        // Tier 1 (15 lun) — 10 clean & subtle frames
        fR1("silver_edge", "Argent Pur", "Pure Silver", "Puhdas hopea", 0xFFD6DEEB, 0xFF6B778E, FrameStyle.SOLID, 2f),
        fR1("sky_line", "Ligne Ciel", "Sky Line", "Taivasviiva", 0xFF7CC4FA, 0xFF2B6FA6, FrameStyle.SOLID, 2f),
        fR1("mint_trim", "Bordure Menthe", "Mint Trim", "Minttureuna", 0xFF5CE6B4, 0xFF1E7E63, FrameStyle.SOLID, 2f),
        fR1("amber_rim", "Anneau Ambre", "Amber Rim", "Meripihkarengas", 0xFFFFC107, 0xFF8F5E04, FrameStyle.SOLID, 2f),
        fR1("rose_trim", "Fil Rose", "Rose Wire", "Ruusulanka", 0xFFF48FB1, 0xFF8D3C5C, FrameStyle.SOLID, 2f),
        fR1("dash_orbit", "Orbite Pointillée", "Dotted Orbit", "Pistekiertorata", 0xFF90CAF9, 0xFF448AFF, FrameStyle.DASHED, 2f),
        fR1("dash_gold", "Constellation", "Constellation", "Tähtikuvio", 0xFFF4D078, 0xFF9C7622, FrameStyle.DASHED, 2f),
        fR1("dash_violet", "Tracé Astral", "Astral Dash", "Astraaliviiva", 0xFFB388FF, 0xFF5E35B1, FrameStyle.DASHED, 2f),
        fR1("copper_ring", "Cercle Cuivre", "Copper Ring", "Kuparirengas", 0xFFD7A86E, 0xFF7D5029, FrameStyle.DOUBLE, 2f),
        fR1("ice_double", "Double Givre", "Double Frost", "Kaksoishuuru", 0xFF80DEEA, 0xFF268799, FrameStyle.DOUBLE, 2f),
        // Tier 2 (30 lun) — 12 Double & Gradient glowing frames
        fR2("glow_cyan", "Halo Cyan", "Cyan Glow", "Syaanihohde", 0xFF00E5FF, 0xFF006064, FrameStyle.GLOW, 2.5f),
        fR2("glow_mint", "Halo Aurore", "Aurora Glow", "Revontulihohde", 0xFF1DE9B6, 0xFF004D40, FrameStyle.GLOW, 2.5f),
        fR2("glow_violet", "Halo Nébuleux", "Nebula Glow", "Sumuhohde", 0xFFE040FB, 0xFF4A148C, FrameStyle.GLOW, 2.5f),
        fR2("glow_coral", "Halo Braise", "Ember Glow", "Hehkuhohde", 0xFFFF7043, 0xFF7F1D1D, FrameStyle.GLOW, 2.5f),
        fR2("glow_gold", "Halo Solaire", "Solar Glow", "Aurinkohohde", 0xFFFFD54F, 0xFF8D6000, FrameStyle.GLOW, 2.5f),
        fR2("glow_pink", "Halo Néon Rose", "Pink Neon", "Pinkki neon", 0xFFFF4081, 0xFF6B1040, FrameStyle.GLOW, 2.5f),
        fR2("grad_aurora", "Prisme Aurore", "Aurora Prism", "Revontuliprisma", 0xFF66E3A5, 0xFF7CC4FA, FrameStyle.GRADIENT, 2.5f),
        fR2("grad_sunset", "Horizon Feu", "Fire Horizon", "Tulinen horisontti", 0xFFFF9B54, 0xFFFF4081, FrameStyle.GRADIENT, 2.5f),
        fR2("grad_ocean", "Vague Profonde", "Deep Wave", "Syvä aalto", 0xFF40C4FF, 0xFF5CE6B4, FrameStyle.GRADIENT, 2.5f),
        fR2("grad_galaxy", "Arche Galaxie", "Galaxy Arch", "Galaksikaari", 0xFFB388FF, 0xFFFF80AB, FrameStyle.GRADIENT, 2.5f),
        fR2("double_gold", "Double Or", "Double Gold", "Kaksoiskulta", 0xFFFFD54F, 0xFFFF9100, FrameStyle.DOUBLE, 3f),
        fR2("double_sapphire", "Double Saphir", "Double Sapphire", "Kaksoissafiiri", 0xFF448AFF, 0xFF00E5FF, FrameStyle.DOUBLE, 3f),
        // Tier 3 (50 lun) — 8 Cosmic luminous frames
        fR3("cosmic_prism", "Arc-en-Ciel Astral", "Astral Prism", "Astraaliprisma", 0xFF64FFDA, 0xFFEA80FC, FrameStyle.GRADIENT, 3.5f),
        fR3("supernova_ring", "Couronne Supernova", "Supernova Ring", "Supernovarengas", 0xFFFFD54F, 0xFFFF3D00, FrameStyle.GLOW, 3.5f),
        fR3("eclipse_royal", "Éclipse Royale", "Royal Eclipse", "Kuninkaallinen pimennys", 0xFFFFE57F, 0xFFB388FF, FrameStyle.DOUBLE, 3.5f),
        fR3("void_halo", "Aura du Vide", "Void Halo", "Tyhjyyden kehä", 0xFFEA80FC, 0xFF00E5FF, FrameStyle.GLOW, 3.5f),
        fR3("comet_blaze", "Sillage Comète", "Comet Blaze", "Komeettavano", 0xFF7CC4FA, 0xFFFFD54F, FrameStyle.GRADIENT, 3.5f),
        fR3("phoenix_gold", "Flamme d'Or", "Gold Flame", "Kultaliekki", 0xFFFFAB40, 0xFFFF1744, FrameStyle.GLOW, 3.5f),
        fR3("aurora_crown", "Diadème Boréal", "Boreal Crown", "Revontulikruunu", 0xFF1DE9B6, 0xFFFFEA00, FrameStyle.DOUBLE, 3.5f),
        fR3("diamond_orbit", "Orbite Diamant", "Diamond Orbit", "Timanttikiertorata", 0xFFE0F7FA, 0xFF80D8FF, FrameStyle.GRADIENT, 3.5f)
    )

    // 32 Exclusive Shop Avatar Icons (2 legacy + 30 tiered)
    val exclusiveAvatars: List<ExclusiveAvatarSpec> = listOf(
        // Legacy shop icons
        ExclusiveAvatarSpec("telescope_pro", "telescope_pro", "Télescope Pro", "Pro Telescope", "Ammattikaukoputki", 0xFF7CC4FA, 0xFF102A3E, RarityTier.RARE, "avatar_telescope_pro", 15L),
        ExclusiveAvatarSpec("comet", "comet", "Comète Dorée", "Golden Comet", "Kultainen komeetta", 0xFFFFD15C, 0xFF322310, RarityTier.EPIC, "avatar_comet", 20L),
        // Tier 1 (15 lun) — 10 icons
        aR1("saturn", "planet", "Saturne", "Saturn", "Saturnus", 0xFFF4D078, 0xFF2B2212),
        aR1("compass", "compass", "Boussole", "Compass", "Kompassi", 0xFF80DEEA, 0xFF122C33),
        aR1("aperture", "camera", "Diaphragme", "Aperture", "Aukko", 0xFFB0BEC5, 0xFF1C252E),
        aR1("feather", "wind", "Zéphyr", "Zephyr", "Tuulenvire", 0xFFA5D6A7, 0xFF15291A),
        aR1("prism", "prism", "Prisme", "Prism", "Prisma", 0xFFCE93D8, 0xFF281733),
        aR1("lantern", "lamp", "Lanterne", "Lantern", "Lyhty", 0xFFFFCA28, 0xFF2E2410),
        aR1("snow", "snow", "Flocon", "Snowflake", "Lumihiutale", 0xFF90CAF9, 0xFF122438),
        aR1("leaf", "eco", "Équinoxe", "Equinox", "Päiväntasaus", 0xFF69F0AE, 0xFF102B1F),
        aR1("anchor", "anchor", "Ancre", "Anchor", "Ankkuri", 0xFF64B5F6, 0xFF132236),
        aR1("key", "key", "Clé Astrale", "Star Key", "Tähtiavain", 0xFFD7A86E, 0xFF2B1F14),
        // Tier 2 (30 lun) — 12 icons
        aR2("shield", "shield", "Égide", "Aegis", "Suojakilpi", 0xFF40C4FF, 0xFF0E293D),
        aR2("phoenix", "flame", "Phénix", "Phoenix", "Feeniks", 0xFFFF7043, 0xFF3A1A14),
        aR2("crystal", "diamond", "Cristal", "Crystal", "Kristalli", 0xFF18FFFF, 0xFF0C2E33),
        aR2("orbit", "track", "Orbite", "Orbit", "Kiertorata", 0xFFB388FF, 0xFF21163D),
        aR2("vortex", "cyclone", "Vortex", "Vortex", "Pyörre", 0xFFEA80FC, 0xFF2E1238),
        aR2("falcon", "flight", "Faucon", "Falcon", "Haukka", 0xFFFFAB40, 0xFF362010),
        aR2("pulse", "pulse", "Pulsar", "Pulsar", "Pulsari", 0xFF00E5FF, 0xFF0C2D36),
        aR2("nova_star", "spark", "Étoile Nova", "Nova Star", "Novatähti", 0xFFFF4081, 0xFF381326),
        aR2("radar", "radar", "Radar", "Radar", "Tutka", 0xFF1DE9B6, 0xFF0E3028),
        aR2("sun_crest", "sun", "Solstice", "Solstice", "Päivänseisaus", 0xFFFFD54F, 0xFF38270D),
        aR2("hex_core", "hex", "Noyau Hex", "Hex Core", "Kuusioydin", 0xFF7C4DFF, 0xFF1F163D),
        aR2("wave", "water", "Marée", "Tide", "Vuorovesi", 0xFF448AFF, 0xFF112040),
        // Tier 3 (45 lun) — 8 Cosmic icons
        aR3("crown_cosmic", "crown", "Couronne Cosmique", "Cosmic Crown", "Kosminen kruunu", 0xFFFFE57F, 0xFF3B2C0D),
        aR3("infinity", "infinity", "Infini", "Infinity", "Ääretön", 0xFF64FFDA, 0xFF0F332E),
        aR3("meteor", "rocket", "Météore", "Meteor", "Meteori", 0xFFFF6E40, 0xFF3D1A12),
        aR3("eye_cosmos", "visibility", "Œil Stellaire", "Star Eye", "Tähtisilmä", 0xFFEA80FC, 0xFF2B123A),
        aR3("monarch", "trophy", "Monarque", "Monarch", "Monarkki", 0xFFFFD740, 0xFF38290A),
        aR3("singularity", "blur", "Singularité", "Singularity", "Singulariteetti", 0xFF40C4FF, 0xFF112640),
        aR3("divine_bolt", "bolt", "Foudre d'Or", "Gold Bolt", "Kultasalama", 0xFFFFEA00, 0xFF362E0B),
        aR3("eclipse_eye", "night", "Astrolabe", "Astrolabe", "Astrolabi", 0xFFFF80AB, 0xFF361229)
    )

    // Exclusive Admin-only cosmetics (free when verified admin, never sold in public shop)
    val adminThemes: List<CardThemeSpec> = listOf(
        CardThemeSpec("admin_sovereign", "Or Impérial", "Imperial Gold", "Keisarikulta", 0xFFFFD54F, 0xFF473008, 0xFF24190C, 0xFF0A0805, RarityTier.COSMIC, adminOnly = true),
        CardThemeSpec("admin_tribunal", "Pourpre Gardien", "Guardian Crimson", "Vartijakarmiini", 0xFFFF5252, 0xFF4A0F1C, 0xFF270C1B, 0xFF0A060D, RarityTier.COSMIC, adminOnly = true),
        CardThemeSpec("admin_oracle", "Oracle Sidéral", "Celestial Oracle", "Taivaan oraakkeli", 0xFF00E5FF, 0xFF0B324D, 0xFF26124A, 0xFF070914, RarityTier.COSMIC, adminOnly = true)
    )

    val adminFrames: List<CardFrameSpec> = listOf(
        CardFrameSpec("admin_royal_halo", "Sceau Souverain", "Sovereign Seal", "Valtiaan sinetti", 0xFFFFD54F, 0xFFFF5252, FrameStyle.GLOW, 3.5f, RarityTier.COSMIC, adminOnly = true),
        CardFrameSpec("admin_sentinel_prism", "Prisme Sentinelle", "Sentinel Prism", "Vartijan prisma", 0xFF00E5FF, 0xFFFFD54F, FrameStyle.DOUBLE, 3.5f, RarityTier.COSMIC, adminOnly = true),
        CardFrameSpec("admin_guardian_aura", "Aura Gardien", "Guardian Aura", "Vartijan aura", 0xFFEA80FC, 0xFFFFE57F, FrameStyle.GRADIENT, 3.5f, RarityTier.COSMIC, adminOnly = true)
    )

    val adminAvatars: List<ExclusiveAvatarSpec> = listOf(
        ExclusiveAvatarSpec("admin_shield", "admin_shield", "Bouclier Admin", "Admin Shield", "Ylläpitokilpi", 0xFFFFD54F, 0xFF332508, RarityTier.COSMIC, adminOnly = true),
        ExclusiveAvatarSpec("admin_seal", "admin_seal", "Sceau Gardien", "Guardian Seal", "Vartijasinetti", 0xFF00E5FF, 0xFF0B2938, RarityTier.COSMIC, adminOnly = true),
        ExclusiveAvatarSpec("admin_gavel", "admin_gavel", "Emblème Tribunal", "Tribunal Crest", "Oikeustunnus", 0xFFFF6E6E, 0xFF3B111A, RarityTier.COSMIC, adminOnly = true)
    )

    private val themesByKey = (themes + adminThemes).associateBy { it.key }
    private val framesByKey = (frames + adminFrames).associateBy { it.key }
    private val avatarsByKey = (exclusiveAvatars + adminAvatars).associateBy { it.key }

    val allShopItems: List<ShopItemDefinition> = buildList {
        // Legacy backdrops
        add(ShopItemDefinition("backdrop_nebula", ShopItemCategory.BACKDROP, AppBackdrop.NEBULA.key, 15L, 0xFF7CC4FA, 0xFF103652, RarityTier.COMMON))
        add(ShopItemDefinition("backdrop_aurora", ShopItemCategory.BACKDROP, AppBackdrop.AURORA.key, 25L, 0xFF66E3A5, 0xFF0E332D, RarityTier.RARE))
        add(ShopItemDefinition("backdrop_galaxy", ShopItemCategory.BACKDROP, AppBackdrop.GALAXY.key, 30L, 0xFFB388FF, 0xFF231347, RarityTier.EPIC))
        add(ShopItemDefinition("backdrop_eclipse", ShopItemCategory.BACKDROP, AppBackdrop.ECLIPSE.key, 35L, 0xFFFF7A7A, 0xFF3A121C, RarityTier.EPIC))
        add(ShopItemDefinition("backdrop_golden", ShopItemCategory.BACKDROP, AppBackdrop.GOLDEN.key, 40L, 0xFFF4D078, 0xFF33270F, RarityTier.COSMIC))
        // Shop card themes
        themes.filter { !it.adminOnly && it.shopItemId != null }.forEach { spec ->
            add(ShopItemDefinition(spec.shopItemId!!, ShopItemCategory.CARD_THEME, spec.key, spec.price, spec.accentHex, spec.topHex, spec.rarity))
        }
        // Shop card frames
        frames.filter { !it.adminOnly && it.shopItemId != null }.forEach { spec ->
            add(ShopItemDefinition(spec.shopItemId!!, ShopItemCategory.CARD_FRAME, spec.key, spec.price, spec.primaryHex, spec.secondaryHex, spec.rarity))
        }
        // Shop exclusive avatar icons
        exclusiveAvatars.filter { !it.adminOnly && it.shopItemId != null }.forEach { spec ->
            add(ShopItemDefinition(spec.shopItemId!!, ShopItemCategory.AVATAR_ICON, spec.key, spec.price, spec.tintHex, spec.bgHex, spec.rarity))
        }
    }

    fun themeByKey(key: String?): CardThemeSpec =
        key?.trim()?.lowercase()?.let { themesByKey[it] } ?: themes.first()

    fun frameByKey(key: String?): CardFrameSpec =
        key?.trim()?.lowercase()?.let { framesByKey[it] } ?: frames.first()

    fun exclusiveAvatarByKey(key: String?): ExclusiveAvatarSpec? =
        key?.trim()?.lowercase()?.let { avatarsByKey[it] }

    private fun tR1(slug: String, fr: String, en: String, fi: String, accent: Long, top: Long, mid: Long) =
        CardThemeSpec("r1_$slug", fr, en, fi, accent, top, mid, 0xFF0A0D18, RarityTier.RARE, "theme_r1_$slug", PRICE_THEME_R1)

    private fun tR2(slug: String, fr: String, en: String, fi: String, accent: Long, top: Long, mid: Long) =
        CardThemeSpec("r2_$slug", fr, en, fi, accent, top, mid, 0xFF0A0D18, RarityTier.EPIC, "theme_r2_$slug", PRICE_THEME_R2)

    private fun tR3(slug: String, fr: String, en: String, fi: String, accent: Long, top: Long, mid: Long) =
        CardThemeSpec("r3_$slug", fr, en, fi, accent, top, mid, 0xFF090B15, RarityTier.COSMIC, "theme_r3_$slug", PRICE_THEME_R3)

    private fun fR1(slug: String, fr: String, en: String, fi: String, primary: Long, secondary: Long, style: FrameStyle, stroke: Float) =
        CardFrameSpec("r1_$slug", fr, en, fi, primary, secondary, style, stroke, RarityTier.COMMON, "frame_r1_$slug", PRICE_FRAME_R1)

    private fun fR2(slug: String, fr: String, en: String, fi: String, primary: Long, secondary: Long, style: FrameStyle, stroke: Float) =
        CardFrameSpec("r2_$slug", fr, en, fi, primary, secondary, style, stroke, RarityTier.EPIC, "frame_r2_$slug", PRICE_FRAME_R2)

    private fun fR3(slug: String, fr: String, en: String, fi: String, primary: Long, secondary: Long, style: FrameStyle, stroke: Float) =
        CardFrameSpec("r3_$slug", fr, en, fi, primary, secondary, style, stroke, RarityTier.COSMIC, "frame_r3_$slug", PRICE_FRAME_R3)

    private fun aR1(slug: String, iconKey: String, fr: String, en: String, fi: String, tint: Long, bg: Long) =
        ExclusiveAvatarSpec("r1_$slug", iconKey, fr, en, fi, tint, bg, RarityTier.COMMON, "avatar_r1_$slug", PRICE_AVATAR_R1)

    private fun aR2(slug: String, iconKey: String, fr: String, en: String, fi: String, tint: Long, bg: Long) =
        ExclusiveAvatarSpec("r2_$slug", iconKey, fr, en, fi, tint, bg, RarityTier.EPIC, "avatar_r2_$slug", PRICE_AVATAR_R2)

    private fun aR3(slug: String, iconKey: String, fr: String, en: String, fi: String, tint: Long, bg: Long) =
        ExclusiveAvatarSpec("r3_$slug", iconKey, fr, en, fi, tint, bg, RarityTier.COSMIC, "avatar_r3_$slug", PRICE_AVATAR_R3)
}
