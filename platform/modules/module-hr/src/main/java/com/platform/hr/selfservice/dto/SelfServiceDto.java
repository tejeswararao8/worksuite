package com.platform.hr.selfservice.dto;

import com.platform.hr.employee.entity.Employee.EmploymentStatus;
import com.platform.hr.employee.entity.Employee.EmploymentType;
import com.platform.hr.employee.entity.Employee.Gender;
import com.platform.hr.employee.entity.Employee.MaritalStatus;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class SelfServiceDto {

    static final String PHONE_REGEX = "^$|^\\+?[0-9][0-9 ()-]{6,19}$";

    /**
     * Fields the employee may change themselves. A null field is left unchanged; an empty string
     * clears an optional field. Name, e-mail, employment and organisation fields are HR-managed.
     */
    @Data
    public static class UpdateProfileRequest {
        @Pattern(regexp = PHONE_REGEX, message = "Mobile number format is invalid")
        private String mobile;
        @Pattern(regexp = PHONE_REGEX, message = "Alternate mobile number format is invalid")
        private String alternateMobile;
        private Gender gender;
        @Past(message = "Date of birth must be in the past")
        private LocalDate dateOfBirth;
        @Size(max = 60) private String nationality;
        private MaritalStatus maritalStatus;
        @Pattern(regexp = "^$|^(A|B|AB|O)[+-]$", message = "Blood group must look like A+, O- or AB+")
        private String bloodGroup;
        @Size(max = 500) private String currentAddress;
        @Size(max = 500) private String permanentAddress;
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

    /** GET/PUT /me/profile response: personal and contact details. */
    @Data
    @Builder
    public static class ProfileResponse {
        private UUID id;
        private String employeeCode;
        private String firstName;
        private String lastName;
        private String email;
        private String mobile;
        private String alternateMobile;
        private Gender gender;
        private LocalDate dateOfBirth;
        private String nationality;
        private MaritalStatus maritalStatus;
        private String bloodGroup;
        private String photoUrl;
        private String currentAddress;
        private String permanentAddress;
        // kept for backward compatibility with the earlier response shape
        private LocalDate joiningDate;
        private UUID branchId;
        private UUID departmentId;
        private UUID teamId;
        private UUID designationId;
        private UUID managerId;
        private String workLocation;
        private EmploymentStatus employmentStatus;
        private EmploymentType employmentType;
        private LocalDateTime createdAt;
    }

    /** GET /me/employment: read-only job details with resolved names. */
    @Data
    @Builder
    public static class EmploymentResponse {
        private UUID employeeId;
        private String employeeCode;
        private LocalDate joiningDate;
        private EmploymentStatus employmentStatus;
        private EmploymentType employmentType;
        private String workLocation;
        private UUID departmentId;
        private String departmentName;
        private UUID designationId;
        private String designationTitle;
        private UUID branchId;
        private String branchName;
        private UUID teamId;
        private String teamName;
        private UUID managerId;
        private String managerName;
        private String managerEmail;
    }

    /** GET /me/documents item. filePath (the storage key) is never exposed. */
    @Data
    @Builder
    public static class DocumentView {
        private UUID id;
        private String fileName;
        private Long fileSize;
        private String contentType;
        private String documentType;
        private String documentNumber;
        private LocalDate issueDate;
        private LocalDate expiryDate;
        private String expiryStatus;
        private LocalDateTime uploadedAt;
    }

    /** GET /me/dashboard: everything the My Workspace home needs in one call. */
    @Data
    @Builder
    public static class DashboardResponse {
        private UUID employeeId;
        private String firstName;
        private String lastName;
        private String employeeCode;
        private String designationTitle;
        private String departmentName;
        private TodayAttendance today;
        private MonthAttendance month;
        private List<LeaveBalanceItem> leaveBalances;
        private long pendingLeaveRequests;
        private long pendingApprovals;
        private List<HolidayItem> upcomingHolidays;
        private long unreadNotifications;
    }

    @Data @Builder
    public static class TodayAttendance {
        private LocalDate date;
        private LocalTime clockIn;
        private LocalTime clockOut;
        private java.math.BigDecimal workingHours;
        private String status;
    }

    @Data @Builder
    public static class MonthAttendance {
        private int year;
        private int month;
        private long presentDays;
        private long lateDays;
        private java.math.BigDecimal totalHours;
    }

    @Data @Builder
    public static class LeaveBalanceItem {
        private UUID leaveTypeId;
        private String leaveTypeName;
        private Double totalDays;
        private Double usedDays;
        private Double pendingDays;
        private Double remainingDays;
    }

    @Data @Builder
    public static class HolidayItem {
        private UUID id;
        private String name;
        private LocalDate date;
        private String holidayType;
    }
}
