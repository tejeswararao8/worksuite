package com.platform.leave.holiday.dto;

import com.platform.leave.holiday.entity.Holiday;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HolidayDto {
    private UUID id;
    private String name;
    private LocalDate date;
    private Holiday.HolidayType holidayType;
    private String description;
    private Integer year;
    private UUID branchId;
}

