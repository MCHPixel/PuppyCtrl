package com.fabian_mch.puppyctrl.modInteractions.trinkets;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.List;

import static net.minecraft.core.Direction.stream;

// Blueprint for a single equipped trinket entry
public record TrinketsItemData(ItemStack itemStack, TrinketSlotType  slot) {

    // Accepts a String for the Item name "playercollars:collar"
    public boolean hasEnchantments(String type) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(this.itemStack);

        /* Reminder to myself this is how you would write it out fully
        * for (Holder<Enchantment> holder : enchantments.keySet()) {
        *     if (holder.getRegisteredName().contains(type)) {
        *         return true;
        *     }
        * }
        * return false;
        */
        return enchantments.keySet().stream().anyMatch(holder -> holder.getRegisteredName().contains(type));
    }
}
