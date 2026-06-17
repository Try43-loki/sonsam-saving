package com.example.sonam_saving.ui.theme

import androidx.compose.ui.graphics.Color

// Brand — royal blue (SONSAM / Lovable design)
val PrimaryBlue = Color(0xFF2563EB)
val PrimaryBlueDark = Color(0xFF1D4ED8)
val PrimaryBlueLight = Color(0xFF3B82F6)

// Legacy alias so older screens compile during migration
val PrimaryTeal = PrimaryBlue
val PrimaryTealLight = PrimaryBlueLight
val PrimaryTealDark = PrimaryBlueDark

// Money semantics: income uses brand blue, expense uses red
val IncomeBlue = Color(0xFF2563EB)
val IncomeGreen = IncomeBlue
val ExpenseRed = Color(0xFFEF4444)
val ExpenseCoral = Color(0xFFF87171)
val WarningOrange = Color(0xFFF59E0B)
val NetSavingsGreen = Color(0xFF16A34A)

// Surfaces
val PageBackground = Color(0xFFF5F8FC)
val WarmBg = PageBackground
val CardWhite = Color(0xFFFFFFFF)

// Liquid glass — airy frosted panels over a blurred, lightly-washed photo.
// Translucent enough to reveal the soft backdrop, opaque enough to stay legible.
val RowSurface = Color(0x99FFFFFF)
val GlassFill = Color(0xA6FFFFFF)
val GlassFillStrong = Color(0xCCFFFFFF)
val GlassBorder = Color(0xB3FFFFFF)
val GlassOverlay = Color(0xB3FFFFFF)
val GlassBlueFill = Color(0xD92563EB)

// Soft light wash over the (blurred) photo so it reads like a pastel backdrop
// and dark text/cards stay readable — the airy glassmorphism look.
val ScrimTop = Color(0x40FFFFFF)
val ScrimBottom = Color(0x80FFFFFF)

// Text placed directly on the background (airy theme → dark, brand-blue accent).
val TextOnImage = Color(0xFF0F172A)
val TextOnImageMuted = Color(0xB30F172A)
val AccentOnImage = PrimaryBlue

// Text
val TextDark = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)
val TextLight = Color(0xFF94A3B8)
val DividerGray = Color(0xFFE2E8F0)
val ShadowGray = Color(0x1A2563EB)

// Quick action tile backgrounds
val IncomeTileBg = Color(0xFFEFF6FF)
val ExpenseTileBg = Color(0xFFFEE2E2)

val GradientHero = listOf(PrimaryBlue, PrimaryBlueDark)
