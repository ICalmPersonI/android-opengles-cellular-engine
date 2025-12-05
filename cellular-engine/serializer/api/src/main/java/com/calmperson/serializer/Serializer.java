package com.calmperson.serializer;

import java.nio.ByteBuffer;

public interface Serializer<T> {
    ByteBuffer serialize(T obj);
}
