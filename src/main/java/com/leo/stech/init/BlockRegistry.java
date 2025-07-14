package com.leo.stech.init;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.leo.stech.STech;
import com.leo.stech.block.base.BlockDefinition;
import com.leo.stech.block.impl.CrusherBlock;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class BlockRegistry {

    private static final int MODEL_OFFSET = 698054;

    private static final BiMap<Integer, BlockDefinition> BLOCKS = HashBiMap.create();

    public static void init() {
        registerBlock(new CrusherBlock("crusher_1", Component.translatable("stech.block.crusher_1"), 1));
        registerBlock(new CrusherBlock("crusher_2", Component.translatable("stech.block.crusher_2"), 2));
        registerBlock(new CrusherBlock("crusher_3", Component.translatable("stech.block.crusher_3"), 3));
    }

    public static void registerBlock(BlockDefinition block) {
        for (int i = MODEL_OFFSET; ; i++) {
            if (BlockRegistry.fromInt(i) == null) {
                BLOCKS.put(i, block);
                STech.LOGGER.info("[STech - Block Registration]: Registering block with id: {} to int {}", block.id(), i);
                break;
            }
        }
    }

    public static @Nullable BlockDefinition fromInt(int i) {
        if (BLOCKS.containsKey(i)) return BLOCKS.get(i);

        return null;
    }

    public static int fromBlock(String block) {
        Optional<Map.Entry<Integer, BlockDefinition>> first = BLOCKS.entrySet().stream().filter((e) -> e.getValue().id().equals(block)).findFirst();

        if(first.isEmpty()) return -1;

        return first.get().getKey();
    }

    public static @Nullable BlockDefinition blockFromId(String block) {
        return fromInt(fromBlock(block));
    }
}
