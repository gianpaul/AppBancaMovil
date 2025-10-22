package nttdata.pe.appbancamovil.core.architecture.annotation

/**
 * Decorador que añade validación automática a parámetros
 * REDUCE CÓDIGO: No escribes validaciones manualmente
 */
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
@Retention(AnnotationRetention.SOURCE)
annotation class Validated(
    val rules: Array<ValidationRule> = []
)

enum class ValidationRule {
    NOT_NULL,
    NOT_EMPTY,
    NOT_BLANK,
    EMAIL,
    PHONE,
    MIN_LENGTH,
    MAX_LENGTH,
    NUMERIC,
    POSITIVE,
    CUSTOM
}
