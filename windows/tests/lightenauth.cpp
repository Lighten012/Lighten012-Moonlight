#include "../app/backend/lightenauth.h"
#include <iostream>
#include <string>

int main()
{
    constexpr std::string_view saltHex = "000102030405060708090a0b0c0d0e0f";
    constexpr std::string_view session = "\x10\x11\x12\x13\x14\x15\x16\x17\x18\x19\x1a\x1b\x1c\x1d\x1e\x1f";
    unsigned char key[LightenAuth::keyBytes] = {};
    const auto matches = [&](std::string_view password, std::string_view expected) {
        if (!LightenAuth::deriveSessionKey(password, saltHex, session, key))
            return false;
        std::string actual;
        constexpr char hex[] = "0123456789abcdef";
        for (auto b : key) {
            actual += hex[b >> 4];
            actual += hex[b & 15];
        }
        return actual == expected;
    };

    // Generated independently with Python hashlib.pbkdf2_hmac and hashlib.sha256.
    if (!matches("password", "51890b2f183944e7192e6f9a1fadb754") ||
        !matches(u8" \u6d4b\u8bd5Pass\u2600 ", "0ec7ed59521ed28d3373d4add6d7a690") ||
        !matches(std::string(128, 'a'), "a81ff9db5faadcd400b3fa8b230b3d53")) {
        std::cerr << "Lighten v1 key mismatch\n";
        return 1;
    }
    if (LightenAuth::deriveSessionKey("1234567", saltHex, session, key) ||
        LightenAuth::validPassword(std::string_view("1234567\0", 8)) ||
        LightenAuth::validPassword("abcdefg\n") ||
        LightenAuth::validPassword("\r1234567") ||
        LightenAuth::deriveSessionKey(std::string(129, 'a'), saltHex, session, key) ||
        LightenAuth::deriveSessionKey("password", saltHex.substr(1), session, key) ||
        LightenAuth::deriveSessionKey("password", "000102030405060708090a0b0c0d0e0F", session, key) ||
        LightenAuth::deriveSessionKey("password", "000102030405060708090a0b0c0d0e0x", session, key) ||
        LightenAuth::deriveSessionKey("password", saltHex, session.substr(1), key)) {
        std::cerr << "Malformed Lighten v1 input accepted\n";
        return 2;
    }
    std::cout << "Lighten v1 vectors and malformed input checks passed\n";
}
