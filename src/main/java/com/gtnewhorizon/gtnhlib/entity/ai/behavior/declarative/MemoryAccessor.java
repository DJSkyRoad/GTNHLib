package com.gtnewhorizon.gtnhlib.entity.ai.behavior.declarative;

import java.util.Optional;

import com.gtnewhorizon.gtnhlib.entity.ai.Brain;
import com.gtnewhorizon.gtnhlib.entity.ai.memory.MemoryModuleType;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.K1;

public final class MemoryAccessor<F extends K1, Value> {

    private final Brain<?> brain;
    private final MemoryModuleType<Value> memoryType;
    private final App<F, Value> value;

    public MemoryAccessor(Brain<?> brain, MemoryModuleType<Value> memoryType, App<F, Value> value) {
        this.brain = brain;
        this.memoryType = memoryType;
        this.value = value;
    }

    public App<F, Value> value() {
        return this.value;
    }

    public void set(Value value) {
        this.brain.setMemory(this.memoryType, Optional.of(value));
    }

    public void setOrErase(Optional<Value> value) {
        this.brain.setMemory(this.memoryType, value);
    }

    public void setWithExpiry(Value value, long timeToLive) {
        this.brain.setMemoryWithExpiry(this.memoryType, value, timeToLive);
    }

    public void erase() {
        this.brain.eraseMemory(this.memoryType);
    }
}
