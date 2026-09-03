package ba.evidencija.app.ui.model

data class WorkerStatistics(

    val workerId: Long,

    val monthlyWorkerId: Long,

    val workerName: String,

    val year: Int,

    val month: Int,

    val daysInMonth: Int,

    val totalHours: Double,

    val workingDays: Int,

    val nonWorkingDays: Int,

    val sickDays: Int,

    val vacationDays: Int,

    val unfilledDays: Int,

    val hourRate: Double?,

    val salary: Double?

)