package br.com.myapplication.ui.login

import androidx.lifecycle.ViewModel
import br.com.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LoginUiState(
    val snackbarMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(cpf: String, password: String) {
        if (cpf.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState(
                snackbarMessage = "Cpf ou senha inválidos",
                isLoggedIn = false
            )
            return
        }

        val success = userRepository.authenticate(cpf, password)

        if (success) {
            _uiState.value = LoginUiState(
                snackbarMessage = "Usuário logado",
                isLoggedIn = true
            )
        } else {
            _uiState.value = LoginUiState(
                snackbarMessage = "Cpf ou senha inválidos",
                isLoggedIn = false
            )
        }
    }

    fun clearSnackbarMessage() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }
}
