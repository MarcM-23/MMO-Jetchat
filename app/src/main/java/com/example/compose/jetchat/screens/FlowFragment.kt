package com.example.compose.jetchat.screens

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.findNavController
import com.example.compose.jetchat.MainViewModel
import com.example.compose.jetchat.ThemeMode
import com.example.compose.jetchat.components.DrawerHost
import com.example.compose.jetchat.data.UserProfile
import com.example.compose.jetchat.data.meProfile
import com.example.compose.jetchat.theme.JetchatTheme

class MyFlowFragment : Fragment() {

    private val mainViewModel: MainViewModel by activityViewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val drawerHost = activity as? DrawerHost
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val startArg = arguments?.getString("startDestination")
            val fragmentNavController = findNavController()

            val signedUpProfile by mainViewModel.userProfile.collectAsStateWithLifecycle()

            JetchatTheme(
                isDarkTheme = when (themeMode) {
                    ThemeMode.DARK -> true
                    ThemeMode.LIGHT -> false
                    ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                }
            ) {
                MyFlowNav(
                    onOpenDrawer = { drawerHost?.openDrawer() },
                    onCloseDrawer = { drawerHost?.closeDrawer() },
                    onOpenChat = { id -> drawerHost?.openChat(id) },
                    onSetDrawerEnabled = { enabled -> drawerHost?.setDrawerEnabled(enabled) },
                    themeMode = themeMode,
                    onThemeModeChange = mainViewModel::setThemeMode,
                    startDestinationArg = startArg,
                    onExitFlow = { fragmentNavController.popBackStack() },
                    onSaveProfile = mainViewModel::updateUserProfile,
                    signedUpProfile = signedUpProfile
                )
            }
        }
    }
}

private object MyRoutes {
    const val SIGN_UP = "signup"
    const val HOME = "home"
    const val MEMBERS = "members"
    const val SETTINGS = "settings"
    const val APPEARANCE = "appearance"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MyFlowNav(
    onOpenDrawer: () -> Unit,
    onCloseDrawer: () -> Unit,
    onOpenChat: (String) -> Unit,
    onSetDrawerEnabled: (Boolean) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    startDestinationArg: String? = null,
    onExitFlow: () -> Unit,
    onSaveProfile: (UserProfile) -> Unit,
    signedUpProfile: UserProfile
) {
    val navController = rememberNavController()

    val startRoute = when (startDestinationArg?.lowercase()) {
        "members" -> MyRoutes.MEMBERS
        "home"    -> MyRoutes.HOME
        else      -> MyRoutes.SIGN_UP
    }

    // Disable the drawer for my SignUp page
    val backEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(backEntry?.destination?.route) {
        onSetDrawerEnabled(backEntry?.destination?.route != MyRoutes.SIGN_UP)
    }

    NavHost(navController = navController, startDestination = startRoute) {

        composable(MyRoutes.SIGN_UP) {
            SignUpScreen(
                onContinue = {
                    navController.navigate(MyRoutes.HOME) {
                        popUpTo(MyRoutes.SIGN_UP) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSaveProfile = onSaveProfile
            )
        }

        composable(MyRoutes.HOME) {
            MyHomeScreen(
                onOpenSettings = { navController.navigate(MyRoutes.SETTINGS) },
                onOpenDrawer = onOpenDrawer,
                onOpenChat = onOpenChat
            )
        }

        composable(MyRoutes.MEMBERS) {
            val myMember = Member(
                id = "me",
                name = signedUpProfile.name.ifBlank { meProfile.name },
                title = signedUpProfile.email.ifBlank { meProfile.position },
                isOnline = true
            )
            val members = listOf(myMember) + sampleMembers.filterNot { it.id == "me" }

            MembersScreen(
                onBack = onExitFlow,
                onOpenDrawer = onOpenDrawer,
                members = members
            )
        }

        composable(MyRoutes.SETTINGS) {
            SettingsScreen(
                onOpenAppearance = { navController.navigate(MyRoutes.APPEARANCE) },
                onBack = { navController.popBackStack() },
                onOpenDrawer = onOpenDrawer
            )
        }

        composable(MyRoutes.APPEARANCE) {
            AppearanceScreen(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                onBack = { navController.popBackStack() },
                onOpenDrawer = onOpenDrawer
            )
        }
    }
}