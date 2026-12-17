package org.hoyo.translator.loading;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Buffers key/value pairs and hands them to the sender in batches, so a
 * file with hundreds of thousands of entries costs one Redis round trip per
 * batch (MSET) instead of one per entry. Close it to send the last batch.
 */
public class RedisBatchWriter implements AutoCloseable {

    private final int batchSize;
    private final Consumer<Map<String, String>> sender;
    private Map<String, String> buffer;
    private long written;

    public RedisBatchWriter(int batchSize, Consumer<Map<String, String>> sender) {
        this.batchSize = batchSize;
        this.sender = sender;
        this.buffer = new HashMap<>(batchSize * 2);
    }

    public void put(String key, String value) {
        buffer.put(key, value);
        written++;
        if (buffer.size() >= batchSize) {
            flush();
        }
    }

    public long written() {
        return written;
    }

    private void flush() {
        if (buffer.isEmpty()) {
            return;
        }
        sender.accept(buffer);
        buffer = new HashMap<>(batchSize * 2);
    }

    @Override
    public void close() {
        flush();
    }
}
