package org.androidsecurityscanner;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class FingerprintTest {
    public static void main(String[] args) throws IOException {
        checkHash("empty file", new byte[0],
                "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855");
        checkHash("plain text", "abc".getBytes(StandardCharsets.UTF_8),
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
        byte[] repeated = new byte[1_000_000];
        Arrays.fill(repeated, (byte) 'a');
        checkHash("multiple chunks", repeated,
                "cdc76e5c9914fb9281a1c7e284d73e67f1809a48a497200e046d39ccc7112cd0");

        IOException expected = new IOException("Synthetic read failure");
        try {
            Fingerprint.sha256(new InputStream() {
                @Override
                public int read() throws IOException {
                    throw expected;
                }
            });
            throw new AssertionError("Read failure produced a fingerprint");
        } catch (IOException actual) {
            if (actual != expected) {
                throw actual;
            }
            System.out.println("PASS: read failure propagates");
        }
    }

    private static void checkHash(String label, byte[] bytes, String expected) throws IOException {
        String actual = Fingerprint.sha256(new ByteArrayInputStream(bytes));
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " produced " + actual);
        }
        System.out.println("PASS: " + label);
    }
}
