package org.codecraftlabs.mercury;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.Key;

import static org.assertj.core.api.Assertions.assertThat;

public class AESKeyGeneratorTest {
    private AESKeyGenerator aesKeyGenerator;

    @BeforeEach
    void setup() {
        aesKeyGenerator = new AESKeyGenerator();
    }

    @Test
    void should_create_key_successfully() {
        Key secretKey = aesKeyGenerator.generateSecretKey();
        assertThat(secretKey).isNotNull();
    }

    @Test
    void should_create_key_with_password_successfully() {
        Key secretKey = aesKeyGenerator.generateSecretKey("password".toCharArray());
        assertThat(secretKey).isNotNull();
    }

    @Test
    void should_create_256_bit_aes_key_by_default() {
        Key secretKey = aesKeyGenerator.generateSecretKey();
        assertThat(secretKey.getAlgorithm()).isEqualTo("AES");
        assertThat(secretKey.getEncoded()).hasSize(256 / 8);
    }

    @Test
    void should_create_key_with_requested_size() {
        for (AESKeyGenerator.KeySize keySize : AESKeyGenerator.KeySize.values()) {
            Key secretKey = aesKeyGenerator.generateSecretKey(keySize);
            assertThat(secretKey.getAlgorithm()).isEqualTo("AES");
            assertThat(secretKey.getEncoded()).as("key size %s", keySize).hasSize(keySize.size() / 8);
        }
    }

    @Test
    void should_create_different_keys_on_each_call() {
        Key first = aesKeyGenerator.generateSecretKey();
        Key second = aesKeyGenerator.generateSecretKey();
        assertThat(first.getEncoded()).isNotEqualTo(second.getEncoded());
    }

    @Test
    void should_create_256_bit_aes_key_from_password_by_default() {
        Key secretKey = aesKeyGenerator.generateSecretKey("password".toCharArray());
        assertThat(secretKey.getAlgorithm()).isEqualTo("AES");
        assertThat(secretKey.getEncoded()).hasSize(256 / 8);
    }

    @Test
    void should_create_key_from_password_with_requested_size() {
        for (AESKeyGenerator.KeySize keySize : AESKeyGenerator.KeySize.values()) {
            Key secretKey = aesKeyGenerator.generateSecretKey(keySize, "password".toCharArray());
            assertThat(secretKey.getAlgorithm()).isEqualTo("AES");
            assertThat(secretKey.getEncoded()).as("key size %s", keySize).hasSize(keySize.size() / 8);
        }
    }

    @Test
    void should_create_different_keys_for_same_password_because_of_random_salt() {
        Key first = aesKeyGenerator.generateSecretKey("password".toCharArray());
        Key second = aesKeyGenerator.generateSecretKey("password".toCharArray());
        assertThat(first.getEncoded()).isNotEqualTo(second.getEncoded());
    }

    @Test
    void key_size_enum_should_expose_bit_lengths() {
        assertThat(AESKeyGenerator.KeySize.SIZE_128.size()).isEqualTo(128);
        assertThat(AESKeyGenerator.KeySize.SIZE_192.size()).isEqualTo(192);
        assertThat(AESKeyGenerator.KeySize.SIZE_256.size()).isEqualTo(256);
    }
}
