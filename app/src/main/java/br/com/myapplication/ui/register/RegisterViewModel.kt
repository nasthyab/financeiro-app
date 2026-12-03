package br.com.myapplication.ui.register

import androidx.lifecycle.ViewModel
import br.com.myapplication.data.model.User
import br.com.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RegisterUiState(
    val snackbarMessage: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun register(
        cpf: String,
        email: String,
        username: String,
        password: String,
        confirmPassword: String
    ) {
        val cpfNumbers = cpf.filter { it.isDigit() }

        if (cpf.isBlank() || email.isBlank() || username.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _uiState.value = RegisterUiState(snackbarMessage = "Preencha todos os campos obrigatórios.")
            return
        }

        if (password != confirmPassword) {
            _uiState.value = RegisterUiState(snackbarMessage = "As senhas não coincidem.")
            return
        }

        if (cpfNumbers.length != 11) {
            _uiState.value = RegisterUiState(snackbarMessage = "O CPF deve conter exatamente 11 dígitos.")
            return
        }

        if (userRepository.isCpfAlreadyRegistered(cpf)) {
            _uiState.value = RegisterUiState(snackbarMessage = "Este CPF já está cadastrado.")
            return
        }

        if (userRepository.isUsernameRegistered(username)) {
            _uiState.value = RegisterUiState(snackbarMessage = "Este nome de usuário já está em uso.")
            return
        }

        val newUser = User(
            cpf = cpfNumbers,
            email = email.trim(),
            username = username.trim(),
            password = password
        )

        userRepository.saveUser(newUser)
        _uiState.value = RegisterUiState(
            snackbarMessage = "Cadastro realizado com sucesso!",
            isSuccess = true
        )
    }

    fun clearSnackbarMessage() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }
}
