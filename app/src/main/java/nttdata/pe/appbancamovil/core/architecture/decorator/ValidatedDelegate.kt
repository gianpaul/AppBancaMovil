package nttdata.pe.appbancamovil.core.architecture.decorator

/**
 * Decorator Pattern - Añade validación automática
 * ELIMINA código de validación repetitivo
 */
class ValidatedDelegate {

    fun <T> validate(value: T, vararg validators: Validator<T>): ValidationResult {
        validators.forEach { validator ->
            val result = validator.validate(value)
            if (!result.isValid) {
                return result
            }
        }
        return ValidationResult.Success
    }

    suspend fun <T, R> validateAndExecute(
        value: T,
        vararg validators: Validator<T>,
        onError: (String) -> R,
        block: suspend (T) -> R
    ): R {
        val validationResult = validate(value, *validators)

        return if (validationResult.isValid) {
            block(value)
        } else {
            onError(validationResult.errorMessage ?: "Validation failed")
        }
    }
}

/**
 * Interface para validadores
 */
interface Validator<T> {
    fun validate(value: T): ValidationResult
}

/**
 * Resultado de validación
 */
sealed class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
) {
    object Success : ValidationResult(true)
    data class Error(val message: String) : ValidationResult(false, message)
}

/**
 * Validadores predefinidos
 */
object Validators {
    class NotNull<T> : Validator<T?> {
        override fun validate(value: T?): ValidationResult =
            if (value != null) ValidationResult.Success
            else ValidationResult.Error("Value cannot be null")
    }

    class NotEmpty : Validator<String?> {
        override fun validate(value: String?): ValidationResult =
            if (!value.isNullOrEmpty()) ValidationResult.Success
            else ValidationResult.Error("Value cannot be empty")
    }

    class NotBlank : Validator<String?> {
        override fun validate(value: String?): ValidationResult =
            if (!value.isNullOrBlank()) ValidationResult.Success
            else ValidationResult.Error("Value cannot be blank")
    }

    class Email : Validator<String> {
        override fun validate(value: String): ValidationResult {
            val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
            return if (emailRegex.matches(value)) ValidationResult.Success
            else ValidationResult.Error("Invalid email format")
        }
    }

    class MinLength(private val min: Int) : Validator<String> {
        override fun validate(value: String): ValidationResult =
            if (value.length >= min) ValidationResult.Success
            else ValidationResult.Error("Minimum length is $min characters")
    }

    class MaxLength(private val max: Int) : Validator<String> {
        override fun validate(value: String): ValidationResult =
            if (value.length <= max) ValidationResult.Success
            else ValidationResult.Error("Maximum length is $max characters")
    }

    class Positive : Validator<Number> {
        override fun validate(value: Number): ValidationResult =
            if (value.toDouble() > 0) ValidationResult.Success
            else ValidationResult.Error("Value must be positive")
    }

    class Range(private val min: Number, private val max: Number) : Validator<Number> {
        override fun validate(value: Number): ValidationResult {
            val v = value.toDouble()
            return if (v >= min.toDouble() && v <= max.toDouble()) ValidationResult.Success
            else ValidationResult.Error("Value must be between $min and $max")
        }
    }
}

/**
 * Extension functions para validación fluida
 */
fun <T> T.validate(vararg validators: Validator<T>): ValidationResult =
    ValidatedDelegate().validate(this, *validators)

suspend fun <T, R> T.validateAndExecute(
    vararg validators: Validator<T>,
    onError: (String) -> R,
    block: suspend (T) -> R
): R = ValidatedDelegate().validateAndExecute(this, *validators, onError = onError, block = block)
