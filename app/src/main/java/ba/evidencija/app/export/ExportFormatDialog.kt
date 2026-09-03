package ba.evidencija.app.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExportFormatDialog(

    onDismiss: () -> Unit,

    onExportPdf: () -> Unit,

    onExportPng: () -> Unit,

    onExportExcel: () -> Unit

) {

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest =
            onDismiss,

        title = {

            Text(
                "Izvoz evidencije"
            )

        },

        text = {

            Column(

                modifier =
                    Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(
                        10.dp
                    )

            ) {

                OutlinedButton(

                    onClick =
                        onExportPdf,

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Text(
                        "PDF – A4 dokument"
                    )

                }

                OutlinedButton(

                    onClick =
                        onExportPng,

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Text(
                        "PNG – slika"
                    )

                }

                OutlinedButton(

                    onClick =
                        onExportExcel,

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Text(
                        "Excel – XLSX dokument"
                    )

                }

            }

        },

        confirmButton = {},

        dismissButton = {

            TextButton(

                onClick =
                    onDismiss,

                modifier =
                    Modifier.padding(
                        end = 4.dp
                    )

            ) {

                Text("Odustani")

            }

        }

    )
}