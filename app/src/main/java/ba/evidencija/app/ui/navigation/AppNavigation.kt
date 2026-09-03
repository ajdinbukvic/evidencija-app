package ba.evidencija.app.ui.navigation


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.*

import ba.evidencija.app.ui.screens.home.HomeScreen
import ba.evidencija.app.ui.screens.workers.WorkersScreen
import ba.evidencija.app.ui.screens.statistics.StatisticsScreen
import ba.evidencija.app.ui.screens.settings.SettingsScreen
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import ba.evidencija.app.ui.screens.month.MonthDetailsScreen

data class BottomItem(

    val screen: Screen,

    val icon: ImageVector

)



val bottomItems = listOf(

    BottomItem(
        Screen.Home,
        Icons.Default.Home
    ),


    BottomItem(
        Screen.Workers,
        Icons.Default.Person
    ),


    BottomItem(
        Screen.Statistics,
        Icons.Default.BarChart
    ),


    BottomItem(
        Screen.Settings,
        Icons.Default.Settings
    )

)



@Composable
fun AppNavigation(){


    val navController =
        rememberNavController()



    Scaffold(


        bottomBar = {


            NavigationBar(

                containerColor =
                    MaterialTheme.colorScheme.surface

            ) {


                val currentRoute =
                    navController.currentBackStackEntryAsState()
                        .value
                        ?.destination
                        ?.route



                bottomItems.forEach { item ->


                    NavigationBarItem(

                        selected = currentRoute == item.screen.route,

                        onClick = {
                            navController.navigate(item.screen.route)
                        },


                        colors = NavigationBarItemDefaults.colors(

                            selectedIconColor =
                                MaterialTheme.colorScheme.primary,

                            selectedTextColor =
                                MaterialTheme.colorScheme.primary,

                            unselectedIconColor =
                                MaterialTheme.colorScheme.onSurface,

                            unselectedTextColor =
                                MaterialTheme.colorScheme.onSurface,

                            indicatorColor =
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)

                        ),


                        icon = {

                            Icon(
                                item.icon,
                                contentDescription = item.screen.title
                            )

                        },


                        label = {

                            Text(
                                item.screen.title
                            )

                        }

                    )

                }


            }


        }


    ){ padding ->



        NavHost(

            navController = navController,

            startDestination = Screen.Home.route,

            modifier = Modifier.padding(padding)

        ){



            composable(Screen.Home.route){

                HomeScreen(
                    navController = navController
                )

            }



            composable(Screen.Workers.route){

                WorkersScreen()

            }



            composable(Screen.Statistics.route){

                StatisticsScreen()

            }



            composable(Screen.Settings.route){

                SettingsScreen()

            }

            composable(
                route = "month/{year}/{month}"
            ){ backStackEntry ->


                val year =
                    backStackEntry.arguments
                        ?.getString("year")
                        ?.toInt()
                        ?: 0


                val month =
                    backStackEntry.arguments
                        ?.getString("month")
                        ?.toInt()
                        ?: 0



                MonthDetailsScreen(

                    year = year,

                    month = month

                )

            }


        }


    }

}