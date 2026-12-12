package com.cavetale.core.connect;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.bukkit.Bukkit;

/**
 * Cross-server storage for string keys and values.
 * Use plugin-specific key prefixes to avoid collisions.
 *
 * Synchronous operations may block and throw a runtime exception on failure.
 * Asynchronous operations perform storage I/O off the calling thread.
 * Their callbacks run once, on an unspecified thread, and may run inline
 * on immediate failure. Schedule Bukkit work on the appropriate server thread.
 */
public interface KeyValueStore {
    /**
     * Resolve the current provider through Bukkit's ServicesManager.
     * Providers register this interface under their own plugin.
     */
    static KeyValueStore get() {
        final KeyValueStore provider = Bukkit.getServicesManager().load(KeyValueStore.class);
        return provider != null ? provider : UnavailableKeyValueStore.INSTANCE;
    }

    /**
     * Return the value, or null if the key is absent or expired.
     */
    String get(String key);

    /**
     * Complete with the value (null for an absent or expired key) and no error,
     * or with a null value and the failure.
     */
    void getAsync(String key, BiConsumer<String, RuntimeException> callback);

    /**
     * Store a value without expiry, replacing any previous value and expiry.
     */
    default void set(final String key, final String value) {
        set(key, value, 0L);
    }

    /**
     * Store a value and its expiry together. Zero means no expiry.
     * Negative expiry values are invalid.
     */
    void set(String key, String value, long expirySeconds);

    default void setAsync(final String key, final String value, final Consumer<RuntimeException> callback) {
        setAsync(key, value, 0L, callback);
    }

    /**
     * Store a value using the same expiry rules as the synchronous operation.
     * Complete with null on success or the exception on failure.
     */
    void setAsync(String key, String value, long expirySeconds, Consumer<RuntimeException> callback);
}
