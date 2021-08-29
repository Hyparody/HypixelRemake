package net.hypixel.network.master.connection;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class MasterRequestSubscriptions {

    private class MethodHandleWrapper {
        public MethodHandle methodHandle;
        public Class<?> leftClass;
    }

    //TODO use WeakReferences
    private final Map<Class<?>, Set<Object>> eventToObjects = new HashMap<>(); //Event class -> subscribed objects
    private final Map<Class<?>, Map<Class<?>, List<MethodHandleWrapper>>> mapped = new HashMap<>(); //Parsed class -> {event class -> handles for that event in that class}

    private final ReentrantLock lock = new ReentrantLock(true);

    private static MasterRequestSubscriptions instance;

    public static MasterRequestSubscriptions getInstance() {
        if (instance == null)
            instance = new MasterRequestSubscriptions();
        return instance;
    }

    public MasterRequestSubscriptions() {
        instance = this;
    }

    public void publish(Object left, Object request) {
        Map<Object, List<MethodHandleWrapper>> toCall = new HashMap<>();
        lock.lock();
        try {
            Set<Object> objects = eventToObjects.get(request.getClass());
            if(objects == null) {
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
                    if(handleWrapper.leftClass.isAssignableFrom(left.getClass())) {
                        handleWrapper.methodHandle.invoke(object, left, request);
                    }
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

    public void unSubscribe(Object o) {
        lock.lock();
        try {
            if(!mapped.containsKey(o.getClass()))
                return;
            Map<Class<?>, List<MethodHandleWrapper>> parsed = this.mapped.get(o.getClass());
            for (Class<?> aClass : parsed.keySet()) {
                Set<Object> set = eventToObjects.get(aClass);
                if(set != null) set.remove(o);
            }
        } finally {
            lock.unlock();
        }
    }

    private Map<Class<?>, List<MethodHandleWrapper>> parse(Class<?> clazz) throws IllegalAccessException {
        Map<Class<?>, List<MethodHandleWrapper>> result = new ConcurrentHashMap<>();
        for (Method declaredMethod : clazz.getDeclaredMethods()) {
            if (!declaredMethod.isAnnotationPresent(MasterRequestSubscription.class)) {
                continue;
            }

            MethodHandleWrapper wrapper = new MethodHandleWrapper();

            declaredMethod.setAccessible(true);

            wrapper.methodHandle = MethodHandles.lookup().unreflect(declaredMethod);
            wrapper.leftClass = declaredMethod.getParameterTypes()[0];

            Class<?> target = declaredMethod.getParameterTypes()[1];

            List<MethodHandleWrapper> existing = result.computeIfAbsent(target, k -> new ArrayList<>());
            existing.add(wrapper);
        }
        return result;
    }
}
