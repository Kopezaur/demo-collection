package com.demobank.transfer.model;

import java.util.regex.Pattern;

/** Basic IBAN format check (no checksum, no country-specific lengths). */
public final class IbanValidator {

    private static final Pattern IBAN_FORMAT = Pattern.compile("^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$");

    private IbanValidator() {}

    public static String normalize(String iban) {
        if (iban == null) {
            return "";
        }
        return iban.replaceAll("[\\s\\u00A0]", "").toUpperCase();
    }

    public static boolean isValid(String iban) {
        return IBAN_FORMAT.matcher(normalize(iban)).matches();
    }
}
