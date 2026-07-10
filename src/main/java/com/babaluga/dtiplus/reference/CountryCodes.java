package com.babaluga.dtiplus.reference;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CountryCodes {
    private static final Set<String> ISO_COUNTRY_CODES = Stream.of(Locale.getISOCountries())
            .map(code -> code.toUpperCase(Locale.ROOT))
            .collect(Collectors.toUnmodifiableSet());

    private CountryCodes() {
    }

    public static boolean isValid(String code) {
        return code != null && !code.isBlank() && ISO_COUNTRY_CODES.contains(code.trim().toUpperCase(Locale.ROOT));
    }
}
