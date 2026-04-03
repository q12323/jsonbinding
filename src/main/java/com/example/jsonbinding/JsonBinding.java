package com.example.jsonbinding;

import com.google.gson.JsonElement;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface JsonBinding {

    JsonElement get();

    void set(JsonElement jsonElement);

    static JsonBinding of(Supplier<JsonElement> getter, Consumer<JsonElement> setter) {
        return new Impl(getter, setter);
    }

    static <T> JsonBinding of(Supplier<T> getter, Consumer<T> setter, JsonCodec<T> codec) {
        return of(
                () -> codec.encode(getter.get()),
                json -> setter.accept(codec.decode(json))
        );
    }

    static JsonObjectBindingBuilder objectBuilder() {
        return new JsonObjectBindingBuilderImpl();
    }

    static JsonArrayBindingBuilder arrayBuilder() {
        return new JsonArrayBindingBuilderImpl();
    }

    static JsonBinding ofInt(Supplier<Integer> getter, Consumer<Integer> setter) {
        return of(getter, setter, JsonCodec.INT);
    }

    static JsonBinding ofBool(Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return of(getter, setter, JsonCodec.BOOL);
    }

    static JsonBinding ofString(Supplier<String> getter, Consumer<String> setter) {
        return of(getter, setter, JsonCodec.STRING);
    }

    static JsonBinding ofDouble(Supplier<Double> getter, Consumer<Double> setter) {
        return of(getter, setter, JsonCodec.DOUBLE);
    }

    static <T> JsonBinding ofList(Supplier<List<T>> getter, Consumer<List<T>> setter, JsonCodec<T> codec) {
        return of(getter, setter, JsonCodec.list(codec));
    }

    static <T> JsonBinding ofMap(Supplier<Map<String, T>> getter, Consumer<Map<String, T>> setter, JsonCodec<T> codec) {
        return of(getter, setter, JsonCodec.map(codec));
    }

    record Impl(Supplier<JsonElement> getter, Consumer<JsonElement> setter) implements JsonBinding {
        @Override
        public JsonElement get() {
            return getter.get();
        }

        @Override
        public void set(JsonElement jsonElement) {
            setter.accept(jsonElement);
        }
    }
}
