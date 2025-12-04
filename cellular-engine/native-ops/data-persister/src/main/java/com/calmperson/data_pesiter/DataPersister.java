package com.calmperson.data_pesiter;

import java.nio.ByteBuffer;

public interface DataPersister {
    void persist(ByteBuffer buffer);
    ByteBuffer retrieve();
}
