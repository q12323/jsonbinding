package com.example.jsonbinding;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        record User(String name, int age) {
            public static final JsonCodec<User> CODEC = JsonCodec.object(
                    User::new,
                    JsonCodec.field("name", User::name, JsonCodec.STRING),
                    JsonCodec.field("age", User::age, JsonCodec.INT)
            );
            public static final JsonCodec<User> ARRAY_CODEC = JsonCodec.array(
                    User::new,
                    JsonCodec.element(User::name, JsonCodec.STRING),
                    JsonCodec.element(User::age, JsonCodec.INT)
            );
        }

        class MyObject {
            private String message = "hello";
            private List<User> users = List.of(
                    new User("weee", 14),
                    new User("Mike", 35)
            );

            public String getMessage() {
                return message;
            }

            public void setMessage(String message) {
                this.message = message;
            }

            public List<User> getUsers() {
                return users;
            }

            public void setUsers(List<User> users) {
                this.users = users;
            }
        }

        var myObject = new MyObject();

        JsonBinding objectBinding = JsonBinding.objectBuilder()
                .field("message", JsonBinding.ofString(myObject::getMessage, myObject::setMessage))
                .field("users", JsonBinding.ofList(myObject::getUsers, myObject::setUsers, User.CODEC))
                .build();

        JsonBinding arrayBinding = JsonBinding.arrayBuilder()
                .append(JsonBinding.ofString(myObject::getMessage, myObject::setMessage))
                .append(JsonBinding.ofList(myObject::getUsers, myObject::setUsers, User.ARRAY_CODEC))
                .build();

        System.out.println("objectBinding: " + objectBinding.get());
        System.out.println("arrayBinding: " + arrayBinding.get());
    }
}
