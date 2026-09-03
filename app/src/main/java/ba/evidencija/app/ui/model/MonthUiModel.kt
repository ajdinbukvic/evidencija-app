package ba.evidencija.app.ui.model


data class MonthUiModel(

    val year:Int,

    val month:Int,

    val monthName:String,

    val exists:Boolean,

    val completedDays:Int,

    val totalDays:Int,

    val isCurrent:Boolean

)