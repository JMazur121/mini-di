package com.yourname.di;

import java.util.HashMap;
import java.util.concurrent.CountDownLatch;

public class MapBlockingOnGet extends HashMap<Class<?>, Object> {

    private final CountDownLatch spawnLatch;
    private final CountDownLatch returnLatch;

    public MapBlockingOnGet(CountDownLatch spawnLatch, CountDownLatch returnLatch) {
        super();
        this.spawnLatch = spawnLatch;
        this.returnLatch = returnLatch;
    }

    @Override
    public Object get(Object key) {
        try {
            Object o = super.get(key);
            spawnLatch.countDown();
            returnLatch.await();

            return o;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
