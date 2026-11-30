package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class DataServiceTest {
    @Test
    void operations() {
        DataService service = new InMemoryDataService();

        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertFalse(service.deleteData("key"), "Тест провален");
        service.saveData("key", "first");
        assertEquals(Optional.of("first"), service.findDataByKey("key"), "Тест провален");
        service.saveData("key", "second");
        assertEquals(Optional.of("second"), service.findDataByKey("key"), "Тест провален");
        assertTrue(service.deleteData("key"), "Тест провален");
        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertFalse(service.deleteData("key"), "Тест провален");
    }

    @Test
    void storage() {
        DataService first = new InMemoryDataService();
        DataService second = new InMemoryDataService();
        first.saveData("", "");

        assertEquals(Optional.of(""), first.findDataByKey(""), "Тест провален");
        assertEquals(Optional.empty(), second.findDataByKey(""), "Тест провален");
        assertTrue(first.deleteData(""), "Тест провален");
    }

    @Test
    void nulls() {
        DataService service = new InMemoryDataService();

        assertThrows(NullPointerException.class, () -> service.findDataByKey(null), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.saveData(null, "value"), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.saveData("key", null), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.deleteData(null), "Тест провален");
    }

    @Test
    void dependencies() {
        DataService storage = new InMemoryDataService();

        assertThrows(NullPointerException.class, () -> new ValidationDataServiceDecorator(null), "Тест провален");
        assertThrows(NullPointerException.class, () -> new CachingDataServiceDecorator(null, CachePolicies.allResults()), "Тест провален");
        assertThrows(NullPointerException.class, () -> new CachingDataServiceDecorator(storage, null), "Тест провален");
        assertThrows(NullPointerException.class, () -> new LoggingDataServiceDecorator(null, message -> {}), "Тест провален");
        assertThrows(NullPointerException.class, () -> new LoggingDataServiceDecorator(storage, null), "Тест провален");
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(null, () -> 0, (operation, elapsed) -> {}), "Тест провален");
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(storage, null, (operation, elapsed) -> {}), "Тест провален");
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(storage, () -> 0, null), "Тест провален");
        assertThrows(NullPointerException.class, () -> new ObservableDataServiceDecorator(null), "Тест провален");
    }
}
