package net.hypixel.util;

import java.util.function.Consumer;
import java.util.function.Function;

public class FutureUtil {
    public static <T> Function<T, T> nonNull(String error) {
        return t -> {
            if (t == null) throw new RuntimeException(error);
            return t;
        };
    }

    public static Function<Throwable, Void> acceptError(Consumer<String> consumer) {
        return ex -> {
            consumer.accept(ex.getCause().getMessage());
            return null;
        };
    }
}
