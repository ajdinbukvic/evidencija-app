package ba.evidencija.app.data.backup

import android.net.Uri

data class BackupFile(
    val folderName: String,
    val databaseFileName: String,
    val jsonFileName: String,
    val databaseUri: Uri,
    val jsonUri: Uri
)