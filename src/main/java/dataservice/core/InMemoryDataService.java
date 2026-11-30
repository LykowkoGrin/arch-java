package dataservice.core;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryDataService implements DataService {
    private final Map<String, String> data = new HashMap<>();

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
