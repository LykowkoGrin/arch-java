package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;

import java.util.Optional;

final class RecordingDataService implements DataService {
    final InMemoryDataService storage = new InMemoryDataService();
    int findCalls;
    int saveCalls;
    int deleteCalls;
    RuntimeException failure;
    Error error;
    boolean returnNull;
    Optional<String> findResult;

    @Override
    public Optional<String> findDataByKey(String key) {
        findCalls++;
        checkFailure();
        if(returnNull) return null;
        findResult = storage.findDataByKey(key);
        return findResult;
    }

    @Override
    public void saveData(String key, String data) {
        saveCalls++;
        checkFailure();
        storage.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        deleteCalls++;
        checkFailure();
        return storage.deleteData(key);
    }

    private void checkFailure() {
        if(failure != null) throw failure;
        if(error != null) throw error;
    }
}
