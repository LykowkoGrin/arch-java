package dataservice.event;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ObservableDataServiceDecorator extends DataServiceDecorator {
    private final List<DataServiceListener> listeners = new ArrayList<>();

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    public boolean addListener(DataServiceListener listener) {
        throw new UnsupportedOperationException();
    }

    public boolean removeListener(DataServiceListener listener) {
        throw new UnsupportedOperationException();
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
