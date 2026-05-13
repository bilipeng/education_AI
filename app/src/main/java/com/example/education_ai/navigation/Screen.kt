package com.example.education_ai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    data object Login : Screen("login", "登录", Icons.Filled.Person, Icons.Outlined.Person)
    data object Home : Screen("home", "首页", Icons.Filled.Home, Icons.Outlined.Home)
    data object Mistakes : Screen("mistakes", "错题本", Icons.Filled.MenuBook, Icons.Outlined.MenuBook)
    data object Analysis : Screen("analysis", "报告", Icons.Filled.Analytics, Icons.Outlined.Analytics)
    data object Profile : Screen("profile", "我的", Icons.Filled.Person, Icons.Outlined.Person)

    companion object {
        val bottomNavItems = listOf(Home, Mistakes, Analysis, Profile)
    }
}
