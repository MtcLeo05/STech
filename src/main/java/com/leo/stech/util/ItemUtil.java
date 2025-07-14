package com.leo.stech.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;

public class ItemUtil {

    public static boolean emptyOrSameItemSameStackLowerCount(ItemStack test, ItemStack base) {
        boolean matchItem = ItemStack.isSameItemSameComponents(test, base);
        boolean matchCount = test.getMaxStackSize() >= base.getCount() + test.getCount();

        return test.isEmpty() || base.isEmpty() || (matchItem && matchCount);
    }

    public static boolean emptyOrSameItemSameStackLowerCount(ItemStack test, ItemStack base, int count) {
        boolean matchItem = ItemStack.isSameItemSameComponents(test, base);
        boolean matchCount = test.getMaxStackSize() >= base.getCount() + count;

        return test.isEmpty() || base.isEmpty() || (matchItem && matchCount);
    }

    public static ItemStack makeUsableItem(Component name, int customItemModel, int count) {
        ItemStack item = new ItemStack(Items.POISONOUS_POTATO, count);

        item.set(DataComponents.CUSTOM_NAME, name);
        item.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(customItemModel));
        item.remove(DataComponents.FOOD);

        return item.copy();
    }

}
