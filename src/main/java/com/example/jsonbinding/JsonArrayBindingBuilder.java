package com.example.jsonbinding;

public interface JsonArrayBindingBuilder {

    JsonArrayBindingBuilder append(JsonBinding codec);

    JsonBinding build();
}
