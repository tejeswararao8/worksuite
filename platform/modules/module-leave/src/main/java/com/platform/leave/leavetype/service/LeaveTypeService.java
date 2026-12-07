package com.platform.leave.leavetype.service;

import com.platform.api.PlatformException;
import com.platform.leave.leavetype.dto.LeaveTypeDto;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveTypeService {

    private final LeaveTypeRepository repo;

    public List<LeaveTypeDto> getAll(boolean includeInactive) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return repo.findByCompanyId(companyId).stream()
                .filter(lt -> includeInactive || !Boolean.FALSE.equals(lt.getIsActive()))
                .map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public LeaveTypeDto create(LeaveTypeDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        validate(dto);
        if (repo.existsByCodeAndCompanyId(dto.getCode(), companyId))
            throw PlatformException.conflict("Leave type code already exists");

        LeaveType lt = LeaveType.builder()
                .name(dto.getName()).code(dto.getCode()).description(dto.getDescription())
                .defaultDaysPerYear(dto.getDefaultDaysPerYear())
                .isCarryForwardAllowed(dto.getIsCarryForwardAllowed() != null && dto.getIsCarryForwardAllowed())
                .maxCarryForwardDays(dto.getMaxCarryForwardDays() != null ? dto.getMaxCarryForwardDays() : 0)
                .isEncashmentAllowed(dto.getIsEncashmentAllowed() != null && dto.getIsEncashmentAllowed())
                .isPaid(dto.getIsPaid() == null || dto.getIsPaid())
                .requiresDocument(dto.getRequiresDocument() != null && dto.getRequiresDocument())
                .minNoticeDays(dto.getMinNoticeDays() != null ? dto.getMinNoticeDays() : 0)
                .applicableGender(dto.getApplicableGender() != null ? dto.getApplicableGender() : LeaveType.ApplicableGender.ALL)
                .build();
        return toDto(repo.save(lt));
    }

    @Transactional
    public LeaveTypeDto update(UUID id, LeaveTypeDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LeaveType lt = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));
        if (dto.getCode() == null) dto.setCode(lt.getCode());
        validate(dto);
        lt.setName(dto.getName());
        lt.setDescription(dto.getDescription());
        lt.setDefaultDaysPerYear(dto.getDefaultDaysPerYear());
        lt.setIsCarryForwardAllowed(dto.getIsCarryForwardAllowed());
        lt.setMaxCarryForwardDays(dto.getMaxCarryForwardDays());
        lt.setIsEncashmentAllowed(dto.getIsEncashmentAllowed());
        lt.setIsPaid(dto.getIsPaid());
        lt.setRequiresDocument(dto.getRequiresDocument());
        lt.setMinNoticeDays(dto.getMinNoticeDays());
        return toDto(repo.save(lt));
    }

    @Transactional
    public void delete(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LeaveType lt = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));
        // Deactivate instead of deleting so existing balances and requests keep their reference.
        lt.setIsActive(false);
        repo.save(lt);
    }

    private void validate(LeaveTypeDto dto) {
        if (dto.getName() == null || dto.getName().isBlank())
            throw PlatformException.badRequest("Leave type name is required");
        if (dto.getCode() == null || dto.getCode().isBlank())
            throw PlatformException.badRequest("Leave type code is required");
        if (dto.getDefaultDaysPerYear() == null || dto.getDefaultDaysPerYear() < 0)
            throw PlatformException.badRequest("Default days per year must be zero or more");
    }

    private LeaveTypeDto toDto(LeaveType lt) {
        return LeaveTypeDto.builder()
                .id(lt.getId()).name(lt.getName()).code(lt.getCode()).description(lt.getDescription())
                .defaultDaysPerYear(lt.getDefaultDaysPerYear())
                .isCarryForwardAllowed(lt.getIsCarryForwardAllowed())
                .maxCarryForwardDays(lt.getMaxCarryForwardDays())
                .isEncashmentAllowed(lt.getIsEncashmentAllowed())
                .isPaid(lt.getIsPaid()).requiresDocument(lt.getRequiresDocument())
                .minNoticeDays(lt.getMinNoticeDays()).applicableGender(lt.getApplicableGender())
                .active(!Boolean.FALSE.equals(lt.getIsActive()))
                .build();
    }
}
