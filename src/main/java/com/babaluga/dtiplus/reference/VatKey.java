package com.babaluga.dtiplus.reference;

import java.util.Locale;

public final class VatKey {
    private VatKey() {
    }

    public static boolean isValid(String vatNumber) {
        if (vatNumber == null || vatNumber.isBlank()) {
            return false;
        }

        String normalized = vatNumber.trim().toUpperCase(Locale.ROOT);
        if (!normalized.startsWith("FR")) {
            return false;
        }

        String digits = normalized.substring(2).replaceAll("\\D+", "");
        if (digits.length() < 11) {
            return false;
        }

        String siren = digits.substring(0, digits.length() - 2);
        String key = digits.substring(digits.length() - 2);
        int expected = (12 + 3 * (Integer.parseInt(siren) % 97)) % 97;
        return Integer.parseInt(key) == expected;
    }
}
