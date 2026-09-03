package ba.evidencija.app.ui.screens.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ba.evidencija.app.data.preferences.AppTheme
import ba.evidencija.app.data.preferences.DefaultView
import ba.evidencija.app.ui.viewmodel.BackupViewModel
import ba.evidencija.app.ui.viewmodel.RestoreViewModel
import ba.evidencija.app.ui.viewmodel.SettingsViewModel
import ba.evidencija.app.utils.AppRestartHelper

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel =
        hiltViewModel()
) {

    val defaultView by
    settingsViewModel
        .defaultView
        .collectAsState()

    val autoIncludeActiveWorkers by
    settingsViewModel
        .autoIncludeActiveWorkers
        .collectAsState()

    val appTheme by
    settingsViewModel
        .appTheme
        .collectAsState()

    val backupViewModel: BackupViewModel =
        hiltViewModel()

    val isBackingUp by
    backupViewModel
        .isBackingUp
        .collectAsState()

    val lastBackup by
    backupViewModel
        .lastBackup
        .collectAsState()

    val backupError by
    backupViewModel
        .error
        .collectAsState()

    val restoreViewModel: RestoreViewModel =
        hiltViewModel()

    val isRestoring by
    restoreViewModel
        .isRestoring
        .collectAsState()

    val selectedBackup by
    restoreViewModel
        .selectedBackup
        .collectAsState()

    val restoreCompleted by
    restoreViewModel
        .restoreCompleted
        .collectAsState()

    val context =
        LocalContext.current


    var showBackupConfirmation =
        remember {
            mutableStateOf(false)
        }


    val googleDriveFolderUri by
    settingsViewModel
        .googleDriveFolderUri
        .collectAsState()


    val folderPickerLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .OpenDocumentTree()
        ) { uri ->

            if (uri == null) {
                return@rememberLauncherForActivityResult
            }

            val takeFlags =
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION

            try {

                context.contentResolver
                    .takePersistableUriPermission(
                        uri,
                        takeFlags
                    )

                settingsViewModel
                    .setGoogleDriveFolderUri(
                        uri.toString()
                    )

                Toast.makeText(
                    context,
                    "Google Drive folder je uspješno odabran.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (exception: Exception) {

                Toast.makeText(
                    context,
                    "Nije moguće zapamtiti odabrani folder.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }


    LaunchedEffect(lastBackup) {

        lastBackup?.let {

            Toast.makeText(
                context,
                "Sigurnosna kopija je uspješno kreirana.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(backupError) {

        backupError?.let { error ->

            Toast.makeText(
                context,
                error,
                Toast.LENGTH_LONG
            ).show()
        }
    }


    LaunchedEffect(
        restoreCompleted
    ) {

        if (restoreCompleted) {

            restoreViewModel
                .consumeRestoreCompleted()

            val activity =
                context as? android.app.Activity

            if (activity != null) {

                AppRestartHelper.restart(
                    activity
                )
            }
        }
    }

    val backupFilePicker =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .OpenDocument()
        ) { uri: Uri? ->

            uri?.let {

                restoreViewModel
                    .selectBackup(it)
            }
        }


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Postavke",
            style =
                MaterialTheme
                    .typography
                    .headlineSmall,
            fontWeight =
                FontWeight.Bold
        )


        SettingsSectionTitle(
            text = "Evidencija"
        )

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                )
        ) {

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
            ) {

                Text(
                    text =
                        "Zadani prikaz evidencije",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Odaberite prikaz koji će se koristiti prilikom otvaranja evidencije.",
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                SettingsRadioOption(
                    title = "Dnevni prikaz",
                    selected =
                        defaultView ==
                                DefaultView.DAILY,
                    onClick = {

                        settingsViewModel
                            .setDefaultView(
                                DefaultView.DAILY
                            )
                    }
                )

                SettingsRadioOption(
                    title = "Mjesečni prikaz",
                    selected =
                        defaultView ==
                                DefaultView.MONTHLY,
                    onClick = {

                        settingsViewModel
                            .setDefaultView(
                                DefaultView.MONTHLY
                            )
                    }
                )
            }
        }


        SettingsSectionTitle(
            text = "Radnici"
        )

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                )
        ) {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            "Automatsko uključivanje aktivnih radnika",
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "Prilikom kreiranja mjesečnog izvještaja automatski će biti uključeni svi aktivni radnici.",
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium
                    )
                }

                Switch(
                    checked =
                        autoIncludeActiveWorkers,
                    onCheckedChange = {

                        settingsViewModel
                            .setAutoIncludeActiveWorkers(
                                it
                            )
                    },
                    colors =
                        SwitchDefaults.colors(
                            uncheckedThumbColor =
                                MaterialTheme
                                    .colorScheme
                                    .primary,

                            uncheckedTrackColor =
                                MaterialTheme
                                    .colorScheme
                                    .surface
                        )
                )
            }
        }


        SettingsSectionTitle(
            text = "Izgled"
        )

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                )
        ) {

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
            ) {

                Text(
                    text =
                        "Tema aplikacije",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                SettingsRadioOption(
                    title = "Sistemska",
                    selected =
                        appTheme ==
                                AppTheme.SYSTEM,
                    onClick = {

                        settingsViewModel
                            .setAppTheme(
                                AppTheme.SYSTEM
                            )
                    }
                )

                SettingsRadioOption(
                    title = "Svijetla",
                    selected =
                        appTheme ==
                                AppTheme.LIGHT,
                    onClick = {

                        settingsViewModel
                            .setAppTheme(
                                AppTheme.LIGHT
                            )
                    }
                )

                SettingsRadioOption(
                    title = "Tamna",
                    selected =
                        appTheme ==
                                AppTheme.DARK,
                    onClick = {

                        settingsViewModel
                            .setAppTheme(
                                AppTheme.DARK
                            )
                    }
                )
            }
        }


        SettingsSectionTitle(
            text = "Podaci i sigurnost"
        )

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                )
        ) {

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
            ) {


                Text(
                    text =
                        "Sigurnosna kopija",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Izvezite podatke aplikacije kao sigurnosnu kopiju.",
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Button(
                    modifier =
                        Modifier.fillMaxWidth(),
                    onClick = {

                        showBackupConfirmation.value =
                            true
                    },
                    enabled =
                        !isBackingUp
                ) {

                    Text(
                        if (isBackingUp)
                            "Kreiranje sigurnosne kopije..."
                        else
                            "Izvezi sigurnosnu kopiju"
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )


                Text(
                    text =
                        "Google Drive",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Odaberite folder u koji će aplikacija spremati sigurnosne kopije na Google Driveu.",
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                if (
                    googleDriveFolderUri == null
                ) {

                    Text(
                        text =
                            "Google Drive folder nije odabran.",
                        style =
                            MaterialTheme
                                .typography
                                .bodyLarge,
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )

                } else {

                    Text(
                        text =
                            "Google Drive folder je odabran.",
                        style =
                            MaterialTheme
                                .typography
                                .bodyLarge,
                        color =
                            MaterialTheme
                                .colorScheme
                                .surfaceVariant
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedButton(
                    modifier =
                        Modifier.fillMaxWidth(),
                    onClick = {

                        folderPickerLauncher
                            .launch(null)
                    }
                ) {

                    Text(
                        text =
                            if (
                                googleDriveFolderUri == null
                            )
                                "Odaberi Google Drive folder"
                            else
                                "Promijeni Google Drive folder"
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                OutlinedButton(
                    modifier =
                        Modifier.fillMaxWidth(),

                    onClick = {

                        backupFilePicker.launch(
                            arrayOf(
                                "application/octet-stream",
                                "application/x-sqlite3",
                                "application/vnd.sqlite3",
                                "*/*"
                            )
                        )
                    },

                    enabled =
                        !isRestoring
                ) {

                    Text(
                        text =
                            if (isRestoring)
                                "Vraćanje sigurnosne kopije..."
                            else
                                "Uvezi sigurnosnu kopiju"
                    )
                }
            }
        }
    }


    if (
        showBackupConfirmation.value &&
        !isBackingUp
    ) {

        AlertDialog(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface,

            onDismissRequest = {

                showBackupConfirmation.value =
                    false
            },

            title = {

                Text(
                    text =
                        "Kreiranje sigurnosne kopije"
                )
            },

            text = {

                Text(
                    text =
                        "Da li ste sigurni da želite kreirati sigurnosnu kopiju podataka?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        showBackupConfirmation.value =
                            false

                        backupViewModel
                            .createBackup()
                    }
                ) {

                    Text(
                        text = "Kreiraj"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        showBackupConfirmation.value =
                            false
                    }
                ) {

                    Text(
                        text = "Otkaži"
                    )
                }
            }
        )
    }


    if (
        selectedBackup != null &&
        !isRestoring
    ) {

        AlertDialog(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface,

            onDismissRequest = {

                restoreViewModel
                    .clearSelection()
            },

            title = {

                Text(
                    text =
                        "Vraćanje sigurnosne kopije"
                )
            },

            text = {

                Text(
                    text =
                        "Jeste li sigurni da želite vratiti odabranu sigurnosnu kopiju?\n\n" +
                                "Trenutni podaci aplikacije bit će zamijenjeni podacima iz sigurnosne kopije.\n\n" +
                                "Ako trenutna baza sadrži podatke, aplikacija će je prije restore-a automatski sačuvati kao novu sigurnosnu kopiju.\n\n" +
                                "Aplikacija će se nakon uvoza sigurnosne kopije sama restartovati, te je potrebno opet je ručno pokrenuti."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        restoreViewModel
                            .restoreBackup()
                    }
                ) {

                    Text(
                        text = "Vrati"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        restoreViewModel
                            .clearSelection()
                    }
                ) {

                    Text(
                        text = "Otkaži"
                    )
                }
            }
        )
    }

}

@Composable
private fun SettingsSectionTitle(
    text: String
) {

    Text(
        text = text,
        style =
            MaterialTheme
                .typography
                .titleLarge,
        fontWeight =
            FontWeight.Bold
    )

}

@Composable
private fun SettingsRadioOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 4.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        RadioButton(
            selected = selected,
            onClick = onClick
        )

        Text(
            text = title,
            modifier =
                Modifier.padding(
                    start = 8.dp
                ),
            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )
    }

}
