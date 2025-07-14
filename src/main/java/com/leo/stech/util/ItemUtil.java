package com.leo.stech.util;

import net.minecraft.world.item.ItemStack;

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

}
