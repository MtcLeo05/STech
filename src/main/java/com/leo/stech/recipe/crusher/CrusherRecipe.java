package com.leo.stech.recipe.crusher;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record CrusherRecipe(ResourceLocation id, ItemStack input, ItemStack output, int tier) {
}
