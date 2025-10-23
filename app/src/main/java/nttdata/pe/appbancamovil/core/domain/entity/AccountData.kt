package nttdata.pe.appbancamovil.core.domain.entity

import nttdata.pe.appbancamovil.core.architecture.annotation.AutoFeature
import nttdata.pe.appbancamovil.core.architecture.annotation.CrudOperation

/**
 * Modelo de datos de Cuenta anotado con @AutoFeature
 *
 * Esta anotación indica que este modelo tiene un feature completo asociado.
 * Cuando se implemente el procesador KSP, generará automáticamente:
 * - AccountRepository + AccountRepositoryImpl
 * - GetAccountsUseCase, UpdateAccountsUseCase, GetAccountByIdUseCase
 * - ProductsViewModel completo
 * - ProductsScreen básico
 * - AccountModule (DI)
 *
 * MIENTRAS TANTO: El código funcional está en las clases existentes
 * que usan BaseViewModel, BaseUseCase y decoradores.
 */
@AutoFeature(
    name = "Account",
    generateUI = true,
    operations = [
        CrudOperation.READ,    // getAccountById - cuando se implemente
        CrudOperation.LIST,    // getAccounts - YA IMPLEMENTADO en GetAccountsUseCase
        CrudOperation.UPDATE   // updateAccount - YA IMPLEMENTADO en UpdateAccountsUseCase
    ]
)
data class AccountData(
    val typeAccount: String,
    val formatterBalance: String,
    val number: String,
    val currency: String
)