package dataservice;

import java.util.function.LongSupplier;

final class SequenceNanoTime implements LongSupplier {
    private final long[] values;
    int calls;

    SequenceNanoTime(long... values) {
        this.values = values;
    }

    @Override
    public long getAsLong() {
        return values[calls++];
    }
}
