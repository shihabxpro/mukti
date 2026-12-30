package com.shihab.mukti.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.shihab.mukti.R

// Type: one single weight of "November Onest" everywhere. Its 206-glyph cmap covers Latin and
// every Bengali character the app's strings use (only the em dash falls through to the system),
// so both scripts come from the same file; heavier M3 styles get synthesized bold from it.
private val MuktiFontFamily = FontFamily(
    Font(R.font.onest),
)

// Onest ships one weight, so Material 3's Medium (500) "emphasized" styles draw with the same
// Regular face and read too light — most visible on top-bar titles and the hero heading. Bold
// (700) is the threshold where Compose synthesizes weight, so the emphasized headline and title
// styles are re-declared at 700; body and label styles keep their stock weight so hierarchy holds.
private val baseTypography = Typography(fontFamily = MuktiFontFamily)

internal val MuktiTypography = Typography(
    fontFamily = MuktiFontFamily,
    displayLargeEmphasized = baseTypography.displayLargeEmphasized.copy(fontWeight = FontWeight.Bold),
    headlineLargeEmphasized = baseTypography.headlineLargeEmphasized.copy(fontWeight = FontWeight.Bold),
    headlineMediumEmphasized = baseTypography.headlineMediumEmphasized.copy(fontWeight = FontWeight.Bold),
    headlineSmallEmphasized = baseTypography.headlineSmallEmphasized.copy(fontWeight = FontWeight.Bold),
    titleLargeEmphasized = baseTypography.titleLargeEmphasized.copy(fontWeight = FontWeight.Bold),
    titleMediumEmphasized = baseTypography.titleMediumEmphasized.copy(fontWeight = FontWeight.Bold),
    titleSmallEmphasized = baseTypography.titleSmallEmphasized.copy(fontWeight = FontWeight.Bold),
)
