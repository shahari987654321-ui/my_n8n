package com.khuslah.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khuslah.admin.BuildConfig
import com.khuslah.admin.model.AdminCommandRequest
import com.khuslah.admin.model.CommandType
import com.khuslah.admin.network.AdminRepository
import com.khuslah.admin.network.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── UI State ────────────────────────────────────────────────────────────────
data class GlobalControlUiState(
    val isPaused:           Boolean       = false,
    val globalDirectives:   List<String>  = emptyList(),
    val isLoading:          Boolean       = false,
    val feedbackMessage:    String?       = null,
    val isError:            Boolean       = false,
    // Dialog controls
    val showAddDirectiveDialog: Boolean   = false,
    val showResetConfirmDialog: Boolean   = false,
)

@HiltViewModel
class GlobalControlViewModel @Inject constructor(
    private val repository: AdminRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GlobalControlUiState())
    val uiState: StateFlow<GlobalControlUiState> = _uiState.asStateFlow()

    // ── Pause / Resume ───────────────────────────────────────────────────
    fun toggleGlobalPause(currentlyPaused: Boolean) {
        val command = if (currentlyPaused) CommandType.GLOBAL_RESUME else CommandType.GLOBAL_PAUSE
        sendCommand(
            request = buildRequest(commandType = command),
            onSuccess = {
                _uiState.update { it.copy(isPaused = !currentlyPaused) }
            },
        )
    }

    // ── Wipe All Memory ──────────────────────────────────────────────────
    fun wipeAllMemory() {
        sendCommand(buildRequest(commandType = CommandType.GLOBAL_RESET))
        _uiState.update { it.copy(showResetConfirmDialog = false) }
    }

    // ── Global Directives ────────────────────────────────────────────────
    fun addGlobalDirective(text: String) {
        if (text.isBlank()) return
        sendCommand(
            request = buildRequest(
                commandType = CommandType.GLOBAL_DIRECTIVE,
                payloadText = text.trim(),
            ),
            onSuccess = {
                _uiState.update { state ->
                    state.copy(
                        globalDirectives = state.globalDirectives + text.trim(),
                        showAddDirectiveDialog = false,
                    )
                }
            },
        )
    }

    fun clearAllDirectives() {
        sendCommand(
            request = buildRequest(commandType = CommandType.GLOBAL_CLEAR_DIRECTIVES),
            onSuccess = { _uiState.update { it.copy(globalDirectives = emptyList()) } },
        )
    }

    // ── Dialog Visibility ────────────────────────────────────────────────
    fun showAddDirectiveDialog()   { _uiState.update { it.copy(showAddDirectiveDialog = true) } }
    fun dismissAddDirectiveDialog(){ _uiState.update { it.copy(showAddDirectiveDialog = false) } }
    fun showResetConfirmDialog()   { _uiState.update { it.copy(showResetConfirmDialog = true) } }
    fun dismissResetConfirmDialog(){ _uiState.update { it.copy(showResetConfirmDialog = false) } }
    fun clearFeedback()            { _uiState.update { it.copy(feedbackMessage = null) } }

    // ── Shared helpers ───────────────────────────────────────────────────
    private fun buildRequest(
        commandType: String,
        targetPhone: String = "",
        payloadText: String = "",
        duration:    String = "",
    ) = AdminCommandRequest(
        adminSecret  = BuildConfig.ADMIN_SECRET,
        targetPhone  = targetPhone,
        commandType  = commandType,
        payloadText  = payloadText,
        duration     = duration,
    )

    private fun sendCommand(
        request: AdminCommandRequest,
        onSuccess: (() -> Unit)? = null,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, feedbackMessage = null) }
            when (val result = repository.sendCommand(request)) {
                is ApiResult.Success -> {
                    onSuccess?.invoke()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            feedbackMessage = result.data.message.ifBlank { "تم بنجاح ✓" },
                            isError = false,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            feedbackMessage = result.message,
                            isError = true,
                        )
                    }
                }
                ApiResult.Loading -> Unit
            }
        }
    }
}
