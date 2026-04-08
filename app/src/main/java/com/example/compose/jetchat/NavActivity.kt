/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.compose.jetchat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.viewinterop.AndroidViewBinding
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.compose.jetchat.components.DrawerHost
import com.example.compose.jetchat.components.JetchatDrawer
import com.example.compose.jetchat.databinding.ContentMainBinding
import com.example.compose.jetchat.theme.JetchatTheme

@OptIn(ExperimentalMaterial3Api::class)
class NavActivity : AppCompatActivity(), DrawerHost {

    private val viewModel: MainViewModel by viewModels()

    private var drawerStateRef: DrawerState? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { _, insets -> insets }

        setContentView(
            ComposeView(this).apply {
                consumeWindowInsets = false
                setContent {
                    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
                    JetchatTheme(
                        isDarkTheme = when (themeMode) {
                            ThemeMode.DARK -> true
                            ThemeMode.LIGHT -> false
                            ThemeMode.SYSTEM -> isSystemInDarkTheme()
                        }
                    ) {

                        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                        SideEffect { drawerStateRef = drawerState }

                        val drawerOpen  by viewModel.drawerShouldBeOpened.collectAsStateWithLifecycle()
                        val drawerClose by viewModel.drawerShouldBeClosed.collectAsStateWithLifecycle()
                        val selectedMenu by viewModel.selectedMenu.collectAsStateWithLifecycle()

                        if (drawerOpen) {
                            LaunchedEffect("open") {
                                try { drawerState.open() } finally { viewModel.resetOpenDrawerAction() }
                            }
                        }
                        if (drawerClose) {
                            LaunchedEffect("close") {
                                try { drawerState.close() } finally { viewModel.resetCloseDrawerAction() }
                            }
                        }


                        JetchatDrawer(
                            drawerState = drawerState,
                            selectedMenu = selectedMenu,
                            onChatClicked = { chatId -> openChat(chatId) },
                            onProfileClicked = { userId ->
                                findNavController().navigate(
                                    R.id.nav_profile,
                                    bundleOf("userId" to userId)
                                )
                                viewModel.requestCloseDrawer()
                            },
                            onMyScreensClicked = {
                                findNavController().navigate(
                                    R.id.nav_myflow,
                                    bundleOf("startDestination" to "home")
                                )
                                viewModel.selectMenu("my-screens")
                                viewModel.requestCloseDrawer()
                            }
                        ) {
                            AndroidViewBinding(ContentMainBinding::inflate)
                        }
                    }
                }
            }
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        return findNavController().navigateUp() || super.onSupportNavigateUp()
    }

    private fun findNavController(): NavController {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        return navHostFragment.navController
    }

    override fun openDrawer() {
        viewModel.openDrawer()
    }

    override fun closeDrawer() {
        viewModel.requestCloseDrawer()
    }

    override fun openChat(chatId: String) {
        val navController = findNavController()
        navController.navigate(
            R.id.nav_home,
            null,
            androidx.navigation.navOptions {
                popUpTo(navController.graph.startDestinationId) { inclusive = false }
                launchSingleTop = true
            }
        )
        viewModel.selectMenu(chatId)
        viewModel.requestCloseDrawer()
    }

    override fun setDrawerEnabled(enabled: Boolean) {
        viewModel.setDrawerEnabled(enabled)
    }
}