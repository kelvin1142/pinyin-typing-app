package com.example.pinyintyping.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.pinyintyping.ui.MainViewModel
import com.example.pinyintyping.ui.screen.DiagnosticScreen
import com.example.pinyintyping.ui.screen.HomeScreen
import com.example.pinyintyping.ui.screen.LessonScreen
import com.example.pinyintyping.ui.screen.ReviewScreen
import com.example.pinyintyping.ui.screen.SettingsScreen

@Composable
fun AppNavHost(navController: NavHostController, vm: MainViewModel) {
    val progress by vm.progress.collectAsState()
    val mistakes by vm.mistakes.collectAsState()
    val ui by vm.ui.collectAsState()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                progress = progress,
                openMistakeCount = mistakes.size,
                traditional = ui.traditional,
                onStartLesson = { navController.navigate("lesson/${progress?.currentDay ?: 1}") },
                onDiagnostic = { navController.navigate("diagnostic") },
                onReview = { navController.navigate("review") },
                onSettings = { navController.navigate("settings") },
                onToggleLanguage = vm::toggleLanguage
            )
        }

        composable("diagnostic") {
            DiagnosticScreen(onFinish = { navController.popBackStack() })
        }

        composable(
            route = "lesson/{day}",
            arguments = listOf(navArgument("day") { type = NavType.IntType })
        ) { backStackEntry ->
            val day = backStackEntry.arguments?.getInt("day") ?: 1
            LessonScreen(
                day = day,
                vm = vm,
                onBack = { navController.popBackStack() },
                onFinish = {
                    navController.popBackStack("home", inclusive = false)
                }
            )
        }

        composable("review") {
            ReviewScreen(vm = vm, onBack = { navController.popBackStack() })
        }

        composable("settings") {
            SettingsScreen(vm = vm, onBack = { navController.popBackStack() })
        }
    }
}
