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
        if(listener == null) throw new NullPointerException("DataServiceListener должен быть не null!");
        for(DataServiceListener current : listeners){
            if(current == listener){
                return false;
            }
        }
        listeners.add(listener);
        return true;
    }

    public boolean removeListener(DataServiceListener listener) {
        if(listener == null) throw new NullPointerException("DataServiceListener должен быть не null!");
        for(int i = 0; i < listeners.size(); i++){
            if(listeners.get(i) == listener){
                listeners.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        DataEvent event = new DataEvent(DataOperation.SAVED, key, Optional.of(data));
        for(DataServiceListener listener : List.copyOf(listeners)){
            listener.onDataChanged(event);
        }
    }

    @Override
    public boolean deleteData(String key) {
        boolean deleted = delegate.deleteData(key);
        if(deleted){
            DataEvent event = new DataEvent(DataOperation.DELETED, key, Optional.empty());
            for(DataServiceListener listener : List.copyOf(listeners)){
                listener.onDataChanged(event);
            }
        }
        return deleted;
    }
}
