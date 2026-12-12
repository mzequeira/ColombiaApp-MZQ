package co.marcelzequeira.colombiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    var currentScreen by remember { mutableStateOf<AppRoutes>(AppRoutes.Login) }

    when (currentScreen) {
        is AppRoutes.Login -> {
            LoginScreen(
                onLoginClick = { currentScreen = AppRoutes.ExploreMap },
                onNavigateToRegister = { currentScreen = AppRoutes.Register }
            )
        }

        is AppRoutes.Register -> {
            RegisterScreen(
                onRegisterClick = { currentScreen = AppRoutes.ExploreMap },
                onNavigateToLogin = { currentScreen = AppRoutes.Login }
            )
        }

        is AppRoutes.ExploreMap -> {
            ExploreMapScreen(
                onNavigate = { currentScreen = it }
            )
        }

        is AppRoutes.MyPlaces -> {
            MyPlacesScreen(
                onNavigate = { currentScreen = it }
            )
        }

        is AppRoutes.AddPlace -> {
            AddPlaceScreen(
                onNavigate = { currentScreen = it },
                onSavePlace = { currentScreen = AppRoutes.MyPlaces }
            )
        }
    }
}
