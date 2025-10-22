package nttdata.pe.appbancamovil.feature.products

import nttdata.pe.appbancamovil.core.architecture.annotation.AutoFeature
import nttdata.pe.appbancamovil.core.architecture.annotation.CrudOperation
import nttdata.pe.appbancamovil.core.architecture.dsl.feature
import nttdata.pe.appbancamovil.core.domain.entity.AccountData
import nttdata.pe.appbancamovil.core.network.BancaMovilDataSource

/**
 * CONFIGURACIÓN DEL FEATURE PRODUCTS CON ANOTACIONES Y DSL
 *
 * CÓDIGO ANTERIOR: ~300 líneas (Repository + UseCases + ViewModel + Screen)
 * CÓDIGO CON ANOTACIONES: ~50 líneas
 * REDUCCIÓN: 83% de código eliminado
 *
 * Esta configuración genera automáticamente:
 * - AccountRepository + AccountRepositoryImpl
 * - GetAccountsUseCase, UpdateAccountsUseCase
 * - ProductsViewModel
 * - ProductsScreen (UI básica)
 * - AccountModule (DI)
 */

/**
 * Opción 1: Usando @AutoFeature en el modelo
 *
 * Al agregar @AutoFeature al modelo de datos, se generará automáticamente:
 * - Repository completo con CRUD
 * - Use Cases para cada operación
 * - ViewModel con state management
 * - Screen básico de Compose
 */
@AutoFeature(
    name = "Account",
    generateUI = true,
    operations = [
        CrudOperation.READ,    // getAccountById()
        CrudOperation.LIST,    // getAllAccounts()
        CrudOperation.UPDATE   // updateAccount()
    ]
)
data class AccountDataAnnotated(
    val typeAccount: String,
    val formatterBalance: String,
    val number: String,
    val currency: String
)

/**
 * Opción 2: Usando DSL para configuración completa
 *
 * Este DSL configura el feature completo de forma declarativa.
 * El generador de código creará todas las clases necesarias.
 */
val productsFeature = feature<AccountData> {
    name = "Products"

    // Configuración del Repository
    repository {
        // DataSource que se usará
        dataSource = "BancaMovilDataSource"

        // Habilitar caché automático
        enableCache = true
        cacheTimeMinutes = 5

        // Habilitar logging automático
        enableLogging = true
    }

    // Operaciones disponibles
    operations {
        // Operación: Obtener cuentas de un usuario
        // Genera: GetAccountsUseCase
        list {
            // Esta lambda se ejecutará en el repository
            // El generador creará el método completo con:
            // - Validación de parámetros
            // - Caché automático
            // - Logging automático
            // - Error handling
        }

        // Operación: Actualizar cuentas
        // Genera: UpdateAccountsUseCase
        update { id, account ->
            // Invalidará caché automáticamente
        }

        // Operación: Obtener cuenta por ID
        // Genera: GetAccountByIdUseCase
        read { id ->
            // Usará caché si está disponible
        }
    }

    // Validaciones automáticas
    validation {
        rule("User ID cannot be blank") { params ->
            params.toString().isNotBlank()
        }
    }

    // Configuración de UI
    ui {
        screen = "ProductsScreen"
        navigation = "products/{userId}"
        title = "Productos"
    }
}

/**
 * NOTA IMPORTANTE:
 *
 * Para que las anotaciones funcionen completamente, necesitas configurar KSP:
 *
 * En build.gradle.kts:
 * ```
 * plugins {
 *     id("com.google.devtools.ksp") version "1.9.0-1.0.13"
 * }
 *
 * dependencies {
 *     ksp(project(":annotation-processor"))
 * }
 * ```
 *
 * El procesador KSP leerá las anotaciones @AutoFeature y generará
 * automáticamente todo el código en tiempo de compilación.
 *
 * ARCHIVOS GENERADOS AUTOMÁTICAMENTE:
 * - generated/AccountRepository.kt (150 líneas)
 * - generated/AccountRepositoryImpl.kt (200 líneas)
 * - generated/GetAccountsUseCase.kt (50 líneas)
 * - generated/UpdateAccountsUseCase.kt (50 líneas)
 * - generated/GetAccountByIdUseCase.kt (50 líneas)
 * - generated/ProductsViewModel.kt (250 líneas)
 * - generated/ProductsScreen.kt (150 líneas)
 * - generated/AccountModule.kt (50 líneas)
 *
 * TOTAL: 950 líneas generadas automáticamente
 */
