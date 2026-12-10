package interpreter.model.adt;

import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class HeapConcurrencyTests {
    @Test
    void manyConcurrentAllocateCallsGiveDistinctAddresses() throws Exception {
        MyHeap heap = new MyHeap();
        int threadCount = 8;
        int allocationsPerThread = 200;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Callable<List<Integer>>> tasks = new ArrayList<>();
            for (int t = 0; t < threadCount; t++) {
                final int threadIndex = t;
                tasks.add(() -> {
                    List<Integer> addresses = new ArrayList<>();
                    for (int i = 0; i < allocationsPerThread; i++) {
                        IValue value = new IntValue(threadIndex * allocationsPerThread + i);
                        addresses.add(heap.allocate(value));
                    }
                    return addresses;
                });
            }

            Set<Integer> allAddresses = new HashSet<>();
            for (Future<List<Integer>> future : executor.invokeAll(tasks)) {
                for (int address : future.get())
                    assertTrue(allAddresses.add(address), "duplicate heap address: " + address);
            }

            assertEquals(threadCount * allocationsPerThread, allAddresses.size());
            assertEquals(threadCount * allocationsPerThread, heap.getContent().size());
        } finally {
            executor.shutdownNow();
        }
    }
}
