package com.calmperson.cellularengine.doublebuffer;

import com.calmperson.cellularengine.contoller.PendingCell;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public abstract class DoubleBuffer<T> implements DoubleBufferValueProvider<T> {

    public abstract T getCurrent();
    protected abstract void setCurrent(T t);
    protected abstract T getNext();
    protected abstract void setNext(T t);

    public abstract void update(long[] coordinates);
    public abstract void update(long[] coordinates, ObjectArrayList<PendingCell> additional);

    protected void swap() {
        T temp = getCurrent();
        setCurrent(getNext());
        setNext(temp);
    }

}
