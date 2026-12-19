package com.mohgworks.dramaticdoors.block;

import net.minecraft.util.StringRepresentable;

/** Which third of a tall door a block is. */
public enum TripleBlockPart implements StringRepresentable {
    UPPER("upper"),
    MIDDLE("middle"),
    LOWER("lower");

    private final String name;

    TripleBlockPart(String name) {
        this.name = name;
    }

    /** How many blocks above the lower third this part sits. */
    public int offset() {
        return switch (this) {
            case LOWER -> 0;
            case MIDDLE -> 1;
            case UPPER -> 2;
        };
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
