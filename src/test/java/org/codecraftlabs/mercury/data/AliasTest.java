package org.codecraftlabs.mercury.data;

import org.codecraftlabs.mercury.RSAKeyPairGenerator;
import org.junit.jupiter.api.Test;

import java.security.PrivateKey;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class AliasTest {
    @Test
    void should_expose_record_components() {
        PrivateKey privateKey = new RSAKeyPairGenerator().generateKeyPair().getPrivate();
        Alias alias = new Alias("server", null, privateKey);

        assertThat(alias.name()).isEqualTo("server");
        assertThat(alias.certificate()).isNull();
        assertThat(alias.privateKey()).isSameAs(privateKey);
    }

    @Test
    void should_be_equal_to_itself() {
        Alias alias = new Alias("server", null, null);

        assertThat(alias).isEqualTo(alias);
    }

    @Test
    void should_be_equal_when_names_match_regardless_of_other_components() {
        PrivateKey privateKey = new RSAKeyPairGenerator().generateKeyPair().getPrivate();
        Alias withKey = new Alias("server", null, privateKey);
        Alias withoutKey = new Alias("server", null, null);

        assertThat(withKey).isEqualTo(withoutKey);
        assertThat(withoutKey).isEqualTo(withKey);
        assertThat(withKey).hasSameHashCodeAs(withoutKey);
    }

    @Test
    void should_not_be_equal_when_names_differ() {
        assertThat(new Alias("server", null, null)).isNotEqualTo(new Alias("client", null, null));
    }

    @Test
    void should_not_be_equal_to_object_of_another_type() {
        assertThat(new Alias("server", null, null)).isNotEqualTo("server");
    }

    @Test
    void hash_code_should_be_based_on_name() {
        assertThat(new Alias("server", null, null).hashCode()).isEqualTo("server".hashCode());
    }

    @Test
    void set_should_keep_a_single_alias_per_name() {
        Set<Alias> aliases = new HashSet<>();
        aliases.add(new Alias("server", null, null));
        aliases.add(new Alias("server", null, new RSAKeyPairGenerator().generateKeyPair().getPrivate()));
        aliases.add(new Alias("client", null, null));

        assertThat(aliases).extracting(Alias::name).containsExactlyInAnyOrder("server", "client");
    }
}
