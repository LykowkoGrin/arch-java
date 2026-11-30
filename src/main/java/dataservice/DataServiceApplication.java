package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.sink.LogSink;
import dataservice.sink.MetricSink;

public final class DataServiceApplication {
    private DataServiceApplication() {
    }

    public static DataService createService(LogSink logSink, MetricSink metricSink) {
        DataService storage = new InMemoryDataService();

        DataService cached = new CachingDataServiceDecorator(
                storage,
                CachePolicies.presentResultsOnly()
        );

        ObservableDataServiceDecorator observable =
                new ObservableDataServiceDecorator(cached);

        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                System::nanoTime,
                                metricSink
                        ),
                        logSink
                )
        );

        return service;
    }
}
