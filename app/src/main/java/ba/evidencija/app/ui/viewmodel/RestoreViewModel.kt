package ba.evidencija.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.backup.DatabaseRestoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestoreViewModel @Inject constructor(
    private val databaseRestoreManager: DatabaseRestoreManager
) : ViewModel() {

    private val _isRestoring =
        MutableStateFlow(false)

    val isRestoring: StateFlow<Boolean> =
        _isRestoring.asStateFlow()

    private val _selectedBackup =
        MutableStateFlow<Uri?>(null)

    val selectedBackup: StateFlow<Uri?> =
        _selectedBackup.asStateFlow()

    private val _message =
        MutableStateFlow<String?>(null)

    val message: StateFlow<String?> =
        _message.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()

    private val _restoreCompleted =
        MutableStateFlow(false)

    val restoreCompleted: StateFlow<Boolean> =
        _restoreCompleted.asStateFlow()

    fun consumeRestoreCompleted() {

        _restoreCompleted.value = false
    }

    fun selectBackup(
        uri: Uri
    ) {

        _selectedBackup.value =
            uri

        _error.value = null
        _message.value = null
    }

    fun restoreBackup() {

        val uri =
            _selectedBackup.value
                ?: return

        if (_isRestoring.value) {
            return
        }

        viewModelScope.launch {

            _isRestoring.value = true
            _error.value = null
            _message.value = null
            _restoreCompleted.value = false

            databaseRestoreManager
                .restoreDatabaseFromUri(
                    uri
                )
                .onSuccess { safetyBackup ->

                    if (safetyBackup != null) {

                        _message.value =
                            "Trenutno stanje je sačuvano prije restore-a."
                    }

                    _restoreCompleted.value =
                        true
                }
                .onFailure { exception ->

                    _error.value =
                        exception.message
                            ?: "Greška prilikom vraćanja sigurnosne kopije."
                }

            _isRestoring.value = false
        }
    }

    fun clearSelection() {

        _selectedBackup.value =
            null
    }

    fun clearMessages() {

        _message.value = null
        _error.value = null
    }
}