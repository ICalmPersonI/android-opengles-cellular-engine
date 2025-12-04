package com.calmperson.android_native_ops;

import com.calmperson.data_pesiter.DataPersister;

import java.nio.ByteBuffer;

public class DataPersisterJNI implements DataPersister {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native void persist(ByteBuffer buffer);

    @Override
    public native ByteBuffer retrieve();

}
