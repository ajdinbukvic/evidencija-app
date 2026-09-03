package ba.evidencija.app.data.backup

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveBackupManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun uploadBackup(
        folderUri: String,
        backupFile: BackupFile
    ): Result<Unit> =
        withContext(Dispatchers.IO) {

            runCatching {

                val parentUri =
                    Uri.parse(folderUri)

                val parentFolder =
                    DocumentFile.fromTreeUri(
                        context,
                        parentUri
                    )
                        ?: throw IllegalStateException(
                            "Odabrani Google Drive folder nije dostupan."
                        )

                if (!parentFolder.isDirectory) {

                    throw IllegalStateException(
                        "Odabrana lokacija nije folder."
                    )
                }


                val backupFolder =
                    parentFolder
                        .createDirectory(
                            backupFile.folderName
                        )
                        ?: throw IllegalStateException(
                            "Nije moguće kreirati folder backupa na Google Driveu."
                        )


                copyUriToDrive(
                    sourceUri =
                        backupFile.databaseUri,

                    targetFolder =
                        backupFolder,

                    fileName =
                        backupFile.databaseFileName,

                    mimeType =
                        "application/octet-stream"
                )


                copyUriToDrive(
                    sourceUri =
                        backupFile.jsonUri,

                    targetFolder =
                        backupFolder,

                    fileName =
                        backupFile.jsonFileName,

                    mimeType =
                        "application/json"
                )
            }
        }

    private fun copyUriToDrive(
        sourceUri: Uri,
        targetFolder: DocumentFile,
        fileName: String,
        mimeType: String
    ) {


        targetFolder
            .findFile(fileName)
            ?.delete()

        val targetFile =
            targetFolder.createFile(
                mimeType,
                fileName
            )
                ?: throw IllegalStateException(
                    "Nije moguće kreirati fajl $fileName na Google Driveu."
                )

        try {

            context.contentResolver
                .openInputStream(sourceUri)
                ?.use { input ->

                    context.contentResolver
                        .openOutputStream(
                            targetFile.uri
                        )
                        ?.use { output ->

                            input.copyTo(output)
                        }
                        ?: throw IllegalStateException(
                            "Nije moguće otvoriti fajl $fileName za upis."
                        )
                }
                ?: throw IllegalStateException(
                    "Nije moguće pročitati backup fajl."
                )

        } catch (exception: Exception) {

            targetFile.delete()

            throw exception
        }
    }
}