package net.hypixel.network.subscriptions;

import net.hypixel.network.util.ObjectSubscriptions;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RequestSubscriptions extends ObjectSubscriptions<RequestSubscription> {
    private static RequestSubscriptions instance;

    public static RequestSubscriptions getInstance() {
        if (instance == null)
            instance = new RequestSubscriptions();
        return instance;
    }

    public RequestSubscriptions() {
        super(RequestSubscription.class);
        instance = this;
    }

    /**
     * Unsubscribes the given object from all requests.
     *
     * @param o The object to unsubscribe.
     */
    public void unSubscribe(Object o) {
        unSubscribeAll(o);
    }
}
