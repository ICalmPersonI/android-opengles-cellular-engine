package com.calmperson.android_native_ops;

import com.calmperson.api.scene.SimulationBounds;
import com.calmperson.deserializer.Deserializer;

import java.nio.ByteBuffer;

public class SimulationBoundsDeserializerJNI implements Deserializer<SimulationBounds> {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native SimulationBounds deserialize(ByteBuffer buffer);

}
