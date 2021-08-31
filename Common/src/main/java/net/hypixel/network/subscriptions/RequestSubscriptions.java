package net.hypixel.network.subscriptions;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RequestSubscriptions {

    private class MethodHandleWrapper {
        public MethodHandle methodHandle;
    }

    //TODO use WeakReferences
    private final Map<Class<?>, Set<Object>> eventToObjects = new HashMap<>(); //Event class -> subscribed objects
    private final Map<Class<?>, Map<Class<?>, List<MethodHandleWrapper>>> mapped = new HashMap<>(); //Parsed class -> {event class -> handles for that event in that class}

    private final ReentrantLock lock = new ReentrantLock(true);

    private static RequestSubscriptions instance;

    public static RequestSubscriptions getInstance() {
        if (instance == null)
            instance = new RequestSubscriptions();
        return instance;
    }

    public RequestSubscriptions() {
        instance = this;
    }

    /**
     * Publishes the given request to all objects that have subscribed to the given request.
     *
     * @param request The request to publish.
     */
    public void publish(Object request) {
        Map<Object, List<MethodHandleWrapper>> toCall = new HashMap<>();
        lock.lock();
        try {
            Set<Object> objects = eventToObjects.get(request.getClass());
            if (objects == null) {
                return;
            }
            for (Object object : objects) {
                List<MethodHandleWrapper> handles = mapped.get(object.getClass()).get(request.getClass());
                toCall.put(object, handles);
            }
        } finally {
            lock.unlock();
        }
        toCall.forEach((object, handles) -> {
            for (MethodHandleWrapper handleWrapper : handles) {
                try {
                    handleWrapper.methodHandle.invoke(object, request);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        });
    }

    /**
     * Subscribes the given object to all requests.
     *
     * @param o The object to subscribe.
     */
    public void subscribe(Object o) {
        lock.lock();
        try {

            Class<?> clazz = o.getClass();
            if (!mapped.containsKey(clazz)) {
                try {
                    Map<Class<?>, List<MethodHandleWrapper>> parseResult = parse(clazz);
                    mapped.put(clazz, parseResult);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            Map<Class<?>, List<MethodHandleWrapper>> parsed = this.mapped.get(clazz);

            for (Class<?> aClass : parsed.keySet()) {
                eventToObjects.computeIfAbsent(aClass, k -> new HashSet<>());
                eventToObjects.get(aClass).add(o);
            }

        } finally {
            lock.unlock();
        }
    }

    /**
     * Unsubscribes the given object from all requests.
     *
     * @param o The object to unsubscribe.
     */
    public void unSubscribe(Object o) {
        lock.lock();
        try {
            if (!mapped.containsKey(o.getClass()))
                return;
            Map<Class<?>, List<MethodHandleWrapper>> parsed = this.mapped.get(o.getClass());
            for (Class<?> aClass : parsed.keySet()) {
                Set<Object> set = eventToObjects.get(aClass);
                if (set != null) set.remove(o);
            }
        } finally {
            lock.unlock();
        }
    }

    private Map<Class<?>, List<MethodHandleWrapper>> parse(Class<?> clazz) throws IllegalAccessException {
        Map<Class<?>, List<MethodHandleWrapper>> result = new ConcurrentHashMap<>();
        for (Method declaredMethod : clazz.getDeclaredMethods()) {
            if (!declaredMethod.isAnnotationPresent(RequestSubscription.class)) {
                continue;
            }

            MethodHandleWrapper wrapper = new MethodHandleWrapper();

            declaredMethod.setAccessible(true);

            wrapper.methodHandle = MethodHandles.lookup().unreflect(declaredMethod);

            Class<?> target = declaredMethod.getParameterTypes()[0];

            List<MethodHandleWrapper> existing = result.computeIfAbsent(target, k -> new ArrayList<>());
            existing.add(wrapper);
        }
        return result;
    }
}
