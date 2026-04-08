package com.example.compose.jetchat.components

interface DrawerHost {
    fun openDrawer()
    fun closeDrawer()

    fun openChat(chatId: String)

    fun setDrawerEnabled(enabled: Boolean)
}