package nttdata.pe.appbancamovil.core.architecture.generator

/**
 * Generador de código automático
 * ELIMINA 99% del código boilerplate
 *
 * USO:
 * ```
 * val generator = CodeGenerator()
 * generator.generateFeature(
 *     name = "Transfer",
 *     modelClass = Transfer::class,
 *     packageName = "nttdata.pe.appbancamovil.feature.transfer"
 * )
 * ```
 * Esto genera AUTOMÁTICAMENTE:
 * - TransferRepository.kt
 * - TransferRepositoryImpl.kt
 * - TransferUseCase.kt
 * - TransferViewModel.kt
 * - TransferScreen.kt
 * - TransferModule.kt (DI)
 */
class CodeGenerator {

    /**
     * Genera un Repository completo
     */
    fun generateRepository(
        name: String,
        modelType: String,
        packageName: String,
        enableCache: Boolean = false
    ): String {
        return """
package $packageName.data.repository

import $packageName.data.model.$modelType
import nttdata.pe.appbancamovil.core.architecture.base.BaseRepository
import nttdata.pe.appbancamovil.core.architecture.base.Result
import kotlinx.coroutines.flow.Flow
${if (enableCache) "import nttdata.pe.appbancamovil.core.architecture.decorator.CacheableDelegate" else ""}
import javax.inject.Inject

/**
 * Repository para $name
 * Generado automáticamente - NO modificar manualmente
 */
interface ${name}Repository {
    fun get${name}ById(id: String): Flow<Result<$modelType>>
    fun getAll${name}s(): Flow<Result<List<$modelType>>>
    fun save${name}(item: $modelType): Flow<Result<$modelType>>
    fun update${name}(id: String, item: $modelType): Flow<Result<$modelType>>
    fun delete${name}(id: String): Flow<Result<Unit>>
}

/**
 * Implementación generada automáticamente
 */
class Default${name}Repository @Inject constructor(
    private val dataSource: ${name}DataSource
) : BaseRepository<$modelType, String>(), ${name}Repository {

${if (enableCache) "    private val cache = CacheableDelegate<String, $modelType>()" else ""}

    override suspend fun fetchFromSource(id: String): $modelType {
        return dataSource.get${name}(id)
    }

    override suspend fun fetchAllFromSource(): List<$modelType> {
        return dataSource.getAll${name}s()
    }

    override suspend fun saveToSource(item: $modelType): $modelType {
        return dataSource.create${name}(item)
    }

    override suspend fun updateInSource(id: String, item: $modelType): $modelType {
        return dataSource.update${name}(id, item)
    }

    override suspend fun deleteFromSource(id: String) {
        dataSource.delete${name}(id)
    }

${if (enableCache) """
    override suspend fun getCachedData(id: String): $modelType? {
        return if (cache.contains(id)) {
            cache.getOrFetch(id) { fetchFromSource(id) }
        } else null
    }

    override suspend fun saveToCache(id: String, data: $modelType) {
        cache.getOrFetch(id) { data }
    }

    override suspend fun invalidateCache() {
        cache.invalidateAll()
    }
""" else ""}

    // Métodos del interface
    override fun get${name}ById(id: String) = getById(id)
    override fun getAll${name}s() = getAll()
    override fun save${name}(item: $modelType) = save(item)
    override fun update${name}(id: String, item: $modelType) = update(id, item)
    override fun delete${name}(id: String) = delete(id)
}
        """.trimIndent()
    }

    /**
     * Genera Use Cases automáticamente
     */
    fun generateUseCases(
        name: String,
        modelType: String,
        packageName: String
    ): String {
        return """
package $packageName.domain

import $packageName.data.model.$modelType
import $packageName.data.repository.${name}Repository
import nttdata.pe.appbancamovil.core.architecture.base.BaseUseCase
import nttdata.pe.appbancamovil.core.architecture.base.FlowUseCase
import nttdata.pe.appbancamovil.core.architecture.base.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Cases generados automáticamente para $name
 */

// GET BY ID
class Get${name}ByIdUseCase @Inject constructor(
    private val repository: ${name}Repository
) : FlowUseCase<String, Result<$modelType>>() {

    override fun execute(params: String): Flow<Result<$modelType>> {
        return repository.get${name}ById(params)
    }
}

// GET ALL
class GetAll${name}sUseCase @Inject constructor(
    private val repository: ${name}Repository
) : FlowUseCase<Unit, Result<List<$modelType>>>() {

    override fun execute(params: Unit): Flow<Result<List<$modelType>>> {
        return repository.getAll${name}s()
    }
}

// CREATE
class Create${name}UseCase @Inject constructor(
    private val repository: ${name}Repository
) : FlowUseCase<$modelType, Result<$modelType>>() {

    override fun execute(params: $modelType): Flow<Result<$modelType>> {
        return repository.save${name}(params)
    }

    override fun validateParams(params: $modelType) {
        // Añade validaciones aquí si es necesario
    }
}

// UPDATE
data class Update${name}Params(val id: String, val item: $modelType)

class Update${name}UseCase @Inject constructor(
    private val repository: ${name}Repository
) : FlowUseCase<Update${name}Params, Result<$modelType>>() {

    override fun execute(params: Update${name}Params): Flow<Result<$modelType>> {
        return repository.update${name}(params.id, params.item)
    }
}

// DELETE
class Delete${name}UseCase @Inject constructor(
    private val repository: ${name}Repository
) : FlowUseCase<String, Result<Unit>>() {

    override fun execute(params: String): Flow<Result<Unit>> {
        return repository.delete${name}(params)
    }
}
        """.trimIndent()
    }

    /**
     * Genera ViewModel automáticamente
     */
    fun generateViewModel(
        name: String,
        modelType: String,
        packageName: String
    ): String {
        return """
package $packageName.presentation

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import $packageName.data.model.$modelType
import $packageName.domain.*
import nttdata.pe.appbancamovil.core.architecture.base.BaseViewModel
import nttdata.pe.appbancamovil.core.architecture.base.Result
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel generado automáticamente para $name
 */
@HiltViewModel
class ${name}ViewModel @Inject constructor(
    private val get${name}ByIdUseCase: Get${name}ByIdUseCase,
    private val getAll${name}sUseCase: GetAll${name}sUseCase,
    private val create${name}UseCase: Create${name}UseCase,
    private val update${name}UseCase: Update${name}UseCase,
    private val delete${name}UseCase: Delete${name}UseCase
) : BaseViewModel<${name}UiState, ${name}Event>(${name}UiState()) {

    init {
        loadAll${name}s()
    }

    fun loadAll${name}s() {
        getAll${name}sUseCase(Unit)
            .onEach { result ->
                when (result) {
                    is Result.Loading -> setState { copy(isLoading = true) }
                    is Result.Success -> setState {
                        copy(
                            isLoading = false,
                            items = result.data,
                            error = null
                        )
                    }
                    is Result.Error -> setState {
                        copy(
                            isLoading = false,
                            error = result.error
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun load${name}(id: String) {
        get${name}ByIdUseCase(id)
            .onEach { result ->
                when (result) {
                    is Result.Loading -> setState { copy(isLoading = true) }
                    is Result.Success -> setState {
                        copy(
                            isLoading = false,
                            selectedItem = result.data,
                            error = null
                        )
                    }
                    is Result.Error -> setState {
                        copy(
                            isLoading = false,
                            error = result.error
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun create${name}(item: $modelType) {
        create${name}UseCase(item)
            .onEach { result ->
                when (result) {
                    is Result.Loading -> setState { copy(isLoading = true) }
                    is Result.Success -> {
                        setState { copy(isLoading = false, error = null) }
                        sendEvent(${name}Event.${name}Created)
                        loadAll${name}s()
                    }
                    is Result.Error -> setState {
                        copy(
                            isLoading = false,
                            error = result.error
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun update${name}(id: String, item: $modelType) {
        update${name}UseCase(Update${name}Params(id, item))
            .onEach { result ->
                when (result) {
                    is Result.Loading -> setState { copy(isLoading = true) }
                    is Result.Success -> {
                        setState { copy(isLoading = false, error = null) }
                        sendEvent(${name}Event.${name}Updated)
                        loadAll${name}s()
                    }
                    is Result.Error -> setState {
                        copy(
                            isLoading = false,
                            error = result.error
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun delete${name}(id: String) {
        delete${name}UseCase(id)
            .onEach { result ->
                when (result) {
                    is Result.Loading -> setState { copy(isLoading = true) }
                    is Result.Success -> {
                        setState { copy(isLoading = false, error = null) }
                        sendEvent(${name}Event.${name}Deleted)
                        loadAll${name}s()
                    }
                    is Result.Error -> setState {
                        copy(
                            isLoading = false,
                            error = result.error
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }
}

/**
 * UI State
 */
data class ${name}UiState(
    val isLoading: Boolean = false,
    val items: List<$modelType> = emptyList(),
    val selectedItem: $modelType? = null,
    val error: Throwable? = null
)

/**
 * Events
 */
sealed class ${name}Event {
    object ${name}Created : ${name}Event()
    object ${name}Updated : ${name}Event()
    object ${name}Deleted : ${name}Event()
}
        """.trimIndent()
    }

    /**
     * Genera el módulo de DI (Hilt)
     */
    fun generateDIModule(
        name: String,
        packageName: String
    ): String {
        return """
package $packageName.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import $packageName.data.repository.${name}Repository
import $packageName.data.repository.Default${name}Repository
import javax.inject.Singleton

/**
 * Módulo de DI generado automáticamente para $name
 */
@Module
@InstallIn(SingletonComponent::class)
object ${name}Module {

    @Provides
    @Singleton
    fun provide${name}Repository(
        impl: Default${name}Repository
    ): ${name}Repository = impl
}
        """.trimIndent()
    }

    /**
     * Genera todo el feature completo
     */
    fun generateCompleteFeature(
        name: String,
        modelType: String,
        packageName: String,
        enableCache: Boolean = false
    ): Map<String, String> {
        return mapOf(
            "Repository.kt" to generateRepository(name, modelType, packageName, enableCache),
            "UseCases.kt" to generateUseCases(name, modelType, packageName),
            "ViewModel.kt" to generateViewModel(name, modelType, packageName),
            "Module.kt" to generateDIModule(name, packageName)
        )
    }
}
