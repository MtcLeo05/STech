package com.leo.stech.data;

import com.leo.stech.misc.IOMode;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

import java.util.HashMap;
import java.util.Map;

public record FaceConfiguration(Map<Direction, IOMode> conf) {

    public static final Codec<FaceConfiguration> CODEC = RecordCodecBuilder.create(inst ->
        inst.group(
            Codec.unboundedMap(Direction.CODEC, StringRepresentable.fromEnum(IOMode::values)).fieldOf("conf").forGetter(FaceConfiguration::conf)
        ).apply(inst, FaceConfiguration::new)
    );

    public FaceConfiguration() {
        this(Map.of());
    }

    public FaceConfiguration replaceValue(Direction dir, IOMode m) {
        Map<Direction, IOMode> newM = new HashMap<>(conf);
        newM.replace(dir, m);
        return new FaceConfiguration(newM);
    }
}
