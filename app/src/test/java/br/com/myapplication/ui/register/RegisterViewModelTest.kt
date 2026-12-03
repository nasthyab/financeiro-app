package br.com.myapplication.ui.register

import br.com.myapplication.data.repository.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

class RegisterViewModelTest {

    private lateinit var userRepository: UserRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        userRepository = mock(UserRepository::class.java)
        viewModel = RegisterViewModel(userRepository)
    }

    @Test
    fun register_withValidData_registersUserSuccessfully() {
        whenever(userRepository.isCpfAlreadyRegistered(any())).thenReturn(false)
        whenever(userRepository.isUsernameRegistered(any())).thenReturn(false)

        viewModel.register(
            cpf = "11122233344",
            email = "user@email.com",
            username = "validUser",
            password = "securePassword123",
            confirmPassword = "securePassword123"
        )

        assertEquals(true, viewModel.uiState.value.isSuccess)
        assertEquals("Cadastro realizado com sucesso!", viewModel.uiState.value.snackbarMessage)
        verify(userRepository).saveUser(any())
    }

    @Test
    fun register_withDifferentPasswords_failsRegistration() {
        viewModel.register(
            cpf = "11122233344",
            email = "user@email.com",
            username = "validUser",
            password = "password123",
            confirmPassword = "differentPassword"
        )

        assertEquals(false, viewModel.uiState.value.isSuccess)
        assertEquals("As senhas não coincidem.", viewModel.uiState.value.snackbarMessage)
    }

    @Test
    fun register_withAlreadyRegisteredCpf_failsRegistration() {
        whenever(userRepository.isCpfAlreadyRegistered("11122233344")).thenReturn(true)

        viewModel.register(
            cpf = "11122233344",
            email = "another@email.com",
            username = "validUser",
            password = "securePassword123",
            confirmPassword = "securePassword123"
        )

        assertEquals(false, viewModel.uiState.value.isSuccess)
        assertEquals("Este CPF já está cadastrado.", viewModel.uiState.value.snackbarMessage)
    }
}
