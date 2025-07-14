package com.leo.stech.misc;

import net.minecraft.util.StringRepresentable;

public enum IOMode implements StringRepresentable {
    Input,
    Output,
    None;

    @Override
    public String getSerializedName() {
        return this.toString().toLowerCase();
    }

    public IOMode cycle(boolean reverse) {
        if(reverse) {
            return switch (this) {
                case Output -> Input;
                case None -> Output;
                case Input -> None;
            };
        }

        return switch (this) {
            case Input -> Output;
            case Output -> None;
            case None -> Input;
        };
    }

    public boolean canInsert() {
        return this == Input;
    }

    public boolean canExtract() {
        return this == Output;
    }
}
