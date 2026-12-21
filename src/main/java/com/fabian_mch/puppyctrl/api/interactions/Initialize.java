package com.fabian_mch.puppyctrl.api.interactions;

import com.fabian_mch.puppyctrl.Puppyctrl;
import com.fabian_mch.puppyctrl.api.ControlOsClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;

@EventBusSubscriber(modid = Puppyctrl.MODID, value = Dist.CLIENT)
public class Initialize {

    /*
    * This is where all the Toy Permissions get requested by command or initialization!
    *
    * Personal Checklist
    * Loop that checks if the Permissions have been granted
    * Way to request the permissions even if disconnected in the middle of a session
    *
    * */


    // Hook NeoForge's Startup
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        Puppyctrl.LOGGER.info("Initialize.onClientSetup fired!");
        checkControlOs();
    }

    // This is inside a Method so it can run
    public static void checkControlOs() {
        ControlOsClient.isAppOpen().thenAccept(open -> {
            if (open) {
                Puppyctrl.LOGGER.info("ControlOS is open and connected!");
            } else {
                Puppyctrl.LOGGER.warn("ControlOS is not running on port 8674.");
                return;
            }

            Puppyctrl.LOGGER.info("ControlOS is open! Requesting authorization...");

            // Here are the Permissions to request ----
            ControlOsClient.authorizeApp(List.of("overlay.send", "presence", "text.send")).thenAccept(auth -> {
                if (auth.success()) {
                    Puppyctrl.LOGGER.info("Authorized! Token: {}, Granted permissions: {}", auth.token(), auth.permissions());
                } else {
                    Puppyctrl.LOGGER.warn("ControlOS authorization was denied or expired.");
                }
            });
        });

    }
}
