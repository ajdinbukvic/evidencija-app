package ba.evidencija.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.preferences.AppTheme
import ba.evidencija.app.data.preferences.DefaultView
import ba.evidencija.app.data.preferences.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val settingsDataStore =
        SettingsDataStore(
            application.applicationContext
        )

    val defaultView: StateFlow<DefaultView> =
        settingsDataStore
            .defaultView
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                DefaultView.DAILY
            )

    val autoIncludeActiveWorkers:
            StateFlow<Boolean> =
        settingsDataStore
            .autoIncludeActiveWorkers
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                false
            )

    val appTheme: StateFlow<AppTheme> =
        settingsDataStore
            .appTheme
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                AppTheme.SYSTEM
            )

    val googleDriveFolderUri: StateFlow<String?> =
        settingsDataStore
            .googleDriveFolderUri
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                null
            )

    fun setDefaultView(
        view: DefaultView
    ) {

        viewModelScope.launch {

            settingsDataStore
                .setDefaultView(view)
        }
    }

    fun setAutoIncludeActiveWorkers(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsDataStore
                .setAutoIncludeActiveWorkers(
                    enabled
                )
        }
    }

    fun setAppTheme(
        theme: AppTheme
    ) {

        viewModelScope.launch {

            settingsDataStore
                .setAppTheme(theme)
        }
    }

    fun setGoogleDriveFolderUri(
        uri: String?
    ) {

        viewModelScope.launch {

            settingsDataStore
                .setGoogleDriveFolderUri(uri)
        }
    }
}