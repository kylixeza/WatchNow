package id.my.kylix.watchnow.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

open class BaseViewModel: ViewModel() {

    private val _uiState = MutableStateFlow(BaseUIState())
    val uiState = _uiState.asStateFlow()

    fun startLoading() = _uiState.update { it.copy(isLoading = true) }

    fun stopLoading() = _uiState.update { it.copy(isLoading = false) }

    fun defaultSuspendProcess(
        block: suspend CoroutineScope.() -> Unit
    ) {
        viewModelScope.launch(context = Dispatchers.IO) {
            startLoading()
            block()
            stopLoading()
        }
    }

    protected fun onDataError(message: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = false, isError = true, errorMessage = message)
            }
            delay(100.milliseconds)
            _uiState.update {
                it.copy(isError = false, errorMessage = "")
            }
        }
    }

    protected fun onDataSuccess() {
        _uiState.update {
            it.copy(isLoading = false, isSuccess = true)
        }
    }

    protected fun onResetUIState() {
        _uiState.update {
            it.copy(
                isLoading = false,
                isSuccess = false,
                isError = false,
                errorMessage = ""
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        onResetUIState()
    }
}