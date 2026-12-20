package com.example.livingdatagarden

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livingdatagarden.ui.AppNav
import com.example.livingdatagarden.ui.GardenViewModel
import com.example.livingdatagarden.ui.StageChangeNotifications
import com.example.livingdatagarden.ui.theme.LivingDataGardenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LivingDataGardenTheme {
                val vm: GardenViewModel = viewModel()
                StageChangeNotifications(vm)
                AppNav()
            }
        }
    }
}