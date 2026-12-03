package br.com.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import br.com.myapplication.data.repository.UserRepository
import br.com.myapplication.ui.home.HomeScreen
import br.com.myapplication.ui.login.LoginScreen
import br.com.myapplication.ui.login.LoginViewModel
import br.com.myapplication.ui.register.RegisterScreen
import br.com.myapplication.ui.register.RegisterViewModel
import br.com.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val userRepository = remember { UserRepository() }
                val loginViewModel = remember { LoginViewModel(userRepository) }
                val registerViewModel = remember { RegisterViewModel(userRepository) }

                val loginUiState by loginViewModel.uiState.collectAsState()
                val registerUiState by registerViewModel.uiState.collectAsState()

                val snackbarHostState = remember { SnackbarHostState() }
                var currentScreen by remember { mutableStateOf("login") }

                LaunchedEffect(loginUiState.snackbarMessage) {
                    loginUiState.snackbarMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        loginViewModel.clearSnackbarMessage()
                    }
                }

                LaunchedEffect(loginUiState.isLoggedIn) {
                    if (loginUiState.isLoggedIn) {
                        currentScreen = "home"
                    }
                }

                LaunchedEffect(registerUiState.snackbarMessage) {
                    registerUiState.snackbarMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        registerViewModel.clearSnackbarMessage()
                    }
                }

                LaunchedEffect(registerUiState.isSuccess) {
                    if (registerUiState.isSuccess) {
                        currentScreen = "login"
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    when (currentScreen) {
                        "login" -> {
                            LoginScreen(
                                onLoginClick = { cpf, password ->
                                    loginViewModel.login(cpf, password)
                                },
                                onNavigateToRegister = {
                                    currentScreen = "register"
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "register" -> {
                            RegisterScreen(
                                onRegisterClick = { cpf, email, username, password, confirmPassword ->
                                    registerViewModel.register(
                                        cpf = cpf,
                                        email = email,
                                        username = username,
                                        password = password,
                                        confirmPassword = confirmPassword
                                    )
                                },
                                onNavigateToLogin = {
                                    currentScreen = "login"
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        "home" -> {
                            HomeScreen(
                                onLogoutClick = {
                                    currentScreen = "login"
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
