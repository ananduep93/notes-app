package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Keep brand primary
val KeepYellow = Color(0xFFFBBC04)
val KeepYellowDark = Color(0xFFE37400)
val KeepYellowLight = Color(0xFFFFF475)
val KeepSurfaceDark = Color(0xFF202124)
val KeepCardDarkDefault = Color(0xFF252629)
val KeepBorderDark = Color(0xFF5F6368)
val KeepBorderLight = Color(0xFFE0E0E0)

data class KeepNoteColor(
    val index: Int,
    val name: String,
    val swatchColor: Color,
    val lightBg: Color,
    val darkBg: Color,
    val lightBorder: Color = Color.Transparent,
    val darkBorder: Color = Color.Transparent
)

val KeepColorPalette = listOf(
    KeepNoteColor(
        index = 0,
        name = "Default",
        swatchColor = Color(0xFFFFFFFF),
        lightBg = Color(0xFFFFFFFF),
        darkBg = Color(0xFF252629),
        lightBorder = Color(0xFFE0E0E0),
        darkBorder = Color(0xFF5F6368)
    ),
    KeepNoteColor(
        index = 1,
        name = "Coral",
        swatchColor = Color(0xFFF28B82),
        lightBg = Color(0xFFFEEBE9),
        darkBg = Color(0xFF5C2B29),
        lightBorder = Color(0xFFF8C0BA),
        darkBorder = Color(0xFF8A3D3B)
    ),
    KeepNoteColor(
        index = 2,
        name = "Peach",
        swatchColor = Color(0xFFFBBC04),
        lightBg = Color(0xFFFFF4E5),
        darkBg = Color(0xFF614A19),
        lightBorder = Color(0xFFFFD8A8),
        darkBorder = Color(0xFF8A6C28)
    ),
    KeepNoteColor(
        index = 3,
        name = "Sand",
        swatchColor = Color(0xFFFFF475),
        lightBg = Color(0xFFFEF9E7),
        darkBg = Color(0xFF635D19),
        lightBorder = Color(0xFFFFF08A),
        darkBorder = Color(0xFF8F8628)
    ),
    KeepNoteColor(
        index = 4,
        name = "Mint",
        swatchColor = Color(0xFFCCFF90),
        lightBg = Color(0xFFE6F4EA),
        darkBg = Color(0xFF345920),
        lightBorder = Color(0xFFBCE7C9),
        darkBorder = Color(0xFF4C8030)
    ),
    KeepNoteColor(
        index = 5,
        name = "Sage",
        swatchColor = Color(0xFFA7FFEB),
        lightBg = Color(0xFFE0F2F1),
        darkBg = Color(0xFF16504B),
        lightBorder = Color(0xFFB2DFDB),
        darkBorder = Color(0xFF23756E)
    ),
    KeepNoteColor(
        index = 6,
        name = "Fog",
        swatchColor = Color(0xFFCBF0F8),
        lightBg = Color(0xFFE8F0FE),
        darkBg = Color(0xFF1E3A5F),
        lightBorder = Color(0xFFC2D7FF),
        darkBorder = Color(0xFF2F568C)
    ),
    KeepNoteColor(
        index = 7,
        name = "Storm",
        swatchColor = Color(0xFFAECBFA),
        lightBg = Color(0xFFE1E8F7),
        darkBg = Color(0xFF284255),
        lightBorder = Color(0xFFC0D5FA),
        darkBorder = Color(0xFF3A5E7A)
    ),
    KeepNoteColor(
        index = 8,
        name = "Dusk",
        swatchColor = Color(0xFFD7AEFB),
        lightBg = Color(0xFFF3E8FD),
        darkBg = Color(0xFF42275E),
        lightBorder = Color(0xFFE1C8FB),
        darkBorder = Color(0xFF633B8C)
    ),
    KeepNoteColor(
        index = 9,
        name = "Blossom",
        swatchColor = Color(0xFFFDCFE8),
        lightBg = Color(0xFFFCE8E6),
        darkBg = Color(0xFF5C223E),
        lightBorder = Color(0xFFF8CADC),
        darkBorder = Color(0xFF85355B)
    ),
    KeepNoteColor(
        index = 10,
        name = "Clay",
        swatchColor = Color(0xFFE6C9A8),
        lightBg = Color(0xFFF1EFEA),
        darkBg = Color(0xFF442F19),
        lightBorder = Color(0xFFDFD7CA),
        darkBorder = Color(0xFF66482A)
    ),
    KeepNoteColor(
        index = 11,
        name = "Chalk",
        swatchColor = Color(0xFFE8EAED),
        lightBg = Color(0xFFF1F3F4),
        darkBg = Color(0xFF3C4043),
        lightBorder = Color(0xFFDADCE0),
        darkBorder = Color(0xFF5F6368)
    )
)

fun getKeepColor(index: Int): KeepNoteColor {
    return KeepColorPalette.getOrNull(index) ?: KeepColorPalette[0]
}

@Composable
fun KeepNoteColor.cardBackground(darkTheme: Boolean = isSystemInDarkTheme()): Color {
    return if (darkTheme) darkBg else lightBg
}

@Composable
fun KeepNoteColor.cardBorder(darkTheme: Boolean = isSystemInDarkTheme()): Color {
    return if (darkTheme) darkBorder else lightBorder
}
