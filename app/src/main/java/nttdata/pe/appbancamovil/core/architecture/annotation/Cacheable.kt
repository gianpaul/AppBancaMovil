package nttdata.pe.appbancamovil.core.architecture.annotation

/**
 * Decorador que añade caché automático a cualquier función
 * REDUCE CÓDIGO: No necesitas escribir lógica de caché manualmente
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
annotation class Cacheable(
    val key: String = "",
    val timeMinutes: Int = 5,
    val strategy: CacheStrategy = CacheStrategy.TIME_BASED
)

enum class CacheStrategy {
    TIME_BASED,      // Expira después de X tiempo
    INVALIDATE_ON_WRITE,  // Se invalida cuando hay escritura
    ALWAYS_FRESH     // Siempre consulta pero guarda en background
}
