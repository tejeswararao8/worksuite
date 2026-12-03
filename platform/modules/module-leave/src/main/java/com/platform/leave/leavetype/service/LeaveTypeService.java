package com.platform.leave.leavetype.service;

import com.platform.api.exception.PlatformException;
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

    public List<LeaveTypeDto> getAll() {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        return repo.findByCompanyId(companyId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public LeaveTypeDto create(LeaveTypeDto dto) {
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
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
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveType lt = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));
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
        UUID companyId = UUID.fromString(TenantContext.getTenantId());
        LeaveType lt = repo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));
        repo.delete(lt);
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
                .build();
    }
}
