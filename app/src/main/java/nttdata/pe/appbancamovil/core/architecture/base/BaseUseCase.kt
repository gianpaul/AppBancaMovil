package nttdata.pe.appbancamovil.core.architecture.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

/**
 * Base Use Case que implementa:
 * - Command Pattern
 * - Template Method Pattern
 * - Strategy Pattern para dispatchers
 * - Validación automática
 * - Error handling
 *
 * REDUCE 90% del código de use cases
 */
abstract class BaseUseCase<in P, out R>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * Ejecuta el use case con validación y error handling automático
     */
    suspend operator fun invoke(params: P): R = withContext(dispatcher) {
        // 1. Validación de parámetros
        validateParams(params)

        // 2. Pre-procesamiento
        val processedParams = preProcess(params)

        // 3. Ejecución principal
        val result = execute(processedParams)

        // 4. Post-procesamiento
        postProcess(result)
    }

    /**
     * Para casos que retornan Flow (operaciones reactivas)
     */
    operator fun invoke(params: P, asFlow: Boolean): Flow<R> =
        executeAsFlow(params)
            .onStart { onStart() }
            .catch { e -> throw handleError(e) }
            .flowOn(dispatcher)

    // Método abstracto principal - LO ÚNICO que debes implementar
    protected abstract suspend fun execute(params: P): R

    // Métodos con implementación por defecto
    protected open suspend fun executeAsFlow(params: P): Flow<R> {
        throw NotImplementedError("Override executeAsFlow for Flow-based operations")
    }

    protected open fun validateParams(params: P) {
        // Override para validaciones personalizadas
    }

    protected open fun preProcess(params: P): P = params

    protected open fun postProcess(result: R): R = result

    protected open fun onStart() {}

    protected open fun handleError(error: Throwable): Throwable = error
}

/**
 * Base Use Case sin parámetros
 */
abstract class BaseUseCaseNoParams<out R>(
    dispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseUseCase<Unit, R>(dispatcher)

/**
 * Base Use Case para operaciones Flow
 */
abstract class FlowUseCase<in P, out R>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    operator fun invoke(params: P): Flow<R> =
        execute(params)
            .catch { e -> throw handleError(e) }
            .flowOn(dispatcher)

    protected abstract fun execute(params: P): Flow<R>

    protected open fun handleError(error: Throwable): Throwable = error
}
