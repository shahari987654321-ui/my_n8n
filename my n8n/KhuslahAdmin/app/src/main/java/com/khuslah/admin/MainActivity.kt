package com.khuslah.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.khuslah.admin.ui.navigation.KhuslahNavGraph
import com.khuslah.admin.ui.theme.KhuslahAdminTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KhuslahAdminTheme {
                KhuslahNavGraph()
            }
        }
    }
}
