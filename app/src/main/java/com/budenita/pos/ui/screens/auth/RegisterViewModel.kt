package com.budenita.pos.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.repository.AuthRepository
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.data.repository.SignUpOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val namaLengkap: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val awaitingOtpVerification: Boolean = false,
    val otpCode: String = "",
    val isLoading: Boolean = false,
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val otpError: String? = null,
    val generalError: String? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(namaLengkap = value, namaError = null, generalError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, generalError = null) }
    }

    fun onOtpCodeChange(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(8)
        _uiState.update { it.copy(otpCode = cleaned, otpError = null, generalError = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun register(onDirectLoginSuccess: () -> Unit) {
        val current = _uiState.value
        if (current.isLoading) return

        val namaTrimmed = current.namaLengkap.trim()
        val emailTrimmed = current.email.trim()

        var namaErr: String? = null
        var emailErr: String? = null
        var passErr: String? = null
        var confirmErr: String? = null

        if (namaTrimmed.isEmpty()) {
            namaErr = "Nama lengkap wajib diisi."
        }
        if (emailTrimmed.isEmpty()) {
            emailErr = "Email tidak boleh kosong."
        } else if (!Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches()) {
            emailErr = "Format email tidak valid."
        }
        if (current.password.length < 6) {
            passErr = "Kata sandi minimal 6 karakter."
        }
        if (current.confirmPassword != current.password) {
            confirmErr = "Konfirmasi kata sandi tidak cocok."
        }

        if (namaErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    namaError = namaErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val res = authRepository.signUp(namaTrimmed, emailTrimmed, current.password)) {
                is PosResult.Success -> {
                    when (res.data) {
                        SignUpOutcome.LOGGED_IN -> {
                            _uiState.update { it.copy(isLoading = false) }
                            onDirectLoginSuccess()
                        }
                        SignUpOutcome.NEEDS_EMAIL_CONFIRMATION -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    awaitingOtpVerification = true,
                                    generalError = null
                                )
                            }
                        }
                    }
                }
                is PosResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = res.message) }
                }
            }
        }
    }

    fun verifyOtp(onVerifiedAndLoggedIn: () -> Unit) {
        val current = _uiState.value
        if (current.isLoading) return
        if (current.otpCode.trim().length < 6) {
            _uiState.update { it.copy(otpError = "Masukkan kode OTP 6 digit dari email Anda.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val res = authRepository.verifySignUpOtp(current.email, current.otpCode)) {
                is PosResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onVerifiedAndLoggedIn()
                }
                is PosResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    RegisterViewModel(authRepository)
                }
            }
    }
}
