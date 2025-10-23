package nttdata.pe.appbancamovil.core.domain

import kotlinx.coroutines.Dispatchers
import nttdata.pe.appbancamovil.core.architecture.annotation.AutoUseCase
import nttdata.pe.appbancamovil.core.architecture.annotation.DispatcherType
import nttdata.pe.appbancamovil.core.architecture.annotation.Logged
import nttdata.pe.appbancamovil.core.architecture.annotation.ValidationRule
import nttdata.pe.appbancamovil.core.architecture.annotation.Validated
import nttdata.pe.appbancamovil.core.architecture.base.BaseUseCase
import nttdata.pe.appbancamovil.core.data.repository.AccountRepository
import nttdata.pe.appbancamovil.core.domain.entity.AccountData
import javax.inject.Inject

/**
 * UpdateAccountsUseCase con anotaciones aplicadas
 *
 * @AutoUseCase documenta configuración del Use Case
 * @Logged documenta logging automático
 * @Validated documenta validación de parámetros
 *
 * IMPLEMENTACIÓN ACTUAL: Usa BaseUseCase funcional
 * FUTURO CON KSP: Anotaciones generarán el código automáticamente
 */
@AutoUseCase(
    validateInput = true,
    dispatcher = DispatcherType.IO
)
class UpdateAccountsUseCase @Inject constructor(
    private val accountRepository: AccountRepository
) : BaseUseCase<String, List<AccountData>>(Dispatchers.IO) {

    @Logged
    override suspend fun execute(
        @Validated(rules = [ValidationRule.NOT_BLANK])
        params: String
    ): List<AccountData> {
        return accountRepository.updateAccount(params)
    }

    override fun validateParams(params: String) {
        require(params.isNotBlank()) { "User ID cannot be blank" }
    }
}