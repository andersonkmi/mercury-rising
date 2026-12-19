package org.codecraftlabs.mercury;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codecraftlabs.mercury.RSAKeyPairGenerator.KeySize.MOD_1024;
import static org.codecraftlabs.mercury.RSAKeyPairGenerator.KeySize.MOD_2048;
import static org.codecraftlabs.mercury.RSAKeyPairGenerator.KeySize.MOD_4096;

public class RSAKeyPairGeneratorTest {
    private RSAKeyPairGenerator rsaKeyPairGenerator;

    @BeforeEach
    void setup() {
        this.rsaKeyPairGenerator = new RSAKeyPairGenerator();
    }

    @Test
    void should_create_key_pair_successfully() {
        KeyPair keyPair = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        assertThat(keyPair).isNotNull();

        PrivateKey privateKey = keyPair.getPrivate();
        assertThat(privateKey).isNotNull();
        PublicKey publicKey = keyPair.getPublic();
        assertThat(publicKey).isNotNull();
    }

    @Test
    void should_create_1024_bit_rsa_key_pair_by_default() {
        KeyPair keyPair = rsaKeyPairGenerator.generateKeyPair();
        assertRsaKeyPair(keyPair, 1024);
    }

    @Test
    void should_create_2048_bit_rsa_key_pair() {
        assertRsaKeyPair(rsaKeyPairGenerator.generateKeyPair(MOD_2048), 2048);
    }

    @Test
    void should_create_4096_bit_rsa_key_pair() {
        assertRsaKeyPair(rsaKeyPairGenerator.generateKeyPair(MOD_4096), 4096);
    }

    @Test
    void should_create_different_key_pairs_on_each_call() {
        KeyPair first = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        KeyPair second = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        assertThat(first.getPublic().getEncoded()).isNotEqualTo(second.getPublic().getEncoded());
        assertThat(first.getPrivate().getEncoded()).isNotEqualTo(second.getPrivate().getEncoded());
    }

    @Test
    void key_size_enum_should_expose_modulus_lengths() {
        assertThat(MOD_1024.size()).isEqualTo(1024);
        assertThat(MOD_2048.size()).isEqualTo(2048);
        assertThat(MOD_4096.size()).isEqualTo(4096);
    }

    private void assertRsaKeyPair(KeyPair keyPair, int expectedModulusBits) {
        assertThat(keyPair.getPublic().getAlgorithm()).isEqualTo("RSA");
        assertThat(keyPair.getPrivate().getAlgorithm()).isEqualTo("RSA");

        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        assertThat(publicKey.getModulus().bitLength()).isEqualTo(expectedModulusBits);
        assertThat(privateKey.getModulus()).isEqualTo(publicKey.getModulus());
    }
}
