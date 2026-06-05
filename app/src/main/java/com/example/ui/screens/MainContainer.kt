package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBg
import com.example.ui.theme.DarkBg
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CourseViewModel

enum class MainTabs {
    HOME, FAVORITES, ACCOUNT
}

@Composable
fun MainContainer(
    viewModel: CourseViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(MainTabs.HOME) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .navigationBarsPadding() // Safely pads for system navigation gestural bars
                    .testTag("bottom_nav_bar"),
                containerColor = CardBg,
                tonalElevation = 8.dp
            ) {
                // Home Tab
                NavigationBarItem(
                    selected = activeTab == MainTabs.HOME,
                    onClick = { activeTab = MainTabs.HOME },
                    label = { Text("Главная", fontSize = 11.sp) },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTabs.HOME) Icons.Default.Home else Icons.Outlined.Home,
                            contentDescription = "Главная"
                        )
                    },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_item_home")
                )

                // Favorites Tab
                NavigationBarItem(
                    selected = activeTab == MainTabs.FAVORITES,
                    onClick = { activeTab = MainTabs.FAVORITES },
                    label = { Text("Избранное", fontSize = 11.sp) },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTabs.FAVORITES) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Избранное"
                        )
                    },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_item_favorites")
                )

                // Account Tab
                NavigationBarItem(
                    selected = activeTab == MainTabs.ACCOUNT,
                    onClick = { activeTab = MainTabs.ACCOUNT },
                    label = { Text("Аккаунт", fontSize = 11.sp) },
                    icon = {
                        Icon(
                            imageVector = if (activeTab == MainTabs.ACCOUNT) Icons.Default.Person else Icons.Outlined.PersonOutline,
                            contentDescription = "Аккаунт"
                        )
                    },
                    colors = NavigationBarItemColors(),
                    modifier = Modifier.testTag("nav_item_account")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .padding(innerPadding)
        ) {
            when (activeTab) {
                MainTabs.HOME -> HomeScreen(viewModel = viewModel)
                MainTabs.FAVORITES -> FavoritesScreen(viewModel = viewModel)
                MainTabs.ACCOUNT -> AccountScreen(onLogout = onLogout)
            }
        }
    }
}

@Composable
fun NavigationBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = EmeraldGreen,
    selectedTextColor = EmeraldGreen,
    unselectedIconColor = TextSecondary,
    unselectedTextColor = TextSecondary,
    indicatorColor = EmeraldGreen.copy(alpha = 0.12f)
)
