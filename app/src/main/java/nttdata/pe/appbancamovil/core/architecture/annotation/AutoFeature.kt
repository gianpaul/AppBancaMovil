package nttdata.pe.appbancamovil.core.architecture.annotation

/**
 * Anotación que genera automáticamente toda la arquitectura de un feature:
 * - Repository (interfaz + implementación)
 * - Use Cases
 * - ViewModel
 * - Screen (Compose UI básica)
 * - DI Module
 *
 * REDUCE 99% DEL CÓDIGO - Solo defines el modelo y todo se genera automáticamente
 *
 * @param name Nombre del feature (ej: "Transfer", "Payment")
 * @param generateUI Si debe generar el Screen de Compose (default: true)
 * @param operations Lista de operaciones CRUD (default: todas)
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class AutoFeature(
    val name: String,
    val generateUI: Boolean = true,
    val operations: Array<CrudOperation> = [
        CrudOperation.CREATE,
        CrudOperation.READ,
        CrudOperation.UPDATE,
        CrudOperation.DELETE,
        CrudOperation.LIST
    ]
)

enum class CrudOperation {
    CREATE, READ, UPDATE, DELETE, LIST
}
