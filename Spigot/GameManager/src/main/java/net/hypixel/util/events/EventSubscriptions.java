package net.hypixel.util.events;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.hypixel.util.collections.LockingList;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

import java.lang.invoke.MethodHandles;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class EventSubscriptions implements Listener {

    @Getter
    private class RegisteredSubscription2 {
        private WeakReference<Object> weakObject;
        private List<MethodCaller> callers = new ArrayList<>();
        private List<Class<?>> classes = new ArrayList<>();

        RegisteredSubscription2(Object object) {
            this.weakObject = new WeakReference<>(object);
        }

        private boolean isValid() {
            return weakObject.get() != null;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this)
                return true;
            if (o instanceof RegisteredSubscription2) {
                Object other = ((RegisteredSubscription2) o).weakObject.get();
                Object our = this.weakObject.get();
                return Objects.equals(other, our) && ((RegisteredSubscription2) o).getClasses().containsAll(this.getClasses());
            }
            return false;
        }
    }

    @AllArgsConstructor
    @Getter
    private class MethodCaller {
        private BiConsumer<Object, Object> action;
        private EventPriority priority;
    }

    public static EventSubscriptions instance;

    private final Plugin plugin;

    private final LockingList<RegisteredSubscription2> subscriptions = new LockingList<>();

    private final RegisteredListener registeredListenerLowest;
    private final RegisteredListener registeredListenerLow;
    private final RegisteredListener registeredListenerNormal;
    private final RegisteredListener registeredListenerHigh;
    private final RegisteredListener registeredListenerHighest;
    private final RegisteredListener registeredListenerMonitor;

    public EventSubscriptions(Plugin plugin) {
        instance = this;
        this.plugin = plugin;

        registeredListenerLowest = listener(EventPriority.LOWEST);
        registeredListenerLow = listener(EventPriority.LOW);
        registeredListenerNormal = listener(EventPriority.NORMAL);
        registeredListenerHigh = listener(EventPriority.HIGH);
        registeredListenerHighest = listener(EventPriority.HIGHEST);
        registeredListenerMonitor = listener(EventPriority.MONITOR);

        //Register for all events
        //this.registerEventsInPackage(Event.class.getPackage().getDescription(), Event.class.getClassLoader());
    }

    private RegisteredListener listener(EventPriority priority) {
        return new RegisteredListener(EventSubscriptions.this, (listener, event) -> callMethods(event, priority), priority, plugin, false);
    }

    public synchronized void call(Object e) {
        this.callMethods(e, EventPriority.LOWEST);
        this.callMethods(e, EventPriority.LOW);
        this.callMethods(e, EventPriority.NORMAL);
        this.callMethods(e, EventPriority.HIGH);
        this.callMethods(e, EventPriority.HIGHEST);
        this.callMethods(e, EventPriority.MONITOR);
    }

    long lastClean = 0;

    public void callMethods(Object e, EventPriority priority) {
        if (e instanceof PluginDisableEvent) {
            if (((PluginDisableEvent) e).getPlugin().equals(plugin)) {
                this.onDisable();
            }
        }

        long ct;
        if ((ct = System.currentTimeMillis()) > lastClean + 1000) {
            this.subscriptions.getLock().perform(() -> this.subscriptions.removeIf(s -> !s.isValid()));
            lastClean = ct;
        }

        for (RegisteredSubscription2 s : this.subscriptions.copy()) {
            Object object = s.getWeakObject().get();
            if (object == null) {
                this.subscriptions.remove(s);
                return;
            }
            for (MethodCaller c : s.getCallers()) {
                if (c.getPriority() == priority) {
                    c.getAction().accept(object, e);
                }
            }
        }
    }

    public synchronized void onDisable() {
    }

    public synchronized boolean isSubscribed(Object object) {
        return this.isSubscribed(object, object.getClass());
    }

    public <T> boolean isSubscribed(T object, Class<? extends T> clazz) {
        RegisteredSubscription2 subscription = new RegisteredSubscription2(object);
        subscription.getClasses().add(clazz);
        return this.subscriptions.contains(subscription);
    }

    /**
     * Register normal object
     *
     * @param o Object
     */
    public void subscribe(Object o) {
        this.subscribe(o, o.getClass());
    }

    /**
     * Register abstract object
     *
     * @param o     Object
     * @param clazz Class of the abstract object
     */
    public <T> void subscribe(T o, Class<? extends T> clazz) {
//        DuelObjectClass wrapper = new DuelObjectClass<>(o, clazz);
//        if (!this.abstractObjects.contains(wrapper)) {
//            this.abstractObjects.add(wrapper);
//        }
        RegisteredSubscription2 subscription = new RegisteredSubscription2(o);
        for (RegisteredSubscription2 subs : subscriptions) {
            if (subscription.equals(subs)) {
                if (subs.getClasses().contains(clazz))
                    return;
                subs.getClasses().add(clazz);
                subs.getCallers().addAll(getCallers(clazz));
                return;
            }
        }
        subscription.getClasses().add(clazz);
        subscription.getCallers().addAll(getCallers(clazz));
        subscriptions.add(subscription);
    }

    ConcurrentMap<Method, Class<? extends BiConsumer<Object, Object>>> eventExecutorMap = new ConcurrentHashMap<Method, Class<? extends BiConsumer<Object, Object>>>() {
        @Override
        public Class<? extends BiConsumer<Object, Object>> computeIfAbsent(Method key, Function<? super Method, ? extends Class<? extends BiConsumer<Object, Object>>> mappingFunction) {
            Class<? extends BiConsumer<Object, Object>> executorClass = get(key);
            if (executorClass != null)
                return executorClass;

            //noinspection SynchronizationOnLocalVariableOrMethodParameter
            synchronized (key) {
                executorClass = get(key);
                if (executorClass != null)
                    return executorClass;

                return super.computeIfAbsent(key, mappingFunction);
            }
        }
    };

    private List<MethodCaller> getCallers(Class<?> c) {
        List<MethodCaller> callers = new ArrayList<>();
        ArrayList<Method> methodsToCheck = Lists.newArrayList(c.getDeclaredMethods());
        for (Method meths : c.getMethods()) {
            if (!methodsToCheck.contains(meths)) {
                methodsToCheck.add(meths);
            }
        }
        for (Method methods : methodsToCheck) {
            if (methods.isAnnotationPresent(EventSubscription.class)) {
                if (methods.getParameterCount() > 0) {
                    Class<?> inType = methods.getParameterTypes()[0];
                    if (Event.class.isAssignableFrom(inType)) {
                        try {
                            Method method = inType.getMethod("getHandlerList");
                            synchronized (this) {
                                HandlerList list = (HandlerList) method.invoke(null);
                                List<RegisteredListener> listeners = Arrays.asList(list.getRegisteredListeners());
                                if (!listeners.contains(registeredListenerLowest)) {
                                    list.register(registeredListenerLowest);
                                    list.register(registeredListenerLow);
                                    list.register(registeredListenerNormal);
                                    list.register(registeredListenerHigh);
                                    list.register(registeredListenerHighest);
                                    list.register(registeredListenerMonitor);
                                }
                            }
                        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                            e.printStackTrace();
                        }
                    }
                    try {
                        EventSubscription annotation = methods.getAnnotation(EventSubscription.class);
                        String name = c.getName();

//                        ClassDefiner definer = ClassDefiner.getInstance();

                        BiConsumer<Object, Object> action;
//                        if (Modifier.isStatic(methods.getModifiers() & Modifier.STATIC)) {
//                            methods.setAccessible(true);
//                            MethodHandle handle = MethodHandles.lookup().unreflect(methods);
//                            action = (o, e) -> {
//                                try {
//                                    handle.invoke(e);
//                                } catch (Throwable t) {
//                                    t.printStackTrace();
//                                }
//                            };
//                        } else if(definer.isBypassAccessChecks() || Modifier.isPublic(methods.getDeclaringClass().getModifiers()) && Modifier.isPublic(methods.getModifiers())) {
//                            Class<? extends BiConsumer<Object, Object>> executorClass = eventExecutorMap.computeIfAbsent(methods, (__) -> {
//                                String nm = ASMEventExecutorGenerator.generateName();
//                                byte[] classData = ASMEventExecutorGenerator.generateEventExecutor(methods, name);
//                                return (Class<? extends BiConsumer<Object, Object>>) definer.defineClass(methods.getDeclaringClass().getClassLoader(), nm, classData).asSubclass(BiConsumer.class);
//                            });
//
//                            try {
//                                BiConsumer<Object, Object> asmExecutor = executorClass.newInstance();
//                                action = (o, e) -> {
//                                    try {
//                                        asmExecutor.accept(o, e);
//                                    } catch (Exception ex) {
//                                        ex.printStackTrace();
//                                    }
//                                };
//                            } catch (InstantiationException | IllegalAccessException e) {
//                                throw new AssertionError("Unable to initialize generated event executor", e);
//                            }
//                        } else {
//                            methods.setAccessible(true);
//                            MethodHandle handle = MethodHandles.lookup().unreflect(methods);
//                            action = (o, e) -> {
//                                try {
//                                    handle.invoke(e);
//                                } catch (Throwable t) {
//                                    t.printStackTrace();
//                                }
//                            };
//                        }
                        // Old handlers:
//                        methods.setAccessible(true);
//                        MethodHandle handle = MethodHandles.lookup().unreflect(methods);
//                        action = (o, e) -> {
//                            try {
//                                handle.invoke(o, e);
//                            } catch(Throwable er) {
//                                er.printStackTrace();
//                            }
//                        };
                        action = (o, e) -> {
                            if (inType.isInstance(e) || inType.isAssignableFrom(e.getClass())) {
                                methods.setAccessible(true);
                                try {
                                    methods.invoke(o, e);
                                } catch (IllegalAccessException e1) {
                                    e1.printStackTrace();
                                } catch (InvocationTargetException e1) {
                                    System.out.println("ERROR while handling event for " + name);
                                    e1.getTargetException().printStackTrace();
                                }
                                methods.setAccessible(false);
                            }
                        };
                        MethodCaller caller = new MethodCaller(action, annotation.priority());
                        callers.add(caller);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }
        }
        return callers;
    }

    public synchronized void unSubscribe(Object o) {
        this.subscriptions.remove(new RegisteredSubscription2(o));
    }


    private void unInjectPlayerPacketListener(Player p) {
//        Channel channel = ((CraftPlayer) p).getHandle().playerConnection.networkManager.channel;
//        channel.eventLoop().submit(() -> {
//            if (channel.pipeline().get(HANDLER_NAME) != null) {
//                channel.pipeline().remove(HANDLER_NAME);
//            }
//        });
    }
}