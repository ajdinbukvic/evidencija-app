package ba.evidencija.app.export

import java.time.LocalDate

import ba.evidencija.app.data.local.entity.WorkEntryEntity
import ba.evidencija.app.data.local.entity.MonthlyWorkerWithWorker

object ExportDataMapper {

    fun map(

        year: Int,

        month: Int,

        monthlyWorkers: List<MonthlyWorkerWithWorker>,

        workEntries: List<WorkEntryEntity>

    ): MonthlyExportData {

        val rows = monthlyWorkers.map { monthlyWorker ->

            val entriesForWorker = workEntries
                .filter {

                    it.monthlyWorkerId ==
                            monthlyWorker.monthlyWorker.id

                }
                .sortedBy {

                    it.date

                }

            val dailyValues = entriesForWorker
                .mapNotNull { entry ->

                    val date = parseDate(entry.date)
                        ?: return@mapNotNull null

                    if (
                        date.year != year ||
                        date.monthValue != month
                    ) {
                        return@mapNotNull null
                    }

                    date.dayOfMonth to entry.value

                }
                .toMap()

            val totalHours = entriesForWorker.sumOf {

                it.hours

            }

            val notes = entriesForWorker
                .mapNotNull { entry ->

                    val note = entry.note
                        ?.trim()
                        ?.takeIf {
                            it.isNotEmpty()
                        }
                        ?: return@mapNotNull null

                    val date = parseDate(entry.date)
                        ?: return@mapNotNull null

                    if (
                        date.year != year ||
                        date.monthValue != month
                    ) {
                        return@mapNotNull null
                    }

                    ExportNote(

                        day = date.dayOfMonth,

                        date = entry.date,

                        text = note

                    )

                }
                .sortedBy {

                    it.day

                }

            ExportWorkerRow(

                workerId =
                    monthlyWorker.worker.id,

                monthlyWorkerId =
                    monthlyWorker.monthlyWorker.id,

                workerName =
                    "${monthlyWorker.worker.firstName} " +
                            monthlyWorker.worker.lastName,

                dailyValues = dailyValues,

                totalHours = totalHours,

                notes = notes

            )

        }

        return MonthlyExportData(

            year = year,

            month = month,

            workers = rows

        )

    }

    private fun parseDate(
        value: String
    ): LocalDate? {

        return runCatching {

            LocalDate.parse(value)

        }.getOrNull()

    }
}