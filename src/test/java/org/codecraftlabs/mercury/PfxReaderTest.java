package org.codecraftlabs.mercury;

import org.codecraftlabs.mercury.data.Alias;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codecraftlabs.mercury.SecurityProvider.BOUNCY_CASTLE;

public class PfxReaderTest {
    private static final String TEST_STORE_PASSWORD = "changeit";

    private PfxReader pfxReader;
    private String testStore;

    @BeforeEach
    void setup() throws URISyntaxException {
        pfxReader = new PfxReader();
        testStore = Path.of(getClass().getResource("/pfx/test-store.p12").toURI()).toString();
    }

    @Test
    void should_read_all_aliases_from_pfx_file() {
        Set<Alias> aliases = pfxReader.getCertificates(testStore, TEST_STORE_PASSWORD, BOUNCY_CASTLE);

        assertThat(aliases).extracting(Alias::name).containsExactlyInAnyOrder("server", "trusted-ca");
    }

    @Test
    void should_load_private_key_for_key_entry() {
        Alias server = readAliasesByName().get("server");

        assertThat(server.privateKey()).isNotNull();
        assertThat(server.privateKey().getAlgorithm()).isEqualTo("RSA");
        assertThat(server.certificate()).isNull();
    }

    @Test
    void should_load_certificate_for_trusted_certificate_entry() {
        Alias trustedCa = readAliasesByName().get("trusted-ca");

        assertThat(trustedCa.privateKey()).isNull();
        assertThat(trustedCa.certificate()).isInstanceOf(X509Certificate.class);
        X509Certificate certificate = (X509Certificate) trustedCa.certificate();
        assertThat(certificate.getSubjectX500Principal().getName()).isEqualTo("CN=mercury-test-ca");
    }

    @Test
    void should_fail_when_file_is_null() {
        assertThatThrownBy(() -> pfxReader.getCertificates(null, TEST_STORE_PASSWORD, BOUNCY_CASTLE))
                .isInstanceOf(PfxReaderException.class)
                .hasMessage("Missing PFX file")
                .hasNoCause();
    }

    @Test
    void should_fail_when_file_is_empty() {
        assertThatThrownBy(() -> pfxReader.getCertificates("", TEST_STORE_PASSWORD, BOUNCY_CASTLE))
                .isInstanceOf(PfxReaderException.class)
                .hasMessage("Missing PFX file")
                .hasNoCause();
    }

    @Test
    void should_fail_when_file_does_not_exist(@TempDir Path tempDir) {
        String missingFile = tempDir.resolve("missing.p12").toString();

        assertThatThrownBy(() -> pfxReader.getCertificates(missingFile, TEST_STORE_PASSWORD, BOUNCY_CASTLE))
                .isInstanceOf(PfxReaderException.class)
                .hasMessage("Error when opening PFX file")
                .hasCauseInstanceOf(FileNotFoundException.class);
    }

    @Test
    void should_fail_when_password_is_wrong() {
        assertThatThrownBy(() -> pfxReader.getCertificates(testStore, "wrong-password", BOUNCY_CASTLE))
                .isInstanceOf(PfxReaderException.class)
                .hasMessage("Error when opening PFX file")
                .hasCauseInstanceOf(IOException.class);
    }

    @Test
    void should_use_empty_password_when_password_is_null() {
        assertThatThrownBy(() -> pfxReader.getCertificates(testStore, null, BOUNCY_CASTLE))
                .isInstanceOf(PfxReaderException.class)
                .hasMessage("Error when opening PFX file")
                .hasCauseInstanceOf(IOException.class);
    }

    @Test
    void should_fail_when_file_is_not_a_pfx(@TempDir Path tempDir) throws IOException {
        Path invalidFile = Files.writeString(tempDir.resolve("invalid.p12"), "this is not a PKCS12 file");

        assertThatThrownBy(() -> pfxReader.getCertificates(invalidFile.toString(), TEST_STORE_PASSWORD, BOUNCY_CASTLE))
                .isInstanceOf(PfxReaderException.class)
                .hasCauseInstanceOf(IOException.class);
    }

    private Map<String, Alias> readAliasesByName() {
        return pfxReader.getCertificates(testStore, TEST_STORE_PASSWORD, BOUNCY_CASTLE)
                .stream()
                .collect(Collectors.toMap(Alias::name, Function.identity()));
    }
}
