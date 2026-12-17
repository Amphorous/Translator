package org.hoyo.translator.loading;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RedisBatchWriterTest {

    @Test
    void sendsFullBatchesThenTheRestOnClose() {
        List<Map<String, String>> sent = new ArrayList<>();

        try (RedisBatchWriter writer = new RedisBatchWriter(2, batch -> sent.add(Map.copyOf(batch)))) {
            writer.put("a", "1");
            writer.put("b", "2");
            writer.put("c", "3");
            assertThat(sent).hasSize(1);
            assertThat(writer.written()).isEqualTo(3);
        }

        assertThat(sent).containsExactly(Map.of("a", "1", "b", "2"), Map.of("c", "3"));
    }

    @Test
    void sendsNothingWhenEmpty() {
        List<Map<String, String>> sent = new ArrayList<>();

        new RedisBatchWriter(2, sent::add).close();

        assertThat(sent).isEmpty();
    }
}
