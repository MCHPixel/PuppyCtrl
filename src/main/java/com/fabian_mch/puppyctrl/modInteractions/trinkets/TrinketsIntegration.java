package com.fabian_mch.puppyctrl.modInteractions.trinkets;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class TrinketsIntegration {

    private static class TrinketsBridge {
        /* I need to read 4 thing Hat, necklace, pants, boots or smt
        *
        * I need to use TrinketAttachment
        * */

        private static List<TrinketsItemData> checkTrinketItems(Player player, String modName, String itemName) {
            TrinketAttachment attachment = TrinketsApi.getAttachment(player);
            List<TrinketsItemData> entityTrinkets = new ArrayList<>();

            if (attachment == null) {
                // Do I return null or a entityTrinkets while it is empty? - Yes return as empty list null will make everything blow up
                return entityTrinkets;
            }

            //getAllEquipped was marked as Deprecated? - Changed it to allEquipped
            for (TrinketSlotAccess access : attachment.allEquipped(false)) {
                entityTrinkets.add(new TrinketsItemData(access.get(), TrinketSlotType.slotType(access.reference().slot())));
            }

            return entityTrinkets;
        }
    }
}
