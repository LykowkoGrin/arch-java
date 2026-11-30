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
        if(cachePolicy == null) throw new NullPointerException("CachePolicy должен быть не null!");
        this.cachePolicy = cachePolicy;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        if(cache.containsKey(key)){
            return cache.get(key);
        }

        Optional<String> result = delegate.findDataByKey(key);
        if(result == null) throw new NullPointerException("Результат поиска должен быть не null!");
        if(cachePolicy.shouldCache(key, result)){
            cache.put(key, result);
        }
        return result;
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        cache.put(key, Optional.of(data));
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        cache.remove(key);
        return deleted;
    }
}
