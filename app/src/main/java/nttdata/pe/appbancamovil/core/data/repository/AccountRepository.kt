package nttdata.pe.appbancamovil.core.data.repository

import nttdata.pe.appbancamovil.core.architecture.annotation.AutoRepository
import nttdata.pe.appbancamovil.core.architecture.annotation.Cacheable
import nttdata.pe.appbancamovil.core.architecture.annotation.CacheStrategy
import nttdata.pe.appbancamovil.core.architecture.annotation.DataSourceType
import nttdata.pe.appbancamovil.core.architecture.annotation.Logged
import nttdata.pe.appbancamovil.core.architecture.annotation.LogLevel
import nttdata.pe.appbancamovil.core.domain.entity.AccountData

/**
 * AccountRepository anotado con @AutoRepository
 *
 * Las anotaciones documentan el comportamiento actual implementado
 * con CacheableDelegate y logged() en DefaultAccountRepository.
 *
 * Cuando se implemente KSP, estas anotaciones generarán automáticamente
 * la implementación que ahora está en DefaultAccountRepository.
 */
@AutoRepository(
    dataSourceType = DataSourceType.NETWORK,
    enableCache = true,
    cacheTimeMinutes = 5,
    enableLogging = true
)
interface AccountRepository {

    /**
     * Obtiene las cuentas de un usuario
     *
     * @Cacheable indica que este método debe cachear resultados por 5 minutos
     * @Logged indica que debe loguear la operación con tiempo de ejecución
     *
     * IMPLEMENTACIÓN ACTUAL: usa CacheableDelegate y logged() en DefaultAccountRepository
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
     * Actualiza las cuentas de un usuario
     *
     * @Cacheable con INVALIDATE_ON_WRITE indica que debe invalidar el caché
     * @Logged indica logging automático
     *
     * IMPLEMENTACIÓN ACTUAL: invalida caché manualmente y usa logged()
     */
    @Cacheable(
        key = "accounts:{userId}",
        strategy = CacheStrategy.INVALIDATE_ON_WRITE
    )
    @Logged(logLevel = LogLevel.DEBUG)
    suspend fun updateAccount(userId: String): List<AccountData>
}