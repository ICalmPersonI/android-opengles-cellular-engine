package com.calmperson.native_ops;

import com.calmperson.rule.Instruction;
import com.calmperson.rule.api.Rule;

import java.util.List;

public class RuleInstance implements Rule {

    static {
        System.loadLibrary("android_native_ops");
    }

    private final long handle;

    public RuleInstance(List<Instruction> instructions) {
        this.handle = create(instructions.stream().toArray(Instruction[]::new));
    }

    @Override
    public long getHandle() {
        return handle;
    }

    @Override
    public void destroy() {
        destroy(handle);
    }

    private native long create(Instruction[] instructions);
    private native void destroy(long handle);
}
