package com.calmperson.android_native_ops;

import com.calmperson.api.scene.SimulationBounds;
import com.calmperson.serializer.Serializer;

import java.nio.ByteBuffer;

public class SimulationBoundsSerializerJNI implements Serializer<SimulationBounds> {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native ByteBuffer serialize(SimulationBounds simulationBounds);
}
