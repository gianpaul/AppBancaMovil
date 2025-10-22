package nttdata.pe.appbancamovil.core.architecture.annotation

/**
 * Decorador que añade logging automático
 * Logea: parámetros de entrada, resultado, tiempo de ejecución, errores
 */
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class Logged(
    val logLevel: LogLevel = LogLevel.DEBUG,
    val logParams: Boolean = true,
    val logResult: Boolean = true,
    val logExecutionTime: Boolean = true
)

enum class LogLevel {
    VERBOSE, DEBUG, INFO, WARN, ERROR
}
