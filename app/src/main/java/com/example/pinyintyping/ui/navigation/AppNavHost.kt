package com.example.pinyintyping.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.pinyintyping.ui.MainViewModel
import com.example.pinyintyping.ui.screen.FlowScreen
import com.example.pinyintyping.ui.screen.ReviewScreen
import com.example.pinyintyping.ui.screen.SettingsScreen

/** 題流為唯一主頁：打開即過題，無「每日一課 / 選課 / 通關」。 */
@Composable
fun AppNavHost(navController: NavHostController, vm: MainViewModel) {
    val mistakes by vm.mistakes.collectAsState()

    NavHost(navController = navController, startDestination = "flow") {
        composable("flow") {
            FlowScreen(
                vm = vm,
                onReview = { navController.navigate("review") },
                onSettings = { navController.navigate("settings") }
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
