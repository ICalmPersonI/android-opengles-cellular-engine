package com.calmperson.serializer;

import java.nio.ByteBuffer;

public interface Deserializer<T> {
    T deserialize(ByteBuffer buffer);
}
