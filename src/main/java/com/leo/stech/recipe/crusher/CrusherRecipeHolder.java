package com.leo.stech.recipe.crusher;

import com.leo.stech.STConstants;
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
        RECIPES.add(
            new CrusherRecipe(STConstants.modLoc("test_recipe"), new ItemStack(Items.OAK_LOG), new ItemStack(Items.OAK_PLANKS, 4), 0)
        );
    }
}
