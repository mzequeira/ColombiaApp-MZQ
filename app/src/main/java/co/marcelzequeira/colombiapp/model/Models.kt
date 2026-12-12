package co.marcelzequeira.colombiapp.model

import androidx.compose.ui.graphics.Color
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenDark
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenLight
import co.marcelzequeira.colombiapp.ui.theme.BrandPurple
import co.marcelzequeira.colombiapp.ui.theme.BrandPurpleLight

enum class ScreenRoute {
    LOGIN,
    REGISTER,
    EXPLORE_MAP,
    MY_PLACES,
    ADD_PLACE
}

data class PlaceItem(
    val id: String,
    val title: String,
    val location: String,
    val date: String,
    val monthGroup: String,
    val description: String,
    val category: String,
    val tagBgColor: Color = BrandGreenLight,
    val tagTextColor: Color = BrandGreenDark,
    val imageType: String = "cocora"
)

data class DepartmentSummary(
    val department: String,
    val subRegion: String,
    val placeCount: Int,
    val lastVisit: String,
    val region: String
)

val sampleDepartments = listOf(
    DepartmentSummary("Quindío", "Eje Cafetero", 4, "14 nov 2026", "Andina"),
    DepartmentSummary("Bolívar", "Caribe", 3, "02 oct 2026", "Caribe"),
    DepartmentSummary("Boyacá", "Altiplano", 3, "19 ago 2026", "Andina"),
    DepartmentSummary("Antioquia", "Montaña", 4, "05 jul 2026", "Andina")
)

val samplePlaces = listOf(
    PlaceItem(
        id = "1",
        title = "Valle del Cocora",
        location = "Salento, Quindío",
        date = "14 nov 2026",
        monthGroup = "Noviembre 2026",
        description = "Caminata temprana entre palmas de cera y café caliente en la montaña.",
        category = "Naturaleza",
        tagBgColor = BrandGreenLight,
        tagTextColor = BrandGreenDark,
        imageType = "cocora"
    ),
    PlaceItem(
        id = "2",
        title = "Ciudad Amurallada",
        location = "Cartagena, Bolívar",
        date = "02 oct 2026",
        monthGroup = "Octubre 2026",
        description = "Atardecer sobre la muralla y balcones llenos de trinitarias.",
        category = "Cultura",
        tagBgColor = BrandPurpleLight,
        tagTextColor = BrandPurple,
        imageType = "cartagena"
    ),
    PlaceItem(
        id = "3",
        title = "Plaza Mayor",
        location = "Villa de Leyva, Boyacá",
        date = "19 ago 2026",
        monthGroup = "Agosto 2026",
        description = "Mañana fresca en la plaza empedrada y almojábanas recién horneadas.",
        category = "Pueblos",
        tagBgColor = BrandGreenLight,
        tagTextColor = BrandGreenDark,
        imageType = "villadeleyva"
    ),
    PlaceItem(
        id = "4",
        title = "Piedra del Peñol",
        location = "Guatapé, Antioquia",
        date = "05 jul 2026",
        monthGroup = "Julio 2026",
        description = "Subida de los 740 escalones y paseo en lancha por el embalse.",
        category = "Naturaleza",
        tagBgColor = BrandGreenLight,
        tagTextColor = BrandGreenDark,
        imageType = "guatape"
    )
)
