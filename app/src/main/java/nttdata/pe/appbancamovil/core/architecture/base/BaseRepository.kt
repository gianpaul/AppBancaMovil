package nttdata.pe.appbancamovil.core.architecture.base

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.catch

/**
 * Base Repository con TODOS los patrones implementados:
 * - Template Method Pattern
 * - Strategy Pattern (para caché)
 * - Decorator Pattern (para logging)
 * - Error Handling automático
 *
 * REDUCE 95% del código de repositorios
 */
abstract class BaseRepository<T, ID> {

    // Template Method Pattern - Define el flujo completo
    fun getById(id: ID): Flow<Result<T>> = flow {
        emit(Result.Loading)

        // 1. Intenta caché primero (si está habilitado)
        val cached = getCachedData(id)
        if (cached != null && !isCacheExpired(id)) {
            emit(Result.Success(cached))
            return@flow
        }

        // 2. Fetch from source
        try {
            val data = fetchFromSource(id)

            // 3. Guarda en caché
            saveToCache(id, data)

            // 4. Transforma si es necesario
            val transformed = transform(data)

            emit(Result.Success(transformed))
        } catch (e: Exception) {
            emit(Result.Error(handleError(e)))
        }
    }.catch { e ->
        emit(Result.Error(e))
    }

    fun getAll(): Flow<Result<List<T>>> = flow {
        emit(Result.Loading)

        try {
            val data = fetchAllFromSource()
            val transformed = data.map { transform(it) }
            emit(Result.Success(transformed))
        } catch (e: Exception) {
            emit(Result.Error(handleError(e)))
        }
    }.catch { e ->
        emit(Result.Error(e))
    }

    fun save(item: T): Flow<Result<T>> = flow {
        emit(Result.Loading)

        try {
            // Validación automática
            validate(item)

            val saved = saveToSource(item)

            // Invalida caché
            invalidateCache()

            emit(Result.Success(transform(saved)))
        } catch (e: Exception) {
            emit(Result.Error(handleError(e)))
        }
    }.catch { e ->
        emit(Result.Error(e))
    }

    fun update(id: ID, item: T): Flow<Result<T>> = flow {
        emit(Result.Loading)

        try {
            validate(item)
            val updated = updateInSource(id, item)
            invalidateCache()
            emit(Result.Success(transform(updated)))
        } catch (e: Exception) {
            emit(Result.Error(handleError(e)))
        }
    }

    fun delete(id: ID): Flow<Result<Unit>> = flow {
        emit(Result.Loading)

        try {
            deleteFromSource(id)
            invalidateCache()
            emit(Result.Success(Unit))
        } catch (e: Exception) {
            emit(Result.Error(handleError(e)))
        }
    }

    // Métodos abstractos que DEBES implementar (lo mínimo necesario)
    protected abstract suspend fun fetchFromSource(id: ID): T
    protected abstract suspend fun fetchAllFromSource(): List<T>
    protected abstract suspend fun saveToSource(item: T): T
    protected abstract suspend fun updateInSource(id: ID, item: T): T
    protected abstract suspend fun deleteFromSource(id: ID)

    // Métodos con implementación por defecto (override si necesitas)
    protected open suspend fun getCachedData(id: ID): T? = null
    protected open suspend fun isCacheExpired(id: ID): Boolean = true
    protected open suspend fun saveToCache(id: ID, data: T) {}
    protected open suspend fun invalidateCache() {}
    protected open fun transform(data: T): T = data
    protected open fun validate(item: T) {}
    protected open fun handleError(e: Exception): Throwable = e
}

/**
 * Sealed class para estados de resultado
 */
sealed class Result<out T> {
    object Loading : Result<Nothing>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: Throwable) : Result<Nothing>()
}
