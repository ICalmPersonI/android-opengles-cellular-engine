package com.calmperson.api.serializer;

import java.nio.ByteBuffer;

public interface Serializer<T> {
    ByteBuffer serialize(T obj);
}
