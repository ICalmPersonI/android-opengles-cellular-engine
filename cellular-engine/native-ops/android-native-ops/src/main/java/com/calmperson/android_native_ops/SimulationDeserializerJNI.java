package com.calmperson.android_native_ops;

import com.calmperson.api.simulation.Simulation;
import com.calmperson.deserializer.Deserializer;

import java.nio.ByteBuffer;

public class SimulationDeserializerJNI implements Deserializer<Simulation> {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native Simulation deserialize(ByteBuffer buffer);
}
