package com.fabian_mch.puppyctrl.gameInteractions.collar;

import com.fabian_mch.puppyctrl.Puppyctrl;
import com.fabian_mch.puppyctrl.toyInteractions.ShockerToy;
import com.fabian_mch.puppyctrl.toyInteractions.TextToy;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Puppyctrl.MODID, value = Dist.CLIENT)
public class CollarTickHandler {
    private static boolean wasWearingCollar = false;
    private static int ticksWithoutCollar = 0;
    private static int ticksShocksGiven = 0;
    private static int shockIntensity;

    // Configurable Settings under here to later write into the config
    // TODO: Register this in the Config
    private static float shockMultiplier = 0.025F;
    private static int shockIntensityMax = 40;





    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        /*
        * This is where we call stuff based on certain Events!
        * Currently, when the Necklace slot is empty there comes a message
        */
        var player = Minecraft.getInstance().player;
        if (player == null) {
            wasWearingCollar = false;
            ticksWithoutCollar = 0;
            return;
        }

        // Condition here
        boolean wearingNow = CheckCollar.isWearingCollar(player);


        if (wearingNow && !wasWearingCollar) {
            Puppyctrl.LOGGER.info("Collar equipped state changed {}", wearingNow);
            wasWearingCollar = true;
            ticksWithoutCollar = 0;
            TextToy.sendCollarEquipped(); //This sends the Preset Text
            ShockerToy.sendVibrate("default", 15, 3000);
            return;
        }


        /* This checks if the collar was removed
        * if that's the case then loop through the ticks
        * and send the TextToy every second (I think)
        *
        * This is the Loop for The Collar if its removed
        */
        if (!wearingNow) {
            wasWearingCollar = false;

            // To change the seconds increase 20 here
            if (ticksWithoutCollar % 20 == 0) {
                TextToy.sendCollarRemoved();
            }

            //Triggers and functions go here
            // if collar off more than 8sec shock user in a loop
            if (ticksWithoutCollar >= 160 && ticksShocksGiven % 80 == 0) {


                // Device ID looks like this dev_GtF5fZ9C or smt
                // Add a way to limit the Max intensity in the Math.min!
                // TODO: Add a black Overlay that gets more opaque every 4 seconds when the collar is not on
                shockIntensity = Math.min(shockIntensityMax, Math.round(ticksWithoutCollar * shockMultiplier));
                ShockerToy.sendShock("default", shockIntensity, 3000);
                Puppyctrl.LOGGER.info(
                        String.format("Shocking now Intensity %d. %d Seconds without Collar", shockIntensity, ticksShocksGiven/20)
                );
            }

            ticksWithoutCollar++;
            ticksShocksGiven++;
        }
    }
}
