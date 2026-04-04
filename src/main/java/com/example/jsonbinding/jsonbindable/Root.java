package com.example.jsonbinding.jsonbindable;

import com.example.jsonbinding.JsonBinding;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Root implements JsonBindable {
    private final Map<PropertyPath, JsonBindable> bindableMap = new LinkedHashMap<>();

    public void register(PropertyPath propertyPath, JsonBindable bindable) {
        List<String> names = propertyPath.asList();

        PropertyPath conflict = IntStream.rangeClosed(1, names.size())
                .mapToObj(i -> PropertyPath.of(names.subList(0, i)))
                .filter(bindableMap::containsKey)
                .findFirst()
                .orElse(null);

        if (conflict != null) {
            throw new IllegalArgumentException(
                    String.format("Namespace '%s' conflicts with already registered namespace '%s'",
                            propertyPath, conflict)
            );
        }

        bindableMap.put(propertyPath, bindable);
    }

    // by claude
    @Override
    public JsonBinding bind() {
        return buildObject(
                bindableMap.entrySet().stream()
                        .map(e -> Map.entry(e.getKey(), e.getValue().bind()))
        );
    }

    private static JsonBinding buildObject(Stream<Map.Entry<PropertyPath, JsonBinding>> bindings) {
        var builder = JsonBinding.objectBuilder();

        bindings
                .collect(Collectors.groupingBy(
                        e -> e.getKey().asList().getFirst(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ))
                .forEach((firstName, group) -> {
                    if (group.getFirst().getKey().asList().size() == 1) {
                        // depth == 1 → 반드시 leaf
                        builder.field(firstName, group.getFirst().getValue());
                    } else {
                        // depth >= 2 → 첫 번째 이름을 제거하고 재귀
                        Stream<Map.Entry<PropertyPath, JsonBinding>> children = group.stream()
                                .map(e -> Map.entry(
                                        PropertyPath.of(e.getKey().asList().subList(1, e.getKey().asList().size())),
                                        e.getValue()
                                ));
                        builder.field(firstName, buildObject(children));
                    }
                });

        return builder.build();
    }

    @Override
    public String toString() {
        return "Root{" +
                "bindableMap=" + bindableMap +
                '}';
    }
}
