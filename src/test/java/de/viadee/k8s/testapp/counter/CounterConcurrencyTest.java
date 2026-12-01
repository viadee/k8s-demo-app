package de.viadee.k8s.testapp.counter;

import de.viadee.k8s.testapp.K8sDemoApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = K8sDemoApplication.class,
        properties = "spring.datasource.url=jdbc:h2:mem:counter-concurrency")
@DisabledInNativeImage
class CounterConcurrencyTest {

    @Autowired
    private CounterService service;

    @Autowired
    private CounterRepository repository;

    @BeforeEach
    void resetCounter() {
        repository.deleteAll();
        service.initCounter();
    }

    @Test
    void concurrentIncrementsDoNotLoseUpdates() throws Exception {
        int requests = 20;
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Long>> results = new ArrayList<>();
            for (int i = 0; i < requests; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    return service.getCounterAndIncrement().getCounter();
                }));
            }
            start.countDown();
            List<Long> values = new ArrayList<>();
            for (Future<Long> result : results) {
                values.add(result.get());
            }
            assertThat(values).doesNotHaveDuplicates().hasSize(requests);
            assertThat(service.getCounter().orElseThrow().getCounter()).isEqualTo(requests);
        }
    }

    @Test
    void concurrentInitializationDoesNotResetExistingCounter() throws Exception {
        repository.deleteAll();
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<?>> results = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    service.initCounter();
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> result : results) {
                result.get();
            }
        }
        assertThat(service.getCounterAndIncrement().getCounter()).isEqualTo(1);
        service.initCounter();
        assertThat(service.getCounter().orElseThrow().getCounter()).isEqualTo(1);
    }
}
