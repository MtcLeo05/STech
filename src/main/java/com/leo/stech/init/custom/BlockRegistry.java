package com.leo.stech.init.custom;

import com.leo.stech.STech;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(modid = STech.MODID)
public class BlockRegistry {

    private static final int MODEL_OFFSET = 698054;

    public static void init() {

    }

    @SubscribeEvent
    public static void useItemOn(UseItemOnBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        ItemStack stack = event.getItemStack();
        BlockPos pos = event.getPos();
        Player player = event.getPlayer();
        Direction face = event.getFace() != null ? event.getFace() : Direction.UP;

        if (!stack.is(Items.STICK)) return;
        if (!stack.has(DataComponents.CUSTOM_MODEL_DATA) || !stack.has(DataComponents.CUSTOM_NAME)) return;

        Component name = stack.get(DataComponents.CUSTOM_NAME);
        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (data.value() != 1) return;

        CompoundTag displayTag = new CompoundTag();
        displayTag.putString("id", "minecraft:item_display");

        Display.ItemDisplay display = (Display.ItemDisplay) EntityType.loadEntityRecursive(displayTag, level, (entity -> {
            entity.moveTo(pos.relative(face).getCenter());
            return entity;
        }));

        display.getSlot(0).set(stack);
        display.setCustomName(name);
        display.setCustomNameVisible(false);

        level.addFreshEntity(display);

        CompoundTag intTag = new CompoundTag();
        intTag.putString("id", "minecraft:interaction");
        intTag.putFloat("width", 1);
        intTag.putFloat("height", 1);

        Interaction interaction = (Interaction) EntityType.loadEntityRecursive(intTag, level, (entity -> {
            entity.moveTo(pos.relative(face).getCenter());
            return entity;
        }));

        interaction.setCustomName(name);
        interaction.setCustomNameVisible(false);
        level.addFreshEntity(interaction);

        stack.shrink(1);
        player.getCooldowns().addCooldown(stack.getItem(), 5);
    }

    @SubscribeEvent
    public static void onLeftClickEntity(AttackEntityEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (!(event.getTarget() instanceof Interaction interaction)) return;

        Display.ItemDisplay first = (Display.ItemDisplay) level.getEntities(interaction, new AABB(interaction.blockPosition()).inflate(0.5f),
            e -> e instanceof Display.ItemDisplay && e.getCustomName() != null && e.getCustomName().equals(interaction.getCustomName())).getFirst();

        if (first != null) first.discard();
        interaction.discard();
    }
}
