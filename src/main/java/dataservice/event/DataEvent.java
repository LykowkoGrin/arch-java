package dataservice.event;

import java.util.Optional;

public record DataEvent(
        DataOperation operation,
        String key,
        Optional<String> value
) {
    public DataEvent {
        if(operation == null) throw new NullPointerException("DataOperation должен быть не null!");
        if(key == null) throw new NullPointerException("key должен быть не null!");
        if(value == null) throw new NullPointerException("value должен быть не null!");
    }
}
