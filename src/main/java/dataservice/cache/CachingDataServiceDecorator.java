package dataservice.cache;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class CachingDataServiceDecorator extends DataServiceDecorator {
    private final CachePolicy cachePolicy;
    private final Map<String, Optional<String>> cache = new HashMap<>();

    public CachingDataServiceDecorator(DataService delegate, CachePolicy cachePolicy) {
        super(delegate);
        this.cachePolicy = cachePolicy;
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
