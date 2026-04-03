package com.example.jsonbinding;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;

public class JsonObjectBindingBuilderImpl implements JsonObjectBindingBuilder {
    private static final Collector<Map.Entry<String, JsonElement>, JsonObject, JsonObject> JSON_OBJECT_COLLECTOR = Collector.of(
            JsonObject::new,
            (o, e) -> o.add(e.getKey(), e.getValue()),
            (a, b) -> {
                a.asMap().putAll(b.asMap());
                return a;
            }
    );
    private final List<Map.Entry<String, JsonBinding>> fields = new ArrayList<>();

    @Override
    public JsonObjectBindingBuilder field(String name, JsonBinding codec) {
        fields.add(Map.entry(name, codec));
        return this;
    }

    @Override
    public JsonBinding build() {
        var fields = List.copyOf(this.fields);

        return JsonBinding.of(
                () -> fields.stream()
                        .map(entry ->
                                Map.entry(entry.getKey(), entry.getValue().get()))
                        .collect(JSON_OBJECT_COLLECTOR),
                json -> {
                    var object = json.getAsJsonObject();
                    for (var entry : fields) {
                        JsonElement element = object.get(entry.getKey());
                        entry.getValue().set(element);
                    }
                }
        );
    }
}
