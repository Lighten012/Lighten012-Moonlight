#pragma once

#include <openssl/crypto.h>
#include <openssl/evp.h>
#include <array>
#include <string_view>

namespace LightenAuth {
constexpr int iterations = 600000;
constexpr size_t sessionSaltBytes = 16;
constexpr size_t keyBytes = 16;

inline bool validPassword(std::string_view utf8)
{
    return utf8.size() >= 8 && utf8.size() <= 128 &&
           utf8.find_first_of("\r\n\0", 0, 3) == std::string_view::npos;
}

// The normal GameStream challenge uses a binary salt and the lower-case
// ASCII hex of the password KDF as its shared secret. Neither leaves the
// client in plaintext except for the public session salt.
inline bool deriveSessionKey(std::string_view passwordUtf8, std::string_view saltHex,
                             std::string_view sessionSalt, unsigned char (&key)[keyBytes])
{
    constexpr std::string_view hex = "0123456789abcdef";
    std::array<unsigned char, 16> salt{};
    if (!validPassword(passwordUtf8) ||
        saltHex.size() != 2 * salt.size() || sessionSalt.size() != sessionSaltBytes) {
        return false;
    }
    for (size_t i = 0; i < salt.size(); ++i) {
        const auto high = hex.find(saltHex[2*i]);
        const auto low = hex.find(saltHex[2*i+1]);
        if (high == hex.npos || low == hex.npos) {
            return false;
        }
        salt[i] = static_cast<unsigned char>((high << 4) | low);
    }

    std::array<unsigned char, 32> derived{};
    if (PKCS5_PBKDF2_HMAC(passwordUtf8.data(), static_cast<int>(passwordUtf8.size()),
                          salt.data(), static_cast<int>(salt.size()), iterations,
                          EVP_sha256(), static_cast<int>(derived.size()), derived.data()) != 1) {
        OPENSSL_cleanse(derived.data(), derived.size());
        return false;
    }

    std::array<unsigned char, sessionSaltBytes + 64> input{};
    for (size_t i = 0; i < sessionSaltBytes; ++i) {
        input[i] = static_cast<unsigned char>(sessionSalt[i]);
    }
    for (size_t i = 0; i < derived.size(); ++i) {
        input[sessionSaltBytes + 2*i] = hex[derived[i] >> 4];
        input[sessionSaltBytes + 2*i + 1] = hex[derived[i] & 15];
    }
    OPENSSL_cleanse(derived.data(), derived.size());

    unsigned char hash[EVP_MAX_MD_SIZE] = {};
    unsigned int count = 0;
    const bool ok = EVP_Digest(input.data(), input.size(), hash, &count,
                               EVP_sha256(), nullptr) == 1 && count == 32;
    OPENSSL_cleanse(input.data(), input.size());
    if (ok) {
        for (size_t i = 0; i < keyBytes; ++i) {
            key[i] = hash[i];
        }
    }
    OPENSSL_cleanse(hash, sizeof(hash));
    return ok;
}
} // namespace LightenAuth
