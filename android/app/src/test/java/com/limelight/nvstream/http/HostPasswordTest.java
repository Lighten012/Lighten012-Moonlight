package com.limelight.nvstream.http;

import org.junit.Test;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public final class HostPasswordTest {
    private static final String SALT = "000102030405060708090a0b0c0d0e0f";
    private static final byte[] SESSION = fromHex("101112131415161718191a1b1c1d1e1f");

    private static byte[] fromHex(String hex) {
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return result;
    }

    @Test public void v1AsciiVector() {
        assertArrayEquals(fromHex("cd2a00e93e030eb18fec12a60ce6e192"),
                HostPassword.sessionKey(HostPassword.encode("test1234"), SALT, SESSION));
    }

    @Test public void v1UnicodeAndSpacesVector() {
        String passphrase = "  密码🌙 ABC ";
        assertArrayEquals(passphrase.getBytes(StandardCharsets.UTF_8), HostPassword.encode(passphrase));
        assertArrayEquals(fromHex("9762d4e566262cc76d2417eb8ef84ac1"),
                HostPassword.sessionKey(HostPassword.encode(passphrase), SALT, SESSION));
    }

    @Test public void lengthIsInUtf8Bytes() {
        assertEquals(8, HostPassword.encode("🌙🌙").length);
        assertEquals(128, HostPassword.encode("🌙".repeat(32)).length);
        assertThrows(IllegalArgumentException.class, () -> HostPassword.encode("1234567"));
        assertThrows(IllegalArgumentException.class, () -> HostPassword.encode("🌙".repeat(32) + "x"));
        assertThrows(IllegalArgumentException.class, () -> HostPassword.encode(""));
    }

    @Test public void rejectsUnsupportedText() {
        for (String invalid : new String[]{"line\nbreak", "line\rbreak", "embedded\0nul", "unpaired\ud800"}) {
            assertThrows(IllegalArgumentException.class, () -> HostPassword.encode(invalid));
        }
    }

    @Test public void refusesUnknownHostAndMalformedFields() {
        assertTrue(HostPassword.supported("1", SALT));
        assertFalse(HostPassword.supported("2", SALT));
        assertFalse(HostPassword.supported(null, SALT));
        assertFalse(HostPassword.supported("1", null));
        assertFalse(HostPassword.supported("1", SALT.substring(2)));
        assertFalse(HostPassword.supported("1", SALT.toUpperCase(java.util.Locale.ROOT)));
        assertFalse(HostPassword.supported("1", SALT.replace('a', 'z')));
        assertThrows(IllegalArgumentException.class,
                () -> HostPassword.sessionKey(HostPassword.encode("test1234"), SALT, new byte[15]));
    }
}
