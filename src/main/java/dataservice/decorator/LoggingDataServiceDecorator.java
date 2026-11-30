package dataservice.decorator;

import dataservice.api.DataService;
import dataservice.sink.LogSink;

import java.util.Optional;

public final class LoggingDataServiceDecorator extends DataServiceDecorator {
    private final LogSink logSink;

    public LoggingDataServiceDecorator(DataService delegate, LogSink logSink) {
        super(delegate);
        this.logSink = logSink;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveData(String key, String data) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean deleteData(String key) {
        throw new UnsupportedOperationException();
    }
}
