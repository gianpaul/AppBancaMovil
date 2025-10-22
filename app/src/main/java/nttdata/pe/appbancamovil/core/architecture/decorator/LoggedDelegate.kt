package nttdata.pe.appbancamovil.core.architecture.decorator

import android.util.Log
import kotlin.system.measureTimeMillis

/**
 * Decorator Pattern - Añade logging automático
 * ELIMINA logs manuales en todo el código
 */
class LoggedDelegate(
    private val tag: String,
    private val logParams: Boolean = true,
    private val logResult: Boolean = true,
    private val logTime: Boolean = true
) {

    suspend fun <T> execute(
        operation: String,
        params: Any? = null,
        block: suspend () -> T
    ): T {
        if (logParams && params != null) {
            Log.d(tag, "[$operation] Starting with params: $params")
        } else {
            Log.d(tag, "[$operation] Starting...")
        }

        var result: T
        val executionTime = measureTimeMillis {
            result = try {
                block()
            } catch (e: Exception) {
                Log.e(tag, "[$operation] Error: ${e.message}", e)
                throw e
            }
        }

        if (logResult) {
            Log.d(tag, "[$operation] Completed successfully. Result: $result")
        }

        if (logTime) {
            Log.d(tag, "[$operation] Execution time: ${executionTime}ms")
        }

        return result
    }
}

/**
 * Extension function para usar con cualquier suspend function
 * USO: val result = logged("operation", params) { doSomething() }
 */
suspend fun <T> logged(
    tag: String,
    operation: String,
    params: Any? = null,
    block: suspend () -> T
): T = LoggedDelegate(tag).execute(operation, params, block)
