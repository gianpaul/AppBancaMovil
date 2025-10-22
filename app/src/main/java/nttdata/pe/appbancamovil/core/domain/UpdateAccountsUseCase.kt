package nttdata.pe.appbancamovil.core.domain

import kotlinx.coroutines.Dispatchers
import nttdata.pe.appbancamovil.core.architecture.base.BaseUseCase
import nttdata.pe.appbancamovil.core.data.repository.AccountRepository
import nttdata.pe.appbancamovil.core.domain.entity.AccountData
import javax.inject.Inject

/**
 * UpdateAccountsUseCase refactorizado con BaseUseCase
 *
 * ANTES: 10 líneas - lógica simple sin validación
 * DESPUÉS: 20 líneas - Con validación, threading, y error handling automático
 * BENEFICIO: Validación y threading gestionados automáticamente
 */
class UpdateAccountsUseCase @Inject constructor(
    private val accountRepository: AccountRepository
) : BaseUseCase<String, List<AccountData>>(Dispatchers.IO) {

    override suspend fun execute(params: String): List<AccountData> {
        return accountRepository.updateAccount(params)
    }

    override fun validateParams(params: String) {
        require(params.isNotBlank()) { "User ID cannot be blank" }
    }
}