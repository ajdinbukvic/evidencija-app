package ba.evidencija.app.util


fun getMonthName(month:Int):String {

    return when(month){

        1 -> "Januar"
        2 -> "Februar"
        3 -> "Mart"
        4 -> "April"
        5 -> "Maj"
        6 -> "Juni"
        7 -> "Juli"
        8 -> "August"
        9 -> "Septembar"
        10 -> "Oktobar"
        11 -> "Novembar"
        12 -> "Decembar"

        else -> ""

    }

}