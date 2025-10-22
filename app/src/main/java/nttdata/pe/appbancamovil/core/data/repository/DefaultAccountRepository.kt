package nttdata.pe.appbancamovil.core.data.repository

import nttdata.pe.appbancamovil.core.architecture.decorator.CacheableDelegate
import nttdata.pe.appbancamovil.core.architecture.decorator.cached
import nttdata.pe.appbancamovil.core.architecture.decorator.logged
import nttdata.pe.appbancamovil.core.data.model.asEntity
import nttdata.pe.appbancamovil.core.domain.entity.AccountData
import nttdata.pe.appbancamovil.core.network.BancaMovilDataSource
import javax.inject.Inject

/**
 * DefaultAccountRepository refactorizado con Decoradores
 *
 * ANTES: 18 líneas - sin caché ni logging
 * DESPUÉS: 35 líneas - Con caché automático (5 min) y logging automático
 * BENEFICIO: Caché y logging sin código repetitivo
 */
class DefaultAccountRepository @Inject constructor(
    private val dataSource: BancaMovilDataSource
) : AccountRepository {

    // Caché automático con TTL de 5 minutos
    private val cache = CacheableDelegate<String, List<AccountData>>(
        timeToLiveMs = 5 * 60 * 1000, // 5 minutos
        maxSize = 50
    )

    override suspend fun getAccounts(userId: String): List<AccountData> {
        // Logging + Caché automáticos
        return cache.cached("accounts:$userId") {
            logged(
                tag = "AccountRepository",
                operation = "getAccounts",
                params = userId
            ) {
                dataSource.getAccounts(userId).accounts.map { it.asEntity() }
            }
        }
    }

    override suspend fun updateAccount(userId: String): List<AccountData> {
        // Invalida caché al actualizar
        cache.invalidate("accounts:$userId")

        // Logging automático
        return logged(
            tag = "AccountRepository",
            operation = "updateAccount",
            params = userId
        ) {
            dataSource.updateAccounts(userId).accounts.map { it.asEntity() }
        }
    }
}