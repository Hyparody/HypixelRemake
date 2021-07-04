package net.hypixel.network.master.connection;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RequestSubscriptions {

    private final Map<Class<?>, Set<Object>> eventToObjects = new HashMap<>(); //Event class -> subscribed objects
    private final Map<Class<?>, Map<Class<?>, List<MethodHandle>>> mapped = new HashMap<>(); //Parsed class -> {event class -> handles for that event in that class}

    private final ReentrantLock lock = new ReentrantLock(true);

    private static RequestSubscriptions instance;

    public static RequestSubscriptions getInstance() {
        return instance;
    }

    public RequestSubscriptions() {
        instance = this;
    }

    public void call(Object instance, Object request) {
        Map<Object, List<MethodHandle>> toCall = new HashMap<>();
        lock.lock();
        try {
            Set<Object> objects = eventToObjects.get(request.getClass());
            for (Object object : objects) {
                List<MethodHandle> handles = mapped.get(object.getClass()).get(request.getClass());
                toCall.put(object, handles);
            }
        } finally {
            lock.unlock();
        }
        toCall.forEach((object, handles) -> {
            for (MethodHandle handle : handles) {
                try {
                    handle.invoke(object, instance, request);
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
        });
    }

    public void subscribe(Object o) {
        lock.lock();
        try {

            Class<?> clazz = o.getClass();
            if (!mapped.containsKey(clazz)) {
                try {
                    Map<Class<?>, List<MethodHandle>> parseResult = parse(clazz);
                    mapped.put(clazz, parseResult);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }

            Map<Class<?>, List<MethodHandle>> parsed = this.mapped.get(clazz);

            for (Class<?> aClass : parsed.keySet()) {
                eventToObjects.computeIfAbsent(aClass, k -> new HashSet<>());
                eventToObjects.get(aClass).add(o);
            }

        } finally {
            lock.unlock();
        }
    }

    public void unSubscribe(Object o) {
        lock.lock();
        try {
            if(!mapped.containsKey(o.getClass()))
                return;
            Map<Class<?>, List<MethodHandle>> parsed = this.mapped.get(o.getClass());
            for (Class<?> aClass : parsed.keySet()) {
                Set<Object> set = eventToObjects.get(aClass);
                if(set != null) set.remove(o);
            }
        } finally {
            lock.unlock();
        }
    }

    private Map<Class<?>, List<MethodHandle>> parse(Class<?> clazz) throws IllegalAccessException {
        Map<Class<?>, List<MethodHandle>> result = new ConcurrentHashMap<>();
        for (Method declaredMethod : clazz.getDeclaredMethods()) {
            if (!declaredMethod.isAnnotationPresent(RequestSubscription.class)) {
                continue;
            }

            declaredMethod.setAccessible(true);
            MethodHandle handle = MethodHandles.lookup().unreflect(declaredMethod);

            Class<?> target = declaredMethod.getParameterTypes()[1];

            List<MethodHandle> existing = result.computeIfAbsent(target, k -> new ArrayList<>());
            existing.add(handle);
        }
        return result;
    }
}
