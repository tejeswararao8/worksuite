package com.platform.attendance.shift.service;

import com.platform.attendance.shift.dto.ShiftDto;
import com.platform.attendance.shift.entity.Shift;
import com.platform.attendance.shift.repository.ShiftRepository;
import com.platform.api.PlatformException;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository repo;

    public List<ShiftDto> getAll() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repo.findByCompanyId(companyId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ShiftDto create(ShiftDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        if (repo.existsByCodeAndCompanyId(dto.getCode(), companyId))
            throw PlatformException.conflict("Shift code already exists");

        Shift shift = Shift.builder()
                .name(dto.getName()).code(dto.getCode())
                .startTime(dto.getStartTime()).endTime(dto.getEndTime())
                .graceMinutes(dto.getGraceMinutes() != null ? dto.getGraceMinutes() : 15)
                .workingHoursPerDay(dto.getWorkingHoursPerDay() != null ? dto.getWorkingHoursPerDay() : 8)
                .shiftType(dto.getShiftType() != null ? dto.getShiftType() : Shift.ShiftType.FIXED)
                .description(dto.getDescription())
                .build();
        return toDto(repo.save(shift));
    }

    @Transactional
    public ShiftDto update(UUID id, ShiftDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Shift shift = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Shift"));
        shift.setName(dto.getName());
        shift.setStartTime(dto.getStartTime());
        shift.setEndTime(dto.getEndTime());
        shift.setGraceMinutes(dto.getGraceMinutes());
        shift.setWorkingHoursPerDay(dto.getWorkingHoursPerDay());
        shift.setDescription(dto.getDescription());
        return toDto(repo.save(shift));
    }

    @Transactional
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        Shift shift = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Shift"));
        repo.delete(shift);
    }

    private ShiftDto toDto(Shift s) {
        return ShiftDto.builder()
                .id(s.getId()).name(s.getName()).code(s.getCode())
                .startTime(s.getStartTime()).endTime(s.getEndTime())
                .graceMinutes(s.getGraceMinutes()).workingHoursPerDay(s.getWorkingHoursPerDay())
                .shiftType(s.getShiftType()).description(s.getDescription())
                .build();
    }
}
