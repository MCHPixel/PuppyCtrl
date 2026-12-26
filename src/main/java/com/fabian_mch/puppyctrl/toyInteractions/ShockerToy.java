package com.fabian_mch.puppyctrl.toyInteractions;

import com.fabian_mch.puppyctrl.integration.controlos.ControlOsClient;
import com.fabian_mch.puppyctrl.integration.controlos.ToyNames;
import com.google.gson.JsonObject;

import javax.annotation.Nullable;

import static com.fabian_mch.puppyctrl.integration.controlos.ToyNames.SHOCKER_SHOCK;

public class ShockerToy {

    public static void shockerToySend(String toyId, @Nullable String deviceId, int intensity, int durationMs) {
        if (toyId == null) return;

        // Mapping outer to inner apparently :3
        String paramType = switch (toyId) {
            case ToyNames.SHOCKER_SHOCK -> "shock";
            case ToyNames.SHOCKER_VIBRATE -> "vibrate";
            case ToyNames.SHOCKER_SOUND -> "beep";
            default -> throw new IllegalArgumentException("Unknown shocker toyId: " + toyId);
        };

        // Oblige the rules or something :3
        int safeIntensity = Math.max(1, Math.min(100, intensity));
        int safeDuration = Math.max(300, Math.min(30000, durationMs));

        JsonObject parameters = new JsonObject();
        parameters.addProperty("type", paramType);
        parameters.addProperty("intensity", safeIntensity);
        parameters.addProperty("duration", safeDuration);

        JsonObject payload = new JsonObject();
        if (deviceId != null && !deviceId.isBlank()) {
            String safeDevice = deviceId.length() > 64 ? deviceId.substring(0, 64) : deviceId;
            payload.addProperty("device", safeDevice);
        }
        payload.addProperty("type", "shocker");
        payload.add("parameters", parameters);

        ControlOsClient.triggerToy(toyId, payload);
    }

    public static void sendShock(String deviceId, int intensity, int durationMs) {
        shockerToySend(SHOCKER_SHOCK, deviceId, intensity, durationMs);
    }

    public static void sendVibrate(String deviceId, int intensity, int durationMs) {
        shockerToySend(SHOCKER_SHOCK, deviceId, intensity, durationMs);
    }

}