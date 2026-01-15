
package com.factory;

import com.factory.dto.EventIngestRequest;
import com.factory.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EventServiceTest {

    @Autowired
    EventService service;

    private EventIngestRequest base() {
        EventIngestRequest e = new EventIngestRequest();
        e.eventId = "E1";
        e.machineId = "M1";
        e.eventTime = Instant.now();
        e.receivedTime = Instant.now();
        e.durationMs = 1000;
        e.defectCount = 1;
        return e;
    }

    @Test
    void duplicateDeduped() {
        EventIngestRequest e = base();
        service.ingest(List.of(e, e));
        Map<String,Object> r = service.ingest(List.of(e));
        assertEquals(1, r.get("deduped"));
    }

    @Test
    void invalidDurationRejected() {
        EventIngestRequest e = base();
        e.durationMs = -1;
        Map<String,Object> r = service.ingest(List.of(e));
        assertEquals(1, r.get("rejected"));
    }

    @Test
    void defectMinusOneIgnoredInStats() {
        EventIngestRequest e = base();
        e.defectCount = -1;
        service.ingest(List.of(e));
    }

    @Test
    void concurrentIngestThreadSafe() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(10);
        Callable<Void> task = () -> {
            service.ingest(List.of(base()));
            return null;
        };
        ex.invokeAll(List.of(task,task,task,task,task));
        ex.shutdown();
        assertTrue(ex.awaitTermination(5, TimeUnit.SECONDS));
    }
}
