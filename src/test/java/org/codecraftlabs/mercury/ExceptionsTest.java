package org.codecraftlabs.mercury;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ExceptionsTest {
    private static final Throwable CAUSE = new IllegalStateException("root cause");

    @Test
    void invalid_key_pair_generation_algorithm_exception_should_keep_message_and_cause() {
        InvalidKeyPairGenerationAlgorithmException exception = new InvalidKeyPairGenerationAlgorithmException("message", CAUSE);

        assertThat(exception).isInstanceOf(RuntimeException.class).hasMessage("message").hasCause(CAUSE);
    }

    @Test
    void invalid_key_size_exception_should_keep_message() {
        InvalidKeySizeException exception = new InvalidKeySizeException("message");

        assertThat(exception).isInstanceOf(RuntimeException.class).hasMessage("message").hasNoCause();
    }

    @Test
    void invalid_key_size_exception_should_keep_message_and_cause() {
        InvalidKeySizeException exception = new InvalidKeySizeException("message", CAUSE);

        assertThat(exception).hasMessage("message").hasCause(CAUSE);
    }

    @Test
    void pfx_reader_exception_should_keep_message() {
        PfxReaderException exception = new PfxReaderException("message");

        assertThat(exception).isInstanceOf(RuntimeException.class).hasMessage("message").hasNoCause();
    }

    @Test
    void pfx_reader_exception_should_keep_message_and_cause() {
        PfxReaderException exception = new PfxReaderException("message", CAUSE);

        assertThat(exception).hasMessage("message").hasCause(CAUSE);
    }
}
