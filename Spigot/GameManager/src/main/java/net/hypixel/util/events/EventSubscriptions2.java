package net.hypixel.util.events;

import org.bukkit.event.Listener;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class EventSubscriptions2 implements Listener {

    private static class ClassSchema {
        final ReverseObjectTree<Class<?>, Set<Method>> methods = new ReverseObjectTree<>();
        final Set<Class<?>> keys = new HashSet<>();
    }

    private static class Subscription {
        WeakReference<?> reference;
        final Set<Class<?>> subscribedClasses = new HashSet<>();
    }

    private final ReverseObjectTree<Class<?>, List<Subscription>> eventToObjects = new ReverseObjectTree<>();
    private final Map<Class<?>, ClassSchema> classSchema = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public void call(Object event) {
        Map<Method, Object> toCall;

        lock.lock();
        try {

            Class<?> eventClass = event.getClass();
            Class<?>[] eventClassKey = getSuperClasses(eventClass);

            List<List<Subscription>> objects_assembly_required = eventToObjects.get(eventClassKey);

            List<Subscription> objects = new ArrayList<>();

            for (List<Subscription> weakReferences : objects_assembly_required) {
                objects.addAll(weakReferences);
            }

            toCall = new HashMap<>(objects.size());

            objects.removeIf(o -> o.reference.get() == null); //Remove garbage-collected objects
            for (Subscription subscription : objects) {
                Object o = subscription.reference.get();
                if(o == null) //Might of been garbage collected within the last like 2 lines
                    continue;
                for (Class<?> subscribedClass : subscription.subscribedClasses) {
                    for (Set<Method> methods : classSchema.get(subscribedClass).methods.get(eventClassKey)) {
                        for (Method method : methods) {
                            toCall.put(method, o);
                        }
                    }
                }
            }
        } finally {
            lock.unlock();
        }

        for (Map.Entry<Method, Object> entry : toCall.entrySet()) {
            try {
                entry.getKey().setAccessible(true);
                entry.getKey().invoke(entry.getValue(), event);
            } catch (IllegalAccessException | InvocationTargetException e) {
                new RuntimeException("Error while handling event " + event.getClass().getSimpleName() + "!", e).printStackTrace();
            }
        }
    }

    public <T> void subscribe(T object, Class<? super T> clazz) {
        lock.lock();
        try {
            if(!classSchema.containsKey(clazz)) {
                map(clazz);
            }

            ClassSchema schema = classSchema.get(clazz);
            for (Class<?> key : schema.keys) {
                Class<?>[] treeKey = getSuperClasses(key);
                List<Subscription> subscribed = eventToObjects.getOrSetValue(treeKey, 0, new ArrayList<>());

                boolean contains = false;
                for (Subscription subscription : subscribed) {
                    Object r = subscription.reference.get();
                    if(r != null) {
                        if(Objects.equals(r, object)) {
                            subscription.subscribedClasses.add(clazz);
                            contains = true;
                            break;
                        }
                    }
                }

                Subscription subscription = new Subscription();
                subscription.reference = new WeakReference<>(object);
                subscription.subscribedClasses.add(clazz);

                if(!contains) subscribed.add(subscription);
            }
        } finally {
            lock.unlock();
        }
    }

    public void unSubscribe(Object o, Class<?> clazz) {
         lock.lock();
         try {
             ClassSchema schema = classSchema.get(clazz);
             if(schema == null)
                 return;

             for (Class<?> key : schema.keys) {
                 Class<?>[] treeKey = getSuperClasses(key);
                 eventToObjects.getOrSetValue(treeKey, 0, new ArrayList<>()).removeIf(s -> {
                     Object r = s.reference.get();
                     return r == null || Objects.equals(r, o);
                 });
             }
         } finally {
             lock.unlock();
         }
    }

    public void unSubscribe(Object o) { //TODO rename to unSubscribeAll
        lock.lock();
        try {
            for (Class<?> superClass : getSuperClasses(o.getClass())) {
                unSubscribe(superClass);
            }
        } finally {
            lock.unlock();
        }
    }

    private void map(Class<?> c) {
        ClassSchema schema = new ClassSchema();
        for (Method declaredMethod : c.getDeclaredMethods()) {
            if(declaredMethod.isAnnotationPresent(EventSubscription.class)) {
                Class<?> param = declaredMethod.getParameterTypes()[0];
                Class<?>[] paramKey = getSuperClasses(param);
                schema.methods.getOrSetValue(paramKey, 0, new HashSet<>()).add(declaredMethod);
                schema.keys.add(param);
            }
        }
        classSchema.put(c, schema);
    }

    private Class<?>[] getSuperClasses(Class<?> c) {
        List<Class<?>> l = new ArrayList<>();
        Class<?> next = c;
        while(next != null) {
            l.add(next);
            next = next.getSuperclass();
        }
        return l.toArray(new Class<?>[0]);
    }
}
