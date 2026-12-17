package org.hoyo.translator.loading;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JsonFlattenerTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void flattensObjectsAndArraysIntoTheSameKeysAsBefore() throws Exception {
        String json = """
                {"123": "Kafka",
                 "Sets": {"101": {"Name": 42, "Tags": ["a", "b"]}},
                 "gone": null}
                """;
        Map<String, String> out = new LinkedHashMap<>();

        JsonFlattener.flatten(mapper.readTree(json), "textMapEN", out::put);

        assertThat(out).containsExactly(
                Map.entry("textMapEN:123", "Kafka"),
                Map.entry("textMapEN:Sets:101:Name", "42"),
                Map.entry("textMapEN:Sets:101:Tags[0]", "a"),
                Map.entry("textMapEN:Sets:101:Tags[1]", "b"));
    }
}
