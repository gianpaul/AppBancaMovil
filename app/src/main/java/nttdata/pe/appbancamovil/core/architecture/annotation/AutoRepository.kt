package nttdata.pe.appbancamovil.core.architecture.annotation

/**
 * Genera automáticamente:
 * - Interfaz del Repository
 * - Implementación con DataSource
 * - Manejo de errores
 * - Caché (si está habilitado)
 * - Logging (si está habilitado)
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class AutoRepository(
    val dataSourceType: DataSourceType = DataSourceType.NETWORK,
    val enableCache: Boolean = false,
    val cacheTimeMinutes: Int = 5,
    val enableLogging: Boolean = true
)

enum class DataSourceType {
    NETWORK, LOCAL, HYBRID
}
