package ba.evidencija.app.data.backup

import android.content.Context
import android.net.Uri
import ba.evidencija.app.data.local.database.EvidencijaDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseRestoreManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: EvidencijaDatabase,
    private val databaseBackupManager: DatabaseBackupManager
) {

    suspend fun restoreDatabase(
        backupFile: File
    ): Result<BackupFile?> =
        withContext(Dispatchers.IO) {

            runCatching {


                if (!backupFile.exists()) {

                    throw IllegalArgumentException(
                        "Backup fajl ne postoji."
                    )
                }

                if (!backupFile.isFile) {

                    throw IllegalArgumentException(
                        "Odabrani backup nije fajl."
                    )
                }

                if (backupFile.length() == 0L) {

                    throw IllegalArgumentException(
                        "Backup fajl je prazan."
                    )
                }

                if (
                    !backupFile.name
                        .lowercase()
                        .endsWith(".db")
                ) {

                    throw IllegalArgumentException(
                        "Odabrani fajl nije SQLite .db backup."
                    )
                }


                validateSqliteDatabase(
                    backupFile
                )


                val currentDatabaseFile =
                    context.getDatabasePath(
                        "evidencija_database"
                    )


                var safetyBackup: BackupFile? = null

                if (
                    currentDatabaseFile.exists() &&
                    databaseHasData()
                ) {

                    safetyBackup =
                        databaseBackupManager
                            .createBackup()
                            .getOrThrow()
                }


                database.close()


                deleteDatabaseFiles(
                    currentDatabaseFile
                )


                backupFile.copyTo(
                    currentDatabaseFile,
                    overwrite = true
                )


                if (!currentDatabaseFile.exists()) {

                    throw IllegalStateException(
                        "Restore nije uspio. Baza nije kreirana."
                    )
                }

                if (currentDatabaseFile.length() == 0L) {

                    throw IllegalStateException(
                        "Restore nije uspio. Nova baza je prazna."
                    )
                }


                safetyBackup
            }
        }


    private suspend fun databaseHasData(): Boolean {

        val workerCount =
            database
                .workerDao()
                .getAllWorkersIncludingDeletedOnce()
                .size

        val reportCount =
            database
                .monthReportDao()
                .getAllReportsOnce()
                .size

        val monthlyWorkerCount =
            database
                .monthlyWorkerDao()
                .getAllMonthlyWorkersOnce()
                .size

        val workEntryCount =
            database
                .workEntryDao()
                .getAllEntriesOnce()
                .size

        return (
                workerCount > 0 ||
                        reportCount > 0 ||
                        monthlyWorkerCount > 0 ||
                        workEntryCount > 0
                )
    }


    private fun validateSqliteDatabase(
        file: File
    ) {

        val expectedHeader =
            "SQLite format 3\u0000"

        val header =
            file
                .inputStream()
                .buffered()
                .use { input ->

                    val bytes =
                        ByteArray(
                            expectedHeader.length
                        )

                    val read =
                        input.read(bytes)

                    if (
                        read !=
                        expectedHeader.length
                    ) {

                        throw IllegalArgumentException(
                            "Backup fajl nije validna SQLite baza."
                        )
                    }

                    String(
                        bytes,
                        Charsets.ISO_8859_1
                    )
                }

        if (header != expectedHeader) {

            throw IllegalArgumentException(
                "Backup fajl nije validna SQLite baza."
            )
        }
    }


    private fun deleteDatabaseFiles(
        databaseFile: File
    ) {

        val walFile =
            File(
                databaseFile.absolutePath + "-wal"
            )

        val shmFile =
            File(
                databaseFile.absolutePath + "-shm"
            )

        val journalFile =
            File(
                databaseFile.absolutePath + "-journal"
            )

        databaseFile.delete()
        walFile.delete()
        shmFile.delete()
        journalFile.delete()
    }

    suspend fun restoreDatabaseFromUri(
        uri: Uri
    ): Result<BackupFile?> =
        withContext(Dispatchers.IO) {

            runCatching {

                val temporaryFile =
                    File(
                        context.cacheDir,
                        "restore_temp.db"
                    )

                if (temporaryFile.exists()) {
                    temporaryFile.delete()
                }

                context.contentResolver
                    .openInputStream(uri)
                    ?.use { input ->

                        temporaryFile
                            .outputStream()
                            .use { output ->

                                input.copyTo(output)
                            }
                    }
                    ?: throw IllegalStateException(
                        "Nije moguće otvoriti odabrani backup."
                    )

                try {

                    restoreDatabase(
                        temporaryFile
                    ).getOrThrow()

                } finally {

                    temporaryFile.delete()
                }
            }
        }
}