package com.calmperson.cellularengine.domain.simulation.socket;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;

public class MutableSocketBuffer extends SocketBuffer implements Mutable {

    MutableSocketBuffer(int size) {
        super(size);
    }

    public void put(int index, byte value) {
        this.buffer[index] = value;
    }

    public void clear() {
        Arrays.fill(this.buffer, (byte) -1);
    }
}
