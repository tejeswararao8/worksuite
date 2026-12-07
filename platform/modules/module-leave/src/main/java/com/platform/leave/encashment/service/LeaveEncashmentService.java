package com.platform.leave.encashment.service;

import com.platform.api.PlatformException;
import com.platform.leave.balance.entity.LeaveBalance;
import com.platform.leave.balance.repository.LeaveBalanceRepository;
import com.platform.leave.encashment.dto.LeaveEncashmentDto;
import com.platform.leave.encashment.entity.LeaveEncashment;
import com.platform.leave.encashment.entity.LeaveEncashment.EncashmentStatus;
import com.platform.leave.encashment.repository.LeaveEncashmentRepository;
import com.platform.leave.leavetype.entity.LeaveType;
import com.platform.leave.leavetype.repository.LeaveTypeRepository;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveEncashmentService {

    private final LeaveEncashmentRepository encashmentRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveTypeRepository leaveTypeRepo;

    @Transactional
    public LeaveEncashmentDto request(UUID employeeId, LeaveEncashmentDto dto) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        LeaveType leaveType = leaveTypeRepo.findByIdAndCompanyId(dto.getLeaveTypeId(), companyId)
                .orElseThrow(() -> PlatformException.notFound("Leave type"));

        if (!Boolean.TRUE.equals(leaveType.getIsEncashmentAllowed()))
            throw PlatformException.badRequest("Encashment not allowed for leave type: " + leaveType.getName());

        int year = dto.getYear() != null ? dto.getYear() : LocalDate.now().getYear();

        if (encashmentRepo.existsByEmployeeIdAndLeaveTypeIdAndYearAndCompanyId(
                employeeId, dto.getLeaveTypeId(), year, companyId))
            throw PlatformException.conflict("Encashment already requested for this leave type and year");

        // Validate sufficient balance
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(employeeId, dto.getLeaveTypeId(), companyId, year)
                .orElseThrow(() -> PlatformException.badRequest("No leave balance found"));

        if (balance.getRemainingDays() < dto.getDaysEncashed())
            throw PlatformException.badRequest("Insufficient balance. Available: " + balance.getRemainingDays());

        double total = dto.getDaysEncashed() * dto.getAmountPerDay();

        LeaveEncashment encashment = LeaveEncashment.builder()
                .employeeId(employeeId)
                .leaveTypeId(dto.getLeaveTypeId())
                .leaveTypeName(leaveType.getName())
                .year(year)
                .daysEncashed(dto.getDaysEncashed())
                .amountPerDay(dto.getAmountPerDay())
                .totalAmount(total)
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "AED")
                .status(EncashmentStatus.PENDING)
                .build();
        encashment.setCompanyId(companyId);
        return toDto(encashmentRepo.save(encashment));
    }

    @Transactional
    public LeaveEncashmentDto approve(UUID id, UUID approverId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LeaveEncashment enc = encashmentRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Encashment request"));

        if (enc.getStatus() != EncashmentStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be approved");

        enc.setStatus(EncashmentStatus.APPROVED);
        enc.setApprovedBy(approverId);
        enc.setApprovedAt(LocalDateTime.now());

        // Deduct days from leave balance
        balanceRepo.findByEmployeeIdAndLeaveTypeIdAndCompanyIdAndYear(
                enc.getEmployeeId(), enc.getLeaveTypeId(), companyId, enc.getYear())
                .ifPresent(b -> {
                    b.setUsedDays(b.getUsedDays() + enc.getDaysEncashed());
                    balanceRepo.save(b);
                });

        return toDto(encashmentRepo.save(enc));
    }

    @Transactional
    public LeaveEncashmentDto reject(UUID id, String remarks) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LeaveEncashment enc = encashmentRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Encashment request"));

        if (enc.getStatus() != EncashmentStatus.PENDING)
            throw PlatformException.badRequest("Only pending requests can be rejected");

        enc.setStatus(EncashmentStatus.REJECTED);
        enc.setRemarks(remarks);
        return toDto(encashmentRepo.save(enc));
    }

    @Transactional
    public LeaveEncashmentDto markProcessed(UUID id) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        LeaveEncashment enc = encashmentRepo.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> PlatformException.notFound("Encashment request"));

        if (enc.getStatus() != EncashmentStatus.APPROVED)
            throw PlatformException.badRequest("Only approved encashments can be processed");

        enc.setStatus(EncashmentStatus.PROCESSED);
        enc.setProcessedAt(LocalDateTime.now());
        return toDto(encashmentRepo.save(enc));
    }

    public List<LeaveEncashmentDto> getMyEncashments(UUID employeeId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return encashmentRepo.findByEmployeeIdAndCompanyId(employeeId, companyId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<LeaveEncashmentDto> getPending() {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return encashmentRepo.findByCompanyIdAndStatus(companyId, EncashmentStatus.PENDING)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Year-end carry-forward: credit remaining encashable days to next year balance */
    @Transactional
    public void processYearEndCarryForward(UUID companyId, int fromYear) {
        int toYear = fromYear + 1;
        leaveTypeRepo.findByCompanyId(companyId).stream()
                .filter(lt -> Boolean.TRUE.equals(lt.getIsCarryForwardAllowed()))
                .forEach(lt -> {
                    List<LeaveBalance> balances = balanceRepo
                            .findByEmployeeIdAndCompanyIdAndYear(null, companyId, fromYear);
                    // handled per employee via batch job — placeholder for scheduler
                });
    }

    private LeaveEncashmentDto toDto(LeaveEncashment e) {
        return LeaveEncashmentDto.builder()
                .id(e.getId()).employeeId(e.getEmployeeId())
                .leaveTypeId(e.getLeaveTypeId()).leaveTypeName(e.getLeaveTypeName())
                .year(e.getYear()).daysEncashed(e.getDaysEncashed())
                .amountPerDay(e.getAmountPerDay()).totalAmount(e.getTotalAmount())
                .currency(e.getCurrency()).status(e.getStatus())
                .approvedBy(e.getApprovedBy()).approvedAt(e.getApprovedAt())
                .processedAt(e.getProcessedAt()).remarks(e.getRemarks())
                .build();
    }
}
