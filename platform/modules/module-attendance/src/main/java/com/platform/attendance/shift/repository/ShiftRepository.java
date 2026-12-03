package com.platform.attendance.shift.repository;

import com.platform.attendance.shift.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftRepository extends JpaRepository<Shift, UUID> {
    List<Shift> findByCompanyId(UUID companyId);
    Optional<Shift> findByIdAndCompanyId(UUID id, UUID companyId);
    boolean existsByCodeAndCompanyId(String code, UUID companyId);
}
