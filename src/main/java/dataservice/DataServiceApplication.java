package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.event.DataServiceListener;
import dataservice.sink.LogSink;
import dataservice.sink.MetricSink;

import java.util.List;
import java.util.function.LongSupplier;

public final class DataServiceApplication {
    private DataServiceApplication() {
    }

    public static DataService createService(LogSink logSink, MetricSink metricSink) {
        return createService(logSink, metricSink, System::nanoTime, List.of());
    }

    public static DataService createService(
            LogSink logSink, MetricSink metricSink, LongSupplier nanoTime,
            List<DataServiceListener> listeners) {
        if(listeners == null) throw new NullPointerException("listeners должен быть не null!");
        DataService storage = new InMemoryDataService();

        DataService cached = new CachingDataServiceDecorator(
                storage,
                CachePolicies.presentResultsOnly()
        );

        ObservableDataServiceDecorator observable =
                new ObservableDataServiceDecorator(cached);

        for(DataServiceListener listener : listeners){
            observable.addListener(listener);
        }

        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                nanoTime,
                                metricSink
                        ),
                        logSink
                )
        );

        return service;
    }
}
