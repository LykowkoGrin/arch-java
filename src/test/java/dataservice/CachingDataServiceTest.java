package dataservice;

import dataservice.cache.CachePolicies;
import dataservice.cache.CachePolicy;
import dataservice.cache.CachingDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class CachingDataServiceTest {
    @Test
    void policies() {
        assertTrue(CachePolicies.allResults().shouldCache("key", Optional.of("value")), "Тест провален");
        assertTrue(CachePolicies.allResults().shouldCache("key", Optional.empty()), "Тест провален");
        assertTrue(CachePolicies.presentResultsOnly().shouldCache("key", Optional.of("value")), "Тест провален");
        assertFalse(CachePolicies.presentResultsOnly().shouldCache("key", Optional.empty()), "Тест провален");
    }

    @Test
    void find() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.storage.saveData("key", "value");
        List<String> keys = new ArrayList<>();
        List<Optional<String>> results = new ArrayList<>();
        CachePolicy policy = (key, result) -> {
            keys.add(key);
            results.add(result);
            return true;
        };
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, policy);

        Optional<String> result = service.findDataByKey("key");
        assertEquals(Optional.of("value"), result, "Тест провален");
        assertSame(delegate.findResult, result, "Тест провален");
        assertSame(result, service.findDataByKey("key"), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(List.of("key"), keys, "Тест провален");
        assertEquals(1, results.size(), "Тест провален");
        assertSame(result, results.get(0), "Тест провален");
    }

    @Test
    void emptyCache() {
        RecordingDataService delegate = new RecordingDataService();
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());

        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
    }

    @Test
    void skipEmpty() {
        RecordingDataService delegate = new RecordingDataService();
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());

        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertEquals(2, delegate.findCalls, "Тест провален");
    }

    @Test
    void save() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.storage.saveData("key", "old");
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());

        assertEquals(Optional.of("old"), service.findDataByKey("key"), "Тест провален");
        service.saveData("key", "new");
        assertEquals(Optional.of("new"), service.findDataByKey("key"), "Тест провален");
        assertEquals(Optional.of("new"), delegate.storage.findDataByKey("key"), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
    }

    @Test
    void saveCache() {
        RecordingDataService delegate = new RecordingDataService();
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, (key, result) -> false);

        service.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"), "Тест провален");
        assertEquals(0, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
    }

    @Test
    void delete() {
        boolean[] values = {true, false};
        for(boolean existed : values){
            RecordingDataService delegate = new RecordingDataService();
            delegate.storage.saveData("key", "old");
            CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
            assertEquals(Optional.of("old"), service.findDataByKey("key"), "Тест провален");
            if(!existed) delegate.storage.deleteData("key");

            assertEquals(existed, service.deleteData("key"), "Тест провален");
            assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
            assertEquals(2, delegate.findCalls, "Тест провален");
            assertEquals(1, delegate.deleteCalls, "Тест провален");
        }
    }

    @Test
    void saveError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.storage.saveData("key", "old");
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        service.findDataByKey("key");
        delegate.failure = new IllegalStateException("Тест провален");

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.saveData("key", "new"), "Тест провален"), "Тест провален");
        delegate.storage.saveData("key", "outside");
        assertEquals(Optional.of("old"), service.findDataByKey("key"), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
    }

    @Test
    void deleteError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.storage.saveData("key", "old");
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        service.findDataByKey("key");
        delegate.failure = new IllegalStateException("Тест провален");

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.deleteData("key"), "Тест провален"), "Тест провален");
        delegate.storage.saveData("key", "outside");
        assertEquals(Optional.of("old"), service.findDataByKey("key"), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.deleteCalls, "Тест провален");
    }

    @Test
    void nullResult() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.returnNull = true;
        List<String> policyCalls = new ArrayList<>();
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, (key, result) -> {
            policyCalls.add(key);
            return true;
        });

        assertThrows(NullPointerException.class, () -> service.findDataByKey("key"), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.findDataByKey("key"), "Тест провален");
        assertEquals(2, delegate.findCalls, "Тест провален");
        assertTrue(policyCalls.isEmpty(), "Тест провален");
    }

    @Test
    void findError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.failure = new IllegalStateException("Тест провален");
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("key"), "Тест провален"), "Тест провален");
        delegate.failure = null;
        delegate.storage.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"), "Тест провален");
        assertEquals(2, delegate.findCalls, "Тест провален");
    }
}
