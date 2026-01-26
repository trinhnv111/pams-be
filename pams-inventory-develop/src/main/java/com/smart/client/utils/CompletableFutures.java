package com.smart.client.utils;

import com.smart.client.exceptions.ApplicationException;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;

public class CompletableFutures {
    private static final CompletableFuture<Object> EMPTY_COMPLETED = CompletableFuture.completedFuture(null);

    @SuppressWarnings("unchecked")
    public static <T> CompletableFuture<T> completedFuture() {
        return (CompletableFuture<T>) EMPTY_COMPLETED;
    }

    @SuppressWarnings("unchecked")
    public static <T, U> CompletableFuture<U> handleCompose(CompletableFuture<T> future, BiFunction<? super T, Throwable, CompletableFuture<? extends U>> fn) {
        return (CompletableFuture<U>) future.handle(fn)
                .thenCompose(v -> v);
    }

    public static ApplicationException toCompletionException() {
        return new ApplicationException();
    }

    private CompletableFutures() {
        throw new UnsupportedOperationException();
    }
}
