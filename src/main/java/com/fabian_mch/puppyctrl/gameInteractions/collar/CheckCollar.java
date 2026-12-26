package com.fabian_mch.puppyctrl.gameInteractions.collar;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

public class CheckCollar {

    // This can be called and will return the true or false value of the Function below as Boolean
    public static boolean isWearingCollar(Player player) {
        if (!ModList.get().isLoaded("trinkets") && !ModList.get().isLoaded("trinkets_updated")) {
            return false;
        }
        return TrinketsBridge.hasNecklaceCollar(player);
    }

    /* This checks if the Trinket slots have anything in them if not
    * it returns, but if it does detect anything in there then it goes
    * on to check the necklace slot and tries to find the Collar from
    * "Leashable PlayerCollars" in there and if it does it return's true :3*/
    private static class TrinketsBridge {
        private static boolean hasNecklaceCollar(Player player) {
            TrinketAttachment attachment = TrinketsApi.getAttachment(player);
            if (attachment == null) {
                return false;
            }

            return attachment.findFirst(stack -> {
                if (stack.isEmpty()) return false;
                var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                return id.getNamespace().equals("playercollars") && id.getPath().contains("collar");
            }).map(access -> access.reference().slot().contains("necklace")).orElse(false);
        }
    }
}
