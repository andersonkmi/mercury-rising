package org.codecraftlabs.mercury;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import static java.lang.System.lineSeparator;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codecraftlabs.mercury.RSAKeyPairGenerator.KeySize.MOD_1024;

public class PemGeneratorTest {
    private static final String TEST_STORE = "/pfx/test-store.p12";
    private static final char[] TEST_STORE_PASSWORD = "changeit".toCharArray();

    private PemGenerator pemGenerator;
    private RSAKeyPairGenerator rsaKeyPairGenerator;

    @BeforeEach
    void setup() {
        pemGenerator = new PemGenerator();
        rsaKeyPairGenerator = new RSAKeyPairGenerator();
    }

    @Test
    void export_key_pair_successfully() {
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        String privateKeyPem = pemGenerator.export(rsaKeyPair.getPrivate());
        Assertions.assertThat(privateKeyPem).isNotNull();

        String publicKeyPem = pemGenerator.export(rsaKeyPair.getPublic());
        Assertions.assertThat(publicKeyPem).isNotNull();
    }

    @Test
    void should_wrap_public_key_with_pem_header_and_footer() {
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        String pem = pemGenerator.export(rsaKeyPair.getPublic());

        assertThat(pem).startsWith("-----BEGIN RSA PUBLIC KEY-----" + lineSeparator());
        assertThat(pem).endsWith("-----END RSA PUBLIC KEY-----" + lineSeparator());
    }

    @Test
    void should_export_public_key_body_as_base64_of_encoded_key() {
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        String pem = pemGenerator.export(rsaKeyPair.getPublic());

        byte[] decoded = decodeBody(pem, "-----BEGIN RSA PUBLIC KEY-----", "-----END RSA PUBLIC KEY-----");
        assertThat(decoded).isEqualTo(rsaKeyPair.getPublic().getEncoded());
    }

    @Test
    void should_wrap_private_key_with_pem_header_and_footer() {
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        String pem = pemGenerator.export(rsaKeyPair.getPrivate());

        assertThat(pem).startsWith("-----BEGIN RSA PRIVATE KEY-----" + lineSeparator());
        assertThat(pem).endsWith("-----END RSA PRIVATE KEY-----" + lineSeparator());
    }

    @Test
    void should_export_private_key_body_as_base64_of_encoded_key() {
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair(MOD_1024);
        String pem = pemGenerator.export(rsaKeyPair.getPrivate());

        byte[] decoded = decodeBody(pem, "-----BEGIN RSA PRIVATE KEY-----", "-----END RSA PRIVATE KEY-----");
        assertThat(decoded).isEqualTo(rsaKeyPair.getPrivate().getEncoded());
    }

    @Test
    void should_wrap_certificate_with_pem_header_and_footer() throws Exception {
        String pem = pemGenerator.export(loadTestCertificate());

        assertThat(pem).startsWith("-----BEGIN CERTIFICATE KEY-----" + lineSeparator());
        assertThat(pem).endsWith("-----END CERTIFICATE KEY-----" + lineSeparator());
    }

    @Test
    void should_export_certificate_body_as_base64_of_encoded_certificate() throws Exception {
        Certificate certificate = loadTestCertificate();
        String pem = pemGenerator.export(certificate);

        byte[] decoded = decodeBody(pem, "-----BEGIN CERTIFICATE KEY-----", "-----END CERTIFICATE KEY-----");
        assertThat(decoded).isEqualTo(certificate.getEncoded());
    }

    @Test
    void should_split_certificate_body_in_lines_of_at_most_64_characters() throws Exception {
        String pem = pemGenerator.export(loadTestCertificate());

        List<String> lines = Arrays.asList(pem.split(lineSeparator()));
        List<String> bodyLines = lines.subList(1, lines.size() - 1);
        assertThat(bodyLines).hasSizeGreaterThan(1);
        assertThat(bodyLines).allSatisfy(line -> assertThat(line.length()).isLessThanOrEqualTo(64));
        assertThat(bodyLines.get(0)).hasSize(64);
    }

    @Test
    void should_split_short_certificate_body_in_a_single_line() throws Exception {
        byte[] encoded = {1, 2, 3, 4, 5, 6};
        String pem = pemGenerator.export(new StubCertificate(encoded));

        String expected = "-----BEGIN CERTIFICATE KEY-----" + lineSeparator()
                + Base64.getEncoder().encodeToString(encoded) + lineSeparator()
                + "-----END CERTIFICATE KEY-----" + lineSeparator();
        assertThat(pem).isEqualTo(expected);
    }

    @Test
    void should_propagate_certificate_encoding_exception() {
        Certificate certificate = new StubCertificate(null);

        assertThatThrownBy(() -> pemGenerator.export(certificate))
                .isInstanceOf(CertificateEncodingException.class);
    }

    private byte[] decodeBody(String pem, String header, String footer) {
        String body = pem.replace(header, "").replace(footer, "").replaceAll("\\s", "");
        return Base64.getDecoder().decode(body);
    }

    private Certificate loadTestCertificate() throws Exception {
        try (InputStream inputStream = getClass().getResourceAsStream(TEST_STORE)) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(inputStream, TEST_STORE_PASSWORD);
            return keyStore.getCertificate("server");
        }
    }

    private static class StubCertificate extends Certificate {
        private final byte[] encoded;

        StubCertificate(byte[] encoded) {
            super("STUB");
            this.encoded = encoded;
        }

        @Override
        public byte[] getEncoded() throws CertificateEncodingException {
            if (encoded == null) {
                throw new CertificateEncodingException("Cannot encode stub certificate");
            }
            return encoded;
        }

        @Override
        public void verify(PublicKey key) {
        }

        @Override
        public void verify(PublicKey key, String sigProvider) {
        }

        @Override
        public String toString() {
            return "StubCertificate";
        }

        @Override
        public PublicKey getPublicKey() {
            return null;
        }
    }
}
