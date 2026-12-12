package co.marcelzequeira.colombiapp.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoutes {
    @Serializable
    data object Login : AppRoutes

    @Serializable
    data object Register : AppRoutes

    @Serializable
    data object ExploreMap : AppRoutes

    @Serializable
    data object MyPlaces : AppRoutes

    @Serializable
    data object AddPlace : AppRoutes
}
