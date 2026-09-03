package ba.evidencija.app.util


data class WorkStatus(

    val type:String,

    val hours:Double

)



fun parseWorkValue(
    value:String
):WorkStatus {


    return when(
        value.trim()
            .uppercase()
    ){


        "B" -> WorkStatus(

            type = "SICK",

            hours = 8.0

        )


        "D" -> WorkStatus(

            type = "DAY_OFF",

            hours = 8.0

        )


        "-" -> WorkStatus(

            type = "EMPTY",

            hours = 0.0

        )


        "" -> WorkStatus(

            type = "EMPTY",

            hours = 0.0

        )


        else -> {


            val hours =
                value.toDoubleOrNull()
                    ?: 0.0


            WorkStatus(

                type = "WORK",

                hours = hours

            )


        }

    }


}