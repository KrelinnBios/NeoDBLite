package com.krelinnbios.neodblite.ui.theme

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** 每种主题色都提供一套浅色与深色 Material 3 配色。 */
enum class AppTheme(private val lightScheme: ColorScheme, private val darkScheme: ColorScheme) {

    GREEN(
        lightScheme = lightColorScheme(
            primary = Color(0xFF326A36), onPrimary = Color.White,
            primaryContainer = Color(0xFFB8F0B4), onPrimaryContainer = Color(0xFF002105),
            secondary = Color(0xFF50634D), onSecondary = Color.White,
            secondaryContainer = Color(0xFFD3E9CF), onSecondaryContainer = Color(0xFF0D1F0D),
            background = Color(0xFFF7FBF3), onBackground = Color(0xFF191E18),
            surface = Color(0xFFF7FBF3), onSurface = Color(0xFF191E18),
            surfaceVariant = Color(0xFFDFE8DA), onSurfaceVariant = Color(0xFF424940),
            outline = Color(0xFF72796E), error = md_error,
            surfaceDim = Color(0xFFD9E1D6), surfaceBright = Color(0xFFF7FBF3),
            surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF0F6ED),
            surfaceContainer = Color(0xFFEAF1E7), surfaceContainerHigh = Color(0xFFE4EBE1),
            surfaceContainerHighest = Color(0xFFDDE6DA)
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFF9BD49A), onPrimary = Color(0xFF06390F),
            primaryContainer = Color(0xFF1A5122), onPrimaryContainer = Color(0xFFB8F0B4),
            secondary = Color(0xFFB7CCB2), onSecondary = Color(0xFF233521),
            secondaryContainer = Color(0xFF394C37), onSecondaryContainer = Color(0xFFD3E9CF),
            background = Color(0xFF111A11), onBackground = Color(0xFFE1E8DE),
            surface = Color(0xFF192319), onSurface = Color(0xFFE1E8DE),
            surfaceVariant = Color(0xFF414C3F), onSurfaceVariant = Color(0xFFC3CFC0),
            outline = Color(0xFF8D998A), error = md_dark_error, onError = Color(0xFF690005),
            surfaceDim = Color(0xFF111A11), surfaceBright = Color(0xFF354235),
            surfaceContainerLowest = Color(0xFF0C140C), surfaceContainerLow = Color(0xFF192219),
            surfaceContainer = Color(0xFF1E281E), surfaceContainerHigh = Color(0xFF293329),
            surfaceContainerHighest = Color(0xFF344034)
        )
    ),

    TEAL(
        lightScheme = lightColorScheme(
            primary = md_primary,
            onPrimary = md_onPrimary,
            primaryContainer = md_primaryContainer,
            onPrimaryContainer = md_onPrimaryContainer,
            secondary = md_secondary,
            onSecondary = md_onSecondary,
            secondaryContainer = md_secondaryContainer,
            onSecondaryContainer = md_onSecondaryContainer,
            background = md_background,
            onBackground = md_onBackground,
            surface = md_surface,
            onSurface = md_onSurface,
            surfaceVariant = md_surfaceVariant,
            onSurfaceVariant = md_onSurfaceVariant,
            outline = md_outline,
            error = md_error,
            surfaceDim = Color(0xFFDBE1DD),
            surfaceBright = Color(0xFFFBFDFA),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF4F8F5),
            surfaceContainer = Color(0xFFEEF3EF),
            surfaceContainerHigh = Color(0xFFE8EEEA),
            surfaceContainerHighest = Color(0xFFE2E8E4)
        ),
        darkScheme = darkColorScheme(
            primary = md_dark_primary,
            onPrimary = md_dark_onPrimary,
            primaryContainer = md_dark_primaryContainer,
            onPrimaryContainer = md_dark_onPrimaryContainer,
            secondary = md_dark_secondary,
            onSecondary = md_dark_onSecondary,
            secondaryContainer = md_dark_secondaryContainer,
            onSecondaryContainer = md_dark_onSecondaryContainer,
            background = md_dark_background,
            onBackground = md_dark_onBackground,
            surface = md_dark_surface,
            onSurface = md_dark_onSurface,
            surfaceVariant = md_dark_surfaceVariant,
            onSurfaceVariant = md_dark_onSurfaceVariant,
            outline = md_dark_outline,
            error = md_dark_error,
            surfaceDim = Color(0xFF111413),
            surfaceBright = Color(0xFF363A38),
            surfaceContainerLowest = Color(0xFF0F1211),
            surfaceContainerLow = Color(0xFF1B201E),
            surfaceContainer = Color(0xFF1F2523),
            surfaceContainerHigh = Color(0xFF2A302E),
            surfaceContainerHighest = Color(0xFF353B39)
        )
    ),

    MIST_BLUE(
        darkScheme = darkColorScheme(
            primary = Color(0xFFA7C6E2),
            onPrimary = Color(0xFF0C304D),
            primaryContainer = Color(0xFF214665),
            onPrimaryContainer = Color(0xFFD0E5FA),
            secondary = Color(0xFFB6CADF),
            onSecondary = Color(0xFF213448),
            secondaryContainer = Color(0xFF364A60),
            onSecondaryContainer = Color(0xFFDCE7F3),
            background = Color(0xFF131B24),
            onBackground = Color(0xFFE4EDF7),
            surface = Color(0xFF1B2530),
            onSurface = Color(0xFFE4EDF7),
            surfaceVariant = Color(0xFF374653),
            onSurfaceVariant = Color(0xFFC3D0DD),
            outline = Color(0xFF8D9DAD),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF131B24),
            surfaceBright = Color(0xFF374959),
            surfaceContainerLowest = Color(0xFF0D141C),
            surfaceContainerLow = Color(0xFF19232D),
            surfaceContainer = Color(0xFF202B37),
            surfaceContainerHigh = Color(0xFF283644),
            surfaceContainerHighest = Color(0xFF314151)
        ),
        lightScheme = lightColorScheme(
            primary = Color(0xFF426687),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD0E5FA),
            onPrimaryContainer = Color(0xFF0C304D),
            secondary = Color(0xFF4B6075),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFDCE7F3),
            onSecondaryContainer = Color(0xFF213448),
            background = Color(0xFFF8FAFE),
            onBackground = Color(0xFF191E26),
            surface = Color(0xFFF8FAFE),
            onSurface = Color(0xFF191E26),
            surfaceVariant = Color(0xFFDFE8F2),
            onSurfaceVariant = Color(0xFF3C4A59),
            outline = Color(0xFF6A7989),
            error = md_error,
            surfaceDim = Color(0xFFD7E0EA),
            surfaceBright = Color(0xFFF8FAFE),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF1F5FB),
            surfaceContainer = Color(0xFFEAF0F8),
            surfaceContainerHigh = Color(0xFFE4EBF5),
            surfaceContainerHighest = Color(0xFFDCE6F2)
        )
    ),

    BLUE_BLACK(
        lightScheme = lightColorScheme(
            primary = Color(0xFF255A9E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD6E4FF),
            onPrimaryContainer = Color(0xFF001B3E),
            secondary = Color(0xFF4F607B),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD4E3FF),
            onSecondaryContainer = Color(0xFF10223B),
            background = Color(0xFFF8F9FF),
            onBackground = Color(0xFF191C24),
            surface = Color(0xFFF8F9FF),
            onSurface = Color(0xFF191C24),
            surfaceVariant = Color(0xFFE0E6F1),
            onSurfaceVariant = Color(0xFF424754),
            outline = Color(0xFF707784),
            error = md_error,
            surfaceDim = Color(0xFFD8DFED),
            surfaceBright = Color(0xFFF8F9FF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF2F5FB),
            surfaceContainer = Color(0xFFECF1FA),
            surfaceContainerHigh = Color(0xFFE6ECF8),
            surfaceContainerHighest = Color(0xFFDFE7F5)
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFF4EA1FF),
            onPrimary = Color(0xFF04243F),
            primaryContainer = Color(0xFF1C3A57),
            onPrimaryContainer = Color(0xFFCFE5FF),
            secondary = Color(0xFF8FC0F2),
            onSecondary = Color(0xFF06243C),
            secondaryContainer = Color(0xFF223247),
            onSecondaryContainer = Color(0xFFCFE5FF),
            background = Color(0xFF0D141D),
            onBackground = Color(0xFFE6EDF5),
            surface = Color(0xFF182332),
            onSurface = Color(0xFFE6EDF5),
            surfaceVariant = Color(0xFF223247),
            onSurfaceVariant = Color(0xFFA9BBD0),
            outline = Color(0xFF3A4A5E),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF0D141D),
            surfaceBright = Color(0xFF2A3B50),
            surfaceContainerLowest = Color(0xFF080D14),
            surfaceContainerLow = Color(0xFF141D29),
            surfaceContainer = Color(0xFF1A2735),
            surfaceContainerHigh = Color(0xFF223247),
            surfaceContainerHighest = Color(0xFF293B50)
        )
    ),

    MIDNIGHT_PURPLE(
        lightScheme = lightColorScheme(
            primary = Color(0xFF59449B),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE7DEFF),
            onPrimaryContainer = Color(0xFF210F59),
            secondary = Color(0xFF5E5677),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE9DFFC),
            onSecondaryContainer = Color(0xFF29213F),
            background = Color(0xFFFBF8FF),
            onBackground = Color(0xFF201A2B),
            surface = Color(0xFFFBF8FF),
            onSurface = Color(0xFF201A2B),
            surfaceVariant = Color(0xFFE7E1F4),
            onSurfaceVariant = Color(0xFF4A415A),
            outline = Color(0xFF796F87),
            error = md_error,
            surfaceDim = Color(0xFFE3DBF0),
            surfaceBright = Color(0xFFFBF8FF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF6F1FC),
            surfaceContainer = Color(0xFFF0EAF9),
            surfaceContainerHigh = Color(0xFFEAE3F6),
            surfaceContainerHighest = Color(0xFFE5DDF3)
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFFCFBCFF),
            onPrimary = Color(0xFF381E72),
            primaryContainer = Color(0xFF4F378B),
            onPrimaryContainer = Color(0xFFEADDFF),
            secondary = Color(0xFFCBC2DB),
            onSecondary = Color(0xFF332D41),
            secondaryContainer = Color(0xFF4A4458),
            onSecondaryContainer = Color(0xFFE8DEF8),
            background = Color(0xFF141218),
            onBackground = Color(0xFFE6E0E9),
            surface = Color(0xFF1D1B20),
            onSurface = Color(0xFFE6E0E9),
            surfaceVariant = Color(0xFF49454F),
            onSurfaceVariant = Color(0xFFCAC4D0),
            outline = Color(0xFF938F99),
            error = Color(0xFFFFB4AB),
            surfaceDim = Color(0xFF141218),
            surfaceBright = Color(0xFF3B383F),
            surfaceContainerLowest = Color(0xFF0F0D13),
            surfaceContainerLow = Color(0xFF1D1B20),
            surfaceContainer = Color(0xFF211F26),
            surfaceContainerHigh = Color(0xFF2B2930),
            surfaceContainerHighest = Color(0xFF36343B)
        )
    ),

    LAVENDER(
        darkScheme = darkColorScheme(
            primary = Color(0xFFEAAEE5),
            onPrimary = Color(0xFF4A1F48),
            primaryContainer = Color(0xFF653461),
            onPrimaryContainer = Color(0xFFFBD9F6),
            secondary = Color(0xFFDCBFD7),
            onSecondary = Color(0xFF422940),
            secondaryContainer = Color(0xFF593D55),
            onSecondaryContainer = Color(0xFFF5DFF2),
            background = Color(0xFF1D141D),
            onBackground = Color(0xFFF6E7F3),
            surface = Color(0xFF291D28),
            onSurface = Color(0xFFF6E7F3),
            surfaceVariant = Color(0xFF533C51),
            onSurfaceVariant = Color(0xFFE4CEDF),
            outline = Color(0xFFAA8FA5),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF1D141D),
            surfaceBright = Color(0xFF4D374A),
            surfaceContainerLowest = Color(0xFF170E17),
            surfaceContainerLow = Color(0xFF261B25),
            surfaceContainer = Color(0xFF2F222E),
            surfaceContainerHigh = Color(0xFF3A2938),
            surfaceContainerHighest = Color(0xFF463143)
        ),
        lightScheme = lightColorScheme(
            primary = Color(0xFF884586),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFBD9F6),
            onPrimaryContainer = Color(0xFF360D34),
            secondary = Color(0xFF735371),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF5DFF2),
            onSecondaryContainer = Color(0xFF40233D),
            background = Color(0xFFFFF8FD),
            onBackground = Color(0xFF271B26),
            surface = Color(0xFFFFF8FD),
            onSurface = Color(0xFF271B26),
            surfaceVariant = Color(0xFFF0E0EE),
            onSurfaceVariant = Color(0xFF51404F),
            outline = Color(0xFF816E7F),
            error = md_error,
            surfaceDim = Color(0xFFE9D9E6),
            surfaceBright = Color(0xFFFFF8FD),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFFBF0F9),
            surfaceContainer = Color(0xFFF8E9F6),
            surfaceContainerHigh = Color(0xFFF3E3F1),
            surfaceContainerHighest = Color(0xFFEFDCED)
        )
    ),

    SAKURA(
        darkScheme = darkColorScheme(
            primary = Color(0xFFFFADC8),
            onPrimary = Color(0xFF620C34),
            primaryContainer = Color(0xFF812749),
            onPrimaryContainer = Color(0xFFFFD9E6),
            secondary = Color(0xFFE4BDC8),
            onSecondary = Color(0xFF432833),
            secondaryContainer = Color(0xFF5A3E49),
            onSecondaryContainer = Color(0xFFFFDCE7),
            background = Color(0xFF201219),
            onBackground = Color(0xFFF5E7EC),
            surface = Color(0xFF2A1821),
            onSurface = Color(0xFFF5E7EC),
            surfaceVariant = Color(0xFF533944),
            onSurfaceVariant = Color(0xFFE2C4CF),
            outline = Color(0xFFA88B96),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF201219),
            surfaceBright = Color(0xFF50313F),
            surfaceContainerLowest = Color(0xFF190D14),
            surfaceContainerLow = Color(0xFF281820),
            surfaceContainer = Color(0xFF301C26),
            surfaceContainerHigh = Color(0xFF3C242F),
            surfaceContainerHighest = Color(0xFF482C39)
        ),
        lightScheme = lightColorScheme(
            primary = Color(0xFFB3325E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFD9E1),
            onPrimaryContainer = Color(0xFF3E001D),
            secondary = Color(0xFF75565C),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF2DDE1),
            onSecondaryContainer = Color(0xFF514347),
            background = Color(0xFFFFF8F8),
            onBackground = Color(0xFF201A1B),
            surface = Color(0xFFFFF8F8),
            onSurface = Color(0xFF201A1B),
            surfaceVariant = Color(0xFFF2DDE1),
            onSurfaceVariant = Color(0xFF514347),
            outline = Color(0xFF837377),
            error = md_error,
            surfaceDim = Color(0xFFE7D6D9),
            surfaceBright = Color(0xFFFFF8F8),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFCEFF1),
            surfaceContainer = Color(0xFFFCE9EC),
            surfaceContainerHigh = Color(0xFFF8E3E6),
            surfaceContainerHighest = Color(0xFFF2DDE1)
        )
    ),

    WINE_RED(
        lightScheme = lightColorScheme(
            primary = Color(0xFF892C2F),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFD9E4),
            onPrimaryContainer = Color(0xFF3C0019),
            secondary = Color(0xFF75545F),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF2DCE5),
            onSecondaryContainer = Color(0xFF422433),
            background = Color(0xFFFFF8FA),
            onBackground = Color(0xFF25191E),
            surface = Color(0xFFFFF8FA),
            onSurface = Color(0xFF25191E),
            surfaceVariant = Color(0xFFF1DFE7),
            onSurfaceVariant = Color(0xFF52414B),
            outline = Color(0xFF83727B),
            error = md_error,
            surfaceDim = Color(0xFFEBD6DF),
            surfaceBright = Color(0xFFFFF8FA),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFDF0F4),
            surfaceContainer = Color(0xFFFAE9EF),
            surfaceContainerHigh = Color(0xFFF6E3EA),
            surfaceContainerHighest = Color(0xFFF2DDE6)
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFFFFB4AB),
            onPrimary = Color(0xFF5A1028),
            primaryContainer = Color(0xFF79263D),
            onPrimaryContainer = Color(0xFFFFD9E2),
            secondary = Color(0xFFE3BEC5),
            onSecondary = Color(0xFF43282E),
            secondaryContainer = Color(0xFF5A3B42),
            onSecondaryContainer = Color(0xFFFFDEE4),
            background = Color(0xFF1D1116),
            onBackground = Color(0xFFF4E6E8),
            surface = Color(0xFF26161C),
            onSurface = Color(0xFFF4E6E8),
            surfaceVariant = Color(0xFF523940),
            onSurfaceVariant = Color(0xFFE2C3C9),
            outline = Color(0xFFAB8992),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF1D1116),
            surfaceBright = Color(0xFF4D3039),
            surfaceContainerLowest = Color(0xFF160C10),
            surfaceContainerLow = Color(0xFF25161C),
            surfaceContainer = Color(0xFF2D1B22),
            surfaceContainerHigh = Color(0xFF38232B),
            surfaceContainerHighest = Color(0xFF432B33)
        )
    ),

    APRICOT(
        darkScheme = darkColorScheme(
            primary = Color(0xFFFFB68E),
            onPrimary = Color(0xFF512204),
            primaryContainer = Color(0xFF743611),
            onPrimaryContainer = Color(0xFFFFDBC4),
            secondary = Color(0xFFE5C2AC),
            onSecondary = Color(0xFF462C1E),
            secondaryContainer = Color(0xFF5D4231),
            onSecondaryContainer = Color(0xFFF5DFCC),
            background = Color(0xFF20160F),
            onBackground = Color(0xFFF8E9DF),
            surface = Color(0xFF2B1D15),
            onSurface = Color(0xFFF8E9DF),
            surfaceVariant = Color(0xFF544236),
            onSurfaceVariant = Color(0xFFE0C6B6),
            outline = Color(0xFFAB8E7D),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF20160F),
            surfaceBright = Color(0xFF4B3729),
            surfaceContainerLowest = Color(0xFF19110C),
            surfaceContainerLow = Color(0xFF291C14),
            surfaceContainer = Color(0xFF302219),
            surfaceContainerHigh = Color(0xFF3C2A1F),
            surfaceContainerHighest = Color(0xFF483328)
        ),
        lightScheme = lightColorScheme(
            primary = Color(0xFF96461C),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFDBC4),
            onPrimaryContainer = Color(0xFF3C1601),
            secondary = Color(0xFF755846),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF5DFCC),
            onSecondaryContainer = Color(0xFF3D2B20),
            background = Color(0xFFFFF8F2),
            onBackground = Color(0xFF261B15),
            surface = Color(0xFFFFF8F2),
            onSurface = Color(0xFF261B15),
            surfaceVariant = Color(0xFFF2E3D9),
            onSurfaceVariant = Color(0xFF52443B),
            outline = Color(0xFF82736A),
            error = md_error,
            surfaceDim = Color(0xFFE9D8CB),
            surfaceBright = Color(0xFFFFF8F2),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFFCF1E8),
            surfaceContainer = Color(0xFFF9E9DC),
            surfaceContainerHigh = Color(0xFFF5E3D5),
            surfaceContainerHighest = Color(0xFFF0DCCD)
        )
    ),

    MILK_TEA(
        darkScheme = darkColorScheme(
            primary = Color(0xFFE7C699),
            onPrimary = Color(0xFF423015),
            primaryContainer = Color(0xFF59452A),
            onPrimaryContainer = Color(0xFFF9E1B8),
            secondary = Color(0xFFD8C4A9),
            onSecondary = Color(0xFF382D1C),
            secondaryContainer = Color(0xFF50422F),
            onSecondaryContainer = Color(0xFFEFDFC6),
            background = Color(0xFF1D1710),
            onBackground = Color(0xFFF1E7D9),
            surface = Color(0xFF261E16),
            onSurface = Color(0xFFF1E7D9),
            surfaceVariant = Color(0xFF4C4031),
            onSurfaceVariant = Color(0xFFD9CBB7),
            outline = Color(0xFFA69785),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF1D1710),
            surfaceBright = Color(0xFF44372A),
            surfaceContainerLowest = Color(0xFF17120D),
            surfaceContainerLow = Color(0xFF241C15),
            surfaceContainer = Color(0xFF2C2319),
            surfaceContainerHigh = Color(0xFF382D22),
            surfaceContainerHighest = Color(0xFF44382B)
        ),
        lightScheme = lightColorScheme(
            primary = Color(0xFF74603F),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFF9E1B8),
            onPrimaryContainer = Color(0xFF322307),
            secondary = Color(0xFF6A5B45),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFEFDFC6),
            onSecondaryContainer = Color(0xFF3B2F20),
            background = Color(0xFFFFF9F0),
            onBackground = Color(0xFF252019),
            surface = Color(0xFFFFF9F0),
            onSurface = Color(0xFF252019),
            surfaceVariant = Color(0xFFEEE3D3),
            onSurfaceVariant = Color(0xFF504639),
            outline = Color(0xFF7E7364),
            error = md_error,
            surfaceDim = Color(0xFFE4D9CA),
            surfaceBright = Color(0xFFFFF9F0),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFFCF3E5),
            surfaceContainer = Color(0xFFF6EDDE),
            surfaceContainerHigh = Color(0xFFF2E7D6),
            surfaceContainerHighest = Color(0xFFECE0CE)
        )
    ),

    GRAPHITE(
        lightScheme = lightColorScheme(
            primary = Color(0xFF4A535F),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDCE4F0),
            onPrimaryContainer = Color(0xFF19232F),
            secondary = Color(0xFF565F6C),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE0E6EF),
            onSecondaryContainer = Color(0xFF242D39),
            background = Color(0xFFF7F9FC),
            onBackground = Color(0xFF1C2026),
            surface = Color(0xFFF7F9FC),
            onSurface = Color(0xFF1C2026),
            surfaceVariant = Color(0xFFE2E7EE),
            onSurfaceVariant = Color(0xFF454C57),
            outline = Color(0xFF737B88),
            error = md_error,
            surfaceDim = Color(0xFFD8DEE7),
            surfaceBright = Color(0xFFF7F9FC),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF1F4F8),
            surfaceContainer = Color(0xFFEBF0F6),
            surfaceContainerHigh = Color(0xFFE6EBF2),
            surfaceContainerHighest = Color(0xFFE0E6EE)
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFFC9D1DE),
            onPrimary = Color(0xFF29313D),
            primaryContainer = Color(0xFF414B5A),
            onPrimaryContainer = Color(0xFFE1E8F3),
            secondary = Color(0xFFBFC4CE),
            onSecondary = Color(0xFF2F343D),
            secondaryContainer = Color(0xFF414650),
            onSecondaryContainer = Color(0xFFDFE3EA),
            background = Color(0xFF141619),
            onBackground = Color(0xFFE8EAED),
            surface = Color(0xFF1B1E23),
            onSurface = Color(0xFFE8EAED),
            surfaceVariant = Color(0xFF373C44),
            onSurfaceVariant = Color(0xFFC9CDD5),
            outline = Color(0xFF9299A5),
            error = md_dark_error,
            onError = Color(0xFF690005),
            surfaceDim = Color(0xFF141619),
            surfaceBright = Color(0xFF383D45),
            surfaceContainerLowest = Color(0xFF0F1114),
            surfaceContainerLow = Color(0xFF1B1E23),
            surfaceContainer = Color(0xFF21252B),
            surfaceContainerHigh = Color(0xFF2A2E35),
            surfaceContainerHighest = Color(0xFF343941)
        )
    );

    fun scheme(isDark: Boolean): ColorScheme = if (isDark) darkScheme else lightScheme
}

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK;

    fun isDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }
}

data class AppThemeSettings(
    val color: AppTheme = AppTheme.BLUE_BLACK,
    val mode: AppThemeMode = AppThemeMode.DARK
) {
    companion object {
        internal fun fromStored(color: String?, mode: String?, legacy: String?): AppThemeSettings {
            val previousColor = when (legacy) {
                "TEAL_LIGHT", "TEAL_DARK" -> AppTheme.TEAL
                else -> AppTheme.entries.firstOrNull { it.name == legacy } ?: AppTheme.BLUE_BLACK
            }
            val previousMode = when (legacy) {
                "TEAL_LIGHT", "SAKURA", "MIST_BLUE", "APRICOT", "LAVENDER", "MILK_TEA" -> AppThemeMode.LIGHT
                else -> AppThemeMode.DARK
            }
            return AppThemeSettings(
                color = AppTheme.entries.firstOrNull { it.name == color } ?: previousColor,
                mode = AppThemeMode.entries.firstOrNull { it.name == mode } ?: previousMode
            )
        }
    }
}

object AppThemePreference {
    private const val PREFS_NAME = "neodb_ui"
    private const val KEY_COLOR = "app_theme_color"
    private const val KEY_MODE = "app_theme_mode"
    private const val KEY_LEGACY_THEME = "app_theme"

    fun load(context: Context): AppThemeSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppThemeSettings.fromStored(
            color = prefs.getString(KEY_COLOR, null),
            mode = prefs.getString(KEY_MODE, null),
            legacy = prefs.getString(KEY_LEGACY_THEME, null)
        )
    }

    fun save(context: Context, theme: AppThemeSettings) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_COLOR, theme.color.name)
            .putString(KEY_MODE, theme.mode.name)
            .apply()
    }
}
