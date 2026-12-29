package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette directly from The Memories SVG logo
val MemoryViolet = Color(0xFF6A3DF0)
val MemoryVioletMid = Color(0xFF4F27B8)
val MemoryVioletDark = Color(0xFF5328D6)
val MemoryIndigo = Color(0xFF23164E)
val MemoryLavenderSoft = Color(0xFFE9E2FF)
val MemoryLavenderBg = Color(0xFFF3EFFD)
val MemoryLavenderSurface = Color(0xFFEDE7FC)

val VoiceCoral = Color(0xFFFF6F59)
val VoiceCoralDark = Color(0xFFE04C36)
val VoiceCoralSoft = Color(0xFFFFE7E2)

val WarmPeach = Color(0xFFFFB4A2)
val WarmPeachSoft = Color(0xFFFFF0EC)
val SunGold = Color(0xFFFFC14D)
val SunGoldSoft = Color(0xFFFFF4DC)

val MintSoft = Color(0xFFE0F7EE)
val MintAccent = Color(0xFF13865B)
val SkySoft = Color(0xFFE2F0FF)
val SkyAccent = Color(0xFF1864C4)

// Light Neutrals — softer lavender canvas so crisp white cards pop with real depth
val LightBackground = Color(0xFFF3EFFD)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE8E1FA)
val LightOnBackground = Color(0xFF1B1233)
val LightOnSurface = Color(0xFF1B1233)
val LightOnSurfaceVariant = Color(0xFF5E537D)
val LightOutline = Color(0xFFD5CBEF)
val LightOutlineVariant = Color(0xFFE6DFFA)

// Dark Neutrals
val DarkBackground = Color(0xFF120C24)
val DarkSurface = Color(0xFF1D1536)
val DarkSurfaceVariant = Color(0xFF2A1F4A)
val DarkPrimary = Color(0xFFC1ACFF)
val DarkPrimaryContainer = Color(0xFF3E268A)
val DarkOnPrimaryContainer = Color(0xFFEDE6FF)
val DarkSecondary = Color(0xFFFF8C7A)
val DarkSecondaryContainer = Color(0xFF5E2118)
val DarkOnSecondaryContainer = Color(0xFFFFDFD9)
val DarkOnBackground = Color(0xFFF5F1FF)
val DarkOnSurface = Color(0xFFF5F1FF)
val DarkOnSurfaceVariant = Color(0xFFC4B9E0)
val DarkOutline = Color(0xFF493C6E)
val DarkOutlineVariant = Color(0xFF312650)

// Semantic colors for Note Cards (light & dark compatible lookup)
val NoteColorWhite = Color(0xFFFFFFFF)
val NoteColorLavender = Color(0xFFEDE6FF)
val NoteColorPeach = Color(0xFFFFECE6)
val NoteColorGold = Color(0xFFFFF3D4)
val NoteColorMint = Color(0xFFE0F5EC)
val NoteColorSky = Color(0xFFE3F0FF)

val NoteColorDarkWhite = Color(0xFF251C42)
val NoteColorDarkLavender = Color(0xFF33235C)
val NoteColorDarkPeach = Color(0xFF472525)
val NoteColorDarkGold = Color(0xFF423418)
val NoteColorDarkMint = Color(0xFF183D32)
val NoteColorDarkSky = Color(0xFF19324D)

fun noteCardColor(colorKey: String, isDark: Boolean): Color = when (colorKey) {
    "lavender" -> if (isDark) NoteColorDarkLavender else NoteColorLavender
    "peach" -> if (isDark) NoteColorDarkPeach else NoteColorPeach
    "gold" -> if (isDark) NoteColorDarkGold else NoteColorGold
    "mint" -> if (isDark) NoteColorDarkMint else NoteColorMint
    "sky" -> if (isDark) NoteColorDarkSky else NoteColorSky
    else -> if (isDark) NoteColorDarkWhite else NoteColorWhite
}
