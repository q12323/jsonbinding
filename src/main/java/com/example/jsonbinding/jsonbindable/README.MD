```java
public static void main(String[] args) {
    class Point implements JsonBindable {
        double x, y, z;

        @Override
        public JsonBinding bind() {
            return JsonBinding.objectBuilder()
                    .field("x", JsonBinding.ofDouble(() -> x, v -> x = v))
                    .field("y", JsonBinding.ofDouble(() -> y, v -> y = v))
                    .field("z", JsonBinding.ofDouble(() -> z, v -> z = v))
                    .build();
        }
    }

    Root root = new Root();
    Point p1 = new Point();
    Point p2 = new Point();
    root.register(PropertyPath.fromString("misc.p1"), p1);
    root.register(PropertyPath.fromString("misc.p2"), p2);

    JsonBinding rootBinding = root.bind();
    JsonElement json = rootBinding.get();
    System.out.println(json);
    json.getAsJsonObject()
            .getAsJsonObject("misc")
            .getAsJsonObject("p1")
            .add("x", JsonParser.parseString("50"));

    rootBinding.set(json);
    json = rootBinding.get();
    System.out.println(json);

    json.getAsJsonObject()
            .getAsJsonObject("misc")
            .getAsJsonObject("p2")
            .add("y", JsonParser.parseString("true"));
    try {
        rootBinding.set(json);
    } catch (Exception e) {
        System.out.println("exception caught: " + e);
    }

    json = rootBinding.get();

    System.out.println(json);
}
```
output:
```
{"misc":{"p1":{"x":0.0,"y":0.0,"z":0.0},"p2":{"x":0.0,"y":0.0,"z":0.0}}}
{"misc":{"p1":{"x":50.0,"y":0.0,"z":0.0},"p2":{"x":0.0,"y":0.0,"z":0.0}}}
exception caught: java.lang.NumberFormatException: For input string: "true"
{"misc":{"p1":{"x":50.0,"y":0.0,"z":0.0},"p2":{"x":0.0,"y":0.0,"z":0.0}}}
```