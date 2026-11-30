package dataservice.decorator;

import dataservice.api.DataService;
import dataservice.sink.LogSink;

import java.util.Optional;

public final class LoggingDataServiceDecorator extends DataServiceDecorator {
    private final LogSink logSink;

    public LoggingDataServiceDecorator(DataService delegate, LogSink logSink) {
        super(delegate);
        if(logSink == null) throw new NullPointerException("LogSink должен быть не null!");
        this.logSink = logSink;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        Optional<String> result = delegate.findDataByKey(key);
        logSink.log("find key=" + key + " found=" + result.isPresent());
        return result;
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        logSink.log("save key=" + key);
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        logSink.log("delete key=" + key + " deleted=" + deleted);
        return deleted;
    }
}
