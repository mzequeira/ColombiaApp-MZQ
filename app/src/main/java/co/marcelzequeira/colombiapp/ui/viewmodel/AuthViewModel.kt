package co.marcelzequeira.colombiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.marcelzequeira.colombiapp.data.repository.AuthRepository
import co.marcelzequeira.colombiapp.data.repository.PlaceRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isAuthenticated = authRepository.currentUser != null)
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isUserLoggedIn: Boolean
        get() = authRepository.currentUser != null

    init {
        viewModelScope.launch {
            authRepository.authStateFlow.collect { user ->
                _uiState.update { it.copy(isAuthenticated = user != null) }
            }
        }
    }

    fun signIn(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido.") }
            return
        }
        if (password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu contraseña.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.signIn(cleanEmail, password)
            result.onSuccess {
                placeRepository.syncOrSeedInitialPlaces()
                _uiState.update { it.copy(isLoading = false, isAuthenticated = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = mapFirebaseError(error)
                    )
                }
            }
        }
    }

    fun register(
        name: String,
        email: String,
        department: String,
        password: String
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        if (cleanName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu nombre completo.") }
            return
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Ingresa un correo electrónico válido.") }
            return
        }
        if (password.length < 8) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.register(cleanName, cleanEmail, department, password)
            result.onSuccess {
                placeRepository.syncOrSeedInitialPlaces()
                _uiState.update { it.copy(isLoading = false, isAuthenticated = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = mapFirebaseError(error)
                    )
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Escribe tu correo para enviarte el enlace de recuperación.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            authRepository.sendPasswordReset(cleanEmail)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            infoMessage = "Te enviamos un correo para restablecer tu contraseña."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = mapFirebaseError(error)
                        )
                    }
                }
        }
    }

    fun showInfoMessage(message: String) {
        _uiState.update { it.copy(infoMessage = message, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            placeRepository.clearLocalCache()
            _uiState.update {
                AuthUiState(isAuthenticated = false)
            }
        }
    }

    private fun mapFirebaseError(throwable: Throwable): String {
        return when (throwable) {
            is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil. Usa al menos 8 caracteres."
            is FirebaseAuthInvalidUserException -> "No encontramos una cuenta registrada con ese correo."
            is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
            is FirebaseAuthUserCollisionException -> "Ya existe una cuenta registrada con ese correo."
            is FirebaseNetworkException -> "Sin conexión a internet. Verifica tu red e intenta de nuevo."
            else -> throwable.localizedMessage ?: "Ocurrió un error al autenticar. Intenta de nuevo."
        }
    }
}
