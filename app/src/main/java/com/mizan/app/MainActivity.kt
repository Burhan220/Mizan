package com.mizan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mizan.app.navigation.Dest
import com.mizan.app.navigation.NavGraph
import com.mizan.app.ui.theme.MizanTheme
import com.mizan.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: MainViewModel = viewModel()
            val palette by vm.palette.collectAsState()
            val font by vm.fontId.collectAsState()
            val scale by vm.fontScale.collectAsState()
            MizanTheme(palette, font, scale) {
                MizanApp(vm)
            }
        }
    }
}

@Composable
fun MizanApp(vm: MainViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route

    Scaffold(
        bottomBar = {
            if (Dest.bottom.any { it.first == route }) {
                NavigationBar {
                    for ((r, label, icon) in Dest.bottom) {
                        NavigationBarItem(
                            selected = route == r,
                            onClick = {
                                nav.navigate(r) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(icon) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavGraph(nav, vm, Modifier.padding(padding))
    }
}
