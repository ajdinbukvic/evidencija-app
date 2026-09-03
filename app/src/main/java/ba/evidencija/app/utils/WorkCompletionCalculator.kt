package ba.evidencija.app.utils

import ba.evidencija.app.data.local.entity.WorkEntryEntity
import java.time.LocalDate
import java.time.YearMonth


fun getDayCompletion(
    entries: List<WorkEntryEntity>,
    date: LocalDate,
    totalWorkers: Int
): Pair<Int, Int> {


    val completedWorkers =
        entries
            .filter {

                it.date == date.toString()
                        &&
                        it.value.isNotBlank()

            }
            .size


    return Pair(
        completedWorkers,
        totalWorkers
    )

}


fun getMonthCompletion(
    entries: List<WorkEntryEntity>,
    year: Int,
    month: Int,
    totalWorkers: Int
): Pair<Int, Int> {


    val totalDays =
        YearMonth
            .of(
                year,
                month
            )
            .lengthOfMonth()



    val completedDays =
        (1..totalDays)
            .count { day ->


                val date =
                    LocalDate.of(
                        year,
                        month,
                        day
                    )


                val workersFilled =
                    entries
                        .filter {

                            it.date ==
                                    date.toString()
                                    &&
                                    it.value.isNotBlank()

                        }
                        .map {
                            it.monthlyWorkerId
                        }
                        .distinct()
                        .count()



                workersFilled == totalWorkers

            }



    return Pair(
        completedDays,
        totalDays
    )

}