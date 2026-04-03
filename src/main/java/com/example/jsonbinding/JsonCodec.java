package com.example.jsonbinding;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface JsonCodec<T> {

    JsonElement encode(T value);

    T decode(JsonElement value);

    JsonCodec<Boolean> BOOL = of(JsonPrimitive::new, JsonElement::getAsBoolean);
    JsonCodec<Integer> INT = of(JsonPrimitive::new, JsonElement::getAsInt);
    JsonCodec<String> STRING = of(JsonPrimitive::new, JsonElement::getAsString);
    JsonCodec<Double> DOUBLE = of(JsonPrimitive::new, JsonElement::getAsDouble);

    static <T> JsonCodec<T> of(Function<T, JsonElement> encoder, Function<JsonElement, T> decoder) {
        return new Impl<>(encoder, decoder);
    }

    static <E extends Enum<E>> JsonCodec<E> enumCodec(Function<String, E> valueOf) {
        return of(
                e -> new JsonPrimitive(e.name()),
                json -> valueOf.apply(json.getAsString())
        );
    }

    static <O, T> Field<O, T> field(String name, Function<O, T> getter, JsonCodec<T> codec) {
        return new Field<>(name, getter, codec);
    }

    static <O, T> Element<O, T> element(Function<O, T> getter, JsonCodec<T> codec) {
        return new Element<>(getter, codec);
    }

    static <T> JsonCodec<List<T>> list(JsonCodec<T> codec) {
        return JsonCodec.of(
                list -> list.stream()
                        .map(codec::encode)
                        .collect(() -> new JsonArray(list.size()), JsonArray::add, JsonArray::addAll),
                json -> json.getAsJsonArray().asList()
                        .stream()
                        .map(codec::decode)
                        .toList()
        );
    }

    static <T> JsonCodec<Map<String, T>> map(JsonCodec<T> codec) {
        return of(
                map -> {
                    JsonObject object = new JsonObject();
                    map.forEach((key, value) -> object.add(key, codec.encode(value)));
                    return object;
                },
                json -> {
                    JsonObject object = json.getAsJsonObject();
                    return object.entrySet().stream()
                            .map(entry ->
                                    Map.entry(entry.getKey(), codec.decode(entry.getValue())))
                            .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
                }
        );
    }

    static <T, F0> JsonCodec<T> object(Function<F0, T> constructor, Field<T, F0> field0) {
        return of(
                data -> {
                    JsonObject object = new JsonObject();
                    F0 f0 = field0.getter.apply(data);
                    object.add(field0.name, field0.codec.encode(f0));
                    return object;
                },
                json -> {
                    JsonObject obj = json.getAsJsonObject();
                    F0 f0 = field0.codec.decode(obj.get(field0.name));
                    return constructor.apply(f0);
                }
        );
    }

    static <T, F0, F1> JsonCodec<T> object(BiFunction<F0, F1, T> constructor, Field<T, F0> field0, Field<T, F1> field1) {
        return of(
                data -> {
                    JsonObject object = new JsonObject();
                    F0 f0 = field0.getter.apply(data);
                    object.add(field0.name, field0.codec.encode(f0));
                    F1 f1 = field1.getter.apply(data);
                    object.add(field1.name, field1.codec.encode(f1));
                    return object;
                },
                json -> {
                    JsonObject obj = json.getAsJsonObject();
                    F0 f0 = field0.codec.decode(obj.get(field0.name));
                    F1 f1 = field1.codec.decode(obj.get(field1.name));
                    return constructor.apply(f0, f1);
                }
        );
    }

    static <T, F0, F1, F2> JsonCodec<T> object(Function3<F0, F1, F2, T> constructor, Field<T, F0> field0, Field<T, F1> field1, Field<T, F2> field2) {
        return of(
                data -> {
                    JsonObject object = new JsonObject();
                    F0 f0 = field0.getter.apply(data);
                    object.add(field0.name, field0.codec.encode(f0));
                    F1 f1 = field1.getter.apply(data);
                    object.add(field1.name, field1.codec.encode(f1));
                    F2 f2 = field2.getter.apply(data);
                    object.add(field2.name, field2.codec.encode(f2));
                    return object;
                },
                json -> {
                    JsonObject obj = json.getAsJsonObject();
                    F0 f0 = field0.codec.decode(obj.get(field0.name));
                    F1 f1 = field1.codec.decode(obj.get(field1.name));
                    F2 f2 = field2.codec.decode(obj.get(field2.name));
                    return constructor.apply(f0, f1, f2);
                }
        );
    }

    static <T, E0> JsonCodec<T> array(Function<E0, T> constructor, Element<T, E0> element0) {
        return of(
                data -> {
                    JsonArray array = new JsonArray(1);
                    E0 e0 = element0.getter.apply(data);
                    array.add(element0.codec.encode(e0));
                    return array;
                },
                json -> {
                    JsonArray arr = json.getAsJsonArray();
                    E0 e0 = element0.codec.decode(arr.get(0));
                    return constructor.apply(e0);
                }
        );
    }

    static <T, E0, E1> JsonCodec<T> array(BiFunction<E0, E1, T> constructor, Element<T, E0> element0, Element<T, E1> element1) {
        return of(
                data -> {
                    JsonArray array = new JsonArray(2);
                    E0 e0 = element0.getter.apply(data);
                    array.add(element0.codec.encode(e0));
                    E1 e1 = element1.getter.apply(data);
                    array.add(element1.codec.encode(e1));
                    return array;
                },
                json -> {
                    JsonArray arr = json.getAsJsonArray();
                    E0 e0 = element0.codec.decode(arr.get(0));
                    E1 e1 = element1.codec.decode(arr.get(1));
                    return constructor.apply(e0, e1);
                }
        );
    }

    static <T, E0, E1, E2> JsonCodec<T> array(Function3<E0, E1, E2, T> constructor, Element<T, E0> element0, Element<T, E1> element1, Element<T, E2> element2) {
        return of(
                data -> {
                    JsonArray array = new JsonArray(3);
                    E0 e0 = element0.getter.apply(data);
                    array.add(element0.codec.encode(e0));
                    E1 e1 = element1.getter.apply(data);
                    array.add(element1.codec.encode(e1));
                    E2 e2 = element2.getter.apply(data);
                    array.add(element2.codec.encode(e2));
                    return array;
                },
                json -> {
                    JsonArray arr = json.getAsJsonArray();
                    E0 e0 = element0.codec.decode(arr.get(0));
                    E1 e1 = element1.codec.decode(arr.get(1));
                    E2 e2 = element2.codec.decode(arr.get(2));
                    return constructor.apply(e0, e1, e2);
                }
        );
    }

    record Field<O, T>(String name, Function<O, T> getter, JsonCodec<T> codec) {}

    record Element<O, T>(Function<O, T> getter, JsonCodec<T> codec) {}

    record Impl<T>(Function<T, JsonElement> encoder, Function<JsonElement, T> decoder) implements JsonCodec<T> {
        @Override
        public JsonElement encode(T value) {
            return encoder.apply(value);
        }

        @Override
        public T decode(JsonElement value) {
            return decoder.apply(value);
        }
    }
}
