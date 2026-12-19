package com.example.smartcooking.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// SmartCooking design tokens — "餐桌手账" (Kitchen Ledger)
//
// The visual language follows the STAY / hotel-go editorial direction:
// warm uncoated paper, warm-white panels, deep forest-green ink, hairline
// rules instead of shadows, and serif display type borrowed from cookbooks.
// Colour is rationed: paper, ink and one forest green, plus a warm terracotta
// reserved for errors.
// ---------------------------------------------------------------------------

// --- Paper & ink (light) ---
val Paper = Color(0xFFF2EDE2)           // app background — warm uncoated paper
val PaperDeep = Color(0xFFE9E3D5)       // pressed / inset paper
val PaperWhite = Color(0xFFFFFDF7)      // cards, panels, inputs
val Ink = Color(0xFF1E1D1A)             // primary text — warm near-black
val InkSoft = Color(0xFF6B665A)         // secondary text
val InkFaint = Color(0xFF9A9486)        // captions, placeholders, index numbers
val Rule = Color(0xFFDED6C5)            // hairline borders & dividers
val RuleSoft = Color(0xFFE9E3D6)        // lighter inner dividers

// --- Forest green (light) ---
val Forest = Color(0xFF1D4B3E)          // primary
val ForestSoft = Color(0xFF2F594C)      // pressed / secondary green
val ForestTint = Color(0xFFE3EBE5)      // pale green wash (selected tags, notes)
val Ochre = Color(0xFF9A6B2F)           // rationed warm accent
val Terracotta = Color(0xFFA4452F)      // errors / destructive

// --- Night ink (dark) ---
val Night = Color(0xFF000000)           // app background — pure black
val NightSurface = Color(0xFF1A1F1B)    // cards, panels, inputs
val NightSurfaceDeep = Color(0xFF232A24)
val NightInk = Color(0xFFEDE8DB)        // primary text
val NightInkSoft = Color(0xFFA7A497)    // secondary text
val NightInkFaint = Color(0xFF77746A)
val NightRule = Color(0xFF343B35)
val NightRuleSoft = Color(0xFF272D28)
val NightForest = Color(0xFF8FC4AF)     // primary on dark surfaces
val NightForestOn = Color(0xFF10241D)   // text on NightForest
val NightForestBlock = Color(0xFF1F4A3E) // deep-green figure block fill (dark)
val NightForestTint = Color(0xFF22352E)
val NightTerracotta = Color(0xFFE08A73)
val NightOchre = Color(0xFFD2A764)

// Text colour that stays constant on the deep-green hero blocks in both themes.
val OnForestBlock = Color(0xFFF7F3E9)
