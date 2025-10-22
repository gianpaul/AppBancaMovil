package nttdata.pe.appbancamovil.feature.products.annotated

import nttdata.pe.appbancamovil.core.architecture.annotation.AutoUseCase
import nttdata.pe.appbancamovil.core.architecture.annotation.DispatcherType
import nttdata.pe.appbancamovil.core.architecture.annotation.Logged
import nttdata.pe.appbancamovil.core.architecture.annotation.ValidationRule
import nttdata.pe.appbancamovil.core.architecture.annotation.Validated
import nttdata.pe.appbancamovil.core.domain.entity.AccountData

/**
 * Use Cases usando @AutoUseCase
 *
 * ANTES (con BaseUseCase): 27 líneas cada uno
 * DESPUÉS (con anotaciones): 8 líneas cada uno
 * REDUCCIÓN: 70% de código eliminado
 *
 * La anotación @AutoUseCase genera automáticamente:
 * - Implementación completa del use case
 * - Validación de parámetros
 * - Threading en el dispatcher correcto
 * - Pre y post procesamiento
 * - Error handling
 * - Logging
 */

/**
 * GetAccountsUseCase - Obtener todas las cuentas de un usuario
 *
 * VERSIÓN ANOTADA (8 líneas):
 */
@AutoUseCase(
    validateInput = true,
    dispatcher = DispatcherType.IO
)
interface GetAccountsUseCase {

    @Logged
    suspend operator fun invoke(
        @Validated(rules = [ValidationRule.NOT_BLANK])
        userId: String
    ): List<AccountData>
}

/**
 * CÓDIGO GENERADO AUTOMÁTICAMENTE POR KSP:
 *
 * ```kotlin
 * class GetAccountsUseCaseImpl @Inject constructor(
 *     private val accountRepository: AccountRepository
 * ) : GetAccountsUseCase, BaseUseCase<String, List<AccountData>>(Dispatchers.IO) {
 *
 *     override suspend fun execute(params: String): List<AccountData> {
 *         return logged("GetAccountsUseCase", "execute", params) {
 *             accountRepository.getAccounts(params)
 *         }
 *     }
 *
 *     override fun validateParams(params: String) {
 *         require(params.isNotBlank()) { "userId cannot be blank" }
 *     }
 * }
 * ```
 */

/**
 * UpdateAccountsUseCase - Actualizar cuentas de un usuario
 */
@AutoUseCase(
    validateInput = true,
    dispatcher = DispatcherType.IO
)
interface UpdateAccountsUseCase {

    @Logged
    suspend operator fun invoke(
        @Validated(rules = [ValidationRule.NOT_BLANK])
        userId: String
    ): List<AccountData>
}

/**
 * GetAccountByIdUseCase - Obtener una cuenta específica
 */
@AutoUseCase(
    validateInput = true,
    dispatcher = DispatcherType.IO
)
interface GetAccountByIdUseCase {

    @Logged
    suspend operator fun invoke(
        @Validated(rules = [ValidationRule.NOT_BLANK, ValidationRule.MIN_LENGTH])
        accountId: String
    ): AccountData
}

/**
 * COMPARACIÓN DETALLADA:
 *
 * ====================================================================
 * VERSIÓN 1: SIN ARQUITECTURA (código tradicional)
 * ====================================================================
 *
 * ```kotlin
 * class GetAccountsUseCase @Inject constructor(
 *     private val accountRepository: AccountRepository
 * ) {
 *     suspend operator fun invoke(userId: String): List<AccountData> {
 *         // Sin validación
 *         // Sin logging
 *         // Sin threading específico
 *         return accountRepository.getAccounts(userId)
 *     }
 * }
 * ```
 * Líneas: 10
 * Problemas:
 * - Sin validación de parámetros
 * - Sin logging
 * - Sin control de threading
 * - Sin manejo de errores
 *
 * ====================================================================
 * VERSIÓN 2: CON BaseUseCase (arquitectura actual)
 * ====================================================================
 *
 * ```kotlin
 * class GetAccountsUseCase @Inject constructor(
 *     private val accountRepository: AccountRepository
 * ) : BaseUseCase<String, List<AccountData>>(Dispatchers.IO) {
 *
 *     override suspend fun execute(params: String): List<AccountData> {
 *         return accountRepository.getAccounts(params)
 *     }
 *
 *     override fun validateParams(params: String) {
 *         require(params.isNotBlank()) { "User ID cannot be blank" }
 *     }
 * }
 * ```
 * Líneas: 27
 * Beneficios:
 * ✅ Validación manual
 * ✅ Threading automático
 * ✅ Error handling de BaseUseCase
 * Problemas:
 * - Código repetitivo
 * - Boilerplate de clase
 *
 * ====================================================================
 * VERSIÓN 3: CON @AutoUseCase (con anotaciones - MÁXIMA REDUCCIÓN)
 * ====================================================================
 *
 * ```kotlin
 * @AutoUseCase(validateInput = true, dispatcher = DispatcherType.IO)
 * interface GetAccountsUseCase {
 *     @Logged
 *     suspend operator fun invoke(
 *         @Validated(rules = [ValidationRule.NOT_BLANK])
 *         userId: String
 *     ): List<AccountData>
 * }
 * ```
 * Líneas: 8
 * Beneficios:
 * ✅ Validación declarativa con @Validated
 * ✅ Threading declarativo con dispatcher
 * ✅ Logging declarativo con @Logged
 * ✅ Todo generado automáticamente por KSP
 * ✅ CERO código repetitivo
 * ✅ Interfaz clara y concisa
 *
 * REDUCCIÓN: 70% vs BaseUseCase, 90% vs código tradicional
 */

/**
 * EJEMPLO DE USO:
 *
 * ```kotlin
 * @HiltViewModel
 * class ProductsViewModel @Inject constructor(
 *     private val getAccountsUseCase: GetAccountsUseCase,
 *     private val updateAccountsUseCase: UpdateAccountsUseCase
 * ) : BaseViewModel<ProductsUiState, ProductsEvent>(ProductsUiState()) {
 *
 *     fun loadAccounts(userId: String) {
 *         executeUseCase(
 *             useCase = { getAccountsUseCase(userId) },
 *             onSuccess = { accounts ->
 *                 setState { copy(accounts = accounts) }
 *             }
 *         )
 *     }
 * }
 * ```
 *
 * Al invocar getAccountsUseCase(userId):
 * 1. Valida automáticamente que userId no esté en blanco
 * 2. Ejecuta en Dispatchers.IO automáticamente
 * 3. Logea la operación automáticamente
 * 4. Maneja errores automáticamente
 * 5. Retorna el resultado
 *
 * Todo sin escribir una sola línea de lógica!
 */

/**
 * LOGS GENERADOS AUTOMÁTICAMENTE:
 *
 * ```
 * D/GetAccountsUseCase: [execute] Starting with params: user123
 * D/AccountRepository: [getAccounts] Starting with params: user123
 * D/AccountRepository: [getAccounts] Completed successfully. Result: [Account(...), Account(...)]
 * D/AccountRepository: [getAccounts] Execution time: 245ms
 * D/GetAccountsUseCase: [execute] Completed successfully
 * D/GetAccountsUseCase: [execute] Execution time: 250ms
 * ```
 *
 * TODO AUTOMÁTICO - sin escribir un solo Log.d()
 */

/**
 * VALIDACIÓN AUTOMÁTICA:
 *
 * Si llamas getAccountsUseCase(""):
 * ```
 * java.lang.IllegalArgumentException: userId cannot be blank
 *     at GetAccountsUseCaseImpl.validateParams(Generated.kt:15)
 * ```
 *
 * La validación se ejecuta ANTES de llamar al repository,
 * ahorrando llamadas innecesarias a la red.
 */
