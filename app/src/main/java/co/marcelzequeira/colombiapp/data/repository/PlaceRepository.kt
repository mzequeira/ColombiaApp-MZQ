package co.marcelzequeira.colombiapp.data.repository

import co.marcelzequeira.colombiapp.data.local.dao.PlaceDao
import co.marcelzequeira.colombiapp.data.local.entity.PlaceEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class PlaceRepository(
    private val placeDao: PlaceDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    val places: Flow<List<PlaceEntity>> = placeDao.observeAllPlaces()

    suspend fun syncOrSeedInitialPlaces() {
        val user = auth.currentUser
        if (user != null) {
            val remoteResult = runCatching {
                firestore.collection("users")
                    .document(user.uid)
                    .collection("places")
                    .get()
                    .awaitResult()
            }
            val remoteDocs = remoteResult.getOrNull()?.documents.orEmpty()
            if (remoteDocs.isNotEmpty()) {
                val entities = remoteDocs.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    PlaceEntity(
                        id = doc.id,
                        title = title,
                        location = doc.getString("location").orEmpty(),
                        date = doc.getString("date").orEmpty(),
                        monthGroup = doc.getString("monthGroup").orEmpty(),
                        description = doc.getString("description").orEmpty(),
                        category = doc.getString("category") ?: "Naturaleza",
                        imageType = doc.getString("imageType") ?: "cocora",
                        department = doc.getString("department").orEmpty(),
                        municipality = doc.getString("municipality").orEmpty()
                    )
                }
                if (entities.isNotEmpty()) {
                    placeDao.insertPlaces(entities)
                    return
                }
            }
        }

        if (placeDao.count() == 0) {
            placeDao.insertPlaces(defaultSeedPlaces())
        }
    }

    suspend fun addPlace(
        title: String,
        department: String,
        municipality: String,
        category: String,
        rawDate: String,
        description: String
    ): Result<Unit> {
        return runCatching {
            val cleanTitle = title.trim()
            val cleanDept = department.trim()
            val cleanMunicipality = municipality.trim()
            val cleanDescription = description.trim().ifBlank {
                "Visita registrada en $cleanMunicipality, $cleanDept."
            }

            val (displayDate, monthGroup) = formatVisitDate(rawDate)
            val location = listOf(cleanMunicipality, cleanDept)
                .filter { it.isNotBlank() }
                .joinToString(", ")

            val entity = PlaceEntity(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                location = location,
                date = displayDate,
                monthGroup = monthGroup,
                description = cleanDescription,
                category = category,
                imageType = resolveImageType(category, cleanTitle, cleanDept),
                department = cleanDept,
                municipality = cleanMunicipality
            )

            placeDao.insertPlace(entity)

            val user = auth.currentUser
            if (user != null) {
                runCatching {
                    val data = hashMapOf(
                        "id" to entity.id,
                        "title" to entity.title,
                        "location" to entity.location,
                        "date" to entity.date,
                        "monthGroup" to entity.monthGroup,
                        "description" to entity.description,
                        "category" to entity.category,
                        "imageType" to entity.imageType,
                        "department" to entity.department,
                        "municipality" to entity.municipality,
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection("users")
                        .document(user.uid)
                        .collection("places")
                        .document(entity.id)
                        .set(data)
                        .awaitResult()
                }
            }
        }
    }

    suspend fun deletePlace(id: String) {
        placeDao.deletePlaceById(id)
        val user = auth.currentUser ?: return
        runCatching {
            firestore.collection("users")
                .document(user.uid)
                .collection("places")
                .document(id)
                .delete()
                .awaitResult()
        }
    }

    suspend fun clearLocalCache() {
        placeDao.clearAll()
    }

    private fun formatVisitDate(rawDate: String): Pair<String, String> {
        val locale = Locale.forLanguageTag("es-CO")
        val trimmed = rawDate.trim()
        val parsed = runCatching {
            LocalDate.parse(trimmed, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }.getOrNull() ?: LocalDate.now()

        val displayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", locale)
        val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)

        val displayDate = parsed.format(displayFormatter).replace(".", "")
        val monthGroup = parsed.format(monthFormatter).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(locale) else it.toString()
        }
        return displayDate to monthGroup
    }

    private fun resolveImageType(category: String, title: String, department: String): String {
        val combined = "$title $department".lowercase()
        return when {
            combined.contains("cartagena") || combined.contains("bolívar") -> "cartagena"
            combined.contains("leyva") || combined.contains("boyacá") -> "villadeleyva"
            combined.contains("guatapé") || combined.contains("peñol") || combined.contains("antioquia") -> "guatape"
            category.equals("Cultura", ignoreCase = true) -> "cartagena"
            category.equals("Pueblos", ignoreCase = true) -> "villadeleyva"
            category.equals("Gastronomía", ignoreCase = true) -> "guatape"
            else -> "cocora"
        }
    }

    private fun defaultSeedPlaces(): List<PlaceEntity> = listOf(
        PlaceEntity(
            id = "seed-4",
            title = "Piedra del Peñol",
            location = "Guatapé, Antioquia",
            date = "05 jul 2026",
            monthGroup = "Julio 2026",
            description = "Subida de los 740 escalones y paseo en lancha por el embalse.",
            category = "Naturaleza",
            imageType = "guatape",
            department = "Antioquia",
            municipality = "Guatapé"
        ),
        PlaceEntity(
            id = "seed-3",
            title = "Plaza Mayor",
            location = "Villa de Leyva, Boyacá",
            date = "19 ago 2026",
            monthGroup = "Agosto 2026",
            description = "Mañana fresca en la plaza empedrada y almojábanas recién horneadas.",
            category = "Pueblos",
            imageType = "villadeleyva",
            department = "Boyacá",
            municipality = "Villa de Leyva"
        ),
        PlaceEntity(
            id = "seed-2",
            title = "Ciudad Amurallada",
            location = "Cartagena, Bolívar",
            date = "02 oct 2026",
            monthGroup = "Octubre 2026",
            description = "Atardecer sobre la muralla y balcones llenos de trinitarias.",
            category = "Cultura",
            imageType = "cartagena",
            department = "Bolívar",
            municipality = "Cartagena"
        ),
        PlaceEntity(
            id = "seed-1",
            title = "Valle del Cocora",
            location = "Salento, Quindío",
            date = "14 nov 2026",
            monthGroup = "Noviembre 2026",
            description = "Caminata temprana entre palmas de cera y café caliente en la montaña.",
            category = "Naturaleza",
            imageType = "cocora",
            department = "Quindío",
            municipality = "Salento"
        )
    )
}
