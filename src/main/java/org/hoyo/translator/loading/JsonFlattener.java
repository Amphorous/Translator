package org.hoyo.translator.loading;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Turns a JSON tree into flat Redis keys: object fields become ":field",
 * array items become "[i]", and every non-null leaf is passed to the sink as
 * (key, text value). Null leaves are skipped.
 */
public final class JsonFlattener {

    private JsonFlattener() {
    }

    public static void flatten(JsonNode node, String path, BiConsumer<String, String> sink) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                flatten(field.getValue(), path + ":" + field.getKey(), sink);
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                flatten(node.get(i), path + "[" + i + "]", sink);
            }
        } else if (node.isValueNode() && !node.isNull()) {
            sink.accept(path, node.asText());
        }
    }
}
