package com.platform.hr.selfservice.service;

import com.platform.api.PlatformException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MyDocumentServiceTest {

    private static MockMultipartFile file(String type, byte[] content) {
        return new MockMultipartFile("file", "doc", type, content);
    }

    @Test
    void acceptsRealPdfPngJpeg() {
        assertThatCode(() -> MyDocumentService.validate(file("application/pdf", "%PDF-1.4 x".getBytes()))).doesNotThrowAnyException();
        assertThatCode(() -> MyDocumentService.validate(file("image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', 0}))).doesNotThrowAnyException();
        assertThatCode(() -> MyDocumentService.validate(file("image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0}))).doesNotThrowAnyException();
    }

    @Test
    void rejectsSpoofedContent() {
        assertThatThrownBy(() -> MyDocumentService.validate(file("application/pdf", "MZ\u0090\u0000".getBytes())))
                .isInstanceOf(PlatformException.class).hasMessageContaining("does not match");
    }

    @Test
    void rejectsDisallowedTypeEmptyAndOversize() {
        assertThatThrownBy(() -> MyDocumentService.validate(file("application/x-msdownload", "MZ..".getBytes())))
                .hasMessageContaining("Only PDF");
        assertThatThrownBy(() -> MyDocumentService.validate(file("application/pdf", new byte[0])))
                .hasMessageContaining("Choose a file");
        byte[] big = new byte[(int) MyDocumentService.MAX_BYTES + 1];
        big[0] = '%'; big[1] = 'P'; big[2] = 'D'; big[3] = 'F';
        assertThatThrownBy(() -> MyDocumentService.validate(file("application/pdf", big)))
                .hasMessageContaining("10 MB");
    }

    @Test
    void safeNameStripsPathsAndUnsafeCharacters() {
        assertThat(MyDocumentService.safeName("../../etc/passwd")).isEqualTo("passwd");
        assertThat(MyDocumentService.safeName("C:\\Users\\x\\my<cv>.pdf")).isEqualTo("my_cv_.pdf");
        assertThat(MyDocumentService.safeName(null)).isEqualTo("document");
    }
}
