package com.example.compose.jetchat.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.compose.jetchat.theme.JetchatTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenAppearance: () -> Unit,
    onBack: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open drawer")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            OutlinedButton(
                onClick = onOpenAppearance,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Account")
            }

            OutlinedButton(
                onClick = onOpenAppearance,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Notifications")
            }

            OutlinedButton(
                onClick = onOpenAppearance,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Appearance")
            }
            OutlinedButton(
                onClick = onOpenAppearance,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Privacy & Security")
            }

            OutlinedButton(
                onClick = onOpenAppearance,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Help and Support")
            }

            OutlinedButton(
                onClick = onOpenAppearance,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("About")
            }
        }
    }
}

@Preview(
    name = "Settings – Light",
    showBackground = true,
    widthDp = 360, heightDp = 800
)
@Preview(
    name = "Settings – Dark",
    showBackground = true,
    widthDp = 360, heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewSettingsScreen() {
    JetchatTheme {
        SettingsScreen(
            onOpenAppearance = {},
            onBack = {},
            onOpenDrawer = {}
        )
    }
}