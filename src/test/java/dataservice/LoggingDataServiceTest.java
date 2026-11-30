package dataservice;

import dataservice.decorator.LoggingDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class LoggingDataServiceTest {
    @Test
    void messages() {
        RecordingDataService delegate = new RecordingDataService();
        List<String> messages = new ArrayList<>();
        LoggingDataServiceDecorator service = new LoggingDataServiceDecorator(delegate, messages::add);

        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        service.saveData("key", "value");
        Optional<String> result = service.findDataByKey("key");
        assertEquals(Optional.of("value"), result, "Тест провален");
        assertSame(delegate.findResult, result, "Тест провален");
        assertTrue(service.deleteData("key"), "Тест провален");
        assertFalse(service.deleteData("key"), "Тест провален");
        assertEquals(List.of(
                "find key=key found=false",
                "save key=key",
                "find key=key found=true",
                "delete key=key deleted=true",
                "delete key=key deleted=false"), messages, "Тест провален");
        assertEquals(2, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
        assertEquals(2, delegate.deleteCalls, "Тест провален");
    }

    @Test
    void errors() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.failure = new IllegalStateException("Тест провален");
        List<String> messages = new ArrayList<>();
        LoggingDataServiceDecorator service = new LoggingDataServiceDecorator(delegate, messages::add);

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("key"), "Тест провален"), "Тест провален");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.saveData("key", "value"), "Тест провален"), "Тест провален");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.deleteData("key"), "Тест провален"), "Тест провален");
        assertTrue(messages.isEmpty(), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
        assertEquals(1, delegate.deleteCalls, "Тест провален");
    }
}
