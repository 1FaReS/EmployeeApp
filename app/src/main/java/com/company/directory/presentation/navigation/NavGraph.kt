package com.company.directory.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.company.directory.presentation.employeedetail.EmployeeDetailScreen
import com.company.directory.presentation.employeelist.EmployeeListScreen
import com.company.directory.presentation.favorites.FavoritesScreen
import com.company.directory.presentation.search.SearchScreen

object Routes {
    const val EMPLOYEE_LIST = "employee_list"
    const val EMPLOYEE_DETAIL = "employee_detail/{employeeId}"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"

    fun employeeDetail(id: String) = "employee_detail/$id"
}

@Composable
fun EmployeeNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.EMPLOYEE_LIST,
        modifier = modifier
    ) {
        composable(Routes.EMPLOYEE_LIST) {
            EmployeeListScreen(
                onEmployeeClick = { id ->
                    navController.navigate(Routes.employeeDetail(id))
                }
            )
        }

        composable(
            route = Routes.EMPLOYEE_DETAIL,
            arguments = listOf(navArgument("employeeId") { type = NavType.StringType })
        ) {
            EmployeeDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onEmployeeClick = { id ->
                    navController.navigate(Routes.employeeDetail(id))
                }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onEmployeeClick = { id ->
                    navController.navigate(Routes.employeeDetail(id))
                }
            )
        }
    }
}
