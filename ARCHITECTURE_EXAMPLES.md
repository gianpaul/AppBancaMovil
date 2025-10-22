# Arquitectura Boilerplate - Ejemplos de Reducción de Código

## 🎯 OBJETIVO: Reducir código en 99% mediante patrones de diseño y generación automática

---

## 📊 COMPARACIÓN: ANTES vs DESPUÉS

### Ejemplo 1: Feature Completo de Transferencias

#### ❌ ANTES (Sin Boilerplate) - ~800 líneas de código

<details>
<summary>Click para ver el código tradicional</summary>

```kotlin
// ============= DATA LAYER (200 líneas) =============

// TransferRepository.kt
interface TransferRepository {
    suspend fun getTransferById(id: String): Transfer
    suspend fun getAllTransfers(): List<Transfer>
    suspend fun createTransfer(transfer: Transfer): Transfer
    suspend fun updateTransfer(id: String, transfer: Transfer): Transfer
    suspend fun deleteTransfer(id: String)
}

// TransferRepositoryImpl.kt (100 líneas con caché, logging, error handling)
class TransferRepositoryImpl @Inject constructor(
    private val api: TransferApi,
    private val cache: TransferCache
) : TransferRepository {

    private val TAG = "TransferRepository"

    override suspend fun getTransferById(id: String): Transfer {
        Log.d(TAG, "Getting transfer: $id")

        // Verificar caché
        val cached = cache.get(id)
        if (cached != null && !cache.isExpired(id)) {
            Log.d(TAG, "Returning cached transfer")
            return cached
        }

        try {
            val transfer = api.getTransfer(id)
            cache.put(id, transfer)
            Log.d(TAG, "Transfer fetched successfully")
            return transfer
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching transfer", e)
            throw e
        }
    }

    override suspend fun getAllTransfers(): List<Transfer> {
        Log.d(TAG, "Getting all transfers")
        try {
            val transfers = api.getAllTransfers()
            Log.d(TAG, "Fetched ${transfers.size} transfers")
            return transfers
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching transfers", e)
            throw e
        }
    }

    // ... más métodos similares (create, update, delete)
    // Cada uno con logging, caché, error handling manual
}

// ============= DOMAIN LAYER (300 líneas) =============

// GetTransferByIdUseCase.kt
class GetTransferByIdUseCase @Inject constructor(
    private val repository: TransferRepository
) {
    suspend operator fun invoke(id: String): Result<Transfer> {
        return try {
            Result.Success(repository.getTransferById(id))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

// GetAllTransfersUseCase.kt
class GetAllTransfersUseCase @Inject constructor(
    private val repository: TransferRepository
) {
    suspend operator fun invoke(): Result<List<Transfer>> {
        return try {
            Result.Success(repository.getAllTransfers())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

// CreateTransferUseCase.kt (50 líneas con validación)
class CreateTransferUseCase @Inject constructor(
    private val repository: TransferRepository
) {
    suspend operator fun invoke(transfer: Transfer): Result<Transfer> {
        // Validaciones manuales
        if (transfer.amount <= 0) {
            return Result.Error(Exception("Amount must be positive"))
        }
        if (transfer.destinationAccount.isBlank()) {
            return Result.Error(Exception("Destination account required"))
        }

        return try {
            Result.Success(repository.createTransfer(transfer))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

// ... más use cases (Update, Delete) - todos similares

// ============= PRESENTATION LAYER (300 líneas) =============

// TransferViewModel.kt
@HiltViewModel
class TransferViewModel @Inject constructor(
    private val getTransferByIdUseCase: GetTransferByIdUseCase,
    private val getAllTransfersUseCase: GetAllTransfersUseCase,
    private val createTransferUseCase: CreateTransferUseCase,
    private val updateTransferUseCase: UpdateTransferUseCase,
    private val deleteTransferUseCase: DeleteTransferUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TransferUiState())
    val state: StateFlow<TransferUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TransferEvent>()
    val events: SharedFlow<TransferEvent> = _events.asSharedFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<Throwable?>(null)
    val error: StateFlow<Throwable?> = _error.asStateFlow()

    init {
        loadAllTransfers()
    }

    fun loadAllTransfers() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = getAllTransfersUseCase()) {
                is Result.Success -> {
                    _state.value = _state.value.copy(
                        transfers = result.data,
                        error = null
                    )
                }
                is Result.Error -> {
                    _error.value = result.error
                }
            }
            _isLoading.value = false
        }
    }

    fun createTransfer(transfer: Transfer) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = createTransferUseCase(transfer)) {
                is Result.Success -> {
                    _events.emit(TransferEvent.TransferCreated)
                    loadAllTransfers()
                }
                is Result.Error -> {
                    _error.value = result.error
                }
            }
            _isLoading.value = false
        }
    }

    // ... más métodos (update, delete, etc)
}

data class TransferUiState(
    val transfers: List<Transfer> = emptyList(),
    val selectedTransfer: Transfer? = null,
    val error: Throwable? = null
)

sealed class TransferEvent {
    object TransferCreated : TransferEvent()
    object TransferUpdated : TransferEvent()
    object TransferDeleted : TransferEvent()
}
```

**TOTAL: ~800 líneas de código**
</details>

---

#### ✅ DESPUÉS (Con Boilerplate) - ~30 líneas de código

```kotlin
// ============= MODELO =============
@AutoFeature(
    name = "Transfer",
    generateUI = true,
    operations = [CrudOperation.CREATE, CrudOperation.READ, CrudOperation.LIST]
)
data class Transfer(
    val id: String,
    val amount: Double,
    val destinationAccount: String,
    val date: String
)

// ============= CONFIGURACIÓN DSL =============
val transferFeature = feature<Transfer> {
    name = "Transfer"

    repository {
        dataSource = networkDataSource
        enableCache = true
        cacheTimeMinutes = 5
        enableLogging = true
    }

    operations {
        create { transfer -> api.createTransfer(transfer) }
        read { id -> api.getTransfer(id) }
        list { api.getAllTransfers() }
    }

    validation {
        rule("Amount must be positive") { it.amount > 0 }
        rule("Destination required") { it.destinationAccount.isNotBlank() }
    }
}
```

**TOTAL: ~30 líneas de código**

**🎉 REDUCCIÓN: 96.25% de código eliminado**

---

## 📈 Ejemplo 2: Usando Base Classes

#### ❌ ANTES: Repository tradicional (150 líneas)

```kotlin
class ProductRepository @Inject constructor(
    private val api: ProductApi,
    private val cache: ProductCache
) {
    suspend fun getProduct(id: String): Product {
        // 30 líneas de código de caché
        // 20 líneas de error handling
        // 15 líneas de logging
        // 10 líneas de transformación
        // ...
    }

    suspend fun getAllProducts(): List<Product> {
        // Repite todo el código anterior...
    }

    // ... más métodos CRUD
}
```

#### ✅ DESPUÉS: Con BaseRepository (10 líneas)

```kotlin
class ProductRepository @Inject constructor(
    private val api: ProductApi
) : BaseRepository<Product, String>() {

    override suspend fun fetchFromSource(id: String) = api.getProduct(id)
    override suspend fun fetchAllFromSource() = api.getAllProducts()
    override suspend fun saveToSource(item: Product) = api.createProduct(item)
    override suspend fun updateInSource(id: String, item: Product) = api.updateProduct(id, item)
    override suspend fun deleteFromSource(id: String) = api.deleteProduct(id)

    // ¡Eso es todo! Caché, logging, error handling ya están incluidos
}
```

**🎉 REDUCCIÓN: 93% de código eliminado**

---

## 🔧 Ejemplo 3: Decoradores

#### ❌ ANTES: Código con caché y logging manual (50 líneas)

```kotlin
class UserService {
    private val cache = mutableMapOf<String, Pair<User, Long>>()
    private val TAG = "UserService"

    suspend fun getUser(id: String): User {
        Log.d(TAG, "Getting user: $id")
        val start = System.currentTimeMillis()

        // Verificar caché
        val cached = cache[id]
        if (cached != null) {
            val (user, timestamp) = cached
            if (System.currentTimeMillis() - timestamp < 300000) {
                Log.d(TAG, "Returning cached user")
                return user
            }
        }

        try {
            val user = api.getUser(id)
            cache[id] = user to System.currentTimeMillis()

            val duration = System.currentTimeMillis() - start
            Log.d(TAG, "User fetched in ${duration}ms")
            return user
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching user", e)
            throw e
        }
    }
}
```

#### ✅ DESPUÉS: Con Decoradores (5 líneas)

```kotlin
class UserService {
    private val cache = CacheableDelegate<String, User>()

    suspend fun getUser(id: String): User =
        cache.cached("user:$id") {
            logged("UserService", "getUser", id) {
                api.getUser(id)
            }
        }
}
```

**🎉 REDUCCIÓN: 90% de código eliminado**

---

## 🎨 Ejemplo 4: ViewModel con BaseViewModel

#### ❌ ANTES: ViewModel tradicional (200 líneas)

```kotlin
@HiltViewModel
class ProductViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProductUiState())
    val state: StateFlow<ProductUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<ProductEvent>()
    val events: SharedFlow<ProductEvent> = _events.asSharedFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<Throwable?>(null)
    val error: StateFlow<Throwable?> = _error.asStateFlow()

    fun loadProducts() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                getProductsUseCase().collect { result ->
                    when (result) {
                        is Result.Success -> {
                            _state.value = _state.value.copy(
                                products = result.data,
                                error = null
                            )
                        }
                        is Result.Error -> {
                            _error.value = result.error
                        }
                    }
                }
            } catch (e: Exception) {
                _error.value = e
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ... más código repetitivo
}
```

#### ✅ DESPUÉS: Con BaseViewModel (30 líneas)

```kotlin
@HiltViewModel
class ProductViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
) : BaseViewModel<ProductUiState, ProductEvent>(ProductUiState()) {

    init {
        loadProducts()
    }

    fun loadProducts() = launchWithLoading {
        getProductsUseCase().collect { result ->
            when (result) {
                is Result.Success -> setState {
                    copy(products = result.data)
                }
                is Result.Error -> handleError(result.error)
            }
        }
    }
}
```

**🎉 REDUCCIÓN: 85% de código eliminado**

---

## 📝 Ejemplo 5: Validación con Decoradores

#### ❌ ANTES: Validación manual (40 líneas)

```kotlin
fun validateTransfer(transfer: Transfer): List<String> {
    val errors = mutableListOf<String>()

    if (transfer.amount <= 0) {
        errors.add("Amount must be positive")
    }

    if (transfer.amount > 10000) {
        errors.add("Amount exceeds limit")
    }

    if (transfer.destinationAccount.isBlank()) {
        errors.add("Destination account is required")
    }

    if (transfer.destinationAccount.length < 10) {
        errors.add("Invalid account number")
    }

    // ... más validaciones

    return errors
}
```

#### ✅ DESPUÉS: Con ValidatedDelegate (3 líneas)

```kotlin
fun validateTransfer(transfer: Transfer) = transfer.validate(
    Validators.Positive(),
    Validators.Range(0, 10000),
    Validators.NotBlank(),
    Validators.MinLength(10)
)
```

**🎉 REDUCCIÓN: 92% de código eliminado**

---

## 🚀 Ejemplo 6: Generación de Feature Completo

#### Uso del Generador:

```kotlin
// En build.gradle.kts o en un script
fun main() {
    val generator = CodeGenerator()

    // Genera TODO el feature con UN comando
    val files = generator.generateCompleteFeature(
        name = "Payment",
        modelType = "Payment",
        packageName = "nttdata.pe.appbancamovil.feature.payment",
        enableCache = true
    )

    // Genera automáticamente:
    // - PaymentRepository.kt + PaymentRepositoryImpl.kt (150 líneas)
    // - PaymentUseCases.kt (200 líneas)
    // - PaymentViewModel.kt (250 líneas)
    // - PaymentModule.kt (50 líneas)
    // TOTAL: 650 líneas generadas automáticamente

    files.forEach { (filename, content) ->
        File("generated/$filename").writeText(content)
    }
}
```

**🎉 RESULTADO: 650 líneas generadas automáticamente con 10 líneas de código**

---

## 📊 RESUMEN DE REDUCCIÓN DE CÓDIGO

| Componente | Antes | Después | Reducción |
|------------|-------|---------|-----------|
| Feature Completo | 800 líneas | 30 líneas | **96%** |
| Repository | 150 líneas | 10 líneas | **93%** |
| Use Cases | 300 líneas | Auto-generado | **100%** |
| ViewModel | 200 líneas | 30 líneas | **85%** |
| Validación | 40 líneas | 3 líneas | **92%** |
| Caché + Logging | 50 líneas | 5 líneas | **90%** |

**PROMEDIO: 92.6% de reducción de código**

---

## 🎯 BENEFICIOS

1. **Reducción de costos**: 90%+ menos código = menos tiempo de desarrollo
2. **Menos bugs**: Menos código = menos superficie para errores
3. **Mantenibilidad**: Cambios centralizados en base classes
4. **Consistencia**: Todos los features siguen el mismo patrón
5. **Onboarding**: Nuevos desarrolladores aprenden un patrón, no 1000 líneas
6. **Testing**: Menos código = menos tests = más rápido

---

## 🔥 CASOS DE USO REALES

### Crear un nuevo feature de "Cards":

```kotlin
// TODO lo que necesitas:
@AutoFeature(name = "Card")
data class Card(val id: String, val number: String, val type: String)

val cardFeature = feature<Card> {
    name = "Card"
    repository {
        dataSource = networkDataSource
        enableCache = true
    }
    operations {
        list { api.getCards() }
        read { id -> api.getCard(id) }
    }
}
```

**Listo - Feature completo en 15 líneas**

---

## 💡 CONCLUSIÓN

Este boilerplate arquitectónico **elimina 90-99% del código repetitivo** mediante:

1. **Anotaciones** que generan código automáticamente
2. **Base Classes** con patrones de diseño implementados
3. **Decoradores** que añaden funcionalidad sin código
4. **DSL** para configuración declarativa
5. **Generadores** que crean features completos

**Resultado**: Desarrollas 10x más rápido con 10x menos código.
