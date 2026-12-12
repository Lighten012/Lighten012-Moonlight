package com.limelight.nvstream.http;

import org.bouncycastle.crypto.digests.SHA256Digest;
import org.bouncycastle.crypto.generators.PKCS5S2ParametersGenerator;
import org.bouncycastle.crypto.params.KeyParameter;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/** Password KDF for Lighten012-Sunshine v1. Independent of the Android framework. */
public final class HostPassword {
    private static final int ITERATIONS = 600_000;
    private static final byte[] HEX = "0123456789abcdef".getBytes(StandardCharsets.US_ASCII);

    private HostPassword() {}

    /** Returns a temporary UTF-8 buffer owned by the caller. Never trim or normalize it. */
    public static byte[] encode(CharSequence text) {
        if (text.length() > 128 || !StandardCharsets.UTF_8.newEncoder().canEncode(text)) {
            throw new IllegalArgumentException("Invalid password");
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r' || c == '\n' || c == '\0') {
                throw new IllegalArgumentException("Invalid password character");
            }
        }
        ByteBuffer encoded = StandardCharsets.UTF_8.encode(CharBuffer.wrap(text));
        try {
            if (encoded.remaining() < 8 || encoded.remaining() > 128) {
                throw new IllegalArgumentException("Invalid password length");
            }
            byte[] bytes = new byte[encoded.remaining()];
            encoded.get(bytes);
            return bytes;
        } finally {
            if (encoded.hasArray()) {
                Arrays.fill(encoded.array(), (byte) 0);
            }
        }
    }

    static boolean supported(String version, String serverSalt) {
        return "1".equals(version) && serverSalt != null && serverSalt.matches("[0-9a-f]{32}");
    }

    // The native GameStream proof uses SHA-256(session salt || lowercase hex(KDF))[0..15].
    // Bouncy Castle accepts password bytes directly, including on Android API 21-25.
    static byte[] sessionKey(byte[] password, String serverSalt, byte[] sessionSalt) {
        if (password.length < 8 || password.length > 128 || !supported("1", serverSalt)
                || sessionSalt.length != 16) {
            throw new IllegalArgumentException("Invalid password handshake");
        }
        byte[] decoded = new byte[16];
        for (int i = 0; i < decoded.length; ++i) {
            decoded[i] = (byte) ((Character.digit(serverSalt.charAt(2 * i), 16) << 4)
                    | Character.digit(serverSalt.charAt(2 * i + 1), 16));
        }
        PKCS5S2ParametersGenerator kdf = new PKCS5S2ParametersGenerator(new SHA256Digest());
        kdf.init(password, decoded, ITERATIONS);
        byte[] verifier = ((KeyParameter) kdf.generateDerivedParameters(256)).getKey();
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            sha256.update(sessionSalt);
            for (byte b : verifier) {
                sha256.update(HEX[(b & 0xff) >>> 4]);
                sha256.update(HEX[b & 15]);
            }
            byte[] digest = sha256.digest();
            byte[] result = Arrays.copyOf(digest, 16);
            Arrays.fill(digest, (byte) 0);
            return result;
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError(e);
        } finally {
            Arrays.fill(verifier, (byte) 0);
        }
    }
}
