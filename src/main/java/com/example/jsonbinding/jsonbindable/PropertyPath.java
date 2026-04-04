package com.example.jsonbinding.jsonbindable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * <pre><code>
 *  PropertyPath.fromString("misc.user.point")
 *  {
 *      "misc": {
 *          "user": {
 *              "point": {...}
 *          }
 *      }
 *  }
 * </code></pre>
 */
public final class PropertyPath {
    private final List<String> names;

    public static PropertyPath of(List<String> names) {
        boolean hasIllegalName = names.stream().anyMatch(PropertyPath::isIllegalName);
        if (hasIllegalName) {
            throw new IllegalArgumentException();
        }
        return new PropertyPath(List.copyOf(names));
    }

    public static PropertyPath of(String... names) {
        boolean hasIllegalName = Arrays.stream(names).anyMatch(PropertyPath::isIllegalName);
        if (hasIllegalName) {
            throw new IllegalArgumentException();
        }
        return new PropertyPath(List.of(names));
    }

    public static PropertyPath fromString(String namespace) {
        return of(namespace.split("\\."));
    }

    private PropertyPath(List<String> names) {
        this.names = names;
    }

    public List<String> asList() {
        return names;
    }

    @Override
    public String toString() {
        return String.join(".", names);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PropertyPath propertyPath = (PropertyPath) o;
        return Objects.equals(names, propertyPath.names);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(names);
    }

    private static boolean isIllegalName(String name) {
        if (name == null || name.isEmpty()) return true;
        return !name.chars()
                .allMatch(Character::isLetterOrDigit);
    }
}
