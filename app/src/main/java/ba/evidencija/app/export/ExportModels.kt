package ba.evidencija.app.export

data class MonthlyExportData(

    val year: Int,

    val month: Int,

    val workers: List<ExportWorkerRow>

)

data class ExportWorkerRow(

    val workerId: Long,

    val monthlyWorkerId: Long,

    val workerName: String,

    val dailyValues: Map<Int, String>,

    val totalHours: Double,

    val notes: List<ExportNote>

)

data class ExportNote(

    val day: Int,

    val date: String,

    val text: String

)