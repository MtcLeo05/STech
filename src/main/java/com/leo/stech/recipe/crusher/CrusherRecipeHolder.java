package com.leo.stech.recipe.crusher;

import com.leo.stech.STConstants;
import com.leo.stech.util.ItemUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class CrusherRecipeHolder {

    /**
     * Unfortunately, recipes are Client and Server, so I have to do it manually like this
     */
    public static final List<CrusherRecipe> RECIPES = new ArrayList<>();

    static {
        RECIPES.add(new CrusherRecipe(STConstants.modLoc("crushed_iron"), new ItemStack(Items.RAW_IRON), ItemUtil.makeUsableItem(Component.translatable("stech.item.crushed_iron"), 500000, 2), 1));
        RECIPES.add(new CrusherRecipe(STConstants.modLoc("crushed_gold"), new ItemStack(Items.RAW_GOLD), ItemUtil.makeUsableItem(Component.translatable("stech.item.crushed_gold"), 500001, 2), 1));
        RECIPES.add(new CrusherRecipe(STConstants.modLoc("crushed_copper"), new ItemStack(Items.RAW_IRON), ItemUtil.makeUsableItem(Component.translatable("stech.item.crushed_copper"), 500002, 2), 1));
    }
}
