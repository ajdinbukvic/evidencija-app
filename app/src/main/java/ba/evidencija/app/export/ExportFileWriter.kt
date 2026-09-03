package ba.evidencija.app.export

import android.content.Context
import android.net.Uri

object ExportFileWriter {

    fun write(

        context: Context,

        uri: Uri,

        bytes: ByteArray

    ): Result<Unit> {

        return runCatching {

            context.contentResolver
                .openOutputStream(uri)
                ?.use { outputStream ->

                    outputStream.write(bytes)

                    outputStream.flush()

                }
                ?: error(
                    "Nije moguće otvoriti odabrani fajl."
                )

        }

    }
}