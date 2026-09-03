package ba.evidencija.app.ui.screens.month

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ba.evidencija.app.ui.viewmodel.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.Alignment
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerWithWorker
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import androidx.compose.ui.focus.onFocusChanged
import ba.evidencija.app.util.parseWorkValue
import java.time.DayOfWeek
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import java.time.Instant
import java.time.ZoneId
import androidx.compose.material3.SelectableDates
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.text.input.ImeAction
import ba.evidencija.app.ui.theme.OffRed
import ba.evidencija.app.ui.theme.SickYellow
import ba.evidencija.app.ui.theme.VacationBlue
import ba.evidencija.app.ui.theme.WorkGreen
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.input.pointer.pointerInput
import ba.evidencija.app.utils.getDayCompletion
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.TextStyle
import ba.evidencija.app.util.getMonthName
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.HorizontalDivider

import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue


import androidx.compose.ui.platform.LocalContext

import ba.evidencija.app.export.ExcelReportGenerator
import ba.evidencija.app.export.ExportDataMapper
import ba.evidencija.app.export.ExportFileWriter
import ba.evidencija.app.export.ExportFormatDialog
import ba.evidencija.app.export.ExportOptionsDialog
import ba.evidencija.app.export.ExportType
import ba.evidencija.app.export.ImageReportGenerator
import ba.evidencija.app.export.PdfReportGenerator

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Intent
import androidx.compose.material.icons.filled.Share
import androidx.core.content.FileProvider
import java.io.File
import ba.evidencija.app.data.preferences.DefaultView
import ba.evidencija.app.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthDetailsScreen(

    year:Int,

    month:Int,

    monthReportViewModel: MonthReportViewModel = hiltViewModel(),

    monthlyWorkerViewModel: MonthlyWorkerViewModel = hiltViewModel(),

    workEntryViewModel: WorkEntryViewModel = hiltViewModel()

) {

    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val defaultView by settingsViewModel.defaultView.collectAsState()

    val focusManager = LocalFocusManager.current

    val yearMonth =
        YearMonth.of(year, month)


    var selectedDate by remember {

        mutableStateOf(
            LocalDate.of(
                year,
                month,
                1
            )
        )

    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val startDate = remember {
        LocalDate.of(
            year,
            month,
            1
        )
    }


    val endDate = remember {
        YearMonth.of(
            year,
            month
        ).atEndOfMonth()
    }

    var bulkDay by remember {
        mutableStateOf(1)
    }


    var reportId by remember {

        mutableStateOf<Long?>(null)

    }

    var showMonthOverview by remember {
        mutableStateOf(false)
    }

    var monthView by remember(defaultView) {
        mutableStateOf(
            defaultView == DefaultView.MONTHLY
        )
    }

    val context =
        LocalContext.current

    fun shareFile(
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ) {

        val file =
            File(
                context.cacheDir,
                fileName
            )

        file.writeBytes(bytes)


        val uri =
            FileProvider.getUriForFile(
                context,
                context.packageName + ".provider",
                file
            )


        val intent =
            Intent(
                Intent.ACTION_SEND
            ).apply {

                type = mimeType

                putExtra(
                    Intent.EXTRA_STREAM,
                    uri
                )

                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

            }


        context.startActivity(

            Intent.createChooser(
                intent,
                "Podijeli dokument"
            )

        )

    }

    val exportScope =
        rememberCoroutineScope()

    var showExportDialog by remember {

        mutableStateOf(false)

    }

    var shareMode by remember {
        mutableStateOf(false)
    }

    var exportInProgress by remember {

        mutableStateOf(false)

    }

    var pendingPdfBytes by remember {

        mutableStateOf<ByteArray?>(null)

    }

    var pendingPngBytes by remember {

        mutableStateOf<ByteArray?>(null)

    }

    var pendingExcelBytes by remember {

        mutableStateOf<ByteArray?>(null)

    }

    var showExportOptions by remember {
        mutableStateOf(false)
    }


    var selectedExportType by remember {
        mutableStateOf<ExportType?>(null)
    }

    var showExportOptionsDialog by remember {
        mutableStateOf(false)
    }

    var selectedExportFormat by remember {
        mutableStateOf<String?>(null)
    }

    val pdfFileLauncher =

        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.CreateDocument(
                    "application/pdf"
                )

        ) { uri ->

            val bytes =
                pendingPdfBytes

            if (
                uri != null &&
                bytes != null
            ) {

                val result =
                    ExportFileWriter.write(

                        context = context,

                        uri = uri,

                        bytes = bytes

                    )

                result
                    .onSuccess {

                        Toast.makeText(

                            context,

                            "PDF je uspješno sačuvan.",

                            Toast.LENGTH_LONG

                        ).show()

                    }
                    .onFailure { error ->

                        Toast.makeText(

                            context,

                            error.message
                                ?: "Greška pri spremanju PDF-a.",

                            Toast.LENGTH_LONG

                        ).show()

                    }

            }

            pendingPdfBytes = null

        }

    val pngFileLauncher =

        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.CreateDocument(
                    "image/png"
                )

        ) { uri ->

            val bytes =
                pendingPngBytes

            if (
                uri != null &&
                bytes != null
            ) {

                val result =
                    ExportFileWriter.write(

                        context = context,

                        uri = uri,

                        bytes = bytes

                    )

                result
                    .onSuccess {

                        Toast.makeText(

                            context,

                            "PNG slika je uspješno sačuvana.",

                            Toast.LENGTH_LONG

                        ).show()

                    }
                    .onFailure { error ->

                        Toast.makeText(

                            context,

                            error.message
                                ?: "Greška pri spremanju slike.",

                            Toast.LENGTH_LONG

                        ).show()

                    }

            }

            pendingPngBytes = null

        }

    val excelFileLauncher =

        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.CreateDocument(

                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

                )

        ) { uri ->

            val bytes =
                pendingExcelBytes

            if (
                uri != null &&
                bytes != null
            ) {

                val result =
                    ExportFileWriter.write(

                        context = context,

                        uri = uri,

                        bytes = bytes

                    )

                result
                    .onSuccess {

                        Toast.makeText(

                            context,

                            "Excel dokument je uspješno sačuvan.",

                            Toast.LENGTH_LONG

                        ).show()

                    }
                    .onFailure { error ->

                        Toast.makeText(

                            context,

                            error.message
                                ?: "Greška pri spremanju Excel dokumenta.",

                            Toast.LENGTH_LONG

                        ).show()

                    }

            }

            pendingExcelBytes = null

        }


    LaunchedEffect(
        year,
        month
    ) {


        val report =
            monthReportViewModel.getReport(
                year,
                month
            )


        reportId =
            report?.id


    }



    if (reportId == null) {


        Text(
            "Izvještaj ne postoji"
        )


        return

    }


    val monthlyWorkers by
    monthlyWorkerViewModel
        .getWorkersForMonthWithNames(
            reportId!!
        )
        .collectAsState(
            initial = emptyList()
        )

    val monthlyWorkerIds =
        monthlyWorkers.map {
            it.monthlyWorker.id
        }



    workEntryViewModel.refresh.collectAsState()

    val allEntries by
    workEntryViewModel
        .getEntriesForWorkers(
            monthlyWorkerIds
        )
        .collectAsState(
            initial = emptyList()
        )

    val exportData = remember(

        year,

        month,

        monthlyWorkers,

        allEntries

    ) {

        ExportDataMapper.map(

            year = year,

            month = month,

            monthlyWorkers =
                monthlyWorkers,

            workEntries =
                allEntries

        )

    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .clickable(
                indication = null,
                interactionSource = remember {
                    MutableInteractionSource()
                }
            ) {

                focusManager.clearFocus()

            }

    ) {


        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Evidencija - ${getMonthName(month)} $year",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.clickable {

                    showMonthOverview = true

                }
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = {

                        monthView = !monthView

                    }
                ) {

                    Text(
                        if (monthView)
                            "Dnevni prikaz"
                        else
                            "Mjesečni prikaz"
                    )

                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = {

                            showExportDialog = true

                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Export",
                            tint = MaterialTheme.colorScheme.primary
                        )

                    }

                    IconButton(
                        onClick = {

                            shareMode = true
                            showExportDialog = true

                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = MaterialTheme.colorScheme.primary
                        )

                    }

                }

            }

        }

        if (!monthView) {
            DaySelector(

                date = selectedDate,

                completion =
                    getDayCompletion(
                        allEntries,
                        selectedDate,
                        monthlyWorkers.size
                    ),

                onClick = {

                    showDatePicker = true

                },

                onPrevious = {

                    if (selectedDate.isAfter(startDate)) {

                        selectedDate =
                            selectedDate.minusDays(1)

                    }

                },

                onNext = {

                    if (selectedDate.isBefore(endDate)) {

                        selectedDate =
                            selectedDate.plusDays(1)

                    }

                }

            )



            Spacer(
                Modifier.height(16.dp)
            )
        }

        if (monthView) {
            Box(
                modifier = Modifier
                    .heightIn(
                        min = 100.dp,
                        max = 400.dp
                    )
            ) {
                MonthOverviewTable(

                    workers = monthlyWorkers,

                    year = year,

                    month = month,

                    workEntryViewModel = workEntryViewModel

                )
            }

            var bulkValue by remember {
                mutableStateOf("")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Automatsko popunjavanje",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            if (monthView) {

                var expanded by remember {
                    mutableStateOf(false)
                }


                Box {
                    OutlinedButton(

                        onClick = {
                            expanded = true
                        }

                    ) {

                        Text(
                            "Dan: $bulkDay"
                        )

                    }


                    DropdownMenu(
                        containerColor = MaterialTheme.colorScheme.surface,
                        expanded = expanded,

                        onDismissRequest = {
                            expanded = false
                        }

                    ) {

                        (1..yearMonth.lengthOfMonth())
                            .forEach { day ->


                                DropdownMenuItem(

                                    text = {

                                        Text(
                                            day.toString()
                                        )

                                    },

                                    onClick = {

                                        bulkDay = day
                                        expanded = false

                                    }

                                )


                            }

                    }

                }


                Spacer(
                    Modifier.height(8.dp)
                )

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(2.dp),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(8.dp)

            ) {
                OutlinedTextField(
                    textStyle = TextStyle(textAlign = TextAlign.Center),
                    value = bulkValue,

                    onValueChange = { newValue ->

                        val input =
                            newValue.uppercase()


                        if (
                            input.isEmpty()
                            ||
                            input == "-"
                            ||
                            input == "B"
                            ||
                            input == "D"
                            ||
                            isValidHourInput(input)
                        ) {

                            bulkValue = input

                        }

                    },


                    label = {

                        Text("Vrijednost")

                    },

                    modifier = Modifier
                        .weight(1f)


                    //modifier = Modifier.fillMaxWidth()

                )


                //Spacer(Modifier.height(8.dp))


                Button(

                    onClick = {


                        val date =

                            if (monthView) {

                                LocalDate.of(
                                    year,
                                    month,
                                    bulkDay
                                )

                            } else {

                                selectedDate

                            }


                        workEntryViewModel.fillAllWorkers(

                            date.toString(),

                            bulkValue

                        )

                        bulkValue = ""

                        focusManager.clearFocus()


                    },

                    enabled = bulkValue.isNotBlank()

                ) {

                    Text("Popuni sve radnike")

                }
            }
        } else {


            LazyColumn {


                item {


                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),

                        verticalAlignment = Alignment.CenterVertically

                    ) {

                        Text(

                            text = "Radnik",

                            modifier = Modifier.weight(1f)

                        )


                        Text(

                            text = "Evidencija",

                            modifier = Modifier.weight(1f),

                            textAlign = TextAlign.Center

                        )


                        Text(

                            text = "Ukupno",

                            modifier = Modifier.weight(1f),

                            textAlign = TextAlign.Center

                        )

                    }


                }



                items(monthlyWorkers) { monthlyWorker ->


                    WorkerDayRow(

                        worker = monthlyWorker,

                        selectedDate = selectedDate,

                        workEntryViewModel = workEntryViewModel,

                        monthlyWorkerViewModel = monthlyWorkerViewModel

                    )


                }

                item {
                    var bulkValue by remember {
                        mutableStateOf("")
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Automatsko popunjavanje",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(8.dp))

                    if (monthView) {

                        var expanded by remember {
                            mutableStateOf(false)
                        }


                        Box {
                            OutlinedButton(

                                onClick = {
                                    expanded = true
                                }

                            ) {

                                Text(
                                    "Dan: $bulkDay"
                                )

                            }


                            DropdownMenu(
                                containerColor = MaterialTheme.colorScheme.surface,
                                expanded = expanded,

                                onDismissRequest = {
                                    expanded = false
                                }

                            ) {

                                (1..yearMonth.lengthOfMonth())
                                    .forEach { day ->


                                        DropdownMenuItem(

                                            text = {

                                                Text(
                                                    day.toString()
                                                )

                                            },

                                            onClick = {

                                                bulkDay = day
                                                expanded = false

                                            }

                                        )


                                    }

                            }

                        }


                        Spacer(
                            Modifier.height(8.dp)
                        )

                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(2.dp),

                        verticalAlignment = Alignment.CenterVertically,

                        horizontalArrangement = Arrangement.spacedBy(8.dp)

                    ) {
                        OutlinedTextField(
                            textStyle = TextStyle(textAlign = TextAlign.Center),
                            value = bulkValue,

                            onValueChange = { newValue ->

                                val input =
                                    newValue.uppercase()


                                if (
                                    input.isEmpty()
                                    ||
                                    input == "-"
                                    ||
                                    input == "B"
                                    ||
                                    input == "D"
                                    ||
                                    isValidHourInput(input)
                                ) {

                                    bulkValue = input

                                }

                            },


                            label = {

                                Text("Vrijednost")

                            },

                            modifier = Modifier
                                .weight(1f)


                            //modifier = Modifier.fillMaxWidth()

                        )


                        //Spacer(Modifier.height(8.dp))


                        Button(

                            onClick = {


                                val date =

                                    if (monthView) {

                                        LocalDate.of(
                                            year,
                                            month,
                                            bulkDay
                                        )

                                    } else {

                                        selectedDate

                                    }


                                workEntryViewModel.fillAllWorkers(

                                    date.toString(),

                                    bulkValue

                                )

                                bulkValue = ""

                                focusManager.clearFocus()


                            },

                            enabled = bulkValue.isNotBlank()

                        ) {

                            Text("Popuni sve radnike")

                        }
                    }
                }

            }


        }


    }
    if (showExportDialog) {

        ExportFormatDialog(

            onDismiss = {

                showExportDialog = false

            },

            onExportPdf = {

                showExportDialog = false

                selectedExportFormat = "PDF"

                showExportOptionsDialog = true

            },
            onExportPng = {

                showExportDialog = false

                selectedExportFormat = "PNG"

                showExportOptionsDialog = true

            },
            onExportExcel = {

                showExportDialog = false

                selectedExportFormat = "EXCEL"

                showExportOptionsDialog = true

            }

        )

    }

    if(showExportOptionsDialog){


        ExportOptionsDialog(

            onDismiss = {

                showExportOptionsDialog = false

            },


            onGenerate = { options ->


                showExportOptionsDialog = false


                when(selectedExportFormat){


                    "PDF" -> {


                        exportInProgress = true


                        exportScope.launch {

                            runCatching {


                                withContext(
                                    Dispatchers.Default
                                ){

                                    PdfReportGenerator.generate(
                                        exportData,
                                        options
                                    )

                                }


                            }
                                .onSuccess { bytes ->


                                    if(shareMode){

                                        shareFile(
                                            bytes,
                                            "evidencija_${year}_${month}.pdf",
                                            "application/pdf"
                                        )

                                    }
                                    else{

                                        pendingPdfBytes = bytes


                                        pdfFileLauncher.launch(

                                            "evidencija_" +
                                                    year +
                                                    "_" +
                                                    month
                                                        .toString()
                                                        .padStart(
                                                            2,
                                                            '0'
                                                        ) +
                                                    ".pdf"

                                        )

                                    }


                                }


                            exportInProgress=false

                        }


                    }


                    "PNG" -> {


                        exportInProgress=true


                        exportScope.launch {

                            val bytes =
                                withContext(
                                    Dispatchers.Default
                                ){

                                    ImageReportGenerator.generate(
                                        exportData,
                                        options
                                    )

                                }


                            if(shareMode){

                                shareFile(
                                    bytes,
                                    "evidencija_${year}_${month}.png",
                                    "image/png"
                                )

                            }
                            else{

                                pendingPngBytes =
                                    bytes


                                pngFileLauncher.launch(

                                    "evidencija_" +
                                            year +
                                            "_" +
                                            month
                                                .toString()
                                                .padStart(
                                                    2,
                                                    '0'
                                                ) +
                                            ".png"

                                )

                            }


                            exportInProgress=false

                        }


                    }


                    "EXCEL" -> {


                        exportInProgress=true


                        exportScope.launch {

                            val bytes =
                                withContext(
                                    Dispatchers.IO
                                ){

                                    ExcelReportGenerator.generate(
                                        exportData,
                                        options
                                    )

                                }


                            if(shareMode){

                                shareFile(
                                    bytes,
                                    "evidencija_${year}_${month}.xlsx",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                )

                            }
                            else{

                                pendingExcelBytes =
                                    bytes


                                excelFileLauncher.launch(

                                    "evidencija_" +
                                            year +
                                            "_" +
                                            month
                                                .toString()
                                                .padStart(
                                                    2,
                                                    '0'
                                                ) +
                                            ".xlsx"

                                )

                            }


                            exportInProgress=false

                        }


                    }


                }


            }


        )


    }

    if(showDatePicker){


        val pickerState =
            rememberDatePickerState(

                initialSelectedDateMillis =
                    selectedDate
                        .atStartOfDay()
                        .toInstant(
                            java.time.ZoneOffset.UTC
                        )
                        .toEpochMilli(),


                selectableDates = object : SelectableDates {


                    override fun isSelectableDate(
                        utcTimeMillis: Long
                    ): Boolean {


                        val date =
                            Instant
                                .ofEpochMilli(
                                    utcTimeMillis
                                )
                                .atZone(
                                    ZoneId.systemDefault()
                                )
                                .toLocalDate()


                        return date.year == year &&
                                date.monthValue == month

                    }


                }

            )



        DatePickerDialog(
            colors = DatePickerDefaults.colors(

                containerColor =
                    MaterialTheme.colorScheme.surface

            ),
            onDismissRequest = {

                showDatePicker = false

            },


            confirmButton = {


                Button(

                    onClick = {

                        pickerState.selectedDateMillis?.let { millis ->


                            selectedDate =
                                Instant
                                    .ofEpochMilli(millis)
                                    .atZone(
                                        ZoneId.systemDefault()
                                    )
                                    .toLocalDate()


                        }


                        showDatePicker = false

                    }

                ){

                    Text("Potvrdi")

                }


            },


            dismissButton = {


                TextButton(

                    onClick = {

                        showDatePicker=false

                    }

                ){

                    Text("Otkaži")

                }

            }


        ){


            DatePicker(
                colors = DatePickerDefaults.colors(

                    containerColor =
                        MaterialTheme.colorScheme.surface

                ),

                state = pickerState

            )


        }


    }
    if(showMonthOverview){

        MonthOverviewDialog(

            year = year,

            month = month,

            workers = monthlyWorkers,

            workEntryViewModel = workEntryViewModel,

            onDismiss = {

                showMonthOverview = false

            },

            onDayClick = { date ->

                selectedDate = date

                showMonthOverview = false

            }

        )

    }



}

@Composable
fun WorkerRow(

    monthlyWorkerId:Long,

    days:List<Int>,

    workEntryViewModel: WorkEntryViewModel

){


    val entries by
    workEntryViewModel
        .getEntriesForWorker(
            monthlyWorkerId
        )
        .collectAsState(
            initial = emptyList()
        )



    Row {


        Text(

            text =
                "ID $monthlyWorkerId",

            modifier =
                Modifier.width(100.dp)

        )



        days.forEach { day ->


            val entry =
                entries.firstOrNull {

                    it.date.endsWith(
                        "-%02d".format(day)
                    )

                }



            Text(

                text =
                    entry?.value
                        ?.ifEmpty {
                            "-"
                        }
                        ?: "-",


                modifier =
                    Modifier
                        .width(45.dp)

            )


        }


    }


}

fun getDaysInMonth(
    year:Int,
    month:Int
):List<Int>{

    val days =
        java.time.YearMonth
            .of(year, month)
            .lengthOfMonth()


    return (1..days).toList()

}


@Composable
fun DaySelector(

    date:LocalDate,

    completion: Pair<Int,Int>,

    onClick:()->Unit,

    onPrevious:()->Unit,

    onNext:()->Unit

){

    val isWeekend =
        date.dayOfWeek ==
                DayOfWeek.SATURDAY
                ||
                date.dayOfWeek ==
                DayOfWeek.SUNDAY


    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(8.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically

    ){


        IconButton(
            onClick = onPrevious
        ){

            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

        }



        TextButton(

            onClick = onClick

        ){

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ){

                Text(
                    text = getBosnianDayName(date),
                    style = MaterialTheme.typography.titleLarge
                )


                Text(
                    text = date.format(
                        DateTimeFormatter.ofPattern(
                            "dd.MM.yyyy"
                        )
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(

                    text =
                        "Popunjeno ${completion.first}/${completion.second}",

                    style =
                        MaterialTheme.typography.bodyMedium

                )

            }

        }



        IconButton(
            onClick = onNext
        ){

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

        }



    }


}

@Composable
fun WorkerDayRow(

    worker: MonthlyWorkerWithWorker,

    selectedDate: LocalDate,

    workEntryViewModel: WorkEntryViewModel,

    monthlyWorkerViewModel: MonthlyWorkerViewModel

){


    val focusManager = LocalFocusManager.current

    val entries by
    workEntryViewModel
        .getEntriesForWorker(
            worker.monthlyWorker.id
        )
        .collectAsState(
            initial = emptyList()
        )


    val currentEntry =
        entries.firstOrNull {

            it.date ==
                    selectedDate.toString()

        }

    var value by remember(
        currentEntry?.id,
        currentEntry?.value
    ) {
        mutableStateOf(
            currentEntry?.value ?: ""
        )
    }

    val totalHours = calculateTotalHours(
        entries,
        currentEntry?.id,
        value
    )



    var showMenu by remember {

        mutableStateOf(false)

    }

    var showNotesDialog by remember {
        mutableStateOf(false)
    }

    var showRemoveWorkerDialog by remember {
        mutableStateOf(false)
    }

    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(8.dp),

        verticalAlignment =
            Alignment.CenterVertically

    ){


        Text(
            text =
                "${worker.worker.firstName} ${worker.worker.lastName}",

            modifier = Modifier
                .weight(1f)
                .combinedClickable(
                    onClick = {
                        showNotesDialog = true
                    },
                    onLongClick = {
                        showRemoveWorkerDialog = true
                    }
                )
        )





        fun saveEntry(){

            currentEntry?.let { entry ->


                val result =
                    parseWorkValue(
                        value
                    )


                workEntryViewModel.updateEntry(

                    entry.copy(

                        value = value,

                        type = result.type,

                        hours = result.hours

                    )

                )

            }

        }

        Box(

            modifier = Modifier
                .weight(1f)

        ){


            OutlinedTextField(
                textStyle = TextStyle(textAlign = TextAlign.Center),
                value = value,

                onValueChange = { newValue ->


                    val input =
                        newValue.uppercase()


                    if(
                        input.isEmpty()
                        ||
                        input == "-"
                        ||
                        input == "B"
                        ||
                        input == "D"
                        ||
                        isValidHourInput(input)
                    ){

                        value = input

                    }

                },


                modifier =
                    Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->

                            if(!focusState.isFocused){

                                saveEntry()

                            }

                        },


                colors =
                    OutlinedTextFieldDefaults.colors(

                        focusedContainerColor =
                            getEntryColor(value),


                        unfocusedContainerColor =
                            getEntryColor(value)

                    )

            )

        }



        Text(
            textAlign = TextAlign.Center,
            text = "${totalHours} h",

            modifier =
                Modifier.weight(1f)
        )


    }
    if (showNotesDialog) {

        WorkerNotesDialog(

            workerName =
                "${worker.worker.firstName} ${worker.worker.lastName}",

            selectedDate = selectedDate,

            entries = entries,

            onDismiss = {
                showNotesDialog = false
            },

            onSaveNote = { entry, note ->

                workEntryViewModel.updateEntry(

                    entry.copy(
                        note = note.ifBlank { null }
                    )

                )

            }

        )

    }

    if (showRemoveWorkerDialog) {

        AlertDialog(
            containerColor = MaterialTheme.colorScheme.surface,

            onDismissRequest = {
                showRemoveWorkerDialog = false
            },

            title = {
                Text("Uklanjanje radnika")
            },

            text = {
                Text(
                    "Da li želite ukloniti radnika " +
                            "${worker.worker.firstName} ${worker.worker.lastName} " +
                            "iz evidencije za ovaj mjesec?"
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        monthlyWorkerViewModel.deleteMonthlyWorker(
                            worker.monthlyWorker
                        )

                        showRemoveWorkerDialog = false
                    }
                ) {
                    Text("Ukloni")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showRemoveWorkerDialog = false
                    }
                ) {
                    Text("Otkaži")
                }
            }
        )
    }


}

fun getBosnianDayName(
    date: LocalDate
): String {

    return when(date.dayOfWeek){

        java.time.DayOfWeek.MONDAY ->
            "Ponedjeljak"

        java.time.DayOfWeek.TUESDAY ->
            "Utorak"

        java.time.DayOfWeek.WEDNESDAY ->
            "Srijeda"

        java.time.DayOfWeek.THURSDAY ->
            "Četvrtak"

        java.time.DayOfWeek.FRIDAY ->
            "Petak"

        java.time.DayOfWeek.SATURDAY ->
            "Subota"

        java.time.DayOfWeek.SUNDAY ->
            "Nedjelja"

    }

}

fun getEntryColor(
    value:String
): androidx.compose.ui.graphics.Color {


    return when(value.uppercase()){


        "-" ->
            OffRed


        "B" ->
            SickYellow


        "D" ->
            VacationBlue


        else -> {


            if(
                value.toDoubleOrNull() != null
            ){

                WorkGreen

            }
            else{

                androidx.compose.ui.graphics.Color.Transparent

            }

        }

    }

}

fun calculateTotalHours(
    entries: List<WorkEntryEntity>,
    currentEntryId: Long?,
    currentValue: String
): Double {

    return entries.sumOf { entry ->

        if(entry.id == currentEntryId){

            parseWorkValue(currentValue).hours

        }
        else{

            entry.hours

        }

    }

}

@Composable
fun MonthOverviewDialog(

    year:Int,

    month:Int,

    workers:List<MonthlyWorkerWithWorker>,

    workEntryViewModel: WorkEntryViewModel,

    onDismiss:()->Unit,

    onDayClick:(LocalDate)->Unit

){

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,


        title = {

            Text(
                "Pregled popunjenosti mjeseca"
            )

        },


        text = {


            LazyColumn {


                items(

                    getDaysInMonth(
                        year,
                        month
                    )

                ){ day ->


                    val date =
                        LocalDate.of(
                            year,
                            month,
                            day
                        )


                    DayCompletionRow(

                        date = date,

                        workers = workers,

                        workEntryViewModel =
                            workEntryViewModel,

                        onClick = {

                            onDayClick(date)

                        }

                    )


                }


            }


        },


        confirmButton = {

            TextButton(
                onClick = onDismiss
            ){

                Text("Zatvori")

            }

        }

    )

}

@Composable
fun DayCompletionRow(

    date:LocalDate,

    workers:List<MonthlyWorkerWithWorker>,

    workEntryViewModel: WorkEntryViewModel,

    onClick:()->Unit

){

    val workerIds =
        workers.map {
            it.monthlyWorker.id
        }


    val entries by
    workEntryViewModel
        .getEntriesForWorkers(workerIds)
        .collectAsState(
            initial = emptyList()
        )


    val completedWorkers =
        workers.count { worker ->


            entries.any {

                it.monthlyWorkerId ==
                        worker.monthlyWorker.id &&

                        it.date ==
                        date.toString() &&

                        it.value.isNotEmpty()

            }

        }



    val rowColor = when {


        completedWorkers == 0 ->

            Color(0xFFFFCDD2)



        completedWorkers < workers.size ->

            Color(0xFFFFF59D)



        else ->

            Color(0xFFC8E6C9)

    }



    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .background(
                    color = rowColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable {

                    onClick()

                }
                .padding(12.dp),


        horizontalArrangement =
            Arrangement.SpaceBetween

    ){


        Text(

            text =
                date.format(
                    DateTimeFormatter
                        .ofPattern(
                            "dd.MM.yyyy"
                        )
                ),
            color = MaterialTheme.colorScheme.onSecondary
        )


        Text(

            text =
                "$completedWorkers/${workers.size}",
            color = MaterialTheme.colorScheme.onSecondary

        )


        Text(

            text =
                if(completedWorkers == workers.size)
                    "✓"
                else
                    "!",
            color = MaterialTheme.colorScheme.onSecondary

        )


    }

}

@Composable
fun MonthOverviewTable(

    workers:List<MonthlyWorkerWithWorker>,

    year:Int,

    month:Int,

    workEntryViewModel: WorkEntryViewModel

){

    val days =
        getDaysInMonth(
            year,
            month
        )

    Column(

        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(
                    rememberScrollState()
                )

    ) {

        Row {



            Column(

                modifier =
                    Modifier.width(120.dp)

            ) {

                Text("Radnik", modifier = Modifier.padding(8.dp))


                workers.forEach {

                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(60.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {

                        Text(
                            text =
                                "${it.worker.firstName} ${it.worker.lastName}"
                        )

                    }

                }

            }




            Row(

                modifier =
                    Modifier.horizontalScroll(
                        rememberScrollState()
                    )

            ) {

                days.forEach { day ->


                    Column(

                        modifier =
                            Modifier.width(55.dp),
                        horizontalAlignment = Alignment.CenterHorizontally

                    ) {

                        Text(
                            text = day.toString(),
                            modifier = Modifier.padding(8.dp)
                        )


                        workers.forEach { worker ->


                            MonthDayInput(

                                worker = worker,

                                day = day,

                                year = year,

                                month = month,

                                workEntryViewModel =
                                    workEntryViewModel

                            )


                        }

                    }


                }



                Column(

                    modifier =
                        Modifier.width(100.dp),
                    horizontalAlignment = Alignment.CenterHorizontally

                ) {

                    Text(
                        text = "Ukupno",
                        modifier = Modifier.padding(8.dp),
                    )


                    workers.forEach { worker ->


                        WorkerTotalHours(

                            worker = worker,

                            workEntryViewModel =
                                workEntryViewModel

                        )


                    }


                }


            }


        }

    }


}

@Composable
fun MonthDayInput(

    worker: MonthlyWorkerWithWorker,

    day:Int,

    year:Int,

    month:Int,

    workEntryViewModel: WorkEntryViewModel

){


    val entries by
    workEntryViewModel
        .getEntriesForWorker(
            worker.monthlyWorker.id
        )
        .collectAsState(
            initial = emptyList()
        )


    val entry =
        entries.firstOrNull {

            it.date ==
                    LocalDate.of(
                        year,
                        month,
                        day
                    ).toString()

        }



    var value by remember(
        entry?.id,
        entry?.value
    ) {

        mutableStateOf(
            entry?.value ?: ""
        )

    }



    fun saveEntry(){


        entry?.let {


            val result =
                parseWorkValue(
                    value
                )


            workEntryViewModel.updateEntry(

                it.copy(

                    value = value,

                    type = result.type,

                    hours = result.hours

                )

            )


        }


    }



    OutlinedTextField(
        textStyle = TextStyle(textAlign = TextAlign.Center),
        value = value,


        onValueChange = { newValue ->


            val input =
                newValue.uppercase()



            if(

                input.isEmpty()

                ||

                input == "-"

                ||

                input == "B"

                ||

                input == "D"

                ||

                input.matches(
                    Regex("^\\d*\\.?\\d*$")
                )

            ){

                value = input

            }


        },


        singleLine = true,


        modifier = Modifier

            .padding(1.dp)

            .size(
                width = 60.dp,
                height = 60.dp
            )

            .onFocusChanged {


                if(!it.isFocused){

                    saveEntry()

                }

            },


        colors = OutlinedTextFieldDefaults.colors(

            unfocusedContainerColor =
                getEntryColor(value),

            focusedContainerColor =
                getEntryColor(value)

        )

    )


}

@Composable
fun WorkerTotalHours(

    worker: MonthlyWorkerWithWorker,

    workEntryViewModel: WorkEntryViewModel

){

    val entries by
    workEntryViewModel
        .getEntriesForWorker(
            worker.monthlyWorker.id
        )
        .collectAsState(
            initial = emptyList()
        )


    val total =
        entries.sumOf {
            it.hours
        }


    Box(
        modifier = Modifier
            .width(80.dp)
            .height(60.dp),
        contentAlignment = Alignment.Center
    ){

        Text(
            text = "${total} h"
        )

    }


}

@Composable
fun WorkerNotesDialog(

    workerName: String,

    selectedDate: LocalDate,

    entries: List<WorkEntryEntity>,

    onDismiss: () -> Unit,

    onSaveNote: (
        WorkEntryEntity,
        String
    ) -> Unit

) {

    val selectedEntry =
        entries.firstOrNull {

            it.date == selectedDate.toString()

        }


    var noteValue by remember(
        selectedEntry?.id,
        selectedEntry?.note
    ) {

        mutableStateOf(
            selectedEntry?.note ?: ""
        )

    }


    val entriesWithNotes =
        entries
            .filter {

                !it.note.isNullOrBlank()

            }
            .sortedBy {

                it.date

            }


    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,

        title = {

            Column {

                Text(
                    text = workerName,
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Text(
                    text =
                        "Bilješke za ${selectedDate.format(
                            DateTimeFormatter.ofPattern(
                                "dd.MM.yyyy"
                            )
                        )}",
                    style =
                        MaterialTheme.typography.bodyMedium
                )

            }

        },

        text = {

            Column(

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                OutlinedTextField(

                    value = noteValue,

                    onValueChange = {

                        noteValue = it

                    },

                    label = {

                        Text(
                            "Bilješka za odabrani datum"
                        )

                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    minLines = 3,

                    maxLines = 5

                )


                Spacer(
                    Modifier.height(16.dp)
                )


                Text(

                    text = "Bilješke u mjesecu",

                    style =
                        MaterialTheme.typography.titleMedium

                )


                Spacer(
                    Modifier.height(8.dp)
                )


                if (entriesWithNotes.isEmpty()) {

                    Text(
                        text =
                            "Nema unesenih bilješki."
                    )

                } else {

                    LazyColumn(

                        modifier =
                            Modifier.heightIn(
                                max = 260.dp
                            )

                    ) {

                        items(
                            entriesWithNotes,
                            key = { it.id }
                        ) { entry ->

                            WorkerNoteItem(
                                entry = entry
                            )

                        }

                    }

                }

            }

        },

        confirmButton = {

            Button(

                onClick = {

                    selectedEntry?.let {

                        onSaveNote(
                            it,
                            noteValue.trim()
                        )

                    }

                    onDismiss()

                },

                enabled =
                    selectedEntry != null

            ) {

                Text("Sačuvaj")

            }

        },

        dismissButton = {

            TextButton(

                onClick = onDismiss

            ) {

                Text("Zatvori")

            }

        }

    )

}

@Composable
fun WorkerNoteItem(
    entry: WorkEntryEntity
) {

    val formattedDate =
        runCatching {

            LocalDate
                .parse(entry.date)
                .format(
                    DateTimeFormatter.ofPattern(
                        "dd.MM.yyyy"
                    )
                )

        }.getOrDefault(entry.date)


    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)

    ) {

        Text(

            text = formattedDate,

            style =
                MaterialTheme.typography.labelLarge

        )


        Text(

            text = entry.note.orEmpty(),

            style =
                MaterialTheme.typography.bodyMedium

        )


        HorizontalDivider(

            modifier =
                Modifier.padding(
                    top = 8.dp
                )

        )

    }

}

fun isValidHourInput(
    value: String
): Boolean {

    if(value.isEmpty())
        return true


    if(value.matches(Regex("^\\d+$")))
        return true


    if(value.matches(Regex("^\\d+\\.$")))
        return true


    if(value.matches(Regex("^\\d+\\.5$")))
        return true


    return false

}