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

import androidx.lifecycle.ViewModel
import com.example.compose.jetchat.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Used to communicate between screens.
 */
enum class ThemeMode { SYSTEM, LIGHT, DARK }
class MainViewModel : ViewModel() {
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }
    private val _drawerShouldBeOpened = MutableStateFlow(false)
    val drawerShouldBeOpened: StateFlow<Boolean> = _drawerShouldBeOpened
    fun openDrawer() { _drawerShouldBeOpened.value = true }
    fun resetOpenDrawerAction() { _drawerShouldBeOpened.value = false }

    private val _drawerShouldBeClosed = MutableStateFlow(false)
    val drawerShouldBeClosed: StateFlow<Boolean> = _drawerShouldBeClosed
    fun requestCloseDrawer() { _drawerShouldBeClosed.value = true }
    fun resetCloseDrawerAction() { _drawerShouldBeClosed.value = false }

    private val _selectedMenu = MutableStateFlow("composers")
    val selectedMenu: StateFlow<String> = _selectedMenu
    fun selectMenu(id: String) { _selectedMenu.value = id }

    private val _drawerGesturesEnabled = MutableStateFlow(true)
    val drawerGesturesEnabled: StateFlow<Boolean> = _drawerGesturesEnabled
    fun setDrawerEnabled(enabled: Boolean) { _drawerGesturesEnabled.value = enabled }
    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile

    fun updateUserProfile(profile: UserProfile) {
        _userProfile.value = profile
    }
}
