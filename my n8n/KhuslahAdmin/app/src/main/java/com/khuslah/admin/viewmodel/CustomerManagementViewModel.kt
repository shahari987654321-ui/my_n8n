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

// ── Dialog Types ─────────────────────────────────────────────────────────────
sealed class CustomerDialog {
    object None                               : CustomerDialog()
    object DirectReply                        : CustomerDialog()
    data class Directive(val phone: String)   : CustomerDialog()
    object AddAgreement                       : CustomerDialog()
}

// ── UI State ─────────────────────────────────────────────────────────────────
data class CustomerManagementUiState(
    val phoneInput:      String         = "",
    val isLoading:       Boolean        = false,
    val feedbackMessage: String?        = null,
    val isError:         Boolean        = false,
    val activeDialog:    CustomerDialog = CustomerDialog.None,
)

@HiltViewModel
class CustomerManagementViewModel @Inject constructor(
    private val repository: AdminRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerManagementUiState())
    val uiState: StateFlow<CustomerManagementUiState> = _uiState.asStateFlow()

    fun onPhoneInputChanged(value: String) {
        _uiState.update { it.copy(phoneInput = value.filter { c -> c.isDigit() }) }
    }

    // ── Customer Actions ─────────────────────────────────────────────────
    fun pauseBot()   = sendCustomerCommand(CommandType.PAUSE)
    fun resumeBot()  = sendCustomerCommand(CommandType.RESUME)
    fun resetMemory()= sendCustomerCommand(CommandType.RESET)

    fun sendDirectReply(message: String) {
        sendCustomerCommand(CommandType.DIRECT_REPLY, payloadText = message)
        dismissDialog()
    }

    fun sendDirective(text: String, duration: String) {
        sendCustomerCommand(CommandType.DIRECTIVE, payloadText = text, duration = duration)
        dismissDialog()
    }

    fun addAgreement(text: String) {
        sendCustomerCommand(CommandType.ADD_AGREEMENT, payloadText = text)
        dismissDialog()
    }

    // ── Dialog control ───────────────────────────────────────────────────
    fun showDirectReplyDialog()    { _uiState.update { it.copy(activeDialog = CustomerDialog.DirectReply) } }
    fun showDirectiveDialog()      { _uiState.update { it.copy(activeDialog = CustomerDialog.Directive(it.phoneInput)) } }
    fun showAddAgreementDialog()   { _uiState.update { it.copy(activeDialog = CustomerDialog.AddAgreement) } }
    fun dismissDialog()            { _uiState.update { it.copy(activeDialog = CustomerDialog.None) } }
    fun clearFeedback()            { _uiState.update { it.copy(feedbackMessage = null) } }

    // ── Internals ────────────────────────────────────────────────────────
    private fun sendCustomerCommand(
        commandType: String,
        payloadText: String = "",
        duration:    String = "",
    ) {
        val phone = _uiState.value.phoneInput.trim()
        if (phone.isBlank()) {
            _uiState.update { it.copy(feedbackMessage = "يرجى إدخال رقم الهاتف أولاً", isError = true) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, feedbackMessage = null) }
            val request = AdminCommandRequest(
                adminSecret = BuildConfig.ADMIN_SECRET,
                targetPhone = phone,
                commandType = commandType,
                payloadText = payloadText,
                duration    = duration,
            )
            when (val result = repository.sendCommand(request)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading       = false,
                        feedbackMessage = result.data.message.ifBlank { "تم بنجاح ✓" },
                        isError         = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, feedbackMessage = result.message, isError = true)
                }
                ApiResult.Loading -> Unit
            }
        }
    }
}
