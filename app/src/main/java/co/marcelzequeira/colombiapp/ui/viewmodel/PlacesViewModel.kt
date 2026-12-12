package co.marcelzequeira.colombiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.marcelzequeira.colombiapp.data.local.entity.PlaceEntity
import co.marcelzequeira.colombiapp.data.repository.PlaceRepository
import co.marcelzequeira.colombiapp.model.DepartmentSummary
import co.marcelzequeira.colombiapp.model.PlaceItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlacesUiState(
    val places: List<PlaceItem> = emptyList(),
    val departmentSummaries: List<DepartmentSummary> = emptyList(),
    val visitedDepartmentsCount: Int = 0,
    val totalPlacesCount: Int = 0,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null
)

class PlacesViewModel(
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlacesUiState())
    val uiState: StateFlow<PlacesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            placeRepository.syncOrSeedInitialPlaces()
        }
        viewModelScope.launch {
            placeRepository.places.collect { entities ->
                val domainPlaces = entities.map { it.toDomain() }
                val summaries = buildDepartmentSummaries(entities)
                _uiState.update {
                    it.copy(
                        places = domainPlaces,
                        departmentSummaries = summaries,
                        visitedDepartmentsCount = summaries.size,
                        totalPlacesCount = domainPlaces.size
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            placeRepository.syncOrSeedInitialPlaces()
        }
    }

    fun savePlace(
        title: String,
        department: String,
        municipality: String,
        category: String,
        dateInput: String,
        description: String
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa el nombre del lugar.") }
            return
        }
        if (municipality.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa el municipio.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, saveSuccess = false) }
            placeRepository.addPlace(
                title = title,
                department = department,
                municipality = municipality,
                category = category,
                rawDate = dateInput,
                description = description
            ).onSuccess {
                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.localizedMessage ?: "No se pudo guardar el lugar."
                    )
                }
            }
        }
    }

    fun deletePlace(id: String) {
        viewModelScope.launch {
            placeRepository.deletePlace(id)
        }
    }

    fun consumeSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun buildDepartmentSummaries(entities: List<PlaceEntity>): List<DepartmentSummary> {
        val grouped = entities.groupBy { entity ->
            entity.department.ifBlank {
                entity.location.substringAfter(",", "").trim().ifBlank { "Colombia" }
            }
        }
        return grouped.map { (dept, placesInDept) ->
            DepartmentSummary(
                department = dept,
                subRegion = resolveSubRegion(dept),
                placeCount = placesInDept.size,
                lastVisit = placesInDept.firstOrNull()?.date.orEmpty(),
                region = resolveRegion(dept)
            )
        }
    }

    private fun resolveRegion(department: String): String {
        return when (department.trim()) {
            "Antioquia", "Boyacá", "Caldas", "Cundinamarca", "Huila",
            "Norte de Santander", "Quindío", "Risaralda", "Santander", "Tolima" -> "Andina"

            "Atlántico", "Bolívar", "Cesar", "Córdoba",
            "La Guajira", "Magdalena", "Sucre", "San Andrés y Providencia" -> "Caribe"

            "Cauca", "Chocó", "Nariño", "Valle del Cauca" -> "Pacífica"

            "Arauca", "Casanare", "Meta", "Vichada" -> "Orinoquía"

            "Amazonas", "Caquetá", "Guainía", "Guaviare", "Putumayo", "Vaupés" -> "Amazonía"

            else -> "Andina"
        }
    }

    private fun resolveSubRegion(department: String): String {
        return when (department.trim()) {
            "Quindío", "Caldas", "Risaralda" -> "Eje Cafetero"
            "Boyacá", "Cundinamarca" -> "Altiplano"
            "Antioquia" -> "Montaña"
            "Meta", "Casanare", "Arauca", "Vichada" -> "Llanos Orientales"
            "Valle del Cauca", "Chocó", "Cauca", "Nariño" -> "Pacífico"
            "Amazonas", "Caquetá", "Putumayo", "Guaviare", "Guainía", "Vaupés" -> "Selva Amazónica"
            else -> resolveRegion(department)
        }
    }
}
