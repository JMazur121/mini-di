package com.yourname.di;

import com.yourname.di.classes.A;
import com.yourname.di.classes.B;
import com.yourname.di.classes.C;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

public class ConcurrentContainerTest {

    @Test
    void resolve_multipleThreadsResolveOnEmptyCache_singletonContractIsSustained()
            throws InterruptedException, ExecutionException {
        //given
        int threads = 100;
        ExecutorService taskExecutor = Executors.newVirtualThreadPerTaskExecutor();

        CountDownLatch spawnLatch = new CountDownLatch(threads);
        CountDownLatch returnLatch = new CountDownLatch(1);

        MapBlockingOnGet singletonCacheBlockingOnGet = new MapBlockingOnGet(spawnLatch, returnLatch);
        Container container = new Container(new HashMap<>(), singletonCacheBlockingOnGet);
        Class<A> clazz = A.class;
        container.register(clazz);
        container.register(B.class);
        container.register(C.class);

        //when
        List<Future<Object>> objects = new ArrayList<>(threads);
        for (int i = 0; i < threads; i++) {
            Future<Object> objectFuture = taskExecutor.submit(() -> container.resolve(clazz));
            objects.add(objectFuture);
        }

        //wait for all threads to start
        spawnLatch.await();

        //release get barrier
        returnLatch.countDown();

        Set<Object> beans = new HashSet<>();
        for (Future<Object> objectFuture : objects) {
            beans.add(objectFuture.get());
        }

        //then
        assertThat(beans).hasSize(1);
    }
}
