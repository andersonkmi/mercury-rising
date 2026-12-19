package org.codecraftlabs.mercury;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SecurityProviderTest {
    @Test
    void bouncy_castle_should_use_pkcs12_type() {
        assertThat(SecurityProvider.BOUNCY_CASTLE.getType()).isEqualTo("PKCS12");
    }

    @Test
    void bouncy_castle_should_use_bc_provider_name() {
        assertThat(SecurityProvider.BOUNCY_CASTLE.getProviderName()).isEqualTo("BC");
    }
}
