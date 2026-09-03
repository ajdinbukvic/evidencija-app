package ba.evidencija.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(
    name = "settings"
)

enum class DefaultView {
    DAILY,
    MONTHLY
}

enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK
}

class SettingsDataStore(
    private val context: Context
) {

    companion object {

        private val DEFAULT_VIEW =
            stringPreferencesKey("default_view")

        private val AUTO_INCLUDE_ACTIVE_WORKERS =
            booleanPreferencesKey(
                "auto_include_active_workers"
            )

        private val APP_THEME =
            stringPreferencesKey("app_theme")

        private val GOOGLE_DRIVE_FOLDER_URI =
            stringPreferencesKey(
                "google_drive_folder_uri"
            )
    }

    val defaultView: Flow<DefaultView> =
        context.settingsDataStore.data.map { preferences ->

            when (
                preferences[DEFAULT_VIEW]
            ) {

                "DAILY" ->
                    DefaultView.DAILY

                "MONTHLY" ->
                    DefaultView.MONTHLY

                else ->
                    DefaultView.DAILY
            }
        }

    val autoIncludeActiveWorkers: Flow<Boolean> =
        context.settingsDataStore.data.map { preferences ->

            preferences[
                AUTO_INCLUDE_ACTIVE_WORKERS
            ] ?: false
        }

    val appTheme: Flow<AppTheme> =
        context.settingsDataStore.data.map { preferences ->

            when (
                preferences[APP_THEME]
            ) {

                "LIGHT" ->
                    AppTheme.LIGHT

                "DARK" ->
                    AppTheme.DARK

                "SYSTEM" ->
                    AppTheme.SYSTEM

                else ->
                    AppTheme.SYSTEM
            }
        }

    val googleDriveFolderUri: Flow<String?> =
        context.settingsDataStore.data.map { preferences ->

            preferences[
                GOOGLE_DRIVE_FOLDER_URI
            ]
        }

    suspend fun setDefaultView(
        view: DefaultView
    ) {

        context.settingsDataStore.edit { preferences ->

            preferences[DEFAULT_VIEW] =
                view.name
        }
    }

    suspend fun setAutoIncludeActiveWorkers(
        enabled: Boolean
    ) {

        context.settingsDataStore.edit { preferences ->

            preferences[
                AUTO_INCLUDE_ACTIVE_WORKERS
            ] = enabled
        }
    }

    suspend fun setAppTheme(
        theme: AppTheme
    ) {

        context.settingsDataStore.edit { preferences ->

            preferences[APP_THEME] =
                theme.name
        }
    }

    suspend fun setGoogleDriveFolderUri(
        uri: String?
    ) {

        context.settingsDataStore.edit { preferences ->

            if (uri == null) {

                preferences.remove(
                    GOOGLE_DRIVE_FOLDER_URI
                )

            } else {

                preferences[
                    GOOGLE_DRIVE_FOLDER_URI
                ] = uri
            }
        }
    }
}