package com.platform.leave.holiday.service;

import com.platform.api.exception.PlatformException;
import com.platform.leave.holiday.dto.HolidayDto;
import com.platform.leave.holiday.entity.Holiday;
import com.platform.leave.holiday.repository.HolidayRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HolidayService {

    private final HolidayRepository repo;

    public List<HolidayDto> getByYear(int year) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repo.findByCompanyIdAndYear(companyId, year).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public HolidayDto create(HolidayDto dto) {
        Holiday h = Holiday.builder()
                .name(dto.getName()).date(dto.getDate())
                .holidayType(dto.getHolidayType() != null ? dto.getHolidayType() : Holiday.HolidayType.NATIONAL)
                .description(dto.getDescription())
                .year(dto.getDate().getYear())
                .build();
        return toDto(repo.save(h));
    }

    @Transactional
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        Holiday h = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Holiday"));
        repo.delete(h);
    }

    private HolidayDto toDto(Holiday h) {
        return HolidayDto.builder()
                .id(h.getId()).name(h.getName()).date(h.getDate())
                .holidayType(h.getHolidayType()).description(h.getDescription()).year(h.getYear())
                .build();
    }
}
