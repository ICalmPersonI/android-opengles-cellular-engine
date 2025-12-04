package com.calmperson.deserializer;

import java.nio.ByteBuffer;

public interface Deserializer<T> {
    T deserialize(ByteBuffer buffer);
}
