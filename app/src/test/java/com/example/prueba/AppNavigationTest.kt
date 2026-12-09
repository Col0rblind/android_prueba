package com.example.prueba

import com.example.prueba.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertEquals as assertRouteEquals
import org.junit.Test

class AppNavigationTest {

    @Test
    fun appDestinations_haveDistinctExpectedRoutes() {
        val routes = listOf(
            AppDestination.Dashboard.route,
            AppDestination.ForecastDetail.route,
            AppDestination.Settings.route
        )
        assertRouteEquals("dashboard", AppDestination.Dashboard.route)
        assertRouteEquals("forecast_detail", AppDestination.ForecastDetail.route)
        assertRouteEquals("settings", AppDestination.Settings.route)
        assertEquals(routes.size, routes.distinct().size)
    }
}
