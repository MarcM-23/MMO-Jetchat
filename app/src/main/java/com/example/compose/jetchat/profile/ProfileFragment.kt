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

@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.compose.jetchat.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.compose.jetchat.FunctionalityNotAvailablePopup
import com.example.compose.jetchat.MainViewModel
import com.example.compose.jetchat.R
import com.example.compose.jetchat.ThemeMode
import com.example.compose.jetchat.components.JetchatAppBar
import com.example.compose.jetchat.data.meProfile
import com.example.compose.jetchat.theme.JetchatTheme

class ProfileFragment : Fragment() {

    private val vm: ProfileViewModel by viewModels()
    private val activityVM: MainViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm.setUserId(arguments?.getString("userId"))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val themeMode by activityVM.themeMode.collectAsStateWithLifecycle()
            val isDark = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            val userData by vm.userData.observeAsState()
            val signedUpProfile by activityVM.userProfile.collectAsStateWithLifecycle()
            var showPopup by remember { mutableStateOf(false) }

            val meDynamic = remember(signedUpProfile) {
                meProfile.copy(
                    name = signedUpProfile.name.ifBlank { meProfile.name },
                    photo = null,
                    displayName = signedUpProfile.displayName.ifBlank {
                        signedUpProfile.name.trim().lowercase().replace(" ", "")
                    },
                    position = signedUpProfile.email.ifBlank { meProfile.position },
                    twitter = "",
                    timeZone = signedUpProfile.dob.ifBlank { meProfile.timeZone }
                )
            }

            val toShow = if (userData?.userId == "me") meDynamic else userData!!
            ProfileScreen(userData = toShow)

            if (showPopup) {
                FunctionalityNotAvailablePopup { showPopup = false }
            }

            JetchatTheme(isDarkTheme = isDark) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        JetchatAppBar(
                            modifier = Modifier.wrapContentSize(),
                            onNavIconPressed = { activityVM.openDrawer() },
                            title = { Text("") },
                            actions = {
                                IconButton(onClick = { showPopup = true }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_more_vert),
                                        contentDescription = stringResource(R.string.more_options),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                ) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding))  {
                        if (userData == null) {
                            ProfileError()
                        } else {
                            val toShow = if (userData!!.userId == "me") meDynamic else userData!!
                            ProfileScreen(userData = toShow)

                        }
                    }
                }
            }
        }
    }
}