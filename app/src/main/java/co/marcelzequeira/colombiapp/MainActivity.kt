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
import co.marcelzequeira.colombiapp.model.ScreenRoute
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
    var currentScreen by remember { mutableStateOf(ScreenRoute.LOGIN) }

    when (currentScreen) {
        ScreenRoute.LOGIN -> {
            LoginScreen(
                onLoginClick = { currentScreen = ScreenRoute.EXPLORE_MAP },
                onNavigateToRegister = { currentScreen = ScreenRoute.REGISTER }
            )
        }

        ScreenRoute.REGISTER -> {
            RegisterScreen(
                onRegisterClick = { currentScreen = ScreenRoute.EXPLORE_MAP },
                onNavigateToLogin = { currentScreen = ScreenRoute.LOGIN }
            )
        }

        ScreenRoute.EXPLORE_MAP -> {
            ExploreMapScreen(
                onNavigate = { currentScreen = it }
            )
        }

        ScreenRoute.MY_PLACES -> {
            MyPlacesScreen(
                onNavigate = { currentScreen = it }
            )
        }

        ScreenRoute.ADD_PLACE -> {
            AddPlaceScreen(
                onNavigate = { currentScreen = it },
                onSavePlace = { currentScreen = ScreenRoute.MY_PLACES }
            )
        }
    }
}
