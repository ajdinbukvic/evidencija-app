package ba.evidencija.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.backup.BackupFile
import ba.evidencija.app.data.backup.DatabaseBackupManager
import ba.evidencija.app.data.backup.GoogleDriveBackupManager
import ba.evidencija.app.data.preferences.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    application: Application,
    private val databaseBackupManager: DatabaseBackupManager,
    private val googleDriveBackupManager: GoogleDriveBackupManager
) : AndroidViewModel(application) {

    private val settingsDataStore =
        SettingsDataStore(
            application.applicationContext
        )


    private val _isBackingUp =
        MutableStateFlow(false)

    val isBackingUp: StateFlow<Boolean> =
        _isBackingUp.asStateFlow()


    private val _lastBackup =
        MutableStateFlow<BackupFile?>(null)

    val lastBackup: StateFlow<BackupFile?> =
        _lastBackup.asStateFlow()


    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()



    private val _googleDriveBackupCompleted =
        MutableStateFlow(false)

    val googleDriveBackupCompleted:
            StateFlow<Boolean> =
        _googleDriveBackupCompleted
            .asStateFlow()



    fun createBackup() {

        if (_isBackingUp.value) {
            return
        }

        viewModelScope.launch {

            _isBackingUp.value = true
            _error.value = null
            _googleDriveBackupCompleted.value = false



            databaseBackupManager
                .createBackup()

                .onSuccess { backup ->


                    _lastBackup.value =
                        backup



                    val googleDriveFolderUri =
                        settingsDataStore
                            .googleDriveFolderUri
                            .first()



                    if (
                        googleDriveFolderUri.isNullOrBlank()
                    ) {

                        return@onSuccess
                    }



                    googleDriveBackupManager
                        .uploadBackup(
                            folderUri =
                                googleDriveFolderUri,

                            backupFile =
                                backup
                        )
                        .onSuccess {

                            _googleDriveBackupCompleted.value =
                                true
                        }
                        .onFailure { exception ->


                            _error.value =
                                "Lokalni backup je uspješno kreiran, ali Google Drive backup nije uspio: " +
                                        (
                                                exception.message
                                                    ?: "Nepoznata greška."
                                                )
                        }
                }

                .onFailure { exception ->

                    _error.value =
                        exception.message
                            ?: "Greška prilikom kreiranja backupa."
                }


            _isBackingUp.value = false
        }
    }



    fun clearError() {

        _error.value = null
    }



    fun consumeGoogleDriveBackupCompleted() {

        _googleDriveBackupCompleted.value =
            false
    }
}