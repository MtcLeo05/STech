package com.leo.stech.block.base;

import com.leo.stech.STech;
import com.leo.stech.init.BlockRegistry;
import com.leo.stech.init.STAttachmentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = STech.MODID)
public class BlockHandler {

    @SubscribeEvent
    public static void useItemOn(UseItemOnBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        ItemStack stack = event.getItemStack();
        BlockPos pos = event.getPos();
        Player player = event.getPlayer();
        Direction face = event.getFace() != null ? event.getFace() : Direction.UP;

        if (!stack.is(Items.POISONOUS_POTATO)) return;
        if (!stack.has(DataComponents.CUSTOM_MODEL_DATA) || !stack.has(DataComponents.CUSTOM_NAME)) return;

        CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        BlockDefinition block = BlockRegistry.fromInt(data.value());

        if (block == null) return;

        if (BlockHandler.checkNearbyBlocks(player, pos.relative(face), level, 0.5f)) return;

        spawnBlockGFX((ServerPlayer) player, stack, block, pos, face, level);
        spawnBlockInteraction((ServerPlayer) player, block, pos, face, level);

        if (!player.isCreative()) stack.shrink(1);
        player.getCooldowns().addCooldown(stack.getItem(), 5);
        event.setCanceled(true);
    }

    private static void spawnBlockGFX(ServerPlayer player, ItemStack item, BlockDefinition block, BlockPos pos, Direction face, ServerLevel level) {
        CompoundTag displayTag = new CompoundTag();
        displayTag.putString("id", "minecraft:item_display");

        Display.ItemDisplay display = (Display.ItemDisplay) EntityType.loadEntityRecursive(displayTag, level, (entity -> {
            entity.moveTo(pos.relative(face).getCenter());
            return entity;
        }));

        display.getSlot(0).set(item);

        Rotation rot = switch (player.getNearestViewDirection()) {
            case DOWN, UP, NORTH -> Rotation.NONE;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            case EAST -> Rotation.CLOCKWISE_90;
        };

        display.rotate(rot);

        float rotF = switch (player.getNearestViewDirection()) {
            case DOWN, UP, NORTH -> 0;
            case SOUTH -> 180;
            case WEST -> -90;
            case EAST -> 90;
        };

        display.absRotateTo(rotF, 0);

        display.setData(STAttachmentTypes.CUSTOM_BLOCK_ID, block.id());
        display.setCustomNameVisible(false);

        level.addFreshEntity(display);
    }

    private static void spawnBlockInteraction(ServerPlayer player, BlockDefinition block, BlockPos pos, Direction face, ServerLevel level) {
        CompoundTag intTag = new CompoundTag();
        intTag.putString("id", "minecraft:interaction");
        intTag.putFloat("width", 1);
        intTag.putFloat("height", 1);

        Interaction interaction = (Interaction) EntityType.loadEntityRecursive(intTag, level, (entity -> {
            entity.moveTo(pos.relative(face).getCenter().add(0, -0.5f, 0));
            return entity;
        }));

        interaction.setData(STAttachmentTypes.CUSTOM_BLOCK_ID, block.id());
        interaction.setCustomNameVisible(false);

        level.addFreshEntity(interaction);
        block.onPlace(interaction, player, player.serverLevel(), player.getNearestViewDirection());
    }

    public static boolean checkNearbyBlocks(Entity entity, BlockPos pos, ServerLevel level, float radius) {
        return !level.getEntities(entity, new AABB(pos).inflate(radius), e -> e instanceof Display.ItemDisplay).isEmpty();
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Interaction interaction)) return;
        if (!(interaction.level() instanceof ServerLevel level)) return;
        if (!interaction.hasData(STAttachmentTypes.CUSTOM_BLOCK_ID)) return;

        BlockDefinition block = BlockRegistry.blockFromId(interaction.getData(STAttachmentTypes.CUSTOM_BLOCK_ID));

        if (block == null) return;
        block.tick(interaction, level);
    }

    @SubscribeEvent
    public static void onLeftClickEntity(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof Interaction interaction)) return;
        if (!interaction.hasData(STAttachmentTypes.CUSTOM_BLOCK_ID)) return;

        String blockId = interaction.getData(STAttachmentTypes.CUSTOM_BLOCK_ID);
        Display.ItemDisplay first = (Display.ItemDisplay) player.serverLevel().getEntities(interaction, new AABB(interaction.blockPosition()).inflate(0.5f),
            e -> e instanceof Display.ItemDisplay && e.hasData(STAttachmentTypes.CUSTOM_BLOCK_ID) && e.getData(STAttachmentTypes.CUSTOM_BLOCK_ID).equals(blockId)).getFirst();

        BlockDefinition block = BlockRegistry.blockFromId(interaction.getData(STAttachmentTypes.CUSTOM_BLOCK_ID));

        if (block != null) {
            block.onBreak(interaction, player, player.serverLevel(), player.getNearestViewDirection());
        }

        if (first != null) first.discard();
        interaction.discard();
    }

    @SubscribeEvent
    public static void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof Interaction interaction)) return;
        if (!interaction.hasData(STAttachmentTypes.CUSTOM_BLOCK_ID)) return;

        BlockDefinition block = BlockRegistry.blockFromId(interaction.getData(STAttachmentTypes.CUSTOM_BLOCK_ID));

        if (block == null) return;
        block.interact(interaction, player, player.serverLevel(), player.getNearestViewDirection());
    }
}
