package com.fabian_mch.puppyctrl.api.interactions;

import com.fabian_mch.puppyctrl.Puppyctrl;
import com.fabian_mch.puppyctrl.api.compat.CheckCollar;
import com.fabian_mch.puppyctrl.api.presetInteractions.TextToy;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import static com.fabian_mch.puppyctrl.Puppyctrl.logStr;

@EventBusSubscriber(modid = Puppyctrl.MODID, value = Dist.CLIENT)
public class CollarTickHandler {
    private static boolean wasWearingCollar = false;
    private static boolean loggedStart = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {

        /*
        * This is where we call stuff based on certain Events!
        * Currently, when the Necklace slot is empty there comes a message
        */
        var player = Minecraft.getInstance().player;
        if (player == null) {
            wasWearingCollar = false;
            return;
        }

        if (!loggedStart) {
            loggedStart = true;
            Puppyctrl.LOGGER.info(logStr + "CollarTickHandler is on");
        }

        // Condition here
        boolean wearingNow = CheckCollar.isWearingCollar(player);
        if (wearingNow != wasWearingCollar) {
            wasWearingCollar = wearingNow;
            Puppyctrl.LOGGER.info("Collar equipped state changed {}", wearingNow);

            // Reaction here
            // Trigger goes here
            if (wearingNow) {
                TextToy.sendCollarEquipped();
            } else {
                while (wearingNow != true) {
                    TextToy.sendCollarRemoved();
                    // wait here for 1 second

                }
                // after the collar is back on it will go out of the loop and
                // here will be the trigger for good puppy
                // as text on their screen
            }
        }
    }
}
