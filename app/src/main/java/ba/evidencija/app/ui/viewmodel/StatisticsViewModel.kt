package ba.evidencija.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.evidencija.app.data.local.entity.MonthReportEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerEntity
import ba.evidencija.app.data.local.entity.WorkEntryEntity
import ba.evidencija.app.data.local.entity.WorkerEntity
import ba.evidencija.app.data.repository.MonthReportRepository
import ba.evidencija.app.data.repository.MonthlyWorkerRepository
import ba.evidencija.app.data.repository.WorkEntryRepository
import ba.evidencija.app.data.repository.WorkerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth
import javax.inject.Inject


data class WorkerMonthlyStatistics(

    val workerId: Long,

    val workerName: String,

    val year: Int,

    val month: Int,

    val daysInMonth: Int,

    val totalHours: Double,

    val workDays: Int,

    val nonWorkingDays: Int,

    val sickDays: Int,

    val vacationDays: Int,

    val unfilledDays: Int,

    val hourRate: Double?,

    val salary: Double?
)


data class WorkerYearStatistics(

    val workerId: Long,

    val workerName: String,

    val totalDays: Int,

    val totalHours: Double,

    val totalWorkDays: Int,

    val totalNonWorkingDays: Int,

    val totalSickDays: Int,

    val totalVacationDays: Int,

    val totalUnfilledDays: Int,

    val totalSalary: Double?
)


data class MonthlyStatistics(

    val year: Int,

    val month: Int,

    val daysInMonth: Int,

    val workers: List<WorkerMonthlyStatistics>
)

data class YearStatistics(

    val year: Int,

    val months: List<MonthlyStatistics>,

    val workers: List<WorkerYearStatistics>
)


data class WorkerOverallStatistics(

    val workerId: Long,

    val workerName: String,

    val totalDays: Int,

    val totalHours: Double,

    val totalWorkDays: Int,

    val totalNonWorkingDays: Int,

    val totalSickDays: Int,

    val totalVacationDays: Int,

    val totalUnfilledDays: Int,

    val totalSalary: Double?
)


data class StatisticsInput(

    val reports: List<MonthReportEntity>,

    val monthlyWorkers: List<MonthlyWorkerEntity>,

    val workEntries: List<WorkEntryEntity>,

    val workers: List<WorkerEntity>
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(

    private val workerRepository: WorkerRepository,

    private val monthReportRepository: MonthReportRepository,

    private val monthlyWorkerRepository: MonthlyWorkerRepository,

    private val workEntryRepository: WorkEntryRepository

) : ViewModel() {

    companion object {

        const val ALL_WORKERS_ID = -1L

        const val ALL_YEARS = -1

        const val ALL_MONTHS = -1
    }

    val workers: StateFlow<List<WorkerEntity>> =

        workerRepository
            .getAllWorkers()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    private val allWorkersForStatistics:
            StateFlow<List<WorkerEntity>> =

        workerRepository
            .getAllWorkersIncludingDeleted()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    private val reports:
            StateFlow<List<MonthReportEntity>> =

        monthReportRepository
            .getAllReports()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    private val monthlyWorkers:
            StateFlow<List<MonthlyWorkerEntity>> =

        monthlyWorkerRepository
            .getAllMonthlyWorkers()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    private val workEntries:
            StateFlow<List<WorkEntryEntity>> =

        workEntryRepository
            .getAllEntries()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    val availableYears: StateFlow<List<Int>> =

        reports
            .map { reportsList ->

                reportsList
                    .map { it.year }
                    .distinct()
                    .sortedDescending()

            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    private val _selectedWorkerId =
        MutableStateFlow(ALL_WORKERS_ID)

    val selectedWorkerId: StateFlow<Long> =
        _selectedWorkerId

    private val _selectedYear =
        MutableStateFlow(ALL_YEARS)

    val selectedYear: StateFlow<Int> =
        _selectedYear

    private val _selectedMonth =
        MutableStateFlow(ALL_MONTHS)

    val selectedMonth: StateFlow<Int> =
        _selectedMonth

    private val statisticsInputs =

        combine(
            reports,
            monthlyWorkers,
            workEntries,
            allWorkersForStatistics
        ) { reportsList,
            monthlyWorkersList,
            workEntriesList,
            workersList ->

            StatisticsInput(
                reports = reportsList,
                monthlyWorkers = monthlyWorkersList,
                workEntries = workEntriesList,
                workers = workersList
            )
        }


    val statistics:
            StateFlow<List<YearStatistics>> =

        combine(
            statisticsInputs,
            selectedWorkerId,
            selectedYear,
            selectedMonth
        ) { input,
            selectedWorker,
            selectedYearValue,
            selectedMonthValue ->

            calculateStatistics(
                reports = input.reports,
                monthlyWorkers = input.monthlyWorkers,
                workEntries = input.workEntries,
                workers = input.workers,
                selectedWorkerId = selectedWorker,
                selectedYear = selectedYearValue,
                selectedMonth = selectedMonthValue
            )

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )


    val overallStatistics:
            StateFlow<List<WorkerOverallStatistics>> =

        combine(
            statisticsInputs,
            selectedWorkerId,
            selectedMonth
        ) { input,
            selectedWorker,
            selectedMonthValue ->

            calculateOverallStatistics(
                reports = input.reports,
                monthlyWorkers = input.monthlyWorkers,
                workEntries = input.workEntries,
                workers = input.workers,
                selectedWorkerId = selectedWorker,
                selectedMonth = selectedMonthValue
            )

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )


    fun selectWorker(
        workerId: Long
    ) {
        _selectedWorkerId.value = workerId
    }


    fun selectYear(
        year: Int
    ) {
        _selectedYear.value = year
    }


    fun selectMonth(
        month: Int
    ) {
        _selectedMonth.value = month
    }


    private fun calculateStatistics(

        reports: List<MonthReportEntity>,

        monthlyWorkers: List<MonthlyWorkerEntity>,

        workEntries: List<WorkEntryEntity>,

        workers: List<WorkerEntity>,

        selectedWorkerId: Long,

        selectedYear: Int,

        selectedMonth: Int

    ): List<YearStatistics> {

        if (reports.isEmpty()) {
            return emptyList()
        }


        val filteredReports =

            reports
                .filter { report ->

                    selectedYear == ALL_YEARS ||
                            report.year == selectedYear

                }
                .filter { report ->

                    selectedMonth == ALL_MONTHS ||
                            report.month == selectedMonth

                }
                .sortedWith(

                    compareByDescending<MonthReportEntity> {
                        it.year
                    }.thenBy {
                        it.month
                    }

                )

        if (filteredReports.isEmpty()) {
            return emptyList()
        }


        val reportsById =
            filteredReports.associateBy {
                it.id
            }


        val workersById =
            workers.associateBy {
                it.id
            }


        val filteredMonthlyWorkers =

            monthlyWorkers
                .filter { monthlyWorker ->

                    reportsById.containsKey(
                        monthlyWorker.monthReportId
                    )

                }
                .filter { monthlyWorker ->

                    selectedWorkerId == ALL_WORKERS_ID ||
                            monthlyWorker.workerId ==
                            selectedWorkerId

                }
                .filter {
                    it.included
                }

        if (filteredMonthlyWorkers.isEmpty()) {
            return emptyList()
        }


        return filteredMonthlyWorkers

            .groupBy { monthlyWorker ->

                reportsById[
                    monthlyWorker.monthReportId
                ]!!.year

            }

            .toSortedMap(
                compareByDescending<Int> {
                    it
                }
            )

            .map { (year, monthlyWorkersForYear) ->


                val months: List<MonthlyStatistics> =

                    monthlyWorkersForYear

                        .groupBy { monthlyWorker ->

                            reportsById[
                                monthlyWorker.monthReportId
                            ]!!.month

                        }

                        .toSortedMap()

                        .map { (month, monthlyWorkersForMonth) ->

                            val report =

                                filteredReports.first {

                                    it.year == year &&
                                            it.month == month

                                }

                            val daysInMonth =

                                YearMonth
                                    .of(
                                        year,
                                        month
                                    )
                                    .lengthOfMonth()


                            val workerStatistics:
                                    List<WorkerMonthlyStatistics> =

                                monthlyWorkersForMonth

                                    .mapNotNull { monthlyWorker ->

                                        val worker =

                                            workersById[
                                                monthlyWorker.workerId
                                            ]
                                                ?: return@mapNotNull null

                                        val entries =

                                            workEntries.filter {

                                                it.monthlyWorkerId ==
                                                        monthlyWorker.id

                                            }

                                        calculateWorkerStatistics(

                                            monthlyWorker =
                                                monthlyWorker,

                                            worker =
                                                worker,

                                            report =
                                                report,

                                            entries =
                                                entries,

                                            daysInMonth =
                                                daysInMonth

                                        )

                                    }

                                    .sortedBy {
                                        it.workerName
                                    }

                            MonthlyStatistics(

                                year = year,

                                month = month,

                                daysInMonth =
                                    daysInMonth,

                                workers =
                                    workerStatistics

                            )
                        }


                val yearWorkers:
                        List<WorkerYearStatistics> =

                    monthlyWorkersForYear

                        .groupBy {
                            it.workerId
                        }

                        .mapNotNull {
                                (workerId, workerMonthlyRecords) ->

                            val worker =

                                workersById[
                                    workerId
                                ]
                                    ?: return@mapNotNull null

                            val monthlyStatistics:
                                    List<WorkerMonthlyStatistics> =

                                workerMonthlyRecords
                                    .mapNotNull {
                                            monthlyWorker ->

                                        val report =

                                            reportsById[
                                                monthlyWorker
                                                    .monthReportId
                                            ]
                                                ?: return@mapNotNull null

                                        val daysInMonth =

                                            YearMonth
                                                .of(
                                                    report.year,
                                                    report.month
                                                )
                                                .lengthOfMonth()

                                        val entries =

                                            workEntries.filter {

                                                it.monthlyWorkerId ==
                                                        monthlyWorker.id

                                            }

                                        calculateWorkerStatistics(

                                            monthlyWorker =
                                                monthlyWorker,

                                            worker =
                                                worker,

                                            report =
                                                report,

                                            entries =
                                                entries,

                                            daysInMonth =
                                                daysInMonth

                                        )
                                    }

                            if (monthlyStatistics.isEmpty()) {
                                return@mapNotNull null
                            }

                            WorkerYearStatistics(

                                workerId =
                                    workerId,

                                workerName =
                                    "${worker.firstName} ${worker.lastName}",

                                totalDays =
                                    monthlyStatistics.sumOf {
                                        it.daysInMonth
                                    },

                                totalHours =
                                    monthlyStatistics.sumOf {
                                        it.totalHours
                                    },

                                totalWorkDays =
                                    monthlyStatistics.sumOf {
                                        it.workDays
                                    },

                                totalNonWorkingDays =
                                    monthlyStatistics.sumOf {
                                        it.nonWorkingDays
                                    },

                                totalSickDays =
                                    monthlyStatistics.sumOf {
                                        it.sickDays
                                    },

                                totalVacationDays =
                                    monthlyStatistics.sumOf {
                                        it.vacationDays
                                    },

                                totalUnfilledDays =
                                    monthlyStatistics.sumOf {
                                        it.unfilledDays
                                    },

                                totalSalary =
                                    calculateTotalSalary(
                                        monthlyStatistics
                                    )
                            )
                        }

                        .sortedBy {
                            it.workerName
                        }


                YearStatistics(

                    year = year,

                    months = months,

                    workers = yearWorkers
                )
            }
    }


    private fun calculateOverallStatistics(

        reports: List<MonthReportEntity>,

        monthlyWorkers: List<MonthlyWorkerEntity>,

        workEntries: List<WorkEntryEntity>,

        workers: List<WorkerEntity>,

        selectedWorkerId: Long,

        selectedMonth: Int

    ): List<WorkerOverallStatistics> {

        if (reports.isEmpty()) {
            return emptyList()
        }


        val filteredReports =

            reports.filter { report ->

                selectedMonth == ALL_MONTHS ||
                        report.month == selectedMonth

            }

        val reportsById =
            filteredReports.associateBy {
                it.id
            }

        val workersById =
            workers.associateBy {
                it.id
            }

        val filteredMonthlyWorkers =

            monthlyWorkers

                .filter {

                    reportsById.containsKey(
                        it.monthReportId
                    )

                }

                .filter {

                    selectedWorkerId == ALL_WORKERS_ID ||
                            it.workerId ==
                            selectedWorkerId

                }

                .filter {
                    it.included
                }

        return filteredMonthlyWorkers

            .groupBy {
                it.workerId
            }

            .mapNotNull {
                    (workerId, records) ->

                val worker =

                    workersById[
                        workerId
                    ]
                        ?: return@mapNotNull null

                val monthlyStatistics:

                        List<WorkerMonthlyStatistics> =

                    records.mapNotNull {
                            monthlyWorker ->

                        val report =

                            reportsById[
                                monthlyWorker.monthReportId
                            ]
                                ?: return@mapNotNull null

                        val daysInMonth =

                            YearMonth
                                .of(
                                    report.year,
                                    report.month
                                )
                                .lengthOfMonth()

                        val entries =

                            workEntries.filter {

                                it.monthlyWorkerId ==
                                        monthlyWorker.id

                            }

                        calculateWorkerStatistics(

                            monthlyWorker =
                                monthlyWorker,

                            worker =
                                worker,

                            report =
                                report,

                            entries =
                                entries,

                            daysInMonth =
                                daysInMonth

                        )
                    }

                if (monthlyStatistics.isEmpty()) {
                    return@mapNotNull null
                }

                WorkerOverallStatistics(

                    workerId =
                        workerId,

                    workerName =
                        "${worker.firstName} ${worker.lastName}",

                    totalDays =
                        monthlyStatistics.sumOf {
                            it.daysInMonth
                        },

                    totalHours =
                        monthlyStatistics.sumOf {
                            it.totalHours
                        },

                    totalWorkDays =
                        monthlyStatistics.sumOf {
                            it.workDays
                        },

                    totalNonWorkingDays =
                        monthlyStatistics.sumOf {
                            it.nonWorkingDays
                        },

                    totalSickDays =
                        monthlyStatistics.sumOf {
                            it.sickDays
                        },

                    totalVacationDays =
                        monthlyStatistics.sumOf {
                            it.vacationDays
                        },

                    totalUnfilledDays =
                        monthlyStatistics.sumOf {
                            it.unfilledDays
                        },

                    totalSalary =
                        calculateTotalSalary(
                            monthlyStatistics
                        )
                )
            }

            .sortedBy {
                it.workerName
            }
    }


    private fun calculateTotalSalary(

        statistics:
        List<WorkerMonthlyStatistics>

    ): Double? {

        val salaries =

            statistics
                .mapNotNull {
                    it.salary
                }

        if (salaries.isEmpty()) {
            return null
        }

        return salaries.sum()
    }


    private fun calculateWorkerStatistics(

        monthlyWorker: MonthlyWorkerEntity,

        worker: WorkerEntity,

        report: MonthReportEntity,

        entries: List<WorkEntryEntity>,

        daysInMonth: Int

    ): WorkerMonthlyStatistics {


        val totalHours =
            entries.sumOf {
                it.hours
            }



        val workDays =
            entries
                .filter {
                    val value =
                        it.value.trim()

                    value.isNotEmpty() &&
                            !value.equals(
                                "B",
                                ignoreCase = true
                            ) &&
                            !value.equals(
                                "D",
                                ignoreCase = true
                            ) &&
                            value != "-"
                }
                .map {
                    it.date
                }
                .distinct()
                .size



        val nonWorkingDays =
            entries
                .filter {
                    it.value.trim() == "-"
                }
                .map {
                    it.date
                }
                .distinct()
                .size



        val sickDays =
            entries
                .filter {
                    it.value.equals(
                        "B",
                        ignoreCase = true
                    )
                }
                .map {
                    it.date
                }
                .distinct()
                .size



        val vacationDays =
            entries
                .filter {
                    it.value.equals(
                        "D",
                        ignoreCase = true
                    )
                }
                .map {
                    it.date
                }
                .distinct()
                .size



        val completedDates =
            entries
                .filter {
                    it.value.trim().isNotEmpty()
                }
                .map {
                    it.date
                }
                .distinct()



        val unfilledDays =
            (
                    daysInMonth -
                            completedDates.size
                    )
                .coerceAtLeast(0)



        val hourRate =
            monthlyWorker
                .hourRateSnapshot
                .takeIf {
                    it > 0.0
                }



        val salary =
            hourRate?.let {
                totalHours * it
            }


        return WorkerMonthlyStatistics(

            workerId =
                worker.id,

            workerName =
                "${worker.firstName} ${worker.lastName}",

            year =
                report.year,

            month =
                report.month,

            daysInMonth =
                daysInMonth,

            totalHours =
                totalHours,

            workDays =
                workDays,

            nonWorkingDays =
                nonWorkingDays,

            sickDays =
                sickDays,

            vacationDays =
                vacationDays,

            unfilledDays =
                unfilledDays,

            hourRate =
                hourRate,

            salary =
                salary
        )
    }
}