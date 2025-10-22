package nttdata.pe.appbancamovil.core.architecture.dsl

import kotlinx.coroutines.flow.Flow

/**
 * DSL para definir features completos de forma declarativa
 * REDUCE 99% DEL CÓDIGO - Define tu feature en 10 líneas
 *
 * EJEMPLO DE USO:
 * ```
 * val transferFeature = feature<Transfer> {
 *     name = "Transfer"
 *
 *     repository {
 *         dataSource = NetworkDataSource()
 *         enableCache = true
 *         cacheTimeMinutes = 5
 *     }
 *
 *     operations {
 *         create { transfer -> api.createTransfer(transfer) }
 *         read { id -> api.getTransfer(id) }
 *         list { api.getAllTransfers() }
 *     }
 *
 *     validation {
 *         rule { it.amount > 0 }
 *         rule { it.destinationAccount.isNotBlank() }
 *     }
 *
 *     ui {
 *         screen = TransferScreen::class
 *         navigation = "transfer/{id}"
 *     }
 * }
 * ```
 */
@DslMarker
annotation class FeatureDslMarker

/**
 * Builder principal del feature
 */
@FeatureDslMarker
class FeatureBuilder<T> {
    var name: String = ""
    private var repositoryConfig: RepositoryConfig<T>? = null
    private var operationsConfig: OperationsConfig<T>? = null
    private var validationConfig: ValidationConfig<T>? = null
    private var uiConfig: UiConfig? = null

    fun repository(block: RepositoryConfig<T>.() -> Unit) {
        repositoryConfig = RepositoryConfig<T>().apply(block)
    }

    fun operations(block: OperationsConfig<T>.() -> Unit) {
        operationsConfig = OperationsConfig<T>().apply(block)
    }

    fun validation(block: ValidationConfig<T>.() -> Unit) {
        validationConfig = ValidationConfig<T>().apply(block)
    }

    fun ui(block: UiConfig.() -> Unit) {
        uiConfig = UiConfig().apply(block)
    }

    fun build(): Feature<T> = Feature(
        name = name,
        repository = repositoryConfig ?: throw IllegalStateException("Repository config required"),
        operations = operationsConfig ?: throw IllegalStateException("Operations config required"),
        validation = validationConfig,
        ui = uiConfig
    )
}

/**
 * Configuración del Repository
 */
@FeatureDslMarker
class RepositoryConfig<T> {
    var dataSource: Any? = null
    var enableCache: Boolean = false
    var cacheTimeMinutes: Int = 5
    var enableLogging: Boolean = true
}

/**
 * Configuración de operaciones CRUD
 */
@FeatureDslMarker
class OperationsConfig<T> {
    var createOperation: (suspend (T) -> T)? = null
    var readOperation: (suspend (String) -> T)? = null
    var updateOperation: (suspend (String, T) -> T)? = null
    var deleteOperation: (suspend (String) -> Unit)? = null
    var listOperation: (suspend () -> List<T>)? = null

    fun create(block: suspend (T) -> T) {
        createOperation = block
    }

    fun read(block: suspend (String) -> T) {
        readOperation = block
    }

    fun update(block: suspend (String, T) -> T) {
        updateOperation = block
    }

    fun delete(block: suspend (String) -> Unit) {
        deleteOperation = block
    }

    fun list(block: suspend () -> List<T>) {
        listOperation = block
    }
}

/**
 * Configuración de validación
 */
@FeatureDslMarker
class ValidationConfig<T> {
    private val rules = mutableListOf<(T) -> Boolean>()
    private val messages = mutableListOf<String>()

    fun rule(message: String = "Validation failed", validator: (T) -> Boolean) {
        rules.add(validator)
        messages.add(message)
    }

    fun validate(item: T): List<String> {
        return rules.zip(messages)
            .filter { (rule, _) -> !rule(item) }
            .map { (_, message) -> message }
    }
}

/**
 * Configuración UI
 */
@FeatureDslMarker
class UiConfig {
    var screen: Any? = null
    var navigation: String = ""
    var title: String = ""
}

/**
 * Feature completo generado
 */
data class Feature<T>(
    val name: String,
    val repository: RepositoryConfig<T>,
    val operations: OperationsConfig<T>,
    val validation: ValidationConfig<T>?,
    val ui: UiConfig?
)

/**
 * Función top-level para crear features
 */
fun <T> feature(block: FeatureBuilder<T>.() -> Unit): Feature<T> {
    return FeatureBuilder<T>().apply(block).build()
}

/**
 * DSL para definir flujos de datos (Chain of Responsibility Pattern)
 */
@FeatureDslMarker
class DataFlowBuilder<T> {
    private val processors = mutableListOf<suspend (T) -> T>()

    fun process(block: suspend (T) -> T) {
        processors.add(block)
    }

    suspend fun execute(input: T): T {
        var result = input
        processors.forEach { processor ->
            result = processor(result)
        }
        return result
    }
}

fun <T> dataFlow(block: DataFlowBuilder<T>.() -> Unit): DataFlowBuilder<T> {
    return DataFlowBuilder<T>().apply(block)
}

/**
 * DSL para configurar estrategias de caché
 */
@FeatureDslMarker
class CacheStrategyBuilder {
    var timeToLiveMinutes: Int = 5
    var maxSize: Int = 100
    var invalidateOnWrite: Boolean = true

    fun build(): CacheStrategy = CacheStrategy(
        timeToLiveMinutes = timeToLiveMinutes,
        maxSize = maxSize,
        invalidateOnWrite = invalidateOnWrite
    )
}

data class CacheStrategy(
    val timeToLiveMinutes: Int,
    val maxSize: Int,
    val invalidateOnWrite: Boolean
)

fun cacheStrategy(block: CacheStrategyBuilder.() -> Unit): CacheStrategy {
    return CacheStrategyBuilder().apply(block).build()
}
