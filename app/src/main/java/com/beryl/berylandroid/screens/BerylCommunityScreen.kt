package com.beryl.berylandroid.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.beryl.berylandroid.screens.EditProfileScreen
import com.beryl.berylandroid.screens.KycScreen
import com.beryl.berylandroid.screens.MobilityScreen
import com.beryl.berylandroid.screens.PayScreen
import com.beryl.berylandroid.screens.ProfileScreen
import com.beryl.berylandroid.settings.SettingsScreen
import com.beryl.berylandroid.ui.community.BerylCommunityScreen as CommunityChatScreen
import com.beryl.berylandroid.navigation.AppRoutes
import com.beryl.berylandroid.ui.theme.BerylDarkSurfaceStrong
import com.beryl.berylandroid.ui.theme.BerylGreen
import com.beryl.sentinel.sdk.SentinelClient
import com.beryl.esg.ui.CO2CounterScreen
import com.beryl.esg.ui.ESGCityPeriodScreen
import com.beryl.esg.ui.ESGDashboardScreen
import androidx.compose.ui.res.stringResource
import com.beryl.berylandroid.R

@Composable
fun BerylCommunityScreen(
    sentinelClient: SentinelClient,
    onSignOut: () -> Unit
) {
    val communityNavController = rememberNavController()
    val isDark = isSystemInDarkTheme()
    val textColor = if (isDark) Color.White else Color.Unspecified
    val items = remember {
        listOf(
            CommunityTabItem(route = AppRoutes.Community.DISCUSSION, labelRes = R.string.nav_berylcommunity, icon = Icons.Filled.Chat),
            CommunityTabItem(route = AppRoutes.Community.MOBILITY, labelRes = R.string.nav_beryl_emobility, icon = Icons.Filled.DirectionsCar),
            CommunityTabItem(route = AppRoutes.Community.PAY, labelRes = R.string.nav_berylpay, icon = Icons.Filled.CreditCard),
            CommunityTabItem(route = AppRoutes.Community.ESG, labelRes = R.string.nav_beryl_podometresg, icon = Icons.Filled.Eco),
            CommunityTabItem(route = AppRoutes.Community.PROFILE, labelRes = R.string.nav_beryl_utilisateur, icon = Icons.Filled.Person)
        )
    }

    val currentDestination by communityNavController.currentBackStackEntryAsState()
    val currentRoute = currentDestination?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = if (isDark) BerylDarkSurfaceStrong else BerylGreen) {
                items.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                communityNavController.navigate(tab.route) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = { Icon(imageVector = tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = {
                            Text(
                                stringResource(tab.labelRes),
                                fontSize = 10.sp,
                                color = textColor
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            unselectedIconColor = Color.White,
                            indicatorColor = if (isDark) BerylGreen else Color.White.copy(alpha = 0.15f),
                            selectedTextColor = Color.White,
                            unselectedTextColor = Color.White
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding), color = MaterialTheme.colorScheme.background) {
            val currentIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
            val backRoute = items.getOrNull(currentIndex - 1)?.route
            val nextRoute = items.getOrNull(currentIndex + 1)?.route
            val canGoBack = communityNavController.previousBackStackEntry != null

            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { communityNavController.popBackStack() },
                        enabled = canGoBack
                    ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = if (!canGoBack) {
                            if (isDark) Color.White else BerylGreen.copy(alpha = 0.35f)
                        } else {
                            if (isDark) Color.White else BerylGreen
                        }
                    )
                }
                IconButton(
                    onClick = {
                            nextRoute?.let {
                                communityNavController.navigate(it) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        enabled = nextRoute != null
                    ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.action_next),
                        tint = if (nextRoute == null) {
                            if (isDark) Color.White else BerylGreen.copy(alpha = 0.35f)
                        } else {
                            if (isDark) Color.White else BerylGreen
                        }
                    )
                }
            }
            NavHost(
                navController = communityNavController,
                startDestination = AppRoutes.Community.DISCUSSION,
                modifier = Modifier.weight(1f)
            ) {
                composable(AppRoutes.Community.DISCUSSION) {
                    CommunityChatScreen()
                }
                composable(AppRoutes.Community.MOBILITY) {
                    MobilityScreen()
                }
                composable(AppRoutes.Community.PAY) {
                    PayScreen()
                }
                composable(AppRoutes.Community.ESG) {
                    ESGDashboardScreen(navController = communityNavController)
                }
                composable("esg_co2") {
                    CO2CounterScreen()
                }
                composable("esg_city_period") {
                    ESGCityPeriodScreen()
                }
                composable(AppRoutes.Community.PROFILE) {
                    ProfileScreen(
                        navController = communityNavController,
                        onSignOut = onSignOut
                    )
                }
                composable(AppRoutes.Community.EDIT_PROFILE) {
                    EditProfileScreen(onBack = { communityNavController.popBackStack() })
                }
                composable(AppRoutes.Community.KYC) {
                    KycScreen(onBack = { communityNavController.popBackStack() })
                }
                composable(AppRoutes.Community.SETTINGS) {
                    SettingsScreen(onBack = { communityNavController.popBackStack() })
                }
            }
            }
        }
    }
}

private data class CommunityTabItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)
