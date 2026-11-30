package dataservice;

import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ValidationDataServiceTest {
    @Test
    void nulls() {
        RecordingDataService delegate = new RecordingDataService();
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

        assertThrows(NullPointerException.class, () -> service.findDataByKey(null), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.saveData(null, "value"), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.saveData("key", null), "Тест провален");
        assertThrows(NullPointerException.class, () -> service.deleteData(null), "Тест провален");
        assertEquals(0, delegate.findCalls + delegate.saveCalls + delegate.deleteCalls, "Тест провален");
    }

    @Test
    void key() {
        String[] keys = {"", " "};
        for(String key : keys){
            RecordingDataService delegate = new RecordingDataService();
            ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.findDataByKey(key), "Тест провален");
            assertFalse(error.getMessage().isBlank(), "Тест провален");
            assertThrows(IllegalArgumentException.class, () -> service.saveData(key, "value"), "Тест провален");
            assertThrows(IllegalArgumentException.class, () -> service.deleteData(key), "Тест провален");
            assertEquals(0, delegate.findCalls + delegate.saveCalls + delegate.deleteCalls, "Тест провален");
        }
    }

    @Test
    void data() {
        String[] values = {"", " "};
        for(String data : values){
            RecordingDataService delegate = new RecordingDataService();
            ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.saveData("key", data), "Тест провален");
            assertFalse(error.getMessage().isBlank(), "Тест провален");
            assertEquals(0, delegate.findCalls + delegate.saveCalls + delegate.deleteCalls, "Тест провален");
        }
    }

    @Test
    void length() {
        RecordingDataService delegate = new RecordingDataService();
        ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);
        String data = "a".repeat(1000);

        service.saveData("key", data);
        assertEquals(Optional.of(data), service.findDataByKey("key"), "Тест провален");
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", "a".repeat(1001)), "Тест провален");
        assertEquals(1, delegate.saveCalls, "Тест провален");
        assertTrue(service.deleteData("key"), "Тест провален");
        assertEquals(1, delegate.findCalls, "Тест провален");
        assertEquals(1, delegate.deleteCalls, "Тест провален");
    }
}
