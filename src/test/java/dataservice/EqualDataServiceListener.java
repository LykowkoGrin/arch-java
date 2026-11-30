package dataservice;

import dataservice.event.DataEvent;
import dataservice.event.DataServiceListener;

import java.util.ArrayList;
import java.util.List;

final class EqualDataServiceListener implements DataServiceListener {
    final List<DataEvent> events = new ArrayList<>();

    @Override
    public void onDataChanged(DataEvent event) {
        events.add(event);
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof EqualDataServiceListener;
    }

    @Override
    public int hashCode() {
        return 1;
    }
}
