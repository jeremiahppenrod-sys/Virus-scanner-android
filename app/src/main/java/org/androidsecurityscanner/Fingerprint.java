package org.androidsecurityscanner;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

final class Fingerprint {
    private Fingerprint() {}

    static String sha256(InputStream input) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 is unavailable", error);
        }

        byte[] buffer = new byte[64 * 1024];
        int count;
        while ((count = input.read(buffer)) != -1) {
            if (Thread.currentThread().isInterrupted()) {
                throw new java.io.InterruptedIOException("Fingerprint cancelled");
            }
            digest.update(buffer, 0, count);
        }

        char[] hex = "0123456789abcdef".toCharArray();
        byte[] hash = digest.digest();
        char[] result = new char[hash.length * 2];
        for (int i = 0; i < hash.length; i++) {
            int value = hash[i] & 0xff;
            result[2 * i] = hex[value >>> 4];
            result[2 * i + 1] = hex[value & 0xf];
        }
        return new String(result);
    }
}
