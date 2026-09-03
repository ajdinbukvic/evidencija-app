package ba.evidencija.app.data.backup

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.sqlite.db.SupportSQLiteDatabase
import ba.evidencija.app.data.local.database.EvidencijaDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: EvidencijaDatabase
) {

    companion object {

        private const val BACKUP_FOLDER = "Evidencija"

        private val FILE_DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                "dd_MM_yyyy_HH_mm_ss"
            )
    }

    suspend fun createBackup(): Result<BackupFile> =
        withContext(Dispatchers.IO) {

            runCatching {

                if (!databaseHasData()) {

                    throw IllegalStateException(
                        "Nije moguće kreirati sigurnosnu kopiju jer nema podataka."
                    )
                }


                val timestamp =
                    LocalDateTime
                        .now()
                        .format(FILE_DATE_FORMAT)

                val backupName =
                    "evidencija_$timestamp"

                val folderName =
                    backupName

                val databaseFileName =
                    "$backupName.db"

                val jsonFileName =
                    "$backupName.json"


                val temporaryDirectory =
                    File(
                        context.cacheDir,
                        "backup_temp"
                    )

                if (!temporaryDirectory.exists()) {

                    val created =
                        temporaryDirectory.mkdirs()

                    if (!created &&
                        !temporaryDirectory.exists()
                    ) {

                        throw IllegalStateException(
                            "Nije moguće kreirati privremeni backup folder."
                        )
                    }
                }


                val temporaryDatabaseFile =
                    File(
                        temporaryDirectory,
                        databaseFileName
                    )

                if (temporaryDatabaseFile.exists()) {
                    temporaryDatabaseFile.delete()
                }



                val sqliteDatabase =
                    database
                        .openHelper
                        .writableDatabase



                val escapedPath =
                    temporaryDatabaseFile
                        .absolutePath
                        .replace(
                            "'",
                            "''"
                        )

                sqliteDatabase.execSQL(
                    "VACUUM INTO '$escapedPath'"
                )



                if (!temporaryDatabaseFile.exists()) {

                    throw IllegalStateException(
                        "DB backup nije kreiran."
                    )
                }

                if (temporaryDatabaseFile.length() == 0L) {

                    throw IllegalStateException(
                        "DB backup je prazan."
                    )
                }



                val temporaryJsonFile =
                    File(
                        temporaryDirectory,
                        jsonFileName
                    )

                if (temporaryJsonFile.exists()) {
                    temporaryJsonFile.delete()
                }

                createJsonBackup(
                    database = sqliteDatabase,
                    jsonFile = temporaryJsonFile,
                    timestamp = timestamp,
                    databaseFileName = databaseFileName
                )



                if (!temporaryJsonFile.exists()) {

                    throw IllegalStateException(
                        "JSON backup nije kreiran."
                    )
                }

                if (temporaryJsonFile.length() == 0L) {

                    throw IllegalStateException(
                        "JSON backup je prazan."
                    )
                }




                val databaseUri =
                    saveFileToMediaStore(
                        file = temporaryDatabaseFile,
                        fileName = databaseFileName,
                        folderName = folderName
                    )



                val jsonUri =
                    saveFileToMediaStore(
                        file = temporaryJsonFile,
                        fileName = jsonFileName,
                        folderName = folderName
                    )



                temporaryDatabaseFile.delete()
                temporaryJsonFile.delete()



                BackupFile(
                    folderName = folderName,
                    databaseFileName = databaseFileName,
                    jsonFileName = jsonFileName,
                    databaseUri = databaseUri,
                    jsonUri = jsonUri
                )
            }
        }


    private fun saveFileToMediaStore(
        file: File,
        fileName: String,
        folderName: String
    ): Uri {



        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {

            throw IllegalStateException(
                "Spremanje backupa u Documents folder zahtijeva Android 10 ili noviji."
            )
        }


        val resolver =
            context.contentResolver


        val relativePath =
            "Documents/$BACKUP_FOLDER/$folderName/"


        val mimeType =
            when {

                fileName.endsWith(".db") ->
                    "application/octet-stream"

                fileName.endsWith(".json") ->
                    "application/json"

                else ->
                    "application/octet-stream"
            }


        val values =
            ContentValues().apply {

                put(
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    fileName
                )

                put(
                    MediaStore.Files.FileColumns.MIME_TYPE,
                    mimeType
                )

                put(
                    MediaStore.Files.FileColumns.RELATIVE_PATH,
                    relativePath
                )
            }


        val collection =
            MediaStore.Files.getContentUri(
                MediaStore.VOLUME_EXTERNAL_PRIMARY
            )


        val uri =
            resolver.insert(
                collection,
                values
            )
                ?: throw IllegalStateException(
                    "Nije moguće kreirati fajl $fileName."
                )


        try {

            resolver
                .openOutputStream(uri)
                ?.use { outputStream ->

                    file.inputStream().use { inputStream ->

                        inputStream.copyTo(
                            outputStream
                        )
                    }
                }
                ?: throw IllegalStateException(
                    "Nije moguće otvoriti fajl za upis: $fileName"
                )

        } catch (exception: Exception) {


            resolver.delete(
                uri,
                null,
                null
            )

            throw exception
        }
        return uri
    }


    private fun createJsonBackup(
        database: SupportSQLiteDatabase,
        jsonFile: File,
        timestamp: String,
        databaseFileName: String
    ) {

        val root =
            JSONObject()



        root.put(
            "backupType",
            "evidencija_database"
        )

        root.put(
            "createdAt",
            timestamp
        )

        root.put(
            "databaseFile",
            databaseFileName
        )

        root.put(
            "databaseVersion",
            4
        )



        val tables =
            JSONArray()


        val cursor =
            database.query(
                """
            SELECT name
            FROM sqlite_master
            WHERE type = 'table'
            AND name NOT LIKE 'sqlite_%'
            ORDER BY name
            """
            )


        cursor.use {

            val nameIndex =
                it.getColumnIndex("name")


            while (it.moveToNext()) {

                val tableName =
                    it.getString(nameIndex)



                if (
                    tableName ==
                    "room_master_table"
                ) {
                    continue
                }


                tables.put(
                    exportTable(
                        database,
                        tableName
                    )
                )
            }
        }


        root.put(
            "tables",
            tables
        )



        jsonFile.writeText(
            root.toString(2),
            Charsets.UTF_8
        )
    }


    private fun exportTable(
        database: SupportSQLiteDatabase,
        tableName: String
    ): JSONObject {

        val tableObject =
            JSONObject()


        tableObject.put(
            "name",
            tableName
        )


        val rows =
            JSONArray()


        val cursor =
            database.query(
                "SELECT * FROM `$tableName`"
            )


        cursor.use {

            while (it.moveToNext()) {

                val row =
                    JSONObject()


                for (
                columnIndex
                in 0 until it.columnCount
                ) {

                    val columnName =
                        it.getColumnName(
                            columnIndex
                        )


                    if (
                        it.isNull(columnIndex)
                    ) {

                        row.put(
                            columnName,
                            JSONObject.NULL
                        )

                        continue
                    }


                    when (
                        it.getType(columnIndex)
                    ) {

                        Cursor.FIELD_TYPE_INTEGER -> {

                            row.put(
                                columnName,
                                it.getLong(
                                    columnIndex
                                )
                            )
                        }


                        Cursor.FIELD_TYPE_FLOAT -> {

                            row.put(
                                columnName,
                                it.getDouble(
                                    columnIndex
                                )
                            )
                        }


                        Cursor.FIELD_TYPE_STRING -> {

                            row.put(
                                columnName,
                                it.getString(
                                    columnIndex
                                )
                            )
                        }


                        Cursor.FIELD_TYPE_BLOB -> {

                            row.put(
                                columnName,
                                "[BLOB]"
                            )
                        }


                        else -> {

                            row.put(
                                columnName,
                                it.getString(
                                    columnIndex
                                )
                            )
                        }
                    }
                }


                rows.put(row)
            }
        }


        tableObject.put(
            "rowCount",
            rows.length()
        )

        tableObject.put(
            "rows",
            rows
        )


        return tableObject
    }
    suspend fun databaseHasData(): Boolean =
        withContext(Dispatchers.IO) {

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

            return@withContext (
                    workerCount > 0 ||
                            reportCount > 0 ||
                            monthlyWorkerCount > 0 ||
                            workEntryCount > 0
                    )
        }

}
