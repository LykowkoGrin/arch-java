package dataservice.decorator;

import dataservice.api.DataService;

public abstract class DataServiceDecorator implements DataService {
    protected final DataService delegate;

    protected DataServiceDecorator(DataService delegate) {
        if(delegate == null) throw new NullPointerException("DataService должен быть не null!");
        this.delegate = delegate;
    }
}
