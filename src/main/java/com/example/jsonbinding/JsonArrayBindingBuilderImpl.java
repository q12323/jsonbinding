package com.example.jsonbinding;

import com.google.gson.JsonArray;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class JsonArrayBindingBuilderImpl implements JsonArrayBindingBuilder {
    private final List<JsonBinding> codecs = new ArrayList<>();
    @Override
    public JsonArrayBindingBuilder append(JsonBinding codec) {
        codecs.add(codec);
        return this;
    }

    @Override
    public JsonBinding build() {
        var codecs = List.copyOf(this.codecs);

        return JsonBinding.of(
                () -> codecs.stream()
                        .map(JsonBinding::get)
                        .collect(() -> new JsonArray(codecs.size()), JsonArray::add, JsonArray::addAll),
                json -> {
                    var array = json.getAsJsonArray();
                    IntStream.range(0, codecs.size())
                            .forEach(i -> codecs.get(i).set(array.get(i)));
                }
        );
    }
}
