package com.dandare.proyectointermodular.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dandare.proyectointermodular.ui.screen.AboutScreen
import com.dandare.proyectointermodular.ui.screen.AccountSettingsScreen
import com.dandare.proyectointermodular.ui.screen.GameDetailScreen
import com.dandare.proyectointermodular.ui.screen.FriendsScreen
import com.dandare.proyectointermodular.ui.screen.HomeScreen
import com.dandare.proyectointermodular.ui.screen.HostMeetingScreen
import com.dandare.proyectointermodular.ui.screen.LoginScreen
import com.dandare.proyectointermodular.ui.screen.MainPagerScreen
import com.dandare.proyectointermodular.ui.screen.MeetingDetailScreen
import com.dandare.proyectointermodular.ui.screen.ProfileScreen
import com.dandare.proyectointermodular.ui.screen.RegisterItemScreen
import com.dandare.proyectointermodular.ui.screen.SettingsScreen

/**
 * Grafo de navegación principal de la aplicación.
 *
 * Configura el [NavHost] con todas las rutas disponibles y gestiona las transiciones
 * animadas entre pantallas (deslizamiento horizontal con fade). La pantalla inicial
 * se determina externamente según el estado de autenticación del usuario.
 *
 * Las rutas de Home, Collection y Meetings se redirigen al [MainPagerScreen] con
 * la página correspondiente en lugar de navegar a pantallas independientes.
 *
 * @param startDestination Ruta inicial de navegación. Por defecto es [Screen.Login.route].
 *
 * @author Daniel González Molina
 */
@Composable
fun AppNavigation(
    startDestination: String = Screen.Login.route
) {
    val navController = rememberNavController()

    // Define navigation mapping to handle pager-based screens
    val onNavigateToRoute: (String) -> Unit = { route ->
        when (route) {
            "home", Screen.Home.route -> {
                navController.navigate("main?page=0") {
                    popUpTo("main?page={page}") { inclusive = true }
                    launchSingleTop = true
                }
            }
            "collection", Screen.Collection.route -> {
                navController.navigate("main?page=1") {
                    popUpTo("main?page={page}") { inclusive = true }
                    launchSingleTop = true
                }
            }
            "meetings", Screen.Meetings.route -> {
                navController.navigate("main?page=2") {
                    popUpTo("main?page={page}") { inclusive = true }
                    launchSingleTop = true
                }
            }
            else -> {
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400))
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400))
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400))
        }
    ) {
        composable(
            route = "main?page={page}",
            arguments = listOf(
                navArgument("page") { 
                    type = NavType.IntType
                    defaultValue = 0 
                }
            )
        ) { backStackEntry ->
            val page = backStackEntry.arguments?.getInt("page") ?: 0
            MainPagerScreen(
                initialPage = page,
                onNavigateToDetail = { id -> navController.navigate(Screen.Detail.createRoute(id)) },
                onNavigateToEdit = { id -> navController.navigate(Screen.Edit.createRoute(id)) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToRoute = onNavigateToRoute
            )
        }
        
        composable(
            route = Screen.Register.route,
            arguments = listOf(navArgument("parentId") { 
                type = NavType.StringType 
                nullable = true
                defaultValue = null 
            })
        ) {
            RegisterItemScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigate = onNavigateToRoute
            )
        }
        
        composable(
            route = Screen.Edit.route,
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) {
            RegisterItemScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigate = onNavigateToRoute
            )
        }
        
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) {
            GameDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate(Screen.Detail.createRoute(id)) },
                onNavigateToEdit = { id -> navController.navigate(Screen.Edit.createRoute(id)) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToRegister = { parentId -> navController.navigate(Screen.Register.createRoute(parentId)) }
            )
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigate = onNavigateToRoute,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigate = onNavigateToRoute
            )
        }

        composable(
            route = Screen.HostMeeting.route,
            arguments = listOf(navArgument("meetingId") { 
                type = NavType.StringType 
                nullable = true
                defaultValue = null 
            })
        ) {
            HostMeetingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.MeetingDetail.route,
            arguments = listOf(navArgument("meetingId") { type = NavType.StringType })
        ) {
            MeetingDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRoute = onNavigateToRoute
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("main?page=0") {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Friends.route) {
            FriendsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AccountSettings.route) {
            AccountSettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.About.route) {
            AboutScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
