package com.ph.phapp.util;

import jakarta.mail.internet.InternetAddress;

/**
 * Normaliza cabeceras From/Reply-To a dirección de correo en minúsculas.
 */
public final class EmailAddressUtil {

    private EmailAddressUtil() {}

    public static String extractPrimaryAddress(String fromHeader) {
        if (fromHeader == null || fromHeader.isBlank()) {
            return null;
        }
        String trimmed = fromHeader.trim();
        try {
            InternetAddress[] parsed = InternetAddress.parse(trimmed);
            if (parsed.length > 0 && parsed[0].getAddress() != null) {
                return parsed[0].getAddress().trim().toLowerCase();
            }
        } catch (Exception ignored) {
            // continuar con fallback
        }
        int lt = trimmed.lastIndexOf('<');
        int gt = trimmed.lastIndexOf('>');
        if (lt >= 0 && gt > lt) {
            return trimmed.substring(lt + 1, gt).trim().toLowerCase();
        }
        return trimmed.toLowerCase();
    }
}
