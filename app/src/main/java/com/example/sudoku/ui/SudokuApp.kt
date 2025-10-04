package com.example.sudoku.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sudoku.ui.screen.GameScreen
import com.example.sudoku.ui.screen.HomeScreen
import com.example.sudoku.viewmodel.GameViewModel

sealed class Routes(val route: String) {
	object Home : Routes("home")
	object Game : Routes("game/{level}") {
		fun create(level: String) = "game/$level"
	}
}

@Composable
fun SudokuApp() {
	val navController: NavHostController = rememberNavController()
	NavHost(navController = navController, startDestination = Routes.Home.route) {
		composable(Routes.Home.route) {
			HomeScreen(onStart = { level ->
				navController.navigate(Routes.Game.create(level))
			})
		}
		composable(Routes.Game.route) { entry ->
			val levelArg = entry.arguments?.getString("level") ?: "moyen"
			val vm = GameViewModel()
			GameScreen(levelArg, vm, onBack = { navController.popBackStack() })
		}
	}
}