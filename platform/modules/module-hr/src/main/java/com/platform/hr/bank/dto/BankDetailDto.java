package com.platform.hr.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

public class BankDetailDto {

    static final String ACCOUNT_REGEX = "^[A-Za-z0-9 -]{4,34}$";
    static final String IBAN_REGEX = "^[A-Za-z]{2}[0-9]{2}[A-Za-z0-9 ]{10,32}$";
    static final String SWIFT_REGEX = "^[A-Za-z]{6}[A-Za-z0-9]{2}([A-Za-z0-9]{3})?$";
    static final String CURRENCY_REGEX = "^[A-Za-z]{3}$";

    @Data
    public static class CreateRequest {
        @NotBlank @Size(max = 120) private String bankName;
        @NotBlank @Size(max = 120) private String accountHolderName;
        @NotBlank @Pattern(regexp = ACCOUNT_REGEX, message = "Account number must be 4-34 letters or digits")
        private String accountNumber;
        @Pattern(regexp = IBAN_REGEX, message = "IBAN format is invalid") private String iban;
        @Pattern(regexp = SWIFT_REGEX, message = "SWIFT/BIC code must be 8 or 11 characters") private String swiftCode;
        @Size(max = 120) private String branchName;
        @Size(max = 255) private String branchAddress;
        @Pattern(regexp = CURRENCY_REGEX, message = "Currency must be a 3-letter code") private String currency = "AED";
        private Boolean isPrimary = true;

        @Override public String toString() { return "BankDetailCreateRequest[bank=" + bankName + "]"; }
    }

    @Data
    public static class UpdateRequest {
        @Size(max = 120) private String bankName;
        @Size(max = 120) private String accountHolderName;
        @Pattern(regexp = ACCOUNT_REGEX, message = "Account number must be 4-34 letters or digits")
        private String accountNumber;
        @Pattern(regexp = IBAN_REGEX, message = "IBAN format is invalid") private String iban;
        @Pattern(regexp = SWIFT_REGEX, message = "SWIFT/BIC code must be 8 or 11 characters") private String swiftCode;
        @Size(max = 120) private String branchName;
        @Size(max = 255) private String branchAddress;
        @Pattern(regexp = CURRENCY_REGEX, message = "Currency must be a 3-letter code") private String currency;
        private Boolean isPrimary;

        @Override public String toString() { return "BankDetailUpdateRequest[bank=" + bankName + "]"; }
    }

    /**
     * API view of a bank account. accountNumber and iban are ALWAYS masked (last 4 characters visible).
     * The full values are only returned by the HR/Finance reveal endpoint ({@link Revealed}).
     */
    @Data
    public static class Response {
        private UUID id;
        private UUID employeeId;
        private String bankName;
        private String accountHolderName;
        private String accountNumber;
        private String iban;
        private String swiftCode;
        private String branchName;
        private String branchAddress;
        private String currency;
        private Boolean isPrimary;
    }

    @Data
    public static class Revealed {
        private UUID id;
        private String accountNumber;
        private String iban;

        @Override public String toString() { return "BankDetailRevealed[" + id + "]"; }
    }

    /** "1234567890" -> "******7890"; values of 4 characters or fewer are fully masked. */
    public static String mask(String value) {
        if (value == null) return null;
        String v = value.replace(" ", "");
        if (v.length() <= 4) return "*".repeat(v.length());
        return "*".repeat(v.length() - 4) + v.substring(v.length() - 4);
    }
}
