package dataservice;

import dataservice.decorator.MetricsDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class MetricsDataServiceTest {
    @Test
    void metrics() {
        RecordingDataService delegate = new RecordingDataService();
        SequenceNanoTime nanoTime = new SequenceNanoTime(10, 17, 20, 31, 40, 53);
        List<RecordedMetric> metrics = new ArrayList<>();
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(
                delegate, nanoTime, (operation, elapsed) -> metrics.add(new RecordedMetric(operation, elapsed)));

        service.saveData("key", "value");
        Optional<String> result = service.findDataByKey("key");
        assertEquals(Optional.of("value"), result, "Тест провален");
        assertSame(delegate.findResult, result, "Тест провален");
        assertTrue(service.deleteData("key"), "Тест провален");
        assertEquals(List.of(
                new RecordedMetric("save", 7),
                new RecordedMetric("find", 11),
                new RecordedMetric("delete", 13)), metrics, "Тест провален");
        assertEquals(6, nanoTime.calls, "Тест провален");
    }

    @Test
    void errors() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.failure = new IllegalStateException("Тест провален");
        SequenceNanoTime nanoTime = new SequenceNanoTime(100, 105, 200, 209, 300, 315);
        List<RecordedMetric> metrics = new ArrayList<>();
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(
                delegate, nanoTime, (operation, elapsed) -> metrics.add(new RecordedMetric(operation, elapsed)));

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("key"), "Тест провален"), "Тест провален");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.saveData("key", "value"), "Тест провален"), "Тест провален");
        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.deleteData("key"), "Тест провален"), "Тест провален");
        assertEquals(List.of(
                new RecordedMetric("find", 5),
                new RecordedMetric("save", 9),
                new RecordedMetric("delete", 15)), metrics, "Тест провален");
        assertEquals(6, nanoTime.calls, "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
        assertEquals(1, delegate.deleteCalls, "Тест провален");
    }

    @Test
    void metricError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.error = new AssertionError("Тест провален");
        Error metricFailure = new AssertionError("Тест провален");
        SequenceNanoTime nanoTime = new SequenceNanoTime(10, 20);
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(delegate, nanoTime, (operation, elapsed) -> {
            throw metricFailure;
        });

        Error error = assertThrows(AssertionError.class, () -> service.findDataByKey("key"), "Тест провален");
        assertSame(delegate.error, error, "Тест провален");
        assertArrayEquals(new Throwable[]{metricFailure}, error.getSuppressed(), "Тест провален");
        assertEquals(2, nanoTime.calls, "Тест провален");
    }

    @Test
    void timeError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.error = new AssertionError("Тест провален");
        Error timeFailure = new AssertionError("Тест провален");
        AtomicInteger timeCalls = new AtomicInteger();
        List<RecordedMetric> metrics = new ArrayList<>();
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(delegate, () -> {
            if(timeCalls.getAndIncrement() == 0) return 10;
            throw timeFailure;
        }, (operation, elapsed) -> metrics.add(new RecordedMetric(operation, elapsed)));

        Error error = assertThrows(AssertionError.class, () -> service.findDataByKey("key"), "Тест провален");
        assertSame(delegate.error, error, "Тест провален");
        assertArrayEquals(new Throwable[]{timeFailure}, error.getSuppressed(), "Тест провален");
        assertEquals(2, timeCalls.get(), "Тест провален");
        assertTrue(metrics.isEmpty(), "Тест провален");
    }

    @Test
    void sameException() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.failure = new IllegalStateException("Тест провален");
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(delegate, new SequenceNanoTime(1, 2), (operation, elapsed) -> {
            throw delegate.failure;
        });

        assertSame(delegate.failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("key"), "Тест провален"), "Тест провален");
        assertEquals(0, delegate.failure.getSuppressed().length, "Тест провален");
    }

    @Test
    void sameError() {
        RecordingDataService delegate = new RecordingDataService();
        delegate.error = new AssertionError("Тест провален");
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(delegate, new SequenceNanoTime(1, 2), (operation, elapsed) -> {
            throw delegate.error;
        });

        assertSame(delegate.error, assertThrows(AssertionError.class, () -> service.findDataByKey("key"), "Тест провален"), "Тест провален");
        assertEquals(0, delegate.error.getSuppressed().length, "Тест провален");
    }
}
