package co.marcelzequeira.colombiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import co.marcelzequeira.colombiapp.ui.viewmodel.AuthViewModel
import co.marcelzequeira.colombiapp.ui.viewmodel.PlacesViewModel
import org.koin.androidx.compose.koinViewModel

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
fun ColombiappNavigation(
    authViewModel: AuthViewModel = koinViewModel(),
    placesViewModel: PlacesViewModel = koinViewModel()
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val placesState by placesViewModel.uiState.collectAsState()

    val startDestination: AppRoutes = if (authViewModel.isUserLoggedIn) {
        AppRoutes.ExploreMap
    } else {
        AppRoutes.Login
    }

    LaunchedEffect(authState.isAuthenticated) {
        if (authState.isAuthenticated) {
            placesViewModel.refresh()
        }
    }

    val handleLogout: () -> Unit = {
        authViewModel.signOut()
        navController.navigate(AppRoutes.Login) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<AppRoutes.Login> {
            LaunchedEffect(authState.isAuthenticated) {
                if (authState.isAuthenticated) {
                    navController.navigate(AppRoutes.ExploreMap) {
                        popUpTo(AppRoutes.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            LoginScreen(
                onLoginClick = { email, password ->
                    authViewModel.signIn(email, password)
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(AppRoutes.Register)
                },
                onForgotPasswordClick = { email ->
                    authViewModel.sendPasswordReset(email)
                },
                onGoogleSignInClick = {
                    authViewModel.showInfoMessage(
                        "Configura un cliente OAuth Web en Firebase Console para habilitar el acceso con Google."
                    )
                },
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage,
                infoMessage = authState.infoMessage,
                onDismissMessage = { authViewModel.clearMessages() }
            )
        }

        composable<AppRoutes.Register> {
            LaunchedEffect(authState.isAuthenticated) {
                if (authState.isAuthenticated) {
                    navController.navigate(AppRoutes.ExploreMap) {
                        popUpTo(AppRoutes.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            RegisterScreen(
                onRegisterClick = { name, email, department, password ->
                    authViewModel.register(name, email, department, password)
                },
                onNavigateToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage,
                onDismissMessage = { authViewModel.clearMessages() }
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
                },
                departments = placesState.departmentSummaries,
                visitedDepartmentsCount = placesState.visitedDepartmentsCount,
                totalPlacesCount = placesState.totalPlacesCount,
                onLogoutClick = handleLogout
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
                },
                places = placesState.places,
                visitedDepartmentsCount = placesState.visitedDepartmentsCount,
                onLogoutClick = handleLogout
            )
        }

        composable<AppRoutes.AddPlace> {
            LaunchedEffect(placesState.saveSuccess) {
                if (placesState.saveSuccess) {
                    placesViewModel.consumeSaveSuccess()
                    navController.navigate(AppRoutes.MyPlaces) {
                        popUpTo(AppRoutes.ExploreMap) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }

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
                onSavePlace = { title, department, municipality, category, dateInput, description ->
                    placesViewModel.savePlace(
                        title = title,
                        department = department,
                        municipality = municipality,
                        category = category,
                        dateInput = dateInput,
                        description = description
                    )
                },
                visitedDepartmentsCount = placesState.visitedDepartmentsCount,
                isSaving = placesState.isSaving,
                errorMessage = placesState.errorMessage,
                onDismissError = { placesViewModel.clearError() },
                onLogoutClick = handleLogout
            )
        }
    }
}
