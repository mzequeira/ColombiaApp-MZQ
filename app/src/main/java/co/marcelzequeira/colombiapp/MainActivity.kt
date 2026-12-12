package co.marcelzequeira.colombiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import co.marcelzequeira.colombiapp.navigation.AppRoutes
import co.marcelzequeira.colombiapp.ui.screens.AddPlaceScreen
import co.marcelzequeira.colombiapp.ui.screens.ExploreMapScreen
import co.marcelzequeira.colombiapp.ui.screens.LoginScreen
import co.marcelzequeira.colombiapp.ui.screens.MyPlacesScreen
import co.marcelzequeira.colombiapp.ui.screens.RegisterScreen
import co.marcelzequeira.colombiapp.ui.theme.AppBackground
import co.marcelzequeira.colombiapp.ui.theme.ColombiappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ColombiappTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppBackground
                ) {
                    ColombiappNavigation()
                }
            }
        }
    }
}

@Composable
fun ColombiappNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Login
    ) {
        composable<AppRoutes.Login> {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(AppRoutes.ExploreMap) {
                        popUpTo(AppRoutes.Login) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.Register)
                }
            )
        }

        composable<AppRoutes.Register> {
            RegisterScreen(
                onRegisterClick = {
                    navController.navigate(AppRoutes.ExploreMap) {
                        popUpTo(AppRoutes.Login) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable<AppRoutes.ExploreMap> {
            ExploreMapScreen(
                onNavigate = { targetRoute ->
                    if (targetRoute != AppRoutes.ExploreMap) {
                        navController.navigate(targetRoute) {
                            popUpTo(AppRoutes.ExploreMap) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        composable<AppRoutes.MyPlaces> {
            MyPlacesScreen(
                onNavigate = { targetRoute ->
                    if (targetRoute != AppRoutes.MyPlaces) {
                        navController.navigate(targetRoute) {
                            popUpTo(AppRoutes.ExploreMap) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        composable<AppRoutes.AddPlace> {
            AddPlaceScreen(
                onNavigate = { targetRoute ->
                    if (targetRoute != AppRoutes.AddPlace) {
                        navController.navigate(targetRoute) {
                            popUpTo(AppRoutes.ExploreMap) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onSavePlace = {
                    navController.navigate(AppRoutes.MyPlaces) {
                        popUpTo(AppRoutes.ExploreMap) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
