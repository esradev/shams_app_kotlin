package ir.wpstorm.shams.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun CustomTabBar(
    navController: NavController,
    isDarkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry.value?.destination?.route

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            IslamicNavigationAccent(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
            NavigationBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                tonalElevation = 0.dp
            ) {
                defaultNavigationItems.forEach { item ->
                    if (item.route == "courses") return@forEach

                    val isSelected = when (item.route) {
                        "categories" -> currentDestination == "categories" ||
                            currentDestination?.startsWith("lessons/") == true
                        "search" -> currentDestination == "search"
                        "my-progress" -> currentDestination == "my-progress"
                        "settings" -> currentDestination == "settings"
                        else -> false
                    }

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            when (item.route) {
                                "categories" -> {
                                    navController.navigate("categories") {
                                        popUpTo("categories") { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                                "search" -> {
                                    navController.navigate("search") {
                                        launchSingleTop = true
                                    }
                                }
                                "my-progress" -> {
                                    navController.navigate("my-progress") {
                                        launchSingleTop = true
                                    }
                                }
                                "settings" -> {
                                    navController.navigate("settings") {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun IslamicNavigationAccent(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    val diamondColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
    Canvas(modifier = modifier) {
        val centerY = size.height / 2f
        drawLine(
            color = lineColor,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = 1.dp.toPx()
        )
        val radius = 3.dp.toPx()
        val spacing = 24.dp.toPx()
        var centerX = spacing / 2f
        while (centerX < size.width) {
            val diamond = Path().apply {
                moveTo(centerX, centerY - radius)
                lineTo(centerX + radius, centerY)
                lineTo(centerX, centerY + radius)
                lineTo(centerX - radius, centerY)
                close()
            }
            drawPath(diamond, diamondColor)
            centerX += spacing
        }
    }
}
