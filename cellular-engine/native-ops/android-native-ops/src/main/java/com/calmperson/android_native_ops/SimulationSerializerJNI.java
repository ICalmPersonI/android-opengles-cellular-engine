package com.calmperson.android_native_ops;

import com.calmperson.api.simulation.Simulation;
import com.calmperson.serializer.Serializer;

import java.nio.ByteBuffer;

public class SimulationSerializerJNI implements Serializer<Simulation> {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native ByteBuffer serialize(Simulation simulation);
}
