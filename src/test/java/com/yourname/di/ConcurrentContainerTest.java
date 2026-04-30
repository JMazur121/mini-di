package com.yourname.di;

import com.yourname.di.classes.C;
import com.yourname.di.classes.ClassWithInstanceCounter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

public class ConcurrentContainerTest {

    @Test
    void resolve_multipleThreadsResolveOnEmptyCache_singletonContractIsSustained()
            throws InterruptedException, ExecutionException {
        //given
        int threads = 1000;
        ExecutorService taskExecutor = Executors.newVirtualThreadPerTaskExecutor();
        CountDownLatch latch = new CountDownLatch(1);

        Container container = new Container();
        Class<ClassWithInstanceCounter> clazz = ClassWithInstanceCounter.class;
        container.register(clazz);
        container.register(C.class);

        //when
        List<Future<Object>> objects = new ArrayList<>(threads);
        for (int i = 0; i < threads; i++) {
            Future<Object> objectFuture = taskExecutor.submit(() -> {
                latch.await();
                return container.resolve(clazz);
            });
            objects.add(objectFuture);
        }

        //release threads
        latch.countDown();

        Set<Object> beans = new HashSet<>();
        for (Future<Object> objectFuture : objects) {
            beans.add(objectFuture.get());
        }

        //then
        assertThat(beans).hasSize(1);

        ClassWithInstanceCounter next = (ClassWithInstanceCounter) beans.iterator().next();
        assertThat(next.getInstances()).isEqualTo(1);
    }
}
