package net.hypixel.util;

import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Function;

public class FutureUtil {
    public static <T> Function<T, T> nonNull(String error) {
        return t -> {
            if (t == null) throw new RuntimeException(error);
            return t;
        };
    }
    public static <T> Function<T, T> assertThat(Function<T, Boolean> condition, String error) {
        return t -> {
            if (condition.apply(t)) throw new RuntimeException(error);
            return t;
        };
    }

    public static <T, U> Function<T, Pair<T, U>> applyKeep(Function<T, U> func) {
        return t -> new Pair<>(t, func.apply(t));
    }
    public static <T, U> Function<T, CompletionStage<Pair<T, U>>> composeKeep(Function<T, CompletionStage<U>> func) {
        return t -> func.apply(t).thenApply(u -> new Pair<>(t, u));
    }

    public static <T> Function<Throwable, T> acceptError(Consumer<String> consumer) {
        return ex -> {
            consumer.accept(ex.getCause().getMessage());
            return null;
        };
    }
}
