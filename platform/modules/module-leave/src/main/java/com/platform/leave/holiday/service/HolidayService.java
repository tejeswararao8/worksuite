package com.platform.leave.holiday.service;

import com.platform.api.PlatformException;
import com.platform.leave.holiday.dto.HolidayDto;
import com.platform.leave.holiday.entity.Holiday;
import com.platform.leave.holiday.repository.HolidayRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HolidayService {

    private final HolidayRepository repo;

    /** Holidays for the year. With a branchId, returns company-wide holidays plus that branch's. */
    public List<HolidayDto> getByYear(int year, UUID branchId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repo.findByCompanyIdAndYear(companyId, year).stream()
                .filter(h -> branchId == null || h.getBranchId() == null || branchId.equals(h.getBranchId()))
                .sorted(Comparator.comparing(Holiday::getDate))
                .map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public HolidayDto create(HolidayDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        validate(dto);
        if (repo.existsByCompanyIdAndDateAndNameIgnoreCase(companyId, dto.getDate(), dto.getName().trim()))
            throw PlatformException.conflict("A holiday with this name already exists on that date");
        Holiday h = Holiday.builder()
                .name(dto.getName().trim()).date(dto.getDate())
                .holidayType(dto.getHolidayType() != null ? dto.getHolidayType() : Holiday.HolidayType.NATIONAL)
                .description(dto.getDescription())
                .branchId(dto.getBranchId())
                .year(dto.getDate().getYear())
                .build();
        return toDto(repo.save(h));
    }

    @Transactional
    public HolidayDto update(UUID id, HolidayDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        validate(dto);
        Holiday h = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Holiday"));
        h.setName(dto.getName().trim());
        h.setDate(dto.getDate());
        h.setYear(dto.getDate().getYear());
        if (dto.getHolidayType() != null) h.setHolidayType(dto.getHolidayType());
        h.setDescription(dto.getDescription());
        h.setBranchId(dto.getBranchId());
        return toDto(repo.save(h));
    }

    @Transactional
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Holiday h = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Holiday"));
        repo.delete(h);
    }

    private void validate(HolidayDto dto) {
        if (dto.getName() == null || dto.getName().isBlank()) throw PlatformException.badRequest("Holiday name is required");
        if (dto.getDate() == null) throw PlatformException.badRequest("Holiday date is required");
    }

    private HolidayDto toDto(Holiday h) {
        return HolidayDto.builder()
                .id(h.getId()).name(h.getName()).date(h.getDate())
                .holidayType(h.getHolidayType()).description(h.getDescription()).year(h.getYear())
                .branchId(h.getBranchId())
                .build();
    }
}
