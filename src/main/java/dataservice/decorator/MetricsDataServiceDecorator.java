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
        this.nanoTime = nanoTime;
        this.metricSink = metricSink;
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
