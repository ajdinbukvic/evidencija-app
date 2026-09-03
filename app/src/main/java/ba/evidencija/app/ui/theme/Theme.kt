package ba.evidencija.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import ba.evidencija.app.data.preferences.AppTheme

private val DarkColorScheme = darkColorScheme(

    primary = PrimaryBlueLight,

    onPrimary = androidx.compose.ui.graphics.Color.White,

    secondary = VacationBlue,

    onSecondary = androidx.compose.ui.graphics.Color.Black,

    tertiary = SickYellow,

    onTertiary = androidx.compose.ui.graphics.Color.Black,

    background = ColorDarkBackground,

    surface = ColorDarkSurface,

    onBackground = androidx.compose.ui.graphics.Color.White,

    onSurface = androidx.compose.ui.graphics.Color.White,

    surfaceVariant = WorkGreen

)


private val LightColorScheme = lightColorScheme(

    primary = PrimaryBlue,

    onPrimary = androidx.compose.ui.graphics.Color.White,

    secondary = VacationBlue,

    tertiary = SickYellow,

    background = BackgroundLight,

    surface = SurfaceLight,

    onBackground = TextDark,

    onSurface = TextDark,

    surfaceVariant = WorkGreen
)



@Composable
fun EvidencijaTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    val darkTheme = when (appTheme) {

        AppTheme.SYSTEM ->
            isSystemInDarkTheme()

        AppTheme.LIGHT ->
            false

        AppTheme.DARK ->
            true
    }

    val colorScheme = when {

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme)
                dynamicDarkColorScheme(context)
            else
                dynamicLightColorScheme(context)
        }

        darkTheme ->
            DarkColorScheme

        else ->
            LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}