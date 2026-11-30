package dataservice.decorator;

import dataservice.api.DataService;
import dataservice.sink.MetricSink;

import java.util.Optional;
import java.util.function.LongSupplier;

public final class MetricsDataServiceDecorator extends DataServiceDecorator {
    private final LongSupplier nanoTime;
    private final MetricSink metricSink;

    public MetricsDataServiceDecorator(
            DataService delegate, LongSupplier nanoTime, MetricSink metricSink) {
        super(delegate);
        if(nanoTime == null) throw new NullPointerException("LongSupplier должен быть не null!");
        if(metricSink == null) throw new NullPointerException("MetricSink должен быть не null!");
        this.nanoTime = nanoTime;
        this.metricSink = metricSink;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        long start = nanoTime.getAsLong();
        Error failure = null;
        try {
            return delegate.findDataByKey(key);
        } catch(Error e){
            failure = e;
            throw e;
        } finally {
            recordMetric("find", start, failure);
        }
    }

    @Override
    public void saveData(String key, String data) {
        long start = nanoTime.getAsLong();
        Error failure = null;
        try {
            delegate.saveData(key, data);
        } catch(Error e){
            failure = e;
            throw e;
        } finally {
            recordMetric("save", start, failure);
        }
    }

    @Override
    public boolean deleteData(String key) {
        long start = nanoTime.getAsLong();
        Error failure = null;
        try {
            return delegate.deleteData(key);
        } catch(Error e){
            failure = e;
            throw e;
        } finally {
            recordMetric("delete", start, failure);
        }
    }

    private void recordMetric(String operation, long start, Error failure){
        try {
            long end = nanoTime.getAsLong();
            metricSink.record(operation, end - start);
        } catch(Error e){
            if(failure == null) throw e;
            if(failure != e){
                failure.addSuppressed(e);
            }
        }
    }
}
