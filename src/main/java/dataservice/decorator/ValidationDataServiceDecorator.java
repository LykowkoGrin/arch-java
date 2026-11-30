package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {
    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        if(key == null) throw new NullPointerException("key должен быть не null!");
        if(key.isBlank()) throw new IllegalArgumentException("key должен состоять не только из пробелов!");

        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        if(key == null) throw new NullPointerException("key должен быть не null!");
        if(key.isBlank()) throw new IllegalArgumentException("key должен состоять не только из пробелов!");

        if(data == null) throw new NullPointerException("data должен быть не null!");
        if(data.isBlank()) throw new IllegalArgumentException("data должен состоять не только из пробелов!");

        if(data.length() > 1000) throw new IllegalArgumentException("data не должен превышать 1000 символов!");
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        if(key == null) throw new NullPointerException("key должен быть не null!");
        if(key.isBlank()) throw new IllegalArgumentException("key должен состоять не только из пробелов!");

        return delegate.deleteData(key);
    }
}
