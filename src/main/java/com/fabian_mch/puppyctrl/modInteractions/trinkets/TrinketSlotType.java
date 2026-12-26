package com.fabian_mch.puppyctrl.modInteractions.trinkets;

import java.util.Locale;

public enum TrinketSlotType {
    HEAD,
    CHEST,
    LEGS,
    FEET,
    UNKNOWN;

    public static TrinketSlotType slotType(String slotName) {
        String lower = slotName.toLowerCase(Locale.ROOT);

        if (lower.contains("head") || lower.contains("hat")) return HEAD;
        if (lower.contains("chest") || lower.contains("necklace")) return CHEST;
        if (lower.contains("legs") || lower.contains("belt")) return LEGS;
        if (lower.contains("feet") || lower.contains("shoes")) return FEET;
        return UNKNOWN;
    }
}

