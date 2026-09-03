package ba.evidencija.app.ui.screens.statistics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ba.evidencija.app.data.local.entity.WorkerEntity
import ba.evidencija.app.ui.viewmodel.MonthlyStatistics
import ba.evidencija.app.ui.viewmodel.StatisticsViewModel
import ba.evidencija.app.ui.viewmodel.WorkerMonthlyStatistics
import ba.evidencija.app.ui.viewmodel.WorkerYearStatistics
import ba.evidencija.app.ui.viewmodel.YearStatistics
import java.text.NumberFormat
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatisticsScreen(
    statisticsViewModel: StatisticsViewModel = hiltViewModel()
) {

    val workers by
    statisticsViewModel
        .workers
        .collectAsState()

    val years by
    statisticsViewModel
        .availableYears
        .collectAsState()

    val selectedWorkerId by
    statisticsViewModel
        .selectedWorkerId
        .collectAsState()

    val selectedYear by
    statisticsViewModel
        .selectedYear
        .collectAsState()

    val statistics by
    statisticsViewModel
        .statistics
        .collectAsState()

    var workerDropdownExpanded by
    remember {
        mutableStateOf(false)
    }

    var yearDropdownExpanded by
    remember {
        mutableStateOf(false)
    }

    var monthDropdownExpanded by
    remember {
        mutableStateOf(false)
    }

    var selectedMonth by
    remember {
        mutableStateOf<Int?>(null)
    }


    val selectedWorker =
        workers.firstOrNull {
            it.id == selectedWorkerId
        }

    val workerLabel =
        selectedWorker?.let {
            "${it.firstName} ${it.lastName}"
        } ?: "Svi radnici"


    val monthLabel =
        selectedMonth?.let {
            monthName(it)
        } ?: "Svi mjeseci"


    val filteredStatistics =
        statistics.mapNotNull { yearStatistics ->

            val filteredMonths =
                if (selectedMonth == null) {

                    yearStatistics.months

                } else {

                    yearStatistics.months.filter {
                        it.month == selectedMonth
                    }
                }

            if (filteredMonths.isEmpty()) {
                null
            } else {
                yearStatistics.copy(
                    months = filteredMonths
                )
            }
        }


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(
            text = "Statistika",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )


        Text(
            text = "Radnik",
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    workerDropdownExpanded = true
                }
            ) {

                Text(
                    text = workerLabel,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
            }

            DropdownMenu(
                containerColor = MaterialTheme.colorScheme.surface,
                expanded = workerDropdownExpanded,
                onDismissRequest = {
                    workerDropdownExpanded = false
                }
            ) {


                DropdownMenuItem(
                    text = {
                        Text("Svi radnici")
                    },
                    onClick = {

                        statisticsViewModel.selectWorker(
                            StatisticsViewModel.ALL_WORKERS_ID
                        )

                        workerDropdownExpanded = false
                    }
                )


                workers
                    .filter {
                        !it.isDeleted
                    }
                    .sortedWith(
                        compareBy<WorkerEntity> {
                            it.firstName
                        }.thenBy {
                            it.lastName
                        }
                    )
                    .forEach { worker ->

                        DropdownMenuItem(
                            text = {

                                Text(
                                    "${worker.firstName} ${worker.lastName}"
                                )
                            },
                            onClick = {

                                statisticsViewModel.selectWorker(
                                    worker.id
                                )

                                workerDropdownExpanded = false
                            }
                        )
                    }
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Text(
            text = "Godina",
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    yearDropdownExpanded = true
                }
            ) {

                Text(
                    text =
                        if (
                            selectedYear ==
                            StatisticsViewModel.ALL_YEARS
                        ) {
                            "Sve godine"
                        } else {
                            selectedYear.toString()
                        },
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
            }

            DropdownMenu(
                containerColor = MaterialTheme.colorScheme.surface,
                expanded = yearDropdownExpanded,
                onDismissRequest = {
                    yearDropdownExpanded = false
                }
            ) {

                DropdownMenuItem(
                    text = {
                        Text("Sve godine")
                    },
                    onClick = {

                        statisticsViewModel.selectYear(
                            StatisticsViewModel.ALL_YEARS
                        )

                        yearDropdownExpanded = false
                    }
                )

                years.forEach { year ->

                    DropdownMenuItem(
                        text = {
                            Text(year.toString())
                        },
                        onClick = {

                            statisticsViewModel.selectYear(
                                year
                            )

                            yearDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Text(
            text = "Mjesec",
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    monthDropdownExpanded = true
                }
            ) {

                Text(
                    text = monthLabel,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
            }

            DropdownMenu(
                containerColor = MaterialTheme.colorScheme.surface,
                expanded = monthDropdownExpanded,
                onDismissRequest = {
                    monthDropdownExpanded = false
                }
            ) {


                DropdownMenuItem(
                    text = {
                        Text("Svi mjeseci")
                    },
                    onClick = {

                        selectedMonth = null

                        monthDropdownExpanded = false
                    }
                )


                (1..12).forEach { month ->

                    DropdownMenuItem(
                        text = {
                            Text(monthName(month))
                        },
                        onClick = {

                            selectedMonth = month

                            monthDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )


        if (filteredStatistics.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondary
                )
            ) {

                Text(
                    text =
                        if (years.isEmpty()) {
                            "Trenutno nema podataka za prikaz statistike."
                        } else {
                            "Za odabrani period nema podataka."
                        },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    textAlign = TextAlign.Center
                )
            }

        } else {


            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {


                if (
                    selectedWorkerId ==
                    StatisticsViewModel.ALL_WORKERS_ID
                ) {

                    val workerGroups =
                        groupStatisticsByWorker(
                            filteredStatistics
                        )

                    items(
                        items = workerGroups,
                        key = {
                            it.workerId
                        }
                    ) { workerGroup ->

                        WorkerStatisticsCard(
                            workerGroup = workerGroup,
                            selectedYear = selectedYear
                        )
                    }

                } else {


                    val workerGroups =
                        groupStatisticsByWorker(
                            filteredStatistics
                        )

                    items(
                        items = workerGroups,
                        key = {
                            it.workerId
                        }
                    ) { workerGroup ->

                        WorkerStatisticsCard(
                            workerGroup = workerGroup,
                            selectedYear = selectedYear
                        )
                    }
                }
            }
        }
    }
}


private data class WorkerStatisticsGroup(
    val workerId: Long,
    val workerName: String,
    val years: List<YearStatistics>
)


private fun groupStatisticsByWorker(
    statistics: List<YearStatistics>
): List<WorkerStatisticsGroup> {

    val workers =
        statistics
            .flatMap { year ->
                year.months
                    .flatMap { month ->
                        month.workers
                    }
            }
            .groupBy {
                it.workerId
            }

    return workers
        .map { (workerId, workerMonths) ->

            val workerName =
                workerMonths
                    .firstOrNull()
                    ?.workerName
                    ?: "Nepoznat radnik"

            val years =
                workerMonths
                    .groupBy {
                        it.year
                    }
                    .toSortedMap(
                        compareByDescending {
                            it
                        }
                    )
                    .map { (year, workerMonths) ->

                        val monthlyStatistics =
                            workerMonths
                                .groupBy {
                                    it.month
                                }
                                .toSortedMap()
                                .map { (month, workerStats) ->

                                    val worker =
                                        workerStats.first()

                                    MonthlyStatistics(
                                        year = year,

                                        month = month,

                                        daysInMonth =
                                            worker.daysInMonth,

                                        workers =
                                            listOf(worker)
                                    )
                                }


                        val yearWorkerStatistics =
                            listOf(
                                WorkerYearStatistics(

                                    workerId =
                                        workerId,

                                    workerName =
                                        workerName,

                                    totalDays =
                                        workerMonths.sumOf {
                                            it.daysInMonth
                                        },

                                    totalHours =
                                        workerMonths.sumOf {
                                            it.totalHours
                                        },

                                    totalWorkDays =
                                        workerMonths.sumOf {
                                            it.workDays
                                        },

                                    totalNonWorkingDays =
                                        workerMonths.sumOf {
                                            it.nonWorkingDays
                                        },

                                    totalSickDays =
                                        workerMonths.sumOf {
                                            it.sickDays
                                        },

                                    totalVacationDays =
                                        workerMonths.sumOf {
                                            it.vacationDays
                                        },

                                    totalUnfilledDays =
                                        workerMonths.sumOf {
                                            it.unfilledDays
                                        },

                                    totalSalary =
                                        workerMonths
                                            .mapNotNull {
                                                it.salary
                                            }
                                            .takeIf {
                                                it.isNotEmpty()
                                            }
                                            ?.sum()
                                )
                            )


                        YearStatistics(
                            year = year,
                            months = monthlyStatistics,
                            workers = yearWorkerStatistics
                        )
                    }

            WorkerStatisticsGroup(
                workerId = workerId,
                workerName = workerName,
                years = years
            )
        }
        .sortedBy {
            it.workerName
        }
}


@Composable
private fun WorkerStatisticsCard(
    workerGroup: WorkerStatisticsGroup,
    selectedYear: Int
) {

    var expanded by
    remember(
        workerGroup.workerId
    ) {
        mutableStateOf(true)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expanded = !expanded
                    },
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = workerGroup.workerName,
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleLarge,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    color = MaterialTheme.colorScheme.primary,
                    text =
                        if (expanded) {
                            "▲"
                        } else {
                            "▼"
                        }
                )
            }

            if (expanded) {

                Spacer(
                    modifier = Modifier.height(12.dp)
                )


                if (
                    selectedYear !=
                    StatisticsViewModel.ALL_YEARS
                ) {

                    workerGroup.years
                        .firstOrNull {
                            it.year == selectedYear
                        }
                        ?.let { yearStatistics ->

                            WorkerYearDetails(
                                yearStatistics =
                                    yearStatistics
                            )
                        }

                } else {


                    workerGroup.years
                        .forEach { yearStatistics ->

                            WorkerYearDetails(
                                yearStatistics =
                                    yearStatistics
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )
                        }


                    if (
                        workerGroup.years.size > 1
                    ) {

                        WorkerTotalCard(
                            title = "Ukupno za sve godine",
                            years =
                                workerGroup.years
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun WorkerYearDetails(
    yearStatistics: YearStatistics
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text =
                "Godina ${yearStatistics.year}",
            style =
                MaterialTheme.typography.titleMedium,
            fontWeight =
                FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )


        yearStatistics.months
            .sortedBy {
                it.month
            }
            .forEach { monthStatistics ->

                WorkerMonthRow(
                    monthStatistics =
                        monthStatistics
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )
            }

        Spacer(
            modifier = Modifier.height(4.dp)
        )


        WorkerTotalCard(
            title =
                "Ukupno za ${yearStatistics.year}",
            years =
                listOf(yearStatistics)
        )
    }
}


@Composable
private fun WorkerMonthRow(
    monthStatistics: MonthlyStatistics
) {

    val worker =
        monthStatistics.workers.firstOrNull()
            ?: return

    val monthName =
        monthName(
            monthStatistics.month
        )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {


            Text(
                text = monthName,
                style =
                    MaterialTheme.typography.titleSmall,
                fontWeight =
                    FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )


            StatisticRow(
                label = "Broj dana",
                value =
                    worker.daysInMonth.toString()
            )

            StatisticRow(
                label = "Ukupno sati",
                value =
                    "${formatHours(worker.totalHours)} h"
            )

            StatisticRow(
                label = "Radni dani",
                value =
                    worker.workDays.toString()
            )

            StatisticRow(
                label = "Neradni dani (-)",
                value =
                    worker.nonWorkingDays.toString()
            )

            StatisticRow(
                label = "Bolovanje (B)",
                value =
                    worker.sickDays.toString()
            )

            StatisticRow(
                label = "Dopust (D)",
                value =
                    worker.vacationDays.toString()
            )

            StatisticRow(
                label = "Nepopunjeni dani",
                value =
                    worker.unfilledDays.toString()
            )


            if (worker.hourRate != null) {

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                StatisticRow(
                    label = "Satnica",
                    value =
                        formatMoney(
                            worker.hourRate
                        )
                )

                StatisticRow(
                    label = "Obračun plate",
                    value =
                        formatMoney(
                            worker.salary ?: 0.0
                        )
                )
            }
        }
    }
}


@Composable
private fun WorkerTotalCard(
    title: String,
    years: List<YearStatistics>
) {


    val workers =
        years
            .flatMap {
                it.months
            }
            .flatMap {
                it.workers
            }

    if (workers.isEmpty()) {
        return
    }


    val totalHours =
        workers.sumOf {
            it.totalHours
        }

    val totalWorkDays =
        workers.sumOf {
            it.workDays
        }

    val totalNonWorkingDays =
        workers.sumOf {
            it.nonWorkingDays
        }

    val totalSickDays =
        workers.sumOf {
            it.sickDays
        }

    val totalVacationDays =
        workers.sumOf {
            it.vacationDays
        }

    val totalUnfilledDays =
        workers.sumOf {
            it.unfilledDays
        }

    val totalSalary =
        workers
            .mapNotNull {
                it.salary
            }
            .takeIf {
                it.isNotEmpty()
            }
            ?.sum()



    val totalCalendarDays =
        workers
            .groupBy {
                "${it.year}-${it.month}"
            }
            .values
            .sumOf { monthWorkers ->

                monthWorkers
                    .first()
                    .daysInMonth
            }



    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.secondary
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleSmall,
                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            StatisticRow(
                label = "Ukupno dana",
                value =
                    totalCalendarDays.toString()
            )

            StatisticRow(
                label = "Ukupno sati",
                value =
                    "${formatHours(totalHours)} h"
            )

            StatisticRow(
                label = "Radni dani",
                value =
                    totalWorkDays.toString()
            )

            StatisticRow(
                label = "Neradni dani (-)",
                value =
                    totalNonWorkingDays.toString()
            )

            StatisticRow(
                label = "Bolovanje (B)",
                value =
                    totalSickDays.toString()
            )

            StatisticRow(
                label = "Dopust (D)",
                value =
                    totalVacationDays.toString()
            )

            StatisticRow(
                label = "Nepopunjeni dani",
                value =
                    totalUnfilledDays.toString()
            )



            if (totalSalary != null) {

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                StatisticRow(
                    label = "Ukupno obračunata plata",
                    value =
                        formatMoney(
                            totalSalary
                        )
                )
            }
        }
    }
}


@Composable
private fun StatisticRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement =
            Arrangement.SpaceBetween,
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = label,
            style =
                MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            style =
                MaterialTheme.typography.bodyMedium,
            fontWeight =
                FontWeight.Medium
        )
    }
}


private fun monthName(
    month: Int
): String {

    return Month
        .of(month)
        .getDisplayName(
            TextStyle.FULL,
            Locale("bs", "BA")
        )
        .replaceFirstChar {
            it.uppercase()
        }
}


private fun formatHours(
    hours: Double
): String {

    return if (hours % 1.0 == 0.0) {

        hours
            .toInt()
            .toString()

    } else {

        String.format(
            Locale.US,
            "%.2f",
            hours
        )
    }
}


private fun formatMoney(
    value: Double
): String {

    val formatter =
        NumberFormat.getNumberInstance(
            Locale("bs", "BA")
        )

    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2

    return "${formatter.format(value)} €"
}