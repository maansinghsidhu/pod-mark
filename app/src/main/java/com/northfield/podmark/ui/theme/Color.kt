package com.northfield.podmark.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand Studio Tokens (DESIGN_IDENTITY.md)
val TallyRedBright = Color(0xFFFF4D4F)
val TallyRedAccessibleLight = Color(0xFFB71C1C)
val CueIndigoBright = Color(0xFF5B6CFF)
val CueIndigoLight = Color(0xFF3949AB)
val CueIndigoDark = Color(0xFF7B89FF)
val BroadcastEmeraldLight = Color(0xFF15803D)
val BroadcastEmeraldDark = Color(0xFF34D399)
val AmberCautionLight = Color(0xFFB45309)
val AmberCautionDark = Color(0xFFFBBF24)

val LightSurfaceBase = Color(0xFFF8F9FC)
val LightSurfaceLow = Color(0xFFF1F3F8)
val LightSurfaceContainer = Color(0xFFE9ECF4)
val LightSurfaceHigh = Color(0xFFDFE4EE)
val LightOnSurface = Color(0xFF111318)
val LightOnSurfaceVariant = Color(0xFF454A59)

val DarkSurfaceBase = Color(0xFF111318)
val DarkSurfaceLow = Color(0xFF181B22)
val DarkSurfaceContainer = Color(0xFF1F232C)
val DarkSurfaceHigh = Color(0xFF282D38)
val DarkOnSurface = Color(0xFFF3F5FA)
val DarkOnSurfaceVariant = Color(0xFFB6BDCE)

val PodMarkLightColorScheme = lightColorScheme(
    primary = TallyRedAccessibleLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2E2),
    onPrimaryContainer = Color(0xFF410002),
    secondary = CueIndigoLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E6FF),
    onSecondaryContainer = Color(0xFF0A145A),
    tertiary = BroadcastEmeraldLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD9F7E4),
    onTertiaryContainer = Color(0xFF042D14),
    background = LightSurfaceBase,
    onBackground = LightOnSurface,
    surface = LightSurfaceBase,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD5DCE8),
    outline = Color(0xFF707687),
    outlineVariant = Color(0xFFC5CCD9),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

val PodMarkDarkColorScheme = darkColorScheme(
    primary = TallyRedBright,
    onPrimary = DarkSurfaceBase,
    primaryContainer = Color(0xFF5A1517),
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = CueIndigoDark,
    onSecondary = DarkSurfaceBase,
    secondaryContainer = Color(0xFF25306F),
    onSecondaryContainer = Color(0xFFDCE1FF),
    tertiary = BroadcastEmeraldDark,
    onTertiary = Color(0xFF06281A),
    tertiaryContainer = Color(0xFF0B422B),
    onTertiaryContainer = Color(0xFFBDF7DA),
    background = DarkSurfaceBase,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceBase,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0B0D11),
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF323846),
    outline = Color(0xFF8B93A7),
    outlineVariant = Color(0xFF363C4B),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)
