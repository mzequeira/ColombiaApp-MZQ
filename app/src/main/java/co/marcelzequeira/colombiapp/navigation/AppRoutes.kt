package co.marcelzequeira.colombiapp.navigation

sealed interface AppRoutes {
    val route: String

    data object Login : AppRoutes {
        override val route: String = "login"
    }

    data object Register : AppRoutes {
        override val route: String = "register"
    }

    data object ExploreMap : AppRoutes {
        override val route: String = "explore_map"
    }

    data object MyPlaces : AppRoutes {
        override val route: String = "my_places"
    }

    data object AddPlace : AppRoutes {
        override val route: String = "add_place"
    }
}
