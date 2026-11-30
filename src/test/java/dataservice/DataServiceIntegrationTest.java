package dataservice;

import dataservice.api.DataService;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class DataServiceIntegrationTest {
    @Test
    void save() {
        List<String> messages = new ArrayList<>();
        List<RecordedMetric> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        SequenceNanoTime nanoTime = new SequenceNanoTime(10, 17);
        DataService service = DataServiceApplication.createService(
                messages::add,
                (operation, elapsed) -> metrics.add(new RecordedMetric(operation, elapsed)),
                nanoTime,
                List.of(events::add));

        service.saveData("key", "value");
        assertEquals(List.of("save key=key"), messages, "Тест провален");
        assertEquals(List.of(new RecordedMetric("save", 7)), metrics, "Тест провален");
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("value"))), events, "Тест провален");
        assertEquals(2, nanoTime.calls, "Тест провален");
    }

    @Test
    void invalid() {
        List<String> messages = new ArrayList<>();
        List<RecordedMetric> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        SequenceNanoTime nanoTime = new SequenceNanoTime();
        DataService service = DataServiceApplication.createService(
                messages::add,
                (operation, elapsed) -> metrics.add(new RecordedMetric(operation, elapsed)),
                nanoTime,
                List.of(events::add));

        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", " "), "Тест провален");
        assertTrue(messages.isEmpty(), "Тест провален");
        assertTrue(metrics.isEmpty(), "Тест провален");
        assertTrue(events.isEmpty(), "Тест провален");
        assertEquals(0, nanoTime.calls, "Тест провален");
    }

    @Test
    void delete() {
        List<String> messages = new ArrayList<>();
        List<RecordedMetric> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        SequenceNanoTime nanoTime = new SequenceNanoTime(1, 3, 10, 15, 20, 27, 30, 41);
        DataService service = DataServiceApplication.createService(
                messages::add,
                (operation, elapsed) -> metrics.add(new RecordedMetric(operation, elapsed)),
                nanoTime,
                List.of(events::add));

        service.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"), "Тест провален");
        assertTrue(service.deleteData("key"), "Тест провален");
        assertEquals(Optional.empty(), service.findDataByKey("key"), "Тест провален");
        assertEquals(List.of(
                "save key=key",
                "find key=key found=true",
                "delete key=key deleted=true",
                "find key=key found=false"), messages, "Тест провален");
        assertEquals(List.of(
                new RecordedMetric("save", 2),
                new RecordedMetric("find", 5),
                new RecordedMetric("delete", 7),
                new RecordedMetric("find", 11)), metrics, "Тест провален");
        assertEquals(List.of(
                new DataEvent(DataOperation.SAVED, "key", Optional.of("value")),
                new DataEvent(DataOperation.DELETED, "key", Optional.empty())), events, "Тест провален");
        assertEquals(8, nanoTime.calls, "Тест провален");
    }

    @Test
    void factory() {
        List<String> messages = new ArrayList<>();
        List<String> operations = new ArrayList<>();
        DataService service = DataServiceApplication.createService(messages::add, (operation, elapsed) -> operations.add(operation));

        service.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"), "Тест провален");
        assertEquals(List.of("save key=key", "find key=key found=true"), messages, "Тест провален");
        assertEquals(List.of("save", "find"), operations, "Тест провален");
    }
}
