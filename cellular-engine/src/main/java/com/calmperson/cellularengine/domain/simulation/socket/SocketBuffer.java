package com.calmperson.cellularengine.domain.simulation.socket;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

public class SocketBuffer implements Immutable {

    protected byte[] buffer;

    protected SocketBuffer(int size) {
        this.buffer = new byte[size];
    }

    public int get(int index) {
        return buffer[index];
    }

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        this.buffer = ((SocketBuffer) mutable).buffer;
    }

}
