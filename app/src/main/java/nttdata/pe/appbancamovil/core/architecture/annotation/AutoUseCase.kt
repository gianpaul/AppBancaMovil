package nttdata.pe.appbancamovil.core.architecture.annotation

/**
 * Genera automáticamente un Use Case con:
 * - Parámetros de entrada
 * - Tipo de retorno
 * - Manejo de errores
 * - Validaciones
 * - Threading (Coroutines/Dispatchers)
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class AutoUseCase(
    val validateInput: Boolean = true,
    val dispatcher: DispatcherType = DispatcherType.IO
)

enum class DispatcherType {
    IO, DEFAULT, MAIN
}
