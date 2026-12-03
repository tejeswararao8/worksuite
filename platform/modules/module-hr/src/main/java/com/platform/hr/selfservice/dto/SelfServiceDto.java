package com.platform.hr.selfservice.dto;

import com.platform.hr.employee.entity.Employee.Gender;
import com.platform.hr.employee.entity.Employee.MaritalStatus;
import lombok.Data;

import java.time.LocalDate;

public class SelfServiceDto {

    @Data
    public static class UpdateProfileRequest {
        private String mobile;
        private String alternateMobile;
        private Gender gender;
        private LocalDate dateOfBirth;
        private String nationality;
        private MaritalStatus maritalStatus;
        private String bloodGroup;
        private String currentAddress;
        private String permanentAddress;
    }

    @Data
    public static class UpdateBankRequest {
        private String bankName;
        private String accountHolderName;
        private String accountNumber;
        private String iban;
        private String swiftCode;
        private String branchName;
        private String currency;
    }
}
