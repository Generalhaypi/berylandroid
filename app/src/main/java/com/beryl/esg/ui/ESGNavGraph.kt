package com.beryl.esg.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun ESGNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "esg_dashboard"
    ) {
        composable("esg_dashboard") {
            ESGDashboardScreen(navController = navController)
        }

        composable("esg_co2") {
            CO2CounterScreen()
        }

        composable("esg_city_period") {
            ESGCityPeriodScreen()
        }
    }
}
