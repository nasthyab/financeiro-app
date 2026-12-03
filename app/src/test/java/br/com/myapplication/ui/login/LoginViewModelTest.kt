package br.com.myapplication.ui.login

import br.com.myapplication.data.repository.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

class LoginViewModelTest {

    private lateinit var userRepository: UserRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        userRepository = mock(UserRepository::class.java)
        viewModel = LoginViewModel(userRepository)
    }

    @Test
    fun login_withValidCredentials_logsInSuccessfully() {
        whenever(userRepository.authenticate("11122233344", "123456")).thenReturn(true)

        viewModel.login(cpf = "11122233344", password = "123456")

        assertEquals(true, viewModel.uiState.value.isLoggedIn)
        assertEquals("Usuário logado", viewModel.uiState.value.snackbarMessage)
        verify(userRepository).authenticate("11122233344", "123456")
    }

    @Test
    fun login_withInvalidCredentials_failsLogin() {
        whenever(userRepository.authenticate("11122233344", "wrongPassword")).thenReturn(false)

        viewModel.login(cpf = "11122233344", password = "wrongPassword")

        assertEquals(false, viewModel.uiState.value.isLoggedIn)
        assertEquals("Cpf ou senha inválidos", viewModel.uiState.value.snackbarMessage)
    }

    @Test
    fun clearSnackbarMessage_removesSnackbarMessage() {
        viewModel.login(cpf = "", password = "")

        viewModel.clearSnackbarMessage()

        assertNull(viewModel.uiState.value.snackbarMessage)
    }
}
