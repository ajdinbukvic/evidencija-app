package ba.evidencija.app.export

enum class ExportLayout {

    DAYS_AS_COLUMNS,

    WORKERS_AS_COLUMNS

}

data class ExportOptions(

    val layout: ExportLayout = ExportLayout.DAYS_AS_COLUMNS,

    val colored: Boolean = true,

    val includeLegend: Boolean = true,

    val includeNotes: Boolean = true,

    val includeTotals: Boolean = true,

    val includeGeneratedDate: Boolean = true

)