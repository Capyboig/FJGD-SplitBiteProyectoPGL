package com.francisco.splitbite.ui.theme

import androidx.compose.ui.graphics.Color

val CreamBackground = Color(0xFFF7F3EC)
val CardSurface = Color(0xFFFFFFFF)
val CardBorder = Color(0xFFEBE4D8)
val SoftContainerBg = Color(0xFFF3EFE7)

val DarkHeroCard = Color(0xFF24231F)
val DarkHeroChip = Color(0xFF383630)

val TerracottaPrimary = Color(0xFFC85A38)
val TerracottaSoftBg = Color(0xFFFAECE6)
val TerracottaText = Color(0xFFBC4E2C)

val SageGreen = Color(0xFF237A57)
val SageSoftBg = Color(0xFFE3F3EC)

val AmberWarningBg = Color(0xFFFCF4DF)
val AmberWarningBorder = Color(0xFFF0DFB4)
val AmberWarningText = Color(0xFF8C6216)

val NeutralPillBg = Color(0xFFEFECE6)
val TextPrimary = Color(0xFF1F1E1B)
val TextSecondary = Color(0xFF78736A)

/**
 * Pastel background and foreground color pair for participant avatars.
 */
data class AvatarColorPair(
    val background: Color,
    val content: Color
)

val AvatarPalette: List<AvatarColorPair> = listOf(
    AvatarColorPair(background = Color(0xFFF2D7D0), content = Color(0xFF9F4B37)),
    AvatarColorPair(background = Color(0xFFD3E6DF), content = Color(0xFF286953)),
    AvatarColorPair(background = Color(0xFFEFE0B9), content = Color(0xFF886419)),
    AvatarColorPair(background = Color(0xFFDEDCD6), content = Color(0xFF5B5852)),
    AvatarColorPair(background = Color(0xFFDDE4F2), content = Color(0xFF385386)),
    AvatarColorPair(background = Color(0xFFEBDDF0), content = Color(0xFF6B3E7D))
)
