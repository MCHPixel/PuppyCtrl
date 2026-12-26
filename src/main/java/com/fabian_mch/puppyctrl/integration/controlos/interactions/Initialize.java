package com.fabian_mch.puppyctrl.integration.controlos.interactions;

import com.fabian_mch.puppyctrl.Puppyctrl;
import com.fabian_mch.puppyctrl.integration.controlos.ControlOsClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;

import static com.fabian_mch.puppyctrl.integration.controlos.ToyNames.*;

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


    // Hook NeoForge's Startup lmao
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
            ControlOsClient.authorizeApp(List.of("presence", OVERLAY_TOY, TEXT_TOY, SHOCKER_SHOCK)).thenAccept(auth -> {
                if (auth.success()) {
                    Puppyctrl.LOGGER.info("Authorized! Token: {}, Granted permissions: {}", auth.token(), auth.permissions());
                } else {
                    Puppyctrl.LOGGER.warn("ControlOS authorization was denied or expired.");
                }
            });
        });

    }
}
