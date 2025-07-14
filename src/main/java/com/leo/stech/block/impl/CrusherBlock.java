package com.leo.stech.block.impl;

import com.leo.stech.data.BasicInventory;
import com.leo.stech.init.STAttachmentTypes;
import com.leo.stech.recipe.crusher.CrusherRecipe;
import com.leo.stech.recipe.crusher.CrusherRecipeHolder;
import com.leo.stech.util.ItemUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class CrusherBlock extends BasicMachineBlock {

    private static final int[] speed = {
        180,
        80,
        20
    };
    private final int tier;

    public CrusherBlock(String id, Component name, int tier) {
        super(id, name);
        this.tier = tier;
    }

    @Override
    public void tick(Interaction entity, ServerLevel level) {
        super.tick(entity, level);

        if(entity.tickCount % speed[tier - 1] != 0) return;

        BasicInventory inventory = entity.getData(STAttachmentTypes.INVENTORY);

        ItemStack input = inventory.slots().get(0);
        ItemStack output = inventory.slots().get(1);

        if (input.isEmpty()) return;

        Optional<CrusherRecipe> first = CrusherRecipeHolder.RECIPES.stream().filter(r ->
            ItemStack.isSameItemSameComponents(r.input(), input) && input.getCount() >= r.input().getCount() && r.tier() <= this.tier
        ).findFirst();

        if(first.isEmpty()) return;

        CrusherRecipe recipe = first.get();

        if (!ItemUtil.emptyOrSameItemSameStackLowerCount(recipe.output(), output)) return;

        input.shrink(recipe.input().getCount());
        output = recipe.output().copyWithCount(output.getCount() + recipe.output().getCount());

        inventory.slots().set(0, input);
        inventory.slots().set(1, output);

        entity.setData(STAttachmentTypes.INVENTORY, inventory);
    }
}
