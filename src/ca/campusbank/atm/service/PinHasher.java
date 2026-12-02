package ca.campusbank.atm.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class PinHasher {
    private PinHasher() {}

    public static String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();

            for (byte value : bytes) {
                String part = Integer.toHexString(Byte.toUnsignedInt(value));
                if (part.length() == 1) hex.append('0');
                hex.append(part);
            }
            return hex.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to calculate PIN hash.", exception);
        }
    }
}
