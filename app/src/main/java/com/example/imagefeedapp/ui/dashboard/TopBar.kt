package com.example.imagefeedapp.ui.dashboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolBarItem(title: String,
                showBack: Boolean,
                onBackClick: () -> Unit,
                showStats: Boolean,
                onStatsClick: () -> Unit){


    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        actions = {
            if (showStats) {
                IconButton(onClick = onStatsClick) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Cache Stats"
                    )
                }
            }
        }
    )

}






