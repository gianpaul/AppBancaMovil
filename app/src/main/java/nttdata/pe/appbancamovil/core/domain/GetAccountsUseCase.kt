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
 * GetAccountsUseCase con anotaciones aplicadas
 *
 * @AutoUseCase documenta que este es un Use Case con:
 * - validateInput = true: Valida parámetros antes de ejecutar
 * - dispatcher = IO: Ejecuta en Dispatchers.IO
 *
 * @Logged documenta que la ejecución debe ser logueada
 * @Validated documenta que el parámetro debe ser NOT_BLANK
 *
 * IMPLEMENTACIÓN ACTUAL: Usa BaseUseCase que ya implementa todo esto
 * FUTURO CON KSP: Las anotaciones generarán este código automáticamente
 */
@AutoUseCase(
    validateInput = true,
    dispatcher = DispatcherType.IO
)
class GetAccountsUseCase @Inject constructor(
    private val accountRepository: AccountRepository
) : BaseUseCase<String, List<AccountData>>(Dispatchers.IO) {

    @Logged
    override suspend fun execute(
        @Validated(rules = [ValidationRule.NOT_BLANK])
        params: String
    ): List<AccountData> {
        return accountRepository.getAccounts(params)
    }

    override fun validateParams(params: String) {
        // La validación NOT_BLANK está documentada en @Validated
        require(params.isNotBlank()) { "User ID cannot be blank" }
    }
}