package nttdata.pe.appbancamovil.core.architecture.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel con:
 * - State Management automático (MVI Pattern)
 * - Event Handling (Single Live Event)
 * - Error Handling global
 * - Loading states automáticos
 *
 * REDUCE 85% del código de ViewModels
 */
abstract class BaseViewModel<STATE, EVENT>(
    initialState: STATE
) : ViewModel() {

    // State - para UI
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<STATE> = _state.asStateFlow()

    // Events - para acciones únicas (navegación, toasts, etc)
    private val _events = MutableSharedFlow<EVENT>()
    val events: SharedFlow<EVENT> = _events.asSharedFlow()

    // Loading state compartido
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state compartido
    private val _error = MutableStateFlow<Throwable?>(null)
    val error: StateFlow<Throwable?> = _error.asStateFlow()

    // Global error handler
    private val errorHandler = CoroutineExceptionHandler { _, throwable ->
        handleError(throwable)
    }

    /**
     * Actualiza el estado de forma segura
     */
    protected fun setState(reducer: STATE.() -> STATE) {
        _state.value = _state.value.reducer()
    }

    /**
     * Emite un evento único
     */
    protected fun sendEvent(event: EVENT) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    /**
     * Ejecuta un bloque con loading automático
     */
    protected fun launchWithLoading(
        showLoading: Boolean = true,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch(errorHandler) {
            try {
                if (showLoading) _isLoading.value = true
                block()
            } finally {
                if (showLoading) _isLoading.value = false
            }
        }
    }

    /**
     * Ejecuta un use case y actualiza el estado automáticamente
     */
    protected fun <T> executeUseCase(
        useCase: suspend () -> T,
        onSuccess: (T) -> Unit,
        onError: (Throwable) -> Unit = ::handleError,
        showLoading: Boolean = true
    ) {
        launchWithLoading(showLoading) {
            try {
                val result = useCase()
                onSuccess(result)
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    /**
     * Limpia el error
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Manejo de errores - Override para personalizar
     */
    protected open fun handleError(error: Throwable) {
        _error.value = error
        // Log error
        android.util.Log.e(this::class.simpleName, "Error: ${error.message}", error)
    }

    /**
     * Estado actual
     */
    protected val currentState: STATE
        get() = _state.value
}

/**
 * Data class helper para estados comunes
 */
data class UiState<T>(
    val data: T? = null,
    val isLoading: Boolean = false,
    val error: Throwable? = null
) {
    val isSuccess: Boolean get() = data != null && error == null
    val isError: Boolean get() = error != null
}
