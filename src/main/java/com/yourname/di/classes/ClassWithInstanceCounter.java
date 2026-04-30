package com.yourname.di.classes;

import com.yourname.di.Inject;

import java.util.concurrent.atomic.AtomicInteger;

public class ClassWithInstanceCounter {

    private static final AtomicInteger instances = new AtomicInteger(0);

    @Inject
    public ClassWithInstanceCounter(C cInstance) {
        instances.incrementAndGet();
    }

    public int getInstances() {
        return instances.get();
    }
}
