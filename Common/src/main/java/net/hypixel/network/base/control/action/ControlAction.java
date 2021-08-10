package net.hypixel.network.base.control.action;

import net.hypixel.network.base.connection.ConnResponse;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public interface ControlAction<T> {
    default T complete() {
        CompletableFuture<T> future = new CompletableFuture<>();
        queue(future::complete);
        return future.join();
    }

    default CompletableFuture<T> queue() {
        CompletableFuture<T> f = new CompletableFuture<>();
        queue(f::complete);
        return f;
    }

    void queue(Consumer<? super T> resultHandler);
}
