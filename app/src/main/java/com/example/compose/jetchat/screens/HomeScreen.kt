package com.example.compose.jetchat.screens

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compose.jetchat.theme.JetchatTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyHomeScreen(
    onOpenSettings: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenChat: (String) -> Unit
) {
    val chats = listOf("composers", "droidcon-nyc")
    val chatTitles = mapOf("composers" to "Composers", "droidcon-nyc" to "Droidcon NYC")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Home") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open drawer")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Chats", style = MaterialTheme.typography.titleMedium)

            // Chats list
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chats.forEach { id ->
                    ListItem(
                        leadingContent = {
                            Icon(
                                Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null
                            )
                        },
                        headlineContent = { Text(chatTitles[id] ?: id) },
                        supportingContent = { Text(id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(id) }
                    )
                    HorizontalDivider()
                }
            }

            Spacer(Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                OutlinedButton(onClick = onOpenSettings) {
                    Text("Settings")
                }
            }
        }
    }
}

@Preview(
    name = "Home – Light",
    showBackground = true,
    widthDp = 360, heightDp = 800
)
@Preview(
    name = "Home – Dark",
    showBackground = true,
    widthDp = 360, heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PreviewMyHomeScreen() {
    JetchatTheme {
        MyHomeScreen(
            onOpenSettings = {},
            onOpenDrawer = {},
            onOpenChat = {}
        )
    }
}
