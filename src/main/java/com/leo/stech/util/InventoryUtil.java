package com.leo.stech.util;

import com.leo.stech.data.BasicInventory;
import com.leo.stech.data.FaceConfiguration;
import com.leo.stech.init.STAttachmentTypes;
import com.leo.stech.misc.IOMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InventoryUtil {

    public static void handleInventory(Interaction entity, ServerLevel level) {
        FaceConfiguration conf = entity.getData(STAttachmentTypes.FACE_CONFIGURATION);
        BasicInventory inv = entity.getData(STAttachmentTypes.INVENTORY);

        List<ItemStack> slots = new ArrayList<>(inv.slots());

        List<String> inputSlots = inv.conf().entrySet().stream().filter(e -> e.getValue().canInsert()).map(Map.Entry::getKey).toList();
        List<String> outputSlots = inv.conf().entrySet().stream().filter(e -> e.getValue().canExtract()).map(Map.Entry::getKey).toList();

        for (Map.Entry<Direction, IOMode> configEntry : conf.conf().entrySet()) {
            Direction dir = configEntry.getKey();
            IOMode mode = configEntry.getValue();

            if (mode.canInsert()) {
                handleAutoInput(entity, dir, level, inputSlots, slots);
                continue;
            }

            if(mode.canExtract()) {
                handleAutoOutput(entity, dir, level, outputSlots, slots);
            }
        }

        entity.setData(STAttachmentTypes.INVENTORY, new BasicInventory(slots, inv.conf()));
    }

    private static void handleAutoInput(Interaction entity, Direction dir, ServerLevel level, List<String> inputSlots, List<ItemStack> slots) {
        BlockPos relativePos = entity.blockPosition().relative(dir);

        IItemHandler itemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, relativePos, dir);

        if (itemHandler == null) return;

        int itemCapacity = itemHandler.getSlots();

        ItemStack item = null;

        for (int i = 0; i < itemCapacity; i++) {
            if (itemHandler.getStackInSlot(i).isEmpty()) continue;
            item = itemHandler.getStackInSlot(i);
            break;
        }

        if (item == null) return;

        for (String slot : inputSlots) {
            int i = Integer.parseInt(slot);
            ItemStack s = slots.get(i);

            if(!ItemUtil.emptyOrSameItemSameStackLowerCount(item, s, 1)) continue;

            if(s.isEmpty()) {
                slots.set(i, item.copyWithCount(1));
                item.shrink(1);
                break;
            }

            s.grow(1);
            item.shrink(1);

            break;
        }
    }


    private static void handleAutoOutput(Interaction entity, Direction dir, ServerLevel level, List<String> outputSlots, List<ItemStack> slots) {
        BlockPos relativePos = entity.blockPosition().relative(dir);

        if (level.getBlockEntity(relativePos) == null) return;

        IItemHandler itemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, relativePos, dir);

        if (itemHandler == null) return;

        ItemStack item = null;

        for (String sSlot : outputSlots) {
            ItemStack slot = slots.get(Integer.parseInt(sSlot));
            if(slot.isEmpty()) continue;
            item = slot;
            break;
        }

        if(item == null) return;

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack s = itemHandler.getStackInSlot(i);

            if(!ItemUtil.emptyOrSameItemSameStackLowerCount(item, s)) continue;

            if(s.isEmpty()) {
                itemHandler.insertItem(i, item.copyWithCount(1), false);
                item.shrink(1);
                break;
            }

            s.grow(1);
            item.shrink(1);
            break;
        }
    }
}
