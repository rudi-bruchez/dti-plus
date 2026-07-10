package com.babaluga.dtiplus.reference;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReferenceHelpersTest {
    @Test
    void vatKeyRecognizesValidAndInvalidNumbers() {
        assertTrue(VatKey.isValid("FR12345678932"));
        assertFalse(VatKey.isValid("FR12345678933"));
    }

    @Test
    void countryCodesRecognizeIsoCountries() {
        assertTrue(CountryCodes.isValid("FR"));
        assertFalse(CountryCodes.isValid("ZZ"));
    }
}
