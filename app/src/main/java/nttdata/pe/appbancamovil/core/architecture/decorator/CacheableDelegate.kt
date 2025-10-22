package nttdata.pe.appbancamovil.core.architecture.decorator

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * Decorator Pattern - Añade caché automático a cualquier operación
 * ELIMINA código repetitivo de caché en toda la app
 */
class CacheableDelegate<K, V>(
    private val timeToLiveMs: Long = 5 * 60 * 1000, // 5 minutos por defecto
    private val maxSize: Int = 100
) {
    private val cache = ConcurrentHashMap<K, CacheEntry<V>>()
    private val mutex = Mutex()

    data class CacheEntry<V>(
        val value: V,
        val timestamp: Long = System.currentTimeMillis()
    ) {
        fun isExpired(ttl: Long): Boolean =
            System.currentTimeMillis() - timestamp > ttl
    }

    suspend fun getOrFetch(key: K, fetcher: suspend () -> V): V = mutex.withLock {
        val entry = cache[key]

        // Si existe y no ha expirado, retorna del caché
        if (entry != null && !entry.isExpired(timeToLiveMs)) {
            return entry.value
        }

        // Fetch nuevo valor
        val newValue = fetcher()

        // Limpia caché si está lleno
        if (cache.size >= maxSize) {
            cache.clear()
        }

        // Guarda en caché
        cache[key] = CacheEntry(newValue)

        newValue
    }

    fun invalidate(key: K) {
        cache.remove(key)
    }

    fun invalidateAll() {
        cache.clear()
    }

    fun contains(key: K): Boolean =
        cache[key]?.let { !it.isExpired(timeToLiveMs) } ?: false
}

/**
 * Extension function para usar con cualquier suspend function
 * USO: val result = cached("key") { expensiveOperation() }
 */
suspend fun <K, V> CacheableDelegate<K, V>.cached(
    key: K,
    block: suspend () -> V
): V = getOrFetch(key, block)
