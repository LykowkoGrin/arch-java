package dataservice.core;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryDataService implements DataService {
    private final Map<String, String> data = new HashMap<>();

    @Override
    public Optional<String> findDataByKey(String key) {
        if(key == null) throw new NullPointerException("key должен быть не null!");
        return Optional.ofNullable(data.get(key));
    }

    @Override
    public void saveData(String key, String data) {
        if(key == null) throw new NullPointerException("key должен быть не null!");
        if(data == null) throw new NullPointerException("data должен быть не null!");
        this.data.put(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        if(key == null) throw new NullPointerException("key должен быть не null!");
        if(!data.containsKey(key)){
            return false;
        }
        data.remove(key);
        return true;
    }
}
