package com.cavetale.core.connect;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class UnavailableKeyValueStore implements KeyValueStore {
    static final KeyValueStore INSTANCE = new UnavailableKeyValueStore();

    private UnavailableKeyValueStore() { }

    @Override
    public String get(final String key) {
        throw unavailable();
    }

    @Override
    public void getAsync(final String key, final BiConsumer<String, RuntimeException> callback) {
        callback.accept(null, unavailable());
    }

    @Override
    public void set(final String key, final String value, final long expirySeconds) {
        throw unavailable();
    }

    @Override
    public void setAsync(final String key, final String value, final long expirySeconds, final Consumer<RuntimeException> callback) {
        callback.accept(unavailable());
    }

    private static IllegalStateException unavailable() {
        return new IllegalStateException("No KeyValueStore provider is registered");
    }
}
