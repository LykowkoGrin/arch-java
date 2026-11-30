package dataservice.event;

import java.util.Optional;

public record DataEvent(
        DataOperation operation,
        String key,
        Optional<String> value
) {
    public DataEvent {
    }
}
