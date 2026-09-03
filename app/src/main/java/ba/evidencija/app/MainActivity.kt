package ba.evidencija.app


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import ba.evidencija.app.ui.navigation.AppNavigation
import ba.evidencija.app.ui.theme.EvidencijaTheme
import ba.evidencija.app.ui.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)


        setContent {

            val settingsViewModel: SettingsViewModel =
                hiltViewModel()

            val appTheme by
            settingsViewModel
                .appTheme
                .collectAsState()

            EvidencijaTheme(
                appTheme = appTheme
            ) {

                AppNavigation()
            }
        }

    }

}