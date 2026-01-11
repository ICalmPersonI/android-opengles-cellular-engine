package com.calmperson.api.serializer;

import java.nio.ByteBuffer;

public interface Deserializer<T> {
    T deserialize(ByteBuffer buffer);
}
