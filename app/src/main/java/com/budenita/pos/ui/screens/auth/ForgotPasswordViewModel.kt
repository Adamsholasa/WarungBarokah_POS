package com.budenita.pos.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.repository.AuthRepository
import com.budenita.pos.data.repository.PosResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ForgotPasswordStep {
    ENTER_EMAIL,
    VERIFY_OTP_AND_RESET,
    DONE
}

data class ForgotPasswordUiState(
    val step: ForgotPasswordStep = ForgotPasswordStep.ENTER_EMAIL,
    val email: String = "",
    val otpCode: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val otpError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val generalError: String? = null,
    val infoMessage: String? = null
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onOtpChange(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(8)
        _uiState.update { it.copy(otpCode = cleaned, otpError = null, generalError = null) }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { it.copy(newPassword = value, passwordError = null, generalError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmError = null, generalError = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmVisibility() {
        _uiState.update { it.copy(isConfirmVisible = !it.isConfirmVisible) }
    }

    fun sendResetEmail() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailTrimmed = current.email.trim()
        if (emailTrimmed.isEmpty()) {
            _uiState.update { it.copy(emailError = "Email tidak boleh kosong.") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches()) {
            _uiState.update { it.copy(emailError = "Format email tidak valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null, infoMessage = null) }
            when (val res = authRepository.sendPasswordResetEmail(emailTrimmed)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = ForgotPasswordStep.VERIFY_OTP_AND_RESET,
                            infoMessage = "Email pemulihan telah dikirim ke $emailTrimmed. Masukkan kode OTP dari email atau klik tautan pemulihan di email Anda."
                        )
                    }
                }
                is PosResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = res.message) }
                }
            }
        }
    }

    fun submitNewPasswordWithOtp() {
        val current = _uiState.value
        if (current.isLoading) return

        var otpErr: String? = null
        var passErr: String? = null
        var confirmErr: String? = null

        if (current.otpCode.trim().length < 6) {
            otpErr = "Masukkan kode OTP minimal 6 digit dari email."
        }
        if (current.newPassword.length < 6) {
            passErr = "Kata sandi baru minimal 6 karakter."
        }
        if (current.confirmPassword != current.newPassword) {
            confirmErr = "Konfirmasi kata sandi tidak cocok."
        }

        if (otpErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(otpError = otpErr, passwordError = passErr, confirmError = confirmErr)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (
                val res = authRepository.verifyRecoveryOtpAndResetPassword(
                    email = current.email,
                    otpToken = current.otpCode,
                    newPassword = current.newPassword
                )
            ) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = ForgotPasswordStep.DONE
                        )
                    }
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
                    ForgotPasswordViewModel(authRepository)
                }
            }
    }
}
