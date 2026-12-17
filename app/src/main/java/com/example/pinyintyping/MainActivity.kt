package com.example.pinyintyping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.pinyintyping.ui.MainViewModel
import com.example.pinyintyping.ui.navigation.AppNavHost
import com.example.pinyintyping.ui.theme.PinyinTypingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PinyinTypingTheme {
                val vm: MainViewModel = viewModel()
                val navController = rememberNavController()
                AppNavHost(navController = navController, vm = vm)
            }
        }
    }
}
