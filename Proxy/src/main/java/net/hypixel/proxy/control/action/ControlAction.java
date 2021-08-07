package net.hypixel.proxy.control.action;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface ControlAction<T> {

    default T complete() {
        CompletableFuture<T> future = new CompletableFuture<>();
        queue(future::complete);
        return future.join();
    }

    default void queue() {
        queue(null);
    }

    void queue(Consumer<? super T> resultHandler);
}
