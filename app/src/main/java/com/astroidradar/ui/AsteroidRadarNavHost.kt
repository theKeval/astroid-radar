package com.astroidradar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.astroidradar.ui.detail.AsteroidDetailScreen
import com.astroidradar.ui.list.AsteroidListScreen

object Routes {
    const val LIST = "asteroids"
    const val DETAIL = "asteroid/{asteroidId}"

    fun detail(asteroidId: String): String = "asteroid/$asteroidId"
}

@Composable
fun AsteroidRadarNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST,
        modifier = modifier,
    ) {
        composable(Routes.LIST) { entry ->
            // Compose UI 1.6.x still provides the legacy LocalLifecycleOwner,
            // while lifecycle-runtime-compose 2.8 reads its own local.
            ProvideEntryLifecycle(entry) {
                AsteroidListScreen(
                    onAsteroidClick = { asteroid ->
                        navController.navigate(Routes.detail(asteroid.id))
                    },
                )
            }
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("asteroidId") { type = NavType.StringType },
            ),
        ) { entry ->
            val asteroidId = entry.arguments?.getString("asteroidId").orEmpty()
            ProvideEntryLifecycle(entry) {
                AsteroidDetailScreen(
                    asteroidId = asteroidId,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun ProvideEntryLifecycle(
    entry: NavBackStackEntry,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLifecycleOwner provides entry,
        content = content,
    )
}
