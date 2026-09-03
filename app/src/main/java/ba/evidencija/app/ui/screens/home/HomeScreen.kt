package ba.evidencija.app.ui.screens.home


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.Month
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import ba.evidencija.app.ui.viewmodel.MonthReportViewModel
import ba.evidencija.app.data.local.entity.MonthReportEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import ba.evidencija.app.data.local.entity.WorkerEntity
import ba.evidencija.app.ui.theme.SickYellow
import ba.evidencija.app.ui.theme.VacationBlue
import ba.evidencija.app.ui.theme.WorkGreen
import ba.evidencija.app.ui.viewmodel.MonthlyWorkerViewModel
import ba.evidencija.app.ui.viewmodel.WorkEntryViewModel
import ba.evidencija.app.ui.viewmodel.WorkerViewModel
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import ba.evidencija.app.util.getMonthName
import ba.evidencija.app.utils.getMonthCompletion
import kotlinx.coroutines.flow.first
import ba.evidencija.app.ui.viewmodel.SettingsViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: MonthReportViewModel = hiltViewModel()

){
    val monthReportViewModel: MonthReportViewModel = hiltViewModel()
    val monthlyWorkerViewModel: MonthlyWorkerViewModel = hiltViewModel()
    val workEntryViewModel: WorkEntryViewModel = hiltViewModel()
    val workerViewModel: WorkerViewModel = hiltViewModel()
    val activeWorkers by workerViewModel.activeWorkers.collectAsState()
    var selectedWorkers by remember {

        mutableStateOf(
            emptySet<Long>()
        )

    }

    val reports by viewModel.reports.collectAsState()

    val monthCompletion =
        remember(
            reports
        ){
            mutableStateMapOf<Long, Pair<Int,Int>>()
        }

    LaunchedEffect(
        reports
    ){

        reports.forEach { report ->


            launch {


                val workers =
                    monthlyWorkerViewModel
                        .getWorkersForReport(
                            report.id
                        )
                        .first()



                val workerIds =
                    workers.map {
                        it.id
                    }



                val entries =
                    workEntryViewModel
                        .getEntriesForWorkers(
                            workerIds
                        )
                        .first()



                monthCompletion[report.id] =
                    getMonthCompletion(
                        entries,
                        report.year,
                        report.month,
                        workers.size
                    )


            }


        }

    }

    val currentYear =
        LocalDate.now().year


    val currentMonth =
        LocalDate.now().monthValue



    val years = remember(reports, currentYear) {

        val reportYears = reports.map { it.year }

        val minYear =
            minOf(
                currentYear,
                reportYears.minOrNull() ?: currentYear
            )

        val maxYear =
            maxOf(
                currentYear + 5,
                reportYears.maxOrNull() ?: (currentYear + 5)
            )

        (minYear..maxYear).toList()
    }



    var expandedYear by remember {

        mutableStateOf(currentYear)

    }

    var selectedYear by remember {
        mutableStateOf(0)
    }


    var selectedMonth by remember {
        mutableStateOf(0)
    }


    var showCreateDialog by remember {
        mutableStateOf(false)
    }

    var showNoWorkersDialog by remember {
        mutableStateOf(false)
    }

    var showAddWorkersDialog by remember {
        mutableStateOf(false)
    }

    var availableWorkersForAdding by remember {
        mutableStateOf(emptyList<WorkerEntity>())
    }

    var selectedReportForAddingWorkers by remember {
        mutableStateOf<MonthReportEntity?>(null)
    }

    var selectedWorkersToAdd by remember {
        mutableStateOf(emptySet<Long>())
    }

    val scope = rememberCoroutineScope()

    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val autoIncludeActiveWorkers by
    settingsViewModel
        .autoIncludeActiveWorkers
        .collectAsState()

    fun createMonthReport(
        year: Int,
        month: Int,
        workers: List<WorkerEntity>,
        onComplete: () -> Unit
    ) {

        monthReportViewModel.createReport(
            year = year,
            month = month
        ) { reportId ->

            val monthlyWorkers =
                workers.map { worker ->

                    MonthlyWorkerEntity(
                        monthReportId = reportId,
                        workerId = worker.id,
                        included = true,
                        hourRateSnapshot =
                            worker.hourRate ?: 0.0
                    )
                }

            monthlyWorkerViewModel.addWorkersToMonth(
                monthlyWorkers
            ) { monthlyWorkerIds ->

                val entries =
                    monthlyWorkerIds.flatMap { monthlyWorkerId ->

                        generateMonthEntries(
                            year = year,
                            month = month,
                            monthlyWorkerId = monthlyWorkerId
                        )
                    }

                workEntryViewModel.addEntries(
                    entries
                )

                /*
                 * Kreiranje mjeseca je završeno.
                 */
                onComplete()
            }
        }
    }



    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)

    ){


        Text(

            text = "Arhiva mjeseci",

            style = MaterialTheme.typography.headlineSmall,

            fontWeight = FontWeight.Bold,

        )



        Spacer(
            modifier = Modifier.height(16.dp)
        )




        LazyColumn {


            items(

                count = years.size

            ){ index ->



                val year =
                    years[index]



                YearCard(

                    year = year,

                    expanded = expandedYear == year,

                    onClick = {

                        expandedYear =
                            if (expandedYear == year) -1
                            else year

                    },

                    currentYear = currentYear,

                    currentMonth = currentMonth,

                    reports = reports,

                    onMonthClick = { year, month ->

                        val exists = reports.any {

                            it.year == year &&
                                    it.month == month

                        }

                        if (!exists) {

                            if (activeWorkers.isEmpty()) {

                                showNoWorkersDialog = true

                            } else if (autoIncludeActiveWorkers) {

                                createMonthReport(
                                    year = year,
                                    month = month,
                                    workers = activeWorkers
                                ) {

                                    navController.navigate(
                                        "month/$year/$month"
                                    )
                                }

                            } else {

                                selectedYear = year
                                selectedMonth = month

                                selectedWorkers = emptySet()

                                showCreateDialog = true
                            }

                        } else {

                            navController.navigate(
                                "month/$year/$month"
                            )
                        }

                    },
                    completion = monthCompletion,

                    onLongClick = { report ->


                        scope.launch {


                            val existingWorkers =
                                monthlyWorkerViewModel
                                    .getWorkersForReport(report.id)
                                    .first()


                            val existingIds =
                                existingWorkers
                                    .map { it.workerId }
                                    .toSet()


                            availableWorkersForAdding =
                                activeWorkers.filter { worker ->

                                    worker.id !in existingIds

                                }


                            selectedWorkersToAdd = emptySet()


                            selectedReportForAddingWorkers =
                                report


                            showAddWorkersDialog = true

                        }


                    }

                )



                Spacer(
                    modifier = Modifier.height(8.dp)
                )

            }


        }


    }
    if(showCreateDialog) {


        CreateMonthDialog(

            year = selectedYear,

            month = selectedMonth,


            workers = activeWorkers,


            selectedWorkers = selectedWorkers,


            onWorkerToggle = { id ->


                selectedWorkers =

                    if (selectedWorkers.contains(id))

                        selectedWorkers - id

                    else

                        selectedWorkers + id


            },


            onDismiss = {

                showCreateDialog = false

            },


            onCreate = {

                val selected =
                    activeWorkers.filter { worker ->

                        selectedWorkers.contains(
                            worker.id
                        )
                    }

                createMonthReport(
                    year = selectedYear,
                    month = selectedMonth,
                    workers = selected
                ) {

                    showCreateDialog = false

                    navController.navigate(
                        "month/$selectedYear/$selectedMonth"
                    )
                }
            }


        )

    }

    if (showNoWorkersDialog) {

        AlertDialog(

            containerColor = MaterialTheme.colorScheme.surface,

            onDismissRequest = {

                showNoWorkersDialog = false

            },

            title = {

                Text(
                    "Nema radnika"
                )

            },

            text = {

                Text(
                    "Trenutno nema radnika. " +
                            "Dodajte ih na stranici Radnik pa onda kreirajte izvještaj."
                )

            },

            confirmButton = {

                Button(

                    onClick = {

                        showNoWorkersDialog = false

                    }

                ) {

                    Text(
                        "Zatvori"
                    )

                }

            }

        )

    }

    if(showAddWorkersDialog &&
        selectedReportForAddingWorkers != null
    ){

        val report =
            selectedReportForAddingWorkers!!


        AddWorkersDialog(

            year = report.year,

            month = report.month,

            workers = availableWorkersForAdding,


            selectedWorkers =
                selectedWorkersToAdd,


            onWorkerToggle = { id ->


                selectedWorkersToAdd =

                    if(selectedWorkersToAdd.contains(id))

                        selectedWorkersToAdd - id

                    else

                        selectedWorkersToAdd + id


            },


            onDismiss = {

                showAddWorkersDialog=false

            },


            onAdd = {


                val selected =
                    activeWorkers.filter {

                        selectedWorkersToAdd.contains(
                            it.id
                        )

                    }



                val monthlyWorkers =
                    selected.map {


                        MonthlyWorkerEntity(

                            monthReportId =
                                report.id,


                            workerId =
                                it.id,


                            included = true,


                            hourRateSnapshot =
                                it.hourRate ?: 0.0

                        )


                    }



                monthlyWorkerViewModel
                    .addWorkersToMonth(

                        monthlyWorkers

                    ){ ids ->



                        val entries =
                            ids.flatMap {


                                generateMonthEntries(

                                    year =
                                        report.year,

                                    month =
                                        report.month,

                                    monthlyWorkerId =
                                        it

                                )


                            }


                        workEntryViewModel
                            .addEntries(entries)

                    }



                showAddWorkersDialog=false


            }


        )

    }


}







@Composable
fun YearCard(

    year: Int,

    expanded: Boolean,

    onClick: () -> Unit,

    currentYear: Int,

    currentMonth: Int,

    reports: List<MonthReportEntity>,

    onMonthClick: (Int, Int) -> Unit,

    completion: Map<Long, Pair<Int,Int>>,

    onLongClick:(MonthReportEntity)->Unit

){


    Card(
        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface

        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable {

                onClick()

            },

        shape = RoundedCornerShape(12.dp)

    ){


        Column(

            modifier = Modifier
                .padding(16.dp)

        ){


            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically

            ){


                Text(

                    text = year.toString(),

                    style =
                        MaterialTheme.typography.titleLarge

                )



                Text(
                    color = MaterialTheme.colorScheme.primary,
                    text =
                        if(expanded)
                            "▲"
                        else
                            "▼"

                )


            }




            if(expanded){


                Spacer(
                    modifier = Modifier.height(12.dp)
                )


                MonthList(

                    year = year,

                    currentYear = currentYear,

                    currentMonth = currentMonth,

                    reports = reports,

                    onMonthClick = onMonthClick,

                    completion = completion,

                    onLongClick = onLongClick

                )


            }


        }


    }


}







@Composable
fun MonthList(

    year:Int,

    currentYear:Int,

    currentMonth:Int,

    reports:List<MonthReportEntity>,

    onMonthClick:(Int,Int)->Unit,

    completion: Map<Long, Pair<Int,Int>>,

    onLongClick:(MonthReportEntity)->Unit

){



    Column {


        Month.values()
            .forEachIndexed { index, month ->



                val monthNumber =
                    index + 1



                MonthItem(

                    year = year,

                    month = month,

                    monthNumber = monthNumber,


                    isCurrent =
                        year == currentYear
                                &&
                                monthNumber == currentMonth,


                    report =
                        reports.firstOrNull {

                            it.year == year &&
                                    it.month == monthNumber

                        },


                    onClick = {

                        onMonthClick(
                            year,
                            monthNumber
                        )

                    },

                    completion =
                        reports
                            .firstOrNull {
                                it.year == year &&
                                        it.month == monthNumber
                            }
                            ?.let {
                                completion[it.id]
                            },
                    onLongClick = onLongClick

                )



            }


    }



}







@Composable
fun MonthItem(

    year:Int,

    month:Month,

    monthNumber:Int,

    isCurrent:Boolean,

    report:MonthReportEntity?,

    onClick:()->Unit,

    completion: Pair<Int,Int>?,

    onLongClick:(MonthReportEntity)->Unit

){



    val created =
        report != null


    val totalDays =
        month.length(false)


    val alpha =

        if(created)
            1f
        else
            0.45f


    val monthColor = when {


        !created ->

            MaterialTheme.colorScheme.onSecondary.copy(
                alpha = 0.45f
            )


        completion != null &&
                completion.first == completion.second ->

            WorkGreen


        isCurrent ->

            VacationBlue


        else ->

            SickYellow

    }




    Card(


        modifier = Modifier

            .fillMaxWidth()

            .padding(vertical = 3.dp)

            .alpha(alpha)
            .combinedClickable(

                onClick = {

                    onClick()

                },

                onLongClick = {

                    if(report != null){

                        onLongClick(report)

                    }

                }

            ),


        colors = CardDefaults.cardColors(

            containerColor = monthColor
        )


    ){


        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),


            horizontalArrangement =
                Arrangement.SpaceBetween,


            verticalAlignment =
                Alignment.CenterVertically

        ){


            Text(

                text = getMonthName(monthNumber),
                color = MaterialTheme.colorScheme.onSurface,

            )



            if(created){


                Text(

                    text =
                        completion?.let {

                            "${it.first}/${it.second}"

                        }
                            ?: "0/$totalDays",
                    color = MaterialTheme.colorScheme.onSecondary,

                )


            }
            else{


                Text(

                    text =
                        "Nije kreirano"

                )


            }



        }


    }



}

@Composable
fun CreateMonthDialog(

    year:Int,

    month:Int,

    workers:List<WorkerEntity>,

    selectedWorkers:Set<Long>,

    onWorkerToggle:(Long)->Unit,

    onDismiss:()->Unit,

    onCreate:()->Unit

){

    var showNoSelectedWorkersMessage by remember {
        mutableStateOf(false)
    }


    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,

        onDismissRequest = onDismiss,


        title = {

            Text(
                "Kreiranje izvještaja za ${getMonthName(month)} $year"
            )

        },


        text = {


            Column {


                Text(
                    "Odaberi radnike:"
                )


                Spacer(
                    Modifier.height(8.dp)
                )


                LazyColumn {


                    items(workers){ worker ->


                        Row(

                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween

                        ){


                            Text(

                                "${worker.firstName} ${worker.lastName}"

                            )


                            Checkbox(


                                checked =
                                    selectedWorkers.contains(worker.id),


                                onCheckedChange = {

                                    onWorkerToggle(
                                        worker.id
                                    )

                                }

                            )


                        }


                    }


                }


            }


        },


        confirmButton = {


            Button(
                onClick = {

                    if (selectedWorkers.isEmpty()) {
                        showNoSelectedWorkersMessage = true
                    } else {
                        showNoSelectedWorkersMessage = false
                        onCreate()
                    }

                }
            ) {
                Text("Kreiraj")
            }


        },


        dismissButton = {


            TextButton(

                onClick = onDismiss

            ){

                Text(
                    "Otkaži"
                )

            }


        }


    )
    if (showNoSelectedWorkersMessage) {

        AlertDialog(

            containerColor =
                MaterialTheme.colorScheme.surface,

            onDismissRequest = {
                showNoSelectedWorkersMessage = false
            },

            title = {
                Text("Nisu odabrani radnici")
            },

            text = {
                Text(
                    "Morate odabrati najmanje jednog radnika."
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        showNoSelectedWorkersMessage = false
                    }
                ) {
                    Text("Zatvori")
                }
            }
        )
    }
}

fun generateMonthEntries(
    year:Int,
    month:Int,
    monthlyWorkerId:Long
):List<WorkEntryEntity>{


    val days =
        YearMonth.of(
            year,
            month
        ).lengthOfMonth()



    val formatter =
        DateTimeFormatter.ofPattern(
            "yyyy-MM-dd"
        )



    return (1..days).map { day ->


        WorkEntryEntity(


            monthlyWorkerId = monthlyWorkerId,


            date =
                LocalDate.of(
                    year,
                    month,
                    day
                )
                    .format(formatter),


            value = "",


            type = "EMPTY",


            hours = 0.0


        )


    }

}

@Composable
fun AddWorkersDialog(

    year:Int,

    month:Int,

    workers:List<WorkerEntity>,

    selectedWorkers:Set<Long>,

    onWorkerToggle:(Long)->Unit,

    onDismiss:()->Unit,

    onAdd:()->Unit

) {
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,

        onDismissRequest = onDismiss,


        title = {

            Text(
                "Dodavanje radnika u ${getMonthName(month)} $year"
            )

        },


        text = {

            if(workers.isEmpty()){

                Text(
                    "Svi aktivni radnici su već dodani."
                )

            }
            else {


                Column {


                    Text(
                        "Odaberi radnike:"
                    )


                    Spacer(
                        Modifier.height(8.dp)
                    )


                    LazyColumn {


                        items(workers) { worker ->


                            Row(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween

                            ) {


                                Text(

                                    "${worker.firstName} ${worker.lastName}"

                                )


                                Checkbox(


                                    checked =
                                        selectedWorkers.contains(worker.id),


                                    onCheckedChange = {

                                        onWorkerToggle(
                                            worker.id
                                        )

                                    }

                                )


                            }


                        }


                    }


                }
            }

        },


        confirmButton = {

            if(workers.isNotEmpty()) {

                Button(

                    onClick = onAdd

                ){

                    Text(
                        "Dodaj"
                    )

                }

            }

        },


        dismissButton = {

            TextButton(

                onClick = onDismiss

            ){

                Text(
                    "Zatvori"
                )

            }

        }


    )

}