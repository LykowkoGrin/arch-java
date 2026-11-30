package dataservice;

import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ObservableDataServiceTest {
    @Test
    void nulls() {
        assertThrows(NullPointerException.class, () -> new DataEvent(null, "key", Optional.empty()), "Тест провален");
        assertThrows(NullPointerException.class, () -> new DataEvent(DataOperation.SAVED, null, Optional.of("value")), "Тест провален");
        assertThrows(NullPointerException.class, () -> new DataEvent(DataOperation.DELETED, "key", null), "Тест провален");
    }

    @Test
    void listeners() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new RecordingDataService());
        List<DataEvent> events = new ArrayList<>();
        DataServiceListener listener = events::add;

        assertThrows(NullPointerException.class, () -> service.addListener(null), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.removeListener(null), "Тест провален");
        assertTrue(service.addListener(listener), "Тест провален");
        assertFalse(service.addListener(listener), "Тест провален");
        service.saveData("key", "first");
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("first"))), events, "Тест провален");
        assertTrue(service.removeListener(listener), "Тест провален");
        assertFalse(service.removeListener(listener), "Тест провален");
        service.saveData("key", "second");
        assertEquals(1, events.size(), "Тест провален");
    }

    @Test
    void identity() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new RecordingDataService());
        EqualDataServiceListener first = new EqualDataServiceListener();
        EqualDataServiceListener second = new EqualDataServiceListener();

        assertEquals(first, second, "Тест провален");
        assertTrue(service.addListener(first), "Тест провален");
        assertTrue(service.addListener(second), "Тест провален");
        service.saveData("key", "first");
        assertTrue(service.removeListener(second), "Тест провален");
        service.saveData("key", "second");
        assertEquals(List.of(
                new DataEvent(DataOperation.SAVED, "key", Optional.of("first")),
                new DataEvent(DataOperation.SAVED, "key", Optional.of("second"))), first.events, "Тест провален");
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("first"))), second.events, "Тест провален");
    }

    @Test
    void events() {
        RecordingDataService delegate = new RecordingDataService();
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(delegate);
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertFalse(service.deleteData("key"), "Тест провален");
        assertTrue(events.isEmpty(), "Тест провален");
        service.saveData("key", "first");
        service.saveData("key", "second");
        Optional<String> result = service.findDataByKey("key");
        assertEquals(Optional.of("second"), result, "Тест провален");
        assertSame(delegate.findResult, result, "Тест провален");
        assertTrue(service.deleteData("key"), "Тест провален");
        assertFalse(service.deleteData("key"), "Тест провален");
        assertEquals(List.of(
                new DataEvent(DataOperation.SAVED, "key", Optional.of("first")),
                new DataEvent(DataOperation.SAVED, "key", Optional.of("second")),
                new DataEvent(DataOperation.DELETED, "key", Optional.empty())), events, "Тест провален");
        assertEquals(2, delegate.findCalls, "Тест провален");
        assertEquals(2, delegate.saveCalls, "Тест провален");
        assertEquals(3, delegate.deleteCalls, "Тест провален");
    }

    @Test
    void delegateError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.failure = new IllegalStateException("Тест провален");
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(delegate);
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("key"), "Тест провален"), "Тест провален");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.saveData("key", "value"), "Тест провален"), "Тест провален");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.deleteData("key"), "Тест провален"), "Тест провален");
        assertTrue(events.isEmpty(), "Тест провален");
    }

    @Test
    void snapshot() {
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(new RecordingDataService());
        List<String> order = new ArrayList<>();
        DataServiceListener second = event -> order.add("second");
        DataServiceListener third = event -> order.add("third");
        DataServiceListener first = event -> {
            order.add("first");
            service.removeListener(second);
            service.addListener(third);
        };
        service.addListener(first);
        service.addListener(second);

        service.saveData("key", "first");
        assertEquals(List.of("first", "second"), order, "Тест провален");
        service.saveData("key", "second");
        assertEquals(List.of("first", "second", "first", "third"), order, "Тест провален");
    }

    @Test
    void listenerError() {
        RecordingDataService delegate = new RecordingDataService();
        ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(delegate);
        List<DataEvent> events = new ArrayList<>();
        RuntimeException failure = new IllegalStateException("Тест провален");
        service.addListener(event -> {
            events.add(event);
            throw failure;
        });

        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.saveData("key", "value"), "Тест провален"), "Тест провален");
        assertEquals(Optional.of("value"), delegate.storage.findDataByKey("key"), "Тест провален");
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("value"))), events, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
    }
}
