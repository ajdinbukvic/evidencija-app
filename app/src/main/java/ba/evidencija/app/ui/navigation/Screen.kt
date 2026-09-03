package ba.evidencija.app.ui.navigation


sealed class Screen(
    val route: String,
    val title: String
) {


    object Home :
        Screen(
            route = "home",
            title = "Početna"
        )


    object Workers :
        Screen(
            route = "workers",
            title = "Radnici"
        )


    object Statistics :
        Screen(
            route = "statistics",
            title = "Statistika"
        )


    object Settings :
        Screen(
            route = "settings",
            title = "Postavke"
        )

    object MonthDetails :
        Screen(
            route = "month/{year}/{month}",
            title = "Evidencija"
        )

}