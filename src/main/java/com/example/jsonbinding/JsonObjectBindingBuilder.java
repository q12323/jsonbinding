package com.example.jsonbinding;

public interface JsonObjectBindingBuilder {

    JsonObjectBindingBuilder field(String name, JsonBinding codec);

    JsonBinding build();
}
