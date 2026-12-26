package com.fabian_mch.puppyctrl.toyInteractions;

import com.fabian_mch.puppyctrl.integration.controlos.ControlOsClient;
import com.google.gson.JsonObject;

import static com.fabian_mch.puppyctrl.integration.controlos.ToyNames.TEXT_TOY;

public class TextToy {
    private static final String TOY_ID = TEXT_TOY;

    public static void textToySend(
            String text,
            int timeoutMs,
            String font,
            String colorHex,
            String size,
            boolean randomPosition,
            boolean hideBackground,
            boolean glowingText
    ) {
        if (text == null || text.isEmpty()) return;

        // Limits :3c
        String safeText = text.length() > 1024 ? text.substring(0, 1024) : text;
        int safeTimeout = Math.max(2000, Math.min(180000, timeoutMs));
        String safeFont = (font == null || font.isBlank()) ? "default" : (font.length() > 100 ? font.substring(0, 100) : font);
        String safeColor = (colorHex != null && colorHex.matches("^#([0-9a-fA-F]{3,4}){1,2}$")) ? colorHex : "#ffffff";
        String safeSize = (size == null || size.isBlank()) ? "normal" : size;

        JsonObject payload = new JsonObject();
        payload.addProperty("text", safeText);
        payload.addProperty("timeout", safeTimeout);
        payload.addProperty("font", safeFont);
        payload.addProperty("color", safeColor);
        payload.addProperty("size", safeSize);
        payload.addProperty("randomPosition", randomPosition);
        payload.addProperty("hideBackground", hideBackground);
        payload.addProperty("glowingText", glowingText);

        ControlOsClient.triggerToy(TOY_ID, payload);
    }


    public static void sendSimple(String text, int timeoutMs, String colorHex) {
        textToySend(text, timeoutMs, "default", colorHex, "normal", false, false, true);
    }

    // --- Preset messages for PuppyCtrl events ---

    public static void sendCollarEquipped() {
        textToySend("Collar equipped! Good puppy~", 4000, "default", "#ff88cc", "normal", false, true, true);
    }

    public static void sendCollarRemoved() {
        textToySend("Collar on now!!", 8000, "default", "#D9312B", "small", true, true, true);
    }
}
