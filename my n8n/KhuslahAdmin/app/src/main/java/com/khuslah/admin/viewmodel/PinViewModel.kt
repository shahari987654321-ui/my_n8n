package com.khuslah.admin.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PinUiState(
    val enteredDigits: String  = "",      // 0–4 characters
    val isError:       Boolean = false,   // Triggers shake animation
    val isUnlocked:    Boolean = false,   // Navigate away when true
)

@HiltViewModel
class PinViewModel @Inject constructor() : ViewModel() {

    /**
     * Change this constant to set a different PIN.
     * For production you should persist a hashed PIN in EncryptedSharedPreferences.
     */
    companion object {
        private const val CORRECT_PIN = "1234"
    }

    private val _uiState = MutableStateFlow(PinUiState())
    val uiState: StateFlow<PinUiState> = _uiState.asStateFlow()

    /** Called when the user taps a digit key (0-9). */
    fun onDigitEntered(digit: Char) {
        val current = _uiState.value.enteredDigits
        if (current.length >= 4) return          // Already full — wait for verify or clear
        val next = current + digit
        _uiState.update { it.copy(enteredDigits = next, isError = false) }

        // Auto-verify once 4 digits are entered
        if (next.length == 4) verifyPin(next)
    }

    /** Called when the user taps the backspace key. */
    fun onBackspace() {
        val current = _uiState.value.enteredDigits
        if (current.isEmpty()) return
        _uiState.update { it.copy(enteredDigits = current.dropLast(1), isError = false) }
    }

    /** Clears the error flag after the shake animation has played. */
    fun onErrorAnimationFinished() {
        _uiState.update { it.copy(isError = false) }
    }

    private fun verifyPin(pin: String) {
        if (pin == CORRECT_PIN) {
            _uiState.update { it.copy(isUnlocked = true) }
        } else {
            _uiState.update { it.copy(enteredDigits = "", isError = true) }
        }
    }
}
