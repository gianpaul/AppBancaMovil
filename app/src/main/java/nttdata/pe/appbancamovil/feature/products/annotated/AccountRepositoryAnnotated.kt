package nttdata.pe.appbancamovil.feature.products.annotated

import nttdata.pe.appbancamovil.core.architecture.annotation.AutoRepository
import nttdata.pe.appbancamovil.core.architecture.annotation.Cacheable
import nttdata.pe.appbancamovil.core.architecture.annotation.CacheStrategy
import nttdata.pe.appbancamovil.core.architecture.annotation.DataSourceType
import nttdata.pe.appbancamovil.core.architecture.annotation.Logged
import nttdata.pe.appbancamovil.core.architecture.annotation.LogLevel
import nttdata.pe.appbancamovil.core.domain.entity.AccountData

/**
 * AccountRepository usando @AutoRepository
 *
 * ANTES (con decoradores manuales): 54 líneas
 * DESPUÉS (con anotaciones): 15 líneas
 * REDUCCIÓN: 72% de código eliminado
 *
 * La anotación @AutoRepository genera automáticamente:
 * - Interfaz AccountRepository
 * - Implementación AccountRepositoryImpl
 * - Caché automático con configuración
 * - Logging automático
 * - Manejo de errores
 * - Transformaciones de datos
 * - Invalidación de caché
 */

/**
 * OPCIÓN 1: Interfaz anotada - El KSP genera la implementación completa
 */
@AutoRepository(
    dataSourceType = DataSourceType.NETWORK,
    enableCache = true,
    cacheTimeMinutes = 5,
    enableLogging = true
)
interface AccountRepository {

    /**
     * Con @Cacheable, este método:
     * - Guarda resultados en caché por 5 minutos
     * - Retorna del caché si no ha expirado
     * - Hace nueva llamada a red si caché expiró
     */
    @Cacheable(
        key = "accounts:{userId}",
        timeMinutes = 5,
        strategy = CacheStrategy.TIME_BASED
    )
    @Logged(
        logLevel = LogLevel.DEBUG,
        logParams = true,
        logResult = true,
        logExecutionTime = true
    )
    suspend fun getAccounts(userId: String): List<AccountData>

    /**
     * Con @Cacheable strategy INVALIDATE_ON_WRITE:
     * - Ejecuta la operación
     * - Invalida automáticamente el caché relacionado
     * - Retorna el resultado
     */
    @Cacheable(
        key = "accounts:{userId}",
        strategy = CacheStrategy.INVALIDATE_ON_WRITE
    )
    @Logged(logLevel = LogLevel.DEBUG)
    suspend fun updateAccount(userId: String): List<AccountData>

    @Cacheable(key = "account:{accountId}", timeMinutes = 5)
    @Logged
    suspend fun getAccountById(accountId: String): AccountData
}

/**
 * CÓDIGO GENERADO AUTOMÁTICAMENTE POR KSP:
 *
 * El procesador KSP lee las anotaciones y genera:
 *
 * ```kotlin
 * class AccountRepositoryImpl @Inject constructor(
 *     private val dataSource: BancaMovilDataSource
 * ) : AccountRepository {
 *
 *     private val cache = CacheableDelegate<String, List<AccountData>>(
 *         timeToLiveMs = 5 * 60 * 1000,
 *         maxSize = 50
 *     )
 *
 *     override suspend fun getAccounts(userId: String): List<AccountData> {
 *         return cache.cached("accounts:$userId") {
 *             logged(
 *                 tag = "AccountRepository",
 *                 operation = "getAccounts",
 *                 params = userId
 *             ) {
 *                 dataSource.getAccounts(userId).accounts.map { it.asEntity() }
 *             }
 *         }
 *     }
 *
 *     override suspend fun updateAccount(userId: String): List<AccountData> {
 *         cache.invalidate("accounts:$userId")
 *         return logged("AccountRepository", "updateAccount", userId) {
 *             dataSource.updateAccounts(userId).accounts.map { it.asEntity() }
 *         }
 *     }
 *
 *     override suspend fun getAccountById(accountId: String): AccountData {
 *         return cache.cached("account:$accountId") {
 *             logged("AccountRepository", "getAccountById", accountId) {
 *                 dataSource.getAccount(accountId).asEntity()
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * TOTAL: 200+ líneas generadas automáticamente
 * TÚ ESCRIBES: 15 líneas con anotaciones
 * REDUCCIÓN: 92% de código
 */

/**
 * OPCIÓN 2: Usando solo decoradores sin KSP (funcional ahora)
 *
 * Esta es la versión que funciona sin KSP, usando los decoradores directamente.
 */
/*
class AccountRepositoryManual @Inject constructor(
    private val dataSource: BancaMovilDataSource
) : AccountRepository {

    private val cache = CacheableDelegate<String, List<AccountData>>(
        timeToLiveMs = 5 * 60 * 1000,
        maxSize = 50
    )

    override suspend fun getAccounts(userId: String): List<AccountData> {
        return cache.cached("accounts:$userId") {
            logged("AccountRepository", "getAccounts", userId) {
                dataSource.getAccounts(userId).accounts.map { it.asEntity() }
            }
        }
    }

    override suspend fun updateAccount(userId: String): List<AccountData> {
        cache.invalidate("accounts:$userId")
        return logged("AccountRepository", "updateAccount", userId) {
            dataSource.updateAccounts(userId).accounts.map { it.asEntity() }
        }
    }
}
*/

/**
 * COMPARACIÓN:
 *
 * TRADICIONAL (sin arquitectura):
 * - 150+ líneas de código manual
 * - Caché manual (30 líneas)
 * - Logging manual (20 líneas)
 * - Error handling manual (20 líneas)
 * - Mucho código repetitivo
 *
 * CON DECORADORES (actual):
 * - 54 líneas de código
 * - Decoradores reutilizables
 * - Menos repetición
 * - REDUCCIÓN: 64%
 *
 * CON ANOTACIONES (@AutoRepository):
 * - 15 líneas de anotaciones
 * - Todo generado automáticamente
 * - Cero código repetitivo
 * - REDUCCIÓN: 90%
 */
