package com.example.gymmembership

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.gymmembership.ui.navigation.AppNavigation
import com.example.gymmembership.ui.theme.GymMembershipTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymMembershipTheme {
                AppNavigation()
            }
        }
    }
}
