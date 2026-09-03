package ba.evidencija.app.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ba.evidencija.app.export.ExportLayout
import ba.evidencija.app.export.ExportOptions

@Composable
fun ExportOptionsDialog(

    onDismiss: () -> Unit,

    onGenerate: (ExportOptions) -> Unit

) {

    var layout by remember {
        mutableStateOf(ExportLayout.DAYS_AS_COLUMNS)
    }

    var colored by remember {
        mutableStateOf(true)
    }

    var includeLegend by remember {
        mutableStateOf(true)
    }

    var includeNotes by remember {
        mutableStateOf(true)
    }

    var includeTotals by remember {
        mutableStateOf(true)
    }

    var includeGeneratedDate by remember {
        mutableStateOf(true)
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {

            Text("Opcije izvoza")

        },

        text = {

            Column {

                Text(
                    "Raspored tabele",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(
                    Modifier.height(8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(

                        selected =
                            layout == ExportLayout.DAYS_AS_COLUMNS,

                        onClick = {

                            layout =
                                ExportLayout.DAYS_AS_COLUMNS

                        }

                    )

                    Text("Dani u kolonama")

                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(

                        selected =
                            layout == ExportLayout.WORKERS_AS_COLUMNS,

                        onClick = {

                            layout =
                                ExportLayout.WORKERS_AS_COLUMNS

                        }

                    )

                    Text("Radnici u kolonama")

                }

                Spacer(
                    Modifier.height(16.dp)
                )

                ExportCheckBox(

                    title = "Zadrži boje",

                    checked = colored,

                    onCheckedChange = {

                        colored = it

                    }

                )

                ExportCheckBox(

                    title = "Uključi legendu",

                    checked = includeLegend,

                    onCheckedChange = {

                        includeLegend = it

                    }

                )

                ExportCheckBox(

                    title = "Uključi bilješke",

                    checked = includeNotes,

                    onCheckedChange = {

                        includeNotes = it

                    }

                )

                ExportCheckBox(

                    title = "Prikaži ukupne sate",

                    checked = includeTotals,

                    onCheckedChange = {

                        includeTotals = it

                    }

                )

                ExportCheckBox(

                    title = "Dodaj datum izvoza",

                    checked = includeGeneratedDate,

                    onCheckedChange = {

                        includeGeneratedDate = it

                    }

                )

            }

        },

        confirmButton = {

            Button(

                onClick = {

                    onGenerate(

                        ExportOptions(

                            layout = layout,

                            colored = colored,

                            includeLegend = includeLegend,

                            includeNotes = includeNotes,

                            includeTotals = includeTotals,

                            includeGeneratedDate = includeGeneratedDate

                        )

                    )

                }

            ) {

                Text("Generiši")

            }

        },

        dismissButton = {

            TextButton(

                onClick = onDismiss

            ) {

                Text("Otkaži")

            }

        }

    )

}

@Composable
private fun ExportCheckBox(

    title: String,

    checked: Boolean,

    onCheckedChange: (Boolean) -> Unit

) {

    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Text(title)

        Checkbox(

            checked = checked,

            onCheckedChange = onCheckedChange

        )

    }

}