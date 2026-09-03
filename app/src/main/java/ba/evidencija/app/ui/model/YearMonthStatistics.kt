package ba.evidencija.app.ui.model

data class YearMonthStatistics(
    val year: Int,
    val month: Int,
    val monthName: String,

    val daysInMonth: Int,

    val totalHours: Double,
    val workingDays: Int,
    val nonWorkingDays: Int,
    val sickDays: Int,
    val vacationDays: Int,
    val unfilledDays: Int
)