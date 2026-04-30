package com.yourname.di;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Container {

    private final Map<Class<?>, Constructor<?>> registrations;
    private final Map<Class<?>, Object> singletons;

    public Container(Map<Class<?>, Constructor<?>> registrations,
                     Map<Class<?>, Object> singletons) {
        this.registrations = registrations;
        this.singletons = singletons;
    }

    public Container() {
        registrations = new HashMap<>();
        singletons = new HashMap<>();
    }

    public void register(Class<?> clazz) {
        Objects.requireNonNull(clazz);

        if (registrations.containsKey(clazz)) {
            throw new IllegalStateException("Duplicate registration, class: " + clazz + " is already registered");
        }

        List<Constructor<?>> annotatedConstructors = Arrays.stream(clazz.getDeclaredConstructors())
                .filter(constructor -> constructor.getAnnotation(Inject.class) != null)
                .toList();

        if (annotatedConstructors.isEmpty()) {
            throw new IllegalStateException("Class: " + clazz + " has no @Inject constructor");
        }

        if (annotatedConstructors.size() > 1) {
            throw new IllegalStateException("Ambiguous register call, class " + clazz + " has many constructors annotated with @Inject");
        }

        Constructor<?> constructor = annotatedConstructors.getFirst();

        registrations.put(clazz, constructor);
    }

    public Object resolve(Class<?> clazz) {
        Objects.requireNonNull(clazz);

        Set<Class<?>> backtrack = new LinkedHashSet<>();
        backtrack.add(clazz);

        return resolveInt(clazz, backtrack);
    }

    private Object resolveInt(Class<?> clazz, Set<Class<?>> backtrack) {
        Objects.requireNonNull(clazz);

        Object instance = singletons.get(clazz);
        if (instance != null) {
            return instance;
        }

        Constructor<?> constructor = registrations.get(clazz);

        if (constructor == null) {
            throw new IllegalStateException("Class: " + clazz + " was not registered");
        }

        try {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] constructorArgs = new Object[parameterTypes.length];

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> typeToResolve = parameterTypes[i];

                boolean added = backtrack.add(typeToResolve);
                if (!added) {
                    throwBacktrackException(clazz, typeToResolve, backtrack);
                }

                Object resolved = resolveInt(typeToResolve, backtrack);

                backtrack.remove(typeToResolve);
                constructorArgs[i] = resolved;
            }

            Object newInstance = constructor.newInstance(constructorArgs);
            singletons.put(clazz, newInstance);

            return newInstance;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    private static void throwBacktrackException(Class<?> clazz, Class<?> toResolve, Set<Class<?>> backtrack) {
        String collect = Stream.concat(
                        backtrack.stream(),
                        Stream.of(toResolve)
                )
                .map(Class::toString)
                .collect(Collectors.joining(" -> "));
        throw new IllegalStateException("Class: " + clazz + " has circular dependency: " + collect);
    }

    public boolean isRegistered(Class<?> clazz) {
        Objects.requireNonNull(clazz);

        return registrations.containsKey(clazz);
    }
}
