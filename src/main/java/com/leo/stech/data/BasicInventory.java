package com.leo.stech.data;

import com.leo.stech.misc.IOMode;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

public record BasicInventory(List<ItemStack> slots, Map<String, IOMode> conf) {
    public static final BasicInventory EMPTY = new BasicInventory(List.of(), Map.of());

    public static final Codec<BasicInventory> CODEC = RecordCodecBuilder.create(inst ->
        inst.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("inventory").forGetter(BasicInventory::slots),
            Codec.unboundedMap(Codec.STRING, StringRepresentable.fromEnum(IOMode::values)).fieldOf("conf").forGetter(BasicInventory::conf)
        ).apply(inst, BasicInventory::new)
    );

}
