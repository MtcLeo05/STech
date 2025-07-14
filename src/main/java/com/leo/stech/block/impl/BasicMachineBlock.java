package com.leo.stech.block.impl;

import com.leo.stech.block.base.BlockDefinition;
import com.leo.stech.data.BasicInventory;
import com.leo.stech.data.FaceConfiguration;
import com.leo.stech.init.BlockRegistry;
import com.leo.stech.init.STAttachmentTypes;
import com.leo.stech.misc.IOMode;
import com.leo.stech.util.InventoryUtil;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BasicMachineBlock extends BlockDefinition {
    public BasicMachineBlock(String id, Component name) {
        super(id, name);
    }

    @Override
    public void onPlace(Interaction entity, ServerPlayer player, ServerLevel level, Direction dir) {
        BasicInventory inv = new BasicInventory(
            List.of(ItemStack.EMPTY, ItemStack.EMPTY),
            Map.of("0", IOMode.Input, "1", IOMode.Output)
        );

        entity.setData(STAttachmentTypes.INVENTORY, inv);

        Map<Direction, IOMode> map = new HashMap<>();

        for (Direction value : Direction.values()) {
            map.put(value, IOMode.None);
        }

        FaceConfiguration conf = new FaceConfiguration(map);
        entity.setData(STAttachmentTypes.FACE_CONFIGURATION, conf);
    }

    @Override
    public void onBreak(Interaction entity, ServerPlayer player, ServerLevel level, Direction dir) {
        if (!player.isCreative()) {
            Vec3 pos = entity.position();

            ItemStack item = new ItemStack(Items.POISONOUS_POTATO);
            item.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(BlockRegistry.fromBlock(this.id())));
            item.set(DataComponents.CUSTOM_NAME, this.name());
            item.remove(DataComponents.FOOD);

            ItemEntity iE = new ItemEntity(player.serverLevel(), pos.x, pos.y, pos.z, item);
            player.serverLevel().addFreshEntity(iE);
        }

        BasicInventory data = entity.getData(STAttachmentTypes.INVENTORY);

        Container cont = new SimpleContainer(data.slots().toArray(new ItemStack[]{}));
        Containers.dropContents(level, entity.blockPosition().above(), cont);
    }

    @Override
    public void interact(Interaction entity, ServerPlayer player, ServerLevel level, Direction dir) {
        FaceConfiguration conf = entity.getData(STAttachmentTypes.FACE_CONFIGURATION);

        dir = dir.getOpposite();

        IOMode newMode = conf.conf().get(dir).cycle(player.isCrouching());

        entity.setData(STAttachmentTypes.FACE_CONFIGURATION, conf.replaceValue(dir, newMode));

        player.displayClientMessage(Component.translatable("stech.interaction.change_face", dir.toString(), newMode.toString()), true);
    }

    @Override
    public void tick(Interaction entity, ServerLevel level) {
        if (++entity.tickCount % 5 == 0) {
            return;
        }

        InventoryUtil.handleInventory(entity, level);
    }
}
