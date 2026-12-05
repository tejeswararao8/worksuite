package com.platform.hr.bank.crypto;

import com.platform.hr.bank.dto.BankDetailDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FieldCryptoTest {

    static final String KEY = Base64.getEncoder().encodeToString(new byte[32]);
    static final String OTHER_KEY = Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    EncryptedStringConverter converter = new EncryptedStringConverter();

    @AfterEach
    void reset() {
        FieldCrypto.configure(null);
    }

    @Test
    void roundTrip_andCiphertextHidesValue() {
        FieldCrypto.configure(KEY);
        String stored = converter.convertToDatabaseColumn("1012345678901");
        assertThat(stored).startsWith("enc:v1:").doesNotContain("1012345678901");
        assertThat(converter.convertToEntityAttribute(stored)).isEqualTo("1012345678901");
    }

    @Test
    void sameValueEncryptsDifferentlyEachTime() {
        FieldCrypto.configure(KEY);
        assertThat(converter.convertToDatabaseColumn("AE07033123")).isNotEqualTo(converter.convertToDatabaseColumn("AE07033123"));
    }

    @Test
    void legacyPlainTextIsReadAsIs() {
        FieldCrypto.configure(KEY);
        assertThat(converter.convertToEntityAttribute("1234")).isEqualTo("1234");
    }

    @Test
    void withoutKey_storesPlainText_butRefusesToReadCiphertext() {
        FieldCrypto.configure(KEY);
        String stored = converter.convertToDatabaseColumn("1012345678901");
        FieldCrypto.configure("");
        assertThat(converter.convertToDatabaseColumn("999")).isEqualTo("999");
        assertThatThrownBy(() -> converter.convertToEntityAttribute(stored)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void wrongKey_failsInsteadOfReturningGarbage() {
        FieldCrypto.configure(KEY);
        String stored = converter.convertToDatabaseColumn("1012345678901");
        FieldCrypto.configure(OTHER_KEY);
        assertThatThrownBy(() -> converter.convertToEntityAttribute(stored)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsKeyOfWrongLength() {
        assertThatThrownBy(() -> FieldCrypto.configure(Base64.getEncoder().encodeToString(new byte[16])))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void maskShowsOnlyLastFour() {
        assertThat(BankDetailDto.mask("1012345678901")).isEqualTo("*********8901");
        assertThat(BankDetailDto.mask("AE07 0331 2345")).isEqualTo("********2345");
        assertThat(BankDetailDto.mask("123")).isEqualTo("***");
        assertThat(BankDetailDto.mask(null)).isNull();
    }
}
